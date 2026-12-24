# SYS 用户管理微服务（组员A）

此服务是智慧零售平台的公共底座：用户注册/登录、简单 Token 鉴权与用户管理。数据保存在进程内存中，重启即清空（预置演示账号兜底）。其他微服务通过 `GET /sys/users/{id}` 回查用户、通过 token 校验完成统一鉴权。

## 本地启动

在 `number_a` 根目录执行：

```bash
mvn -pl sys/sys-biz -am spring-boot:run
```

默认端口 `8040`，可通过环境变量 `SYS_SERVER_PORT` 修改（Maven 启动时自动读取根目录 `network.properties`）。

Swagger UI：`http://127.0.0.1:8040/swagger-ui/index.html`；OpenAPI JSON：`http://127.0.0.1:8040/v3/api-docs`。

> 演示版未引入 nacos discovery starter（保持零私有依赖可独立构建），application.yml 中的 nacos 配置块仅为与全组风格保持一致，不影响启动；正式接入时补 `spring-cloud-starter-alibaba-nacos-discovery` 即可。

## 接口

| 方法 | 路径 | 用途 |
|---|---|---|
| POST | `/sys/auth/register` | 用户注册（用户名唯一，默认 MEMBER 角色） |
| POST | `/sys/auth/login` | 登录，返回 token + 用户信息 |
| POST | `/sys/auth/logout` | 登出（作废 Authorization 中的 token） |
| GET | `/sys/users/{id}` | 按 ID 查询用户（供 BI 等其他服务回查） |
| GET | `/sys/users?keyword=&page=&size=` | 分页 + 关键字（用户名/昵称）检索，需 Token |
| PUT | `/sys/users/{id}/status` | 启用/禁用用户，需 Token |
| PUT | `/sys/users/{id}/nickname` | 修改昵称，需 Token |
| GET | `/sys/health` | 健康检查 |

除 `/sys/auth/**` 与 `/sys/health` 外，其余接口由 `TokenInterceptor` 保护：必须携带 `Authorization: Bearer <token>`（也接受裸 token），无效返回 401。

## 示例请求

注册：

```bash
curl -X POST http://127.0.0.1:8040/sys/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"username":"zhangsan","password":"pass1234"}'
```

登录（预置演示账号 admin/admin123、member1/member123）：

```bash
curl -X POST http://127.0.0.1:8040/sys/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}'
# => {"token":"...","userId":1,"username":"admin","nickname":"系统管理员","role":"ADMIN"}
```

带 token 查询用户列表：

```bash
curl 'http://127.0.0.1:8040/sys/users?page=1&size=10' \
  -H 'Authorization: Bearer <token>'
```

禁用用户：

```bash
curl -X PUT http://127.0.0.1:8040/sys/users/2/status \
  -H 'Authorization: Bearer <token>' \
  -H 'Content-Type: application/json' \
  -d '{"active":false}'
```

## 实现边界说明

- **内存存储**：`InMemorySysRepository`（ConcurrentHashMap + AtomicLong），重启即清空；启动时预置 `admin`/`member1` 两个演示账号。
- **密码安全**：仅存 SHA-256 哈希，不存明文；生产环境应换 BCrypt + 盐。
- **无真实 JWT**：token 为 UUID，token→userId 存内存 Map；重启后全员 token 失效需重新登录，不支持跨服务共享会话存储。
- **鉴权简化**：`TokenInterceptor` 只做"token 是否有效"校验，不区分角色权限（ADMIN/MEMBER 字段已预留）。
- **禁用语义**：禁用后不能登录，但已签发的 token 在 logout 前仍有效（简化版，正式方案应引入会话失效）。

## 测试

单元测试不启动 Spring 上下文（直接 new service + repository）：

```bash
mvn -pl sys/sys-biz -am test
```

覆盖：注册重复用户名、登录错误密码/被禁用用户、正确登录返回 token、getUserByToken/logout、分页+关键字查询、昵称修改。