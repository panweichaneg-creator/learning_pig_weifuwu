# PROD 商品管理微服务（组员B）

商品域服务：SPU/SKU/三级分类维护、商品状态机（草稿→已上架→已下架）、组合条件分页查询。数据保存在进程内存中，重启后清空。上架前通过 Feign 调用组内 `inv-biz` 校验 SKU 库存（INV 不可达时降级为仅校验 SKU 存在）。

## 本地启动

在 `number_b` 目录执行：

```bash
mvn -pl prod/prod-biz -am spring-boot:run
```

默认端口 `8060`，可通过环境变量 `PROD_SERVER_PORT` 修改。Swagger UI：`http://127.0.0.1:8060/swagger-ui/index.html`。

> 本工程为课程演示版：未引入 nacos discovery starter（保持零私有依赖），application.yml 中的 nacos 配置块仅为与全组风格一致；IP/端口统一维护在 `number_b/network.properties`。

## 接口

| 方法 | 路径 | 用途 |
|---|---|---|
| POST | `/prod/products` | 新增商品（SPU+SKU 批量保存，名称查重，状态默认 DRAFT） |
| GET | `/prod/products?keyword=&categoryId=&minPrice=&maxPrice=&page=&size=` | 分页组合查询 |
| GET | `/prod/products/{id}` | 按 ID 查商品详情 |
| PUT | `/prod/products/{id}` | 修改商品档案 |
| DELETE | `/prod/products/{id}` | 删除商品（仅 DRAFT 可删） |
| POST | `/prod/products/{id}/publish` | 上架（DRAFT→PUBLISHED，需至少一个 SKU 且有库存） |
| POST | `/prod/products/{id}/off-shelf` | 下架（PUBLISHED→OFF_SHELF，已下架不能再下架） |
| POST | `/prod/categories` | 创建分类（最多三级，同级不重名） |
| GET | `/prod/categories` | 分类列表 |
| GET | `/prod/categories/tree` | 分类树 |
| GET | `/prod/categories/children?parentId=` | 按父 ID 查子分类 |
| PUT | `/prod/categories/{id}` | 改名 |
| DELETE | `/prod/categories/{id}` | 删除（有子分类禁止） |
| GET | `/prod/health` | 健康检查 |

新增商品示例：

```json
{
  "name": "机械键盘",
  "categoryId": 1,
  "price": 299.00,
  "skus": [
    { "skuCode": null, "spec": "红轴", "price": 299.00 },
    { "skuCode": null, "spec": "青轴", "price": 279.00 }
  ]
}
```

## 业务规则

- SPU 编号自动生成：`SPU + yyyyMMdd + 4位流水号`（进程内计数，重启归零）。
- 商品状态机：`DRAFT → PUBLISHED → OFF_SHELF`，非法流转抛 `BusinessException`（400）。
- 上架校验：至少一个 SKU；经 INV Feign 查库存 > 0（BR：上架需有货）；INV 不可达降级放行。
- 分类树最多三级；同级同名拒绝；有子分类的节点禁止删除。
- 全局异常处理器统一返回 `{errorCode, errorMessage, timestamp}`。

## 实现边界（演示版说明）

- 内存存储（ConcurrentHashMap），重启清空，无 MySQL/JPA。
- 无 JWT/RBAC 鉴权（属里程碑四范围）。
- Feign 客户端经 `ObjectProvider` 可选注入，单服务可独立启动。