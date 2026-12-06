#!/usr/bin/env bash
# WSL 本地联调一键启停（openGauss 7.0 后端 + 依赖服务）
#
# 用法：
#   bash scripts/runtime.sh start      # 启动容器 + 后端 B（openGauss，8092）
#   bash scripts/runtime.sh start all  # 同时启动后端 A（Oracle 基线，8091）
#   bash scripts/runtime.sh stop       # 停止后端实例（不删容器）
#   bash scripts/runtime.sh status     # 查看容器 / 端口 / 实例状态
#   bash scripts/runtime.sh restart    # stop + start
#
# 说明：
# - 用 systemd-run 托管 JVM，避免 WSL 会话结束时进程被回收；
# - 两个实例共用同一份 jar，只有 profile / 数据源不同；
# - 账号密码仅用于本机联调，勿用于生产。
set -euo pipefail

REPO_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
JAR=${JAR:-"$REPO_DIR/target/ruoyi.jar"}
WORKDIR=${WORKDIR:-/home/dev/rvsystem-migration}
JAVA_OPTS=${JAVA_OPTS:-"-Xms256m -Xmx448m -XX:+UseSerialGC"}
UNIT_A=rvapp-a
UNIT_B=rvapp-b

CONTAINERS=(og7 redis-rv mongo-rv oracle11g)
PORTS=(15432 6380 27017 1521)

need_cmd() { command -v "$1" >/dev/null 2>&1 || { echo "缺少命令: $1" >&2; exit 1; }; }
need_cmd docker; need_cmd systemctl; need_cmd curl

check_jar() {
  [ -f "$JAR" ] || { echo "jar 不存在: $JAR（先 mvn package）" >&2; exit 1; }
}

start_containers() {
  echo "== 启动有状态容器 =="
  for c in "${CONTAINERS[@]}"; do
    if docker ps --format '{{.Names}}' | grep -qx "$c"; then
      echo "  [skip] $c 已运行"
    elif docker ps -a --format '{{.Names}}' | grep -qx "$c"; then
      docker start "$c" >/dev/null && echo "  [start] $c"
    else
      echo "  [warn] 容器 $c 不存在，请先按 db-migration/docs/05 创建" >&2
    fi
  done
}

wait_ports() {
  echo "== 等待端口就绪 =="
  for i in "${!CONTAINERS[@]}"; do
    local p=${PORTS[$i]} c=${CONTAINERS[$i]} n=0
    while [ $n -lt 30 ]; do
      if (echo > "/dev/tcp/127.0.0.1/$p") >/dev/null 2>&1; then
        echo "  [ok] $c:$p"; break
      fi
      n=$((n + 1)); sleep 1
    done
    [ $n -lt 30 ] || echo "  [warn] $c:$p 30s 内未就绪" >&2
  done
}

start_unit() {
  local unit=$1; shift
  if systemctl is-active --quiet "$unit" 2>/dev/null; then
    echo "  [skip] $unit 已运行"; return
  fi
  sudo -n systemd-run --unit="$unit" --collect --uid=dev --gid=dev \
    -p WorkingDirectory="$WORKDIR" \
    --setenv=HOME=/home/dev --setenv=LANG=C.UTF-8 \
    /usr/bin/java $JAVA_OPTS -jar "$JAR" "$@" >/dev/null
  echo "  [start] $unit"
}

start_backend() {
  echo "== 启动后端实例 =="
  mkdir -p "$WORKDIR/logs" "$WORKDIR/upload"
  start_unit "$UNIT_B" \
    --spring.profiles.active=opengauss,druid-opengauss \
    '--spring.datasource.druid.master.url=jdbc:postgresql://127.0.0.1:15432/rvsystem?currentSchema=rvsystem&ApplicationName=rvsystem' \
    --spring.redis.port=6380 \
    --ruoyi.profile="$WORKDIR/upload"

  if [ "${1:-}" = "all" ]; then
    start_unit "$UNIT_A" \
      --spring.profiles.active=oracle-local,druid-oracle-local \
      --spring.datasource.druid.master.url=jdbc:oracle:thin:@//127.0.0.1:1521/helowin \
      --spring.datasource.druid.master.username=RVSYSTEM \
      --spring.datasource.druid.master.password=oracle \
      --spring.redis.port=6380 \
      --ruoyi.profile="$WORKDIR/upload"
  fi

  echo "== 等待应用就绪 =="
  for n in $(seq 1 45); do
    code=$(curl -s -m 2 -o /dev/null -w '%{http_code}' http://127.0.0.1:8092/captchaImage 2>/dev/null || true)
    [ "$code" = "200" ] && { echo "  [ok] 8092 ready"; return; }
    sleep 1
  done
  echo "  [warn] 8092 45s 内未就绪，请检查 journalctl -u $UNIT_B" >&2
}

stop_backend() {
  echo "== 停止后端实例 =="
  sudo -n systemctl stop "$UNIT_A" "$UNIT_B" 2>/dev/null || true
  echo "  stopped"
}

status_all() {
  echo "== 容器 =="
  docker ps --format '{{.Names}}\t{{.Status}}\t{{.Ports}}' | grep -E '^(og7|redis-rv|mongo-rv|oracle11g)\s' || true
  echo "== 实例 =="
  for u in "$UNIT_A" "$UNIT_B"; do
    state=$(systemctl is-active "$u" 2>/dev/null | tail -1 || true)
    printf '  %s: %s\n' "$u" "${state:-inactive}"
  done
  echo "== 端口 =="
  for p in 1521 15432 27017 6380 8091 8092; do
    if (echo > "/dev/tcp/127.0.0.1/$p") >/dev/null 2>&1; then
      printf '  %-6s open\n' "$p"
    else
      printf '  %-6s closed\n' "$p"
    fi
  done
}

case "${1:-status}" in
  start)   check_jar; start_containers; wait_ports; start_backend "${2:-}" ;;
  stop)    stop_backend ;;
  restart) check_jar; stop_backend; start_containers; wait_ports; start_backend "${2:-}" ;;
  status)  status_all ;;
  *) echo "用法: $0 {start [all]|stop|status|restart [all]}" >&2; exit 2 ;;
esac
