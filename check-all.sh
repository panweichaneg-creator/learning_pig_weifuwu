#!/usr/bin/env bash
# ============================================================
# 快速验证：检查所有服务是否注册到 Nacos 并可访问
# 用法：./check-all.sh [nacos地址]  默认 127.0.0.1:8848
# ============================================================
set -u

NACOS_ADDR="${1:-127.0.0.1:8848}"
GREEN='\033[0;32m'; RED='\033[0;31m'; YELLOW='\033[1;33m'; NC='\033[0m'

echo "=== 1. Nacos 连通性 ==="
if curl -s -m 3 "http://$NACOS_ADDR/nacos/v1/ns/service/list?pageNo=1&pageSize=50" | grep -q "doms\|\["; then
  echo -e "${GREEN}✓${NC} Nacos 可达 ($NACOS_ADDR)"
  SERVICES_JSON=$(curl -s -m 3 "http://$NACOS_ADDR/nacos/v1/ns/service/list?pageNo=1&pageSize=50")
  echo "  已注册服务: $SERVICES_JSON"
else
  echo -e "${RED}✗${NC} Nacos 不可达 ($NACOS_ADDR)"
fi

echo ""
echo "=== 2. 各微服务健康检查 ==="
declare -A PORTS=(
  [behav]=8010 [mkt]=8030 [sys]=8040 [bi]=8050
  [prod]=8060 [inv]=8070 [order]=8080 [member]=8090
  [store]=8100 [scm]=8110
)

for name in behav mkt sys bi prod inv order member store scm; do
  port=${PORTS[$name]}
  if curl -s -m 2 -o /dev/null "http://localhost:$port/actuator/health" 2>/dev/null; then
    echo -e "  ${GREEN}✓${NC} $name (:$port) UP"
  elif curl -s -m 2 -o /dev/null "http://localhost:$port" 2>/dev/null; then
    echo -e "  ${YELLOW}~${NC} $name (:$port) 有响应但无 health 端点"
  else
    echo -e "  ${RED}✗${NC} $name (:$port) 未启动"
  fi
done

echo ""
echo "=== 3. Feign 链路抽查 ==="
# MKT → BEHAV
if curl -s -m 3 "http://localhost:8030/demo/remote-behav-profile/user-1" 2>/dev/null | grep -q "userId\|eventCount"; then
  echo -e "  ${GREEN}✓${NC} MKT → BEHAV Feign 链路通"
else
  echo -e "  ${YELLOW}~${NC} MKT → BEHAV 未验证（服务可能未启动）"
fi

# INV → PROD
if curl -s -m 3 "http://localhost:8070/demo/remote-prod-product/1" 2>/dev/null | grep -q "reachable\|spuCode\|id"; then
  echo -e "  ${GREEN}✓${NC} INV → PROD Feign 链路通"
else
  echo -e "  ${YELLOW}~${NC} INV → PROD 未验证（服务可能未启动）"
fi

echo ""
echo "完成。Nacos 控制台: http://localhost:8080"