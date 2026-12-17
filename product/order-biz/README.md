# 订单微服务示例

这是一个独立的 Spring Boot 微服务示例，使用 JPA、MySQL、Nacos 服务发现和 Pig 的认证、权限及 Swagger 集成。它演示订单的新增、列表、详情、更新和删除，不是完整的生产订单系统。

## 本地启动

1. 启动仓库根目录的 Docker Compose 基础服务，确认 MySQL 和 Nacos 正常。
2. 在 MySQL 执行 `product/db/order-schema.sql`，创建独立的 `pig_order` 数据库和 `demo_order` 表。
3. 在 Nacos `DEFAULT_GROUP` 创建 `order-biz-dev.yml`，配置内容参考仓库中的 `product/order-biz-dev.yml`。本地 Maven 启动时设置 `ORDER_DB_USERNAME`、`ORDER_DB_PASSWORD`；Compose MySQL 的宿主机端口是 `33306`。
4. 将 `product/pig-gateway-dev-route-order.yml` 中的路由条目合并到 Nacos 的 `pig-gateway-dev.yml`。
5. 在 PIG 主库执行 `product/db/order-permissions.sql`，为 `ROLE_ADMIN` 授予示例 API 权限。脚本要求 PIG 主库已经初始化。
6. 从仓库根目录构建并运行：

```powershell
mvn -pl product/order-biz -am -DskipTests install
$env:ORDER_DB_USERNAME = 'root'
$env:ORDER_DB_PASSWORD = 'root'
$env:ORDER_DB_URL = 'jdbc:mysql://127.0.0.1:33306/pig_order?characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai'
mvn -pl product/order-biz spring-boot:run
```

应用在 `7002` 端口启动并注册为 `order-biz`。Swagger UI 使用现有 Gateway：`http://localhost:9999/swagger-ui/index.html`，选择 `order-biz` 文档。文档 JSON 地址为 `http://localhost:9999/order/v3/api-docs`，直连地址为 `http://localhost:7002/v3/api-docs`。

API 路径为 `/orders`；经 Gateway 调用时使用 `/order/orders`。接口需要登录令牌及相应权限。
