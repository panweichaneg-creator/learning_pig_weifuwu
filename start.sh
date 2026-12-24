#!/usr/bin/env bash
# number_c 本地快速启动（SYS + BI）
set -u
BASE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG_DIR="$BASE_DIR/logs"; PID_DIR="$BASE_DIR/.pids"
mkdir -p "$LOG_DIR" "$PID_DIR"
GREEN='\033[0;32m'; YELLOW='\033[1;33m'; NC='\033[0m'
info() { echo -e "\033[0;34m[INFO]\033[0m $*"; }
ok()   { echo -e "$GREEN[ OK ]$NC $*"; }
warn() { echo -e "$YELLOW[WARN]$NC $*"; }

SERVICES=("order|order/order-biz|8080" "member/member-biz|8090")

start_one() {
  local name="$1" mod="$2" port="$3"
  local pidfile="$PID_DIR/$name.pid" logfile="$LOG_DIR/$name.log"
  if [[ -f "$pidfile" ]] && kill -0 "$(cat "$pidfile")" 2>/dev/null; then
    warn "$name 已在运行，跳过"; return 0
  fi
  info "启动 $name (端口 $port)..."
  ( cd "$BASE_DIR" && nohup mvn -pl "$mod" -am spring-boot:run > "$logfile" 2>&1 & echo $! > "$pidfile" )
  local waited=0
  while ! curl -s -m 2 -o /dev/null "http://localhost:$port" 2>/dev/null; do
    sleep 3; waited=$((waited+3))
    [[ $waited -ge 90 ]] && { warn "$name 90秒未就绪，看日志: $logfile"; return 1; }
  done
  ok "$name 已启动 (PID $(cat "$pidfile"))"
}

stop_one() {
  local name="$1" pidfile="$PID_DIR/$name.pid"
  [[ ! -f "$pidfile" ]] && { warn "$name: 无PID文件"; return 0; }
  local pid=$(cat "$pidfile")
  if kill -0 "$pid" 2>/dev/null; then
    kill -- -"$pid" 2>/dev/null || kill "$pid" 2>/dev/null; sleep 2; kill -9 "$pid" 2>/dev/null
    ok "$name 已停止"
  else warn "$name: 进程已不存在"; fi
  rm -f "$pidfile"
}

case "${1:-all}" in
  stop) for e in "${SERVICES[@]}"; do IFS='|' read -r n m p <<< "$e"; stop_one "$n"; done ;;
  status)
    echo "=== number_c 服务状态 ==="
    for e in "${SERVICES[@]}"; do
      IFS='|' read -r n m p <<< "$e"
      run="✗"; [[ -f "$PID_DIR/$n.pid" ]] && kill -0 "$(cat "$PID_DIR/$n.pid")" 2>/dev/null && run="✓"
      health="—"; curl -s -m 2 -o /dev/null "http://localhost:$p" 2>/dev/null && health="UP"
      printf "  %-8s :%-5s %s  %s\n" "$n" "$p" "$run" "$health"
    done ;;
  all) for e in "${SERVICES[@]}"; do IFS='|' read -r n m p <<< "$e"; start_one "$n" "$m" "$p"; done; ok "全部启动完成"; echo "日志: $LOG_DIR/" ;;
  *) info "用法: ./start.sh [all|stop|status]" ;;
esac
