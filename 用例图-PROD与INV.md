# PROD + INV 业务用例图（组员B）

> 子系统：PROD（商品管理）、INV（库存管控）
> 用途：实验提交项「业务用例图」。命名规范：用例 = 动词 + 业务名词；Actor 统一使用本文档定义的中文名称。

---

## 1. Actor 定义（全组统一）

| Actor | 英文标识 | 说明 |
|---|---|---|
| 商品管理员 | product-admin | 后台运营人员，维护商品档案、分类与上下架 |
| 仓库管理员 | warehouse-admin | 负责出入库、盘点、库存预警处理 |
| 普通会员 | member | C 端消费者，浏览商品（下单由 ORDER 子系统承接） |
| 系统服务 | system | 其他微服务（如 ORDER 调 INV 锁库存、SCM 读 PROD 商品主数据） |

---

## 2. PROD 商品管理子系统用例图

```mermaid
graph LR
    productAdmin((商品管理员))
    member((普通会员))
    system((系统服务))

    UC1[维护商品分类]
    UC2[查询商品分类树]
    UC3[新增商品档案]
    UC4[修改商品档案]
    UC5[查询商品信息]
    UC6[删除草稿商品]
    UC7[上架商品]
    UC8[下架商品]

    productAdmin --> UC1
    productAdmin --> UC2
    productAdmin --> UC3
    productAdmin --> UC4
    productAdmin --> UC5
    productAdmin --> UC6
    productAdmin --> UC7
    productAdmin --> UC8
    member -.->|浏览已上架商品| UC5
    system -.->|读取商品主数据| UC5
```

### 用例说明

| 编号 | 用例 | 参与者 | 前置条件 | 主要流程 | 后置条件 |
|---|---|---|---|---|---|
| UC1 | 维护商品分类 | 商品管理员 | — | 创建/改名/删除分类，最多三级，同级不允许重名；有子分类的分类不能删除 | 分类树更新 |
| UC2 | 查询商品分类树 | 商品管理员 / 普通会员 | — | 按根节点递归返回三级树 | 无 |
| UC3 | 新增商品档案 | 商品管理员 | 分类已存在（可空） | 校验名称非空且 2—100、不重复 → 自动生成 SPU 编号（SPU+年月日+4位流水）→ 状态默认 DRAFT → 批量保存 SKU | 商品与 SKU 入库 |
| UC4 | 修改商品档案 | 商品管理员 | 商品存在 | 更新名称/分类/价格/SKU 列表 | 商品信息更新 |
| UC5 | 查询商品信息 | 全部 Actor | — | 按 ID 查详情；列表支持名称关键字+分类+价格区间组合过滤与分页 | 无 |
| UC6 | 删除草稿商品 | 商品管理员 | 商品状态为 DRAFT | 校验状态 → 删除商品及其 SKU；非草稿拒绝 | 商品移除 |
| UC7 | 上架商品 | 商品管理员 | 状态为 DRAFT | 校验至少一个 SKU 且库存 > 0（经 INV Feign 查询，INV 不可达时降级为仅校验 SKU 存在）→ DRAFT→PUBLISHED | 商品可被下单 |
| UC8 | 下架商品 | 商品管理员 | 状态为 PUBLISHED | PUBLISHED→OFF_SHELF；已下架商品不能再次下架 | 商品停止售卖 |

---

## 3. INV 库存管控子系统用例图

```mermaid
graph LR
    warehouseAdmin((仓库管理员))
    system((系统服务))

    UC1[入库商品库存]
    UC2[出库商品库存]
    UC3[锁定商品库存]
    UC4[解锁商品库存]
    UC5[查询商品库存]
    UC6[查询库存台账]
    UC7[预警低库存商品]

    warehouseAdmin --> UC1
    warehouseAdmin --> UC2
    warehouseAdmin --> UC5
    warehouseAdmin --> UC6
    warehouseAdmin --> UC7
    system --> UC3
    system --> UC4
```

### 用例说明

| 编号 | 用例 | 参与者 | 前置条件 | 主要流程 | 后置条件 |
|---|---|---|---|---|---|
| UC1 | 入库商品库存 | 仓库管理员 | SKU 存在（经 PROD Feign 校验，PROD 不可达时降级跳过） | 台账无记录则自动建档 → quantity 增加 → 写 IN 流水 | 库存增加 |
| UC2 | 出库商品库存 | 仓库管理员 / 系统服务 | 可用库存（quantity−lockedQuantity）足够 | 扣减不得为负，不足抛业务异常 → 写 OUT 流水 | 库存减少 |
| UC3 | 锁定商品库存 | 系统服务（ORDER） | 可用库存足够 | 下单预占：lockedQuantity 增加 → 写 LOCK 流水 | 可用库存减少，防超卖 |
| UC4 | 解锁商品库存 | 系统服务（ORDER） | lockedQuantity 足够 | 取消订单释放预占 → 写 UNLOCK 流水 | 可用库存恢复 |
| UC5 | 查询商品库存 | 仓库管理员 | — | 按 skuId 查数量、锁定数、更新时间；无台账报错 | 无 |
| UC6 | 查询库存台账 | 仓库管理员 | — | 按 skuId 返回全部出入库/锁定/解锁流水（时间倒序） | 无 |
| UC7 | 预警低库存商品 | 仓库管理员 | — | 按阈值（默认 10）过滤可用库存不足的商品 | 无 |

---

## 4. 跨子系统用例关联

- **UC7 上架商品（PROD）依赖 INV 库存查询**：上架前需确认至少一个 SKU 有货，经 Feign 调 `GET /inv/stock?skuId=`。
- **UC3/UC4 锁定库存（INV）由 ORDER 触发**：订单创建时预占库存，取消时解锁；本组代码中以 Feign 接口契约形式预留（`POST /inv/stock/lock`、`POST /inv/stock/unlock`）。
- **SKU 归属校验**：INV 入库前经 Feign 调 `GET /prod/products/{id}` 确认商品存在，PROD 不可达时降级放行并在响应中注明。