# ORDER + MEMBER 依赖关系图与说明（组员C）

> 箭头规则（全组统一）：**箭头指向被依赖方**。即 `A --> B` 表示 A 调用/依赖 B。
> 范围：以 ORDER、MEMBER 为中心，标注与其余 8 个子系统（SYS、PROD、ORDER、MEMBER、STORE、SCM、MKT、INV、BEHAV、BI）的关系。

---

## 1. 全局依赖总图（组员C负责部分高亮）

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
        ORDER[ORDER 订单交易 ★组员C]
        MEMBER[MEMBER 会员管理 ★组员C]
        STORE[STORE 门店运营]
        SCM[SCM 供应链]
        MKT[MKT 营销活动]
    end

    %% ===== 组员C 负责的两个子系统 =====
    ORDER -->|下单前读会员等级/赠分 Feign| MEMBER
    ORDER -->|下单锁定/取消解锁库存 Feign| INV
    ORDER -->|下单核销优惠券 Feign| MKT

    %% ===== 与 ORDER/MEMBER 相关的跨组依赖（待与其他组员对齐） =====
    ORDER -.->|读取商品信息补全明细| PROD
    MEMBER -.->|会员标签供定向参考| MKT
    BI -->|读取订单数据做报表| ORDER
    BI -->|读取会员数据做报表| MEMBER

    %% ===== 其余子系统间依赖（按分工方案推断，需各负责人确认） =====
    INV --> PROD
    STORE -.-> INV
    SCM -.-> INV
    SYS -.->|统一账号/权限| ORDER
    SYS -.->|统一账号/权限| MEMBER
```

> 实线 = 已确认或在代码中实现的依赖；虚线 = 规划中/弱依赖，需在小组评审时确认。

---

## 2. 组员C 子系统内部结构

### 2.1 ORDER 内部结构

```mermaid
graph TB
    OC[OrderController] --> OS[OrderService]
    OS --> OR[InMemoryOrderRepository]
    OS -->|ObjectProvider 可选| MemberClient[RemoteMemberService]
    OS -->|ObjectProvider 可选| InvClient[RemoteInvStockService]
    OS -->|ObjectProvider 可选| MktClient[RemoteMktCouponService]
    MemberClient -->|HTTP| MemberAPI[/member/profiles/]
    InvClient -->|HTTP| InvAPI[/inv/stock/lock, unlock/]
    MktClient -->|HTTP| MktAPI[/mkt/coupons/id/use/]
```

### 2.2 MEMBER 内部结构

```mermaid
graph TB
    MC[MemberController] --> MS[MemberService]
    MS --> MR[InMemoryMemberRepository]
```

MEMBER 无外部强依赖（账号体系未来接 SYS，虚线）；ORDER 的三个 Feign 客户端均可选注入：对方不可达时核心下单链路降级继续，保证单服务可独立演示。

---

## 3. 依赖说明文档

### 3.1 ORDER → MEMBER（强依赖，已实现）

| 项目 | 内容 |
|---|---|
| 调用方式 | OpenFeign，服务名 `member-biz` 或 `member-biz.url` 直连 |
| 接口 | `GET /member/profiles?userId=`（读档案）、`POST /member/points/add`（下单赠分） |
| 业务场景 | 下单前读会员等级做权益判断；支付成功后赠积分、累加消费触发升级 |
| 失败策略 | MEMBER 不可达时降级跳过，订单照常创建 |
| 数据契约 | userId 为 long；返回裸 JSON Member（memberId/level/points/totalSpent） |

### 3.2 ORDER → INV（强依赖，已实现）

| 项目 | 内容 |
|---|---|
| 调用方式 | OpenFeign，服务名 `inv-biz` 或 `inv-biz.url` 直连 |
| 接口 | `POST /inv/stock/lock`、`POST /inv/stock/unlock`，body `{skuId, quantity}` |
| 业务场景 | 创建订单预占库存（防超卖）；取消订单释放预占 |
| 失败策略 | INV 返回 4xx/5xx（库存不足）时下单中止；不可达时降级跳过 |
| 数据契约 | skuId 为字符串（演示版用 SKU 编码），与组员B的 number_b 联调时需确认 long/string 统一 |

### 3.3 ORDER → MKT（强依赖，已实现）

| 项目 | 内容 |
|---|---|
| 调用方式 | OpenFeign，服务名 `mkt-biz` 或 `mkt-biz.url` 直连 |
| 接口 | `POST /mkt/coupons/{id}/use` |
| 业务场景 | 下单携带 couponId 时核销优惠券（与组员E的 learning_pig_weifuwu/mkt 契约一致） |
| 失败策略 | 券不存在/已用返回 4xx/5xx，下单中止；MKT 不可达时降级跳过 |

### 3.4 ORDER → PROD（弱依赖，规划中）

- 订单明细的 productName 当前由前端传入或退化为 skuId；规划中调 `GET /prod/products/{id}` 补全商品快照。
- **行动项**：与组员B确认商品 ID 类型后实现。

### 3.5 BI → ORDER / MEMBER、SYS → ORDER / MEMBER（弱依赖）

- BI 读取订单/会员数据做经营报表，箭头指向被读取方。
- SYS 提供统一账号鉴权，ORDER/MEMBER 后台接口未来接入（虚线，里程碑四）。

---

## 4. 跨组对齐清单（评审会用）

| # | 事项 | 涉及组员 | 状态 |
|---|---|---|---|
| 1 | 锁/解锁库存接口 `{skuId, quantity}`，解锁走独立 `/unlock` 端点 | C、B | number_c 已按 number_b 契约修正 |
| 2 | 券核销 `POST /mkt/coupons/{id}/use` | C、E | 与 learning_pig_weifuwu/mkt 一致 |
| 3 | skuId 类型：演示版 ORDER 用 String、INV/PROD 用 long，联调前需统一 | B、C | ⚠️ 待评审确认 |
| 4 | 会员档案主键：memberId 字符串（M0001）与 userId long 并存 | C、A(SYS) | 已按 userId 关联 SYS 账号 |
| 5 | MEMBER 赠分/消费入账由 ORDER 支付回调触发 | C | number_c 内已留接口，跨服务调用待联调 |