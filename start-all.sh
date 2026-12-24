#!/usr/bin/env bash
# ============================================================
# 智慧零售平台 · 一键启动脚本
# ------------------------------------------------------------
# 用法：
#   ./start-all.sh              # 启动 Nacos + 全部 10 个微服务
#   ./start-all.sh nacos        # 只启动 Nacos
#   ./start-all.sh behav mkt    # 只启动指定服务（按服务名）
#   ./start-all.sh stop         # 停止所有由本脚本启动的服务
#   ./start-all.sh status       # 查看各服务健康状态
#
# 日志输出到 logs/ 目录，每个服务一个文件。
# ============================================================
set -u

BASE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG_DIR="$BASE_DIR/logs"
PID_DIR="$BASE_DIR/.pids"
mkdir -p "$LOG_DIR" "$PID_DIR"

# ---------- 颜色 ----------
RED='\033[0;31m'; GREEN='\033[0;32m'; YELLOW='\033[1;33m'; BLUE='\033[0;34m'; NC='\033[0m'

info()  { echo -e "${BLUE}[INFO]${NC} $*"; }
ok()    { echo -e "${GREEN}[ OK ]${NC} $*"; }
warn()  { echo -e "${YELLOW}[WARN]${NC} $*"; }
error() { echo -e "${RED}[FAIL]${NC} $*"; }

# ---------- 服务清单：名称|工作目录|模块路径|端口 ----------
SERVICES=(
  "nacos|center_nacos|nacos-register|8848"
  "behav|learning_pig_weifuwu|behav/behav-biz|8010"
  "mkt|learning_pig_weifuwu|mkt/mkt-biz|8030"
  "sys|number_a|sys/sys-biz|8040"
  "bi|number_a|bi/bi-biz|8050"
  "prod|number_b|prod/prod-biz|8060"
  "inv|number_b|inv/inv-biz|8070"
  "order|number_c|order/order-biz|8080"
  "member|number_c|member/member-biz|8090"
  "store|number_d|store/store-biz|8100"
  "scm|number_d|scm/scm-biz|8110"
)

get_service() {
  local name="$1"
  for entry in "${SERVICES[@]}"; do
    IFS='|' read -r n dir mod port <<< "$entry"
    if [[ "$n" == "$name" ]]; then
      echo "$dir|$mod|$port"
      return 0
    fi
  done
  return 1
}

# ---------- 启动单个服务 ----------
start_one() {
  local name="$1"
  local config
  config=$(get_service "$name") || { error "未知服务: $name"; return 1; }
  IFS='|' read -r dir mod port <<< "$config"

  local workdir="$BASE_DIR/$dir"
  local pidfile="$PID_DIR/$name.pid"
  local logfile="$LOG_DIR/$name.log"

  # 已在运行？
  if [[ -f "$pidfile" ]] && kill -0 "$(cat "$pidfile")" 2>/dev/null; then
    warn "$name 已在运行 (PID $(cat "$pidfile"))，跳过"
    return 0
  fi

  if [[ ! -d "$workdir" ]]; then
    error "$name: 目录不存在 $workdir"
    return 1
  fi

  info "启动 $name （$dir/$mod，端口 $port）..."
  (
    cd "$workdir" || exit 1
    nohup mvn -pl "$mod" -am spring-boot:run > "$logfile" 2>&1 &
    echo $! > "$pidfile"
  )

  # 等待端口就绪（最多 90 秒）
  local waited=0
  while ! curl -s -o /dev/null "http://localhost:$port/actuator/health" 2>/dev/null \
    && ! curl -s -o /dev/null "http://localhost:$port" 2>/dev/null; do
    sleep 3
    waited=$((waited + 3))
    if [[ $waited -ge 90 ]]; then
      warn "$name 等待 90 秒未就绪，请查看日志: $logfile"
      return 1
    fi
  done
  ok "$name 已启动 (端口 $port，PID $(cat "$pidfile"))"
}

# ---------- 停止单个服务 ----------
stop_one() {
  local name="$1"
  local pidfile="$PID_DIR/$name.pid"

  if [[ ! -f "$pidfile" ]]; then
    warn "$name: 未找到 PID 文件（可能不是本脚本启动的）"
    return 0
  fi

  local pid
  pid=$(cat "$pidfile")
  if kill -0 "$pid" 2>/dev/null; then
    info "停止 $name (PID $pid)..."
    # 杀进程组（mvn spring-boot:run 会派生子 JVM）
    kill -- -"$pid" 2>/dev/null || kill "$pid" 2>/dev/null
    sleep 2
    kill -9 "$pid" 2>/dev/null
    ok "$name 已停止"
  else
    warn "$name: 进程 $pid 已不存在"
  fi
  rm -f "$pidfile"
}

# ---------- 查看状态 ----------
status_one() {
  local name="$1" port="$2"
  local pidfile="$PID_DIR/$name.pid"
  local running="✗"

  if [[ -f "$pidfile" ]] && kill -0 "$(cat "$pidfile")" 2>/dev/null; then
    running="✓"
  fi

  local health="—"
  if curl -s -m 2 -o /dev/null "http://localhost:$port/actuator/health" 2>/dev/null; then
    health="UP"
  elif curl -s -m 2 -o /dev/null "http://localhost:$port" 2>/dev/null; then
    health="响应(无health端点)"
  fi

  printf "  %-10s 端口 %-5s 进程 %s  健康: %s\n" "$name" "$port" "$running" "$health"
}

# ---------- 主逻辑 ----------
case "${1:-all}" in
  stop)
    info "停止所有服务..."
    for entry in "${SERVICES[@]}"; do
      IFS='|' read -r n _ _ _ <<< "$entry"
      stop_one "$n"
    done
    ;;
  status)
    echo "=== 服务状态 ==="
    for entry in "${SERVICES[@]}"; do
      IFS='|' read -r n _ _ p <<< "$entry"
      status_one "$n" "$p"
    done
    ;;
  all)
    info "启动 Nacos（等待就绪后再启微服务）..."
    start_one "nacos" || warn "Nacos 启动异常，微服务仍会继续尝试（fail-fast=false）"
    info "启动全部微服务..."
    for entry in "${SERVICES[@]}"; do
      IFS='|' read -r n _ _ _ <<< "$entry"
      [[ "$n" == "nacos" ]] && continue
      start_one "$n"
    done
    echo ""
    ok "全部完成！查看状态: ./start-all.sh status"
    echo "  Nacos 控制台: http://localhost:8080"
    echo "  日志目录: $LOG_DIR/"
    ;;
  *)
    # 启动指定服务列表
    for name in "$@"; do
      start_one "$name"
    done
    ;;
esac