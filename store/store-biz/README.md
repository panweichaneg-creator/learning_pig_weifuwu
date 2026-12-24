# STORE 门店运营微服务（组员D）

门店域服务：门店档案、营业状态切换、交接班记录、门店库存台账。数据保存在进程内存中，重启后清空，预置 2 个演示门店。当前无外部强依赖（门店补货调拨 INV 属规划中）。

## 本地启动

在 `number_d` 目录执行：

```bash
mvn -pl store/store-biz -am spring-boot:run
```

默认端口 `8100`，可通过环境变量 `STORE_SERVER_PORT` 修改。Swagger UI：`http://127.0.0.1:8100/swagger-ui/index.html`。

> 本工程为课程演示版：未引入 nacos discovery starter（保持零私有依赖），application.yml 中的 nacos 配置块仅为与全组风格一致；IP/端口统一维护在 `number_d/network.properties`。

## 接口

| 方法 | 路径 | 用途 |
|---|---|---|
| POST | `/store/stores` | 创建门店（storeCode 唯一，状态默认 OPEN） |
| GET | `/store/stores?keyword=` | 门店列表（名称关键字过滤） |
| GET | `/store/stores/{id}` | 门店详情 |
| PUT | `/store/stores/{id}/status` | 切换营业状态（OPEN/CLOSED，已停业不能重复停业） |
| POST | `/store/stores/{id}/shifts` | 记录交接班（仅 OPEN 门店；开班/交班 + 当班现金） |
| GET | `/store/stores/{id}/shifts` | 交接班历史（时间倒序） |
| GET | `/store/stock?storeId=` | 门店库存列表（无台账 SKU 自动建档为 0） |
| PUT | `/store/stock/adjust` | 调整库存（delta 正入负出，调整后不得为负） |
| GET | `/store/health` | 健康检查 |

创建门店示例：

```json
{ "storeCode": "ST003", "name": "科技园店", "address": "南山区科技园路1号", "manager": "李四" }
```

交接班示例：

```json
{ "type": "CLOSE_SHIFT", "operator": "王五", "amount": 1280 }
```

库存调整示例：

```json
{ "storeId": 1, "skuId": 9001, "delta": -5 }
```

## 业务规则

- storeCode 全组唯一，重复创建拒绝。
- 门店状态机：`OPEN ⇄ CLOSED`；已停业不能重复停业；非营业门店拒绝记录交接班。
- 交接班类型仅 `OPEN_SHIFT` / `CLOSE_SHIFT`，当班现金非负。
- 库存调整 delta 为增量，调整后数量不得为负。

## 实现边界（演示版说明）

- 内存存储（ConcurrentHashMap），重启清空，无 MySQL/JPA。
- 门店库存为独立台账，与 INV 中心仓的调拨关系属规划中（见依赖文档）。
- 无 JWT/RBAC 鉴权（里程碑四范围）。