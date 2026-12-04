#!/usr/bin/env bash
# =============================================================================
# Oracle 11g RVSYSTEM  ->  openGauss 7.0 LTS  全量迁移编排脚本
#
# 用法：
#   ./run_migration.sh                 # 全流程：重建目标库 + 结构 + 数据 + 约束 + 校验
#   ./run_migration.sh schema          # 只跑结构
#   ./run_migration.sh data            # 只跑数据（表已建好）
#   ./run_migration.sh verify          # 只跑一致性校验
#   ./run_migration.sh syncseq         # 停写后把序列对齐到源库当前值（切换窗口执行）
#   ./run_migration.sh cleanup         # 清理验收用例产生的测试数据
#   ./run_migration.sh alignseq        # 两侧序列同时重置到 max(pk)+1（仅对比验收用，禁止生产执行）
#   ./run_migration.sh reset           # 只重建空库
#
# 依赖环境变量（均有默认值，按需覆盖）：
#   ORA_URL / ORA_USER / ORA_PASS
#   OG_URL  / OG_USER  / OG_PASS
#   META_DIR  元数据目录（SchemaExtractor 输出）
#   DDL_DIR   ora2og.py 生成的 DDL 目录
#   OG_CONTAINER  openGauss 容器名（用于 gsql 执行）
#   WORKDIR   运行产物目录
# =============================================================================
set -Eeuo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"

ORA_URL=${ORA_URL:-"jdbc:oracle:thin:@//127.0.0.1:1521/XE"}
ORA_USER=${ORA_USER:-RVSYSTEM}
ORA_PASS=${ORA_PASS:-password123}
OG_PORT=${OG_PORT:-5432}
OG_URL=${OG_URL:-"jdbc:postgresql://127.0.0.1:${OG_PORT}/rvsystem?currentSchema=rvsystem"}
OG_USER=${OG_USER:-rvsystem}
OG_PASS=${OG_PASS:-'RvSystem_Og#2024'}
OG_CONTAINER=${OG_CONTAINER:-og7}
META_DIR=${META_DIR:-"$ROOT_DIR/meta"}
DDL_DIR=${DDL_DIR:-"$ROOT_DIR/opengauss/generated"}
WORKDIR=${WORKDIR:-"$ROOT_DIR/../../_db/run"}
JAR="$ROOT_DIR/tools/data-migrator/target/data-migrator.jar"

mkdir -p "$WORKDIR"
LOG="$WORKDIR/migration-$(date +%Y%m%d-%H%M%S).log"
exec > >(tee -a "$LOG") 2>&1

say() { printf '\n\033[1;36m== %s ==\033[0m\n' "$*"; }
die() { printf '\033[1;31m[FAIL] %s\033[0m\n' "$*" >&2; exit 1; }

# openGauss 侧统一用容器内 gsql 执行，避免宿主机缺少客户端
og_sql() {
  local file=$1
  docker cp "$file" "$OG_CONTAINER:/tmp/_mig.sql" >/dev/null
  docker exec -u omm "$OG_CONTAINER" bash -lc \
    "export GAUSSHOME=/usr/local/opengauss; export LD_LIBRARY_PATH=\$GAUSSHOME/lib; export PATH=\$GAUSSHOME/bin:\$PATH; \
     gsql -d rvsystem -p $OG_PORT -h 127.0.0.1 -U $OG_USER -W '$OG_PASS' -v ON_ERROR_STOP=1 -f /tmp/_mig.sql"
}

og_exec() {
  docker exec -u omm "$OG_CONTAINER" bash -lc \
    "export GAUSSHOME=/usr/local/opengauss; export LD_LIBRARY_PATH=\$GAUSSHOME/lib; export PATH=\$GAUSSHOME/bin:\$PATH; \
     gsql -d postgres -p $OG_PORT -c \"$1\""
}

# 只取标量结果：-At 去掉表头与 "(N rows)"，避免用 grep 判断时被行数统计误匹配
og_scalar() {
  docker exec -u omm "$OG_CONTAINER" bash -lc \
    "export GAUSSHOME=/usr/local/opengauss; export LD_LIBRARY_PATH=\$GAUSSHOME/lib; export PATH=\$GAUSSHOME/bin:\$PATH; \
     gsql -d postgres -p $OG_PORT -At -c \"$1\"" 2>/dev/null | tr -d '[:space:]'
}

db_exists() {
  [ "$(og_scalar "SELECT count(*) FROM pg_database WHERE datname='rvsystem';")" = "1" ]
}

reset_db() {
  say "重置 openGauss 目标库 rvsystem"
  # 目标应用连着库时，连接池会在 terminate 后立刻重连，删库永远失败。
  # 因此先执行 STOP_APP_CMD（由调用方给出停应用命令），没有则跳过。
  if [ -n "${STOP_APP_CMD:-}" ]; then
    say "停止目标应用（STOP_APP_CMD）"
    eval "$STOP_APP_CMD" >/dev/null 2>&1 || true
    sleep 3
  fi
  local i
  for i in 1 2 3 4 5; do
    og_exec "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname='rvsystem' AND pid <> pg_backend_pid();" >/dev/null 2>&1 || true
    sleep 2
    og_exec "DROP DATABASE IF EXISTS rvsystem;" >/dev/null 2>&1 || true
    if ! db_exists; then break; fi
    echo "[reset] 第 $i 次删除失败，踢会话后重试"
    sleep 3
  done
  if db_exists; then die "无法删除 rvsystem 库：仍有会话占用，请先停掉应用实例"; fi
  # 全新容器里只有初始用户，业务角色需要先建出来，否则 CREATE DATABASE ... OWNER 会失败
  if [ "$(og_scalar "SELECT count(*) FROM pg_roles WHERE rolname='$OG_USER';")" != "1" ]; then
    say "创建业务角色 $OG_USER"
    og_exec "CREATE ROLE $OG_USER WITH LOGIN PASSWORD '$OG_PASS' SYSADMIN;" \
      || die "创建角色 $OG_USER 失败（检查密码是否满足复杂度要求）"
  fi
  og_exec "CREATE DATABASE rvsystem WITH ENCODING='UTF8' DBCOMPATIBILITY='A' OWNER=$OG_USER;"
  local f="$WORKDIR/_init.sql"
  cat > "$f" <<SQL
CREATE SCHEMA IF NOT EXISTS rvsystem AUTHORIZATION $OG_USER;
GRANT USAGE, CREATE ON SCHEMA rvsystem TO $OG_USER;
SQL
  og_sql "$f"
  echo "[reset] done"
}

run_schema_pre() {
  say "创建前置对象（schema / DUAL）"
  og_sql "$DDL_DIR/00_pre.sql"
  say "创建序列"
  og_sql "$DDL_DIR/01_sequences.sql"
  say "创建表"
  og_sql "$DDL_DIR/02_tables.sql"
}

run_data() {
  say "装载数据（Oracle -> openGauss，JDBC 批量）"
  java -cp "$JAR" com.rvsystem.migration.DataMigrator migrate \
    --ora "$ORA_URL" --ora-user "$ORA_USER" --ora-pass "$ORA_PASS" \
    --og "$OG_URL" --og-user "$OG_USER" --og-pass "$OG_PASS" \
    --meta "$META_DIR" --table-list "$DDL_DIR/tables.list" --out "$WORKDIR/rowcount.tsv" 2>&1 | grep -v "INFO:" | grep -v "^Dec "
}

run_schema_post() {
  say "创建主键 / 唯一约束"
  og_sql "$DDL_DIR/03_constraints_pk_uk.sql"
  say "创建索引"
  og_sql "$DDL_DIR/04_indexes.sql"
  say "创建外键"
  og_sql "$DDL_DIR/05_constraints_fk.sql"
  say "创建 CHECK 约束"
  og_sql "$DDL_DIR/06_constraints_check.sql"
  say "写入注释"
  og_sql "$DDL_DIR/07_comments.sql"
  say "装载数据字典对象元数据（源库创建时间快照）"
  og_sql "$ROOT_DIR/opengauss/12_dict_object_meta.sql"
  say "创建 Oracle 数据字典兼容视图"
  og_sql "$ROOT_DIR/opengauss/10_oracle_dict_compat.sql"
  say "创建 Oracle 兼容函数"
  og_sql "$ROOT_DIR/opengauss/11_compat_functions.sql"
  say "序列对齐"
  og_sql "$DDL_DIR/09_sync_sequences.sql"
  say "收集统计信息"
  og_sql "$DDL_DIR/08_analyze.sql"
}

# 切换窗口专用：把 openGauss 序列对齐到源库当前值（须在停写后执行）
run_syncseq() {
  say "序列对齐（以源库 last_number 为准）"
  java -cp "$JAR" com.rvsystem.migration.DataMigrator syncseq \
    --ora "$ORA_URL" --ora-user "$ORA_USER" --ora-pass "$ORA_PASS" \
    --og "$OG_URL" --og-user "$OG_USER" --og-pass "$OG_PASS" 2>&1 | grep -v "INFO:" | grep -v "^Dec "
}

# 对比验收专用：两侧序列归零，保证新增记录在两端拿到相同主键
run_alignseq() {
  say "双侧序列归零（max(pk)+1）"
  java -cp "$JAR" com.rvsystem.migration.DataMigrator alignseq \
    --ora "$ORA_URL" --ora-user "$ORA_USER" --ora-pass "$ORA_PASS" \
    --og "$OG_URL" --og-user "$OG_USER" --og-pass "$OG_PASS" \
    --meta "$META_DIR" 2>&1 | grep -v "INFO:" | grep -v "^Dec "
}

# 清理验收用例产生的测试数据（两端同口径）
run_cleanup() {
  say "清理测试数据"
  java -cp "$JAR" com.rvsystem.migration.DataMigrator cleanup \
    --ora "$ORA_URL" --ora-user "$ORA_USER" --ora-pass "$ORA_PASS" \
    --og "$OG_URL" --og-user "$OG_USER" --og-pass "$OG_PASS" 2>&1 | grep -v "INFO:" | grep -v "^Dec "
}

run_verify() {
  say "逐表一致性校验（行数 + 内容哈希）"
  java -cp "$JAR" com.rvsystem.migration.DataMigrator verify \
    --ora "$ORA_URL" --ora-user "$ORA_USER" --ora-pass "$ORA_PASS" \
    --og "$OG_URL" --og-user "$OG_USER" --og-pass "$OG_PASS" \
    --meta "$META_DIR" --table-list "$DDL_DIR/tables.list" --out "$WORKDIR/verify-report.json" 2>&1 | grep -v "INFO:" | grep -v "^Dec "
}

CMD=${1:-all}
case "$CMD" in
  reset)  reset_db ;;
  schema) run_schema_pre; run_schema_post ;;
  data)   run_data ;;
  verify) run_verify ;;
  syncseq) run_syncseq ;;
  alignseq) run_alignseq ;;
  cleanup) run_cleanup ;;
  all)
    reset_db
    run_schema_pre
    run_data
    run_schema_post
    run_syncseq
    run_verify
    say "迁移完成，日志：$LOG"
    ;;
  *) die "未知子命令：$CMD（可用：all|reset|schema|data|verify|syncseq|alignseq|cleanup）" ;;
esac
