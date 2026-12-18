# BEHAV 用户行为微服务

此服务用于演示用户行为采集和简单画像统计。行为数据保存在进程内存中，重启服务后会清空。行为采集本身不依赖数据库；BI 联调接口通过 Feign 和 Nacos 调用组内 `bi-biz`。

## 本地启动

在项目根目录执行：

```powershell
mvn -pl behav/behav-biz -am spring-boot:run
```

默认端口为 `8010`，可通过 `SERVER_PORT` 修改。

Swagger UI：`http://127.0.0.1:8010/swagger-ui/index.html`；OpenAPI JSON：`http://127.0.0.1:8010/v3/api-docs`。BEHAV 注册到 Nacos 供服务发现，但 Swagger UI 仍通过上述地址直连查看。

## 接口

| 方法 | 路径 | 用途 |
|---|---|---|
| POST | `/behav/events` | 记录用户行为 |
| GET | `/behav/events?userId=user-1` | 查询全部或指定用户的行为 |
| GET | `/behav/profiles/{userId}` | 按行为类型统计用户画像 |
| GET | `/behav/health` | 健康检查 |
| GET | `/demo/remote-bi-test?keyword=hello` | 通过 Feign 调用 BI 连通性测试 |
| GET | `/demo/remote-bi-kpi` | 通过 Feign 查询 BI KPI |
| POST | `/demo/remote-payment` | 调用对方 `pay-biz` 创建支付单 |
| GET | `/demo/remote-payment/{id}` | 调用对方 `pay-biz` 查询支付单 |
| POST | `/demo/remote-payment/{id}/pay` | 调用对方模拟发起支付 |
| POST | `/demo/remote-payment/{id}/mock-success` | 调用对方演示支付成功接口 |

记录行为示例：

```json
{
  "userId": "user-1",
  "eventType": "VIEW",
  "targetId": "product-1"
}
```

## Docker Compose

设置组内 Nacos 地址和当前宿主机的局域网 IPv4，再在项目根目录构建并启动 BEHAV：

```powershell
$env:BI_NACOS_ADDR = '10.38.172.216:8848'
$env:BEHAV_DISCOVERY_IP = '本机局域网IPv4地址'
mvn -pl behav/behav-biz -am package
docker compose build behav-biz
docker compose up -d behav-biz
```

服务地址为 `http://127.0.0.1:8010`。

### BI / Nacos 配置

BI 接入默认使用 `10.38.172.216:8848`、namespace `public`、group `DEFAULT_GROUP`。部署时必须把 `BEHAV_DISCOVERY_IP` 设置为运行 BEHAV 的宿主机局域网 IP，确保 Nacos 中注册的实例能被其他组员访问。Nacos 不可达时，BEHAV 仍可启动并提供本地 HTTP 接口，但 Nacos 服务发现和 BI 联调不可用。BEHAV 没有启用 PIG Resource Server，接口不要求登录 Token。

本机 Maven 启动时也需在同一 PowerShell 终端设置以上环境变量。可通过 `NACOS_NAMESPACE` 和 `NACOS_GROUP` 覆盖 namespace/group。

BI 联调接口：

```powershell
curl.exe "http://127.0.0.1:8010/demo/remote-bi-test?keyword=hello"
curl.exe "http://127.0.0.1:8010/demo/remote-bi-kpi"
```

这两个接口需要 BEHAV 能访问组内 Nacos，并且 Nacos 中存在健康的 `bi-biz` 实例；本仓库不会启动或复制 BI 服务。
