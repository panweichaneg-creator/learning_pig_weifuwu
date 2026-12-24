# BI 商务智能微服务（组员A）

此服务采集指标事件、汇总 KPI、拼装经营报表，并通过 Feign 可选调用 SYS 回查用户信息。数据保存在进程内存中，重启即清空。**SYS 不可达时 BI 的 KPI/报表逻辑完全不受影响**（ObjectProvider 可选注入 + 降级返回）。

## 本地启动

在 `number_a` 根目录执行：

```bash
mvn -pl bi/bi-biz -am spring-boot:run
```

默认端口 `8050`，可通过环境变量 `BI_SERVER_PORT` 修改（Maven 启动时自动读取根目录 `network.properties`）。

Swagger UI：`http://127.0.0.1:8050/swagger-ui/index.html`；OpenAPI JSON：`http://127.0.0.1:8050/v3/api-docs`。

> 演示版未引入 nacos discovery starter（保持零私有依赖可独立构建），application.yml 中的 nacos 配置块仅为与全组风格保持一致。Feign 直连 SYS 请设置 `BI_SYS_BIZ_URL=http://127.0.0.1:8040`。

## 接口

| 方法 | 路径 | 用途 |
|---|---|---|
| POST | `/bi/events` | 上报指标事件（metric + value，userId 可选） |
| GET | `/bi/kpi` | KPI 汇总：总事件数、各 metric 计数、平均值 |
| GET | `/bi/activity/{userId}` | 查询用户活跃度（事件次数） |
| GET | `/bi/report` | 拼装报表：KPI + 用户活跃度 Top10 + 匿名事件数 |
| GET | `/demo/remote-sys-user/{id}` | Feign 调用 SYS `GET /sys/users/{id}`（连通性验证） |
| GET | `/bi/health` | 健康检查 |

## 示例请求

上报指标事件：

```bash
curl -X POST http://127.0.0.1:8050/bi/events \
  -H 'Content-Type: application/json' \
  -d '{"metric":"GMV","value":128.5,"userId":"user-1"}'
```

查询 KPI：

```bash
curl http://127.0.0.1:8050/bi/kpi
# => {"totalEvents":3,"metricCounts":{"GMV":2,"UV":1},"averageValue":43.2}
```

验证 BI → SYS 链路（需先启动 sys-biz）：

```bash
BI_SYS_BIZ_URL=http://127.0.0.1:8040 mvn -pl bi/bi-biz spring-boot:run
curl http://127.0.0.1:8050/demo/remote-sys-user/1
# SYS 可达: {"remote":true,"data":{"id":1,"username":"admin",...}}
# SYS 不可达: {"remote":false,"message":"SYS 服务不可达: ..."}（不报错，优雅降级）
```

## 实现边界说明

- **内存存储**：`InMemoryBiRepository`（ConcurrentLinkedDeque + AtomicLong），重启即清空。
- **KPI 口径**：平均值 = 所有事件 value 的算术平均；metricCounts 按 metric 名称分组计数。
- **用户活跃度**：仅统计带 userId 的事件次数，Top10 排行在 report 中输出；未实现时间窗口聚合（如"近7日"）。
- **Feign 可选**：`RemoteSysUserService` 通过 `ObjectProvider` 注入，SYS 不可达时 `/demo/remote-sys-user` 返回降级说明而非异常；KPI/报表主链路零依赖 SYS。
- **无 Nacos 注册**：演示版可直连模式运行（`sys-biz.url`）；接入注册中心后按服务名 `sys-biz` 发现。

## 测试

单元测试不启动 Spring 上下文（直接 new service + repository，ObjectProvider 传空实现模拟 SYS 缺失）：

```bash
mvn -pl bi/bi-biz -am test
```

覆盖：recordEvent 后 KPI 计数/平均值正确、用户活跃度统计、report 结构完整（kpi+userActivities+anonymousEvents）、SYS 客户端缺失时优雅降级。