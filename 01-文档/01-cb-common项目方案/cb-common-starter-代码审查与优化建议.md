# cb-common-starter 代码审查与优化建议

> 审查对象：`cb-common-two-projects/cb-common`（外层发布工程目录；主制品坐标仍为 `com.cb:cb-common-starter:1.0.0-SNAPSHOT`，JDK 21 + Spring Boot 4.1.3）
> 审查日期：2026-12-13　审查方式：全量源码 / POM / 测试 / 依赖树静态审查 + 已通过的构建与端到端验证
> 结论：**架构方向正确、核心 traceId 链路可用、自动装配骨架规范**；但存在 **4 个 P0（线上排障 / 安全）** 与一批 P1（健壮性、测试覆盖、发布工程化）缺口，建议按本报告分阶段收敛。

---

## 1. 总体评价

### 做得好的地方（保留）

- 分层清晰：`cb-common-core`（零 Spring 依赖的纯 Java trace 内核）与 `cb-common-starter`（自动配置 + Web 切面）分离，core 可独立单测。
- traceId 解析链合理：上游头白名单校验 → 宿主 MDC（可选）→ UUID 兜底；`TraceScope` 快照回滚、**明确禁止 `MDC.clear()`**，避免破坏宿主 MDC。
- 自动配置规范：`@AutoConfiguration` + `AutoConfiguration.imports` + `@EnableConfigurationProperties`，servlet/AOP/WS 用嵌套 `@Configuration` + `@ConditionalOnClass` 隔离，缺依赖不炸启动。
- 依赖克制：web/websocket/aop/servlet/autoconfigure 全部 `optional`，annotation-processor 也为 optional，不强制传递。
- 已具备配置元数据（`spring-configuration-metadata.json`）与自动配置条件元数据。

### 主要风险（一句话）

**能跑、能自动装配，但“生产可观测性”和“安全边界”还不完整**：异常堆栈丢失、日志可被注入/脱敏缺失、客户端 IP 可伪造；同时测试覆盖偏薄、发布插件与版本管理缺失，距离“可放心发布到 Nexus 给多个业务项目引用”还有一步。

---

## 2. 优化项分级总表

### P0 — 缺陷 / 安全，建议立即修（4 项）

| # | 位置 | 问题 | 影响 |
|---|---|---|---|
| P0-1 | `ControllerLogAspect` / `ServiceLogAspect` 的 `log.error` | 最后一个参数是 `String`，SLF4J 不打印异常堆栈 | 线上异常只有 message，无法定位 |
| P0-2 | `LogFormatters` + 所有日志出口 | URI/query、切面参数、WS payload、异常 message 未做 CRLF/控制字符过滤 | 日志注入（Log Forging），可伪造日志行 |
| P0-3 | `HttpAccessLogFilter` + 切面参数/返回值/WS payload | `maskSensitive` 配置存在但未实现；password/token/secret/身份证/手机号明文入日志 | 敏感信息泄漏到日志文件 |
| P0-4 | `HttpAccessLogFilter.resolveClientIp` | 无条件信任 `X-Forwarded-For` 第一个值 | 客户端 IP 可伪造，审计/风控/限流被绕过 |

### P1 — 健壮性 / 正确性 / 测试 / 发布，建议本迭代修（12 项）

| # | 位置 | 问题 | 建议 |
|---|---|---|---|
| P1-1 | `CbCommonLogAutoConfiguration` | Servlet/WS 嵌套配置只判 `@ConditionalOnClass`，缺 `@ConditionalOnWebApplication(SERVLET)` | WebFlux 应用误注册 Servlet Filter |
| P1-2 | `TraceIdFilter` / `HttpAccessLogFilter` | 直接 `@Bean` + 类上 `@Order`，未用 `FilterRegistrationBean` | 显式 order/urlPatterns/dispatcherTypes/asyncSupported |
| P1-3 | WS 自动配置 | 只注册握手 Interceptor，消息装饰器需业务手动 `new` 包装 | 提供 `WebSocketHandlerDecoratorFactory` 自动装饰，开箱即用 |
| P1-4 | `CbCommonLogProperties` | 无 `@Validated`/`@Min`/`@NotBlank`，无 additional-metadata | 配置校验 + 元数据补充 |
| P1-5 | Properties 多处 | `http.logRequest`、`http.maskSensitive`、`service.slowThresholdMs`、`LogOperation.value()` 为死配置/死字段 | 落地实现或从文档/类中移除 |
| P1-6 | 两个切面切点 | `@within` 过宽，拦截 toString/getter/setter，且未排除 Request/MultipartFile 等参数 | 加 `execution(public * *(..))` + 排除 Object/不可记录参数 |
| P1-7 | 两个切面 | Controller/Service 切面约 90% 代码重复 | 抽 `AbstractLogAspect` 模板基类 |
| P1-8 | trace 链路 | 无 `TaskDecorator`/线程池包装，`@Async`/线程池/`CompletableFuture` 断链 | 提供可选 MDC 跨线程传播 |
| P1-9 | 测试 | 仅 11 个用例；HTTP 过滤器/切面/WS 拦截器/自动配置/Properties 无测试；无覆盖率门禁 | 补 `ApplicationContextRunner` 等测试 + JaCoCo 门禁 |
| P1-10 | 父 POM | 缺 source/javadoc/jacoco/enforcer/flatten 插件；版本号 4 处硬编码 | 补发布/质量插件，`${revision}` 统一版本 |
| P1-11 | starter POM | `spring-messaging` 零引用；processor 未走 `annotationProcessorPaths` | 移除冗余依赖；显式声明处理器路径 |
| P1-12 | starter 根目录 | 缺 `.gitignore`，磁盘已生成 `.idea/` | 补 `.gitignore`，避免 IDE 文件入库 |

### P2 — 增强 / 演进，二期（8 项）

| # | 主题 | 建议 |
|---|---|---|
| P2-1 | 命名规范 | 第三方 starter 推荐 `cb-common-spring-boot-starter`（`<前缀>-spring-boot-starter`），当前 `cb-common-starter` 易与官方混淆；改名需同步 BOM/demo/Nexus |
| P2-2 | 模块拆分 | 规模变大后再拆 `cb-common-autoconfigure` + `cb-common-starter`（后者仅依赖声明）；当前单模块合理，不过度拆分 |
| P2-3 | 出站透传 | Feign `RequestInterceptor`、RestTemplate `ClientHttpRequestInterceptor`、WebClient `ExchangeFilterFunction`、MQ 消息头传播 |
| P2-4 | 可观测性 | 可选 JSON 结构化日志、Micrometer 指标；评估与 Micrometer Tracing/OpenTelemetry 的关系，避免两套 traceId |
| P2-5 | 生成器/SPI | `TraceIdGenerator` 注释称 SPI 但未用 `ServiceLoader`；改为 ServiceLoader 自动发现或修正注释；可提供雪花/W3C traceparent 兼容生成器 |
| P2-6 | 细节健壮性 | 超长输入先截断再正则；`TraceConfig` 紧凑构造器校验；`truncate` 按 codePoint 截断避免切断 emoji；响应已提交时不写头 |
| P2-7 | Reactive 边界 | 当前仅 Servlet + 原生 WebSocket；WebFlux/Reactive WebSocket 不支持，README 明确或二期提供 reactive 自动配置 |
| P2-8 | 文档/CI | 补日志 pattern、异步/出站边界、Bean 清单、英文版 README；提供 CI（JDK21 + verify + JaCoCo + deploy）与 `<scm>/<developers>` |

```mermaid
flowchart TD
    subgraph P0["P0 缺陷 / 安全 · 立即修（4）"]
        P01["P0-1 异常堆栈丢失"]
        P02["P0-2 日志注入 CRLF"]
        P03["P0-3 敏感信息明文"]
        P04["P0-4 客户端 IP 可伪造"]
    end
    subgraph P1["P1 健壮 / 测试 / 发布 · 本迭代（12）"]
        P1A["装配条件 / Filter 注册 / WS 装饰"]
        P1B["配置校验 / 死配置 / 切点收窄 / 切面抽象"]
        P1C["异步 MDC 传播 / 测试覆盖 / 发布插件"]
    end
    subgraph P2["P2 演进 · 二期（8）"]
        P2A["命名 / 模块拆分 / 出站透传"]
        P2B["可观测性 / SPI / 健壮细节 / Reactive"]
    end
    P0 --> P1 --> P2
```

---

## 3. P0 修复方案（可直接落地）

```mermaid
flowchart LR
    REQ["HTTP 请求 / WS 消息"] --> F1["TraceIdFilter"]
    F1 --> F2["HttpAccessLogFilter"]
    F2 --> A1["ControllerLogAspect"]
    A1 --> A2["ServiceLogAspect"]
    A2 --> W["WsTraceHandlerDecorator"]
    R1["P0-1 异常堆栈丢失<br/>P0-2 CRLF 注入<br/>P0-3 敏感明文"] -.-> A1
    R1 -.-> A2
    R2["P0-4 XFF 可伪造"] -.-> F2
    R3["P0-2 / P0-3 消息注入脱敏"] -.-> W
```

### P0-1　切面异常必须打印堆栈

`ControllerLogAspect.java` 与 `ServiceLogAspect.java` 的 catch 块，把异常对象作为最后一个参数传给 SLF4J（SLF4J 约定：最后一个参数是 `Throwable` 时打印堆栈）。

```java
// ControllerLogAspect / ServiceLogAspect 的 catch 块统一改为：
} catch (Throwable ex) {
    long cost = System.currentTimeMillis() - start;
    log.error("[CTRL] {} 异常 cost={}ms ex={}: {}",
            target, cost, ex.getClass().getSimpleName(), ex.getMessage(), ex); // 末尾 ex
    throw ex;
}
```

> 注意：当前写法 `..., ex.getMessage())` 最后一个参数是 String，SLF4J 只会把它当占位符参数，**不会**输出堆栈。两个切面都要改。

### P0-2　日志注入（CRLF / 控制字符）过滤

在 `LogFormatters` 增加统一净化方法，所有“外部输入”进入日志前都经过它：

```java
/** 把 CR/LF/Tab 与其他控制字符转义，防止日志注入（Log Forging）。 */
public static String sanitize(String raw) {
    if (raw == null) {
        return null;
    }
    StringBuilder sb = new StringBuilder(raw.length() + 16);
    for (int i = 0; i < raw.length(); i++) {
        char c = raw.charAt(i);
        switch (c) {
            case '\n' -> sb.append("\\n");
            case '\r' -> sb.append("\\r");
            case '\t' -> sb.append("\\t");
            default -> {
                if (c < 0x20 || c == 0x7F) {
                    sb.append('?');
                } else {
                    sb.append(c);
                }
            }
        }
    }
    return sb.toString();
}
```

应用点：`HttpAccessLogFilter` 的 `uri`（含 query）、`Controller/ServiceLogAspect` 的 `args/result`、`WsTraceHandlerDecorator` 的 `payload`、两处 `ex.getMessage()`。例如：

```java
String uri = LogFormatters.sanitize(
        query == null ? request.getRequestURI() : request.getRequestURI() + "?" + query);
```

### P0-3　敏感信息脱敏（落地 `maskSensitive`）

建议在 `LogFormatters` 增加基于“敏感 key”的脱敏，覆盖 query 与 `toString` 形态的参数/返回值：

```java
private static final Pattern SENSITIVE_KV = Pattern.compile(
        "(?i)((?:password|passwd|pwd|token|secret|authorization|api[-_]?key|"
      + "id[-_]?card|mobile|phone|bank[-_]?card)\\s*[=:]\\s*)[^,&\\s}\"]+");

/** 对 key=value / key: value 形态的敏感字段打码。 */
public static String maskSensitive(String text) {
    if (text == null || text.isEmpty()) {
        return text;
    }
    return SENSITIVE_KV.matcher(text).replaceAll("$1***");
}
```

- `HttpAccessLogFilter`：对 `query` 先 `sanitize` 再 `maskSensitive`；`cb.common.log.http.mask-sensitive=false` 时可关闭。
- 切面：`LogFormatters.args/result` 内部在截断前先 `maskSensitive`（可配置开关与自定义 key 列表 `cb.common.log.mask.keys`）。
- 更严格的对象级脱敏可引入 `@Sensitive` 注解 + Jackson 序列化脱敏，作为二期；当前正则方案已能覆盖绝大多数日志泄漏。

### P0-4　客户端 IP 不可无条件信任 XFF

`HttpAccessLogFilter.resolveClientIp` 改为“默认取远端地址，仅在配置可信代理时解析 XFF 右侧”：

```java
private String resolveClientIp(HttpServletRequest request) {
    // 未配置可信代理时，只认 TCP 对端地址，避免 XFF 伪造
    if (!trustedProxyEnabled) {
        return request.getRemoteAddr();
    }
    String xff = request.getHeader("X-Forwarded-For");
    if (xff != null && !xff.isBlank() && !"unknown".equalsIgnoreCase(xff)) {
        String[] hops = xff.split(",");
        // 从右往左跳过可信代理跳数，取第一个非可信地址；简单实现可取最左（需保证入口代理可信）
        return hops[0].trim();
    }
    String realIp = request.getHeader("X-Real-IP");
    return (realIp != null && !realIp.isBlank()) ? realIp.trim() : request.getRemoteAddr();
}
```

配套配置：`cb.common.log.http.trusted-proxies`（CIDR 列表，如 `10.0.0.0/8,172.16.0.0/12`）与 `trusted-proxy-hops`；生产建议由网关统一注入 `X-Real-IP`/`X-Forwarded-For`，应用只信任网关。

---

## 4. P1 修复方案（关键代码）

### P1-1　补齐 Web 应用类型条件（防 WebFlux 误装配）

`CbCommonLogAutoConfiguration` 的两个嵌套配置类增加 `@ConditionalOnWebApplication`：

```java
@Configuration(proxyBeanMethods = false)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(name = "jakarta.servlet.Filter")
static class ServletFilterConfiguration { ... }

@Configuration(proxyBeanMethods = false)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(name = "org.springframework.web.socket.WebSocketHandler")
@ConditionalOnProperty(prefix = "cb.common.log.websocket", name = "enabled",
        havingValue = "true", matchIfMissing = true)
static class WebSocketLogConfiguration { ... }
```

### P1-2　用 FilterRegistrationBean 显式注册过滤器

替代“直接 `@Bean` Filter + 类上 `@Order`”，顺序、URL、dispatch、异步支持全部确定：

```java
@Bean
@ConditionalOnMissingBean
public FilterRegistrationBean<TraceIdFilter> traceIdFilterRegistration(
        TraceContextManager manager, TraceConfig config) {
    FilterRegistrationBean<TraceIdFilter> reg = new FilterRegistrationBean<>(
            new TraceIdFilter(manager, config.responseHeader(), config.headerName()));
    reg.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
    reg.addUrlPatterns("/*");
    reg.setDispatcherTypes(EnumSet.of(DispatcherType.REQUEST, DispatcherType.ASYNC));
    reg.setAsyncSupported(true);
    return reg;
}
```

`HttpAccessLogFilter` 同理，order 用 `HIGHEST_PRECEDENCE + 20`。这样异步 dispatch（DeferredResult/Callable/SSE）也能正确建立/清理 MDC。

### P1-3　WebSocket 消息装饰器自动装配（业务零代码）

新增一个 `WebSocketHandlerDecoratorFactory` Bean，Spring 会自动装饰所有注册的 `WebSocketHandler`，无需业务手写 `WebSocketConfig`：

```java
@Bean
@ConditionalOnMissingBean
public WebSocketHandlerDecoratorFactory cbTraceWebSocketDecoratorFactory(
        TraceContextManager manager, CbCommonLogProperties props) {
    return handler -> new WsTraceHandlerDecorator(handler, manager,
            props.getWebsocket().isLogPayload(),
            props.getWebsocket().getMaxPayloadLength());
}
```

> 该接口位于 `org.springframework.web.socket.handler.WebSocketHandlerDecoratorFactory`，仅在 servlet WebSocket 环境装配（配合 P1-1）。保留现有 `WsTraceHandlerDecorator` 手动包装能力作为兜底；demo 里的 `WebSocketConfig` 可简化为只注册端点 + 握手拦截器。

### P1-4　配置属性校验 + 元数据补充

```java
@Validated
@ConfigurationProperties(prefix = "cb.common.log")
public class CbCommonLogProperties {
    @NotNull
    private Trace trace = new Trace();
    // ...
    public static class Trace {
        @NotBlank private String headerName = "X-Trace-Id";
        @NotBlank private String mdcKey = "traceId";
        @NotBlank private String spanIdKey = "spanId";
        @Min(1) private int maxLength = 256;
        // getters/setters
    }
    public static class Http { @Min(0) private long slowThresholdMs = 1000; }
    public static class Service { @Min(0) private long slowThresholdMs = 1000; }
    public static class Websocket { @Min(1) private int maxPayloadLength = 4096; }
}
```

新增 `src/main/resources/META-INF/additional-spring-configuration-metadata.json`，补充默认值、描述与 `@Min` 约束（processor 已生成基础 metadata，additional 文件用于覆盖/补充）。

### P1-5　死配置“落地或移除”

| 配置/字段 | 处置 |
|---|---|
| `http.log-request` | 落地：为 false 时不注册 `HttpAccessLogFilter`（或过滤器内直接 return） |
| `http.mask-sensitive` | 落地：接入 P0-3 脱敏开关 |
| `service.slow-threshold-ms` | 落地：Service 切面耗时超阈值打 WARN（与 HTTP 慢请求一致） |
| `LogOperation.value()` | 落地：日志中打印 `操作描述=value`，否则删除该字段 |
| `trace.enabled` | 保留（条件注解读取），但在文档说明它控制 Filter 注册，不影响 `TraceContextManager` |

### P1-6　收窄切点，避免拦截 Object 方法与不可记录参数

```java
@Around("execution(public * *(..)) && ("
        + "@within(org.springframework.web.bind.annotation.RestController) || "
        + "@within(org.springframework.stereotype.Controller) || "
        + "@annotation(com.cb.common.aspect.LogOperation))")
public Object around(ProceedingJoinPoint pjp) throws Throwable {
    MethodSignature sig = (MethodSignature) pjp.getSignature();
    Method method = sig.getMethod();
    if (method.getDeclaringClass() == Object.class
            || Set.of("toString","hashCode","equals","clone").contains(method.getName())) {
        return pjp.proceed();
    }
    // 入参过滤：跳过 Request/Response/MultipartFile/BindingResult/IO 流等
    Object[] safeArgs = filterUnrecordableArgs(pjp.getArgs());
    // ... 其余逻辑
}
```

`filterUnrecordableArgs` 用 `instanceof` 排除 `HttpServletRequest/Response`、`MultipartFile`、`BindingResult`、`InputStream/OutputStream/Reader/Writer`、`Resource` 等，避免 `toString()` 副作用与超大输出。Service 切面切点同样加 `execution(public * *(..))` 与 Object 方法排除。

### P1-7　抽取切面基类消除重复

新增 `AbstractLogAspect`（模板方法）：统一 `around` 流程（skip 判断 → 入参日志 → proceed/异常堆栈 → 出参日志/耗时），子类只提供 `logger`、日志层名（`CTRL`/`SVC`）与切点表达式。`ControllerLogAspect`、`ServiceLogAspect` 各缩减到 20 行内。

### P1-8　异步线程池 MDC 传播（可选自动配置）

```java
public class MdcTaskDecorator implements TaskDecorator {
    @Override
    public Runnable decorate(Runnable runnable) {
        Map<String, String> snapshot = MDC.getCopyOfContextMap();
        return () -> {
            Map<String, String> previous = MDC.getCopyOfContextMap();
            if (snapshot != null) MDC.setContextMap(snapshot);
            try {
                runnable.run();
            } finally {
                if (previous == null) MDC.clear(); else MDC.setContextMap(previous);
            }
        };
    }
}
```

自动配置在 `@ConditionalOnClass(ThreadPoolTaskExecutor.class)` 下注册 `TaskExecutorCustomizer`（SB 提供），对所有 `ThreadPoolTaskExecutor`/`ThreadPoolTaskScheduler` 设置该 decorator；并在 README 说明 `@Async`、`CompletableFuture`、`@Scheduled` 的传播边界（`@Scheduled` 无上游 traceId，会新建）。

## 5. P1 测试与发布工程化

### P1-9　补齐测试 + JaCoCo 覆盖率门禁

当前仅 11 个用例（core 7、filter 3、ws 1）。建议新增：

| 测试类 | 覆盖点 |
|---|---|
| `CbCommonLogAutoConfigurationTests` | 用 `ApplicationContextRunner` 验证：默认装配、总开关关闭、`@ConditionalOnMissingBean`、缺 servlet/websocket 类时静默、属性绑定与默认值 |
| `HttpAccessLogFilterTest` | 状态码/耗时、慢请求 WARN、XFF 解析与可信代理、query 脱敏 |
| `ControllerLogAspectTest` / `ServiceLogAspectTest` | 切点匹配、`skip`、异常堆栈、参数截断/脱敏、排除 Request/MultipartFile、Object 方法不拦截 |
| `WsTraceHandshakeInterceptorTest` | 握手 traceId 入 attributes、响应头回写、非法头兜底 |
| `WsTraceHandlerDecoratorTest`（补全） | 消息级新 spanId、传输异常、连接关闭、traceId 缺失兜底 |

自动配置切片测试示例（`ApplicationContextRunner`，starter 最关键的测试类型）：

```java
class CbCommonLogAutoConfigurationTests {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(CbCommonLogAutoConfiguration.class));

    @Test
    void shouldRegisterCoreBeansByDefault() {
        runner.run(ctx -> assertThat(ctx)
                .hasSingleBean(TraceContextManager.class)
                .hasSingleBean(TraceConfig.class)
                .hasSingleBean(TraceIdFilter.class)
                .hasSingleBean(HttpAccessLogFilter.class));
    }

    @Test
    void shouldBackOffWhenDisabled() {
        runner.withPropertyValues("cb.common.log.enabled=false")
              .run(ctx -> assertThat(ctx).doesNotHaveBean(TraceContextManager.class));
    }
}
```

父 POM 加 JaCoCo（`prepare-agent` + `report` + `check`，建议行覆盖门槛先设 60%、核心 trace 包 90%，分步达标）：

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.12</version>
    <executions>
        <execution><goals><goal>prepare-agent</goal></goals></execution>
        <execution><id>report</id><phase>test</phase><goals><goal>report</goal></goals></execution>
        <execution><id>check</id><phase>verify</phase>
            <goals><goal>check</goal></goals>
            <configuration><rules><rule><element>BUNDLE</element>
                <limits><limit><counter>LINE</counter><value>COVEREDRATIO</value><minimum>0.60</minimum></limit></limits>
            </rule></rules></configuration>
        </execution>
    </executions>
</plugin>
```

### P1-10　父 POM 发布/质量插件 + 版本统一

- `flatten-maven-plugin` + `<revision>1.0.0-SNAPSHOT</revision>`：消除父/BOM/子模块 4 处硬编码版本，发布时生成 `.flattened-pom.xml`。
- `maven-source-plugin`（发布源码 jar）、`maven-javadoc-plugin`（javadoc jar；私有 Nexus 可选，上 Central 必需）。
- `maven-enforcer-plugin`：`requireJavaVersion [21,)`、`requireMavenVersion [3.9,)``、`dependencyConvergence`、`bannedDependencies`（禁止 log4j-over-slf4j 等冲突）。
- `maven-release-plugin`：正式版 `1.0.0` 与 Git tag 流程；Nexus 地址建议改 HTTPS。
- 补 `<scm>`、`<developers>`、`<licenses>`（私有 Nexus 展示与未来开源）。

### P1-11　依赖精简与处理器路径

- **移除 `spring-messaging`**：依赖树确认 `org.springframework:spring-messaging:7.0.11` 存在，但全源码 0 引用（WS 用的是 `spring-websocket`）。
- 注解处理器改为显式 `annotationProcessorPaths`，消除“注解处理器未显式声明”构建警告，且不污染编译 classpath：

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <parameters>true</parameters>
        <annotationProcessorPaths>
            <path><groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-configuration-processor</artifactId><version>${spring-boot.version}</version></path>
            <path><groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-autoconfigure-processor</artifactId><version>${spring-boot.version}</version></path>
        </annotationProcessorPaths>
    </configuration>
</plugin>
```

- 按官方 starter 规范，自动配置模块建议显式依赖 `spring-boot-starter`（核心日志/YAML），具体技术 starter（web/websocket/aop）保持 optional；当前 `spring-boot-autoconfigure` 为 optional 可工作，建议补 `spring-boot-starter` 以保证宿主只引本 starter 时基础能力完整。

### P1-12　工程卫生：补 `.gitignore`

starter 根目录当前缺 `.gitignore`，磁盘已生成 `.idea/`。新增：

```gitignore
target/
*.iml
.idea/
*.log
.flattened-pom.xml
HELP.md
```

若 `.idea/` 已被 Git 跟踪，执行 `git rm -r --cached .idea` 后提交。

---

## 6. P2 演进方向（二期，不阻塞当前发布）

1. **命名**：评估改为 `cb-common-spring-boot-starter`（第三方 starter 惯例），同步 BOM/demo/Nexus；团队内部 `cb-common-starter` 亦可保留。
2. **模块拆分**：规模膨胀后拆 `cb-common-autoconfigure`（代码+测试）与 `cb-common-starter`（仅依赖声明）；当前 10 个类单模块合理。
3. **出站透传**：Feign / RestTemplate / WebClient 拦截器 + MQ 消息头传播，打通跨服务 trace。
4. **可观测性**：JSON 结构化日志、Micrometer 指标；评估直接采用 Micrometer Tracing / OpenTelemetry，避免与自研 traceId 双轨。
5. **生成器/SPI**：`TraceIdGenerator` 用 `ServiceLoader` 自动发现或修正“SPI”注释；可提供雪花 / W3C `traceparent` 兼容实现。
6. **细节健壮性**：超长输入先截断再正则；`TraceConfig` 紧凑构造器校验；`truncate` 按 codePoint 截断；响应已提交时不写头；WS 二进制消息处理。
7. **Reactive 边界**：明确不支持 WebFlux，或二期提供 `WebFilter` + Reactive WebSocket 自动配置。
8. **文档/CI**：README 补日志 pattern（`%X{traceId}`/`%X{spanId}`）、异步与出站边界、Bean 清单、英文版；提供 CI（JDK21 + `mvn verify` + JaCoCo 门禁 + Nexus deploy）。

---

## 7. 建议落地路线图

```mermaid
flowchart LR
    subgraph S1["第一阶段 · 止血（0.5~1 天）"]
        A1["P0-1 异常堆栈"] --> A2["P0-2 日志注入过滤"]
        A2 --> A3["P0-3 敏感脱敏"] --> A4["P0-4 XFF 可信代理"]
    end
    subgraph S2["第二阶段 · 健壮与易用（2~3 天）"]
        B1["P1-1/2 Web条件+FilterRegistration"] --> B2["P1-3 WS自动装饰"]
        B2 --> B3["P1-4/5 配置校验与死配置"] --> B4["P1-6/7 切点收窄+切面抽象"]
        B4 --> B5["P1-8 异步MDC传播"]
    end
    subgraph S3["第三阶段 · 质量与发布（2~3 天）"]
        C1["P1-9 测试+JaCoCo"] --> C2["P1-10 发布插件+版本统一"]
        C2 --> C3["P1-11/12 依赖精简+gitignore"] --> C4["mvn verify + demo 回归 + deploy Nexus"]
    end
    S1 --> S2 --> S3
```

### 发布前 Checklist

- [ ] `mvn -s settings.xml clean verify` 全绿，JaCoCo 核心包覆盖率达标
- [ ] 新增自动配置切片测试，`ApplicationContextRunner` 覆盖默认/关闭/缺类/自定义 Bean
- [ ] 异常日志含完整堆栈；日志注入与脱敏有单测
- [ ] XFF 仅在可信代理下解析，默认取 `remoteAddr`
- [ ] Filter 经 `FilterRegistrationBean` 注册，异步 dispatch 生效
- [ ] WS 装饰器可自动装配，demo 去掉手写包装后仍通过
- [ ] 配置项全部“有实现、有默认值、有元数据、有文档”
- [ ] 移除 `spring-messaging`，processor 走 `annotationProcessorPaths`
- [ ] `.gitignore` 生效，`.idea/target/*.log` 不入库
- [ ] source/javadoc 插件、enforcer、flatten 配置完成，版本号统一
- [ ] demo 工程重新 `install` starter 后 4 测试 + HTTP/WS 端到端回归通过
- [ ] Nexus 真实地址/凭据就绪，SNAPSHOT 先 deploy 验证，再发 Release

---

## 8. 审查涉及文件

- POM：父 `pom.xml`、`cb-common-dependencies/pom.xml`、`cb-common-core/pom.xml`、`cb-common-starter/pom.xml`
- core：`TraceConfig`、`TraceContextManager`、`TraceScope`、`TraceIdGenerator`、`UuidTraceIdGenerator`
- starter：`CbCommonLogAutoConfiguration`、`CbCommonLogProperties`、`TraceIdFilter`、`HttpAccessLogFilter`、`ControllerLogAspect`、`ServiceLogAspect`、`LogFormatters`、`LogOperation`、`WsTraceHandshakeInterceptor`、`WsTraceHandlerDecorator`
- 测试：`TraceContextManagerTest`、`TraceIdFilterTest`、`WsTraceHandlerDecoratorTest`
- 注册：`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`
- 旁证：`cb-common-demo` 的 `WebSocketConfig`（手动包装点）、依赖树（spring-messaging 未使用）
