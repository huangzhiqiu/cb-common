# cb-common-starter 参考代码导读与落地方案（v2）

> 项目：项目基础包建设
> 阶段：第一步 —— `cb-common-starter`（技术底座，所有 CB 应用共享）
> 整理日期：2026-12-12（v2 补充 eap 深挖、操作日志 Starter、WebSocket 官方机制）
> 参考来源：GitHub 公开仓库（已浅克隆到 `02-参考资料/01-github参考/`，共 6 个）

---

## 0. 一句话结论

`interceptor.zip` 是内部代码，GitHub 上没有同名同内容的唯一来源，**不再纠结它**，直接按需求（Spring Boot 日志切面 + traceId，覆盖 HTTP Controller / WebSocket / Service）在 GitHub 捞取最佳实践。目前已落盘 **6 个仓库**，覆盖度如下：

- **工程结构 / 版本基线 / HTTP 访问日志 / 脱敏 / WebSocket 挂载点**：`eaopen/eap-common`（JDK21 + Spring Boot 4.1.2，yudao 系，boot4 分支）；
- **traceId 链路与 MDC 精准清理（最严谨）**：`nianliu-jj/Archimedes`；
- **跨线程 / Feign / MQ 透传**：`mr-box/log-tracing`；
- **jakarta 版 HTTP MDC + 访问日志 + Service 切面 + 脱敏**：`Tosan/tosan-httpserver-spring-boot-starter`；
- **最小「注解 + AOP + 自动装配」Starter 形态**：`lisiwei1/spring-boot-starter-log`；
- **业务操作/审计日志（注解 + SpEL + 实体 DIFF）**：`qqxx6661/log-record`（1066★，兼容 SB1/2/3、JDK8~21）。

> **两个关键判断（v2 修正）**
> 1. **要区分两类日志**：① 技术日志（traceId、HTTP/Service/WebSocket 入参出参耗时，面向排障链路）是本次 `cb-common-starter` 的核心；② 业务操作日志/审计（谁对哪个业务对象做了什么、字段变更 DIFF，面向审计）可参考 `log-record`，建议作为后续可选能力，不要和技术日志混在一个切面。
> 2. **WebSocket 不是"完全无参考"**：Spring 官方内置 `LoggingWebSocketHandlerDecorator`（生命周期日志），`eap` 提供了握手拦截器 + Session 装饰器的挂载点，Spring Session 还示范了 `HandshakeInterceptor + ChannelInterceptor` 双通道；但**"消息级 traceId MDC 透传 + 消息内容日志"没有现成独立 Starter，需要在这些范式上自研组装**。

---

## 1. 需求理解：两层 Starter 体系

```mermaid
flowchart TD
    A["CB 各业务应用<br/>chat-engine / chat-history / connector / auth ..."] -->|依赖| B
    subgraph L2["第二层：CBOL 业务域公共库（TBD，后续）"]
        B1["cb-cbol-chat-engine-common-starter"]
        B2["cb-cbol-chat-history-common-starter"]
        B3["cb-cbol-connector-common-starter"]
        B4["cb-cbol-auth-common-starter"]
    end
    B -->|依赖| C
    subgraph L1["第一层：cb-common-starter（本次先做，技术底座）"]
        C1["统一 Spring Boot 版本"]
        C2["统一其他公共库版本（BOM）"]
        C3["日志切面 logging aspect<br/>HTTP Controller / WebSocket / Service"]
        C4["logger（traceId 链路追踪）"]
    end
```

第一步 `cb-common-starter` 的四个要点：

| 要点 | 落地含义 |
|---|---|
| Spring Boot 版本 | 统一框架基线（含 JDK、Spring Cloud 等配套版本），杜绝各应用版本漂移 |
| other common lib version | 用 BOM / 父 POM `dependencyManagement` 统一内部库与三方库版本 |
| logging aspect | Filter + AOP 统一记录三类入口：HTTP Controller、WebSocket、Service |
| logger (trace id) | 基于 SLF4J MDC 生成/透传 traceId，覆盖 Controller→Service→WebSocket→跨线程/跨服务 |

---

## 2. 参考仓库总览（本地目录 `02-参考资料/01-github参考/`）

| 仓库（本地目录） | 技术栈 / 规模 | 最值得直接看的部分 | 差距 / 注意 |
|---|---|---|---|
| **eaopen/eap-common** `eap-common-boot4/`（boot4，459 文件） | JDK21 + **SB 4.1.2**，Maven 多模块，yudao 二开 | 根 POM 版本统一、`eap-dependencies` BOM、`${revision}`+flatten、`AutoConfiguration.imports`；`apilog/ApiAccessLogFilter`；`desensitize/` 全套脱敏；`websocket/` 握手拦截器 + Session 装饰器；`tracer/TraceFilter` | traceId 取自 **SkyWalking `TraceContext.traceId()`**（依赖 APM agent），非纯 MDC；访问日志默认**异步落库**；只参考结构与范式 |
| **nianliu-jj/Archimedes** `Archimedes/`（main，365 文件） | SB2/3 双 Starter，core 纯逻辑 + jakarta/javax 适配 | `trace/`：`TraceContextManager`、`TraceScope`、`TraceIdGenerator/Resolver` SPI、`TraceProperties`；boot3 `TraceIdFilter`；`openspec/` 设计文档；E2E 测试 | WebSocket 仅做**接口契约扫描**（`scanner/ws/`），无消息日志；偏可观测平台，需裁剪 |
| **mr-box/log-tracing** `log-tracing/`（46 文件） | 零依赖 traceId，自动装配 | `WebServiceInterceptor`、`FeignInterceptor`、`toolkit/ContextCopyingDecorator`、`TracedThreadPoolExecutor/TaskExecutor`、Runnable/Callable 包装器、RabbitMQ 透传 | 用 **javax.servlet（SB2）**，需迁 jakarta；无 WebSocket、无日志切面 |
| **Tosan/...httpserver-starter** `tosan-httpserver-starter/`（85 文件） | **jakarta.servlet（SB3+）**，Starter + sample + 完整单测 | `filter/HttpMdcFilter`（`@Order(-300)`）、`HttpLoggingFilter`、`OncePerRequestFilterBase`；`aspect/ServiceLogAspect`；`logger/` 脱敏序列化器；`wrapper/CustomHttpServletRequestWrapper`（body 可重复读） | 仅 HTTP + Service，无 WebSocket、无跨服务透传 |
| **lisiwei1/spring-boot-starter-log** `spring-boot-starter-log/`（24 文件） | SB2 + javax，最小 Starter | `@LogOperation` + `LogAspect` 环绕切面（入参/出参/异常/耗时）、异步线程池打印、`spring.factories` | javax 需迁 jakarta；**无 traceId/MDC、无 WebSocket**；自动装配写法较粗糙 |
| **qqxx6661/log-record** `log-record/`（114 文件，1066★） | 操作日志 Starter，core + SB1/2 starter + **SB3 starter** | `@OperationLog/@OperationLogs`、`SystemLogAspect`、SpEL 上下文、`@LogRecordFunc` 自定义函数、实体 DIFF、异步线程池、RabbitMQ/RocketMQ/Stream 管道、完整测试 | 属**业务审计日志**，不是技术链路日志；依赖 SpEL/DIFF 体系，按需引入 |

> 离线压缩包保留在 `02-参考资料/01-github参考/_zips/`，可脱离网络查看。

```mermaid
flowchart LR
    subgraph CAP["能力域"]
        C1["工程结构 / 版本基线"]
        C2["traceId 链路 / MDC 清理"]
        C3["跨线程 / 跨服务 / MQ 透传"]
        C4["HTTP MDC + 访问日志 + 脱敏"]
        C5["Service 方法切面"]
        C6["最小 AOP Starter 形态"]
        C7["业务审计 / 操作日志"]
        C8["WebSocket 挂载点"]
    end
    R1["eap-common"] --> C1
    R1 --> C4
    R1 --> C8
    R2["Archimedes"] --> C2
    R3["log-tracing"] --> C3
    R4["Tosan"] --> C4
    R4 --> C5
    R5["spring-boot-starter-log"] --> C6
    R5 --> C5
    R6["log-record"] --> C7
```

---

## 3. 从参考代码提炼的关键设计决策

### 3.1 工程结构与版本基线（参考 eap-common）

- 根 POM `packaging=pom`，用 `<revision>` 统一版本 + `flatten-maven-plugin` 处理 CI-friendly 版本号；
- 独立 **BOM 模块** `cb-common-dependencies`，根 POM `dependencyManagement` 里 `import` 它；
- 统一属性：`java.version=21`、`spring.boot.version=4.1.x`、Lombok / MapStruct 等版本；
- 编译开启 `-parameters`（保留参数名，AOP 记录入参需要），配置 `annotationProcessorPaths`（configuration-processor + lombok）；
- SB3/4 自动装配统一用 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`（不再用 `spring.factories` 注册自动配置；仅当要兼容 SB2 才额外保留）；
- 可配置阿里云 Maven 源加速。

### 3.2 traceId 链路（Archimedes + log-tracing；注意 eap 的差异）

**（1）解析链优先级（命中即短路）**

```mermaid
flowchart LR
    A["用户自定义 TraceIdResolver Bean"] -->|未命中| B["请求头 X-Trace-Id（上游透传）"]
    B -->|未命中| C["宿主已有 MDC traceId<br/>（需开关 use-project-trace-id=true）"]
    C -->|未命中| D["TraceIdGenerator 兜底生成（默认 UUID 去横线 / 可换雪花）"]
```

- 生成器 / 解析器做成 SPI 接口，用 `@ConditionalOnMissingBean` 允许业务方覆盖；
- 支持请求头透传、响应头回写（`X-Trace-Id`）、格式校验与超长截断（参考 log-tracing 正则白名单 `^[a-zA-Z0-9._-]+$`）。

**（2）MDC 精准清理 —— 强烈建议采用 Archimedes 的 TraceScope 模式**

> 关键坑：**不要在请求结束时 `MDC.clear()`**，会清掉宿主放入 MDC 的用户身份、租户等无关键，属于破坏性副作用。

`TraceScope`（`AutoCloseable`）在写入每个 MDC key 前记录旧值快照，`close()` 时：旧值为 null 则 `MDC.remove(key)`，否则恢复旧值；配合 try-with-resources，异常路径也能精准回滚。

**（3）分层：core 纯逻辑 + 薄适配 Filter**

- `trace` 核心逻辑（解析链 / MDC 编排 / Scope）不依赖 Servlet API，可单测；
- `TraceIdFilter` 只做 `jakarta.servlet` 类型适配，注册为最高优先级 `Ordered.HIGHEST_PRECEDENCE`，只拦截 `REQUEST` dispatch（FORWARD/INCLUDE/ERROR 不重复建立）。

**（4）跨线程 / 跨服务 / MQ 透传（参考 log-tracing）**

- 线程池：注册 `TaskDecorator`（`ContextCopyingDecorator`）或用 `TracedThreadPoolTaskExecutor` / `TracedThreadPoolExecutor` 包装，提交任务时复制父线程 MDC，执行完恢复；`@Async` 配 `AsyncConfigurer`；
- 跨服务：`FeignInterceptor` / `RestTemplate` 拦截器把当前 traceId 写入下游请求头；
- MQ（如需要）：RabbitMQ/Kafka 消息头透传 + 消费端恢复 MDC。

**（5）eap 的差异（避免误抄）**：eap 的 `TracerUtils.getTraceId()` 直接返回 SkyWalking `TraceContext.traceId()`，`TraceFilter` 只负责把它回写到响应头 `trace-id`。若团队不引入 SkyWalking agent，应采用上面的纯 MDC 方案；若已接入 SkyWalking，可复用其 traceId 并让 MDC key 与 SkyWalking 对齐。

**（6）logback 输出格式**

```xml
<pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level [%X{traceId:-},%X{spanId:-}] %logger{36} - %msg%n</pattern>
```

### 3.3 HTTP Controller 访问日志（Tosan + eap ApiAccessLogFilter）

- **分工**：Filter 管 traceId/MDC 与请求级访问日志（body 缓存、耗时、状态码）；AOP 管方法级入参/出参/异常。traceId 必须在最外层 Filter 先建立，否则 Controller 切面里 MDC 还没有值。
- **body 可重复读**：用 `ContentCachingRequestWrapper` 或 eap 的 `CacheRequestBodyWrapper` / Tosan 的 `CustomHttpServletRequestWrapper` 包装，避免流被消费后无法再次读取；eap 还特意在 XssFilter 之前提前取 body/query。
- **eap `ApiAccessLogFilter` 的完整字段范式**（可直接作为 DTO 设计参考）：traceId、applicationName、请求 URL/Method、UA、客户端 IP、query、body、响应体（默认不记，注解开启）、结果 code/msg、开始/结束时间、耗时 ms、操作模块/名称（优先 `@ApiAccessLog`，其次 Swagger `@Tag/@Operation`，最后按 HTTP 方法推断增删改查）、操作人。
- **脱敏**：eap 用递归 JSON 树移除敏感 key（默认 `password/token/accessToken/refreshToken`，注解可追加 `sanitizeKeys`）；Tosan 用 Jackson 序列化器做手机号/数字/字符串/Multipart 掩码；eap `desensitize` 包还提供 `@MobileDesensitize/@IdCardDesensitize/@BankCardDesensitize/@EmailDesensitize/@PasswordDesensitize/@ChineseNameDesensitize` 等注解式脱敏。
- 慢请求阈值、是否记录 query/body/响应体、最大 body 长度均做成配置项；访问日志可打印，也可像 eap 一样异步上报落库（`createApiAccessLogAsync`）。

### 3.4 Service 方法日志（lisiwei1 + Tosan ServiceLogAspect）

- 切点：`@within(org.springframework.stereotype.Service)` 或自定义 `@LogService` 注解 / 包名表达式；
- 环绕通知记录：类名.方法名、入参（参数名+值，过滤 Servlet/BindingResult 等不可序列化对象）、返回值、异常、耗时；
- 支持注解级开关（`@LogOperation(skipLog=true)`）、包/类排除名单、大对象截断与脱敏；
- 注意：Service 被 Controller 调用时 MDC 已存在，直接复用 traceId，不要在 Service 切面里重复生成。

### 3.5 业务操作 / 审计日志（参考 log-record，建议与技术日志分层）

`log-record` 解决的是另一类问题：**"谁在什么业务对象上，把什么从 A 改成了 B"**，典型用于审计/操作流水，而不是排障链路。

- 核心注解：`@OperationLog(bizType, bizId, msg)`，`msg` 支持 SpEL（如 `'用户' + #queryUserName(#request.userId) + '修改了订单：从' + #old + '到' + #new`）；`@OperationLogs` 可重复；
- `@LogRecordFunc` 注册自定义函数（查旧值/用户名等），`@LogRecordDiffObject/@LogRecordDiffField` 做实体字段级 DIFF；
- `SystemLogAspect` 切面 + `LogRecordContext` 上下文 + 异步线程池（`LogRecordThreadPool`）+ 输出管道（可自行采集，或推 RabbitMQ/RocketMQ/Stream）；
- 分层：`log-record-core`（纯逻辑）+ `log-record-starter`（SB1/2）+ `log-record-springboot3-starter`（SB3/jakarta），与 Archimedes 的双适配思路一致；
- **建议**：第一期 `cb-common-starter` 只做技术日志；操作日志若需要，可独立成 `cb-common-operatelog-starter`（或放到后续 CBOL 业务域），避免把审计 SpEL/DIFF 复杂度塞进链路日志。

```mermaid
flowchart TD
    subgraph TECH["技术链路日志（本期 cb-common-starter）"]
        T1["traceId 透传 / MDC 编排"]
        T2["HTTP / Service / WebSocket 入参出参耗时"]
        T3["脱敏 + 截断，面向排障"]
    end
    subgraph AUD["业务审计日志（后续可选，独立 starter）"]
        A1["谁在什么对象上 从 A 改到 B"]
        A2["SpEL 模板 + 实体 DIFF"]
        A3["异步管道 / 审计流水"]
    end
    TECH -. 不混在一个切面，独立分层 .-> AUD
```

### 3.6 WebSocket 日志（eap 挂载点 + Spring 官方机制 + 自研组装）

WebSocket 是**长连接、多消息复用同一 Session、消息在独立线程池处理**，不能套用 HTTP Filter 的"一次请求一次 MDC"生命周期，需按**连接级 + 消息级**两层管理。

**可直接复用的官方/开源机制：**

1. **Spring 内置装饰器**：`LoggingWebSocketHandlerDecorator` 记录连接建立/关闭/消息等生命周期事件（Java Config/XML 默认会注册 `ExceptionWebSocketHandlerDecorator` 与 `LoggingWebSocketHandlerDecorator`），可直接启用或参考；`ExceptionWebSocketHandlerDecorator` 负责捕获未处理异常并以 1011 关闭连接。
2. **握手拦截器挂载连接上下文**：eap `LoginUserHandshakeInterceptor.beforeHandshake` 从握手请求取登录用户放入 `attributes`（随 Session 传递）——**traceId 同理**：在 `beforeHandshake` 复用 HTTP 的 trace 解析链，把 traceId 放入 `attributes`。
3. **Session 装饰器扩展点**：eap `WebSocketSessionHandlerDecorator` 在 `afterConnectionEstablished` 用 `ConcurrentWebSocketSessionDecorator` 包装 Session（并发发送 + 缓冲上限）并登记到 `WebSocketSessionManager`，`afterConnectionClosed` 移除——可在此装饰器或自定义 `WebSocketHandlerDecorator` 中追加消息级 MDC 与日志。
4. **双通道拦截范式（Spring Session 官方示范）**：`SessionRepositoryMessageInterceptor` 同时实现 `HandshakeInterceptor`（握手时把 Session 放入 attributes）和 `ChannelInterceptor`（每条入站消息更新访问时间）。STOMP 场景照此实现：握手建连接上下文 + `clientInboundChannel/clientOutboundChannel` 拦截器处理每条消息。

**两种形态的落地路径：**

| 形态 | 建立 trace 上下文 | 消息日志 / MDC 透传 |
|---|---|---|
| 原生 `WebSocketHandler`（`WebSocketConfigurer`，含 SockJS） | `HandshakeInterceptor.beforeHandshake` 解析/生成 traceId 放入 `attributes` | 自定义 `WebSocketHandlerDecorator` 包装 `handleMessage`：每条消息从 `session.getAttributes()` 取 traceId 重新 `MDC.put`，`finally` 用 `TraceScope` 精准回滚；出站装饰 `sendMessage`；`afterConnectionClosed` 清理；可叠加官方 `LoggingWebSocketHandlerDecorator` |
| STOMP（`@MessageMapping`/`@SubscribeMapping`，spring-messaging） | 握手拦截器 + `WebSocketMessageBrokerConfigurer` 注册 | 注册 `ChannelInterceptor` 到 `clientInboundChannel`/`clientOutboundChannel`，消息前后建立/清理 MDC，从 STOMP 消息头透传 traceId；也可对 `@MessageMapping` 做 AOP |

要点：① 握手本质是一次 HTTP 请求，可复用 trace 解析链；② 消息处理线程不继承握手线程 MDC，**必须每条消息手动恢复**；③ WebSocket 消息线程池同样需要 `TaskDecorator` 透传；④ 记录内容：连接建立/关闭、会话 ID、远端地址、消息方向（入站/出站）、消息类型、payload（脱敏+截断）、耗时、异常。

```mermaid
sequenceDiagram
    participant U as 客户端
    participant HI as HandshakeInterceptor
    participant DEC as HandlerDecorator
    participant PH as 消息处理线程
    participant MDC as MDC / TraceScope
    U->>HI: 握手 HTTP 请求
    HI->>HI: 复用 trace 解析链，traceId 放入 attributes
    U->>DEC: 建立连接 afterConnectionEstablished
    Note over DEC: 连接级上下文登记
    loop 每条消息（独立线程池）
        U->>PH: 入站消息
        PH->>MDC: 从 attributes 取 traceId，MDC.put
        PH->>DEC: 记录消息方向 / payload / 耗时
        PH->>MDC: finally 用 TraceScope 精准回滚
    end
    U->>DEC: 关闭 afterConnectionClosed
    DEC->>DEC: 移除连接上下文
```

---

## 4. cb-common-starter 目标工程结构（建议）

### 4.1 最小可用结构（推荐第一期，2 个模块）

```
cb-common（父 POM，packaging=pom，${revision}）
├── cb-common-dependencies          # BOM：import spring-boot-dependencies + 统一内部/三方版本
└── cb-common-starter               # 自动装配 Starter（traceId + 三类技术日志切面）
    └── src/main/java/com/cb/common/log/
        ├── trace/                  # TraceContextManager / TraceScope / Generator / Resolver / Properties
        ├── web/                    # TraceIdFilter(jakarta)、HttpAccessLogFilter、BodyCachingWrapper
        ├── aspect/                 # ControllerLogAspect、ServiceLogAspect、@LogOperation 注解
        ├── websocket/              # HandshakeInterceptor、WsTraceContext、HandlerDecorator / ChannelInterceptor
        └── autoconfigure/          # CbCommonLogAutoConfiguration（@AutoConfiguration + @EnableConfigurationProperties）
    └── src/main/resources/META-INF/spring/
        └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
```

> 若后续工具类/异常/模型变多，再拆 `cb-common-core`（零 Spring 依赖）；业务操作日志若做，独立 `cb-common-operatelog-starter`。第一期不建议提前拆分。

### 4.2 自动装配与配置前缀

```yaml
cb:
  common:
    log:
      enabled: true
      trace:
        enabled: true
        header-name: X-Trace-Id
        mdc-key: traceId
        span-id-key: spanId
        response-header: true
        use-project-trace-id: false
        # generator / resolver 用 Bean 覆盖，不在此配置类名
      http:
        enabled: true
        log-request-body: true
        log-response-body: false
        max-body-length: 4096
        slow-threshold-ms: 1000
        mask-sensitive: true
        sanitize-keys: [password, token, accessToken, refreshToken]
      service:
        enabled: true
        log-args: true
        log-result: true
        slow-threshold-ms: 1000
      websocket:
        enabled: true
        stomp: true          # 或 native: true，按实际形态二选一
        log-payload: true
        max-payload-length: 4096
```

---

## 5. 分阶段落地清单（建议）

| 阶段 | 内容 | 交付物 / 验收 |
|---|---|---|
| P0 工程骨架 | 父 POM + BOM + starter 模块、JDK21/SB4.1 基线、`AutoConfiguration.imports`、阿里云源 | `mvn -q clean install` 通过；空 Starter 可被示例应用引入 |
| P1 traceId | 解析链 + `TraceScope` 精准清理 + `TraceIdFilter` + 响应头回写 + logback pattern | 单测：解析优先级、旧值恢复、异常路径清理；MockMvc E2E：响应头/MDC 正确 |
| P2 跨线程/跨服务 | `TaskDecorator`/线程池包装/`@Async` 透传；（可选）Feign 透传 | 线程池/异步任务日志带同一 traceId |
| P3 HTTP 日志 | body 缓存 wrapper + 访问日志 Filter + Controller AOP + 脱敏 + 慢请求 | 单测覆盖脱敏/截断；`@WebMvcTest` 验证入参出参耗时 |
| P4 Service 日志 | `@Service` 切点 + `@LogOperation` 注解 + 排除规则 | 切片测试验证注解开关与排除 |
| P5 WebSocket 日志 | 按实际形态实现握手拦截 + 消息级 MDC + 消息日志/脱敏（可叠加官方 `LoggingWebSocketHandlerDecorator`） | WebSocket 集成测试（连接、多条消息、异常、关闭）traceId 串联 |
| P6 文档与示例 | 中英文 README、配置项说明、sample 模块、Mermaid 架构图 | 业务应用接入指南 + 可运行 demo |
| P7（可选）业务操作日志 | 评估引入/自研 `@OperationLog` + SpEL + DIFF + 异步管道 | 审计日志与技术日志分离，独立 starter |

```mermaid
flowchart LR
    P0["P0 工程骨架"] --> P1["P1 traceId"]
    P1 --> P2["P2 跨线程 / 跨服务"]
    P2 --> P3["P3 HTTP 日志"]
    P3 --> P4["P4 Service 日志"]
    P4 --> P5["P5 WebSocket 日志"]
    P5 --> P6["P6 文档与示例"]
    P6 --> P7["P7 可选：业务操作日志"]
```

测试要求（对齐你的习惯）：核心逻辑 100% 单测覆盖，Filter/Aspect 用切片测试，端到端用 MockMvc + WebSocket 测试；每个阶段小步提交。

---

## 6. 开工前需要你确认的 6 件事

1. **技术基线**：是否确认 JDK 21 + Spring Boot 4.1.x（jakarta）？是否需要兼容 Spring Boot 2 / javax（决定要不要像 Archimedes/log-record 那样做双适配）？
2. **坐标与仓库**：`groupId`（如 `com.cb` / `com.xxx.cb`）、版本号；`cb`、`cbol` 两个前缀的准确全称；基础包是**独立 Git 仓库**还是 Chat Tool 项目下的子模块？
3. **WebSocket 形态**：团队用的是 **STOMP（`@MessageMapping`）** 还是**原生 `WebSocketHandler`**？是否用 SockJS？（决定 P5 实现路径）
4. **日志规范**：文本 pattern 还是 JSON 结构化？脱敏字段范围（手机号/身份证/密码/token）？是否需要异步落盘 / 采集到 ELK / 对接 SkyWalking？
5. **traceId 透传边界**：第一期是否包含 Feign/RestTemplate 跨服务、线程池/`@Async`、MQ（RabbitMQ/Kafka）？
6. **业务操作日志**：第一期是否需要审计/操作流水（`@OperationLog` + SpEL + DIFF），还是只做技术链路日志？

---

## 7. 参考来源

- eaopen/eap-common（boot4 分支，JDK21 + SB4.1.2，yudao 系）：https://github.com/eaopen/eap-common
- nianliu-jj/Archimedes（trace 核心 + 双版本 starter）：https://github.com/nianliu-jj/Archimedes
- mr-box/log-tracing（跨线程/Feign/MQ traceId）：https://github.com/mr-box/log-tracing
- Tosan/tosan-httpserver-spring-boot-starter（jakarta HTTP/MDC/脱敏/Service 切面）：https://github.com/Tosan/tosan-httpserver-spring-boot-starter
- lisiwei1/spring-boot-starter-log（最小 AOP 日志 starter）：https://github.com/lisiwei1/spring-boot-starter-log
- qqxx6661/log-record（业务操作日志 Starter，1066★）：https://github.com/qqxx6661/log-record
- Spring Framework 官方 · WebSocket 服务端（`LoggingWebSocketHandlerDecorator` 等）：https://docs.spring.io/spring/reference/web/websocket/server.html
- Spring Session · WebSocket 集成（HandshakeInterceptor + ChannelInterceptor 双通道范例）：https://docs.spring.io/spring-session/reference/4.2/web-socket.html
- 美团技术博客《如何优雅地记录操作日志》：https://tech.meituan.com/2021/09/16/operational-logbook.html
