#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
ora2og.py —— Oracle 11g DDL 元数据 → openGauss 7.0 DDL 转换器

设计原则
--------
1. 只做"可证明正确"的机械转换，任何需要人工判断的地方都记录到 report 里，不静默丢弃。
2. 生成物全部使用 **小写 + 双引号** 的标识符。原因：
   - openGauss 未加引号的标识符会折叠成小写，因此应用里 `SELECT * FROM SYS_USER`
     仍然能命中 `"sys_user"`，业务 SQL 零改动；
   - 加引号可以规避 openGauss 保留字（describe / sort / level / comment ...）冲突。
3. 所有对象按类型分文件输出，保证可重复执行、可单步回滚。

输入：SchemaExtractor 导出的 meta/*.tsv
输出：out/00_pre.sql ... out/09_verify.sql + out/convert-report.json
"""
import csv
import json
import os
import re
import sys
from collections import OrderedDict, defaultdict

# ----------------------------------------------------------------------------
# 配置
# ----------------------------------------------------------------------------

# 命名不符合 SEQ_<TABLE> 约定的序列，人工指定归属
SEQ_TARGET_OVERRIDE = {
    "TEST_SEQUENCE": "TEST",
}

# Oracle 内部/系统表，不属于业务 schema，迁移时跳过
# 默认不排除任何表：口径必须与源库 USER_TABLES 完全一致，否则代码生成器的
# 表清单会少一张（SYS_TEMP_FBT 虽为 Oracle 内部表，但它确实存在于 RVSYSTEM schema）。
EXCLUDE_TABLES = set()

# Oracle 数据类型 → openGauss 类型
BIGINT_MAX = 9223372036854775807

SIMPLE_TYPE_MAP = {
    "DATE": "date",
    "CLOB": "clob",
    "NCLOB": "clob",
    "BLOB": "blob",
    "LONG": "text",
    "LONG RAW": "bytea",
    "BINARY_FLOAT": "real",
    "BINARY_DOUBLE": "double precision",
    "FLOAT": "double precision",
    "ROWID": "varchar2(18)",
    "UROWID": "varchar2(4000)",
    "XMLTYPE": "xml",
    "INTERVAL DAY TO SECOND": "interval day to second",
    "INTERVAL YEAR TO MONTH": "interval year to month",
}


def q(name: str) -> str:
    """标识符：小写 + 双引号"""
    return '"' + name.lower().replace('"', '""') + '"'


class Col:
    __slots__ = ("table", "pos", "name", "dtype", "dlen", "clen", "cused",
                 "prec", "scale", "nullable", "default")

    def __init__(self, row):
        (self.table, self.pos, self.name, self.dtype, dlen, clen, cused,
         prec, scale, nullable, default) = row[:11]
        self.pos = int(self.pos)
        self.dlen = int(dlen or 0)
        self.clen = int(clen or 0)
        self.cused = (cused or "").strip()
        self.prec = None if (prec or "").strip() == "" else int(prec)
        self.scale = None if (scale or "").strip() == "" else int(scale)
        self.nullable = nullable
        self.default = (default or "").strip()


def map_type(c: Col, report):
    dt = c.dtype.upper()
    if dt in ("VARCHAR2", "VARCHAR"):
        # Oracle BYTE 语义 = 声明字节数；CHAR 语义 = 字符数 × 4（AL32UTF8 单字符最大字节数）
        n = c.clen * 4 if c.cused == "C" else c.dlen
        if c.cused == "C":
            report["char_semantics"].append(f"{c.table}.{c.name} VARCHAR2({c.clen} CHAR) -> varchar2({n})")
        return f"varchar2({n})"
    if dt == "NVARCHAR2":
        return f"nvarchar2({c.clen or c.dlen})"
    if dt == "CHAR":
        n = c.clen * 4 if c.cused == "C" else c.dlen
        return f"char({n})"
    if dt == "NCHAR":
        return f"nchar({c.clen or c.dlen})"
    if dt == "NUMBER":
        if c.prec is None:
            return "numeric"
        if c.scale is None or c.scale == 0:
            return f"numeric({c.prec})"
        return f"numeric({c.prec},{c.scale})"
    if dt.startswith("TIMESTAMP"):
        m = re.search(r"\((\d+)\)", dt)
        return f"timestamp({m.group(1) if m else 6})"
    if dt == "RAW":
        return f"raw({c.dlen})"
    if dt in SIMPLE_TYPE_MAP:
        return SIMPLE_TYPE_MAP[dt]
    report["unknown_types"].append(f"{c.table}.{c.name} {c.dtype}")
    return "text"


def map_default(c: Col, report):
    d = c.default
    if not d or d.upper() == "NULL":
        return ""
    # Oracle 用 '' 表示 NULL
    if d == "''":
        return ""
    if re.fullmatch(r"-?\d+(\.\d+)?", d):
        return f" DEFAULT {d}"
    if re.fullmatch(r"'.*'", d, re.S):
        return f" DEFAULT {d}"
    # 其他表达式（sysdate / sys_guid() 等）不直接内联，交由人工确认
    report["unmapped_defaults"].append(f"{c.table}.{c.name} DEFAULT {d}")
    return ""


def read_tsv(path):
    if not os.path.exists(path):
        return []
    with open(path, encoding="utf-8") as f:
        return [line.rstrip("\n").split("\t") for line in f if line.strip()]


def main(meta_dir, out_dir):
    os.makedirs(out_dir, exist_ok=True)
    report = defaultdict(list)

    tables = OrderedDict((r[0], r) for r in read_tsv(os.path.join(meta_dir, "tables.tsv")))
    for t in EXCLUDE_TABLES:
        if t in tables:
            tables.pop(t)
            report["excluded_tables"].append(t)

    cols = defaultdict(list)
    for r in read_tsv(os.path.join(meta_dir, "columns.tsv")):
        if r[0] in tables:
            cols[r[0]].append(Col(r))

    cons = read_tsv(os.path.join(meta_dir, "constraints.tsv"))
    cons_cols = defaultdict(list)
    for r in read_tsv(os.path.join(meta_dir, "cons_cols.tsv")):
        # CHECK 约束（IS NOT NULL）在 USER_CONS_COLUMNS 里 POSITION 为空，仅 P/U/R 需要列序
        if len(r) < 4 or not r[3].strip():
            continue
        cons_cols[r[0]].append((int(r[3]), r[2]))

    idx = read_tsv(os.path.join(meta_dir, "indexes.tsv"))
    ind_cols = defaultdict(list)
    for r in read_tsv(os.path.join(meta_dir, "ind_cols.tsv")):
        ind_cols[r[0]].append((int(r[2]), r[3], r[4]))

    seqs = read_tsv(os.path.join(meta_dir, "sequences.tsv"))
    tab_comments = dict((r[0], r[1]) for r in read_tsv(os.path.join(meta_dir, "tab_comments.tsv")))
    col_comments = {(r[0], r[1]): r[2] for r in read_tsv(os.path.join(meta_dir, "col_comments.tsv"))}

    cons_by_name = {r[0]: r for r in cons}
    pk_uk_index_names = {r[7] for r in cons if r[1] in ("P", "U") and r[7].strip()}

    # ---------------- 00 pre ----------------
    lines = [
        "-- 迁移前置对象：schema 与 DUAL",
        "-- 说明：openGauss 不内置 DUAL，Oracle 兼容层必须显式提供，否则所有 SELECT ... FROM DUAL 失效",
        "",
        "CREATE SCHEMA IF NOT EXISTS rvsystem AUTHORIZATION rvsystem;",
        "GRANT USAGE, CREATE ON SCHEMA rvsystem TO rvsystem;",
        "SET search_path TO rvsystem, public;",
        "",
        "DROP TABLE IF EXISTS rvsystem.dual;",
        "CREATE TABLE rvsystem.dual (dummy varchar2(1));",
        "INSERT INTO rvsystem.dual VALUES ('X');",
        "",
    ]
    write(os.path.join(out_dir, "00_pre.sql"), lines)

    # ---------------- 01 sequences ----------------
    # 统一使用 CACHE 1，而不是照搬源库的 CACHE 20。
    #
    # 原因：两者的缓存语义不同。
    #   Oracle   —— 缓存是实例级共享的，任何会话取号都从同一个递增池里拿，
    #               所以多个会话看到的 id 始终单调递增，只是中间会有跳号。
    #   openGauss —— 缓存是会话级（每后端）的，一个连接一次预取 20 个号后，
    #               另一个连接会拿到下一段 20 个，提交顺序与 id 顺序可能相反。
    # 业务代码普遍把 id 当"时间先后"用（列表默认按 id 排序、增量同步按 id 水位），
    # 会话级缓存会破坏这个隐含假设；同时它也让 setval 无法即时生效——
    # 连接池里已有的缓存块会继续发旧号，验收时表现为两侧新增记录主键对不上。
    # CACHE 1 的代价是每次取号多一条 WAL 记录，对 RuoYi 这类低频写入可以忽略。
    lines = ["-- 序列：由 ora2og.py 自动生成",
             "-- 统一 CACHE 1：openGauss 的序列缓存是会话级，会与 Oracle 的实例级缓存产生语义差异",
             ""]
    for r in seqs:
        name, minv, maxv, inc, cyc, order, cache, last = r[:8]
        src_cache = int(cache) if cache.strip() else 1
        # openGauss 序列内部为 bigint，Oracle 允许 28 位 NUMBER 上限，必须收敛到 int64
        maxv_i = min(int(maxv), BIGINT_MAX)
        if int(maxv) > BIGINT_MAX:
            report["sequence_maxvalue_clamped"].append(f"{name} {maxv} -> {maxv_i}")
        lines.append(
            f'CREATE SEQUENCE {q(name)} INCREMENT BY {inc} MINVALUE {minv} '
            f'MAXVALUE {maxv_i} START WITH {last} CACHE 1 '
            f'{"CYCLE" if cyc == "Y" else "NO CYCLE"};'
        )
        report["sequences"].append(name)
        report.setdefault("sequence_cache_override", []).append(f"{name} CACHE {src_cache} -> 1")
    write(os.path.join(out_dir, "01_sequences.sql"), lines)

    # ---------------- 02 tables ----------------
    lines = ["-- 表结构：由 ora2og.py 自动生成", ""]
    for tname, trow in tables.items():
        cl = sorted(cols[tname], key=lambda c: c.pos)
        if not cl:
            report["empty_tables"].append(tname)
            continue
        defs = []
        for c in cl:
            d = f'  {q(c.name)} {map_type(c, report)}'
            if c.nullable == "N":
                d += " NOT NULL"
            d += map_default(c, report)
            defs.append(d)
        lines.append(f'CREATE TABLE {q(tname)} (')
        lines.append(",\n".join(defs))
        lines.append(");")
        lines.append("")
        report["tables"].append(tname)
    write(os.path.join(out_dir, "02_tables.sql"), lines)

    # ---------------- 03 primary key / unique ----------------
    lines = ["-- 主键 / 唯一约束：由 ora2og.py 自动生成", ""]
    for r in cons:
        cname, ctype, tname = r[0], r[1], r[2]
        if tname not in tables or ctype not in ("P", "U"):
            continue
        cs = [c for _, c in sorted(cons_cols[cname])]
        if not cs:
            report["skipped_constraints"].append(f"{cname} (无列信息)")
            continue
        kind = "PRIMARY KEY" if ctype == "P" else "UNIQUE"
        lines.append(f'ALTER TABLE {q(tname)} ADD CONSTRAINT {q(cname)} {kind} ({", ".join(q(c) for c in cs)});')
        report["pk_uk"].append(f"{cname}:{kind}")
    write(os.path.join(out_dir, "03_constraints_pk_uk.sql"), lines)

    # ---------------- 04 indexes ----------------
    lines = ["-- 普通索引：由 ora2og.py 自动生成（已剔除主键/唯一约束隐含索引与 LOB 索引）", ""]
    for r in idx:
        iname, tname, uniq, itype, ts, comp, prefix = r[:7]
        if tname not in tables:
            continue
        if iname in pk_uk_index_names:
            continue
        if itype.upper() == "LOB":
            continue
        cs = ind_cols.get(iname, [])
        if not cs:
            report["skipped_indexes"].append(f"{iname} (无列信息)")
            continue
        collist = ", ".join(q(c) + (" DESC" if d == "DESC" else "") for _, c, d in sorted(cs))
        lines.append(f'CREATE {"UNIQUE " if uniq == "UNIQUE" else ""}INDEX {q(iname)} ON {q(tname)} ({collist});')
        report["indexes"].append(iname)
    write(os.path.join(out_dir, "04_indexes.sql"), lines)

    # ---------------- 05 foreign keys ----------------
    lines = ["-- 外键：由 ora2og.py 自动生成", ""]
    for r in cons:
        cname, ctype, tname, cond, rcons, delrule = r[:6]
        if tname not in tables or ctype != "R":
            continue
        parent = cons_by_name.get(rcons)
        if not parent:
            report["skipped_constraints"].append(f"{cname} (找不到父约束 {rcons})")
            continue
        ptable = parent[2]
        if ptable not in tables:
            report["skipped_constraints"].append(f"{cname} (父表 {ptable} 被排除)")
            continue
        child_cols = [c for _, c in sorted(cons_cols[cname])]
        parent_cols = [c for _, c in sorted(cons_cols[rcons])]
        rule = ""
        if delrule == "CASCADE":
            rule = " ON DELETE CASCADE"
        elif delrule == "SET NULL":
            rule = " ON DELETE SET NULL"
        lines.append(
            f'ALTER TABLE {q(tname)} ADD CONSTRAINT {q(cname)} FOREIGN KEY '
            f'({", ".join(q(c) for c in child_cols)}) REFERENCES {q(ptable)} '
            f'({", ".join(q(c) for c in parent_cols)}){rule};'
        )
        report["foreign_keys"].append(cname)
    write(os.path.join(out_dir, "05_constraints_fk.sql"), lines)

    # ---------------- 06 check constraints ----------------
    lines = ["-- CHECK 约束：由 ora2og.py 自动生成（已剔除 NOT NULL 派生约束）", ""]
    for r in cons:
        cname, ctype, tname, cond = r[0], r[1], r[2], r[3]
        if tname not in tables or ctype != "C":
            continue
        c = (cond or "").strip()
        if not c:
            continue
        # Oracle 为每个 NOT NULL 列生成 CHECK ("COL" IS NOT NULL)，openGauss 用列级 NOT NULL 表达
        if re.fullmatch(r'"[A-Z0-9_$#]+" IS NOT NULL', c):
            continue
        # 去掉 Oracle 的引号大小写，转小写以便与应用 SQL 一致
        c2 = re.sub(r'"([A-Za-z0-9_$#]+)"', lambda m: q(m.group(1)), c)
        lines.append(f'ALTER TABLE {q(tname)} ADD CONSTRAINT {q(cname)} CHECK ({c2});')
        report["checks"].append(cname)
    write(os.path.join(out_dir, "06_constraints_check.sql"), lines)

    # ---------------- 07 comments ----------------
    lines = ["-- 注释：由 ora2og.py 自动生成", ""]
    for t, cmt in tab_comments.items():
        if t in tables:
            lines.append(f"COMMENT ON TABLE {q(t)} IS {sql_str(cmt)};")
    for (t, c), cmt in col_comments.items():
        if t in tables and any(x.name == c for x in cols[t]):
            lines.append(f"COMMENT ON COLUMN {q(t)}.{q(c)} IS {sql_str(cmt)};")
    write(os.path.join(out_dir, "07_comments.sql"), lines)

    # ---------------- 08 统计信息 ----------------
    lines = ["-- 统计信息：由 ora2og.py 自动生成", "", "ANALYZE;"]
    write(os.path.join(out_dir, "08_analyze.sql"), lines)

    # ---------------- 12 字典对象元数据 ----------------
    # Oracle 的 USER_OBJECTS.CREATED/LAST_DDL_TIME 在 openGauss 无对应物。
    # 代码生成器依赖它排序，因此把源库的真实创建时间固化成一张元数据表，
    # 放在独立 schema（rvsys_meta）中，避免污染 user_tables 的统计口径。
    obj_rows = read_tsv(os.path.join(meta_dir, "objects_full.tsv"))
    lines = [
        "-- 数据字典对象元数据：固化源库 USER_OBJECTS 的创建/变更时间",
        "-- 说明：openGauss 无 pg_stat_file，无法取到对象创建时间；",
        "--       该表由迁移工具从 Oracle 导出后写入，仅用于代码生成器排序。",
        "",
        "CREATE SCHEMA IF NOT EXISTS rvsys_meta AUTHORIZATION rvsystem;",
        "GRANT USAGE ON SCHEMA rvsys_meta TO rvsystem;",
        "",
        "DROP TABLE IF EXISTS rvsys_meta.object_meta;",
        "CREATE TABLE rvsys_meta.object_meta (",
        '  "object_name"  varchar2(64) NOT NULL,',
        '  "object_type"  varchar2(12),',
        '  "created"      timestamp(0),',
        '  "last_ddl_time" timestamp(0),',
        '  CONSTRAINT "pk_object_meta" PRIMARY KEY ("object_name")',
        ");",
        "",
    ]
    for r in obj_rows:
        name, otype, created, last = (r + ["", "", "", ""])[:4]
        c = f"timestamp '{created}'" if created.strip() else "NULL"
        l = f"timestamp '{last}'" if last.strip() else "NULL"
        lines.append(
            f"INSERT INTO rvsys_meta.object_meta VALUES ({sql_str(name)}, {sql_str(otype)}, {c}, {l});"
        )
    write(os.path.join(out_dir, "12_dict_object_meta.sql"), lines)
    report["dict_object_meta"] = [str(len(obj_rows))]

    # ---------------- 09 序列对齐 ----------------
    # 数据装载后，序列当前值可能落后于业务表主键（历史数据手工插入、序列缓存丢失等），
    # 这里按 SEQ_<TABLE> 命名约定推导出对应主键列，取 max(col)+1 与序列当前值中的较大者。
    lines = ["-- 序列对齐：数据装载后执行，避免主键冲突", ""]
    for r in seqs:
        sname = r[0]
        base = re.sub(r"^SEQ_", "", sname)
        cand = [base, base + "S"]
        target = next((t for t in tables if t in cand), None)
        if not target and sname in SEQ_TARGET_OVERRIDE:
            target = SEQ_TARGET_OVERRIDE[sname]
        if not target:
            report["sequence_unmatched"].append(sname)
            continue
        pk_cols = [cname for cname, ctype, tname in
                   ((x[0], x[1], x[2]) for x in cons) if tname == target and ctype == "P"]
        pk = None
        if pk_cols:
            cs = [c for _, c in sorted(cons_cols[pk_cols[0]])]
            if len(cs) == 1:
                pk = cs[0]
        if pk is None:
            names = [c.name for c in sorted(cols[target], key=lambda x: x.pos)]
            if "ID" in names:
                pk = "ID"
            elif names and cols[target][0].dtype.upper() == "NUMBER":
                # 无主键的遗留表（如 SYS_JOB），退化为"首列 NUMBER 自增列"约定
                pk = names[0]
        if pk is None:
            report["sequence_unmatched"].append(sname)
            continue
        coltype = next((c.dtype.upper() for c in cols[target] if c.name == pk), "")
        if not coltype.startswith("NUMBER"):
            # 序列只服务于数值主键；字符型主键（如 TEST.ID）不需要对齐
            report["sequence_unmatched"].append(f"{sname} (主键 {target}.{pk} 类型 {coltype}，跳过)")
            continue
        lines.append(
            f"SELECT setval('{sname.lower()}', GREATEST("
            f"(SELECT COALESCE(MAX({q(pk)}),0)+1 FROM {q(target)}), "
            f"(SELECT last_value FROM {q(sname)})));"
        )
        report["sequence_synced"].append(f"{sname} -> {target}.{pk}")
    write(os.path.join(out_dir, "09_sync_sequences.sql"), lines)

    # 参与迁移的表清单（已排除系统表），供 DataMigrator 使用，保证两侧口径一致
    with open(os.path.join(out_dir, "tables.list"), "w", encoding="utf-8") as f:
        for t in tables:
            f.write(t + "\n")

    with open(os.path.join(out_dir, "convert-report.json"), "w", encoding="utf-8") as f:
        json.dump({k: v for k, v in report.items()}, f, ensure_ascii=False, indent=2)

    print(f"tables={len(report['tables'])} pk_uk={len(report['pk_uk'])} "
          f"fk={len(report['foreign_keys'])} checks={len(report['checks'])} "
          f"indexes={len(report['indexes'])} sequences={len(report['sequences'])}")
    for key in ("unknown_types", "unmapped_defaults", "skipped_constraints", "skipped_indexes"):
        if report[key]:
            print(f"  ! {key}: {len(report[key])}")
    return 0


def sql_str(s):
    return "'" + s.replace("'", "''") + "'"


def write(path, lines):
    with open(path, "w", encoding="utf-8") as f:
        f.write("\n".join(lines).rstrip() + "\n")


if __name__ == "__main__":
    meta = sys.argv[1] if len(sys.argv) > 1 else "meta"
    out = sys.argv[2] if len(sys.argv) > 2 else "out"
    sys.exit(main(meta, out))
