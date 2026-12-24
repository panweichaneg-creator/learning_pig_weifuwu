# MEMBER 会员管理微服务

此服务用于演示会员体系：会员档案、等级升级（按累计消费）、积分加减与流水。数据保存在进程内存中，重启服务后清空，预置了 3 个演示会员（user 1/2/3）。

## 本地启动

在项目根目录（number_c）执行：

```bash
mvn -pl member/member-biz -am spring-boot:run
```

默认端口 `8090`，可通过 `MEMBER_SERVER_PORT` 修改。

Swagger UI：`http://127.0.0.1:8090/swagger-ui/index.html`；OpenAPI JSON：`http://127.0.0.1:8090/v3/api-docs`。

## 接口

| 方法 | 路径 | 用途 |
|---|---|---|
| GET | `/member/profiles?userId=` | 按 userId 查会员，不存在自动注册普通会员（ORDER 读等级用） |
| POST | `/member/profiles` | 手动建档（初始 NORMAL、0 积分） |
| GET | `/member/profiles/{id}` | 按主键 id 查会员详情 |
| PUT | `/member/profiles/{memberId}/level` | 升级等级：按累计消费重算，只升不降（路径参数为 memberId，如 M0001） |
| POST | `/member/points/add` | 加积分并记流水 |
| POST | `/member/points/deduct` | 扣积分并记流水（余额不足报错） |
| GET | `/member/points/records?memberId=` | 查询会员积分流水 |
| GET | `/member/profiles/page?page=&size=` | 分页查询会员列表 |
| GET | `/member/health` | 健康检查 |

### 示例请求

手动建档：

```json
POST /member/profiles
{ "userId": 100 }
```

加积分：

```json
POST /member/points/add
{ "memberId": "M0004", "points": 100, "reason": "下单赠分" }
```

扣积分：

```json
POST /member/points/deduct
{ "memberId": "M0004", "points": 30, "reason": "积分兑换" }
```

### 等级规则

| 等级 | 累计消费阈值 |
|---|---|
| NORMAL 普通会员 | < 1000 |
| SILVER 银卡会员 | ≥ 1000 |
| GOLD 金卡会员 | ≥ 5000 |
| PLATINUM 铂金会员 | ≥ 20000 |

## Nacos 配置

`application.yml` 预留了 nacos discovery 配置块（`fail-fast: false`），当前**未引入** nacos-discovery starter，纯占位不影响启动。接入注册中心时补 `spring-cloud-starter-alibaba-nacos-discovery` 依赖即可；IP/端口统一从根目录 `network.properties` 过滤替换。

## 文档

- [用例图-ORDER与MEMBER.md](../../用例图-ORDER与MEMBER.md)
- [依赖关系图与说明-ORDER与MEMBER.md](../../依赖关系图与说明-ORDER与MEMBER.md)

## 当前实现边界

- 会员与积分流水只保存在内存中，重启即清空；没有数据库表。
- `totalSpent` 通过 `MemberService.addSpent` 入账（预留 ORDER 支付成功后回调加消费），未接自动钩子。
- 等级只升不降；扣积分不含过期清零任务。
- 未启用鉴权，接口无 Token，仅限可信网络演示使用。