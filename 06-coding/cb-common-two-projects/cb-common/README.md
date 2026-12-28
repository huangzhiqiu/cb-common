# cb-common 公共基础包（发布工程 · Project 1，主制品 cb-common-starter）

> 本工程**磁盘根目录名为 `cb-common`（= Git 仓库名，与 GitHub 仓库 `cb-common` 对齐），父聚合 POM 坐标为 `com.cb:cb-common-starter-parent`**，是独立的库 / 发布工程，只负责构建并发布主制品 `com.cb:cb-common-starter` 及配套 BOM / core 到本地仓库 / Nexus，**不含可运行的业务 Demo**。
> 引用方 Demo 是同级的另一个完全独立 Java Project：`../cb-common-demo`（只通过 Maven 坐标依赖 starter，不依赖本工程源码）。
>
> **命名约定（重要）**：工程根目录（= Git 仓库名）叫 `cb-common`，父聚合 POM 坐标叫 `cb-common-starter-parent`（packaging=pom）；其下**主制品子模块目录与坐标均为 `cb-common-starter`**（`com.cb:cb-common-starter` 保持不变，业务项目只直接依赖这一个坐标）。外层 `cb-common/` 是工程 / 聚合器，内层 `cb-common-starter/` 是制品模块；**目录名与 Maven 坐标是两套独立命名**，外层目录更名不影响坐标、demo 依赖与 Nexus 制品。

## 1. 模块与坐标

| 模块（目录） | groupId:artifactId | packaging | 发布 | 作用 |
|---|---|---|---|---|
| 父工程（根目录 cb-common/） | `com.cb:cb-common-starter-parent` | pom | 是 | 统一 Spring Boot 4.1.3 / JDK 21、插件、`distributionManagement`，聚合下面 3 个模块 |
| `cb-common-dependencies/` | `com.cb:cb-common-dependencies` | pom | 是 | 独立 BOM，import `spring-boot-dependencies`，统一管理 `com.cb` 内部版本 |
| `cb-common-core/` | `com.cb:cb-common-core` | jar | 是 | 纯 Java：traceId 上下文、生成器、MDC 快照回滚（slf4j 为 optional） |
| `cb-common-starter/` | `com.cb:cb-common-starter` | jar | 是（主制品） | 自动装配：TraceId 过滤器、HTTP 访问日志、Controller/Service 切面、WebSocket 装饰器；编译期使用 Lombok（`provided`/`optional`，不进产物） |

版本：`1.0.0-SNAPSHOT`（正式发布时改为 `1.0.0`）。

## 2. 包结构（按能力归拢到 `com.cb.common.log.*`）

```text
cb-common/
├── pom.xml                          # 父 POM：com.cb:cb-common-starter-parent（packaging=pom，聚合 3 模块）
├── settings.xml / settings-nexus.xml
├── cb-common-dependencies/          # BOM（独立不继承父 POM，避免循环）
├── cb-common-core/                  # 纯 Java 内核（零 Spring / servlet 依赖）
│   └── src/main/java/com/cb/common/log/core/
│       ├── TraceConfig.java
│       ├── TraceContextManager.java
│       ├── TraceIdGenerator.java
│       ├── TraceScope.java
│       └── UuidTraceIdGenerator.java
└── cb-common-starter/               # 自动配置 starter（主制品，瘦 jar）
    └── src/main/java/com/cb/common/log/
        ├── autoconfigure/  CbCommonLogAutoConfiguration   # 自动配置入口（@AutoConfiguration）
        ├── config/         CbCommonLogProperties          # 配置属性（前缀 cb.common.log）
        ├── aspect/         ControllerLogAspect / ServiceLogAspect / LogOperation
        ├── support/        LogFormatters                 # 中立日志工具（截断 / 未来脱敏）
        ├── web/            TraceIdFilter / HttpAccessLogFilter
        └── websocket/     WsTraceHandlerDecorator / WsTraceHandshakeInterceptor
```

- **core 模块**统一在 `com.cb.common.log.core`，只放与 Spring 无关的 trace 内核，可独立单测、可被非 Spring 项目复用。
- **starter 模块**统一在 `com.cb.common.log.*`，按技术层分子包；`LogFormatters` 放在中立的 `support` 包，供 `aspect` / `web` / `websocket` 单向依赖，避免跨层反向引用。
- 注意区分：Java 包名是 `com.cb.common.log.*`；**配置属性前缀**是 `cb.common.log`（见第 7 节），二者只是同名、互不影响。
- 二期新增能力（限流 / 幂等 / 分布式锁等）时，平行新增 `com.cb.common.ratelimit.*`、`com.cb.common.idempotent.*` 与对应 starter，不污染 `log` 能力包。

## 3. 环境基线

- JDK 21（Amazon Corretto 21.0.12 验证）
- Maven 3.9+（本工程使用 3.9.8）
- Spring Boot 4.1.3 / Spring Framework 7 / Tomcat 11
- Lombok 1.18.48（仅 starter 模块，`provided` + `optional`；版本由 spring-boot-dependencies BOM 托管，不打入 jar、不向下游传递；core 模块当前无 Lombok 需求，未引入）

## 4. 构建并安装到本地仓库

```powershell
# 在 cb-common 根目录执行（Reactor 一次构建 parent + BOM + core + starter）
cd cb-common
mvn -s settings.xml clean install
```

Reactor 共 4 个项目（parent + BOM + core + starter），测试全绿后装入 `~/.m2/repository/com/cb/`。
跳过测试：`mvn -s settings.xml clean install -DskipTests`。

## 5. 发布到 Nexus

1. 编辑 `settings-nexus.xml`，把 `REPLACE_WITH_*` 替换为真实 Nexus 账号密码；`<server><id>` 必须与父 POM 的 `distributionManagement` 一致（`nexus-releases` / `nexus-snapshots`）。
2. 编辑父 POM 的 `cb.nexus.releases.url` / `cb.nexus.snapshots.url` 为真实仓库地址，或用 `-Dcb.nexus.releases.url=...` 临时覆盖。
3. 执行发布：

```powershell
# SNAPSHOT：进入 maven-snapshots，可重复覆盖
mvn -s settings-nexus.xml clean deploy

# 正式版：先把版本号从 1.0.0-SNAPSHOT 改为 1.0.0，再 deploy，进入 maven-releases
mvn -s settings-nexus.xml clean deploy
```

> **为什么首次 deploy 会上传 4 个制品？** 外部项目解析 `cb-common-starter` 时，Maven 会沿依赖链连带拉取：`cb-common-core`（compile 传递）、`cb-common-starter-parent`（父 POM）、`cb-common-dependencies`（父 POM import 的 BOM）。业务项目本身只需直接依赖 `cb-common-starter` 一个坐标。

## 6. 自动配置能力

> 下列类均位于 `com.cb.common.log.*` 包下。

| 能力 | 实现类 | 触发条件 |
|---|---|---|
| TraceId 过滤器 | `log.web.TraceIdFilter` | classpath 有 `jakarta.servlet.Filter`，默认最高优先级 +10，仅 REQUEST 分发回写响应头 |
| HTTP 访问日志 | `log.web.HttpAccessLogFilter` | 同上，logger 名 `HTTP_ACCESS`，慢请求 WARN |
| Controller 切面 | `log.aspect.ControllerLogAspect` | classpath 有 AspectJ，切点 `@RestController/@Controller` 或 `@LogOperation`，logger `CONTROLLER_LOG` |
| Service 切面 | `log.aspect.ServiceLogAspect` | 同上，切点 `@Service`，logger `SERVICE_LOG` |
| 日志格式化 | `log.support.LogFormatters` | 切面 / HTTP / WS 共用的参数与结果截断工具 |
| WebSocket 装饰器 | `log.websocket.WsTraceHandlerDecorator` + `WsTraceHandshakeInterceptor` | classpath 有 `WebSocketHandler`，连接/入站/异常/关闭各自独立 spanId 且共享连接级 traceId，logger `WS_LOG` |

## 7. 配置项（前缀 `cb.common.log`）

| 配置键 | 默认值 | 说明 |
|---|---|---|
| `enabled` | `true` | 总开关（缺失时默认开启） |
| `trace.header-name` | `X-Trace-Id` | traceId 请求/响应头名 |
| `trace.mdc-key` | `traceId` | MDC 中 traceId 的 key |
| `trace.span-id-key` | `spanId` | MDC 中 spanId 的 key |
| `trace.response-header` | `true` | 是否把 traceId 回写响应头 |
| `trace.use-project-trace-id` | `false` | 是否信任宿主 MDC 中已有的 traceId |
| `trace.max-length` | `256` | traceId 最大长度，超出截断 |
| `http.enabled` | `true` | HTTP 访问日志开关 |
| `http.slow-threshold-ms` | `1000` | 慢请求阈值（毫秒） |
| `service.enabled` | `true` | Service 切面开关 |
| `service.log-args` / `service.log-result` | `true` / `true` | 是否记录入参 / 返回值（超长截断 2000） |
| `websocket.enabled` | `true` | WebSocket 日志开关 |
| `websocket.log-payload` | `true` | 是否记录 WS 消息体 |
| `websocket.max-payload-length` | `4096` | WS payload 最大记录长度 |

## 8. 自动装配注册文件

- `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`：注册全限定名 `com.cb.common.log.autoconfigure.CbCommonLogAutoConfiguration`
- `META-INF/spring-configuration-metadata.json`：配置元数据（IDE 自动补全/提示，由 configuration-processor 生成）
- `META-INF/spring-autoconfigure-metadata.properties`：自动配置条件元数据（由 autoconfigure-processor 生成）

## 9. 关键兼容点（Spring Boot 4.1）

- SB4 已移除 `spring-boot-starter-aop`（停在 4.0.0-M2），本工程直接引入 `org.aspectj:aspectjweaver`（版本由 BOM 管理，`spring-aop` 由 `spring-context` 传递）。
- `@AutoConfigureMockMvc` 位于 `spring-boot-webmvc-test`，包名 `org.springframework.boot.webmvc.test.autoconfigure`。
- SB4 模块化拆分（`spring-boot-autoconfigure` 拆为 `spring-boot-<tech>`），官方不建议同一制品同时兼容 SB3 与 SB4；本基线为 **JDK 21 + SB 4.1** 单基线。
- 两个 annotation-processor 均为 `optional`，不会传递给引用方。
