#!/usr/bin/env bash
# =============================================================================
# 双库接口一致性验收
#
# 前置：Oracle 基线实例(8091) 与 openGauss 目标实例(8092) 均已启动，
#       且两侧数据来自同一次迁移（run_migration.sh all）。
#
# 流程：
#   1. 清理上一轮验收残留（两端同口径删除）
#   2. 两侧序列归零到 max(pk)+1
#      —— 只对目标库 syncseq 是不够的：Oracle 的 nextval 不随事务回滚，
#         一次失败写入就永久消耗一个号，两侧序列随即错位，
#         新增记录拿到的主键不同，接口返回自然对不上。
#   3. 跑只读用例集（不改数据，先跑避免受写用例影响）
#   4. 跑读写用例集（新增/修改/删除，逐条比对）
#   5. 再次清理并归零，让环境可重复执行
#
# 退出码：0 全部一致；1 存在差异（明细见 $OUT/report.json）
# =============================================================================
set -Eeuo pipefail
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$DIR/.." && pwd)"
OUT=${OUT:-/workspace/_db/parity}
BASE_A=${BASE_A:-http://127.0.0.1:8091}
BASE_B=${BASE_B:-http://127.0.0.1:8092}
export JAVA_HOME=${JAVA_HOME:-/root/.sdkman/candidates/java/8.0.514.0+1-tem}
export PATH="$JAVA_HOME/bin:$PATH"

reset_state() {
  echo "== 清理历史测试数据 =="
  bash "$DIR/run_migration.sh" cleanup 2>&1 | tail -2
  echo "== 双侧序列归零 =="
  bash "$DIR/run_migration.sh" alignseq 2>&1 | tail -2
}

reset_state

rc=0
echo "== 只读用例 =="
python3 "$ROOT/tools/api-parity/compare.py" --cases "$ROOT/tools/api-parity/cases.json" \
  --base-a "$BASE_A" --base-b "$BASE_B" --out "$OUT" || rc=1

echo "== 读写用例 =="
python3 "$ROOT/tools/api-parity/compare.py" --cases "$ROOT/tools/api-parity/cases-write.json" \
  --base-a "$BASE_A" --base-b "$BASE_B" --out "$OUT-write" || rc=1

# 收尾：还原到干净基线，保证脚本可重复执行
reset_state

if [ $rc -eq 0 ]; then
  echo "[PASS] 双库接口行为一致"
else
  echo "[FAIL] 存在差异，详见 $OUT/report.json 与 $OUT-write/report.json"
fi
exit $rc
