# cb-common-starter Demo

一个**可直接运行、测试全绿**的团队公共基础包最小完整示例，基于 **JDK 21 + Spring Boot 4.1.3**，覆盖需求第一期 `cb-common-starter` 的全部核心点：

- **traceId**：上游透传 / 自动生成 / MDC 精准作用域 / 响应头回写
- **HTTP 日志**：`TraceIdFilter`（链路）+ `HttpAccessLogFilter`（访问日志、慢请求告警）
- **Service / Controller 日志切面**：`@Aspect` 环绕记录入参、出参、异常、耗时
- **WebSocket 日志**：握手拦截器挂连接级 traceId，消息装饰器为每条消息重建 MDC
- **自动装配**：`AutoConfiguration.imports` + `@ConfigurationProperties` + 条件装配，宿主零配置接入
- **测试**：core 7 个 + starter 4 个 + sample 3 个，共 **14 个测试全部通过**

---

## 1. 架构与请求链路

### 1.1 模块依赖

```mermaid
graph TD
    Parent[cb-common-demo-parent<br/>SB 4.1.3 parent / JDK21] --> BOM[cb-common-dependencies<br/>BOM: SB + 内部制品版本]
    Parent --> Core[cb-common-core<br/>纯 Java: TraceContextManager / TraceScope]
    Parent --> Starter[cb-common-starter<br/>Filter / Aspect / WS / AutoConfig]
    Parent --> Sample[cb-common-sample<br/>可运行演示]
    Starter --> Core
    Sample --> Starter
    BOM -. import .-> Parent
```

> 设计要点：`core` 不依赖任何 servlet / spring-web，可独立单测、可被非 Web 场景复用；`starter` 只做 Spring Boot 适配，所有框架依赖（web / aop / websocket / servlet）均为 `optional`，由宿主应用提供，不强制传递版本。

### 1.2 一次 HTTP 请求的处理顺序

```mermaid
sequenceDiagram
    participant C as Client
    participant TF as TraceIdFilter<br/>(HIGHEST_PRECEDENCE)
    participant AF as HttpAccessLogFilter
    participant CA as ControllerLogAspect
    participant SV as ServiceLogAspect
    participant MDC as SLF4J MDC
    C->>TF: HTTP + X-Trace-Id?
    TF->>MDC: start(): 解析链 + 写 traceId/spanId
    TF->>AF: chain
    AF->>CA: chain
    CA->>SV: 调用 Service
    SV->>MDC: 复用同一 traceId（不重复生成）
    SV-->>CA: 返回 / 异常
    CA-->>AF: 返回
    AF->>AF: finally 打印 method/uri/status/耗时
    AF-->>TF: 返回
    TF->>C: 响应头回写 X-Trace-Id
    TF->>MDC: close(): 快照回滚（绝不 MDC.clear）
```

### 1.3 WebSocket 消息级 trace

```mermaid
flowchart LR
    H[握手 HTTP] --> HI[WsTraceHandshakeInterceptor<br/>解析 traceId 存入 Session.attributes]
    HI --> D[WsTraceHandlerDecorator]
    D --> E[连接建立: start scope]
    D --> M[每条消息: 从 attributes 取 traceId<br/>start 新 scope + 新 spanId]
    D --> X[异常 / 关闭: 同样重建 scope]
    E & M & X -->|close 精准回滚| MDC[MDC]
```

> 长连接多消息复用同一 Session、且消息在独立线程池处理，**不继承握手线程的 MDC**，因此装饰器在每个生命周期方法里从 Session attributes 取连接级 traceId 重建作用域。

---

## 2. 目录结构

```text
cb-common-demo/
├── pom.xml                         # 父 POM：spring-boot-starter-parent 4.1.3，聚合 4 模块
├── settings.xml                    # 可选：aliyun 镜像（本机网络环境用）
├── cb-common-dependencies/         # 独立 BOM（不继承父 POM，避免循环 import）
│   └── pom.xml
├── cb-common-core/                 # 纯 Java trace 核心（零 servlet 依赖）
│   └── src/main/java/com/cb/common/core/trace/
│       ├── TraceConfig.java            # 不可变配置 record
│       ├── TraceIdGenerator.java        # 生成器 SPI
│       ├── UuidTraceIdGenerator.java   # 默认 32 位 UUID
│       ├── TraceScope.java             # MDC 快照作用域（AutoCloseable）
│       └── TraceContextManager.java    # 解析链 + 作用域编排
│   └── src/test/.../TraceContextManagerTest.java
├── cb-common-starter/              # Spring Boot 适配 + 自动装配
│   └── src/main/java/com/cb/common/
│       ├── config/CbCommonLogProperties.java
│       ├── web/TraceIdFilter.java / HttpAccessLogFilter.java
│       ├── aspect/LogOperation.java / LogFormatters.java
│       │   └── ControllerLogAspect.java / ServiceLogAspect.java
│       ├── websocket/WsTraceHandshakeInterceptor.java / WsTraceHandlerDecorator.java
│       └── autoconfigure/CbCommonLogAutoConfiguration.java
│   └── src/main/resources/META-INF/spring/
│       └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
│   └── src/test/.../TraceIdFilterTest.java / WsTraceHandlerDecoratorTest.java
└── cb-common-sample/               # 可运行演示应用
    └── src/main/java/com/cb/sample/
        ├── SampleApplication.java
        ├── controller/DemoController.java
        ├── service/DemoService.java
        └── ws/DemoWebSocketHandler.java / WebSocketConfig.java
    └── src/main/resources/application.yml / logback-spring.xml
    └── src/test/.../DemoHttpIntegrationTest.java
```

---

## 3. 快速开始

环境：**JDK 21**、**Maven 3.9+**（本机 Maven 不在 PATH 时用绝对路径，见文末）。

```bash
# 1) 全量构建 + 跑全部测试
mvn -s settings.xml clean test

# 2) 安装内部模块到本地仓库（sample 依赖 core/starter）
mvn -s settings.xml install -DskipTests

# 3) 启动演示应用（二选一）
java -jar cb-common-sample/target/cb-common-sample-1.0.0-SNAPSHOT.jar
# 或
mvn -s settings.xml -pl cb-common-sample spring-boot:run
```

验证 HTTP：

```bash
# 不带 trace 头：服务端自动生成并在响应头回写
curl -i "http://localhost:8080/demo/hello?name=Benson"
# 带 trace 头：原样透传
curl -i -H "X-Trace-Id: fixed-trace-001" "http://localhost:8080/demo/hello?name=Alice"
curl -i -X POST http://localhost:8080/demo/echo -H "Content-Type: application/json" -d '{"message":"hi"}'
```

验证 WebSocket（`ws://localhost:8080/ws/demo`，可用 wscat / 浏览器控制台 / .NET ClientWebSocket）：

```bash
wscat -c ws://localhost:8080/ws/demo -H "X-Trace-Id: ws-fixed-001"
# 连接后发送任意文本，会收到 "server received: <你的内容>"
```

---

## 4. 配置项（前缀 `cb.common.log`，均有默认值）

| 配置键 | 默认值 | 说明 |
|---|---|---|
| `enabled` | `true` | 总开关 |
| `trace.enabled` | `true` | traceId 能力开关 |
| `trace.header-name` | `X-Trace-Id` | 透传 / 回写请求头名 |
| `trace.mdc-key` | `traceId` | MDC 中 traceId 的 key |
| `trace.span-id-key` | `spanId` | MDC 中 spanId 的 key |
| `trace.response-header` | `true` | 是否回写响应头 |
| `trace.use-project-trace-id` | `false` | 上游缺失时是否复用宿主已有 MDC traceId |
| `trace.max-length` | `256` | 透传 traceId 最大长度（超长截断） |
| `http.enabled` | `true` | HTTP 访问日志开关 |
| `http.slow-threshold-ms` | `1000` | 慢请求阈值，超过升级为 WARN |
| `service.enabled` | `true` | Service 切面开关 |
| `service.log-args` / `log-result` | `true` | 是否记录入参 / 出参 |
| `websocket.enabled` | `true` | WebSocket trace 开关 |
| `websocket.log-payload` | `true` | 是否记录文本消息体 |
| `websocket.max-payload-length` | `4096` | 消息体截断长度 |

日志 pattern（见 `logback-spring.xml`）：

```text
%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level [%X{traceId:-},%X{spanId:-}] %logger{36} - %msg%n
```

---

## 5. 实测结果（2026-12-12，SB 4.1.3 / JDK 21）

`mvn clean test`：**BUILD SUCCESS，Tests run: 14, Failures: 0, Errors: 0**。

真实请求日志（同一请求的 Controller / Service / Access 共享 traceId，spanId 每次请求独立）：

```text
INFO [ebdfa24e6c0941efb3b47abf77c7d58b,58c5818229d84ca0] CONTROLLER_LOG - [CTRL] DemoController#hello 入参=[Benson]
INFO [ebdfa24e6c0941efb3b47abf77c7d58b,58c5818229d84ca0] SERVICE_LOG    - [SVC] DemoService#hello 入参=[Benson]
INFO [ebdfa24e6c0941efb3b47abf77c7d58b,58c5818229d84ca0] SERVICE_LOG    - [SVC] DemoService#hello 出参=Hello, Benson! ... cost=59ms
INFO [ebdfa24e6c0941efb3b47abf77c7d58b,58c5818229d84ca0] CONTROLLER_LOG - [CTRL] DemoController#hello 出参={code=0, ...} cost=60ms
INFO [ebdfa24e6c0941efb3b47abf77c7d58b,58c5818229d84ca0] HTTP_ACCESS    - HTTP GET /demo/hello?name=Benson status=200 cost=126ms ip=0:0:0:0:0:0:0:1
```

WebSocket（握手透传 `ws-fixed-001`，连接 / 消息 / 关闭各自独立 spanId）：

```text
INFO [ws-fixed-001,bcd1b708741c476e] WS_LOG - [WS] 连接建立 sessionId=... traceId=ws-fixed-001
INFO [ws-fixed-001,8a2a465c50424f8d] WS_LOG - [WS] 入站 sessionId=... payload=hello-ws
INFO [ws-fixed-001,7b6638566ed345e7] WS_LOG - [WS] 连接关闭 status=CloseStatus[code=1000] traceId=ws-fixed-001
```

---

## 6. Spring Boot 4.1 踩坑记录（升级 / 复用必读）

1. **`spring-boot-starter-aop` 已移除**：该聚合 starter 停在 `4.0.0-M2`，4.1.3 的 BOM 不再管理它。直接引入受 BOM 管理版本的 `org.aspectj:aspectjweaver` 即可，`spring-aop` 由 `spring-context` 传递；`AopAutoConfiguration` 检测到 aspectjweaver 后自动开启 AspectJ 代理。（4.2 另出 `spring-boot-starter-aspectj`。）
2. **MockMvc 测试切片独立成模块且包名迁移**：4.1.3 中 `@AutoConfigureMockMvc` 不在 `spring-boot-test-autoconfigure`（该模块只剩 jdbc/json 切片），需额外引入 `org.springframework.boot:spring-boot-webmvc-test`，注解包名变为 `org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc`。
3. **`@SpringBootTest` 不再自动配置 MockMvc**：SB4 起必须显式标注 `@AutoConfigureMockMvc`。
4. **`optional` 依赖不传递**：`core` 把 `slf4j-api` 设为 optional 后，`starter` 编译期拿不到，需在 starter 自己再声明一次 optional `slf4j-api`；运行时由宿主的 logging starter 提供。
5. **自动装配注册**：SB3+ 统一用 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`（本 demo 已用），不再用 `spring.factories`。
6. **可选能力隔离**：servlet / AOP / WebSocket 相关 `@Bean` 放在独立嵌套 `@Configuration` 类上并加 `@ConditionalOnClass(name=...)`，宿主缺依赖时静默不装配，避免 `NoClassDefFoundError`。

---

## 7. 后续扩展（本期未做，留待 P7）

- 线程池 / `@Async` / `CompletableFuture` 的 MDC 透传（参考 log-tracing 的 `ContextCopyingDecorator`）
- Feign / RestTemplate / WebClient / OkHttp 出站透传（参考 lzhpo/logging-tracer、Redick01/log-helper）
- MQ（RabbitMQ / Kafka）消息头透传
- 日志 JSON 化（logstash-logback-encoder）、敏感字段脱敏（参考 eap-common、XIAOXUsop/desensitize）
- 业务审计日志 `@OperationLog`（独立 operatelog starter，参考 log-record、mr-box/api-logging）
- 接入 Micrometer Tracing / OpenTelemetry 时，本 demo 的 MDC key 可与 `traceId`/`spanId` 对齐

---

## 附：本机 Maven 绝对路径（mvn 不在 PATH 时）

```powershell
& "C:\Users\Administrator\.m2\wrapper\dists\apache-maven-3.9.8-bin\337e6d14\apache-maven-3.9.8\bin\mvn.cmd" -s settings.xml clean test
```
