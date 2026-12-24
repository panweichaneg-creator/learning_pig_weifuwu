# MKT 营销活动微服务

此服务用于演示营销活动管理：优惠券活动的创建、发放、定向投放与核销。活动与券数据保存在进程内存中，重启服务后会清空。定向发券通过 Feign 和 Nacos 调用组内 `behav-biz` 查询用户行为画像。

## 本地启动

在项目根目录执行：

```powershell
mvn -pl mkt/mkt-biz -am spring-boot:run
```

默认端口为 `8030`，可通过 `MKT_SERVER_PORT` 修改。

Swagger UI：`http://127.0.0.1:8030/swagger-ui/index.html`；OpenAPI JSON：`http://127.0.0.1:8030/v3/api-docs`。MKT 注册到 Nacos 供服务发现，但 Swagger UI 仍通过上述地址直连查看。

## 接口

| 方法 | 路径 | 用途 |
|---|---|---|
| POST | `/mkt/campaigns` | 创建营销活动 |
| GET | `/mkt/campaigns` | 查询全部营销活动 |
| GET | `/mkt/campaigns/{id}` | 查询活动详情 |
| POST | `/mkt/coupons/issue` | 向用户发放优惠券（不校验行为定向） |
| POST | `/mkt/coupons/targeted-issue` | 按用户行为画像定向发券（依赖 BEHAV） |
| GET | `/mkt/coupons?userId=user-1` | 查询用户优惠券，userId 为空返回全部 |
| POST | `/mkt/coupons/{id}/use` | 核销优惠券（模拟下单使用，供 ORDER 调用） |
| GET | `/mkt/health` | 健康检查 |
| GET | `/demo/remote-behav-profile/{userId}` | 通过 Feign 查询 BEHAV 用户画像（连通性验证） |

创建活动示例：

```json
{
  "name": "加购转化券",
  "couponType": "FULL_REDUCE",
  "amount": 10,
  "threshold": 50,
  "totalQuota": 100,
  "targetEventTypes": ["ADD_TO_CART"]
}
```

发券示例：

```json
{
  "userId": "user-1",
  "campaignId": 1
}
```

### BEHAV / Nacos 配置

MKT 通过 `RemoteBehaviorProfileService` 调用 `behav-biz`：

- 默认通过 Nacos 服务名发现（与 BEHAV 注册同一 namespace/group）。
- 也可设置 `BEHAV_BIZ_URL=http://127.0.0.1:8010` 直连，绕过服务发现。
- Nacos 不可达时 MKT 仍可启动并提供本地 HTTP 接口；定向发券与 `/demo/remote-behav-profile` 不可用，普通发券不受影响。
- 部署时必须把 `MKT_DISCOVERY_IP` 设置为运行 MKT 的宿主机局域网 IP，确保 Nacos 中注册的实例能被其他组员（如 ORDER）访问。

## 文档

- [用例图-MKT与BEHAV.md](docs/用例图-MKT与BEHAV.md)：业务用例图与用例说明
- [依赖关系图与说明-MKT与BEHAV.md](docs/依赖关系图与说明-MKT与BEHAV.md)：依赖总图、依赖说明与对齐清单

## 当前实现边界

- 活动与券只保存在内存中，服务进程重启后数据清空；没有数据库表。
- 没有发券配额扣减的并发控制（演示用），生产需加乐观锁或分布式锁。
- 核销接口未校验券归属用户，ORDER 接入时需补充 userId 匹配校验。
- 没有活动有效期、券过期自动任务；`CouponStatus.EXPIRED` 预留但未启用。
- MKT 没有启用 PIG Resource Server，接口不要求登录 Token，仅限可信网络使用。