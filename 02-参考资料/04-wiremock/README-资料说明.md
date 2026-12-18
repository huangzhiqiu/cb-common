# WireMock 参考资料索引（本地留存）

> 本目录存放 WireMock 官方源码克隆与资料索引，供离线阅读源码。
> 整理日期：2026-12-17　整理人：AI 辅助（供 cb-common-starter 项目组学习）

---

## 1. 目录内容

| 路径 | 说明 |
| --- | --- |
| `wiremock/` | 官方仓库 <https://github.com/wiremock/wiremock> 的浅克隆（`git clone --depth 1`），默认分支 `master`（**4.x 开发线**），克隆时最新提交 `84050de`（Merge PR #3763 from wiremock/webhook-missing-url）。约 **23.9 MB / 1739 个文件**。 |
| `README-资料说明.md` | 本文件：来源、版本核对、源码导览、官方链接。 |

> 注意：本地克隆的是 `master`（4.x 开发线，多模块拆分结构）。**学习与生产使用请以稳定版 3.13.3 的官方文档和 Maven 构件为准**；4.x 源码仅用于提前了解架构演进与扩展点。

---

## 2. 版本核对记录（2026-12-17，来源 Maven Central 元数据）

| 构件 | groupId:artifactId | 稳定线版本 | 最新 beta | 备注 |
| --- | --- | --- | --- | --- |
| 核心主包（含 Jetty 服务器 + JUnit4/5 扩展） | `org.wiremock:wiremock` | **3.13.3**（3.13.0–3.13.3） | 4.0.0-beta.45 | 3.13.3 POM 内置 Jetty **11.0.26** |
| 独立可执行 JAR | `org.wiremock:wiremock-standalone` | **3.13.3** | 4.0.0-beta.45 | `java -jar wiremock-standalone-3.13.3.jar` |
| Jetty 12 实现 | `org.wiremock:wiremock-jetty12` | **3.13.3** | — | 供 Jetty 12 / EE10 场景；Spring Boot 集成模块依赖它 |
| JUnit5 独立模块 | `org.wiremock:wiremock-junit5` | 无 3.13.x | 4.0.0-beta.45 | 3.13.x 中 JUnit5 扩展位于主包 `com.github.tomakehurst.wiremock.junit5` |
| Spring Boot 官方集成 | `org.wiremock.integrations:wiremock-spring-boot` | **4.4.5**（独立版本线） | — | POM 实际依赖 `wiremock-jetty12:3.13.3` + Jetty 12.1.16（EE10） |
| Docker 镜像 | `wiremock/wiremock` | `3.13.3` | — | Docker Hub，2.31.0 起官方镜像 |

**重要坑点**：Maven Central 的 `maven-metadata.xml` 中 `<release>` 标签当前指向 `4.0.0-beta.45`。因此**不要使用 `RELEASE` / `LATEST` / 不写版本号**，否则可能拉到 beta；务必显式固定 `3.13.3`。

**包名注意**：Java 包名至今仍是历史遗留的 `com.github.tomakehurst.wiremock.*`（与 Maven groupId `org.wiremock` 不同），导入时不要写错。

---

## 3. 本地源码导览（4.x master 多模块 Gradle 工程）

`settings.gradle.kts` 中的模块：

| 模块 | 作用 |
| --- | --- |
| `wiremock-core` | 核心：匹配、Stub、场景、日志、代理、录制、扩展、Admin API 等 |
| `wiremock-jetty` | Jetty 11 服务器实现（3.x 主包默认） |
| `wiremock-jetty12`（3.13.x 起） | Jetty 12 服务器实现 |
| `wiremock-standalone` | 独立可执行 JAR 与命令行入口 |
| `wiremock-junit4` | JUnit 4 `WireMockRule` |
| `wiremock-junit5` | JUnit 5 Jupiter `WireMockExtension` / `@WireMockTest`（4.x 独立模块） |
| `wiremock-httpclient-apache5` | 基于 Apache HttpClient 5 的客户端实现 |
| `wiremock-url`（含 `wiremock-string-parser`、`wiremock-url` 及 jackson2/jackson3 适配） | URL 解析与模板变量 |
| `test-extension` | 自定义扩展示例（ServiceLoader 注册范例） |
| `sample-war` | WAR 部署示例 |
| `perf-test` | 性能测试 |

`wiremock-core/src/main/java/com/github/tomakehurst/wiremock/` 下的关键包：

```text
admin/        Admin REST API（/__admin/**）
client/       Java 客户端 DSL（WireMock 静态门面、WireMock 实例客户端）
common/       通用模型与工具
core/         WireMockServer、配置 Options、启动装配
direct/       直接调用（不走 HTTP）的测试入口
extension/    扩展点接口（Transformer/Filter/Matcher/Listener 等）
global/       全局设置
http/         HTTP 抽象
junit/        JUnit 集成（4/5）
matching/     请求匹配器（URL/Header/Body/JSONPath/XPath/日期/数字…）
message/      消息（WebSocket 等）
proxy/        代理
recording/    录制与快照
security/     安全（Admin Basic Auth、HTTPS）
servlet/     Servlet 容器适配
standalone/   独立进程入口与命令行参数
store/        Stub/日志/场景的存储抽象
stubbing/     StubMapping、ResponseDefinition、场景
verification/ 请求日志（ServeEvent/LoggedRequest）与验证
```

**建议阅读顺序**：`core/WireMockServer` → `stubbing/StubMapping`、`ResponseDefinition` → `matching/`（匹配器）→ `verification/`（请求日志）→ `proxy/` + `recording/`（代理录制）→ `extension/`（扩展点）。

---

## 4. 官方资料链接

- 官方文档首页：<https://wiremock.org/docs/>
- 概览：<https://wiremock.org/docs/overview/>
- 快速开始（JUnit4）：<https://wiremock.org/docs/quickstart/>
- 安装与下载：<https://wiremock.org/docs/download-and-installation/>
- Stub 配置：<https://wiremock.org/docs/stubbing/>
- 请求匹配：<https://wiremock.org/docs/request-matching/>
- 请求验证：<https://wiremock.org/docs/verifying/>
- 有状态场景：<https://wiremock.org/docs/stateful-behaviour/>
- 故障注入：<https://wiremock.org/docs/simulating-faults/>
- 代理：<https://wiremock.org/docs/proxying/>
- 录制回放：<https://wiremock.org/docs/record-playback/>
- 响应模板：<https://wiremock.org/docs/response-templating/>
- JUnit 5：<https://wiremock.org/docs/junit-jupiter/>
- Spring Boot 集成：<https://wiremock.org/docs/spring-boot/>
- 独立 JAR / 命令行：<https://wiremock.org/docs/standalone/java-jar/>
- Docker：<https://wiremock.org/docs/standalone/docker/>
- 扩展机制：<https://wiremock.org/docs/extending-wiremock/>
- GitHub：<https://github.com/wiremock/wiremock>
- Maven Central：<https://central.sonatype.com/artifact/org.wiremock/wiremock>

---

## 5. 文档质量验证记录（2026-12-17）

- **Mermaid 图**：主文档共 **25 张** Mermaid 图，已用 `mermaid@13.0.0`（jsdom 环境）逐张 `parse` 校验，**0 失败**。
- **Java 示例代码**：主文档 5.6 节的自定义匹配器 / 响应转换器示例，已用 `org.wiremock:wiremock:3.13.3` + JUnit 5 搭建最小 Maven 工程**真实编译并启动 WireMock 跑通 3 个端到端测试**（`Tests run: 3, Failures: 0, Errors: 0`），覆盖三种 DSL 写法：
  1. 命名扩展 + `andMatching("cb-trace", Parameters.empty())` + `ResponseDefinitionTransformerV2`；
  2. 内联 `ValueMatcher<Request>` + `andMatching(...)`；
  3. `requestMatching(...)` 作为请求模式入口。
- 验证过程中对照 3.13.3 源码修正了三处易踩的版本/API 差异（详见主文档 5.6 节「版本注意」）：
  - `RequestMatcherExtension` 在 `matching` 包且是 **abstract class（`extends`）**，返回 `MatchResult`（旧 2.x 的 `RequestMatchResult` 已移除）；
  - `ResponseDefinitionTransformerV2` 只有单参数 `transform(ServeEvent)`，`ResponseDefinitionBuilder` 在 `client` 包；
  - `requestMadeFor(...)` 返回 `RequestPatternBuilder`，用于 `verify(...)`，不能传给 `andMatching(...)`。

---

## 6. 提交策略（待项目组决定）

- 本目录源码合计约 **23.9MB / 1739 文件**（净源码 19.4MB / 1710 文件，嵌套 `.git` 4.5MB / 29 文件），是否随仓库提交 GitHub 由项目组决定。
- **注意嵌套 Git 仓库**：`wiremock/wiremock/.git` 是克隆自带的隐藏目录。若直接 `git add 02-参考资料/04-wiremock/`，Git 会把它当成子模块 gitlink 而非普通文件（与本仓库 `02-参考资料/01-github参考/` 曾遇到的情况相同）。因此：
  - **推荐方案（与 `03-starter-50/` 一致）**：源码仅本地留存、不入库，在仓库根 `.gitignore` 增加：

    ```gitignore
    # WireMock 官方源码克隆（仅本地留存，不入库）
    02-参考资料/04-wiremock/wiremock/
    ```

  - 若确实要把源码入库，需先删除或重命名其嵌套 `.git`（如改为 `.git.bak`），再 `git add`，否则只会提交一个空的子模块指针。
- 本说明文件（`README-资料说明.md`）与 `01-文档/04-技术专题学习/WireMock从零开始学习指南.md` 是 AI 整理的精炼产物，可单独提交（建议拆成独立 commit，与源码忽略规则分开）。
