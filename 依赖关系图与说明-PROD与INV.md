# PROD + INV 依赖关系图与说明（组员B）

> 箭头规则（全组统一）：**箭头指向被依赖方**。即 `A --> B` 表示 A 调用/依赖 B。
> 范围：以 PROD、INV 为中心，标注与其余 8 个子系统（SYS、PROD、ORDER、MEMBER、STORE、SCM、MKT、INV、BEHAV、BI）的关系。

---

## 1. 全局依赖总图（组员B负责部分高亮）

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
        PROD[PROD 商品管理 ★组员B]
        INV[INV 库存管控 ★组员B]
        ORDER[ORDER 订单交易]
        MEMBER[MEMBER 会员管理]
        STORE[STORE 门店运营]
        SCM[SCM 供应链]
        MKT[MKT 营销活动]
    end

    %% ===== 组员B 负责的两个子系统 =====
    INV -->|入库前校验商品存在 Feign| PROD
    PROD -->|上架前校验SKU库存 Feign| INV

    %% ===== 与 PROD/INV 相关的跨组依赖（待与其他组员对齐） =====
    ORDER -->|下单锁定/解锁库存| INV
    ORDER -->|读取商品信息| PROD
    SCM -->|采购商品主数据| PROD
    SCM -.->|收货模拟入库| INV
    STORE -.->|门店补货查库存| INV
    MKT -.->|活动商品引用| PROD

    %% ===== 其余子系统间依赖（按分工方案推断，需各负责人确认） =====
    ORDER --> MEMBER
    BI -->|读取全部业务数据| PROD
    BI -->|读取库存数据| INV
    SYS -.->|统一账号/权限| PROD
    SYS -.->|统一账号/权限| INV
```

> 实线 = 已确认或在代码中实现的依赖；虚线 = 规划中/弱依赖，需在小组评审时确认。

---

## 2. 组员B 子系统内部结构

### 2.1 PROD 内部结构

```mermaid
graph TB
    PC[ProdController] --> PS[ProductService]
    PC --> CS[CategoryService]
    PS --> PR[InMemoryProdRepository]
    CS --> PR
    PS -->|Feign 客户端 ObjectProvider 可选| Client[RemoteInvStockService]
    Client -->|HTTP| InvAPI[/inv/stock/]
```

### 2.2 INV 内部结构

```mermaid
graph TB
    IC[InvController] --> IS[InventoryService]
    IS --> IR[InMemoryInvRepository]
    IS -->|Feign 客户端 ObjectProvider 可选| Client[RemoteProdProductService]
    Client -->|HTTP| ProdAPI[/prod/products/]
```

两个服务互调均通过 `ObjectProvider` 可选注入：对方不可达时降级（PROD 上架只校验 SKU 存在；INV 入库跳过商品校验），保证单服务可独立启动演示。

---

## 3. 依赖说明文档

### 3.1 INV → PROD（强依赖，已实现）

| 项目 | 内容 |
|---|---|
| 调用方式 | OpenFeign，服务名 `prod-biz`（Nacos 发现）或 `prod-biz.url` 直连 |
| 接口 | `GET /prod/products/{id}` |
| 业务场景 | UC1 入库前校验 SKU 归属商品存在，防止给不存在的商品建库存台账 |
| 失败策略 | PROD 不可达时降级放行（`remoteProductProbe` 返回 reachable=false），README 中注明 |
| 数据契约 | 商品 ID 为 long；PROD 返回裸 JSON（Product 记录） |

### 3.2 PROD → INV（强依赖，已实现）

| 项目 | 内容 |
|---|---|
| 调用方式 | OpenFeign，服务名 `inv-biz` 或 `inv-biz.url` 直连 |
| 接口 | `GET /inv/stock?skuId=` |
| 业务场景 | UC7 上架商品前校验至少一个 SKU 可用库存 > 0（BR：上架需有货） |
| 失败策略 | INV 不可达时降级为"仅校验 SKU 存在"，上架接口不报错 |

### 3.3 ORDER → INV / PROD（跨组，需与组员C对齐）

- ORDER 下单时调 `POST /inv/stock/lock`（body: `{skuId, quantity, reason}`）预占库存；取消订单调 `POST /inv/stock/unlock` 释放。
- ORDER 读商品信息调 `GET /prod/products/{id}`。
- **行动项**：组员C（ORDER）与组员B 在评审会上确认锁/解锁接口字段名与错误码语义（number_c 工程已按此契约实现 `RemoteInvStockService`）。

### 3.4 SCM → PROD / INV（跨组，需与组员D对齐）

- SCM 创建采购单时校验商品主数据：`GET /prod/products/{id}`。
- SCM 收货验收后模拟入库：规划中调用 `POST /inv/stock/in`。
- **行动项**：组员D（SCM）已按此契约实现 Feign 客户端（number_d 工程）。

### 3.5 STORE → INV、MKT → PROD（弱依赖，规划中）

- STORE 门店补货需查询中心仓库存（`GET /inv/stock?skuId=`），当前 number_d 未实现跨服务调用，评审时确认。
- MKT 营销活动可引用商品做满减门槛校验，属里程碑四范围。

### 3.6 BI → PROD / INV、SYS → PROD / INV（弱依赖）

- BI 读取商品与库存数据做报表分析，箭头指向被读取方。
- SYS 提供统一账号/权限，PROD/INV 的后台接口未来接入 SYS 鉴权（虚线，里程碑四）。

---

## 4. 跨组对齐清单（评审会用）

| # | 事项 | 涉及组员 | 状态 |
|---|---|---|---|
| 1 | eventType 命名统一：VIEW/CLICK/SEARCH/ADD_TO_CART/PURCHASE | B、E | 已按 E 的文档执行 |
| 2 | 锁库存接口字段 `{skuId, quantity, reason}` 与解锁语义 | B、C | number_c 已实现，待联调确认 |
| 3 | 采购收货入库接口复用 `/inv/stock/in` | B、D | number_d 已实现 Feign，待确认 |
| 4 | 商品 ID/SKU ID 均为 long，全组统一 | 全员 | 已统一 |
| 5 | 依赖箭头方向：指向被依赖方 | 全员 | 已统一 |