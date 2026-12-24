# MKT + BEHAV 依赖关系图与说明（组员E）

> 箭头规则（全组统一）：**箭头指向被依赖方**。即 `A --> B` 表示 A 调用/依赖 B。
> 范围：以 MKT、BEHAV 为中心，标注与其余 8 个子系统（SYS、PROD、ORDER、MEMBER、STORE、SCM、MKT、INV、BI）的关系。

---

## 1. 全局依赖总图（组员E负责部分高亮）

```mermaid
graph TB
    subgraph 基础层
        SYS[SYS 用户管理]
    end
    subgraph 数据层
        BEHAV[BEHAV 用户行为采集 ★组员E]
        BI[BI 商务智能]
    end
    subgraph 业务层
        PROD[PROD 商品管理]
        INV[INV 库存管控]
        ORDER[ORDER 订单交易]
        MEMBER[MEMBER 会员管理]
        STORE[STORE 门店运营]
        SCM[SCM 供应链]
        MKT[MKT 营销活动 ★组员E]
    end

    %% ===== 组员E 负责的两个子系统 =====
    MKT -->|定向发券前查画像 Feign| BEHAV
    MKT -.->|核销结果回流行为 PURCHASE 事件| BEHAV
    BI -->|读取行为数据做分析| BEHAV

    %% ===== 与 MKT/BEHAV 相关的跨组依赖（待与其他组员对齐） =====
    ORDER -->|下单时核销优惠券| MKT
    MEMBER -->|会员标签供定向参考| MKT
    PROD -->|targetId 引用商品| BEHAV
    BI -->|画像数据支撑报表| BEHAV

    %% ===== 其余子系统间依赖（按分工方案推断，需各负责人确认） =====
    ORDER --> INV
    ORDER --> PROD
    ORDER --> MEMBER
    INV --> PROD
    STORE --> INV
    SCM --> STORE
    SCM --> PROD
    SYS -.->|统一账号/权限| MKT
    SYS -.->|统一账号/权限| BEHAV
```

> 实线 = 已确认或在代码中实现的依赖；虚线 = 规划中/弱依赖，需在小组评审时确认。

---

## 2. 组员E 子系统内部依赖

### 2.1 MKT 内部结构

```mermaid
graph TB
    Controller[MarketingController / RemoteBehavTestController] --> Service[MarketingService]
    Service --> Repo[InMemoryMarketingRepository]
    Service -->|Feign 客户端| Client[RemoteBehaviorProfileService]
    Client -->|HTTP| BehavAPI[/behav/profiles/]
```

MKT 对外只暴露 `/mkt/**` 接口；对 BEHAV 的调用收敛在 `RemoteBehaviorProfileService` 一个 Feign 客户端中，便于替换为直连 URL 或 Mock。

### 2.2 BEHAV 内部结构（已有代码）

```mermaid
graph TB
    BC[BehaviorController] --> BS[BehaviorService]
    BS --> BR[InMemoryBehaviorRepository]
    BTC[RemoteBiTestController] --> BFeign[RemoteBiQueryService]
    BFeign -->|Feign → bi-biz| BI[/query/test, /query/kpi/]
```

---

## 3. 依赖说明文档

### 3.1 MKT → BEHAV（强依赖，已实现）

| 项目 | 内容 |
|---|---|
| 调用方式 | OpenFeign，服务名 `behav-biz`（Nacos 发现）或 `behav-biz.url` 直连 |
| 接口 | `GET /behav/profiles/{userId}` |
| 返回 | `{userId, eventCount, eventCounts: {VIEW: n, ...}}` |
| 业务场景 | UC5 定向发券：活动配置 `targetEventTypes`（如 `[ADD_TO_CART]`），MKT 校验用户该事件次数 > 0 才发券 |
| 失败策略 | BEHAV 不可达时定向发券接口报错；普通发券 `/mkt/coupons/issue` 不依赖 BEHAV，可降级使用 |
| 数据契约 | userId 字符串；eventType 建议统一为 VIEW / CLICK / SEARCH / ADD_TO_CART / PURCHASE |

### 3.2 ORDER → MKT（跨组，需与组员C对齐）

- ORDER 下单结算时调用 `POST /mkt/coupons/{id}/use` 核销优惠券。
- 需要约定：券归属校验（userId 必须匹配）、核销失败的回滚语义、以及 ORDER 是否回传 PURCHASE 行为事件到 BEHAV。
- **行动项**：组员C（ORDER）与组员E 在评审会上确认核销接口字段与错误码。

### 3.3 MEMBER → MKT（跨组，弱依赖）

- 规划：MEMBER 提供会员等级/标签，MKT 可作为定向条件之一（如"金卡会员专属券"）。
- 当前实现未接入，仅在活动模型中预留 `targetEventTypes` 扩展空间。

### 3.4 BI → BEHAV（跨组，组员A负责）

- BI 读取行为数据做报表分析；BEHAV 已提供 `/demo/remote-bi-*` 反向联调接口验证链路。
- 与 MKT 无直接依赖，但 BI 的转化漏斗报表会引用 MKT 的发券/核销数据（规划中）。

### 3.5 PROD → BEHAV（跨组，弱依赖）

- 行为事件的 `targetId` 语义上指向商品 ID，但 BEHAV 当前不校验商品存在性，属于**数据语义依赖**而非运行时调用。
- 建议全组统一：`targetId` 前缀区分对象类型（如 `product-1`、`campaign-2`）。

### 3.6 SYS → MKT / BEHAV（基础底座）

- 当前两个服务均未启用 PIG Resource Server，接口无 Token；上线前需接入 SYS 统一鉴权。
- 演示环境保持免登录，便于联调。

---

## 4. 依赖风险与对齐清单

| # | 风险 | 影响 | 负责人 | 状态 |
|---|---|---|---|---|
| 1 | ORDER 核销券的接口契约未定 | 下单流程无法闭环 | 组员C + 组员E | 待评审 |
| 2 | eventType 命名不统一 | 画像统计失真、定向失效 | 全组 | 建议按本文 3.1 约定执行 |
| 3 | Nacos 地址/namespace 不一致 | Feign 调用找不到实例 | 全组（组员A汇总） | 已统一为 `BI_NACOS_ADDR` / `public` / `DEFAULT_GROUP` |
| 4 | 内存存储重启丢数据 | 演示数据丢失 | 组员E | 已知边界，课程演示可接受 |
| 5 | BEHAV 注册 IP 不可达 | 其他组员无法调用 | 组员E | 启动时设置 `MKT_DISCOVERY_IP` / `BEHAV_DISCOVERY_IP` 为宿主机局域网 IP |

---

## 5. 接口契约速查（供其他组员引用）

### MKT 提供的接口（被 ORDER/MEMBER 依赖时参考）

| 方法 | 路径 | 用途 |
|---|---|---|
| POST | `/mkt/campaigns` | 创建营销活动 |
| GET | `/mkt/campaigns` | 查询全部活动 |
| GET | `/mkt/campaigns/{id}` | 查询活动详情 |
| POST | `/mkt/coupons/issue` | 普通发券（不校验画像） |
| POST | `/mkt/coupons/targeted-issue` | 定向发券（依赖 BEHAV） |
| GET | `/mkt/coupons?userId=` | 查询用户券 |
| POST | `/mkt/coupons/{id}/use` | 核销券（供 ORDER 调用） |
| GET | `/mkt/health` | 健康检查 |

### BEHAV 提供的接口（MKT/BI 依赖）

见 [behav/docs](../behav/docs) 与仓库内《发给组员-调用BEHAV用户行为微服务接口说明.md》。