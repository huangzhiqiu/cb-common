# cb-common-starter 新增 15 个 GitHub 参考库对照说明

> 检索 / 落盘日期：2026-12-12。在第一批 6 个参考库（`spring-boot-starter-log`、`eap-common-boot4`、`tosan-httpserver-starter`、`log-tracing`、`Archimedes`、`log-record`）基础上，本轮**新增 15 个，累计 21 个**，全部离线落盘于 `02-参考资料/01-github参考/`，原始 zip 存于 `02-参考资料/01-github参考/_zips/`。
>
> 口径说明：原候选 `star-lee-lab/api-logging-starter` 因 GitHub 返回 404（仓库已删除 / 改名 / 私有）下载失败，已用同主题、更成熟且活跃的 `blueswen/spring-boot-observability` 替换，因此新增数量仍为 **15 个**。下表 star 数为检索当日 GitHub 公开数据，会随时间变化，仅作活跃度参考。

## 一、15 个新增库总览

| # | 本地目录 | GitHub 仓库 | ★ | 类别 | 一句话定位 |
|---|---|---|---:|---|---|
| 1 | `zalando-logbook` | zalando/logbook | 2071 | HTTP 日志 | 企业级 HTTP 请求/响应日志标杆，脱敏、JSON、可扩展 |
| 2 | `mr-box-api-logging` | mr-box/api-logging-spring-boot-starter | 2 | HTTP 日志 | AOP 自动记录 HTTP 请求响应的轻量 starter |
| 3 | `dromara-TLog` | dromara/TLog | 611 | 链路追踪 | 轻量分布式日志标签追踪，支持 dubbo/spring-cloud/logback |
| 4 | `Redick01-log-helper` | Redick01/log-helper | 42 | 链路追踪 | 链路 + logstash JSON + SkyWalking + 异步线程 + 多客户端透传 |
| 5 | `lzhpo-logging-tracer` | lzhpo/logging-tracer | 38 | 链路透传 | Feign/HttpClient/OkHttp/RestTemplate/WebClient/Gateway/Dubbo 透传 |
| 6 | `Nike-wingtips` | Nike-Inc/wingtips | 332 | 链路上下文 | Nike 分布式追踪上下文经典实现（设计参考） |
| 7 | `methodTraceLog` | wb04307201/methodTraceLog | 49 | 方法追踪 | 非侵入 AOP 方法调用树追踪 + 告警 |
| 8 | `guardian` | BigGG-Guardian/guardian | 179 | 通用防护 | 防重提交/限流/幂等/慢接口/链路追踪/IP 黑白名单 starter |
| 9 | `exception-notify` | GuangYiDing/exception-notify | 56 | 异常告警 | 异常告警 + 全链路追踪，推送钉钉/飞书/企微 |
| 10 | `graceful-response` | feiniaojin/graceful-response | 1262 | 统一返回 | 统一返回值/全局异常/错误码/参数校验增强 |
| 11 | `luminion-starter` | luminion/spring-boot-starter | 11 | 通用 starter | 通用场景 starter 集合，看自动装配组织方式 |
| 12 | `ChildrenGreens-web-starter` | ChildrenGreens/web-spring-boot-starter | 12 | Web starter | 轻量 web 层开箱 starter，结构简洁适合对照 |
| 13 | `XIAOXUsop-desensitize` | XIAOXUsop/desensitize-spring-boot-starter | 1 | 数据脱敏 | Java21 + SB3，Jackson 序列化层注解脱敏 |
| 14 | `easy-desensitize` | zhengyuelaii/easy-desensitize-spring-boot-starter | 1 | 数据脱敏 | 注解驱动响应脱敏，支持泛型/嵌套，已上 Maven Central |
| 15 | `blueswen-observability` | blueswen/spring-boot-observability | 369 | 可观测性 | OpenTelemetry + Tempo/Prometheus/Loki/Grafana 三支柱 |

---

## 二、分组精读

### A. HTTP 请求/响应日志与脱敏

#### 1. zalando/logbook（`zalando-logbook`，2071★）

- **定位**：德国 Zalando 开源的 HTTP 日志库，是 Java 生态请求/响应日志的事实标准之一，支持 Servlet、WebFlux、Feign、OkHttp、Apache HttpClient 等。
- **借鉴点**：
  - **请求/响应体完整记录与截断**：`Body` 抽象 + 最大字节数限制，避免大报文刷爆日志；
  - **脱敏机制**：`HeaderFilter` / `BodyFilter` 链式过滤器，可对 `Authorization`、`Cookie`、`password` 等头和 JSON 字段做替换；
  - **结构化输出**：可输出 JSON（含 `correlation-id`），便于 ELK/Loki 采集；
  - **关联 ID**：内置 `CorrelationId` 机制，可与 traceId 体系对齐。
- **注意事项**：它是**独立日志库而非 Spring Boot starter 形态的切面**，引入会带来自己的过滤器链；我们的 demo 已用轻量 `HttpAccessLogFilter` 覆盖访问日志，若后续要记录**请求体/响应体**，可参考其 `BodyFilter` 与脱敏链设计，或直接评估引入 logbook。

#### 2. mr-box/api-logging-spring-boot-starter（`mr-box-api-logging`，2★）

- **定位**：与第一批 `log-tracing` 同作者的 AOP 版 API 日志 starter，自动记录 HTTP 请求/响应。
- **借鉴点**：
  - 注解 + AOP 切面记录 `@RequestMapping` 方法的入参、返回、耗时；
  - 自动装配 + `@ConfigurationProperties` 开关，是"小而美 starter"的直接范本；
  - 与 `log-tracing` 的 WebServiceInterceptor 配合，可看到"访问日志 + 链路透传"如何组合。
- **注意事项**：star 少、维护活跃度一般，**只参考结构与切面写法，不建议直接依赖**；其 javax 命名空间也需注意（我们是 jakarta/SB4）。

#### 13. XIAOXUsop/desensitize-spring-boot-starter（`XIAOXUsop-desensitize`，1★）

- **定位**：面向 Java 21 + Spring Boot 3 的 Jackson 序列化层脱敏 starter。
- **借鉴点**：
  - 在 **Jackson 序列化器**层面按注解脱敏（手机号/身份证/银行卡/邮箱），不污染业务对象；
  - 自定义 `JsonSerializer` + 注解元数据的实现方式，可直接迁移到 SB4 的 **Jackson 3（包名 `tools.jackson`）**；
  - 与 `cb-common` 日志切面结合：日志打印返回值时可复用同一套脱敏注解。
- **注意事项**：star 极少、成熟度低，**参考实现思路即可**；SB4 下 Jackson 已升级到 3.x，包名从 `com.fasterxml.jackson` 变为 `tools.jackson`，迁移时需改 import。

#### 14. zhengyuelaii/easy-desensitize-spring-boot-starter（`easy-desensitize`，1★）

- **定位**：注解驱动的响应脱敏 starter，支持泛型与嵌套对象，已发布 Maven Central。
- **借鉴点**：
  - 脱敏注解 + 序列化器对 `List<T>`、`Map<String,T>`、嵌套对象的递归处理；
  - 脱敏策略可插拔（手机号、身份证、地址、自定义正则）；
  - 提供了"如何把一个 starter 发布到 Maven Central"的完整工程结构（`pom` + 自动装配 + 文档）。
- **注意事项**：同样是低 star 项目，作为**脱敏算法与泛型处理的参考**，生产使用前需自行评估测试覆盖与维护状态。


### B. 分布式链路 / traceId 透传

#### 3. dromara/TLog（`dromara-TLog`，611★）

- **定位**：Dromara 开源的轻量级分布式日志标签追踪框架，通过给日志打 `traceId`/`spanId` 标签实现链路串联，支持 Dubbo、Spring Cloud、Logback、Log4j2 等。
- **借鉴点**：
  - **标签式追踪**：不依赖重型 APM，仅靠日志 pattern 中的 `%X{traceId}` 即可在日志平台串链，与我们 demo 的 MDC 方案一致；
  - **跨进程透传**：Dubbo Filter、Feign 拦截器、HTTP 过滤器的透传点设计；
  - **异步线程池 / 线程上下文传递**的处理思路（与 `log-tracing` 的 `ContextCopyingDecorator` 互证）。
- **注意事项**：TLog 有自己的一套上下文与注解体系，**不要与我们自研的 `TraceContextManager` 混用**；可作为"透传点清单"的对照表。

#### 4. Redick01/log-helper（`Redick01-log-helper`，42★）

- **定位**：轻量链路日志助手，覆盖链路 ID、logstash JSON 输出、SkyWalking 集成、异步线程、OkHttp/HttpClient/RestTemplate 透传、MQ、脱敏。
- **借鉴点**：
  - **透传客户端覆盖面最全**：OkHttp / HttpClient / RestTemplate / Feign 等出站拦截器的写法，可直接作为 P7 扩展清单；
  - **异步线程池装饰器**与 MQ 消息头透传的实现；
  - 日志 JSON 化（logstash encoder）与脱敏的组合方式。
- **注意事项**：项目偏个人维护、文档以中文为主，参考其**扩展点枚举与拦截器实现**，不建议整体引入。

#### 5. lzhpo/logging-tracer（`lzhpo-logging-tracer`，38★）

- **定位**：面向响应式与主流 HTTP 客户端的链路透传 starter，覆盖 Feign、HttpClient、OkHttp、RestTemplate、WebClient、Reactor-Netty、Spring Cloud Gateway、Dubbo。
- **借鉴点**：
  - **响应式栈（WebClient / Reactor / Gateway）的上下文透传**：这是传统 ThreadLocal/MDC 方案的盲区，需用 Reactor `Context` 或 `Hooks` 处理；
  - 各客户端统一的"出站注入 trace 头 + 入站解析"抽象；
  - 与我们 demo 的 HTTP/WS 同步链路形成互补，为未来 WebFlux 服务预留参考。
- **注意事项**：若团队后续有 WebFlux / Gateway 服务，重点参考；当前 demo 基于 Servlet 栈，暂不引入响应式依赖。

#### 6. Nike-Inc/wingtips（`Nike-wingtips`，332★）

- **定位**：Nike 开源的分布式追踪上下文库，是早期成熟的 trace/span 上下文实现，2022 年后基本停更。
- **借鉴点**：
  - **`Tracer` / `Span` / `SpanStack` 的上下文模型**：理解 traceId、spanId、parentSpanId、采样、时间戳的标准结构；
  - **`TracerRegistry` + 线程/异步传播**的设计，以及与 SLF4J MDC 的桥接；
  - 其"上下文快照 + 作用域关闭恢复"理念与我们 `TraceScope` 一致，可作为理论对照。
- **注意事项**：已停更、API 偏老（javax 时代），**只做设计参考，不引入依赖**；生产链路追踪建议直接用 Micrometer Tracing + OpenTelemetry（见第 15 个）。

#### 15. blueswen/spring-boot-observability（`blueswen-observability`，369★，替换 star-lee）

- **定位**：Spring Boot 可观测性三支柱实战仓库，基于 OpenTelemetry 采集，对接 Tempo（链路）、Prometheus（指标）、Loki（日志）与 Grafana，2026-01 仍活跃。
- **借鉴点**：
  - **从"自研 MDC traceId"平滑升级到 OpenTelemetry** 的完整路径：OTel agent / starter、trace 与日志关联（`trace_id`/`span_id` 注入日志）；
  - 本地 docker-compose 一键拉起 Tempo/Prometheus/Loki/Grafana 的可观测性环境，可作为团队演示环境模板；
  - 指标（Micrometer）、日志（Logback JSON）、链路（OTel）三者关联的最佳实践。
- **注意事项**：它是**示例/教程仓库而非可直接依赖的 starter**，用于学习与搭建演示环境；我们的 `cb-common` 仍建议保持"核心轻量 + 可选 OTel 桥接"的分层，避免强绑定某一 APM。

### C. 方法级追踪与异常告警

#### 7. wb04307201/methodTraceLog（`methodTraceLog`，49★）

- **定位**：非侵入式 AOP 方法调用追踪，生成调用树（trace tree）并支持慢方法/异常告警。
- **借鉴点**：
  - **方法调用树**的构建：用栈记录嵌套调用的进入/退出，输出带缩进的调用链，便于排查复杂业务；
  - 基于 `@Around` + 线程局部栈的实现，与我们 `ServiceLogAspect` 同源，可扩展为"调用树 + 耗时聚合"；
  - 慢方法阈值告警思路（与 `HttpAccessLogFilter` 的慢请求 WARN 呼应）。
- **注意事项**：调用树在高并发下需注意线程安全与日志量，生产建议采样或仅在调试开关下开启。

#### 9. GuangYiDing/exception-notify（`exception-notify`，56★）

- **定位**：全局异常告警 + 全链路追踪，支持钉钉 / 飞书 / 企业微信机器人推送。
- **借鉴点**：
  - **异常通知的触发点**：`@RestControllerAdvice` 全局异常处理 + 异步推送，避免告警阻塞主流程；
  - 告警内容模板：traceId、请求方法/URI/参数、异常堆栈、环境、实例；
  - 与 traceId 联动：告警消息里带 traceId，可直接到日志平台检索整条链路。
- **注意事项**：推送渠道与 webhook 配置需按团队实际调整；建议作为独立的 `cb-common-alert` 可选模块，而非塞进核心 starter。


### D. 通用 web starter / 统一返回 / 防护

#### 10. feiniaojin/graceful-response（`graceful-response`，1262★）

- **定位**：高 star 的统一返回值 / 全局异常 / 错误码 / 参数校验增强框架，支持 Spring Boot 2/3。
- **借鉴点**：
  - **统一响应体**：`Response` 包装 + 异常到错误码的映射，避免每个 Controller 手写 `Result`；
  - **`@ExceptionHandler` 与错误码枚举**的分层设计，以及对 `@Valid` 校验异常的统一处理；
  - 响应体增强（如字段脱敏、字段裁剪）的扩展点。
- **注意事项**：它是一套**有强约定的完整框架**，引入会改变团队现有返回结构；建议只借鉴其"错误码 + 全局异常 + 校验"的设计，在 `cb-common` 中以可选 starter 提供，而非强制替换。

#### 8. BigGG-Guardian/guardian（`guardian`，179★）

- **定位**：面向 Web 接口的通用防护 starter，集成防重提交、限流、幂等、慢接口检测、请求链路追踪、IP 黑白名单、防重放。
- **借鉴点**：
  - **注解式防护**：`@RepeatSubmit`、`@RateLimit`、`@Idempotent` 等注解 + AOP/拦截器实现；
  - **慢接口检测**与链路追踪的结合，可与我们的访问日志/切面共用同一套统计；
  - 防重放（timestamp + nonce + 签名）、IP 黑白名单等安全能力的实现位置（Filter/Interceptor）。
- **注意事项**：功能多、耦合了 Redis 等中间件，**不建议整体引入**；可作为二期 `cb-common-guard` 模块的需求与实现清单。

#### 11. luminion/spring-boot-starter（`luminion-starter`，11★）

- **定位**：通用场景 starter 集合，覆盖 web、校验、序列化等常见能力。
- **借鉴点**：
  - **多 starter 拆分与自动装配组织**：如何把一类能力拆成独立 starter、统一 `@ConfigurationProperties` 前缀；
  - `AutoConfiguration.imports` 注册、`@ConditionalOnClass` / `@ConditionalOnProperty` 的用法。
- **注意事项**：star 低、能力较杂，主要用于对照"starter 工程骨架"，具体实现需甄别。

#### 12. ChildrenGreens/web-spring-boot-starter（`ChildrenGreens-web-starter`，12★）

- **定位**：轻量 Web 层开箱 starter，结构简洁，适合作为"一个 web starter 该长什么样"的对照。
- **借鉴点**：
  - 统一异常处理、跨域、Jackson 配置、Web 配置的集中装配；
  - 自动配置类与 `Properties` 的命名、包结构、条件注解使用；
  - 与我们 `cb-common-starter` 的包结构（`config/web/aspect/autoconfigure`）高度可比。
- **注意事项**：同样是低 star 个人项目，**参考结构与配置项命名**，不直接依赖。

---

## 三、参考库与 cb-common-demo 的映射

| 能力域 | 主要参考库 | demo 现状 | 后续建议 |
|---|---|---|---|
| traceId 生成 / MDC 作用域 | Archimedes、Nike-wingtips、TLog | ✅ `TraceContextManager` + `TraceScope`（快照回滚） | 对齐 OTel trace/span 模型 |
| HTTP 访问日志 | tosan、zalando-logbook、mr-box-api-logging | ✅ `HttpAccessLogFilter`（方法/URI/状态/耗时/IP/慢请求） | 按需记录请求体/响应体（参考 logbook BodyFilter） |
| Controller/Service 切面 | spring-boot-starter-log、mr-box、methodTraceLog | ✅ `ControllerLogAspect` / `ServiceLogAspect` | 调用树、采样、慢方法聚合 |
| WebSocket 日志 | eap-common-boot4（WS 装饰器） | ✅ 握手拦截器 + 消息级装饰器 | STOMP 场景的 ChannelInterceptor 透传 |
| 跨进程透传（Feign/HTTP/MQ/线程池） | log-tracing、lzhpo、Redick01、TLog | ⬜ 仅 HTTP/WS 核心 | P7 扩展出站拦截器、线程池装饰器、MQ 头透传 |
| 敏感字段脱敏 | eap-common、XIAOXUsop、easy-desensitize | ⬜ 配置项预留 `mask-sensitive` | Jackson3 序列化器 + 日志切面复用 |
| 业务审计日志 | log-record、mr-box-api-logging | ⬜ 不含（独立 operatelog starter） | P7 独立模块，SpEL + 异步管道 |
| 统一返回 / 全局异常 | graceful-response、ChildrenGreens | ⬜ demo 用 `Map.of` 简单返回 | 可选 `cb-common-web` 提供 Result/错误码 |
| 接口防护（限流/幂等/防重） | guardian | ⬜ 不含 | 二期 `cb-common-guard` |
| 异常告警 | exception-notify | ⬜ 不含 | 可选 `cb-common-alert`（钉钉/飞书/企微） |
| 可观测性（指标/日志/链路） | blueswen-observability、TLog | ⬜ 文本日志 | 接入 Micrometer Tracing + OTel + Loki/Tempo |

---

## 四、落地优先级建议（与需求路线图对齐）

- **P0（已完成）**：traceId 核心 + HTTP/Service/WS 日志切面 + 自动装配 + 测试，即本 demo。
- **P1**：请求体/响应体可选记录、敏感字段脱敏、日志 JSON 化（logstash encoder）。
- **P2**：线程池 / `@Async` / `CompletableFuture` 的 MDC 透传（`ContextCopyingDecorator`）。
- **P3**：Feign / RestTemplate / WebClient / OkHttp 出站透传 + MQ 消息头透传。
- **P4**：业务审计日志 `@OperationLog`（独立 starter，参考 log-record）。
- **P5**：统一返回体 / 全局异常 / 错误码（参考 graceful-response，可选启用）。
- **P6**：接口防护（限流 / 幂等 / 防重提交，参考 guardian）与异常告警（参考 exception-notify）。
- **P7**：对接 Micrometer Tracing / OpenTelemetry，日志与 trace 关联，搭建 Tempo/Prometheus/Loki/Grafana 演示环境（参考 blueswen）。

---

## 五、本地位置与使用

- 参考库根目录：`C:\Users\Administrator\Desktop\项目基础包建设\02-参考资料\01-github参考\`
- 离线 zip：`...\01-github参考\_zips\`（每个库一个 `<目录名>.zip`，可离线翻阅）
- 第一批 6 库与本批 15 库合计 **21 个**；建议优先精读：
  1. `Archimedes`（trace 上下文与双 starter 兼容，最值得复用）
  2. `eap-common-boot4`（SB4.1 + JDK21 实战，WS 装饰器 / 脱敏 / 过滤器）
  3. `tosan-httpserver-starter`（HTTP Filter + Service 切面 + 完整单测）
  4. `zalando-logbook`（HTTP 日志与脱敏的工业级设计）
  5. `blueswen-observability`（从自研 trace 走向 OTel 可观测性的路径）

> 风险提示：低 star 项目（mr-box、XIAOXUsop、easy-desensitize、luminion、ChildrenGreens 等）仅作**设计参考**，不建议直接作为生产依赖；生产选型优先选择活跃、测试覆盖充分、与 SB4/JDK21 兼容的库（如 logbook、TLog、graceful-response、blueswen）。
