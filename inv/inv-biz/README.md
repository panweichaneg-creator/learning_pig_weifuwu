# INV 库存管控微服务（组员B）

库存台账服务：出入库、下单预占（锁定/解锁）、台账流水、低库存预警。数据保存在进程内存中，重启后清空。入库前通过 Feign 调用组内 `prod-biz` 校验商品存在（PROD 不可达时降级放行）。

## 本地启动

在 `number_b` 目录执行：

```bash
mvn -pl inv/inv-biz -am spring-boot:run
```

默认端口 `8070`，可通过环境变量 `INV_SERVER_PORT` 修改。Swagger UI：`http://127.0.0.1:8070/swagger-ui/index.html`。

## 接口

| 方法 | 路径 | 用途 |
|---|---|---|
| POST | `/inv/stock/in` | 入库（无台账自动建档，写 IN 流水） |
| POST | `/inv/stock/out` | 出库（可用库存不足抛异常，扣减不为负） |
| POST | `/inv/stock/lock` | 锁定库存（下单预占，供 ORDER 调用） |
| POST | `/inv/stock/unlock` | 解锁库存（取消订单释放预占） |
| GET | `/inv/stock?skuId=` | 查询库存（quantity/lockedQuantity/可用数） |
| GET | `/inv/records?skuId=` | 查询台账流水 |
| GET | `/inv/alerts?threshold=10` | 低库存预警（可用库存 ≤ 阈值） |
| GET | `/inv/health` | 健康检查 |
| GET | `/demo/remote-prod-product/{id}` | 经 Feign 查 PROD 商品（连通性验证） |

出入库请求示例：

```json
{ "skuId": 1001, "quantity": 50, "reason": "采购入库" }
```

## 业务规则

- 可用库存 = `quantity − lockedQuantity`；出库/锁定不得使可用库存为负，违规抛 `BusinessException`（400）。
- 每次操作写台账流水（IN/OUT/LOCK/UNLOCK），含数量与原因。
- `Inventory.version` 为乐观锁字段；演示版由仓储层 synchronized + CAS 模拟，防超卖语义与 `@Version` 一致（真实 JPA 版本属里程碑四演进方向）。
- 入库前经 Feign 调 `GET /prod/products/{id}` 校验商品存在；PROD 不可达时降级放行。

## 实现边界（演示版说明）

- 内存存储，重启清空，无 MySQL/JPA。
- 无 JWT/RBAC 鉴权。
- 与 ORDER 的锁库存契约：`POST /inv/stock/lock`，body `{skuId, quantity, reason}`（组员C number_c 已按此实现）。