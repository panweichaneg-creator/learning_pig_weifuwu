# STORE + SCM 依赖关系图与说明（组员D）

> 箭头规则（全组统一）：**箭头指向被依赖方**。即 `A --> B` 表示 A 调用/依赖 B。
> 范围：以 STORE、SCM 为中心，标注与其余 8 个子系统（SYS、PROD、ORDER、MEMBER、STORE、SCM、MKT、INV、BEHAV、BI）的关系。

---

## 1. 全局依赖总图（组员D负责部分高亮）

```mermaid
graph TB
    subgraph 基础层
        SYS[SYS 用户管理]
    end
    subgraph 数据层
        BEHAV[BEHAV 用户行为采集]
        BI[BI 商务智能]
    end
    subgraph 业务层
        PROD[PROD 商品管理]
        INV[INV 库存管控]
        ORDER[ORDER 订单交易]
        MEMBER[MEMBER 会员管理]
        STORE[STORE 门店运营 ★组员D]
        SCM[SCM 供应链 ★组员D]
        MKT[MKT 营销活动]
    end

    %% ===== 组员D 负责的两个子系统 =====
    SCM -->|采购校验商品主数据 Feign| PROD
    SCM -.->|收货验收入库 Feign（占位）| INV
    SCM -->|到货门店查询 Feign（连通性演示）| STORE

    %% ===== 与 STORE/SCM 相关的跨组依赖（待与其他组员对齐） =====
    STORE -.->|门店补货查中心仓库存| INV
    MKT -.->|门店活动执行| STORE

    %% ===== 其余子系统间依赖（按分工方案推断，需各负责人确认） =====
    ORDER --> INV
    INV --> PROD
    BI -->|读取运营/采购数据| STORE
    BI -->|读取采购数据| SCM
    SYS -.->|统一账号/权限| STORE
    SYS -.->|统一账号/权限| SCM
```

> 实线 = 已确认或在代码中实现的依赖；虚线 = 规划中/弱依赖，需在小组评审时确认。

---

## 2. 组员D 子系统内部结构

### 2.1 STORE 内部结构

```mermaid
graph TB
    SC[StoreController] --> SS[StoreService]
    SS --> SR[InMemoryStoreRepository]
```

STORE 当前无外部强依赖：门店库存为独立台账（与 INV 中心仓解耦），补货调拨属规划中依赖。

### 2.2 SCM 内部结构

```mermaid
graph TB
    PC[ScmController] --> PS[ScmService]
    PS --> PR[InMemoryScmRepository]
    PS -->|ObjectProvider 可选| StoreClient[RemoteStoreService]
    PS -->|ObjectProvider 可选| ProdClient[RemoteProdProductService]
    StoreClient -->|HTTP| StoreAPI[/store/stores/]
    ProdClient -->|HTTP| ProdAPI[/prod/products/]
```

SCM 的两个 Feign 客户端均经 `ObjectProvider` 可选注入：对方不可达时降级跳过，采购单核心链路（创建→审批→收货）不依赖外部服务也能跑通。

---

## 3. 依赖说明文档

### 3.1 SCM → STORE（弱依赖，已实现连通性演示）

| 项目 | 内容 |
|---|---|
| 调用方式 | OpenFeign，服务名 `store-biz` 或 `store-biz.url` 直连 |
| 接口 | `GET /store/stores/{id}` |
| 业务场景 | 采购到货指定收货门店时校验门店存在；`/demo/remote-store/{id}` 连通性演示 |
| 失败策略 | STORE 不可达时返回降级提示（degraded=true），不报错 |

### 3.2 SCM → PROD（弱依赖，已实现接口契约）

| 项目 | 内容 |
|---|---|
| 调用方式 | OpenFeign，服务名 `prod-biz` 或 `prod-biz.url` 直连 |
| 接口 | `GET /prod/products/{id}` |
| 业务场景 | 创建采购单时校验 SKU 对应商品存在（number_b 的 PROD 契约） |
| 失败策略 | PROD 不可达时降级跳过校验 |

### 3.3 SCM → INV（规划中，占位）

- 收货验收（APPROVED→RECEIVED）后应调 `POST /inv/stock/in` 把货物入中心仓台账。
- 当前实现为 Feign 占位 + 日志；**行动项**：与组员B确认入库接口字段（`{skuId, quantity, reason}`）后启用真实调用。

### 3.4 STORE → INV（规划中）

- 门店补货需查询/调拨中心仓库存（`GET /inv/stock?skuId=`）。
- 当前 STORE 库存为独立台账；**行动项**：评审确认门店库存与中心仓库存是否合并建模。

### 3.5 BI → STORE / SCM、SYS → STORE / SCM（弱依赖）

- BI 读取门店运营与采购数据做报表，箭头指向被读取方。
- SYS 提供统一账号鉴权，STORE/SCM 后台接口未来接入（虚线，里程碑四）。

---

## 4. 跨组对齐清单（评审会用）

| # | 事项 | 涉及组员 | 状态 |
|---|---|---|---|
| 1 | 收货入库复用 `/inv/stock/in`，字段 `{skuId, quantity, reason}` | D、B | number_b 已实现该端点，待 SCM 启用真实调用 |
| 2 | 采购单 SKU 引用 PROD 商品 ID（long） | D、B | 契约一致，待联调 |
| 3 | 门店库存与中心仓库存建模关系（独立台账 vs 调拨） | D、B | ⚠️ 待评审确认 |
| 4 | 门店状态枚举 OPEN/CLOSED 与全组状态机命名风格 | D | 已按本组文档统一 |
| 5 | 依赖箭头方向：指向被依赖方 | 全员 | 已统一 |