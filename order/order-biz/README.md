# ORDER 订单交易微服务

此服务用于演示订单交易：下单、状态机流转（待支付→已支付→已发货→已完成/取消）。数据保存在进程内存中，重启清空。下单流程通过 Feign **可选**调用 MEMBER（读会员等级）、INV（锁库存）、MKT（核销优惠券）——任一外部服务不可达时自动降级跳过，核心链路不依赖外部服务也能跑通。

## 本地启动

在项目根目录（number_c）执行：

```bash
mvn -pl order/order-biz -am spring-boot:run
```

默认端口 `8080`，可通过 `ORDER_SERVER_PORT` 修改。

Swagger UI：`http://127.0.0.1:8080/swagger-ui/index.html`；OpenAPI JSON：`http://127.0.0.1:8080/v3/api-docs`。

## 接口

| 方法 | 路径 | 用途 |
|---|---|---|
| POST | `/order/orders` | 创建订单（PENDING_PAYMENT） |
| GET | `/order/orders?userId=` | 按 userId 查订单列表 |
| GET | `/order/orders/{id}` | 查订单详情（含明细行） |
| POST | `/order/orders/{id}/pay` | 支付：PENDING_PAYMENT → PAID |
| POST | `/order/orders/{id}/ship` | 发货：PAID → SHIPPED |
| POST | `/order/orders/{id}/complete` | 确认收货：SHIPPED → COMPLETED |
| POST | `/order/orders/{id}/cancel` | 取消：仅 PENDING_PAYMENT 可取消 |
| GET | `/order/health` | 健康检查 |
| GET | `/demo/remote-member/{userId}` | Feign 连通性：调 MEMBER 档案接口 |

### 示例请求

创建订单：

```json
POST /order/orders
{
  "userId": 1,
  "items": [
    { "skuId": "SKU-001", "price": 5000, "quantity": 2, "productName": "示例商品" },
    { "skuId": "SKU-002", "price": 1500, "quantity": 1 }
  ],
  "couponId": null
}
```

返回（订单号规则 `ORD + yyyyMMdd + 6位流水`）：

```json
{
  "id": 1,
  "orderNo": "ORD20261220000001",
  "userId": 1,
  "status": "PENDING_PAYMENT",
  "totalAmount": 11500,
  "couponId": null,
  "createdAt": "2026-12-20T11:00:00Z"
}
```

## Feign 依赖与降级策略

| 目标 | 客户端 | 接口 | 环境变量（直连） |
|---|---|---|---|
| MEMBER | `RemoteMemberService` | `GET /member/profiles?userId=` | `MEMBER_BIZ_URL=http://127.0.0.1:8090` |
| INV | `RemoteInvStockService` | `POST /inv/stock/lock` body `{skuId, quantity}` | `INV_BIZ_URL`（组员B） |
| MKT | `RemoteMktCouponService` | `POST /mkt/coupons/{id}/use` | `MKT_BIZ_URL=http://127.0.0.1:8030`（组员E） |

- url 为空时按服务名走 Nacos 发现（当前未接 starter，演示建议直连）。
- 三个客户端都通过 `ObjectProvider` 可选注入：Bean 不存在时降级为 null，下单/取消链路照常执行。
- INV/MKT 返回 4xx/5xx 时 Feign 抛异常，下单中止（券核销失败=不下单；锁库存失败=不下单）。

## Nacos 配置

`application.yml` 预留 nacos discovery 配置块（`fail-fast: false`），当前未引入 starter，纯占位。IP/端口从根目录 `network.properties` 过滤替换。

## 文档

- [用例图-ORDER与MEMBER.md](../../用例图-ORDER与MEMBER.md)
- [依赖关系图与说明-ORDER与MEMBER.md](../../依赖关系图与说明-ORDER与MEMBER.md)

## 当前实现边界

- 订单只保存在内存中，重启即清空；没有数据库表。
- 支付为模拟回调（`/pay` 直接置 PAID），无真实支付渠道对接。
- 取消订单的"解锁库存"以负数量调用 `lock` 接口表达（契约需与组员B确认，见依赖文档）。
- 券核销未传 userId 做归属校验（MKT 当前也不校验），跨组对齐项。
- 未启用鉴权，接口无 Token，仅限可信网络演示使用。