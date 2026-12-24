# SYS + BI 业务用例图（组员A）

> 子系统：SYS（用户管理）、BI（商务智能）
> 用途：实验提交项「业务用例图」。命名规范：用例 = 动词 + 业务名词；Actor 统一使用本文档定义的中文名称。

---

## 1. Actor 定义（全组统一）

| Actor | 英文标识 | 说明 |
|---|---|---|
| 系统管理员 | admin | 平台后台管理人员，维护用户账号与状态 |
| 普通会员 | member | C 端消费者，注册、登录平台，浏览/下单 |
| 数据分析员 | analyst | 查看 KPI 与报表，做经营分析决策 |
| 系统服务 | system | 其他微服务（如 BI 调 SYS 鉴权/回查用户、各服务上报指标事件） |

---

## 2. SYS 用户管理子系统用例图

```mermaid
graph LR
    admin((系统管理员))
    member((普通会员))
    system((系统服务))

    UC1[注册用户]
    UC2[登录系统]
    UC3[退出登录]
    UC4[查询用户信息]
    UC5[分页检索用户]
    UC6[启用禁用用户]
    UC7[修改用户昵称]
    UC8[Token鉴权校验]

    member --> UC1
    member --> UC2
    member --> UC3
    admin --> UC4
    admin --> UC5
    admin --> UC6
    member --> UC7
    system --> UC8
```

### 用例说明

| 编号 | 用例 | 参与者 | 前置条件 | 主要流程 | 后置条件 |
|---|---|---|---|---|---|
| UC1 | 注册用户 | 普通会员 | — | 提交用户名+密码（6-64位）→ 校验用户名唯一 → SHA-256 哈希存库，默认 MEMBER 角色 | 新用户状态 ACTIVE，可登录 |
| UC2 | 登录系统 | 普通会员 / 系统管理员 | 账号已注册且未禁用 | 提交用户名+密码 → SHA-256 比对 → 签发 UUID token（内存 token→userId） | 返回 token+用户信息；后续请求携带 Authorization 头 |
| UC3 | 退出登录 | 普通会员 / 系统管理员 | 已登录持有 token | 携带 token 调 logout → 从会话表移除 | token 立即失效 |
| UC4 | 查询用户信息 | 系统管理员 / 系统服务 | — | GET /sys/users/{id} 按 ID 回查（供 BI 等微服务鉴权后取用户） | 无 |
| UC5 | 分页检索用户 | 系统管理员 | 已登录（有效 token） | GET /sys/users?keyword=&page=&size= → 用户名/昵称关键字过滤 + 分页 | 返回 PageResult(records/total/page/size) |
| UC6 | 启用禁用用户 | 系统管理员 | 用户存在且已登录 | PUT /sys/users/{id}/status body={"active":false} → 状态改 DISABLED | 被禁用用户不能登录，已有 token 校验仍通过（简化版） |
| UC7 | 修改用户昵称 | 普通会员 | 已登录 | PUT /sys/users/{id}/nickname body={"nickname":"新昵称"} → 非空校验后更新 | 昵称更新生效 |
| UC8 | Token鉴权校验 | 系统服务 | 用户已登录取得 token | 其他微服务/拦截器调 getUserByToken(token) → 有效返回用户，否则抛异常（HTTP 401） | 无状态变更 |

---

## 3. BI 商务智能子系统用例图

```mermaid
graph LR
    analyst((数据分析员))
    system((系统服务))

    UC1[上报指标事件]
    UC2[查询KPI汇总]
    UC3[查询用户活跃度]
    UC4[查看经营报表]
    UC5[验证SYS连通性]
    UC6[健康检查]

    system --> UC1
    analyst --> UC2
    analyst --> UC3
    analyst --> UC4
    system --> UC5
    system --> UC6
```

### 用例说明

| 编号 | 用例 | 参与者 | 前置条件 | 主要流程 | 后置条件 |
|---|---|---|---|---|---|
| UC1 | 上报指标事件 | 系统服务（各业务前端/网关） | — | POST /bi/events body={metric,value,userId} → 内存追加事件点，userId 非空时累加该用户活跃度 | 事件进入 KPI 统计口径 |
| UC2 | 查询KPI汇总 | 数据分析员 | 已有事件数据 | GET /bi/kpi → 返回总事件数、各 metric 计数、全局平均值 | 无 |
| UC3 | 查询用户活跃度 | 数据分析员 | — | GET /bi/activity/{userId} → 返回该用户事件次数（无记录返回 0） | 无 |
| UC4 | 查看经营报表 | 数据分析员 | 已有事件数据 | GET /bi/report → 拼装 KPI + 活跃度 Top10 + 匿名事件数 | 无 |
| UC5 | 验证SYS连通性 | 系统服务（联调） | BI 配置 sys-biz.url 或 Nacos 可达 | GET /demo/remote-sys-user/{id} → Feign 调 SYS GET /sys/users/{id}；SYS 不可达返回降级说明不报错 | 验证跨服务链路 |
| UC6 | 健康检查 | 系统服务 | — | GET /bi/health | 返回 ok |

---

## 4. BI ↔ SYS 协作用例（跨子系统）

```mermaid
graph TB
    subgraph BI[BI 商务智能]
        A[验证SYS连通性 UC5]
    end
    subgraph SYS[SYS 用户管理]
        B[查询用户信息 UC4]
    end

    A -->|Feign: GET /sys/users/{id}| B
    B -->|返回用户 JSON| A
```

依赖方向：**BI → SYS**（箭头指向被依赖方）。BI 通过 Feign 回查 SYS 用户信息用于报表展示；SYS 不感知 BI 的存在，二者通过接口契约解耦。SYS 同时作为全组公共底座，向 MKT/BEHAV/ORDER/MEMBER/STORE/SCM/PROD 提供统一账号鉴权（详见《依赖关系图与说明-SYS与BI.md》）。