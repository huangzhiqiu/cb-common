# cb-common-starter-single 公共基础包（单模块版）

> 把多模块版 `cb-common-starter-parent`（父 POM + `cb-common-dependencies` BOM + `cb-common-core` + `cb-common-starter`）**合并成一个 Maven 模块、一个 `pom.xml`、一个普通 starter jar**：零 `com.cb` 内部模块依赖，`mvn clean install` 即可装入本地仓库，业务项目只依赖这一个坐标。
>
> **功能与多模块版完全等价**：15 个主类 + 3 个测试类原样合并，Java 包名 `com.cb.common.log.*` 不变，自动配置注册文件与配置元数据原样保留，已通过 11 个单元测试。
>
> - 多模块版工程：`../cb-common/`（4 个制品）
> - 独立引用 Demo：`../cb-common-demo/`（引用的是多模块坐标 `com.cb:cb-common-starter`）

---

## 1. 坐标与产物

| 项 | 值 |
|---|---|
| groupId | `com.cb` |
| artifactId | `cb-common-starter-single` |
| version | `1.0.0-SNAPSHOT`（正式发布改为 `1.0.0`） |
| packaging | `jar`（**普通 jar，不是可执行 fat jar**） |
| 产物 | `target/cb-common-starter-single-1.0.0-SNAPSHOT.jar`（约 33 KB） |
| 内部模块依赖 | **无**（不依赖 `cb-common-core` / `cb-common-dependencies` / 任何 `com.cb` 制品） |
| 父 POM | 直接继承官方 `org.springframework.boot:spring-boot-starter-parent:4.1.3` |

> **坐标命名说明（重要）**：当前 artifactId 刻意取 `cb-common-starter-single`，以便与多模块制品 `com.cb:cb-common-starter` **并存于本地仓库 / Nexus 做对比**，互不覆盖。
> 若团队决定用本单模块版作为正式发布版，只需把 `pom.xml` 里的 `<artifactId>cb-common-starter-single</artifactId>` 改成 `cb-common-starter`，业务引用坐标即与多模块版统一为 `com.cb:cb-common-starter`（注意：改后与多模块版同坐标，二者不能同时 deploy 到同一仓库，需二选一）。

---

## 2. 与多模块版对照

### 2.1 结构合并映射

```mermaid
flowchart LR
  subgraph MULTI["多模块版 cb-common-starter（Reactor 4 个制品）"]
    P["cb-common-starter-parent<br/>pom 聚合 + 版本/插件/Nexus"]
    B["cb-common-dependencies<br/>内部 BOM"]
    C["cb-common-core<br/>trace 内核 5 类"]
    S["cb-common-starter<br/>自动配置 + 切面/web/ws 10 类"]
    P --> B
    P --> C
    P --> S
    S --> C
  end

  subgraph SINGLE["单模块版 cb-common-starter-single（1 个制品）"]
    JP["pom 直接继承官方<br/>spring-boot-starter-parent 4.1.3"]
    J["cb-common-starter-single.jar<br/>core 5 类 + starter 10 类<br/>+ imports / 元数据"]
    JP --> J
  end

  C -. "原样合并（包名不变）" .-> J
  S -. "原样合并（包名不变）" .-> J
  B -. "Spring 版本由官方 parent 管理" .-> JP
```

### 2.2 维度对照

| 维度 | 多模块版 `cb-common/`（主制品坐标 `cb-common-starter`） | 单模块版 `cb-common-starter-single/` |
|---|---|---|
| Maven 模块数 | 4（parent + BOM + core + starter） | **1**（仅本工程） |
| 构建 Reactor | 一次构建 4 个项目 | 单项目 `mvn clean install` |
| 内部依赖 | starter 依赖 core；parent import 内部 BOM | **无任何 `com.cb` 内部依赖** |
| 父 POM | 内部 `cb-common-starter-parent` | 官方 `spring-boot-starter-parent` |
| 首次 `deploy` 上传制品 | **4 个**（parent pom、BOM、core jar、starter jar） | **1 个**（本 jar + 其 pom） |
| 业务项目直接依赖坐标 | `com.cb:cb-common-starter`（还需能解析内部 parent/BOM/core） | `com.cb:cb-common-starter-single`（**仅这一个坐标**） |
| 本地仓库并存 | 与单模块版坐标不同，可并存 | 与多模块版坐标不同，可并存 |
| 适用场景 | 能力会持续拆分、core 需被非 Spring 项目复用、多 starter 家族 | 第一步求简、单一 starter、快速发布与接入 |
| 功能 / 测试 | 15 主类 + 3 测试 | **完全相同**（15 主类 + 3 测试，11 个用例全绿） |

---

## 3. 目录结构

```text
cb-common-starter-single/
├── pom.xml                          # 单模块 POM：继承 SB 4.1.3，内联全部依赖/插件/Nexus
├── README.md                        # 本文件
├── .gitignore
├── settings.xml                     # 阿里云镜像（本地构建用）
├── settings-nexus.xml               # Nexus 账号（deploy 用，占位待填）
└── src/
    ├── main/
    │   ├── java/com/cb/common/log/
    │   │   ├── core/                # 原 cb-common-core：TraceConfig / TraceContextManager /
    │   │   │                        #   TraceIdGenerator / TraceScope / UuidTraceIdGenerator
    │   │   ├── autoconfigure/       # CbCommonLogAutoConfiguration（@AutoConfiguration 入口）
    │   │   ├── config/              # CbCommonLogProperties（前缀 cb.common.log）
    │   │   ├── aspect/             # ControllerLogAspect / ServiceLogAspect / LogOperation
    │   │   ├── support/            # LogFormatters（参数/结果截断、未来脱敏）
    │   │   ├── web/                 # TraceIdFilter / HttpAccessLogFilter
    │   │   └── websocket/          # WsTraceHandlerDecorator / WsTraceHandshakeInterceptor
    │   └── resources/META-INF/
    │       └── spring/
    │           └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
    └── test/java/com/cb/common/log/
        ├── core/TraceContextManagerTest.java
        ├── web/TraceIdFilterTest.java
        └── websocket/WsTraceHandlerDecoratorTest.java
```

> Java 包名是 `com.cb.common.log.*`；配置属性前缀是 `cb.common.log`，二者同名但互不影响。

---

## 4. 环境基线与构建

- JDK 21（Amazon Corretto 21.0.12 验证）
- Maven 3.9+（本工程使用 3.9.8）
- Spring Boot 4.1.3 / Spring Framework 7 / Tomcat 11

### 4.1 构建并安装到本地仓库（已验证）

```powershell
# 若 mvn 已在 PATH，可省略下面两行 JAVA_HOME / mvn 绝对路径
$env:JAVA_HOME = "C:\Program Files\Amazon Corretto\jdk21.0.12_9"
$mvn = "C:\Users\Administrator\.m2\wrapper\dists\apache-maven-3.9.8-bin\337e6d14\apache-maven-3.9.8\bin\mvn.cmd"

cd "C:\Users\Administrator\Desktop\项目基础包建设\cb-common-two-projects\cb-common-single"
& $mvn -s settings.xml clean install
```

- 测试结果：`Tests run: 11, Failures: 0, Errors: 0, Skipped: 0`
- 安装产物：`~/.m2/repository/com/cb/cb-common-starter-single/1.0.0-SNAPSHOT/cb-common-starter-single-1.0.0-SNAPSHOT.jar`
- 跳过测试：追加 `-DskipTests`；只打包不安装：把 `install` 换成 `package`。

---

## 5. 业务项目如何引用

### 5.1 引入 starter 坐标

```xml
<dependency>
    <groupId>com.cb</groupId>
    <artifactId>cb-common-starter-single</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

> 若业务项目也继承 `spring-boot-starter-parent:4.1.3`（推荐，与本工程一致），版本可由 parent 管理；若不继承 parent，请自行 import `spring-boot-dependencies:4.1.3` BOM。

### 5.2 宿主需按需显式引入的能力依赖

starter 把 Spring / AspectJ / Servlet / WebSocket 全部声明为 `<optional>true</optional>`，**不会传递给业务项目**，由宿主按用到的能力自行引入（与多模块版、`cb-common-demo` 完全一致）：

| 能力 | 宿主需引入（示例） | 缺失时的行为（条件装配保护） |
|---|---|---|
| TraceId 过滤器 + HTTP 访问日志 | `spring-boot-starter-web` | classpath 无 `jakarta.servlet.Filter` 时两个 Filter 不装配 |
| Controller / Service 日志切面 | `aspectjweaver`（`spring-aop` 通常由 web 传递） | classpath 无 `org.aspectj.lang.annotation.Aspect` 时两个 Aspect 不装配 |
| WebSocket 握手 trace | `spring-boot-starter-websocket` | classpath 无 `WebSocketHandler` 时 WS 配置不装配 |
| 日志实现 | `spring-boot-starter-logging`（或任意 SLF4J 实现） | 无日志实现时仅门面无输出（宿主一般已具备） |

```xml
<!-- 业务项目 pom 示例：web + aop + websocket 全量启用 -->
<dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
<dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-websocket</artifactId></dependency>
<dependency><groupId>org.aspectj</groupId><artifactId>aspectjweaver</artifactId></dependency>
```

### 5.3 配置示例（`application.yml`，全部可缺省，缺省即默认值）

```yaml
cb:
  common:
    log:
      enabled: true                 # 总开关，缺省 true
      trace:
        enabled: true
        header-name: X-Trace-Id     # 请求/响应头名
        mdc-key: traceId            # MDC 中 traceId 的 key
        span-id-key: spanId        # MDC 中 spanId 的 key
        response-header: true       # 是否回写响应头
        use-project-trace-id: false # 是否信任宿主 MDC 已有 traceId
        max-length: 256             # traceId 最大长度，超出截断
      http:
        enabled: true
        log-request: true
        slow-threshold-ms: 1000     # 慢请求阈值
        mask-sensitive: true       # 敏感信息脱敏（预留）
      service:
        enabled: true
        log-args: true
        log-result: true
        slow-threshold-ms: 1000
      websocket:
        enabled: true
        log-payload: true
        max-payload-length: 4096
```

### 5.4 代码使用（零侵入，无需 `@ComponentScan`）

```java
@RestController
@RequestMapping("/demo")
public class DemoController {

    @GetMapping("/hello")
    public String hello(String name) {
        return "hello " + name;   // 自动被 ControllerLogAspect 记录入参/出参/耗时
    }

    @LogOperation(value = "查询订单", logArgs = true, logResult = false)
    @GetMapping("/order")
    public Order order() { return orderService.get(); }
}

@Service
public class OrderService {
    public Order get() { ... }      // 自动被 ServiceLogAspect 记录，复用 MDC 中的 traceId
}
```

- 切点：Controller 切面切所有 `@RestController` / `@Controller` 方法，或显式标注 `@LogOperation` 的方法；Service 切面切所有 `@Service` 方法，或 `@LogOperation` 方法。
- `@LogOperation` 属性：`value`（描述）、`logArgs`、`logResult`、`skip`（为 true 跳过该方法切面）。
- 自动配置类由 `AutoConfiguration.imports` 加载，**不需要**业务项目扫描 `com.cb.common` 包。

---

## 6. 自动装配机制

```mermaid
flowchart TD
  APP["业务 Spring Boot 应用<br/>继承 spring-boot-starter-parent 4.1.3"]
  DEP["依赖 cb-common-starter-single<br/>optional 依赖不传递"]
  APP --> DEP
  DEP --> IMP["META-INF/spring/...AutoConfiguration.imports<br/>注册 CbCommonLogAutoConfiguration"]
  IMP --> AC["@AutoConfiguration<br/>总开关 cb.common.log.enabled（缺省开启）"]
  AC --> CORE["TraceConfig / TraceContextManager"]
  AC --> SF["ServletFilterConfiguration<br/>@ConditionalOnClass(jakarta.servlet.Filter)"]
  AC --> AOP["AopLogConfiguration<br/>@ConditionalOnClass(AspectJ)"]
  AC --> WS["WebSocketLogConfiguration<br/>@ConditionalOnClass(WebSocketHandler)"]
  SF --> F1["TraceIdFilter"]
  SF --> F2["HttpAccessLogFilter"]
  AOP --> A1["ControllerLogAspect"]
  AOP --> A2["ServiceLogAspect"]
  WS --> W1["WsTraceHandshakeInterceptor"]
  HOST["宿主显式引入 web / aspectjweaver / websocket"]
  HOST -. "提供类路径" .-> SF
  HOST -. "提供类路径" .-> AOP
  HOST -. "提供类路径" .-> WS
```

| 能力 | 实现类 | 触发条件 |
|---|---|---|
| TraceId 过滤器 | `web.TraceIdFilter` | classpath 有 `jakarta.servlet.Filter`；受 `cb.common.log.trace.enabled` 控制；默认最高优先级 +10，仅 REQUEST 分发回写响应头 |
| HTTP 访问日志 | `web.HttpAccessLogFilter` | 同上；受 `cb.common.log.http.enabled` 控制；logger 名 `HTTP_ACCESS`，慢请求 WARN |
| Controller 切面 | `aspect.ControllerLogAspect` | classpath 有 AspectJ；受 `cb.common.log.controller.enabled` 控制；切点 `@RestController/@Controller` 或 `@LogOperation`；logger `CONTROLLER_LOG` |
| Service 切面 | `aspect.ServiceLogAspect` | classpath 有 AspectJ；受 `cb.common.log.service.enabled` 控制；切点 `@Service` 或 `@LogOperation`；logger `SERVICE_LOG` |
| WebSocket 握手 | `websocket.WsTraceHandshakeInterceptor` | classpath 有 `WebSocketHandler`；受 `cb.common.log.websocket.enabled` 控制；logger `WS_LOG` |
| WebSocket 消息装饰 | `websocket.WsTraceHandlerDecorator` | 由业务 `WebSocketConfig` 手动包装（非自动 Bean），连接/入站/异常/关闭各自独立 spanId 且共享连接级 traceId |

---

## 7. 配置项全表（前缀 `cb.common.log`）

| 配置键 | 默认值 | 说明 |
|---|---|---|
| `enabled` | `true` | 总开关（缺失时默认开启） |
| `trace.enabled` | `true` | Trace 能力开关 |
| `trace.header-name` | `X-Trace-Id` | traceId 请求/响应头名 |
| `trace.mdc-key` | `traceId` | MDC 中 traceId 的 key |
| `trace.span-id-key` | `spanId` | MDC 中 spanId 的 key |
| `trace.response-header` | `true` | 是否把 traceId 回写响应头 |
| `trace.use-project-trace-id` | `false` | 是否信任宿主 MDC 中已有的 traceId |
| `trace.max-length` | `256` | traceId 最大长度，超出截断 |
| `http.enabled` | `true` | HTTP 访问日志开关 |
| `http.log-request` | `true` | 是否记录请求行/参数 |
| `http.slow-threshold-ms` | `1000` | 慢请求阈值（毫秒） |
| `http.mask-sensitive` | `true` | 敏感信息脱敏开关（预留） |
| `service.enabled` | `true` | Service 切面开关 |
| `service.log-args` | `true` | 是否记录入参（超长截断 2000） |
| `service.log-result` | `true` | 是否记录返回值（超长截断 2000） |
| `service.slow-threshold-ms` | `1000` | Service 慢方法阈值（毫秒） |
| `controller.enabled` | `true` | Controller 切面条件开关（`@ConditionalOnProperty` 直接读 Environment，**当前 `CbCommonLogProperties` 未声明 `controller` 嵌套字段，故 IDE 无配置补全，但配置仍生效**） |
| `websocket.enabled` | `true` | WebSocket 日志开关 |
| `websocket.log-payload` | `true` | 是否记录 WS 消息体 |
| `websocket.max-payload-length` | `4096` | WS payload 最大记录长度 |

---

## 8. 测试

```powershell
& $mvn -s settings.xml test
```

| 测试类 | 用例数 | 覆盖 |
|---|---:|---|
| `core.TraceContextManagerTest` | 7 | traceId 建立 / MDC 快照 / 回滚 / 生成器 |
| `web.TraceIdFilterTest` | 3 | 过滤器建立 traceId、回写响应头、透传 |
| `websocket.WsTraceHandlerDecoratorTest` | 1 | WS 装饰器 traceId 透传 |
| **合计** | **11** | 全部通过 |

---

## 9. 发布到 Nexus（单模块只上传 1 个制品）

1. 编辑 `settings-nexus.xml`，把 `REPLACE_WITH_*` 替换为真实 Nexus 账号密码；`<server><id>` 必须与 `pom.xml` 的 `distributionManagement` 一致（`nexus-releases` / `nexus-snapshots`）。
2. 编辑 `pom.xml` 的 `cb.nexus.releases.url` / `cb.nexus.snapshots.url` 为真实仓库地址，或用 `-Dcb.nexus.releases.url=...` 临时覆盖。
3. 发布：

```powershell
# SNAPSHOT：进入 maven-snapshots，可重复覆盖（只上传本 jar + pom）
& $mvn -s settings-nexus.xml clean deploy

# 正式版：先把版本从 1.0.0-SNAPSHOT 改为 1.0.0，再 deploy 到 maven-releases
& $mvn -s settings-nexus.xml clean deploy
```

> **与多模块版的关键差异**：多模块版首次 deploy 会上传 parent pom、BOM、core、starter 共 4 个制品（业务项目解析 starter 时会沿依赖链拉取内部 parent/BOM/core）；**单模块版父 POM 直接继承官方 Spring Boot parent、无内部 BOM/core，因此 deploy 只上传 `cb-common-starter-single` 这一个 jar + pom**，业务项目无需任何 `com.cb` 内部 parent/BOM 即可解析。

---

## 10. 关键兼容点（Spring Boot 4.1 / JDK 21）

- SB4 已移除 `spring-boot-starter-aop`（停在 4.0.0-M2），本工程直接引入 `org.aspectj:aspectjweaver`（版本由 `spring-boot-dependencies` 管理，`spring-aop` 由 `spring-context` 传递）。
- SB4 模块化拆分（`spring-boot-autoconfigure` 拆为 `spring-boot-<tech>`），官方不建议同一制品同时兼容 SB3 与 SB4；本基线为 **JDK 21 + SB 4.1** 单基线。
- 两个注解处理器（`spring-boot-configuration-processor`、`spring-boot-autoconfigure-processor`）均为 `optional`，不传递给引用方；编译期生成 `spring-configuration-metadata.json` 与 `spring-autoconfigure-metadata.properties`。
- 编译期 javac 可能提示「classpath 上发现注解处理器但未显式指定 processor-path」，这是**无害警告**（Spring 官方标准依赖写法），元数据照常生成；如需消除，可在 `maven-compiler-plugin` 用 `annotationProcessorPaths` 显式声明两个 processor。
- **不要**在本工程声明 `spring-boot-maven-plugin` 的 `repackage`：starter 必须是普通 jar，否则会被打成可执行 fat jar，业务项目依赖后无法正常加载自动配置。

---

## 11. 已知差异与可选优化（不影响当前使用）

1. `cb.common.log.controller.enabled` 目前仅由 `@ConditionalOnProperty` 读取，未在 `CbCommonLogProperties` 中声明 `controller` 嵌套类，IDE 无补全；如需补全可新增 `Controller` 内部类（与 `Service` 对齐）。
2. traceId 跨线程池 / `@Async` / Feign / MQ 的透传（`MdcTaskDecorator`、出站拦截器）尚未包含在本基础包内。
3. 异常日志当前记录 `ex.getClass().getSimpleName()` 与 `ex.getMessage()`，如需完整堆栈可在切面日志末尾追加 `, ex`。
4. 日志注入 CRLF 过滤、敏感字段脱敏、`X-Forwarded-For` 伪造防护等安全加固可作为下一步。
