# center_nacos

给「笔记本」用的干净共享 Nacos + behav 调用示例，只包含两个模块：

| 模块 | 作用 | 地址 |
|---|---|---|
| `nacos-register` | 单机 Nacos（内置 Derby，**不需要 MySQL**，已关闭鉴权） | 控制台 `http://localhost:8080`<br/>服务端口 `8848`（gRPC `9848`） |
| `behav-caller` | 带 Swagger 的调用方示例，用 **Nacos 服务发现 + OpenFeign** 调 `behav-biz` | Swagger `http://localhost:8081/swagger-ui/index.html` |

> 全部服务列表都是全新的，所以 `behav-biz` 一注册上来就能在 Nacos 控制台里一眼看到。

## 一、环境

- JDK 17+（建议 21）
- Maven 3.9+
- 不需要 Docker、不需要 MySQL

## 二、启动 Nacos（笔记本上）

在 `center_nacos` 目录执行：

```powershell
# 方式 1：直接运行（这个工程里模块互不依赖，不需要 -am）
mvn -pl nacos-register spring-boot:run

# 方式 2：打包后运行
mvn -pl nacos-register package -DskipTests
java -jar nacos-register\target\nacos-register-1.0.0.jar
```

Linux/macOS 把 `nacos-register\target\...` 换成 `nacos-register/target/...`，前面可加 `export NACOS_SERVER_PORT=8848` 等环境变量。

启动后打开 <http://localhost:8080> 进入 Nacos 控制台（已关闭鉴权，无需登录）。

> 端口可用环境变量覆盖：`NACOS_CONSOLE_PORT`（默认 8080）、`NACOS_SERVER_PORT`（默认 8848）。
> 数据使用内置 Derby，默认写在启动目录下的 `data/` 中；想彻底清空服务列表时，停止 Nacos 后删除该目录再重启。

## 三、让 behav 注册上来（主机上）

在 `learning_pig_weifuwu` 根目录，把 Nacos 地址指向**笔记本的局域网 IP**：

```powershell
$env:BI_NACOS_ADDR     = '笔记本局域网IP:8848'
$env:BEHAV_DISCOVERY_IP = '本机局域网IP'       # 笔记本必须能访问到这个 IP
$env:NACOS_NAMESPACE    = 'public'
$env:NACOS_GROUP        = 'DEFAULT_GROUP'
mvn -pl behav/behav-biz -am spring-boot:run
```

Linux/macOS 用 `export` 代替 `$env:`。

启动后回笔记本 Nacos 控制台 →「服务管理 → 服务列表」，应能看到 `behav-biz`，实例地址为 `本机局域网IP:8010`。

> 网络前提：
> - 主机能访问笔记本的 `8848` 和 `9848`（Nacos 客户端通信端口）；
> - 笔记本能访问主机的 `8010`（Feign 会直接连到 behav 的实例地址，不经过 Nacos 转发）。
> - 可能需要在两台机器的防火墙放行上述端口。

## 四、启动 behav-caller 并打开 Swagger（笔记本上）

另开一个终端，在 `center_nacos` 目录执行：

```powershell
mvn -pl behav-caller spring-boot:run
# 或者
mvn -pl behav-caller package -DskipTests
java -jar behav-caller\target\behav-caller-1.0.0.jar
```

打开 Swagger UI：<http://localhost:8081/swagger-ui/index.html>
OpenAPI JSON：<http://localhost:8081/v3/api-docs>

如果 Nacos 不在本机：

```powershell
$env:NACOS_ADDR = 'Nacos所在IP:8848'
```

## 五、Swagger 里测试（建议顺序）

| 顺序 | 接口 | 对应 Feign → behav 路径 | 预期 |
|---|---|---|---|
| 1 | `GET /caller/behav/health` | `GET /behav/health` | 返回 `ok` |
| 2 | `POST /caller/behav/events`，body：`{"userId":"user-1","eventType":"VIEW","targetId":"product-1"}` | `POST /behav/events` | 返回行为记录 |
| 3 | `GET /caller/behav/events?userId=user-1` | `GET /behav/events` | 返回该用户的行为列表 |
| 4 | `GET /caller/behav/profiles/user-1` | `GET /behav/profiles/{userId}` | 返回行为统计 |

`GET /caller/behav/health` 返回 `ok` 说明「Nacos 发现 + Feign 调用」整条链路通了。

也可以直接访问 behav 自己的 Swagger（需笔记本网络可达主机 8010）：
`http://主机局域网IP:8010/swagger-ui/index.html`。

## 六、Feign 接口在哪

`behav-caller/src/main/java/com/example/behavcaller/client/BehavClient.java`：

```java
@FeignClient(name = "behav-biz", contextId = "behavClient")
public interface BehavClient {

	@PostMapping("/behav/events")
	BehaviorEvent record(@RequestBody RecordBehaviorRequest request);

	@GetMapping("/behav/events")
	List<BehaviorEvent> list(@RequestParam(value = "userId", required = false) String userId);

	@GetMapping("/behav/profiles/{userId}")
	BehaviorProfile profile(@PathVariable("userId") String userId);

	@GetMapping("/behav/health")
	String health();

}
```

- `name = "behav-biz"` 对应 behav 的 `spring.application.name`，由 Nacos 解析成实例地址；
- 方法上的路径/参数与 behav 的 `BehaviorController` 一一对应；
- 返回 DTO 在 `model/` 下，字段和 behav 保持一致。

## 七、常见问题

| 现象 | 原因 | 处理 |
|---|---|---|
| Nacos 控制台服务列表为空 | behav 没连上 Nacos 或注册 IP 不可达 | 确认 `BI_NACOS_ADDR`、笔记本防火墙 8848/9848、主机防火墙 8010 |
| Swagger 调 `/caller/behav/health` 报 `Load balancer does not contain an instance for the service behav-biz` | Nacos 里没有可用的 `behav-biz` 实例 | 先确认 Nacos 控制台能看到实例；确认 namespace/group 都是 `public`/`DEFAULT_GROUP` |
| 调用报 `Connection timed out` | 笔记本连不到主机注册的 IP:8010 | 用浏览器或 `curl http://主机局域网IP:8010/behav/health` 验证；检查防火墙 |
| Nacos 启动报端口占用 | 8080/8848/9848 被占用 | 用 `NACOS_CONSOLE_PORT`/`NACOS_SERVER_PORT` 改端口，或停掉占用进程 |
| 想清空 Nacos 里的服务 | — | 停止 Nacos，删除启动目录下 `data/`、`logs/` 后重启 |

> 注意：本 Nacos 关闭了鉴权、使用内置 Derby，仅用于小组内局域网联调，不要暴露到公网或用于生产。
