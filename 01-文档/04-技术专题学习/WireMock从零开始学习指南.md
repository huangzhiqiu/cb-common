# WireMock 从零开始学习指南（Java / Spring Boot 实战）

> 一份面向 Java 后端开发者的 WireMock 系统入门到落地文档：从「它是什么、解决什么问题」讲起，覆盖安装、Stub、请求匹配、验证、有状态场景、故障注入、模板、代理录制、扩展机制、Spring Boot 集成与最佳实践，配 20+ 张 Mermaid 图。
>
> | 项目 | 内容 |
> | --- | --- |
> | 整理日期 | 2026-12-17 |
> | 推荐稳定版本 | **WireMock 3.13.3**（Maven Central 最新稳定线 3.13.0–3.13.3） |
> | 在研版本 | 4.0.0-beta.45（Java 17 基线、Jetty 12.1、EE11、核心模块拆分，**不建议生产主线使用**） |
> | 运行环境 | JDK 11+（3.x）；本机 JDK 21 可直接使用 3.13.3；4.x 需 JDK 17+ |
> | 本地源码 | `02-参考资料/04-wiremock/wiremock/`（官方仓库浅克隆，master 开发线，约 24MB） |
> | 官方文档 | <https://wiremock.org/docs/>　GitHub：<https://github.com/wiremock/wiremock> |
> | 适用项目 | cb-common-starter（JDK 21 + Spring Boot 4.1.3 + Maven）及所有需要模拟 HTTP 依赖的 Java 项目 |

> **版本核对说明**：本文所有坐标与版本均于 2026-12-17 从 Maven Central 元数据与官方文档核对。注意 Maven Central 的 `release` 标签当前指向 `4.0.0-beta.45`，**务必显式写死稳定版本号，不要用 `RELEASE`/`LATEST`/不写版本**，否则可能拉到 beta。Java 包名至今仍是历史遗留的 `com.github.tomakehurst.wiremock.*`，与 Maven groupId `org.wiremock` 不同。

---

## 目录

- [第 0 章 学习导航：怎么用这份文档](#第-0-章-学习导航怎么用这份文档)
- [第 1 章 WireMock 是什么](#第-1-章-wiremock-是什么)
- [第 2 章 核心概念与架构原理](#第-2-章-核心概念与架构原理)
- [第 3 章 安装与五分钟快速开始](#第-3-章-安装与五分钟快速开始)
- [第 4 章 核心用法（上）：Stub 与请求匹配](#第-4-章-核心用法上stub-与请求匹配)
- [第 5 章 核心用法（中）：验证、场景、故障、模板、录制、扩展](#第-5-章-核心用法中验证场景故障模板录制扩展)
- [第 6 章 Spring Boot 集成与 cb-common 落地](#第-6-章-spring-boot-集成与-cb-common-落地)
- [第 7 章 最佳实践、常见坑与排查](#第-7-章-最佳实践常见坑与排查)
- [第 8 章 学习路径、源码导览与练习清单](#第-8-章-学习路径源码导览与练习清单)
- [附录 A 常用 Admin REST API 速查](#附录-a-常用-admin-rest-api-速查)
- [附录 B 常用 Java DSL 速查](#附录-b-常用-java-dsl-速查)
- [附录 C 与其他 Mock 工具对比](#附录-c-与其他-mock-工具对比)
- [附录 D 版本与坐标核对记录](#附录-d-版本与坐标核对记录)

---

## 第 0 章 学习导航：怎么用这份文档

### 0.1 推荐学习路线

```mermaid
flowchart LR
    A["阶段1 建立认知<br/>是什么 / 解决什么 / 选型"] --> B["阶段2 跑通 Hello World<br/>独立 JAR + JUnit5"]
    B --> C["阶段3 掌握 Stub<br/>匹配器 / 响应 / JSON 文件"]
    C --> D["阶段4 验证与状态<br/>Verify / Scenario / 故障"]
    D --> E["阶段5 动态与录制<br/>模板 / 代理 / 录制回放"]
    E --> F["阶段6 工程化落地<br/>Spring Boot / CI / 扩展"]
    F --> G["阶段7 读源码与定制<br/>扩展点 / 源码导览"]
```

| 阶段 | 对应章节 | 学完能做到 | 建议耗时 |
| --- | --- | --- | --- |
| 1 建立认知 | 第 1 章 | 说清 WireMock 定位、适用边界、版本选型 | 0.5 天 |
| 2 跑通 Demo | 第 3 章 | 用 JUnit5 或独立 JAR 发出第一个被 Mock 的请求 | 0.5 天 |
| 3 Stub 与匹配 | 第 4 章 | 用 JSON/Java 配置任意请求匹配与响应 | 1 天 |
| 4 验证与状态 | 5.1–5.3 | 验证调用次数、模拟多步状态、注入延迟与故障 | 1 天 |
| 5 动态与录制 | 5.4–5.6 | 模板动态响应、代理录制、自定义扩展 | 1–2 天 |
| 6 工程化落地 | 第 6–7 章 | 接入 Spring Boot 4 / cb-common，规范与排障 | 1 天 |
| 7 源码与进阶 | 第 8 章 | 按导览读源码、完成练习、能写自定义扩展 | 持续 |

### 0.2 读者画像与阅读建议

- **完全没用过 Mock 框架**：按顺序读，每章都有可复制运行的最小示例；先跑通再看原理。
- **用过 Mockito / MockServer / Moco**：重点看第 1.4 节（边界对比）、第 5 章（状态/录制/模板）、第 6 章（Spring Boot 集成）。
- **要在 cb-common-starter 里推广**：直接看第 6 章（结合 TraceId、日志切面、多 Market 下游）和第 7 章（规范与坑），再决定是否把 WireMock 测试基座沉淀进 starter。

> 本文所有代码示例默认使用 **JUnit 5（Jupiter）+ Java 17/21 + Maven**；JUnit 4 写法会在关键处对照给出。

---

## 第 1 章 WireMock 是什么

### 1.1 一句话定位

**WireMock 是一个开源的 HTTP API 模拟（Mock）工具**：它在本地或 CI 中启动一个**真实的 HTTP 服务器**，按照你预先定义的规则（Stub）对收到的请求返回**可控的响应**，并记录所有请求供你验证。它可以作为 Java 库嵌入单元/集成测试，也可以作为独立进程、Docker 容器运行，还能代理真实服务并自动录制 Stub。

- 项目 2011 年由 Tom Akehurst 发起（最初是 Java 库），如今月下载量数百万级，已发展为跨语言生态（Java 原生，另有 .NET / Python / Go 等 SDK 与 WireMock Cloud 商业版）。
- 它本质上是一个**「可编程的假 HTTP 服务」**：不是在进程内用代理对象替换接口（那是 Mockito 的思路），而是真正监听端口、收发 HTTP 报文，因此能覆盖**序列化、HTTP 头、状态码、超时、断连、HTTPS、WebSocket** 等真实网络行为。

### 1.2 它解决什么问题

后端服务几乎都会调用外部 HTTP 依赖（第三方开放平台、支付、短信、风控、其他微服务）。这些依赖在开发与测试中常常：

1. **不稳定**：网络抖动、限流、宕机，导致测试偶发失败（flaky test）；
2. **不可控**：无法按需构造超时、500、脏数据、分页边界、多步状态流转；
3. **不可用**：第三方接口尚未上线、测试环境数据被污染、调用有计费/配额；
4. **难复现**：线上问题依赖特定请求头/报文，本地无法稳定复现。

WireMock 用一个本地可控的假服务替代真实依赖：

```mermaid
flowchart TB
    subgraph 无WM["没有 WireMock：测试直接依赖真实第三方"]
        direction TB
        A1["你的应用 / 被测服务"] --> A2["真实第三方 API"]
        A2 -.->|"网络抖动 / 限流 / 数据脏 / 未上线 / 计费"| A3["测试不稳定、异常分支无法覆盖、CI 不可信"]
    end
    subgraph 有WM["使用 WireMock：本地或 CI 内置模拟服务"]
        direction TB
        B1["你的应用 / 被测服务"] --> B2["WireMock 模拟服务（真实 HTTP 端口）"]
        B2 --> B3["可控状态码 / 报文 / 延迟 / 故障 / 多步状态"]
        B3 --> B4["测试稳定、可重复、可覆盖边界与异常"]
    end
```

### 1.3 在测试体系中的位置

WireMock 主要服务于**集成测试与契约/联调层**，与进程内 Mock 互补而非替代：

```mermaid
flowchart TB
    subgraph 金字塔["测试金字塔（WireMock 主要服务于集成/契约层）"]
        direction TB
        T1["端到端 E2E：少量，真实环境 / Testcontainers / 云环境"]
        T2["集成测试：较多，WireMock 模拟外部 HTTP 依赖 ★本文重点"]
        T3["单元测试：最多，Mockito 模拟进程内协作对象"]
    end
    T1 --> T2 --> T3
```

| 测试层 | 典型工具 | 模拟对象 | WireMock 角色 |
| --- | --- | --- | --- |
| 单元测试 | JUnit5 + Mockito | 进程内 Service/DAO 接口 | 一般不用 |
| 切片/集成测试 | `@SpringBootTest` + MockMvc / WebTestClient | 外部 HTTP 服务 | **主力**：模拟下游 REST/OpenAPI |
| 契约测试 | Spring Cloud Contract / Pact | 服务间契约 | 可作为 Stub Runner 底层 |
| 端到端/联调 | Testcontainers、真实环境 | 完整依赖 | 可用 WireMock 替代未就绪的第三方 |
| 开发本地联调 | WireMock Standalone / Docker | 尚未上线的 API | 作为本地假服务，前端/联调并行开发 |

### 1.4 核心能力清单

| 能力 | 说明 | 对应章节 |
| --- | --- | --- |
| HTTP Stub 打桩 | 按 URL/方法/头/Cookie/查询参数/请求体/JSONPath/XPath 等匹配，返回任意状态码、头、体 | 第 4 章 |
| 丰富匹配器 | 相等、包含、正则、JSON 语义比较、JSONPath、XPath、日期、数字、多值、AND/OR/NOT | 4.4 |
| 请求验证 Verify | 校验某请求是否发生、发生次数、参数内容；查询请求日志（Journal） | 5.1 |
| 有状态场景 Scenario | 用状态机模拟「先返回 A，调用后切换到 B」的多步流程（如创建后再查询） | 5.2 |
| 故障与延迟注入 | 固定/随机延迟（对数正态、均匀分布）、分块慢响应、空响应、畸形报文、连接重置 | 5.3 |
| 响应模板 | 基于 Handlebars，用请求参数/头/体动态生成响应，支持 JSONPath/XPath/随机值等 helper | 5.4 |
| 代理与录制回放 | 代理真实服务并自动生成 Stub；支持录制（Recording）与事后快照（Snapshot） | 5.5 |
| 三种使用形态 | 测试库内嵌（JUnit 规则/扩展）、独立 JAR 进程、Docker 容器 | 3.4–3.5 |
| 管理 API | 完整的 `__admin/**` REST API，可远程动态增删改查 Stub、请求日志、场景、设置 | 附录 A |
| 扩展机制 | 自定义请求过滤器、响应转换器、匹配器、模板 helper、Admin API、监听器等 | 5.6 |
| 其他 | HTTPS/HTTP2、WebSocket 模拟、Webhook 回调、浏览器代理、CORS、Admin Basic Auth | 5.6 / 第 7 章 |

### 1.5 适用与不适用场景

```mermaid
flowchart TD
    Q1{"被测代码是否通过 HTTP<br/>调用外部服务？"} -->|否，仅进程内调用| N1["优先用 Mockito 等进程内 Mock"]
    Q1 -->|是| Q2{"外部服务是否稳定、<br/>数据可控、可免费调用？"}
    Q2 -->|是，且只做简单联调| N2["可直接联调 / Testcontainers"]
    Q2 -->|否：不稳定 / 未上线 / 要造异常 / 要录制| Q3{"是否需要真实 HTTP 语义<br/>（状态码、超时、报文、连接）？"}
    Q3 -->|是| Y1["选用 WireMock"]
    Q3 -->|否，仅替换一个 Java 接口| Y2["Mockito 更轻量；WireMock 也可但偏重"]
```

**适合用 WireMock**：

- 被测服务通过 HTTP/HTTPS 调用第三方或其他微服务，需要在测试中隔离；
- 需要模拟超时、5xx、断连、慢响应、畸形报文等**网络层异常**；
- 需要模拟多步有状态流程（下单→支付→查询）；
- 第三方接口尚未开发完成，需要先定义契约并行开发；
- 需要录制真实流量并回放，快速生成测试 Stub；
- 需要在本地/CI 以独立进程或容器方式提供统一 Mock 服务。

**不适合 / 需谨慎**：

- 仅替换进程内的一个 Java 接口（用 Mockito 更轻）；
- 需要验证真实数据库/SQL 行为（用 Testcontainers + 真实数据库）；
- 需要完整的业务逻辑仿真（WireMock 是「响应规则引擎」，不是业务系统，复杂逻辑应放在被测代码或专门的模拟服务中）；
- 直接暴露在公网且未开启 Admin 鉴权（管理 API 可被任意改写）。

### 1.6 版本与选型（重要）

#### 1.6.1 版本路线

```mermaid
flowchart TD
    S["新项目 / 生产主线"] --> Q{"JDK 版本与稳定性要求？"}
    Q -->|"JDK 11/17/21，求稳"| V3["稳定线 org.wiremock:wiremock:3.13.3<br/>内置 Jetty 11.0.26，含 JUnit4/5 扩展"]
    Q -->|"JDK 17+，想提前体验"| V4["4.0.0-beta.45<br/>Jetty 12.1 / EE11 / 核心依赖拆分<br/>beta 不建议生产"]
    V3 --> SB{"是否使用官方 Spring Boot 集成模块？"}
    SB -->|"是"| S1["org.wiremock.integrations:wiremock-spring-boot:4.4.5<br/>独立版本线，传递 wiremock-jetty12:3.13.3 + Jetty 12.1.16"]
    SB -->|"否，最稳、最少冲突"| S2["原生 WireMockExtension / @WireMockTest（主包自带）"]
```

#### 1.6.2 Maven 坐标对照表（2026-12-17 核对）

| 用途 | groupId:artifactId | 推荐版本 | 说明 |
| --- | --- | --- | --- |
| **核心主包**（服务器 + JUnit4/5 扩展） | `org.wiremock:wiremock` | `3.13.3` | 最常用，内置 Jetty 11，测试作用域 |
| 独立可执行 JAR | `org.wiremock:wiremock-standalone` | `3.13.3` | `java -jar` 启动，自带全部依赖 |
| Jetty 12 服务器实现 | `org.wiremock:wiremock-jetty12` | `3.13.3` | 需要 Jetty 12/EE10 时使用 |
| JUnit5 独立模块 | `org.wiremock:wiremock-junit5` | 仅 `4.0.0-beta.*` | 3.13.x 中 JUnit5 扩展在主包内，无需单独引 |
| **Spring Boot 官方集成** | `org.wiremock.integrations:wiremock-spring-boot` | `4.4.5` | 注解式集成，独立版本线，搭配核心 3.13.3 |
| Docker 镜像 | `wiremock/wiremock` | `3.13.3` | Docker Hub 官方镜像（2.31.0 起） |

> **关于 Spring Boot 4.x（本项目 4.1.3）**：Spring Boot 4 基于 Spring Framework 7 / Jakarta EE 11，默认使用 Jetty 12.1.x。官方集成模块 `wiremock-spring-boot:4.4.5` 传递引入 `wiremock-jetty12:3.13.3`（Jetty 12.1.16 / EE10），方向匹配；但为避免与主应用 Jetty 版本产生依赖收敛问题，**最稳妥的做法是测试代码直接使用主包 `org.wiremock:wiremock:3.13.3` 的 `WireMockExtension`**（test scope，不影响主应用），或在 `dependencyManagement` 中锁定 WireMock 核心为 3.13.3 后再引入集成模块，并用 `mvn dependency:tree` 核对 Jetty 版本。详见第 6 章。

#### 1.6.3 三个最容易踩的版本坑

1. **不要用 `RELEASE`/`LATEST`/不写版本**：Maven Central 的 release 标签当前指向 `4.0.0-beta.45`，会拉到 beta。
2. **包名不是 `org.wiremock`**：Java 代码导入一律是 `com.github.tomakehurst.wiremock.*`（历史兼容保留）。
3. **3.x 与 2.x 坐标不同**：2.x 是 `com.github.tomakehurst:wiremock-jre8`（或 `wiremock-jre8-standalone`），3.x 起 groupId 改为 `org.wiremock`，迁移时需同时改坐标与包名（包名未变）。

---

## 第 2 章 核心概念与架构原理

> 本章不写代码，先建立心智模型。理解了「Stub = 请求匹配条件 + 响应定义」「请求日志 Journal」「场景状态机」这三条主线，后面所有 API 都是在操作这些概念。

### 2.1 十大核心概念

| 概念 | 英文/类名 | 一句话解释 |
| --- | --- | --- |
| 桩映射 | `StubMapping` | 一条规则：什么请求（RequestPattern）→ 返回什么响应（ResponseDefinition），可带优先级与场景状态 |
| 请求匹配模式 | `RequestPattern` | 对方法、URL、头、Cookie、查询参数、请求体等的匹配条件集合 |
| 响应定义 | `ResponseDefinition` | 状态码、响应头、响应体（文本/JSON/文件/base64）、延迟、故障、代理地址、转换器 |
| 匹配器 | `ValueMatcher` / `ContentPattern` | `equalTo`、`contains`、`matches`、`equalToJson`、`matchesJsonPath` 等具体比较逻辑 |
| 请求日志 | `ServeEvent` / `LoggedRequest` | 服务器收到的每个请求及其响应、是否命中 Stub 的内存记录（Journal），用于验证 |
| 验证 | `verify(...)` / `findAll(...)` | 基于 Journal 断言「某请求发生了几次、内容是什么」 |
| 场景 | `Scenario` | 一个命名状态机，初始态 `Started`，Stub 可要求/推进状态，模拟多步流程 |
| 代理 | `Proxy` | 把请求转发到真实服务，可配合录制自动生成 Stub |
| 录制/快照 | `Recording` / `Snapshot` | 把经过代理的真实流量或已收到的请求转成 Stub 映射 |
| 扩展点 | `Extension` | 过滤器、响应转换器、自定义匹配器、模板 helper、Admin API、监听器等插件接口 |
| 管理 API | `Admin API`（`/__admin/**`） | 用 HTTP 远程管理 Stub、日志、场景、设置、录制、关闭服务器 |

概念之间的关系：

```mermaid
classDiagram
    class WireMockServer {
        +start() / stop()
        +stubFor(StubMapping)
        +verify(...)
        +reset()
        +findAll(...)
    }
    class StubMapping {
        +UUID id
        +int priority
        +String scenarioName
        +String requiredScenarioState
        +String newScenarioState
        +RequestPattern request
        +ResponseDefinition response
    }
    class RequestPattern {
        +String method
        +String url / urlPath / urlPattern
        +Map headers / cookies / queryParameters
        +List bodyPatterns
    }
    class ResponseDefinition {
        +int status
        +Map headers
        +String body / jsonBody / bodyFileName
        +Fault fault
        +delayDistribution
        +String proxyBaseUrl
        +List transformers
    }
    class ServeEvent {
        +LoggedRequest request
        +ResponseDefinition responseDefinition
        +boolean wasMatched
    }
    class Scenario {
        +String name
        +String state
        +List possibleStates
    }
    WireMockServer "1" --> "*" StubMapping : 管理
    StubMapping "1" --> "1" RequestPattern : 匹配条件
    StubMapping "1" --> "1" ResponseDefinition : 响应定义
    WireMockServer "1" --> "*" ServeEvent : 记录 Journal
    StubMapping ..> Scenario : 要求/推进状态
```

### 2.2 整体架构

WireMock 本质是一个内嵌 Jetty 的 HTTP 服务器 + 一组内存存储 + 管理 API：

```mermaid
flowchart TB
    subgraph Client["调用方"]
        C1["JUnit 测试 / 被测应用"]
        C2["curl / 浏览器 / 其他服务"]
    end
    subgraph WM["WireMock 进程（测试内嵌 / 独立 JAR / 容器）"]
        direction TB
        HTTP["Jetty HTTP/HTTPS 服务器<br/>默认 8080，可用动态端口"]
        FILTER["请求过滤器链 RequestFilterV2<br/>可自定义改写请求"]
        MATCH["匹配引擎<br/>RequestPattern + 匹配器"]
        STORE["Stub 存储 StubStore<br/>内存 + mappings 目录文件"]
        SCEN["场景状态机 ScenarioStore"]
        RESP["响应生成器<br/>ResponseDefinition + 模板/转换器/故障"]
        JOURNAL["请求日志 Journal<br/>ServeEvent 环形记录，可关闭"]
        ADMIN["Admin API /__admin/**<br/>mappings / requests / scenarios / recordings / settings"]
        PROXY["代理模块 Proxy<br/>转发真实服务 + 录制"]
    end
    C1 -->|HTTP| HTTP
    C2 -->|HTTP| HTTP
    HTTP --> FILTER --> MATCH
    MATCH --> STORE
    MATCH --> SCEN
    MATCH --> RESP
    RESP -->|HTTP 响应| HTTP
    HTTP --> JOURNAL
    ADMIN --> STORE
    ADMIN --> JOURNAL
    ADMIN --> SCEN
    ADMIN --> PROXY
    PROXY -.->|录制生成 Stub| STORE
```

**关键认知**：

- **Stub 存储与请求日志是两套独立数据**：Stub 是「规则」（你配置的），Journal 是「事实」（实际收到的请求）。验证（Verify）查的是 Journal，不是 Stub。
- **Admin API 与业务端口是同一个端口**：默认都在 `8080`，管理接口统一在 `/__admin/**` 前缀下（独立部署时建议加 Basic Auth 或网络隔离）。
- **文件与内存双向同步**：启动时加载 `mappings/*.json`；通过 API/DSL 新增的 Stub 默认在内存，可 `saveAllMappings()` 落盘。

### 2.3 一次请求的完整处理流程（时序图）

```mermaid
sequenceDiagram
    autonumber
    participant App as 被测应用 / 测试代码
    participant Jetty as Jetty 服务器
    participant Filter as 请求过滤器链
    participant Matcher as 匹配引擎
    participant Store as Stub 存储
    participant Scenario as 场景状态机
    participant Resp as 响应生成（模板/故障）
    participant Journal as 请求日志
    App->>Jetty: 发送 HTTP 请求
    Jetty->>Filter: 进入过滤器链
    Filter->>Matcher: 放行（或被过滤器改写）
    Matcher->>Store: 按 priority 升序取出 Stub
    Store-->>Matcher: 返回候选 Stub 列表
    Matcher->>Scenario: 校验 requiredScenarioState
    alt 命中某个 Stub
        Scenario-->>Matcher: 场景状态匹配
        Matcher->>Resp: 交给 ResponseDefinition 生成响应
        Resp-->>Jetty: 渲染模板 / 应用延迟与故障 / 代理转发
        Jetty-->>App: 返回 HTTP 响应
        Matcher->>Scenario: 若配置 newScenarioState 则推进状态
    else 没有任何 Stub 命中
        Matcher-->>Jetty: 默认 404（或最低优先级兜底 Stub）
        Jetty-->>App: 返回 404
    end
    Jetty->>Journal: 记录 ServeEvent（请求、响应、wasMatched）
```

### 2.4 Stub 匹配决策流程

匹配是「**按优先级排序后从上到下，第一个完全匹配的 Stub 胜出**」，这是理解所有匹配问题的核心：

```mermaid
flowchart TD
    R["收到请求"] --> P["按 priority 升序排列 Stub（1 最高，默认 5）"]
    P --> L["从上到下逐个评估"]
    L --> M1{"HTTP 方法匹配？"}
    M1 -->|否| N1["跳过，评估下一个"]
    M1 -->|是| M2{"URL 匹配？<br/>url / urlPath / 路径模板 / 正则"}
    M2 -->|否| N1
    M2 -->|是| M3{"Header / Cookie / Query / Body<br/>等全部条件匹配？"}
    M3 -->|否| N1
    M3 -->|是| M4{"场景状态匹配？<br/>requiredScenarioState"}
    M4 -->|否| N1
    M4 -->|是| HIT["选中该 Stub（首个完全匹配者）"]
    N1 --> L
    L -->|遍历完仍无命中| NF["返回默认 404 HTML<br/>或 priority 最低的兜底 Stub"]
    HIT --> GEN["生成响应：延迟 / 故障 / 模板 / 代理"]
    GEN --> LOG["写入 Journal；必要时推进 Scenario 状态"]
```

> **最佳实践推论**：具体的 Stub 优先级设高（数字小），兜底的 `any(anyUrl())` 设低（数字大，如 10）。默认情况下后注册的 Stub 优先，因此测试中要注意注册顺序，或显式指定 `priority`。

### 2.5 三种使用形态对比

```mermaid
flowchart LR
    subgraph EMB["形态一：测试库内嵌（最常用）"]
        E1["JUnit5 WireMockExtension / @WireMockTest"]
        E2["JUnit4 WireMockRule"]
        E3["编程式 new WireMockServer()"]
    end
    subgraph STAND["形态二：独立进程"]
        S1["java -jar wiremock-standalone-3.13.3.jar"]
        S2["mappings/ 与 __files/ 目录"]
        S3["Admin REST API 动态配置"]
    end
    subgraph DOCK["形态三：Docker 容器"]
        D1["wiremock/wiremock:3.13.3"]
        D2["挂载 mappings / __files"]
        D3["docker-compose / K8s / CI 服务"]
    end
    EMB -.->|"同一套 Stub JSON / DSL 可互通"| STAND
    STAND -.->|"同一镜像"| DOCK
```

| 形态 | 启动方式 | 典型场景 | 优点 | 注意点 |
| --- | --- | --- | --- | --- |
| 测试库内嵌 | JUnit 扩展/规则或 `WireMockServer` | 单元/集成测试、CI | 随测试生命周期自动启停、动态端口、可直接用 Java DSL 与断言 | 每个测试类/方法注意 reset 与端口 |
| 独立 JAR | `java -jar` | 本地开发联调、前端联调、演示、共享 Mock | 不依赖项目构建，JSON 文件即规则，可用 curl/Postman 管理 | 需自行管理进程与目录；Admin API 注意鉴权 |
| Docker | `docker run` / compose | 多语言团队、CI 服务、K8s | 环境一致、易编排、可挂载 Stub 目录 | 容器内根目录 `/home/wiremock`，注意端口映射与挂载权限 |

> 三种形态使用的是**同一套 Stub 模型与 JSON 格式**：在测试里用 Java DSL 写的 Stub，可以 `saveAllMappings()` 导出为 JSON 放到独立服务或 Docker 的 `mappings/` 目录复用，反之亦然。

---

## 第 3 章 安装与五分钟快速开始

### 3.1 环境要求

| 项 | 要求 |
| --- | --- |
| JDK | 3.x 稳定线：**Java 11+**（本机 JDK 21 可直接用）；4.x beta：Java 17+ |
| 构建工具 | Maven 3.6+ 或 Gradle 7+（本文以 Maven 为主） |
| 测试框架 | JUnit 5（推荐）或 JUnit 4；也可脱离测试框架独立运行 |
| 网络 | 首次拉取依赖需访问 Maven Central（本机已配置代理 `socks5h://127.0.0.1:7897`） |

### 3.2 引入依赖

在 `pom.xml` 中加入（**务必显式写版本，scope 为 test**）：

```xml
<dependencies>
    <!-- WireMock 核心：内嵌 Jetty 11 + JUnit4/5 扩展 -->
    <dependency>
        <groupId>org.wiremock</groupId>
        <artifactId>wiremock</artifactId>
        <version>3.13.3</version>
        <scope>test</scope>
    </dependency>

    <!-- 可选：断言库（Spring Boot 项目通常已自带 AssertJ） -->
    <dependency>
        <groupId>org.assertj</groupId>
        <artifactId>assertj-core</artifactId>
        <version>3.26.3</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

> Spring Boot 项目（如 cb-common-demo）通常已有 `spring-boot-starter-test`（内含 JUnit5、AssertJ、Mockito），只需额外加 WireMock 一个依赖即可。

### 3.3 五分钟 Hello World（JUnit 5，推荐）

整体流程只有六步：

```mermaid
flowchart LR
    A["1. 加依赖<br/>test scope"] --> B["2. 启动服务器<br/>WireMockExtension"]
    B --> C["3. 注册 Stub<br/>stubFor(...)"]
    C --> D["4. 发请求<br/>HttpClient / 被测代码"]
    D --> E["5. 断言响应<br/>AssertJ"]
    E --> F["6. 验证调用<br/>verify(...)"]
```

新建 `src/test/java/com/cb/demo/WireMockHelloTest.java`：

```java
package com.cb.demo;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;

class WireMockHelloTest {

    // 1) 注册扩展：测试类级别启动一个 WireMock，动态端口，测试结束自动关闭
    @RegisterExtension
    static WireMockExtension wm = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @Test
    void helloWorld() throws Exception {
        // 2) 打桩：GET /hello 精确匹配，返回 200 + JSON
        wm.stubFor(get(urlEqualTo("/hello"))
                .willReturn(okJson("{\"message\":\"Hello, WireMock!\"}"));

        // 3) 用 JDK 自带 HttpClient 发请求（实际项目里这里是被测的 RestClient/Feign）
        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(
                HttpRequest.newBuilder()
                        .uri(wm.baseUrl() + "/hello")   // wm.baseUrl() 形如 http://localhost:53124
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString());

        // 4) 断言响应
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("Hello, WireMock!");

        // 5) 验证：WireMock 确实收到了一次匹配该条件的请求
        wm.verify(getRequestedFor(urlEqualTo("/hello")));
    }
}
```

运行后你会看到：扩展在类开始前启动服务器、每个测试方法前自动 reset（清空 Stub 与请求日志）、类结束后关闭。

**更简洁的声明式写法**（`@WireMockTest` 注解，静态 DSL 自动配置）：

```java
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import org.junit.jupiter.api.Test;
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;

@WireMockTest   // 默认随机端口、仅 HTTP；可加 httpPort=8080、httpsEnabled=true
class DeclarativeWireMockTest {

    @Test
    void ping(WireMockRuntimeInfo info) {
        stubFor(get("/ping").willReturn(ok("pong")));   // 静态 DSL 已自动指向本实例

        String body = java.net.http.HttpClient.newHttpClient()
                .send(java.net.http.HttpRequest.newBuilder()
                        .uri(info.getHttpBaseUrl() + "/ping").GET().build(),
                        java.net.http.HttpResponse.BodyHandlers.ofString())
                .body();

        assertThat(body).isEqualTo("pong");
    }
}
```

**JUnit 4 对照写法**（老项目迁移用）：

```java
@Rule
public WireMockRule wireMockRule =
        new WireMockRule(wireMockConfig().dynamicPort());   // 无参默认 8080

@Test
public void example() {
    stubFor(get(urlEqualTo("/some/thing"))
            .willReturn(aResponse().withStatus(200).withBody("Hello world!")));
    // ...
}
```

### 3.4 独立 JAR 方式（不依赖测试框架）

适用于本地开发联调、前端并行开发、演示、CI 中作为独立服务。

**第 1 步：下载 standalone JAR**（Maven Central，约几十 MB 的 fat jar）：

```text
https://repo1.maven.org/maven2/org/wiremock/wiremock-standalone/3.13.3/wiremock-standalone-3.13.3.jar
```

**第 2 步：启动**：

```bash
java -jar wiremock-standalone-3.13.3.jar --port 8080 --verbose
```

启动后会在**当前工作目录**自动创建：

```text
./
├── mappings/      # 放 Stub JSON 文件，启动时自动加载
└── __files/       # 放响应体文件（bodyFileName 引用），也可直接作为静态文件服务
```

**第 3 步：用 Admin API 动态注册一个 Stub**：

```bash
curl -X POST http://localhost:8080/__admin/mappings \
  -H "Content-Type: application/json" \
  -d '{
        "request": { "method": "GET", "url": "/hello" },
        "response": {
          "status": 200,
          "headers": { "Content-Type": "text/plain; charset=utf-8" },
          "body": "Hello, WireMock!"
        }
      }'
```

**第 4 步：访问验证**：

```bash
curl http://localhost:8080/hello
# Hello, WireMock!
```

**常用启动参数（精选，完整列表见官方文档）**：

| 参数 | 作用 |
| --- | --- |
| `--port 8080` | HTTP 端口；`--port 0` 表示随机端口 |
| `--https-port 8443` | 启用 HTTPS（默认自带自签名证书） |
| `--root-dir ./wm-data` | 指定 `mappings`/`__files` 根目录，默认当前目录 |
| `--verbose` | 打印详细请求日志 |
| `--global-response-templating` | 全局开启 Handlebars 模板（默认仅对声明了 `response-template` 的 Stub 生效） |
| `--proxy-all http://real-api.example.com` | 把所有请求代理到真实服务（常配合 `--record-mappings` 录制） |
| `--record-mappings` | 录制收到的请求为 Stub |
| `--no-request-journal` | 关闭请求日志（压测/长运行省内存） |
| `--container-threads 10` | Jetty 工作线程数（默认 10） |
| `--async-response-enabled` | 启用异步响应（延迟压测时提升吞吐） |
| `--extensions com.xxx.MyExt` | 注册自定义扩展类 |
| `--admin-api-basic-auth user:pass` | 给 Admin API 加 Basic 认证 |
| `--enable-stub-cors` | 自动给 Stub 响应加 CORS 头 |
| `--disable-gzip` | 关闭响应 gzip 压缩 |

### 3.5 Docker 方式

官方镜像 `wiremock/wiremock`（2.31.0 起），容器内工作根目录为 `/home/wiremock`：

```powershell
# Windows PowerShell：挂载 mappings 与 __files 到容器
docker run -it --rm `
  -p 8080:8080 `
  --name wiremock `
  -v "${PWD}\mappings:/home/wiremock/mappings" `
  -v "${PWD}\__files:/home/wiremock/__files" `
  wiremock/wiremock:3.13.3
```

```bash
# Linux / macOS
docker run -it --rm \
  -p 8080:8080 \
  --name wiremock \
  -v "$PWD/mappings:/home/wiremock/mappings" \
  -v "$PWD/__files:/home/wiremock/__files" \
  wiremock/wiremock:3.13.3
```

带启动参数（追加在镜像名之后）：

```bash
docker run -it --rm -p 8443:8443 wiremock/wiremock:3.13.3 \
  --https-port 8443 --verbose
```

或用环境变量 `WIREMOCK_OPTIONS`（3.2.0-2 起）：

```bash
docker run -it --rm -e WIREMOCK_OPTIONS='--https-port 8443 --verbose' -p 8443:8443 wiremock/wiremock:3.13.3
```

`docker-compose.yml` 示例：

```yaml
version: "3"
services:
  wiremock:
    image: wiremock/wiremock:3.13.3
    container_name: my_wiremock
    ports:
      - "8080:8080"
    volumes:
      - ./mappings:/home/wiremock/mappings
      - ./__files:/home/wiremock/__files
    entrypoint: ["/docker-entrypoint.sh", "--global-response-templating", "--verbose"]
```

### 3.6 三种配置方式与目录约定

WireMock 支持三种等价的 Stub 配置方式，**底层是同一份模型**：

```mermaid
flowchart TB
    subgraph 方式["三种配置方式（等价，可混用）"]
        J["Java DSL<br/>stubFor(get(...).willReturn(...))"]
        F["JSON 文件<br/>mappings/*.json（启动加载/热加载）"]
        A["Admin REST API<br/>POST /__admin/mappings"]
    end
    J --> S["StubMapping 内存模型"]
    F --> S
    A --> S
    S --> R["匹配引擎 + 响应生成"]
    S -.->|"saveAllMappings / POST /__admin/mappings/save"| F
```

- **Java DSL**：测试代码里最常用，类型安全、可重构；
- **JSON 文件**：适合独立部署、前端/测试共享、纳入 Git 版本管理与 Code Review；
- **Admin API**：适合运行时动态配置（如测试夹具、远程 Mock 平台）。

> **目录约定**：JUnit 规则/扩展默认根目录是 `src/test/resources`（即 `mappings/`、`__files/` 放在 `src/test/resources/mappings` 与 `src/test/resources/__files`）；独立 JAR/Docker 默认是启动目录或 `/home/wiremock`。可用 `wireMockConfig().withRootDirectory(...)` 或 `--root-dir` 覆盖。

---

## 第 4 章 核心用法（上）：Stub 与请求匹配

### 4.1 第一个 Stub 逐行讲解

同一个 Stub 的 Java DSL 与 JSON 写法完全等价：

```java
// Java DSL
stubFor(get(urlEqualTo("/some/thing"))
        .withHeader("Accept", containing("json"))
        .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json; charset=utf-8")
                .withBody("{\"code\":0,\"msg\":\"ok\"}")));
```

```json
// mappings/xxx.json 或 POST /__admin/mappings
{
  "request": {
    "method": "GET",
    "url": "/some/thing",
    "headers": {
      "Accept": { "contains": "json" }
    }
  },
  "response": {
    "status": 200,
    "headers": { "Content-Type": "application/json; charset=utf-8" },
    "body": "{\"code\":0,\"msg\":\"ok\"}"
  }
}
```

- `request`：匹配条件（方法 + URL + 各类属性匹配器）；
- `response`：命中后返回的响应定义；
- 顶层还可加 `priority`、`scenarioName`、`requiredScenarioState`、`newScenarioState`、`metadata`、`id` 等。

### 4.2 URL 匹配：四件套 + 路径模板

| Java DSL | JSON 字段 | 匹配范围 | 适用场景 |
| --- | --- | --- | --- |
| `urlEqualTo("/a?x=1")` | `url` | 路径 + 查询串，**精确相等**（含 query 顺序） | query 固定且顺序确定 |
| `urlMatching("/a/.*")` | `urlPattern` | 路径 + 查询串，**正则** | 通配 query |
| `urlPathEqualTo("/a")` | `urlPath` | **仅路径**精确相等（query 不参与） | **最常用**，query 顺序无关 |
| `urlPathMatching("/a/.*")` | `urlPathPattern` | 仅路径正则 | REST 路径前缀匹配 |
| `urlPathTemplate("/contacts/{id}")` | `urlPathTemplate` | RFC 6570 路径模板（3.0+） | 路径变量，可在模板响应中按名引用 |

```java
// 1) 仅匹配路径，忽略 query string（推荐）
stubFor(get(urlPathEqualTo("/api/orders")).willReturn(ok()));

// 2) 路径正则
stubFor(get(urlPathMatching("/api/orders/\\d+")).willReturn(ok()));

// 3) 路径模板 + 路径变量约束
stubFor(get(urlPathTemplate("/contacts/{contactId}/addresses/{addressId}"))
        .withPathParam("contactId", equalTo("12345"))
        .withPathParam("addressId", equalTo("99876"))
        .willReturn(ok()));
```

> 注意正则在 Java 字符串中要双反斜杠：`"/api/orders/\\d+"`；JSON 中则写 `"/api/orders/\\d+"`（JSON 转义后实际为 `\d+`）。

### 4.3 匹配器全家桶

WireMock 可对 URL、方法、查询参数、表单参数、请求头、Cookie、Basic Auth、请求体、multipart、客户端 IP（3.13.0+）等属性做匹配。匹配器体系如下：

```mermaid
mindmap
  root(("请求匹配器"))
    字符串类
      equalTo 精确相等
      equalToIgnoreCase 忽略大小写
      contains 包含
      doesNotContain 不包含
      matches 正则全匹配
      doesNotMatch 正则否定
      absent 属性缺失
    结构化类
      equalToJson JSON语义比较
      matchingJsonPath JSONPath
      equalToXml XML语义比较
      matchingXPath XPath
      binaryEqualTo 二进制
    数值日期类
      equalToNumber 数值相等
      greaterThanNumber 大于/小于
      equalToDateTime 日期前后
    多值与逻辑
      havingExactly 多值精确
      including 多值包含
      and or not 组合
    特殊
      withBasicAuth
      withClientIp
      multipart 表单
```

#### 4.3.1 字符串匹配器

```java
stubFor(get(urlPathEqualTo("/search"))
        .withQueryParam("q", equalTo("wiremock"))          // 精确
        .withHeader("Accept", containing("json"))          // 包含
        .withCookie("session", matching(".*12345.*"))     // 正则
        .withHeader("X-Trace-Id", absent())               // 必须不存在
        .withQueryParam("lang", equalToIgnoreCase("zh-CN"))
        .willReturn(ok()));
```

对应 JSON：

```json
{
  "request": {
    "method": "GET",
    "urlPath": "/search",
    "queryParameters": { "q": { "equalTo": "wiremock" } },
    "headers": { "Accept": { "contains": "json" } },
    "cookies": { "session": { "matches": ".*12345.*" } },
    "X-Trace-Id": { "absent": true }
  }
}
```

#### 4.3.2 JSON 请求体匹配（最常用）

```java
// 语义相等：忽略字段顺序、可配置忽略多余字段；默认数组顺序与多余字段会导致不匹配
stubFor(post(urlPathEqualTo("/api/orders"))
        .withRequestBody(equalToJson(
                "{\"userId\":1,\"items\":[{\"sku\":\"A1\",\"qty\":2}]}",
                true,   // ignoreArrayOrder：忽略数组顺序
                true))  // ignoreExtraElements：忽略请求中多出的字段
        .willReturn(okJson("{\"orderId\":\"O-1001\"}")));

// JSONPath：存在性 / 等值 / 正则 / 大小 / 嵌套子匹配
stubFor(post(urlPathEqualTo("/api/orders"))
        .withRequestBody(matchingJsonPath("$.userId"))                       // 字段存在
        .withRequestBody(matchingJsonPath("$.items[?(@.sku == 'A1')]"))       // 过滤表达式
        .withRequestBody(matchingJsonPath("$[?(@.items.size() == 2)]"))      // 大小
        .withRequestBody(matchingJsonPath("$.traceId", containing("abc")))   // 子匹配器
        .willReturn(ok()));
```

`equalToJson` 基于 JsonUnit，支持占位符做通配：

```json
{ "id": "${json-unit.any-string}", "createdAt": "${json-unit.any-string}" }
```

还支持 `any-number`、`any-boolean`、`any-integer`、正则占位符等（见 JsonUnit 文档）。

#### 4.3.3 XML / XPath 匹配

```java
stubFor(post(urlPathEqualTo("/soap"))
        .withRequestBody(equalToXml("<search-results/>"))
        .withRequestBody(matchingXPath("//search-results"))
        .withRequestBody(matchingXPath("/todo-list[count(todo-item) = 3]"))
        .willReturn(ok()));
```

#### 4.3.4 数值、日期、多值与逻辑组合

```java
// 数值（按数值比较，而非字符串）
.withQueryParam("page", greaterThanNumber(0))

// 日期：before / after / equalToDateTime，支持相对当前时间偏移
.withHeader("X-Date", after("2026-01-01T00:00:00"))

// 同名多值参数/头：havingExactly 精确匹配全部值；including 包含即可
.withQueryParam("id", havingExactly("1", "2", "3"))
.withQueryParam("id", including("1", "3"))

// 逻辑组合：AND / OR / NOT
.withHeader("X-Some-Value", matching("[a-z]+").and(containing("magic")))
.withQueryParam("search", matching("[a-z]+").or(absent()))
```

#### 4.3.5 其他属性

```java
// Basic Auth（等价于匹配 Authorization 头，但更直观）
.withBasicAuth("jeff@example.com", "jeffteenjefftyjeff")

// 客户端 IP（3.13.0+）
.withClientIp(equalTo("127.0.0.1"))

// multipart/form-data：可对每个 part 单独匹配头与体
.withMultipartRequestBody(aMultipart()
        .withName("info")
        .withHeader("Content-Type", containing("charset"))
        .withBody(equalToJson("{}")))
```

### 4.4 响应定义：状态码、头、体、文件、二进制

```mermaid
flowchart TD
    B["响应体来源选择"] --> Q1{"是否需要动态内容？"}
    Q1 -->|否，固定文本| T1["withBody('...') / JSON body"]
    Q1 -->|是，引用请求数据| T2["withBody(模板) + response-template 转换器（见 5.4）"]
    Q1 -->|体很大或来自文件| T3["withBodyFile('a.json')<br/>读取 __files 目录"]
    Q1 -->|二进制（图片/压缩包）| T4["withBody(byte[]) / base64Body"]
    T1 --> H["可叠加 withHeader / withStatus / 延迟 / 故障"]
    T2 --> H
    T3 --> H
    T4 --> H
```

```java
stubFor(get(urlPathEqualTo("/response-demo"))
        .willReturn(aResponse()
                .withStatus(201)
                .withStatusMessage("Created")                 // 可选状态描述
                .withHeader("Content-Type", "application/json; charset=utf-8")
                .withHeader("Set-Cookie", "session_id=abc")  // 同名头可多次调用
                .withHeader("Set-Cookie", "split=B")
                .withJsonBody(Map.of("id", 1, "name", "cb")) // 直接传对象，免转义
                // .withBodyFile("payload/order.json")        // 来自 __files/payload/order.json
                // .withBody(new byte[]{1,2,3})               // 二进制
                // .withFixedDelay(500)                       // 延迟（见 5.3）
                ));
```

JSON 等价写法：

```json
{
  "request": { "method": "GET", "urlPath": "/response-demo" },
  "response": {
    "status": 201,
    "statusMessage": "Created",
    "headers": {
      "Content-Type": "application/json; charset=utf-8",
      "Set-Cookie": ["session_id=abc", "split=B"]
    },
    "jsonBody": { "id": 1, "name": "cb" },
    "bodyFileName": "payload/order.json",
    "base64Body": "AQID"
  }
}
```

> **编码注意**：WireMock 所有字符串与 body 文件默认按 **UTF-8** 处理；body 文件路径必须是相对路径（不能以 `/` 开头），且文件放在 `__files/` 下。

### 4.5 优先级与未匹配兜底

- 每个 Stub 可设 `priority`，**数字越小优先级越高**，默认 `5`，最高 `1`，最低 `Integer.MAX_VALUE`。
- 默认情况下，**后注册的匹配 Stub 优先**；显式优先级可消除注册顺序依赖。
- 没有任何 Stub 命中时，WireMock 返回一个 **HTML 404 页面**。可用低优先级兜底 Stub 改成统一 JSON 错误：

```java
// 具体规则（优先级 1）
stubFor(get(urlEqualTo("/api/specific"))
        .atPriority(1)
        .willReturn(okJson("{\"ok\":true}")));

// 兜底：所有 /api/** 未命中时返回 401（优先级 5，默认）
stubFor(get(urlMatching("/api/.*"))
        .atPriority(5)
        .willReturn(aResponse().withStatus(401).withBody("unauthorized")));

// 全局兜底（优先级 10，最低）
stubFor(any(anyUrl())
        .atPriority(10)
        .willReturn(aResponse()
                .withStatus(404)
                .withHeader("Content-Type", "application/json")
                .withJsonBody(Map.of("status", "Error", "message", "Endpoint not found"))));
```

### 4.6 JSON 文件 Stub 实战（推荐团队协作方式）

**目录结构**（JUnit 场景默认根目录为 `src/test/resources`）：

```text
src/test/resources/
├── mappings/
│   ├── order-api.json          # 单个 Stub 对象
│   └── order-api-batch.json    # 多 Stub 文件：{"mappings":[...]}
└── __files/
    └── payload/
        └── order-detail.json   # 大响应体文件
```

**单 Stub 文件** `mappings/order-api.json`：

```json
{
  "id": "a1b2c3d4-0001-4000-8000-000000000001",
  "priority": 1,
  "request": {
    "method": "GET",
    "urlPath": "/api/orders/1001"
  },
  "response": {
    "status": 200,
    "headers": { "Content-Type": "application/json; charset=utf-8" },
    "bodyFileName": "payload/order-detail.json"
  }
}
```

**多 Stub 文件**（`{"mappings": [...]}`）：一个文件可放多条规则，适合按「下游服务」聚合。注意：**从多映射文件加载的 Stub 是只读的**，不能通过 Admin API 修改/删除（单文件 Stub 可编辑）。

**`__files` 静态文件服务**：当请求路径没有匹配的 Stub 时，WireMock 会把 `__files` 下对应文件当作静态资源返回（例如 `__files/things/a.html` 对应 `/things/a.html`）。

**批量导入与重置 API**：

```bash
# 批量导入（可指定重复策略、是否删除导入中不存在的旧 Stub）
curl -X POST http://localhost:8080/__admin/mappings/import \
  -H "Content-Type: application/json" \
  -d '{"mappings":[...],"importOptions":{"duplicatePolicy":"IGNORE","deleteAllNotInImport":true}}'

# 重置：清空所有 Stub + 请求日志（JUnit 扩展每个测试方法前自动执行）
curl -X POST http://localhost:8080/__admin/reset

# 仅清空 Stub、保留请求日志
curl -X DELETE http://localhost:8080/__admin/mappings

# 重置为启动时从文件加载的默认 Stub（保留文件 Stub）
curl -X POST http://localhost:8080/__admin/mappings/reset
```

---

## 第 5 章 核心用法（中）：验证、场景、故障、模板、录制、扩展

### 5.1 请求验证 Verify：证明「应用确实这样调用了下游」

WireMock 会把收到的每个请求记录到**请求日志（Journal）**，验证就是对这份日志做断言。这是 WireMock 区别于普通「返回固定响应」工具的关键能力——它同时是一个**调用行为验证器**。

```mermaid
flowchart LR
    REQ["实际收到的请求"] --> J["Journal 内存日志<br/>ServeEvent 列表"]
    J --> V1["verify(...) 断言调用次数/条件"]
    J --> V2["findAll(...) 取请求详情"]
    J --> V3["findUnmatchedRequests() 找未匹配请求"]
    J --> V4["findNearMissesForAllUnmatched() 近似匹配"]
    V1 --> PASS{"断言通过？"}
    PASS -->|否| FAIL["抛 VerificationException<br/>失败信息支持 IntelliJ 对比视图"]
```

#### 5.1.1 次数与条件验证

```java
// 至少发生一次（条件与 Stub 匹配器完全同源）
wm.verify(postRequestedFor(urlEqualTo("/verify/this"))
        .withHeader("Content-Type", equalTo("text/xml")));

// 精确发生 3 次
wm.verify(3, postRequestedFor(urlEqualTo("/three/times")));

// 比较器：少于 / 少于等于 / 恰好 / 多于等于 / 多于
wm.verify(lessThan(5), postRequestedFor(urlEqualTo("/many")));
wm.verify(lessThanOrExactly(5), postRequestedFor(urlEqualTo("/many")));
wm.verify(exactly(5), postRequestedFor(urlEqualTo("/many")));
wm.verify(moreThanOrExactly(5), postRequestedFor(urlEqualTo("/many")));
wm.verify(moreThan(5), postRequestedFor(urlEqualTo("/many")));
```

> 静态 DSL（`@WireMockTest` 或 `WireMock.configureFor`）下直接写 `verify(...)`；使用 `WireMockExtension` 实例时写 `wm.verify(...)`。

#### 5.1.2 查询请求日志

```java
// 取出所有匹配条件的请求（可进一步读 header/body）
List<LoggedRequest> requests =
        wm.findAll(putRequestedFor(urlMatching("/api/.*")));

// 所有未命中 Stub 的请求（即收到默认 404 的请求）
List<LoggedRequest> unmatched = wm.findUnmatchedRequests();

// 对每个未匹配请求，给出最接近的 Stub 及距离分（排障神器）
List<NearMiss> nearMisses = wm.findNearMissesForAllUnmatched();
```

#### 5.1.3 对应 Admin REST API（独立部署时可用 curl/Postman）

| 目的 | 方法与路径 |
| --- | --- |
| 统计匹配请求数 | `POST /__admin/requests/count`，body 为请求匹配条件，返回 `{"count":4}` |
| 查询全部请求事件 | `GET /__admin/requests?since=...&limit=3&unmatched=true` |
| 按条件查找请求 | `POST /__admin/requests/find` |
| 未匹配请求 | `GET /__admin/requests/unmatched` |
| 未匹配请求的近似 Stub | `GET /__admin/requests/unmatched/near-misses` |
| 清空请求日志 | `DELETE /__admin/requests` |

#### 5.1.4 验证失败怎么看

- Java 验证失败抛 `VerificationException`，异常消息按 IntelliJ 失败对比视图格式化，能直接看到「期望的请求模式 vs 实际请求」差异；
- 当请求**完全没匹配上任何 Stub** 时，优先看 `findNearMissesForAllUnmatched()` 的 distance 排序，常见原因：URL 大小写/尾斜杠、query 顺序、Header 名大小写、JSON 字段顺序/多余字段、Content-Type 不一致；
- JUnit5 扩展默认开启「**收到未匹配请求即测试失败**」（`failOnUnmatchedRequests`，可用 `.failOnUnmatchedRequests(false)` 关闭），这能防止「测试看似通过、实际根本没打到预期 Stub」。

### 5.2 有状态场景 Scenario：模拟多步交互

普通 Stub 是无状态的：同一请求永远返回同一响应。但真实服务有状态（创建后可查询、支付后状态变更）。**Scenario 是一个命名状态机**：初始状态恒为 `Started`，Stub 可要求处于某状态才生效，命中后可把场景推进到新状态。

```mermaid
stateDiagram-v2
    [*] --> Started
    Started --> Added: POST /todo/items（含 Cancel newspaper）<br/>返回 201 并推进状态
    Added --> Started: 重置场景 / 测试方法结束
    note right of Started
        GET /todo/items
        返回初始列表（仅 Buy milk）
    end note
    note right of Added
        GET /todo/items
        返回更新后列表（多出 Cancel newspaper）
    end note
```

Java DSL（官方 Todo 示例）：

```java
// 初始状态：GET 返回只有 Buy milk
stubFor(get(urlEqualTo("/todo/items")).inScenario("To do list")
        .whenScenarioStateIs(STARTED)
        .willReturn(aResponse().withBody("<items><item>Buy milk</item></items>")));

// POST 创建：命中后推进到 "Cancel newspaper item added"
stubFor(post(urlEqualTo("/todo/items")).inScenario("To do list")
        .whenScenarioStateIs(STARTED)
        .withRequestBody(containing("Cancel newspaper subscription"))
        .willReturn(aResponse().withStatus(201))
        .willSetStateTo("Cancel newspaper item added"));

// 新状态：GET 返回包含新条目的列表
stubFor(get(urlEqualTo("/todo/items")).inScenario("To do list")
        .whenScenarioStateIs("Cancel newspaper item added")
        .willReturn(aResponse().withBody(
                "<items><item>Buy milk</item><item>Cancel newspaper subscription</item></items>")));
```

JSON 等价写法（注意字段名）：

```json
{
  "mappings": [
    {
      "scenarioName": "To do list",
      "requiredScenarioState": "Started",
      "request": { "method": "GET", "url": "/todo/items" },
      "response": { "status": 200, "body": "<items><item>Buy milk</item></items>" }
    },
    {
      "scenarioName": "To do list",
      "requiredScenarioState": "Started",
      "newScenarioState": "Cancel newspaper item added",
      "request": {
        "method": "POST",
        "url": "/todo/items",
        "bodyPatterns": [{ "contains": "Cancel newspaper subscription" }]
      },
      "response": { "status": 201 }
    },
    {
      "scenarioName": "To do list",
      "requiredScenarioState": "Cancel newspaper item added",
      "request": { "method": "GET", "url": "/todo/items" },
      "response": { "status": 200, "body": "<items><item>Buy milk</item><item>Cancel newspaper subscription</item></items>" }
    }
  ]
}
```

场景管理 API：

| 目的 | 方式 |
| --- | --- |
| 查看所有场景状态 | `GET /__admin/scenarios` 或 `getAllScenarios()` |
| 重置全部场景到 Started | `POST /__admin/scenarios/reset` 或 `resetAllScenarios()` |
| 重置单个场景 | `PUT /__admin/scenarios/{name}/state`（空 body）或 `resetScenario(name)` |
| 直接设置某场景状态 | `PUT /__admin/scenarios/{name}/state`，body `{"state":"xxx"}` |

> **注意**：JUnit 扩展默认每个测试方法前 reset，场景也会回到 `Started`，因此测试间不会串状态；若一个测试方法内需要多次「回到初始态」，可显式调用 `wm.resetAllScenarios()`。

### 5.3 故障注入与延迟：测试超时、重试、降级

WireMock 能模拟真实第三方最难复现的网络问题：慢响应、长尾延迟、空响应、畸形报文、连接重置。

```mermaid
flowchart TD
    F["故障与延迟注入"] --> D["延迟类（模拟慢网络/超时）"]
    F --> B["坏响应类（模拟网络错误）"]
    D --> D1["固定延迟 withFixedDelay(ms)"]
    D --> D2["对数正态随机 withLogNormalRandomDelay(median,sigma)"]
    D --> D3["均匀随机 UniformDistribution(lower,upper)"]
    D --> D4["分块慢响应 withChunkedDribbleDelay(chunks,duration)"]
    B --> B1["EMPTY_RESPONSE 完全空响应"]
    B --> B2["MALFORMED_RESPONSE_CHUNK 先发 OK 头再发垃圾并关闭"]
    B --> B3["RANDOM_DATA_THEN_CLOSE 发垃圾后关闭"]
    B --> B4["CONNECTION_RESET_BY_PEER 连接重置（Windows 可能表现为挂起）"]
```

#### 5.3.1 固定延迟

```java
stubFor(get(urlEqualTo("/delayed")).willReturn(
        aResponse().withStatus(200).withFixedDelay(2000)));   // 2 秒后才响应
```

JSON：`"fixedDelayMilliseconds": 2000`。也可全局设置：`WireMock.setGlobalFixedDelay(500)` 或 `POST /__admin/settings` body `{"fixedDelay":500}`。

#### 5.3.2 随机延迟（模拟长尾）

```java
// 对数正态分布：median=中位数(ms)，sigma 越大尾巴越长；maxValue 可选（3.13.0+）截断长尾
stubFor(get(urlEqualTo("/random/delayed")).willReturn(
        aResponse().withLogNormalRandomDelay(90, 0.1)));

// 均匀分布：模拟稳定延迟 ± 抖动，如 20ms ± 5ms
stubFor(get(urlEqualTo("/uniform")).willReturn(
        aResponse().withRandomDelay(new UniformDistribution(15, 25))));
```

JSON：

```json
{ "delayDistribution": { "type": "lognormal", "median": 80, "sigma": 0.4, "maxValue": 100 } }
```

#### 5.3.3 分块慢响应（确定性超时测试）

把响应体切成 N 块、在总时长内逐块发送，用于测试客户端的读超时与流式处理：

```java
stubFor(get(urlEqualTo("/chunked")).willReturn(
        aResponse()
                .withStatus(200)
                .withBody("Hello world!")
                .withChunkedDribbleDelay(5, 1000)));  // 5 块，共 1000ms，每块间隔约 200ms
```

#### 5.3.4 坏响应（Fault 枚举）

```java
stubFor(get(urlEqualTo("/fault")).willReturn(
        aResponse().withFault(Fault.MALFORMED_RESPONSE_CHUNK)));
```

| Fault 值 | 行为 | 客户端通常表现 |
| --- | --- | --- |
| `EMPTY_RESPONSE` | 返回完全空响应 | 无响应体/EOF |
| `MALFORMED_RESPONSE_CHUNK` | 先发 OK 状态头，再发垃圾数据，然后关闭连接 | 协议解析异常 |
| `RANDOM_DATA_THEN_CLOSE` | 发随机垃圾后关闭连接 | 连接中断/解析失败 |
| `CONNECTION_RESET_BY_PEER` | 关闭连接并置 `SO_LINGER=0`，避免 TIME_WAIT | 「Connection reset by peer」；**仅 Linux/macOS 可靠，Windows 上可能挂起而非重置** |

> **实战建议**：在 cb-common 的 HTTP 客户端封装（如统一的 RestClient/Feign 配置、重试、熔断、超时）测试中，用 `withFixedDelay` 验证读超时、用 `Fault` 验证异常兜底与重试次数、用 Scenario 验证「第一次失败第二次成功」的重试链路。

### 5.4 响应模板：让响应随请求动态变化

固定 Stub 只能返回死数据。开启 **Handlebars 响应模板**后，可以把请求的路径变量、查询参数、请求头、请求体、Cookie 等渲染进响应，实现「回显请求」「生成随机 ID」「按入参返回不同数据」。

```mermaid
flowchart LR
    REQ[" incoming request"] --> MODEL["请求模型 request<br/>path/query/headers/body/cookies/parts"]
    MODEL --> TPL["Handlebars 模板<br/>body / headers / proxyUrl"]
    HELPERS["内置 helper<br/>jsonPath/xPath/randomValue/pickRandom/assign..."] --> TPL
    TPL --> OUT["动态响应"]
    TPL -.->|"编译后缓存"| CACHE["模板缓存（默认上限 1000，3.7+）"]
```

#### 5.4.1 开启方式

- **局部开启（默认）**：在响应上声明转换器 `response-template`：

```java
wm.stubFor(get(urlPathEqualTo("/templated"))
        .willReturn(aResponse()
                .withBody("path segments: {{request.pathSegments.[0]}}, "
                        + "traceId={{request.headers.X-Trace-Id}}")
                .withTransformers("response-template")));
```

```json
{
  "request": { "method": "GET", "urlPath": "/templated" },
  "response": {
    "status": 200,
    "body": "traceId={{request.headers.X-Trace-Id}}",
    "transformers": ["response-template"]
  }
}
```

- **全局开启**：`wireMockConfig().globalTemplating(true)`（独立 JAR 用 `--global-response-templating`），所有 Stub 无需逐个声明；也可用 `templatingEnabled(false)` 完全关闭。

#### 5.4.2 常用请求模型变量

| 模板表达式 | 含义 |
| --- | --- |
| `{{request.url}}` / `{{request.path}}` | 完整 URL（含 query）/ 路径 |
| `{{request.pathSegments.[0]}}` | 路径段（0 起）；路径模板匹配时可用 `{{request.path.contactId}}` 按名取变量 |
| `{{request.query.search}}` / `{{request.query.search.[0]}}` | 查询参数首值 / 第 n 个值 |
| `{{request.method}}` / `{{request.scheme}}` / `{{request.host}}` / `{{request.port}}` | 请求方法与地址信息 |
| `{{request.headers.X-Trace-Id}}` | 请求头首值（特殊字符用 `{{request.headers.[$?blah]}}` 或 `lookup`） |
| `{{request.cookies.JSESSIONID}}` | Cookie |
| `{{request.body}}` / `{{request.bodyAsBase64}}` | 请求体文本 / Base64（3.8+） |
| `{{request.parts.xxx.body}}` | multipart 各 part（3.8+） |
| `{{request.id}}` | 本次请求唯一 ID（3.7+） |

#### 5.4.3 常用 Helper

```handlebars
{{! 1. 从 JSON 请求体取值并回显 }}
{{jsonPath request.body '$.orderId'}}

{{! 2. 从 XML 取值 }}
{{xPath request.body '/outer/inner/text()'}}

{{! 3. 随机值：UUID / 字母数字 / 数字 / 十六进制 }}
{{randomValue type='UUID'}}
{{randomValue length=12 type='ALPHANUMERIC' uppercase=true}}
{{randomValue length=6 type='NUMERIC'}}

{{! 4. 从列表随机挑选 }}
{{pickRandom 'ALIPAY' 'WECHAT' 'CARD'}}
{{pickRandom (jsonPath request.body '$.names') count=3}}

{{! 5. 随机整数/小数（可带范围） }}
{{randomInt lower=1 upper=100}}
{{randomDecimal lower=-10.1 upper=-0.9}}

{{! 6. 变量赋值与条件 }}
{{#assign 'tid'}}{{request.headers.X-Trace-Id}}{{/assign}}
trace={{tid}}

{{! 7. 解析/序列化 JSON（3.10+） }}
{{#parseJson 'obj'}}{"a":1}{{/parseJson}}
{{toJson (array 1 2 3)}}

{{! 8. 环境变量/系统属性（默认仅允许 wiremock.* 前缀，可用 --permitted-system-keys 放开） }}
{{systemValue key='wiremock.env' type='PROPERTY'}}
```

> 假数据（姓名、地址、邮编等）由独立的 **Faker 扩展** `wiremock-faker-extension` 提供，用法 `{{random 'Name.first_name'}}`，需额外引入扩展。

#### 5.4.4 模板的典型实战：回显 TraceId

这与 cb-common-starter 的 TraceId 透传需求直接相关——让下游 Mock 把收到的 `X-Trace-Id` 原样放回响应头，即可验证「上游生成 → 下游接收 → 响应回传」的全链路：

```java
wm.stubFor(post(urlPathEqualTo("/api/orders"))
        .willReturn(okJson("{\"orderId\":\"O-{{randomValue type='UUID'}}\"}")
                .withHeader("X-Trace-Id", "{{request.headers.X-Trace-Id}}")
                .withTransformers("response-template")));
```

### 5.5 代理与录制回放：把真实服务「录」成 Stub

当你不想手写大量 Stub 时，可以让 WireMock 作为代理转发到真实服务，同时把流量录制为 Stub，之后离线回放。

```mermaid
sequenceDiagram
    autonumber
    participant App as 被测应用/curl
    participant WM as WireMock（代理模式）
    participant Real as 真实第三方服务
    participant Store as mappings 目录
    App->>WM: 请求 http://localhost:8080/xxx
    WM->>Real: 转发到 targetBaseUrl
    Real-->>WM: 真实响应
    WM-->>App: 原样返回
    WM->>Store: 停止录制时生成 Stub JSON（含请求匹配+响应）
    Note over WM,Store: 之后断开真实服务，WireMock 直接回放录制结果
```

#### 5.5.1 方式一：录制（Recording，先开录再发流量）

**独立 JAR 命令行**（最省事）：

```bash
java -jar wiremock-standalone-3.13.3.jar \
  --proxy-all="http://api.real-example.com" \
  --record-mappings \
  --root-dir ./wm-record
# 然后把应用的下游地址指向 http://localhost:8080，发起若干请求，Ctrl+C 停止
# 录制结果写入 ./wm-record/mappings/*.json
```

**Admin API / Java DSL**：

```java
// 开始录制
WireMock.startRecording("http://api.real-example.com/");
// ... 发起请求 ...
List<StubMapping> recorded = WireMock.stopRecording();   // 停止时才落盘生成 Stub
```

```bash
curl -X POST http://localhost:8080/__admin/recordings/start \
  -H "Content-Type: application/json" \
  -d '{"targetBaseUrl":"http://api.real-example.com/"}'
# ... 发请求 ...
curl -X POST http://localhost:8080/__admin/recordings/stop
```

独立运行时还提供可视化录制台：浏览器打开 `http://localhost:8080/__admin/recorder`，填入目标 URL 点 Record，再通过 WireMock 发请求，点 Stop 即可。

#### 5.5.2 方式二：快照（Snapshot，事后把已收到的请求转成 Stub）

先配置一个全量代理 Stub，让流量经过 WireMock，再对请求日志做快照：

```java
stubFor(proxyAllTo("http://api.real-example.com/").atPriority(1));
// ... 发请求 ...
List<StubMapping> mappings = WireMock.snapshotRecord();
```

```bash
curl -X POST http://localhost:8080/__admin/mappings \
  -d '{"priority":1,"request":{"method":"ANY"},"response":{"proxyBaseUrl":"http://api.real-example.com/"}}'
curl -X POST http://localhost:8080/__admin/recordings/snapshot -d '{}'
```

#### 5.5.3 录制定制（recordSpec）

```java
startRecording(recordSpec()
        .forTarget("http://api.real-example.com/")
        .onlyRequestsMatching(getRequestedFor(urlPathMatching("/api/.*"))) // 只录 /api
        .captureHeader("Accept")          // 记录特定请求头作为匹配条件
        .captureAllHeaders()              // 或记录全部头
        .excludeHeaders("Host", "Content-Length", "Connection")
        .extractTextBodiesOver(2048)      // 超过 2KB 的文本体写入 __files
        .extractBinaryBodiesOver(10240)   // 超过 10KB 的二进制体写入文件
        .makeStubsPersistent(false)       // 是否持久化到磁盘
        .ignoreRepeatRequests()           // 忽略重复请求
        .matchRequestBodyWithEqualToJson(false, true)); // JSON 体匹配策略
```

关键行为：

- **请求体匹配策略**：默认按 Content-Type 自动选择——JSON 用 `equalToJson`（忽略数组顺序与多余字段）、XML 用 `equalToXml`、其他用 `equalTo`；
- **重复请求**：`repeatsAsScenarios=true`（默认）时，相同请求的不同响应会被组织成 Scenario，回放时按录制顺序依次返回，超出后持续返回最后一个；
- **录制产物**：停止录制时才生成 Stub；生成后立即可以回放，无需额外动作。

> **使用纪律**：录制得到的 Stub 往往包含真实数据（手机号、订单、Token），提交到 Git 前必须脱敏；并建议用 `findUnmatchedStubs()`（3.13.0+）清理从未命中的冗余 Stub。

### 5.6 扩展机制：需要更灵活行为时

WireMock 提供一组扩展点接口（均继承 `Extension`，3.6+ 带 `start()/stop()` 生命周期）：

```mermaid
flowchart TB
    EXT["WireMock 扩展点"] --> E1["请求处理类"]
    EXT --> E2["响应处理类"]
    EXT --> E3["匹配类"]
    EXT --> E4["模板类"]
    EXT --> E5["管理与监听类"]
    E1 --> E1a["RequestFilterV2 / AdminRequestFilterV2 / StubRequestFilterV2"]
    E2 --> E2a["ResponseDefinitionTransformerV2（改响应定义）"]
    E2 --> E2b["ResponseTransformerV2（改最终响应）"]
    E3 --> E3a["RequestMatcherExtension（自定义匹配逻辑）"]
    E4 --> E4a["TemplateHelperProviderExtension（自定义 Handlebars helper）"]
    E4 --> E4b["TemplateModelDataProviderExtension（注入模板数据）"]
    E5 --> E5a["AdminApiExtension（新增 Admin 接口）"]
    E5 --> E5b["ServeEventListener（请求生命周期事件）"]
    E5 --> E5c["StubLifecycleListener / GlobalSettingsListener"]
    E5 --> E5d["MappingsLoaderExtension（自定义 Stub 来源）"]
```

#### 5.6.1 注册方式

```java
// 方式一：编程式（类名 / Class / 实例）
new WireMockServer(wireMockConfig()
        .extensions("com.mycorp.HeaderMangler", "com.mycorp.BodyTransformer")
        .extensions(HeaderMangler.class, BodyTransformer.class)
        .extensions(new HeaderMangler()));

// 方式二：ServiceLoader 自动发现（把实现类放进 META-INF/services）
// 独立 JAR：--extensions com.mycorp.MyExt
// Docker：把扩展 JAR 挂载到 /var/wiremock/extensions 并加 --extensions
```

#### 5.6.2 自定义请求匹配器骨架（3.13.3 真实签名）

> **版本注意（已对照 3.13.3 源码核实）**：`RequestMatcherExtension` 位于 `com.github.tomakehurst.wiremock.matching` 包，是一个 **abstract class（用 `extends`，不是 `implements`）**；`match(...)` 返回的是 `MatchResult`（`com.github.tomakehurst.wiremock.matching.MatchResult`），**不是**旧版 2.x 的 `RequestMatchResult`（该类在 3.13.3 已不存在）。

```java
package com.cb.common.test.wiremock;

import com.github.tomakehurst.wiremock.extension.Parameters;
import com.github.tomakehurst.wiremock.http.Request;
import com.github.tomakehurst.wiremock.matching.MatchResult;
import com.github.tomakehurst.wiremock.matching.RequestMatcherExtension;

public class HeaderTraceMatcher extends RequestMatcherExtension {

    @Override
    public MatchResult match(Request request, Parameters parameters) {
        String traceId = request.getHeader("X-Trace-Id");
        boolean ok = traceId != null && traceId.startsWith("cb-");
        // 精确匹配 / 不匹配；也可写 MatchResult.of(ok)
        return ok ? MatchResult.exactMatch() : MatchResult.noMatch();
    }

    @Override
    public String getName() {
        return "cb-trace"; // 注册后在 Stub 中引用的名字
    }
}
```

**注册与使用**（以下 DSL 已用 wiremock 3.13.3 编译并跑通端到端测试）：

```java
import com.github.tomakehurst.wiremock.extension.Parameters;
import com.github.tomakehurst.wiremock.matching.MatchResult;
import com.github.tomakehurst.wiremock.matching.ValueMatcher;
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

// 1) 注册扩展（编程式）
WireMockExtension wm = WireMockExtension.newInstance()
        .options(wireMockConfig().dynamicPort().extensions(new HeaderTraceMatcher()))
        .build();

// 2a) 命名扩展 + 标准匹配器组合：andMatching(匹配器名, 参数)
//     Parameters 可传参，如 Parameters.one("prefix", "cb-")，扩展内用 parameters.getString("prefix") 读取
stubFor(get(urlEqualTo("/api/order"))
        .andMatching("cb-trace", Parameters.empty())
        .willReturn(ok()));

// 2b) 内联匹配器（无需命名注册；ValueMatcher<Request> 的 match 返回 MatchResult）
stubFor(get(urlEqualTo("/api/order"))
        .andMatching((ValueMatcher<Request>) request ->
                request.getHeader("X-Trace-Id") != null
                        ? MatchResult.exactMatch() : MatchResult.noMatch())
        .willReturn(ok()));

// 2c) 也可不用 get(...) 前缀，直接以自定义匹配器作为请求模式入口
stubFor(requestMatching(request ->
                MatchResult.of(request.getHeader("X-Trace-Id") != null))
        .willReturn(ok()));
```

> **易混点**：`requestMadeFor(...)` 返回的是 `RequestPatternBuilder`，用于 `verify(...)` 验证或作为 `requestMatching(...)` 的参数，**不能**传给 `andMatching(...)`；`andMatching(...)` 接受 `ValueMatcher`、`String`（命名扩展）或 `CustomMatcherDefinition`。

```json
// 2d) Stub JSON 中按名字引用（customMatcher）
{
  "request": {
    "method": "GET",
    "url": "/api/order",
    "customMatcher": { "name": "cb-trace", "parameters": {} }
  },
  "response": { "status": 200, "body": "ok" }
}
```

> 内联 `ValueMatcher` 也可直接用 `andMatching(...)`（`BasicMappingBuilder` 提供）；命名扩展适合复用、传参和在 JSON 中声明。

#### 5.6.3 自定义响应转换器骨架（3.13.3 真实签名）

> **版本注意**：`ResponseDefinitionTransformerV2` 是接口，3.13.3 中只有**一个方法** `ResponseDefinition transform(ServeEvent serveEvent)`（旧版 V1 的四参数 `transform(Request, ResponseDefinition, FileSource, Parameters)` 已废弃）。从 `serveEvent.getRequest()` / `serveEvent.getResponseDefinition()` 取上下文，推荐用 `ResponseDefinitionBuilder.like(...)` 复制后修改再返回。

```java
package com.cb.common.test.wiremock;

import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.extension.ResponseDefinitionTransformerV2;
import com.github.tomakehurst.wiremock.http.ResponseDefinition;
import com.github.tomakehurst.wiremock.stubbing.ServeEvent;

public class AddTraceHeaderTransformer implements ResponseDefinitionTransformerV2 {

    @Override
    public ResponseDefinition transform(ServeEvent serveEvent) {
        ResponseDefinition response = serveEvent.getResponseDefinition();
        // 复制原响应定义，追加/覆盖响应头后返回
        return ResponseDefinitionBuilder.like(response)
                .withHeader("X-Mock-By", "wiremock")
                .build();
    }

    @Override
    public String getName() {
        return "add-trace-header";
    }

    // 默认 applyGlobally() 返回 true：对所有响应生效；
    // 若只想对显式声明 withTransformers("add-trace-header") 的 Stub 生效，覆盖为 false。
}
```

**注册与使用**：

```java
// 注册
wireMockConfig().extensions(new AddTraceHeaderTransformer());

// 仅对该 Stub 生效（配合 applyGlobally()=false）
stubFor(get(urlEqualTo("/api/x"))
        .willReturn(okJson("{\"a\":1}")
                .withTransformers("add-trace-header")));
```

> 扩展开发的完整范例可直接参考本地源码 `02-参考资料/04-wiremock/wiremock/test-extension/` 模块（含 ServiceLoader 注册文件）；`ResponseTemplateTransformer`（内置模板转换器）是阅读 V2 转换器写法的最佳官方样例。

---

## 第 6 章 Spring Boot 集成与 cb-common 落地

> 本章面向本项目实际技术栈：**JDK 21 + Spring Boot 4.1.3（Spring Framework 7 / Jakarta EE 11）+ Maven**，并结合 cb-common-starter 的 TraceId 透传、日志切面、统一异常、多 Market 适配等需求给出可落地模式。

### 6.1 三条集成路线与选型

```mermaid
flowchart TD
    Q{"是否需要 Spring 容器<br/>@SpringBootTest / 配置注入？"}
    Q -->|否，纯 JUnit 测试| N1["原生 WireMockExtension<br/>零额外依赖，最稳"]
    Q -->|是| Q2{"是否希望注解式多实例、<br/>自动注入 baseUrl？"}
    Q2 -->|是，接受集成模块版本节奏| S1["官方 wiremock-spring-boot:4.4.5<br/>@EnableWireMock + @ConfigureWireMock"]
    Q2 -->|否，追求最少依赖与版本可控| S2["原生 WireMockExtension<br/>+ @DynamicPropertySource"]
    S1 --> NOTE["注意：传递引入 wiremock-jetty12:3.13.3 + Jetty 12.1.16<br/>用 mvn dependency:tree 核对 Jetty 版本收敛"]
    S2 --> NOTE2["主包 wiremock:3.13.3 内置 Jetty 11.0.26<br/>test scope，不影响主应用打包"]
```

| 路线 | 依赖 | 优点 | 注意 |
| --- | --- | --- | --- |
| 原生 JUnit5 扩展 | `org.wiremock:wiremock:3.13.3` | 依赖最少、版本完全可控、与 Spring Boot 版本解耦 | 需自己用 `@DynamicPropertySource` 注入端口 |
| 官方 Spring Boot 集成 | `org.wiremock.integrations:wiremock-spring-boot:4.4.5` | 注解式、多实例、自动注入 `wiremock.server.baseUrl`、`baseUrlProperties` 直接覆盖业务配置 | 独立版本线，传递 Jetty12 实现，需核对依赖冲突 |
| Spring Cloud Contract Stub Runner | `spring-cloud-starter-contract-stub-runner` | 与契约测试/Stub JAR 体系一体，`@AutoConfigureWireMock` | 引入 Spring Cloud 体系，较重；纯 Mock 场景不如前两者直接 |

> **给 cb-common-starter 的建议**：测试基座优先用**路线二（原生扩展 + 动态属性注入）**，它不绑定 Spring Boot 小版本、不会把 Jetty 版本冲突带进主工程；若团队希望注解化、多下游实例管理，再评估路线一。

### 6.2 路线二：原生 WireMockExtension + 动态端口注入（推荐）

这是最不容易踩版本坑的模式：WireMock 以 `test` 作用域启动在随机端口，通过 `@DynamicPropertySource` 把地址注入 Spring 环境，被测的 RestClient/Feign/WebClient 自动指向 Mock。

```java
package com.cb.common.web;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserClientIntegrationTest {

    @RegisterExtension
    static WireMockExtension userService = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    // 关键：把随机端口注入业务配置 cb.market.user.base-url
    @DynamicPropertySource
    static void registerWireMockProps(DynamicPropertyRegistry registry) {
        registry.add("cb.market.user.base-url", userService::baseUrl);
        // 多下游时继续注册：registry.add("cb.market.order.base-url", orderService::baseUrl);
    }

    @Autowired
    private UserClient userClient;   // 被测的 RestClient/Feign 封装

    @Test
    void should_call_user_service_and_propagate_trace_id() {
        // 下游 Mock：回显请求中的 X-Trace-Id 到响应头，验证透传链路
        userService.stubFor(post(urlPathEqualTo("/api/users"))
                .willReturn(okJson("{\"id\":1001,\"name\":\"cb\"}")
                        .withHeader("X-Trace-Id", "{{request.headers.X-Trace-Id}}")
                        .withTransformers("response-template")));

        UserDTO user = userClient.createUser(new CreateUserCmd("cb"));

        assertThat(user.id()).isEqualTo(1001L);

        // 验证应用确实以预期报文调用了下游
        userService.verify(postRequestedFor(urlPathEqualTo("/api/users"))
                .withHeader("X-Trace-Id", matching("cb-trace-.*"))
                .withRequestBody(matchingJsonPath("$.name", equalTo("cb"))));
    }
}
```

**配置侧**（`application-test.yml` 或 `@TestPropertySource`）只保留占位，真实值由动态属性覆盖：

```yaml
cb:
  market:
    user:
      base-url: http://placeholder.invalid   # 会被 @DynamicPropertySource 覆盖
      connect-timeout: 1s
      read-timeout: 3s
```

### 6.3 路线一：官方 wiremock-spring-boot 集成

```xml
<dependency>
    <groupId>org.wiremock.integrations</groupId>
    <artifactId>wiremock-spring-boot</artifactId>
    <version>4.4.5</version>
    <scope>test</scope>
</dependency>
```

单实例：

```java
@SpringBootTest(classes = AppConfiguration.class)
@EnableWireMock
class ExampleTests {

    @Value("${wiremock.server.baseUrl}")
    private String wireMockUrl;

    @Test
    void ping() {
        stubFor(get("/ping").willReturn(ok("pong")));   // 静态 DSL 自动指向 WireMock
        String body = RestClient.create()
                .get().uri(wireMockUrl + "/ping")
                .retrieve().body(String.class);
        assertThat(body).isEqualTo("pong");
    }

    @SpringBootApplication
    static class AppConfiguration {}
}
```

多下游实例 + 直接覆盖业务配置（`baseUrlProperties`，3.x 起支持，省去 `@TestPropertySource`）：

```java
@SpringBootTest
@EnableWireMock({
        @ConfigureWireMock(name = "user-service",
                baseUrlProperties = "cb.market.user.base-url"),
        @ConfigureWireMock(name = "order-service",
                baseUrlProperties = "cb.market.order.base-url")
})
class MultiMarketTest {

    @InjectWireMock("user-service")
    WireMockServer userService;

    @InjectWireMock("order-service")
    WireMockServer orderService;

    @Test
    void two_markets() {
        userService.stubFor(get("/u").willReturn(ok("user")));
        orderService.stubFor(get("/o").willReturn(ok("order")));
        // ...
    }
}
```

> 可用属性：`wiremock.server.baseUrl`、`wiremock.server.port`（单实例）；多实例建议直接用 `@InjectWireMock` 拿到 `WireMockServer` 后调用 `baseUrl()`/`port()`，避免记错属性前缀。

### 6.4 与各类 HTTP 客户端对接

| 客户端 | 对接方式 |
| --- | --- |
| `RestClient`（Spring 6.1+/Boot 4 推荐） | 构建时 `baseUrl` 取 `${cb.market.user.base-url}`，测试由动态属性注入 |
| `RestTemplate` | 同上，`rootUri` 指向 WireMock |
| `WebClient` | `baseUrl` 指向 WireMock，可配合 `WireMockExtension` 测试响应式链路 |
| OpenFeign | `@FeignClient(name="user", url="${cb.market.user.base-url}")`，测试属性替换为 Mock 地址 |
| Apache HttpClient / OkHttp | 直接把目标 host:port 指向 `wm.baseUrl()` |

> 若被测客户端在启动时就缓存了 baseUrl（如 Feign 客户端 Bean 初始化），务必保证 `@DynamicPropertySource` 在 Spring 上下文刷新前生效（它是静态方法，早于 Bean 创建），不要在 `@BeforeEach` 才设置系统属性。

### 6.5 结合 cb-common-starter 的实战场景

```mermaid
flowchart TB
    subgraph 测试体系["cb-common 测试体系中 WireMock 的位置"]
        U["单元测试<br/>Mockito 模拟内部 Bean"]
        S["切片测试 @WebMvcTest<br/>MockMvc + Mockito"]
        I["集成测试 @SpringBootTest<br/>WireMock 模拟外部 HTTP 下游 ★"]
        C["契约/端到端<br/>Testcontainers / 真实环境"]
    end
    I --> WM["WireMockExtension / wiremock-spring-boot"]
    WM --> M1["用户/订单/支付等下游 Stub"]
    WM --> M2["延迟 / 故障 / 有状态场景"]
    I --> T1["验证 TraceId 透传"]
    I --> T2["验证日志切面（Controller/WebSocket/Service）"]
    I --> T3["验证统一响应与异常处理"]
    I --> T4["验证多 Market 路由与配置"]
```

#### 6.5.1 TraceId 透传与日志切面验证（对应需求截图第 4 点）

cb-common 的 logging aspect 覆盖 HTTP Controller、WebSocket、Service 三层，logger 带 trace id。可用 WireMock 做**端到端透传断言**：

1. 入口请求带 `X-Trace-Id: cb-trace-xxx`（或由过滤器生成）；
2. 下游 Stub 用模板把收到的 `X-Trace-Id` 回显到响应头/体；
3. 断言应用发出的下游请求头含同一 traceId（`verify(...withHeader("X-Trace-Id", equalTo(...)))`）；
4. 断言响应回传链路不丢 traceId；
5. 日志内容可用 Logback `ListAppender` 或 LogCaptor 捕获，断言三层切面日志都带同一 traceId 与耗时。

#### 6.5.2 统一响应 / 异常 / 重试 / 熔断

| 测试目标 | WireMock 配置 |
| --- | --- |
| 下游 4xx 业务错误 | `withStatus(400/404/409)` + JSON 错误体 |
| 下游 5xx 服务端错误 | `withStatus(500)`，配合 Scenario 实现「前两次 500、第三次 200」验证重试 |
| 读超时 | `withFixedDelay(5000)`，客户端 read-timeout 设 1s，断言超时异常与降级 |
| 连接重置 | `withFault(Fault.CONNECTION_RESET_BY_PEER)`（Linux 环境更可靠） |
| 慢响应/流式 | `withChunkedDribbleDelay(...)` |
| 限流 | `withStatus(429).withHeader("Retry-After","1")` |

#### 6.5.3 多 Market 适配

为每个 Market（如港/日/美）注册独立 `WireMockExtension` 实例或用 `@ConfigureWireMock(name=...)`，分别挂载 `mappings/market-{hk,jp,us}/` 目录，通过 `@DynamicPropertySource` 注入各自 base-url，验证：

- 不同 Market 的下游地址、语言、币种、错误码映射；
- Market 上下文（如 `X-Market` 头）是否正确透传；
- 配置缺失时的默认 Market 与降级行为。

#### 6.5.4 是否把 WireMock 测试基座沉淀进 cb-common-starter

建议**不要**把 WireMock 放进生产 starter 的主依赖，而是二选一：

1. **独立测试支持模块**（推荐）：新建 `cb-common-test`（或 `cb-common-starter-test`），`test`/`provided` 作用域依赖 WireMock，封装：
   - `CbWireMockExtension`：统一动态端口、统一根目录、默认开启未匹配即失败；
   - 常用 Stub 工厂：`traceIdEcho()`、`okJson()`、`serverError()`、`timeout()`、`resetThenSuccess()`；
   - 测试基类 `AbstractCbIntegrationTest` 与统一 `mappings/` 目录约定；
2. **仅提供文档与示例**：在 `cb-common-demo` 中放一套可运行的 WireMock 集成测试作为模板，各业务项目复制。

> 这样生产包保持轻量，测试能力按需引入，符合 starter「自动配置 + 可选依赖」的设计原则。

### 6.6 Stub 与测试数据管理规范

1. **目录约定**：`src/test/resources/wiremock/mappings/{下游服务}/` 与 `__files/{下游服务}/`，按服务与场景分文件，避免一个巨型 JSON。
2. **命名规范**：`{下游}-{场景}.json`，如 `user-success.json`、`payment-timeout.json`、`order-retry-then-success.json`。
3. **端口**：一律动态端口（`dynamicPort()`），禁止硬编码 8080，避免并行测试与本地端口占用冲突。
4. **隔离**：依赖扩展默认「每个测试方法前 reset」，不要在 `@BeforeAll` 注册全局 Stub 后跨方法复用；需要共享的只读 Stub 放 `mappings/` 文件。
5. **匹配粒度**：优先 `urlPath` + 必要的关键头/体匹配；不要对易变字段（时间戳、随机 ID）做精确匹配，必要时用 JSONPath/占位符。
6. **数据脱敏**：录制的真实流量提交前必须脱敏（手机号、证件、Token、订单金额）。
7. **CI 友好**：WireMock 随测试进程启动，无需额外服务；只有跨语言/联调场景才用 Docker 独立实例。
8. **作用域**：WireMock 依赖始终 `test` scope，严禁打进生产 fat jar。
9. **版本固定**：在父 POM `dependencyManagement` 统一锁定 `wiremock` 版本（如 3.13.3），避免各模块漂移。

---

## 第 7 章 最佳实践、常见坑与排查

### 7.1 最佳实践清单

**测试设计**

1. **优先动态端口**：`wireMockConfig().dynamicPort()`，避免硬编码 8080 导致并行测试/本地端口冲突。
2. **一个测试方法一个干净环境**：依赖 JUnit 扩展默认的「方法前 reset」，不要在静态块/`@BeforeAll` 注册跨方法共享的可变 Stub；共享只读规则放 `mappings/` 文件。
3. **匹配条件抓关键**：URL 用 `urlPathEqualTo`（忽略 query 顺序），请求体优先 `equalToJson(ignoreArrayOrder=true, ignoreExtraElements=true)` 或 JSONPath，避免对时间戳、随机 ID 等易变字段精确匹配。
4. **具体规则优先级高、兜底规则优先级低**：显式设置 `priority`，不要依赖注册顺序。
5. **断言响应 + 验证调用双管齐下**：不仅断言返回值，还用 `verify(...)` 验证「应用确实以预期报文调用了下游」，防止测试假绿。
6. **善用 Scenario 表达多步流程**：创建→查询、首次失败→重试成功等有状态链路，不要用多个独立 Stub 硬凑。
7. **故障注入要贴近真实**：超时用固定/随机延迟，连接问题用 Fault，慢响应流式用 chunked dribble；并据此验证客户端超时、重试、熔断、降级配置。

**工程规范**

8. **依赖固定版本 + test scope**：父 POM `dependencyManagement` 锁 `3.13.3`，严禁打进生产包。
9. **Stub 纳入 Git 管理**：团队共享的规则用 `mappings/*.json` 而非只写在 Java 里，便于 Code Review、跨语言复用与独立部署。
10. **录制数据必须脱敏**：真实流量中的手机号、证件、Token、金额提交前清洗。
11. **CI 中随测试启动**：内嵌模式无需额外服务；跨语言/联调才用 Docker 独立实例。
12. **统一测试基座**：在 cb-common 中以独立 `cb-common-test` 模块封装扩展工厂、TraceId 回显 Stub、故障工厂与测试基类（见 6.5.4）。
13. **独立部署加防护**：Admin API 开 Basic Auth、用 `--allow-proxy-targets/--deny-proxy-targets` 限制代理目标、不暴露公网。

### 7.2 常见坑与排查决策图

```mermaid
flowchart TD
    P["测试失败 / 请求异常"] --> Q1{"WireMock 收到请求了吗？<br/>查 GET /__admin/requests 或控制台日志"}
    Q1 -->|没收到| A1["检查 base-url/端口/代理/防火墙；<br/>确认客户端指向 wm.baseUrl()；<br/>确认 @DynamicPropertySource 早于 Bean 初始化"]
    Q1 -->|收到但返回 404| Q2{"存在匹配 Stub 吗？"}
    Q2 -->|完全没匹配| A2["用 findNearMissesForAllUnmatched() 看近似差异：<br/>URL 大小写/尾斜杠、query 顺序、Header、JSON 顺序与多余字段"]
    Q2 -->|有 Stub 但未选中| A3["检查 priority 顺序、场景 requiredScenarioState、<br/>匹配器是否过严（数组顺序/多余字段/正则转义）"]
    Q1 -->|命中但响应不对| Q3{"问题类型？"}
    Q3 -->|模板未渲染| A4["确认响应声明 transformers=[response-template]<br/>或开启 globalTemplating；检查 Handlebars 语法与变量名"]
    Q3 -->|超时/连接异常| A5["检查 fixedDelay/Fault 与客户端超时；<br/>Windows 下 CONNECTION_RESET 可能挂起，改用 MALFORMED_RESPONSE_CHUNK 或在 Linux CI 验证"]
    Q3 -->|中文乱码| A6["统一 UTF-8：响应 Content-Type 带 charset、body 文件 UTF-8、JVM file.encoding=UTF-8"]
    Q3 -->|端口/依赖冲突| A7["mvn dependency:tree 查 Jetty 版本；<br/>Spring Boot 4 项目优先用主包 3.13.3 或 wiremock-jetty12"]
```

#### 高频坑速查表

| # | 现象 | 原因 | 解决 |
| --- | --- | --- | --- |
| 1 | 端口被占用 / 并行测试失败 | 硬编码 8080 | `dynamicPort()`，用 `wm.port()`/`wm.baseUrl()` |
| 2 | 静态 DSL 配置到了错误实例 | 多个 `WireMockExtension` 时静态门面指向默认实例 | 用实例方法 `wm.stubFor(...)`，或对目标实例 `.configureStaticDsl(true)` |
| 3 | 测试间 Stub/状态串扰 | 未 reset 或静态共享 | 依赖扩展方法前自动 reset；场景用 `resetAllScenarios()` |
| 4 | JSON 体明明一样却不匹配 | 数组顺序/多余字段/类型差异 | `equalToJson(json, true, true)` 或 JSONPath；用 Near Miss 定位 |
| 5 | 路径匹配不上 | 尾斜杠、大小写、query 顺序 | 用 `urlPathEqualTo`；`urlPathMatching` 注意正则与转义 |
| 6 | 模板原样输出 `{{...}}` | 未启用模板转换器 | 加 `withTransformers("response-template")` 或全局开启 |
| 7 | 响应中文乱码 | 编码不一致 | 统一 UTF-8，`Content-Type: application/json; charset=utf-8` |
| 8 | Windows 上连接重置测试挂起 | `CONNECTION_RESET_BY_PEER` 在 Windows 不可靠 | 改用 `MALFORMED_RESPONSE_CHUNK`，或在 Linux CI 跑 |
| 9 | 动态端口没生效 | 属性设置太晚（Bean 已初始化） | 用静态 `@DynamicPropertySource`，不要在 `@BeforeEach` 设系统属性 |
| 10 | 拉到 4.0.0-beta | 版本未固定，metadata release 指向 beta | 显式写 `3.13.3` |
| 11 | 编译找不到类 | 导错包名 | 导入 `com.github.tomakehurst.wiremock.*`（不是 `org.wiremock`） |
| 12 | 独立服务被任意改写 | Admin API 裸奔 | `--admin-api-basic-auth`、内网/本地绑定、`--bind-address 127.0.0.1` |
| 13 | 录制 Stub 含敏感数据 | 直接提交录制结果 | 提交前脱敏，或用 recordSpec 过滤/转换 |
| 14 | 压测时内存上涨 | Journal 无限记录 | `--no-request-journal`、`--max-request-journal-entries`、`--disable-request-logging` |
| 15 | Spring Boot 4 下 Jetty 冲突 | 主包内置 Jetty11 与 Boot4 的 Jetty12 共存 | test scope 隔离；或用 `wiremock-jetty12:3.13.3`；`dependency:tree` 核对 |
| 16 | 4.x 升级编译失败 | 模块拆分、Java17、Jetty12、API 调整 | 先在 3.13.3 稳定线落地，4.x 待 GA 后按迁移指南升级 |

### 7.3 性能与压测场景

当 WireMock 用于**性能测试/压测**（模拟下游延迟与吞吐）时，默认配置偏「可观测」，需要调整：

| 参数/配置 | 作用 |
| --- | --- |
| `--no-request-journal` | 关闭请求日志，避免长时间运行堆内存增长（注意：关闭后不能录制） |
| `--max-request-journal-entries N` | 限制日志条数，超出丢弃最旧 |
| `--disable-request-logging` | 关闭请求/响应通知，省内存与 CPU |
| `--async-response-enabled` + `--async-response-threads N` | 异步响应，延迟场景下大幅提升容器线程利用率（推荐开启） |
| `--container-threads N` | Jetty 请求线程数（默认 10），高并发可调大 |
| `--max-http-client-connections N` | 代理模式下 HttpClient 连接上限（默认 1000） |
| `--logged-response-body-size-limit N` | 限制日志中响应体大小，防止大响应 OOM |
| `--max-template-cache-entries N` | 模板编译缓存上限（3.7+ 默认 1000） |
| `--disable-gzip` | 关闭压缩，减少 CPU（按需） |

> 注意：WireMock 是**测试替身**，其吞吐不代表真实下游性能；压测时它的作用是「稳定地制造可控延迟/错误」，被测系统的性能结论应基于该可控条件下的表现。

### 7.4 安全注意事项

- **Admin API 鉴权**：`--admin-api-basic-auth user:pass`，所有 `/__admin/**` 调用需带 `Authorization: Basic ...`；
- **Admin API 强制 HTTPS**：`--admin-api-require-https`；
- **代理目标白名单**：`--allow-proxy-targets`（IP/网段/主机名通配）与 `--deny-proxy-targets`，防止 WireMock 被当作 SSRF 代理访问内网元数据服务（如 `169.254.169.254`）；
- **绑定地址**：本地开发用 `--bind-address 127.0.0.1`，不要默认监听所有网卡；
- **容器安全**：官方镜像以非 root 用户运行；不要把含 Admin 凭证的镜像推到公共仓库；
- **数据安全**：录制与 Stub 中不要留存真实生产数据。

---

## 第 8 章 学习路径、源码导览与练习清单

### 8.1 两周学习计划（每天 1–2 小时）

```mermaid
gantt
    title WireMock 两周学习计划（可按实际节奏拉伸）
    dateFormat YYYY-MM-DD
    axisFormat %m-%d
    section 基础认知
    认知/选型/版本核对            :a1, 2026-12-18, 1d
    Hello World（JUnit5/JAR/Docker）:a2, after a1, 2d
    section 核心能力
    Stub 与请求匹配器             :b1, after a2, 2d
    验证 Verify 与 Journal        :b2, after b1, 1d
    场景 Scenario 与故障注入       :b3, after b2, 2d
    section 进阶能力
    响应模板与代理录制             :c1, after b3, 2d
    扩展机制与源码阅读             :c2, after c1, 1d
    section 工程落地
    Spring Boot 集成与配置注入     :d1, after c2, 2d
    cb-common 实战与团队规范       :d2, after d1, 2d
```

### 8.2 官方与社区资源

| 资源 | 链接 | 用途 |
| --- | --- | --- |
| 官方文档 | <https://wiremock.org/docs/> | 最权威，本文主要依据 |
| 官方 GitHub | <https://github.com/wiremock/wiremock> | 源码、Issue、Release Notes |
| 官方示例测试 | 仓库 `src/test/java/com/github/tomakehurst/wiremock`（4.x 为 `wiremock-core/src/test/...`） | 最全的用法范例 |
| Maven Central | <https://central.sonatype.com/artifact/org.wiremock/wiremock> | 版本与坐标 |
| Docker Hub | <https://hub.docker.com/r/wiremock/wiremock> | 官方镜像与标签 |
| Spring Boot 集成 | <https://wiremock.org/docs/spring-boot/> | `wiremock-spring-boot` 注解用法 |
| 社区 Slack | <https://slack.wiremock.org/> | 提问与交流 |
| WireMock Cloud | <https://www.wiremock.io/> | 商业版（OpenAPI 校验、动态状态、团队协作），OSS 已覆盖大部分需求 |

### 8.3 本地源码导览（`02-参考资料/04-wiremock/wiremock`）

本地克隆是官方 `master`（4.x 开发线，多模块 Gradle 工程），用于离线阅读架构与实现；稳定用法以 3.13.3 文档为准。

```mermaid
flowchart TB
    subgraph 入口层
        SA["wiremock-standalone<br/>命令行入口 / 可执行 JAR"]
        J4["wiremock-junit4<br/>WireMockRule"]
        J5["wiremock-junit5<br/>WireMockExtension / @WireMockTest"]
    end
    subgraph 服务器适配层
        J11["wiremock-jetty<br/>Jetty 11（3.13 默认）"]
        J12["wiremock-jetty12<br/>Jetty 12（可选，Boot4 方向）"]
        HC["wiremock-httpclient-apache5<br/>Apache5 客户端"]
    end
    subgraph 核心层 wiremock-core
        C1["core：WireMockServer / Options 装配"]
        C2["stubbing：StubMapping / ResponseDefinition / Scenario"]
        C3["matching：请求匹配器"]
        C4["verification：ServeEvent / LoggedRequest / Verify"]
        C5["proxy + recording：代理与录制"]
        C6["extension：扩展点接口"]
        C7["admin：/__admin/** REST API"]
        C8["store：Stub / 日志 / 场景存储"]
    end
    SA --> J11
    J4 --> C1
    J5 --> C1
    J11 --> C1
    J12 --> C1
    C1 --> C2
    C1 --> C3
    C1 --> C4
    C1 --> C5
    C1 --> C6
    C1 --> C7
    C1 --> C8
```

**建议阅读顺序**（由浅入深）：

1. `wiremock-core/src/main/java/com/github/tomakehurst/wiremock/core/WireMockServer.java`：服务器生命周期与门面方法；
2. `stubbing/StubMapping.java`、`stubbing/ResponseDefinition.java`：一条 Stub 的数据结构；
3. `matching/`：`RequestPattern` 与各类 `ValueMatcher`（理解匹配引擎）；
4. `verification/`：`ServeEvent`、`LoggedRequest`、`RequestJournal`（理解验证）；
5. `proxy/` 与 `recording/`：代理转发与录制生成；
6. `extension/`：所有扩展点接口；
7. `admin/`：Admin API 路由（对照附录 A）；
8. `test-extension/`：自定义扩展 + ServiceLoader 注册的完整范例。

> 4.x 与 3.x 的主要结构差异：核心从外部依赖中拆分（`wiremock-core` 与 `wiremock-jetty`/`wiremock-jetty12`/`wiremock-junit5` 等分离），因此在 4.x 源码里看到的模块边界更清晰，适合理解架构；但 API 用法在 3.13.3 上基本一致。

### 8.4 十个动手练习（由易到难）

1. **Hello World**：用 JUnit5 `WireMockExtension` 写 `GET /hello` 返回 JSON，断言状态码与体，并 `verify` 一次。
2. **路径变量**：用 `urlPathTemplate("/users/{id}")` + `withPathParam` 模拟 `/users/1001`，响应中用模板回显 `id`。
3. **JSON 体匹配**：对 `POST /orders` 用 `equalToJson(..., true, true)` 与 `matchingJsonPath` 分别写两条匹配规则，体会差异。
4. **调用次数验证**：连续调用 3 次，用 `verify(3, ...)` 与 `verify(moreThan(2), ...)` 断言；再故意多调一次观察失败信息。
5. **有状态场景**：实现「GET 列表 → POST 新增 → GET 列表包含新数据」的 Todo Scenario。
6. **超时与重试**：用 `withFixedDelay(3000)` 配合客户端 1s 超时，再用 Scenario 实现「前两次 500、第三次 200」验证重试逻辑。
7. **TraceId 回显**：用 `response-template` 把请求头 `X-Trace-Id` 回显到响应头，写测试验证透传。
8. **独立 JAR + 文件 Stub**：启动 standalone，用 curl 注册 Stub，再用 `saveAllMappings` 导出到 `mappings/`，重启验证文件加载。
9. **录制回放**：用 `--proxy-all` + `--record-mappings` 录制公开示例 `http://examples.wiremockapi.cloud` 的若干请求，停止后断网回放。
10. **Spring Boot 集成**：在一个 `@SpringBootTest` 中用 `@DynamicPropertySource` 注入随机端口，模拟一个下游并验证「调用 + TraceId 透传 + 异常处理」，最后把可复用的 Stub 工厂沉淀到 `cb-common-test` 模块。

---

## 附录 A 常用 Admin REST API 速查

> 基础地址：`http://<host>:<port>/__admin`；独立部署建议加 Basic Auth。

| 目的 | 方法 | 路径 |
| --- | --- | --- |
| 注册 Stub | POST | `/mappings` |
| 批量导入 Stub | POST | `/mappings/import` |
| 列出全部 Stub | GET | `/mappings?limit=&offset=` |
| 获取单个 Stub | GET | `/mappings/{id}` |
| 修改 Stub | PUT | `/mappings/{id}` |
| 删除单个 Stub | DELETE | `/mappings/{id}` |
| 删除全部 Stub（保留日志） | DELETE | `/mappings` |
| 重置为文件默认 Stub | POST | `/mappings/reset` |
| 保存当前 Stub 到 mappings 目录 | POST | `/mappings/save` |
| 未被命中的 Stub | GET/DELETE | `/mappings/unmatched` |
| 重置全部（Stub + 日志） | POST | `/reset` |
| 统计匹配请求数 | POST | `/requests/count` |
| 查询请求日志 | GET | `/requests?since=&limit=&unmatched=` |
| 按条件查找请求 | POST | `/requests/find` |
| 未匹配请求 | GET | `/requests/unmatched` |
| 未匹配请求的近似 Stub | GET | `/requests/unmatched/near-misses` |
| 清空请求日志 | DELETE | `/requests` |
| 按条件删除日志事件 | POST | `/requests/remove` |
| 查看场景状态 | GET | `/scenarios` |
| 重置全部场景 | POST | `/scenarios/reset` |
| 重置/设置单个场景 | PUT | `/scenarios/{name}/state` |
| 开始录制 | POST | `/recordings/start` |
| 停止录制 | POST | `/recordings/stop` |
| 快照录制 | POST | `/recordings/snapshot` |
| 录制台 UI | GET | `/recorder`（浏览器打开） |
| 查看/修改全局设置 | GET/POST | `/settings` |
| 关闭服务器 | POST | `/shutdown` |

---

## 附录 B 常用 Java DSL 速查

```java
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

// ---------- 服务器 ----------
WireMockExtension wm = WireMockExtension.newInstance()
        .options(wireMockConfig().dynamicPort().dynamicHttpsPort())
        .build();
// 或编程式：WireMockServer server = new WireMockServer(wireMockConfig().port(8080));

// ---------- 注册 Stub ----------
stubFor(get(urlPathEqualTo("/api/x")).willReturn(ok()));
stubFor(post(urlPathMatching("/api/.*"))
        .withHeader("Content-Type", containing("json"))
        .withRequestBody(matchingJsonPath("$.id", equalTo("1")))
        .atPriority(1)
        .willReturn(okJson("{\"code\":0}")
                .withHeader("X-Trace-Id", "{{request.headers.X-Trace-Id}}")
                .withTransformers("response-template")
                .withFixedDelay(100)));

// ---------- 常用响应工厂 ----------
ok(); ok("text"); okJson("{\"a\":1}");
created(); noContent(); badRequest(); unauthorized(); forbidden();
notFound(); serverError(); status(418);
temporaryRedirect("/new");
aResponse().withStatus(200).withBodyFile("a.json").withFault(Fault.EMPTY_RESPONSE);

// ---------- 验证 ----------
verify(getRequestedFor(urlEqualTo("/x")));
verify(3, postRequestedFor(urlPathEqualTo("/y")));
verify(moreThan(1), getRequestedFor(urlPathMatching("/z")));
List<LoggedRequest> reqs = findAll(putRequestedFor(urlMatching("/api/.*")));

// ---------- 场景 ----------
stubFor(get("/x").inScenario("s").whenScenarioStateIs(STARTED)
        .willReturn(ok("a")).willSetStateTo("state2"));

// ---------- 代理与录制 ----------
stubFor(proxyAllTo("http://real.example.com/").atPriority(1));
WireMock.startRecording("http://real.example.com/");
List<StubMapping> recorded = WireMock.stopRecording();
List<StubMapping> snapshot = WireMock.snapshotRecord();

// ---------- 重置 ----------
WireMock.reset();              // 清空 Stub + 日志
WireMock.resetAllRequests();   // 仅清日志
WireMock.resetAllScenarios();  // 场景回 Started
```

---

## 附录 C 与其他 Mock 工具对比

| 工具 | 形态 | 模拟层级 | 优势 | 局限 / 适用 |
| --- | --- | --- | --- | --- |
| **WireMock** | Java 库 / 独立 JAR / Docker | 真实 HTTP 服务器 | 匹配与模板强、录制回放、故障注入、状态场景、Admin API、多语言生态 | 仅 HTTP/HTTPS（gRPC/WebSocket 需扩展）；进程内 Mock 略重 |
| MockServer | Java 库 / 独立 / Docker | 真实 HTTP 服务器 | 同样支持请求匹配、代理、录制，API 风格不同 | 生态与社区规模略小；选型看团队熟悉度 |
| Moco | 独立 JAR / 库 | HTTP 服务器，JSON/ Groovy 配置 | 配置极简、轻量 | 复杂匹配/模板/扩展能力弱于 WireMock |
| Hoverfly | 独立进程（Go）/ 库 | HTTP 代理 + 模拟 | 代理录制强、跨语言、可做流量捕获 | Java 集成与 JUnit 体验不如 WireMock |
| Spring Cloud Contract | 库 + 契约 DSL | 契约测试 + Stub | 消费者驱动契约、Stub JAR 复用、与 Spring 生态一体 | 引入 Spring Cloud 体系，学习成本高；底层可基于 WireMock |
| Pact | 库 + Broker | 消费者驱动契约 | 契约协作与版本管理成熟 | 聚焦契约，不擅长复杂故障/动态状态模拟 |
| Testcontainers | 库（Docker） | 真实容器（DB/中间件/第三方） | 最接近真实环境，可跑真实数据库/服务 | 重、慢，不适合模拟未上线或不稳定的外部 API |
| Mockito | 进程内库 | Java 方法/接口 | 最轻量、单元测试首选 | 不覆盖真实 HTTP 序列化、网络、超时、连接行为 |
| WireMock.Net | .NET 库 | HTTP 服务器 | .NET 生态的 WireMock 实现 | 非 JVM 技术栈使用 |

**组合建议**：单元测试用 Mockito；外部 HTTP 依赖用 WireMock；数据库/消息中间件用 Testcontainers；跨团队契约用 Spring Cloud Contract/Pact。四者互补，不要用一个工具覆盖所有层级。

---

## 附录 D 版本与坐标核对记录

- **核对日期**：2026-12-17
- **核对来源**：Maven Central `maven-metadata.xml`（`https://repo1.maven.org/maven2/...`）与 WireMock 官方文档（`https://wiremock.org/docs/`）
- **核对结果**：

| 构件 | 稳定线 | 最新 beta | 备注 |
| --- | --- | --- | --- |
| `org.wiremock:wiremock` | 3.13.0 / 3.13.1 / 3.13.2 / **3.13.3** | 4.0.0-beta.45 | 3.13.3 POM 依赖 Jetty BOM 11.0.26 |
| `org.wiremock:wiremock-standalone` | 3.13.0–3.13.3 | 4.0.0-beta.45 | 可执行 fat jar |
| `org.wiremock:wiremock-jetty12` | 3.13.0–3.13.3 | — | Jetty 12 实现 |
| `org.wiremock:wiremock-junit5` | 无 3.13.x | 4.0.0-beta.45 | 3.13.x 的 JUnit5 扩展在主包内 |
| `org.wiremock.integrations:wiremock-spring-boot` | **4.4.5**（独立版本线） | — | POM 依赖 `wiremock-jetty12:3.13.3`、Jetty 12.1.16（EE10） |
| Docker 镜像 `wiremock/wiremock` | 文档示例 3.13.2 / 3.13.3 | — | 以 Docker Hub 实际 tag 为准 |

- **本地源码克隆**：`02-参考资料/04-wiremock/wiremock`，`git clone --depth 1`，默认分支 `master`（4.x 开发线），克隆时 HEAD `84050de`，合计约 23.9MB / 1739 文件（净源码 19.4MB / 1710 文件，嵌套 `.git` 4.5MB）。
- **本文档质量验证（2026-12-17）**：
  - 25 张 Mermaid 图已用 `mermaid@13.0.0` 逐张解析，**0 语法错误**；
  - 5.6 节扩展代码已用 `wiremock:3.13.3` + JUnit 5 真实编译并跑通 3 个端到端测试（命名匹配器 / 内联 `ValueMatcher` / `requestMatching` 入口 + V2 转换器，`Tests run: 3, Failures: 0, Errors: 0`）。
- **复核方式**：如后续版本更新，可重新执行：

```powershell
curl.exe -s --proxy socks5h://127.0.0.1:7897 `
  https://repo1.maven.org/maven2/org/wiremock/wiremock/maven-metadata.xml
```

---

> **免责声明**：本文为 AI 基于官方文档与 Maven Central 元数据整理的学习材料，API 细节以你使用的具体版本（建议固定 3.13.3）官方文档与源码为准；涉及 Spring Boot 4.x 与 Jetty 版本兼容的部分，请在实际工程中以 `mvn dependency:tree` 与集成测试验证。

