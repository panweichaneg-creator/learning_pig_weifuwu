# 发给组员：调用 BEHAV 用户行为微服务接口说明

> 适用范围：需要采集用户浏览、点击、搜索、加购等行为，或查询简单用户行为画像的服务。
> 本文依据当前 `behav-biz` 实现整理。该服务为课程演示版本，行为数据保存在内存中；BI 联调接口通过 Nacos + Feign 调用组内 `bi-biz`。

---

## 一、先发给组员的一段话（可直接复制）

> 用户行为服务名为 `behav-biz`，默认端口 `8010`，可通过 HTTP 调用。
> 本机开发时使用 `http://127.0.0.1:8010`；同一 Docker Compose 网络内使用 `http://behav-biz:8010`。
> 服务通过 `BI_NACOS_ADDR` 注册到统一 Nacos（默认 `10.38.172.216:8848`），namespace 为 `public`、group 为 `DEFAULT_GROUP`。启动前必须把 `BEHAV_DISCOVERY_IP` 设置为运行 BEHAV 的宿主机局域网 IP。Nacos 不可达时，BEHAV 本地 HTTP 接口仍可启动，但服务发现及 BI 联调不可用。
> 接口不需要 Token。行为数据保存在进程内存中，服务重启后会清空；不要把它当作正式数据库或生产级用户画像服务。

---

## 二、服务与网络信息

| 项目 | 当前配置 |
|---|---|
| 服务名 | `behav-biz` |
| 服务端口 | `8010`，可通过 `SERVER_PORT` 修改 |
| 服务内接口路径 | `/behav/events`、`/behav/profiles/**`、`/behav/health` |
| 本机访问 | `http://127.0.0.1:8010` |
| Docker Compose 网络访问 | `http://behav-biz:8010` |
| Nacos 地址 | `10.38.172.216:8848`，可通过 `BI_NACOS_ADDR` 覆盖 |
| Nacos Namespace / Group | `public` / `DEFAULT_GROUP` |
| Nacos 注册 IP | 通过 `BEHAV_DISCOVERY_IP` 设置为宿主机局域网 IP |
| Swagger UI | `http://127.0.0.1:8010/swagger-ui/index.html` |
| OpenAPI JSON | `http://127.0.0.1:8010/v3/api-docs` |
| 数据存储 | 进程内存，重启或容器重建后清空 |
| BI 依赖 | 仅 `/demo/remote-bi-*` 联调接口需要 Nacos 和 `bi-biz` |

通过 Compose 启动后，端口映射为主机 `8010` 到容器 `8010`。BEHAV 的服务发现地址必须是宿主机可达 IP，不能使用容器 IP 或 `127.0.0.1`。

---

## 三、鉴权与响应格式

### 鉴权

- 当前服务没有配置登录认证或 Token 校验，接口可直接调用。
- 这只是课程演示设置，不代表接口已完成调用方身份授权。不要将端口直接暴露到不可信公网。
- BI Feign 客户端使用 `@NoToken`。BEHAV 没有启用 PIG Resource Server，因此接口不要求 Token；其他服务访问其接口仍应限制在可信网络。

### 通用响应

接口直接返回 JSON 对象或数组，不使用项目中的 `R<T>` 包装结构。

行为记录成功时返回示例：

```json
{
  "id": 1,
  "userId": "user-1",
  "eventType": "VIEW",
  "targetId": "product-1",
  "createdAt": "2026-12-18T07:54:20.409486347Z"
}
```

- `createdAt` 为 UTC 时间戳。
- 请求体使用 `Content-Type: application/json`。
- `userId`、`eventType`、`targetId` 均不能为空或纯空格；校验失败时返回 HTTP 400。

---

## 四、接口目录

所有路径均为 `behav-biz` 服务内路径。

### 4.1 行为采集 `/behav/events`

| 方法 | 路径 | 用途 |
|---|---|---|
| POST | `/behav/events` | 记录一条用户行为 |
| GET | `/behav/events` | 查询全部行为 |
| GET | `/behav/events?userId={userId}` | 查询指定用户的行为，按最新记录优先返回 |

记录行为请求示例：

```http
POST /behav/events
Content-Type: application/json
```

```json
{
  "userId": "user-1",
  "eventType": "VIEW",
  "targetId": "product-1"
}
```

当前 `eventType` 是自由字符串，不限定枚举。建议组内统一使用 `VIEW`、`CLICK`、`SEARCH`、`ADD_TO_CART`、`PURCHASE` 等值，避免同一行为出现多种拼写。

查询指定用户：

```http
GET /behav/events?userId=user-1
```

返回示例：

```json
[
  {
    "id": 1,
    "userId": "user-1",
    "eventType": "VIEW",
    "targetId": "product-1",
    "createdAt": "2026-12-18T07:54:20.409486347Z"
  }
]
```

### 4.2 用户画像 `/behav/profiles`

| 方法 | 路径 | 用途 |
|---|---|---|
| GET | `/behav/profiles/{userId}` | 汇总指定用户的行为总数和各行为类型次数 |

请求示例：

```http
GET /behav/profiles/user-1
```

返回示例：

```json
{
  "userId": "user-1",
  "eventCount": 3,
  "eventCounts": {
    "ADD_TO_CART": 1,
    "VIEW": 2
  }
}
```

没有记录的用户会返回 `eventCount: 0` 和空的 `eventCounts`，不会返回 404。

### 4.3 健康检查

| 方法 | 路径 | 用途 |
|---|---|---|
| GET | `/behav/health` | 检查 HTTP 服务是否可访问 |

成功时返回纯文本：

```text
ok
```

### 4.4 BI 联调 `/demo`

| 方法 | 路径 | 用途 |
|---|---|---|
| GET | `/demo/remote-bi-test?keyword=hello` | 调用 `bi-biz` 的 `/query/test`，检查 Feign/Nacos 链路 |
| GET | `/demo/remote-bi-kpi` | 调用 `bi-biz` 的 `/query/kpi`，获取 KPI |

BI 响应保持原样返回 `R<T>`，不传 Token。建议先验证 test，再验证 KPI：

```powershell
curl.exe "http://127.0.0.1:8010/demo/remote-bi-test?keyword=hello"
curl.exe "http://127.0.0.1:8010/demo/remote-bi-kpi"
```

预期 test 返回 `code: 0`，`data` 类似 `bi-biz 收到 keyword=hello`。调用失败时先确认 BEHAV 与 BI 注册在同一个 Nacos namespace/group，且 `bi-biz` 实例可达。

### 4.5 Swagger / OpenAPI

- Swagger UI：`http://127.0.0.1:8010/swagger-ui/index.html`
- OpenAPI JSON：`http://127.0.0.1:8010/v3/api-docs`
- BEHAV 注册 Nacos 用于服务发现；当前未配置 Gateway 路由和 `spring-doc` 元数据，仍需直连上述 Swagger UI 查看。

---

## 五、调用示例

### PowerShell / curl

```powershell
curl.exe -i -X POST "http://127.0.0.1:8010/behav/events" `
  -H "Content-Type: application/json" `
  -d '{"userId":"user-1","eventType":"VIEW","targetId":"product-1"}'

curl.exe -i "http://127.0.0.1:8010/behav/events?userId=user-1"
curl.exe -i "http://127.0.0.1:8010/behav/profiles/user-1"
curl.exe -i "http://127.0.0.1:8010/behav/health"
```

同一 Docker 网络内调用时，将地址替换为 `http://behav-biz:8010`。

### Feign 调用提示

组员服务已注册到同一 Nacos 时可用服务名调用：

```java
@FeignClient(name = "behav-biz")
public interface BehaviorClient {

    @PostMapping("/behav/events")
    BehaviorEvent record(@RequestBody RecordBehaviorRequest request);

    @GetMapping("/behav/profiles/{userId}")
    BehaviorProfile profile(@PathVariable("userId") String userId);
}
```

调用方需连接相同的 Nacos 地址、namespace 和 group。若调用方与 BEHAV 位于同一 Docker Compose 网络，也可显式直连 `http://behav-biz:8010`。调用方 DTO 应与本文 JSON 字段保持一致。

---

## 六、启动与联调

### Docker Compose（推荐）

在项目根目录执行：

```powershell
mvn -pl behav/behav-biz -am package
docker compose build behav-biz
docker compose up -d behav-biz
docker compose ps behav-biz
```

启动前在当前 PowerShell 设置 Nacos 和 BEHAV 宿主机注册 IP：

```powershell
$env:BI_NACOS_ADDR = '10.38.172.216:8848'
$env:BEHAV_DISCOVERY_IP = '本机局域网IPv4地址'
```

查看日志或停止服务：

```powershell
docker compose logs -f behav-biz
docker compose stop behav-biz
```

### 本机 Maven 启动

如当前容器正在占用 `8010`，先执行 `docker compose stop behav-biz`，再于项目根目录启动：

```powershell
$env:BI_NACOS_ADDR = '10.38.172.216:8848'
$env:BEHAV_DISCOVERY_IP = '本机局域网IPv4地址'
mvn -pl behav/behav-biz -am spring-boot:run
```

---

## 七、当前实现边界

- 行为记录只保存在内存中，服务进程重启后数据清空；没有数据库表、备份或数据迁移。
- 当前仅提供事件写入、事件查询和按行为类型计数，不做实时推荐、用户分群或营销投放。
- 当前没有去重、批量上报、分页、时间范围筛选或事件类型字典。
- 服务不访问商品、订单或会员服务；`targetId` 只是调用方传入的字符串，不会校验对应商品或业务对象是否存在。
- `/demo/remote-bi-*` 是教学联调接口，依赖组内 Nacos 和 `bi-biz` 可用。
- 测试联调会向当前内存数据写入记录；避免把测试数据误认为真实业务数据。

如需长期保存行为数据，仍需另行设计持久化数据库、调用方鉴权和事件幂等，不要直接将本演示实现作为生产方案。

---

## 八、常见问题

| 现象 | 常见原因 | 处理 |
|---|---|---|
| Connection refused / 超时 | 容器未启动、服务尚未就绪或端口映射不可达 | 用 `docker compose ps behav-biz` 和 `docker compose logs behav-biz` 检查；确认访问地址和端口 |
| 404 | 路径拼错，或额外添加了 `/behav-biz` 前缀 | 使用本文列出的服务内路径；不要自行添加服务名前缀 |
| HTTP 400 | 请求 JSON 缺字段，或必填字段为空 | 检查 `userId`、`eventType`、`targetId` 均为非空字符串 |
| 画像计数为 0 | 用户 ID 不一致，或服务刚重启导致内存数据清空 | 先确认采集请求中的 `userId`，再重新写入测试行为 |
| 宿主机能访问，其他容器不能访问 | 其他容器不在同一个 Compose 网络 | 将调用方接入 `spring_cloud_default` 网络，并使用 `http://behav-biz:8010` |
| Feign 报找不到 `bi-biz` 实例 | BI 未启动/注册，或 Nacos 地址、namespace/group 不一致 | 检查 `BI_NACOS_ADDR`、namespace/group 和 BI 实例状态 |
| 其他服务找不到 `behav-biz` | BEHAV 未注册或注册 IP 不可达 | 设置 `BEHAV_DISCOVERY_IP` 为本机局域网 IPv4，并从调用方验证端口 8010 |

---

## 九、联调前需交换的信息

- 调用方所在位置：宿主机、同一 Docker Compose 网络，还是其他机器。
- 双方可达的 BEHAV 地址；不要把 `127.0.0.1` 当作另一台机器或容器的地址。
- 调用方采用的 `eventType` 命名，以及 `targetId` 表示的业务对象类型。
- `BEHAV_DISCOVERY_IP` 应是调用方可达的宿主机地址，不能填容器 IP 或 `127.0.0.1`。
- 如服务要用于长期存储或生产调用，需先确认持久化、鉴权和部署发现方案。

不要在请求示例中填写真实个人敏感信息；演示时使用虚构用户 ID 和商品 ID。
