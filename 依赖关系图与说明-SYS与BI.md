# SYS + BI 依赖关系图与说明（组员A）

> 箭头规则（全组统一）：**箭头指向被依赖方**。即 `A --> B` 表示 A 调用/依赖 B。
> 范围：以 SYS、BI 为中心，标注与其余 8 个子系统（PROD、ORDER、MEMBER、STORE、SCM、MKT、INV、BEHAV）的关系。

---

## 1. 全局依赖总图（组员A负责部分高亮）

```mermaid
graph TB
    subgraph 基础层
        SYS[SYS 用户管理 ★组员A]
    end
    subgraph 数据层
        BEHAV[BEHAV 用户行为采集]
        BI[BI 商务智能 ★组员A]
    end
    subgraph 业务层
        PROD[PROD 商品管理]
        INV[INV 库存管控]
        ORDER[ORDER 订单交易]
        MEMBER[MEMBER 会员管理]
        STORE[STORE 门店运营]
        SCM[供应链 SCM]
        MKT[MKT 营销活动]
    end

    %% ===== SYS 作为公共底座：统一账号/鉴权（虚线弱依赖，规划中接入网关） =====
    MKT -.->|统一账号/权限| SYS
    BEHAV -.->|统一账号/权限| SYS
    ORDER -.->|统一账号/权限| SYS
    MEMBER -.->|统一账号/权限| SYS
    STORE -.->|统一账号/权限| SYS
    SCM -.->|统一账号/权限| SYS
    PROD -.->|统一账号/权限| SYS

    %% ===== BI 读取各系统数据（实线为已实现/演示链路，注明规划中的为待接入） =====
    BI -->|Feign: GET /sys/users/{id} 回查用户| SYS
    BI -->|读取行为画像做分析| BEHAV
    BI -.->|读取订单数据统计GMV（规划中）| ORDER
    BI -.->|读取商品销量统计（规划中）| PROD
    BI -.->|读取会员消费统计（规划中）| MEMBER
    BI -.->|读取门店经营数据（规划中）| STORE

    %% ===== 其余子系统间依赖（按分工方案推断，需各负责人确认） =====
    ORDER --> INV
    ORDER --> PROD
    ORDER --> MEMBER
    ORDER --> MKT
    INV --> PROD
    STORE --> INV
    SCM --> STORE
    SCM --> PROD
```

> 实线 = 已确认或在代码中实现的依赖；虚线 = 规划中/弱依赖，需在小组评审时确认。
> SYS 是公共底座：所有子系统登录鉴权最终都回查 SYS（当前演示版为简单 Token 拦截器 + getUserByToken）。

---

## 2. 组员A 子系统内部结构

### 2.1 SYS 内部结构

```mermaid
graph TB
    AC[AuthController /sys/auth/**] --> AS[AuthService]
    SC[SysController /sys/users/**] --> US[UserService]
    TI[TokenInterceptor] -->|鉴权放行前校验| AS
    AS --> Repo[InMemorySysRepository]
    US --> Repo
```

SYS 对外只暴露 `/sys/**` 接口；密码 SHA-256 哈希、token→userId 会话表全部收敛在 `InMemorySysRepository` / `AuthService`，便于日后替换为 MySQL + JWT。

### 2.2 BI 内部结构

```mermaid
graph TB
    BC[BiController /bi/**] --> BS[BiService]
    RC[RemoteSysTestController /demo/remote-sys-user/{id}] --> BS
    BS --> BR[InMemoryBiRepository]
    BS -->|ObjectProvider 可选注入| BFeign[RemoteSysUserService]
    BFeign -->|Feign → sys-biz| SYS[/GET /sys/users/{id}/]
```

BI 对 SYS 的调用收敛在 `RemoteSysUserService` 一个 Feign 客户端中，并以 `ObjectProvider` 可选注入 —— **SYS 不可达时 KPI/报表逻辑完全不受影响**（降级返回说明）。

---

## 3. 依赖说明文档

### 3.1 SYS → 各业务子系统（公共底座，被依赖）

| 项目 | 内容 |
|---|---|
| 调用方式 | 其他服务携带 Authorization 头访问 `/sys/users/{id}`；正式方案走网关统一鉴权 + Feign `getUserByToken` |
| 接口 | `GET /sys/users/{id}`、`POST /sys/auth/login`（签发 token） |
| 业务场景 | MKT/BEHAV/ORDER/MEMBER/STORE/SCM/PROD 全部子系统的统一账号体系：登录取 token → 各服务校验 token 有效性 |
| 失败策略 | SYS 不可达时各子系统当前演示版不强制鉴权（保持免登录便于联调）；上线前需接入网关 fail-fast |
| 数据契约 | userId 为 long；token 为 UUID 字符串（演示版，非 JWT） |

### 3.2 BI → SYS（弱依赖，已实现演示链路）

| 项目 | 内容 |
|---|---|
| 调用方式 | OpenFeign，服务名 `sys-biz`（Nacos 发现）或 `sys-biz.url` 直连（env：`BI_SYS_BIZ_URL`） |
| 接口 | `GET /sys/users/{id}` |
| 返回 | 用户 JSON（id/username/nickname/role/status/createdAt） |
| 业务场景 | UC5 连通性验证 `/demo/remote-sys-user/{id}`；报表中回查用户昵称展示 |
| 失败策略 | `ObjectProvider` 可选注入 + try/catch 降级：SYS 不可达时返回 `{remote:false, message:...}`，BI 的 KPI/报表接口完全不受影响 |
| 数据契约 | userId 为 long；BI 上报事件时的 userId 语义上指向 SYS 用户 ID（字符串形式，建议全组统一） |

### 3.3 BI → BEHAV（跨组，规划中）

- 规划：BI 读取 BEHAV `/behav/profiles/{userId}` 行为画像，支撑转化漏斗、活跃分析报表。
- 当前 BI 只消费自身上报的指标事件；BEHAV 仓库已有 `/demo/remote-bi-*` 反向联调接口可验证链路。
- **行动项**：与组员E评审时确认画像字段契约（userId/eventCount/eventCounts）。

### 3.4 BI → ORDER/PROD/MEMBER/STORE（跨组，规划中）

| 依赖 | 调用方式 | 业务场景 | 失败策略 |
|---|---|---|---|
| BI → ORDER | Feign（规划中） | 统计 GMV、订单量、客单价进 KPI | 报表降级为仅自身指标 |
| BI → PROD | Feign（规划中） | 商品销量 TopN、品类占比 | 同上 |
| BI → MEMBER | Feign（规划中） | 会员复购率、等级分布 | 同上 |
| BI → STORE | Feign（规划中） | 门店坪效、区域对比 | 同上 |

- 统一原则：BI 是纯读取方，任何业务系统不可达都不应阻塞报表生成；报表 Map 中按数据源分节输出，缺失节标注"暂不可用"。

### 3.5 SYS 与 BI 之间无循环依赖

- BI → SYS 单向；SYS 不调用 BI。BI 上报的指标事件（POST /bi/events）由各业务系统/网关发起，SYS 不参与。

---

## 4. 依赖风险与对齐清单

| # | 风险 | 影响 | 负责人 | 状态 |
|---|---|---|---|---|
| 1 | SYS token 为内存 UUID，重启即全员掉线 | 联调中断需重新登录 | 组员A | 已知边界，课程演示可接受 |
| 2 | 各子系统鉴权接入进度不一 | 部分接口裸奔 | 全组 | 建议网关统一拦截 + 回查 SYS |
| 3 | BI 报表数据源多为规划中 | 报表口径不完整 | 组员A + 各组 | 评审时逐节确认字段契约 |
| 4 | userId 类型不统一（SYS long / BEHAV string） | 跨系统关联失真 | 全组 | 建议统一为字符串透传 |
| 5 | Nacos 地址/namespace 不一致 | Feign 调用找不到实例 | 全组（组员A汇总） | 已统一为 `BI_NACOS_ADDR` / `public` / `DEFAULT_GROUP` |
| 6 | 内存存储重启丢数据 | 用户/指标事件丢失 | 组员A | 已知边界，演示可接受；SYS 预置 admin/member1 兜底 |

---

## 5. 接口契约速查（供其他组员引用）

### SYS 提供的接口（被全组依赖时参考）

| 方法 | 路径 | 鉴权 | 用途 |
|---|---|---|---|
| POST | `/sys/auth/register` | 免 | 用户注册 |
| POST | `/sys/auth/login` | 免 | 登录取 token |
| POST | `/sys/auth/logout` | 免 | 登出作废 token |
| GET | `/sys/users/{id}` | Token | 按 ID 回查用户（BI 等使用） |
| GET | `/sys/users?keyword=&page=&size=` | Token | 分页+关键字检索 |
| PUT | `/sys/users/{id}/status` | Token | 启用/禁用 |
| PUT | `/sys/users/{id}/nickname` | Token | 修改昵称 |
| GET | `/sys/health` | 免 | 健康检查 |

### BI 提供的接口（数据分析员/报表消费方使用）

| 方法 | 路径 | 用途 |
|---|---|---|
| POST | `/bi/events` | 上报指标事件 |
| GET | `/bi/kpi` | KPI 汇总 |
| GET | `/bi/activity/{userId}` | 用户活跃度 |
| GET | `/bi/report` | 经营报表 |
| GET | `/demo/remote-sys-user/{id}` | Feign→SYS 连通性测试 |
| GET | `/bi/health` | 健康检查 |