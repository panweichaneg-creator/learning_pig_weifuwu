    # PIG 商品微服务

商品服务以 PIG `v3.9.2` 为基础，代码分为 `product-api`（领域模型、DTO/VO）和 `product-biz`（JPA、服务层和 HTTP API）。该服务独立使用 MySQL `product` 数据库，不会改动智慧零售单体工程。`order-biz` 是同一 Maven 聚合项目中的独立订单微服务示例，使用自己的数据库；启动和配置方式见 [order-biz README](./order-biz/README.md)。

## 构建

在 PIG 仓库根目录执行：

```powershell
mvn -pl product/product-biz -am test
```

## 数据库和 Nacos 配置

1. 在 PIG 基础库初始化完成后，单独执行 `product/db/product-schema.sql`，它只创建 `product` 数据库及商品表，不执行 `DROP`，也不触碰其他数据库。
2. 在 Nacos 的 `DEFAULT_GROUP` 添加 `product-biz-dev.yml`，内容取自本目录同名样例。启动服务前设置 `PRODUCT_DB_USERNAME` 和 `PRODUCT_DB_PASSWORD` 环境变量；也可用 `PRODUCT_DB_URL` 覆盖连接地址。样例不包含数据库凭据。
3. 在 Nacos 的 `pig-gateway-dev.yml` 中合并 `pig-gateway-dev-route-product.yml` 的路由条目。PIG Gateway 的 `PigRequestGlobalFilter` 已统一去掉路径首段后再转发；商品路由不要再添加 `StripPrefix=1`，否则会去掉两段路径，使 `/product/v3/api-docs` 错转成 `/api-docs`。
4. 若初始化的是全新 PIG 基础库，在 PIG 主库执行 `product/db/product-permissions.sql`。它按权限标识幂等添加商品权限，并仅将其授予 `ROLE_ADMIN`；其他角色应通过 PIG 管理界面按需授权。若 Nacos 使用了非默认 namespace/group，也要将两个配置发布到对应空间。

不要直接将这些脚本指向已有生产库。`product-permissions.sql` 依赖 PIG 的 `pig` 数据库、`sys_menu`、`sys_role` 和 `sys_role_menu` 表，需在 `pig/db/pig.sql` 初始化后执行。

## API 范围

服务提供分类树和 CRUD、商品属性维护、SPU 分页/详情/上下架、SKU 创建/更新/批量改价/启停和删除，以及 3 个供服务间调用的只读查询接口。内部查询统一放在 `/inner/product/**`，避免与管理端 `/spu/{id}` 详情路由发生冲突；这些接口必须携带 PIG 的内部调用标识。

管理端接口使用 `product:*` 权限标识。请求 DTO 对字段格式做入口校验；状态转换、分类/属性归属、SKU 规格唯一性和价格区间刷新在事务内完成。SPU 图片和属性在同一事务中全量替换；SPU、SKU 删除均为逻辑删除。

## 当前未做的运行验证

构建和单元测试不需要连接真实服务。尚未启动 Nacos、Gateway 或商品服务，未执行数据库脚本，也未对 MySQL 账号、数据库连接和登录授权做联调。不要将编译通过误认为服务已启动。

## 本地启动顺序

1. 启动 MySQL、Redis 和 Nacos。
2. 只有在全新的实验数据库中，才初始化 PIG 的 `pig` 主库（`pig/db/pig.sql`、`pig/db/pig_config.sql`），再执行商品表结构脚本。**这两个 PIG 脚本包含 `DROP DATABASE`，会删除同名数据库及其中数据；已有数据库请勿直接导入。**权限脚本仅在基础库表已初始化后执行。
3. 在 Nacos 发布商品数据源配置和 Gateway 路由；启动 `pig-register`、`pig-auth`、`pig-upms-biz`。
4. 在设置好 `PRODUCT_DB_USERNAME`、`PRODUCT_DB_PASSWORD` 的终端启动 `product-biz`（端口 7001），确认它注册到 Nacos 后启动 `pig-gateway`（端口 9999）。

### VS Code / PowerShell 启动方式

在 VS Code 打开 PIG 仓库后，选择“终端 → 新建终端”，使用 PowerShell 并切换到仓库根目录：

```powershell
Set-Location 'S:\架构学习\微服务架构\pig'
```

第一次运行某个业务模块前，先从根目录构建并安装其模块依赖到本机 Maven 仓库，再启动服务。每个服务应在单独的终端窗口运行，启动命令会持续占用终端：

```powershell
mvn -pl pig-auth -am -DskipTests install
mvn -pl pig-auth spring-boot:run
```

`pig-upms-biz`、`pig-gateway` 和 `product-biz` 也按相同方式，分别把模块选择器替换为 `pig-upms/pig-upms-biz`、`pig-gateway`、`product/product-biz`。`pig-register` 可用 `mvn -pl pig-register spring-boot:run` 启动。

PIG 的 Nacos 注册配置默认使用 `root/root` 连接 MySQL 的 `pig_config` 数据库。若本机 MySQL 凭据不同，在启动 `pig-register` 的**同一个终端**先设置真实凭据（不要提交或发送密码），再启动：

```powershell
$env:MYSQL_USER = '你的MySQL用户名'
$env:MYSQL_PASSWORD = '你的MySQL密码'
mvn -pl pig-register spring-boot:run
```

仓库配置已支持通过这两个环境变量覆盖默认值。`pig_config` 数据库及 Nacos 所需表也必须已经存在；若需初始化，先确认目标库为空或已备份，因为 `pig/db/pig_config.sql` 会删除并重建该数据库。

启动顺序是 `pig-register` → `pig-auth` → `pig-upms-biz` → `product-biz` → `pig-gateway`。Nacos 服务端口为 8848，控制台端口为 8080；Gateway 端口为 9999。服务运行时不要关闭对应终端，按 `Ctrl+C` 停止。

执行基础库初始化前先确认目标是本地/实验数据库。不要把密码写进配置文件或聊天；商品服务启动后可通过 Gateway 的 `/product/**` 路径访问商品 API。`pig-ui` 不包含商品管理页面，当前可以先用 Swagger/OpenAPI 测试接口。
