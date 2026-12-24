# STORE + SCM 业务用例图（组员D）

> 子系统：STORE（门店运营）、SCM（供应链）
> 用途：实验提交项「业务用例图」。命名规范：用例 = 动词 + 业务名词；Actor 统一使用本文档定义的中文名称。

---

## 1. Actor 定义（全组统一）

| Actor | 英文标识 | 说明 |
|---|---|---|
| 门店店长 | store-manager | 门店负责人，管理门店状态、交接班与门店库存 |
| 店员 | clerk | 执行开班/交班打卡、门店库存调整 |
| 采购员 | purchaser | 维护供应商、创建与跟进采购单 |
| 供应商 | supplier | 供货方（演示版中为被管理对象，不直接操作系统） |
| 系统服务 | system | 其他微服务（如 SCM 读 STORE/PROD 数据、BI 读取运营数据） |

---

## 2. STORE 门店运营子系统用例图

```mermaid
graph LR
    storeManager((门店店长))
    clerk((店员))
    system((系统服务))

    UC1[创建门店档案]
    UC2[查询门店列表]
    UC3[切换门店状态]
    UC4[记录交接班]
    UC5[查询交接班历史]
    UC6[查询门店库存]
    UC7[调整门店库存]

    storeManager --> UC1
    storeManager --> UC2
    storeManager --> UC3
    clerk --> UC4
    clerk --> UC5
    clerk --> UC6
    clerk --> UC7
    system -.->|读取门店数据| UC2
```

### 用例说明

| 编号 | 用例 | 参与者 | 前置条件 | 主要流程 | 后置条件 |
|---|---|---|---|---|---|
| UC1 | 创建门店档案 | 门店店长 | — | 校验 storeCode 唯一 → 建档，状态默认 OPEN，storeCode 如 `ST001` | 门店入库 |
| UC2 | 查询门店列表 | 门店店长 / 系统服务 | — | 按名称关键字过滤；按 ID 查详情 | 无 |
| UC3 | 切换门店状态 | 门店店长 | 门店存在 | OPEN→CLOSED 或反向；已停业不能重复停业 | 门店营业状态更新 |
| UC4 | 记录交接班 | 店员 | 门店为 OPEN | 选择开班/交班类型 + 当班现金（非负）→ 写 ShiftRecord；停业门店拒绝 | 交接班记录生成 |
| UC5 | 查询交接班历史 | 店员 / 门店店长 | 门店存在 | 按 storeId 返回全部班次记录（时间倒序） | 无 |
| UC6 | 查询门店库存 | 店员 | — | 按 storeId 查门店商品库存列表；无台账的 SKU 自动建档为 0 | 无 |
| UC7 | 调整门店库存 | 店员 | 门店存在、SKU 有台账 | delta 正数入库/负数出库；调整后不得为负，违规拒绝 | 门店库存更新 |

---

## 3. SCM 供应链子系统用例图

```mermaid
graph LR
    purchaser((采购员))
    system((系统服务))

    UC1[维护供应商档案]
    UC2[查询供应商列表]
    UC3[创建采购单]
    UC4[审批采购单]
    UC5[收货验收入库]
    UC6[取消采购单]
    UC7[查询采购单列表]
    UC8[查询采购单详情]

    purchaser --> UC1
    purchaser --> UC2
    purchaser --> UC3
    purchaser --> UC4
    purchaser --> UC5
    purchaser --> UC6
    purchaser --> UC7
    purchaser --> UC8
    system -.->|读取采购数据| UC7
```

### 用例说明

| 编号 | 用例 | 参与者 | 前置条件 | 主要流程 | 后置条件 |
|---|---|---|---|---|---|
| UC1 | 维护供应商档案 | 采购员 | — | 创建供应商：supplierCode 唯一（如 `SUP001`）、名称、联系人、电话 | 供应商入库 |
| UC2 | 查询供应商列表 | 采购员 | — | 列表/按 ID 查详情 | 无 |
| UC3 | 创建采购单 | 采购员 | 供应商存在 | 校验明细非空 → 计算总额 Σ(数量×单价) → 生成 poNo（`PO+yyyyMMdd+4位流水`）→ 状态 PENDING | 采购单生成 |
| UC4 | 审批采购单 | 采购员 | 状态为 PENDING | PENDING→APPROVED；非法流转拒绝 | 采购单待收货 |
| UC5 | 收货验收入库 | 采购员 | 状态为 APPROVED | 校验验收人非空 → APPROVED→RECEIVED → 写 ReceiptRecord →（Feign 可用时）通知 INV 模拟入库 | 货物入库，台账更新 |
| UC6 | 取消采购单 | 采购员 | 状态为 PENDING | PENDING→CANCELLED；已审批/已收货不能取消 | 采购单终止 |
| UC7 | 查询采购单列表 | 采购员 / 系统服务 | — | 按 supplierId、status 组合过滤 | 无 |
| UC8 | 查询采购单详情 | 采购员 | 采购单存在 | 返回采购单与明细行、验收记录 | 无 |

---

## 4. 跨子系统用例关联

- **UC5 收货验收入库（SCM）→ INV 入库**：规划中调 `POST /inv/stock/in`（契约与组员B对齐），当前为 Feign 占位 + 日志，接口契约确认后启用。
- **UC3 创建采购单（SCM）→ PROD 商品主数据**：经 Feign 读 `GET /prod/products/{id}` 校验 SKU 有效（可选注入，不可达降级跳过）。
- **门店补货链路（STORE→INV）**：门店库存不足时从中心仓调拨，规划中调 INV 接口；当前 STORE 库存为独立台账。
- SCM 与 STORE 同属线下实体链路：采购到货 → 门店收货是业务上先后衔接的两个环节，评审时确认是否需要 SCM→STORE 的到货通知接口。