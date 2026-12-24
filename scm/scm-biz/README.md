# SCM 供应链微服务（组员D）

供应链域服务：供应商档案、采购单全生命周期（创建→审批→收货验收/取消）、验收记录。数据保存在进程内存中，重启后清空。通过 Feign **可选**调用组内 `store-biz`（到货门店校验）与 `prod-biz`（商品主数据校验）——任一外部服务不可达时自动降级跳过，采购核心链路不依赖外部服务也能跑通。

## 本地启动

在 `number_d` 目录执行：

```bash
mvn -pl scm/scm-biz -am spring-boot:run
```

默认端口 `8110`，可通过环境变量 `SCM_SERVER_PORT` 修改。Swagger UI：`http://127.0.0.1:8110/swagger-ui/index.html`。

## 接口

| 方法 | 路径 | 用途 |
|---|---|---|
| POST | `/scm/suppliers` | 创建供应商（supplierCode 唯一，如 SUP001） |
| GET | `/scm/suppliers` | 供应商列表 |
| GET | `/scm/suppliers/{id}` | 供应商详情 |
| POST | `/scm/purchase-orders` | 创建采购单（校验明细非空，计算总额，状态 PENDING） |
| GET | `/scm/purchase-orders?supplierId=&status=` | 采购单列表（组合过滤） |
| GET | `/scm/purchase-orders/{id}` | 采购单详情（含明细与验收记录） |
| POST | `/scm/purchase-orders/{id}/approve` | 审批：PENDING → APPROVED |
| POST | `/scm/purchase-orders/{id}/receive` | 收货验收：APPROVED → RECEIVED，写验收记录 |
| POST | `/scm/purchase-orders/{id}/cancel` | 取消：仅 PENDING 可取消 |
| GET | `/scm/health` | 健康检查 |
| GET | `/demo/remote-store/{id}` | Feign 连通性：调 STORE 门店接口 |

创建供应商示例：

```json
{ "supplierCode": "SUP002", "name": "华南饮料供应商", "contact": "赵六", "phone": "13900000000" }
```

创建采购单示例：

```json
{
  "supplierId": 1,
  "items": [
    { "skuId": 9001, "productName": "矿泉水550ml", "quantity": 100, "unitPrice": 120 },
    { "skuId": 9002, "productName": "饼干礼盒", "quantity": 50, "unitPrice": 3500 }
  ]
}
```

## 业务规则

- poNo 自动生成：`PO + yyyyMMdd + 4位流水号`（进程内计数，重启归零）。
- 采购单状态机：`PENDING → APPROVED → RECEIVED`，或 `PENDING → CANCELLED`；非法流转抛异常（如 PENDING 直接收货、已审批再取消被拒绝）。
- 收货验收人不能为空；验收成功写 ReceiptRecord 并把采购单置为 RECEIVED。
- 总额 = Σ(quantity × unitPrice)，创建时固化。

## 实现边界（演示版说明）

- 内存存储，重启清空，无 MySQL/JPA。
- 收货后通知 INV 入库当前为 Feign 占位 + 日志；与组员B确认契约后启用 `POST /inv/stock/in`。
- 无 JWT/RBAC 鉴权。