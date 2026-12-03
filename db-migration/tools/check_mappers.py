#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
check_mappers.py —— MyBatis Mapper 的跨库兼容性静态检查

这三条规则对应三个真实踩过的坑，任何一条违反都会在 openGauss 上出问题：

  R1  含 INSERT ALL 的语句必须标注 databaseId="oracle"，且必须有 databaseId="opengauss" 的对应实现
      —— openGauss 不支持 INSERT ALL（坑点 #7）

  R2  同一个 <insert> 不能同时使用 useGeneratedKeys 和 <selectKey>
      —— 驱动会用 getGeneratedKeys 二次覆盖主键，导致返回值与入库值不一致（坑点 #16）

  R3  <selectKey order="BEFORE"> 内部必须是序列取值
      —— 迁到 openGauss 后没有 Oracle 的隐式 rowid/identity 可用

用法：
    python3 tools/check_mappers.py [--root ../src/main/resources/mybatis]

退出码：0 通过；1 存在问题
"""
import argparse
import glob
import os
import re
import sys


def check_file(path):
    problems = []
    with open(path, encoding="utf-8") as f:
        src = f.read()

    # ---- R1: INSERT ALL 必须双实现 ----
    for m in re.finditer(r"<insert\b([^>]*)>(.*?)</insert>", src, re.S | re.I):
        attrs, body = m.group(1), m.group(2)
        if "insert all" not in body.lower():
            continue
        sid_m = re.search(r'id="([^"]+)"', attrs)
        if not sid_m:
            problems.append(("R1", "?", "INSERT ALL 语句缺少 id"))
            continue
        sid = sid_m.group(1)
        if 'databaseId="oracle"' not in attrs:
            problems.append(("R1", sid, '含 INSERT ALL 但未标注 databaseId="oracle"'))
        twin = re.search(
            r'<insert\b[^>]*\bid="%s"[^>]*\bdatabaseId="opengauss"' % re.escape(sid), src
        )
        if not twin:
            problems.append(("R1", sid, '缺少 databaseId="opengauss" 的对应实现'))

    # ---- R2: useGeneratedKeys 与 selectKey 互斥 ----
    for m in re.finditer(r"<insert\b([^>]*)>(.*?)</insert>", src, re.S | re.I):
        attrs, body = m.group(1), m.group(2)
        sid_m = re.search(r'id="([^"]+)"', attrs)
        sid = sid_m.group(1) if sid_m else "?"
        has_ugk = 'useGeneratedKeys="true"' in attrs
        has_sk = "<selectKey" in body
        if has_ugk and has_sk:
            problems.append(
                ("R2", sid, "useGeneratedKeys 与 selectKey 并存，主键会被驱动二次覆盖")
            )
        if 'keyProperty=' in attrs and not has_ugk:
            problems.append(
                ("R2", sid, "声明了 keyProperty 但未启用 useGeneratedKeys，属无效配置")
            )

    # ---- R3: selectKey order=BEFORE 必须取序列 ----
    for m in re.finditer(r"<selectKey\b([^>]*)>(.*?)</selectKey>", src, re.S | re.I):
        attrs, body = m.group(1), m.group(2)
        if 'order="BEFORE"' not in attrs:
            continue
        if "nextval" not in body.lower():
            problems.append(("R3", "selectKey", "order=BEFORE 的 selectKey 未使用序列取值"))

    return problems


def main():
    ap = argparse.ArgumentParser()
    here = os.path.dirname(os.path.abspath(__file__))
    ap.add_argument(
        "--root",
        default=os.path.normpath(os.path.join(here, "../../src/main/resources/mybatis")),
    )
    args = ap.parse_args()

    files = glob.glob(os.path.join(args.root, "**", "*Mapper.xml"), recursive=True)
    if not files:
        print(f"[FAIL] 未找到 Mapper：{args.root}")
        return 1

    all_problems = []
    for f in sorted(files):
        for rule, sid, msg in check_file(f):
            all_problems.append((os.path.relpath(f, args.root), rule, sid, msg))

    if not all_problems:
        print(f"Mapper 检查通过：{len(files)} 个文件，R1/R2/R3 全部满足")
        return 0

    print(f"发现 {len(all_problems)} 个问题：")
    for f, rule, sid, msg in all_problems:
        print(f"  [{rule}] {f} :: {sid} —— {msg}")
    return 1


if __name__ == "__main__":
    sys.exit(main())
