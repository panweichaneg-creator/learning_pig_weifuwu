# ORDER + MEMBER 业务用例图（组员C）

> 子系统：ORDER（订单交易）、MEMBER（会员管理）
> 用途：实验提交项「业务用例图」。命名规范：用例 = 动词 + 业务名词；Actor 统一使用本文档定义的中文名称。

---

## 1. Actor 定义（全组统一）

| Actor | 英文标识 | 说明 |
|---|---|---|
| 普通会员 | member | C 端消费者，下单、支付、查看订单与会员权益 |
| 订单管理员 | order-admin | 后台人员，发货、处理异常订单 |
| 系统服务 | system | 其他微服务（如 MKT 核销由 ORDER 触发、BI 读取订单数据） |

---

## 2. ORDER 订单交易子系统用例图

```mermaid
graph LR
    member((普通会员))
    orderAdmin((订单管理员))
    system((系统服务))

    UC1[创建订单]
    UC2[支付订单]
    UC3[发货订单]
    UC4[确认收货]
    UC5[取消订单]
    UC6[查询订单列表]
    UC7[查询订单详情]
    UC8[核销优惠券]

    member --> UC1
    member --> UC2
    member --> UC4
    member --> UC5
    member --> UC6
    member --> UC7
    orderAdmin --> UC3
    system --> UC8
```

### 用例说明

| 编号 | 用例 | 参与者 | 前置条件 | 主要流程 | 后置条件 |
|---|---|---|---|---|---|
| UC1 | 创建订单 | 普通会员 | 已登录；SKU 有效 | 校验明细非空 → 锁定库存（经 INV Feign，不可达时降级跳过）→ 计算总额 → 核销优惠券（经 MKT Feign，可选）→ 保存订单 PENDING_PAYMENT | 订单生成，库存预占 |
| UC2 | 支付订单 | 普通会员 | 状态为 PENDING_PAYMENT | 模拟支付回调：PENDING_PAYMENT→PAID；非法流转拒绝 | 订单进入待发货 |
| UC3 | 发货订单 | 订单管理员 | 状态为 PAID | PAID→SHIPPED；非法流转拒绝 | 订单进入待收货 |
| UC4 | 确认收货 | 普通会员 | 状态为 SHIPPED | SHIPPED→COMPLETED | 订单完成 |
| UC5 | 取消订单 | 普通会员 | 状态为 PENDING_PAYMENT | 取消订单 → 解锁库存（经 INV Feign）；已支付订单不能直接取消 | 库存预占释放 |
| UC6 | 查询订单列表 | 普通会员 | — | 按 userId 查询名下订单（时间倒序） | 无 |
| UC7 | 查询订单详情 | 普通会员 / 订单管理员 | 订单存在 | 按 ID 查订单与明细行 | 无 |
| UC8 | 核销优惠券 | 系统服务（MKT/ORDER） | 券状态 ISSUED | 下单携带 couponId → 调 MKT `POST /mkt/coupons/{id}/use` | 券变 USED |

---

## 3. MEMBER 会员管理子系统用例图

```mermaid
graph LR
    member((普通会员))
    system((系统服务))

    UC1[查询会员档案]
    UC2[注册会员档案]
    UC3[升级会员等级]
    UC4[增加会员积分]
    UC5[扣减会员积分]
    UC6[查询积分流水]
    UC7[记录消费金额]

    member --> UC1
    member --> UC6
    system --> UC2
    system --> UC3
    system --> UC4
    system --> UC5
    system --> UC7
```

### 用例说明

| 编号 | 用例 | 参与者 | 前置条件 | 主要流程 | 后置条件 |
|---|---|---|---|---|---|
| UC1 | 查询会员档案 | 普通会员 / 系统服务 | — | 按 userId 查档案；不存在时自动注册普通会员（懒建档，ORDER 下单前读等级用） | 档案存在 |
| UC2 | 注册会员档案 | 系统服务 | userId 无档案 | 手动建档：初始 NORMAL、0 积分、memberId=`M+4位序号` | 会员入库 |
| UC3 | 升级会员等级 | 系统服务 | 有档案 | 按累计消费重算目标等级（SILVER≥1000 / GOLD≥5000 / PLATINUM≥20000），只升不降 | 等级更新 |
| UC4 | 增加会员积分 | 系统服务（ORDER 下单赠分） | 有档案 | points 增加 → 写正向流水 | 积分增加 |
| UC5 | 扣减会员积分 | 系统服务（积分兑换） | 积分余额足够 | 余额不足抛业务异常；扣减 → 写负向流水 | 积分减少 |
| UC6 | 查询积分流水 | 普通会员 | 有档案 | 按 memberId 返回全部积分变动记录 | 无 |
| UC7 | 记录消费金额 | 系统服务（ORDER 支付成功） | 有档案 | totalSpent 累加 → 触发等级重算 | 累计消费更新 |

---

## 4. 跨子系统用例关联

- **UC1 创建订单（ORDER）→ 锁定库存（INV）**：`POST /inv/stock/lock`，body `{skuId, quantity}`；取消时 `POST /inv/stock/unlock`。契约与组员B对齐。
- **UC8 核销优惠券（ORDER→MKT）**：`POST /mkt/coupons/{id}/use`。契约与组员E对齐。
- **UC1/UC7 读会员（ORDER→MEMBER）**：`GET /member/profiles?userId=`，返回裸 JSON Member；下单赠分调 `POST /member/points/add`。
- 三个 Feign 客户端均经 `ObjectProvider` 可选注入 + url 直连兜底，任一外部服务不可达时核心下单链路降级继续（README 注明）。