# MKT + BEHAV 业务用例图（组员E）

> 子系统：MKT（营销活动）、BEHAV（用户行为采集）
> 用途：实验提交项「业务用例图」。命名规范：用例 = 动词 + 业务名词；Actor 统一使用本文档定义的中文名称。

---

## 1. Actor 定义（全组统一）

| Actor | 英文标识 | 说明 |
|---|---|---|
| 普通会员 | member | C 端消费者，浏览商品、领券、下单 |
| 营销运营 | marketer | 后台运营人员，创建/管理活动、投放优惠券 |
| 数据分析员 | analyst | 查看行为数据与画像（主要消费 BI） |
| 系统服务 | system | 其他微服务（如 ORDER 调 MKT 核销券、BI 读取行为数据） |

---

## 2. MKT 营销活动子系统用例图

```mermaid
graph LR
    marketer((营销运营))
    member((普通会员))
    system((系统服务))

    UC1[创建营销活动]
    UC2[维护活动配额与门槛]
    UC3[查询营销活动]
    UC4[发放优惠券]
    UC5[定向发券]
    UC6[核销优惠券]
    UC7[查询用户优惠券]
    UC8[领取优惠券]

    marketer --> UC1
    marketer --> UC2
    marketer --> UC3
    marketer --> UC4
    marketer --> UC5
    member --> UC8
    member --> UC7
    system --> UC6
```

### 用例说明

| 编号 | 用例 | 参与者 | 前置条件 | 主要流程 | 后置条件 |
|---|---|---|---|---|---|
| UC1 | 创建营销活动 | 营销运营 | 已登录后台 | 填写活动名称、券类型（满减/折扣）、面额、使用门槛、总配额、定向行为事件类型 → 提交 | 活动进入可投放状态 |
| UC2 | 维护活动配额与门槛 | 营销运营 | 活动已创建 | 修改配额、门槛或定向条件 | 新配置对后续发券生效 |
| UC3 | 查询营销活动 | 营销运营 | — | 按 ID 或列表查询活动 | 无 |
| UC4 | 发放优惠券 | 营销运营 | 活动存在且有配额 | 指定用户 + 活动 → 生成券码，状态 ISSUED | 用户名下多一张券 |
| UC5 | 定向发券 | 营销运营 / 系统 | 活动配置了 targetEventTypes | 先查 BEHAV 画像 → 校验事件次数达标 → 发券 | 仅达标用户收到券 |
| UC6 | 核销优惠券 | 系统服务（ORDER） | 券状态为 ISSUED | 下单时使用券 → 状态变 USED | 券不可再次使用 |
| UC7 | 查询用户优惠券 | 普通会员 | — | 按 userId 查询名下券及状态 | 无 |
| UC8 | 领取优惠券 | 普通会员 | 活动开放领取 | 用户主动领取 → 生成券 | 用户名下多一张券 |

---

## 3. BEHAV 用户行为采集子系统用例图

```mermaid
graph LR
    member((普通会员))
    system((系统服务))
    analyst((数据分析员))

    UC1[记录用户行为]
    UC2[查询用户行为]
    UC3[生成用户画像]
    UC4[查询用户画像]
    UC5[健康检查]

    system --> UC1
    member --> UC2
    system --> UC3
    analyst --> UC4
    system --> UC5
```

### 用例说明

| 编号 | 用例 | 参与者 | 前置条件 | 主要流程 | 后置条件 |
|---|---|---|---|---|---|
| UC1 | 记录用户行为 | 系统服务（各业务前端/网关） | — | 上报 userId、eventType（VIEW/CLICK/SEARCH/ADD_TO_CART/PURCHASE）、targetId | 事件入库（当前为内存） |
| UC2 | 查询用户行为 | 普通会员 / 运营 | — | 按 userId 或全量查询事件列表 | 无 |
| UC3 | 生成用户画像 | 系统服务 | 已有行为事件 | 按用户聚合事件类型计数 | 画像可被 MKT/BI 消费 |
| UC4 | 查询用户画像 | 数据分析员 / MKT | — | 按 userId 查询 eventCount 与 eventCounts | 无 |
| UC5 | 健康检查 | 系统服务 | — | GET /behav/health | 返回 ok |

---

## 4. MKT ↔ BEHAV 协作用例（跨子系统）

```mermaid
graph TB
    subgraph MKT[MKT 营销活动]
        A[定向发券 UC5]
    end
    subgraph BEHAV[BEHAV 用户行为采集]
        B[查询用户画像 UC4]
    end

    A -->|Feign: GET /behav/profiles/userId| B
    B -->|返回 eventCounts| A
```

依赖方向：**MKT → BEHAV**（箭头指向被依赖方）。MKT 在定向发券时读取 BEHAV 的用户画像；BEHAV 不感知 MKT 的存在，二者通过接口契约解耦。