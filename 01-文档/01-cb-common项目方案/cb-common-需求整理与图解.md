# cb-common 项目基础包 · 需求整理与图解

> 整理日期：2026-12-12
> 需求来源：Benson PENG 微信需求截图（参考代码 interceptor.zip）+ 后续技术调研与方案讨论
> 文档定位：把分散在截图、对话、两份技术方案里的需求重新归并成一份「需求基线 + 全景图」，便于阅读、评审与团队对齐；具体技术实现见姊妹篇（文末导航）。

---

## 1. 需求从哪来：原始诉求

### 1.1 截图原文（Benson PENG，2026-12）

- 参考代码：`interceptor.zip`（内部代码，GitHub 无同名同内容唯一来源；已确认不再纠结，改为按实际需求在 GitHub 捞最佳实践）。
- **先做第一步**：`cb-common-starter`（technical，shared for all CB），包含 4 个要点：
  - `spring boot version`
  - `other common lib version`
  - `logging aspect (http controller, websocket, service)`
  - `logger (trace id)`
- **Next step（TBD）**：CBOL common libs for different applications，规划 4 个业务域 Starter：
  - `cb-cbol-chat-engine-common-starter`
  - `cb-cbol-chat-history-common-starter`
  - `cb-cbol-connector-common-starter`
  - `cb-cbol-auth-common-starter`

### 1.2 原始表述 → 规范化需求

| 原始表述 | 规范化需求 | 本质归类 |
|---|---|---|
| spring boot version | 统一 Spring Boot 框架基线（含 JDK、Spring Cloud 等配套版本），杜绝各应用版本漂移 | 版本治理 |
| other common lib version | 用 BOM / 父 POM `dependencyManagement` 统一内部库与三方库版本，业务侧不写版本号 | 版本治理 |
| logging aspect (http controller, websocket, service) | 统一日志切面，覆盖 HTTP Controller、WebSocket、Service 三类入口，记录入参 / 出参 / 异常 / 耗时 | 技术日志 |
| logger (trace id) | 基于 SLF4J MDC 生成、透传、回写 traceId，串联 Controller→Service→WebSocket→跨线程/跨服务 | 链路追踪 |
| cb-common-starter (shared for all CB) | 所有 CB 应用共享的技术底座 Starter，引入即生效、可开关、可覆盖 | 复用与装配 |
| CBOL 四个 starter（TBD） | 在技术底座之上，按业务应用域沉淀公共能力（二期，范围待定） | 业务域复用 |

> 后续讨论中新增的工程诉求：**common 包依赖的 Spring Boot 会频繁升级**，需要一套兼容 / 升级方案（BOM + SemVer + 兼容矩阵 + CI 多版本 + 升级 SOP），已单独成篇。

---

## 2. 需求全景：一张图看懂

### 2.1 需求思维导图

```mermaid
mindmap
  root(("项目基础包建设"))
    第一步 cb-common-starter
      统一版本
        Spring Boot 基线
        公共库 BOM
      日志切面
        HTTP Controller
        WebSocket
        Service
      链路 traceId
        MDC 上下文
        跨线程跨服务透传
      可升级兼容
        兼容矩阵
        CI 多版本
        升级 SOP
    第二步 CBOL 业务域
      chat-engine
      chat-history
      connector
      auth
    工程保障
      自动装配
      配置开关
      单测与集成测试
      中英文档
```

### 2.2 两层体系与依赖关系

```mermaid
flowchart TD
    APP["CB 业务应用群<br/>chat-engine · chat-history · connector · auth"]
    subgraph L2["第二层：CBOL 业务域公共库（TBD，后续）"]
        direction LR
        B1["cb-cbol-chat-engine"]
        B2["cb-cbol-chat-history"]
        B3["cb-cbol-connector"]
        B4["cb-cbol-auth"]
    end
    subgraph L1["第一层：cb-common-starter（本次先做 · 技术底座）"]
        direction LR
        C1["统一 SB 版本"]
        C2["统一公共库 BOM"]
        C3["三类日志切面"]
        C4["traceId 链路"]
    end
    APP --> L2
    L2 --> L1
    APP -. 也可直接依赖 .-> L1
```

**读图要点**

- 第一层是**技术底座**：与具体业务无关，所有 CB 应用共享，本次先做；
- 第二层是**业务域公共库**：在底座之上按应用域沉淀（如 chat-engine 专属的会话/引擎能力），范围 TBD；
- 依赖方向只能从上到下：业务应用 → CBOL 业务 Starter → cb-common-starter，**禁止反向依赖**。

---

## 3. 第一期 cb-common-starter 需求规格

### 3.1 需求项拆解（含建议验收标准）

| 编号 | 需求项 | 关键功能点 | 建议验收标准 | 优先级 |
|---|---|---|---|---|
| R1 | 统一 Spring Boot 版本 | 锁定 JDK21 + Spring Boot 4.1.x 基线，统一 Spring Cloud / 配套库版本 | 所有 CB 应用经 BOM 继承同一基线；`mvn dependency:tree` 无 SB 版本漂移 | P0 |
| R2 | 统一其他公共库版本 | `cb-common-dependencies` BOM + 父 POM `dependencyManagement` 管理内部库与三方库 | 业务 POM 不写版本号（除 BOM 导入）；升级只改 BOM 一处 | P0 |
| R3 | 三类日志切面 | HTTP Controller、WebSocket、Service 统一记录入参 / 出参 / 异常 / 耗时；脱敏、截断、慢请求阈值可配 | 三类入口均有结构化日志；脱敏 / 截断 / 开关有单测与集成测试 | P0/P1 |
| R4 | traceId 链路 | MDC 生成 / 解析 / 透传 / 响应头回写；覆盖 HTTP→Service→WebSocket→线程池 / Feign / MQ | 同一请求全链路同一 traceId；异常路径 MDC 精准清理不污染宿主；响应头可回写 | P0/P1 |
| R5 | 可升级与多版本兼容 | BOM + SemVer + 兼容矩阵 + CI 多版本矩阵 + 大版本升级 SOP | SB 补丁升级由机器人提 PR 并经矩阵验证；大版本有 OpenRewrite + 迁移手册 | P1 |

> R1–R4 来自截图原始需求；R5 来自后续「common 包 Spring Boot 经常升级」的补充诉求。

### 3.2 需求 → 工程模块映射

```mermaid
flowchart LR
    subgraph 需求["需求项"]
        R1["R1 统一 SB 版本"]
        R2["R2 统一公共库版本"]
        R3["R3 三类日志切面"]
        R4["R4 traceId 链路"]
        R5["R5 可升级兼容"]
    end
    subgraph 模块["工程模块 / 包"]
        M1["父 POM + cb-common-dependencies BOM"]
        M2["web 包：TraceIdFilter / 访问日志 Filter"]
        M3["aspect 包：Controller / Service 切面"]
        M4["websocket 包：握手拦截 + 消息装饰"]
        M5["trace 包：解析链 / TraceScope / 透传"]
        M6["CI 矩阵 + 兼容矩阵 + 升级 SOP"]
    end
    R1 --> M1
    R2 --> M1
    R3 --> M2
    R3 --> M3
    R3 --> M4
    R4 --> M2
    R4 --> M5
    R4 --> M4
    R5 --> M1
    R5 --> M6
```

### 3.3 三类日志切面覆盖位置

```mermaid
flowchart LR
    subgraph 入口层["三类入口"]
        H["HTTP Controller<br/>Filter + ControllerLogAspect"]
        W["WebSocket<br/>握手拦截器 + 消息装饰器 / ChannelInterceptor"]
        S["Service<br/>ServiceLogAspect"]
    end
    subgraph 横切能力["统一横切能力"]
        T["traceId / MDC"]
        M["脱敏 + 长度截断"]
        X["入参出参 / 异常 / 耗时"]
    end
    H --> T
    W --> T
    S --> T
    H --> M
    W --> M
    S --> M
    H --> X
    W --> X
    S --> X
```

> 分工：**Filter 管 traceId/MDC 与请求级访问日志（body 缓存、耗时、状态码）；AOP 管方法级入参/出参/异常；WebSocket 因长连接多消息复用 Session，需按「连接级 + 消息级」两层管理，不能套用 HTTP 一次请求一次 MDC 的生命周期。**

---

## 4. 核心链路图解

### 4.1 HTTP 请求链路时序

```mermaid
sequenceDiagram
    participant C as 客户端
    participant F as TraceIdFilter
    participant W as HttpAccessLogFilter
    participant CT as Controller 切面
    participant S as Service 切面
    participant L as 日志 / MDC
    C->>F: HTTP 请求（可带 X-Trace-Id）
    F->>F: 解析或生成 traceId，写入 MDC（TraceScope）
    F->>W: 放行（body 可重复读包装）
    W->>L: 记录请求行 / IP / query / body / 开始时间
    W->>CT: 进入 Controller
    CT->>CT: 环绕记录入参
    CT->>S: 调用 Service
    S->>S: 环绕记录入参 / 出参 / 异常 / 耗时
    S-->>CT: 返回
    CT-->>W: 返回（记录出参 / 耗时 / 状态码）
    W->>L: 记录响应体 / 耗时 / 状态码
    F->>C: 响应头回写 X-Trace-Id
    F->>F: finally 精准清理 MDC（TraceScope 回滚）
```

### 4.2 WebSocket 链路时序（连接级 + 消息级）

```mermaid
sequenceDiagram
    participant C as 客户端
    participant H as 握手拦截器
    participant WS as WebSocket Session
    participant D as 消息装饰器 / ChannelInterceptor
    participant L as 日志 / MDC
    C->>H: 握手 HTTP Upgrade
    H->>H: 复用 trace 解析链，traceId 放入 Session attributes
    H->>WS: 建立连接
    WS->>L: 记录连接建立（sessionId / 远端地址）
    loop 每条消息（长连接多消息复用同一 Session）
        C->>D: 入站消息
        D->>D: 从 attributes 取 traceId，MDC.put（TraceScope）
        D->>L: 记录方向 / 类型 / payload（脱敏截断）/ 耗时
        D->>WS: 放行到 Handler 或 @MessageMapping
        WS-->>D: 处理结果
        D->>L: 记录出站消息
        D->>D: finally 回滚 MDC
    end
    C->>WS: 关闭连接
    WS->>L: 记录连接关闭
```

> 关键：握手本质是一次 HTTP 请求，可复用 trace 解析链；但**消息处理线程不继承握手线程的 MDC，必须每条消息手动恢复**；消息线程池同样需要 TaskDecorator 透传。

### 4.3 traceId 解析链优先级（命中即短路）

```mermaid
flowchart LR
    A["用户自定义 TraceIdResolver Bean"] -->|未命中| B["请求头 X-Trace-Id（上游透传）"]
    B -->|未命中| C["宿主已有 MDC traceId（开关控制）"]
    C -->|未命中| D["Generator 兜底生成（UUID / 雪花）"]
    D --> E["写入 MDC + 响应头回写"]
```

> 生成器 / 解析器做成 SPI 接口，用 `@ConditionalOnMissingBean` 允许业务方覆盖；MDC 清理采用 Archimedes 的 `TraceScope` 快照回滚，**禁止请求结束时 `MDC.clear()`**（会误清宿主的用户 / 租户上下文）。

### 4.4 跨线程 / 跨服务 / MQ 透传

```mermaid
flowchart TD
    T["请求线程 MDC"] -->|TaskDecorator 复制| P["线程池 / @Async 工作线程"]
    T -->|Feign / RestTemplate 拦截器写请求头| R["下游服务"]
    T -->|MQ 消息头透传| M["MQ 消费端"]
    P --> P2["执行完 TraceScope 恢复"]
    R --> R2["下游 Filter 解析同一 traceId"]
    M --> M2["消费端恢复 MDC"]
```

- 线程池：注册 `TaskDecorator`（复制父线程 MDC）或用 `TracedThreadPoolTaskExecutor` 包装，`@Async` 配 `AsyncConfigurer`；
- 跨服务：Feign / RestTemplate 拦截器把当前 traceId 写入下游请求头；
- MQ（按需）：RabbitMQ / Kafka 消息头透传 + 消费端恢复 MDC。

---

## 5. 工程结构与版本治理

### 5.1 Maven 多模块结构（建议）

```text
cb-common（父 POM，packaging=pom，${revision}）
├── cb-common-dependencies        # BOM：统一内部/三方版本，不反向锁死宿主 SB
├── cb-common-core               # 纯 Java：trace 解析 / TraceScope / 脱敏 / 模型（零 servlet 依赖）
└── cb-common-starter            # SB4/jakarta 适配 + 自动装配（第一期只发布这一个制品）
    └── src/main/java/com/cb/common/
        ├── trace/                # TraceContextManager / TraceScope / Generator / Resolver
        ├── web/                  # TraceIdFilter / HttpAccessLogFilter / BodyCachingWrapper
        ├── aspect/              # ControllerLogAspect / ServiceLogAspect / @LogOperation
        ├── websocket/           # HandshakeInterceptor / WsDecorator / ChannelInterceptor
        └── autoconfigure/       # @AutoConfiguration + @ConfigurationProperties
    └── src/main/resources/META-INF/spring/
        └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
```

> 说明：升级方案建议**现在就按 core + starter 分层**（core 不碰容器 API），未来若要兼容 SB2/3 只需新增薄适配模块；若追求最小起步，也可先把 trace 纯逻辑放在 starter 内、后续再拆 core。业务操作审计日志若做，独立成 `cb-common-operatelog-starter`，不与技术日志混在一个切面。

### 5.2 模块依赖与 BOM 关系

```mermaid
flowchart TD
    P["cb-common 父 POM<br/>统一属性 / 插件 / 版本"]
    B["cb-common-dependencies<br/>BOM：只管 com.cb 内部版本"]
    CORE["cb-common-core<br/>纯逻辑（零容器依赖）"]
    ST["cb-common-starter<br/>SB4/jakarta 适配 + 自动装配"]
    APP["CB 业务应用"]
    P --> B
    P --> CORE
    P --> ST
    ST --> CORE
    APP -->|import BOM| B
    APP -->|依赖 starter| ST
```

> 关键原则：starter 中所有 `spring-*` / `jakarta.*` 依赖设为 `optional=true`，由宿主应用提供；BOM 不反向锁死宿主的 Spring Boot 版本，宿主自己的 `spring-boot-dependencies` 放最前。

### 5.3 版本基线与兼容策略决策

```mermaid
flowchart TD
    Q{"所有 CB 应用都能统一到 SB4 / JDK21？"} -->|是（当前建议）| A["单基线 SB4.1/4.2 + BOM + CI 多版本矩阵"]
    Q -->|否，存在短期无法升级的老应用| B["core + boot2/boot3 薄适配 Starter（Archimedes 模式）"]
    A --> R["Renovate 提 PR + japicmp 兼容检查 + OpenRewrite 大版本迁移 + 灰度"]
    B --> R
```

> 现状依据（2026-12）：SB 4.0 的 OSS 支持即将结束，4.1 为当前主线（最新 4.1.3），4.2 已发布；3.5 的 OSS 支持已于 2026-06 结束，2.7 更早 EOL。新包建议直接单基线 SB4.1 + JDK21，不背 SB2/3 包袱；详见《升级与多版本兼容方案》。

### 5.4 两类日志的边界（避免混在一个切面）

```mermaid
flowchart LR
    subgraph TECH["技术链路日志（本次核心 · cb-common-starter）"]
        T1["traceId 串联全链路"]
        T2["HTTP/WS/Service 入参出参耗时"]
        T3["面向排障与链路追踪"]
    end
    subgraph BIZ["业务操作审计日志（可选 · 独立 starter）"]
        O1["@OperationLog + SpEL"]
        O2["字段级 DIFF"]
        O3["面向审计与操作流水"]
    end
    TECH -. 不同切面 / 不同 starter .-> BIZ
```

---

## 6. 分期路线图

### 6.1 阶段依赖关系

```mermaid
flowchart LR
    P0["P0 工程骨架<br/>BOM / 基线 / 自动装配"] --> P1["P1 traceId<br/>解析链 / MDC / Filter"]
    P1 --> P2["P2 透传<br/>线程池 / Feign / MQ"]
    P1 --> P3["P3 HTTP 日志<br/>body / 脱敏 / 慢请求"]
    P3 --> P4["P4 Service 切面"]
    P4 --> P5["P5 WebSocket<br/>握手 + 消息级"]
    P5 --> P6["P6 文档 / sample / 测试"]
    P6 --> P7["P7 业务审计日志（可选）"]
```

### 6.2 各阶段交付物与验收

| 阶段 | 内容 | 交付物 / 验收标准 |
|---|---|---|
| P0 工程骨架 | 父 POM + BOM + core/starter 模块、JDK21/SB4.1 基线、`AutoConfiguration.imports` | `mvn clean install` 通过；空 Starter 可被示例应用引入 |
| P1 traceId | 解析链 + `TraceScope` 精准清理 + `TraceIdFilter` + 响应头回写 + logback pattern | 单测覆盖解析优先级与旧值恢复；MockMvc E2E 验证响应头/MDC |
| P2 跨线程/跨服务 | TaskDecorator/线程池包装/@Async；可选 Feign 透传 | 线程池/异步任务日志带同一 traceId |
| P3 HTTP 日志 | body 缓存 wrapper + 访问日志 Filter + Controller AOP + 脱敏 + 慢请求 | 单测覆盖脱敏/截断；`@WebMvcTest` 验证入参出参耗时 |
| P4 Service 日志 | `@Service` 切点 + `@LogOperation` 注解 + 排除规则 | 切片测试验证注解开关与排除 |
| P5 WebSocket 日志 | 握手拦截 + 消息级 MDC + 消息日志/脱敏（可叠加官方装饰器） | WebSocket 集成测试：连接、多条消息、异常、关闭 traceId 串联 |
| P6 文档与示例 | 中英文 README、配置项说明、sample 模块、Mermaid 架构图 | 业务应用接入指南 + 可运行 demo |
| P7 业务操作日志（可选） | 评估 `@OperationLog` + SpEL + DIFF + 异步管道 | 审计日志与技术日志分离，独立 starter |

> 测试要求：核心逻辑 100% 单测覆盖，Filter/Aspect 用切片测试，端到端用 MockMvc + WebSocket 测试；每个阶段小步 Git 提交。

---

## 7. 开工前需要确认的需求（6 项）

| # | 待确认问题 | 影响范围 | 建议默认值（供拍板） |
|---|---|---|---|
| 1 | 技术基线是否锁定 JDK21 + Spring Boot 4.1.x（jakarta）？是否需兼容 SB2/javax？ | 决定单基线还是 core + 多版本适配 | 是，单基线 SB4.1/4.2 + JDK21（SB2/3 OSS 均已 EOL） |
| 2 | groupId / 版本号；`cb`、`cbol` 两个前缀的准确全称；基础包是独立 Git 仓库还是 Chat Tool 子模块？ | Maven 坐标、仓库与 CI 结构 | `com.cb` + 独立 Git 仓库（待 Benson 确认全称） |
| 3 | WebSocket 用 STOMP（`@MessageMapping`）还是原生 `WebSocketHandler`？是否用 SockJS？ | 决定 P5 实现路径（两种路径均已在导读给出） | 待确认；原生与 STOMP 各有一套挂载方案 |
| 4 | 日志用文本 pattern 还是 JSON 结构化？脱敏字段范围？是否异步落盘 / 采集 ELK / 对接 SkyWalking？ | 日志格式、脱敏、存储与 APM 集成 | 默认文本 pattern（可切 JSON）；脱敏 password/token/手机号/身份证；落盘/ELK 按需 |
| 5 | traceId 透传边界：是否含 Feign/RestTemplate、线程池/@Async、MQ（RabbitMQ/Kafka）？ | 决定 P2 范围 | 第一期含线程池/@Async + Feign；MQ 按实际使用再开 |
| 6 | 第一期是否包含业务操作审计日志（`@OperationLog` + SpEL + 字段 DIFF）？ | 决定是否新增独立 starter | 第一期只做技术链路日志；审计放 P7 或 CBOL 二期 |

> 这 6 项确认后即可进入 P0 工程骨架；其中第 1、3 项对结构影响最大，建议优先对齐。

---

## 8. 参考资料地图

### 8.1 六个 GitHub 参考仓库 → 借鉴点

| 仓库（本地目录 `02-参考资料/01-github参考/`） | 最值得借鉴 | 注意 / 差距 |
|---|---|---|
| eap-common-boot4（JDK21 + SB4.1.2） | BOM/多模块版本统一、HTTP 访问日志 Filter、全套脱敏、WebSocket 握手拦截 + Session 装饰器 | traceId 取自 SkyWalking；访问日志默认异步落库 |
| Archimedes（SB2/3 双 starter） | trace 解析链、`TraceScope` 精准清理、core + boot2/boot3 适配范式 | WebSocket 仅做契约扫描，无消息日志 |
| log-tracing | 跨线程 / Feign / MQ 透传、`ContextCopyingDecorator`、线程池包装 | javax.servlet（SB2），需迁 jakarta |
| tosan-httpserver-starter（jakarta） | HTTP MDC Filter、访问日志、Service 切面、脱敏序列化器、完整单测 | 无 WebSocket、无跨服务透传 |
| spring-boot-starter-log | 最小「注解 + AOP + 自动装配」Starter 形态 | SB2/javax；无 traceId、无 WebSocket |
| log-record（1066★） | 业务操作审计日志 `@OperationLog` + SpEL + 实体 DIFF + 异步管道 | 属审计日志，建议独立 starter，不与技术日志混切面 |

> 离线压缩包保留在 `02-参考资料/01-github参考/_zips/`，可脱离网络查看。

### 8.2 配套文档导航

```mermaid
flowchart TD
    D0["本文：需求整理与图解<br/>需求基线 + 全景图"]
    D1["cb-common-starter-参考导读与落地方案 v2<br/>参考仓库 + 技术设计细节"]
    D2["cb-common-springboot升级与多版本兼容方案<br/>版本治理 + 升级 SOP + 配置样例"]
    D0 --> D1
    D0 --> D2
```

- 本文：回答「要做什么、分几步、各部分什么关系」；
- 导读 v2：回答「每个能力怎么实现、参考谁、配置项与落地清单」；
- 升级方案：回答「Spring Boot 频繁升级如何兼容、CI 与迁移怎么做」。

### 8.3 本地资料位置

- 参考仓库：`项目基础包建设/02-参考资料/01-github参考/`（6 个仓库目录 + `_zips/` 离线包）；
- 需求与方案文档：`项目基础包建设/` 根目录下三份 Markdown。
