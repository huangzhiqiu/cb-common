# cb-common 双工程版：cb-common 发布工程（主制品 cb-common-starter）+ 独立引用 Demo

> 本目录是 **两个完全独立的 Java Project** 的推荐交付结构：
> - `cb-common/`：公共基础包**库工程（发布方，父聚合 POM，父坐标 `com.cb:cb-common-starter-parent`）**，其下 `cb-common-starter/` 子模块（目录与主制品同名）构建并发布主制品 `com.cb:cb-common-starter` 到本地仓库 / Nexus；
> - `cb-common-demo/`：引用 starter 的**独立应用工程（引用方）**，只通过 Maven 坐标依赖 starter，不依赖其源码。
>
> 两个工程各自拥有独立的 `pom.xml`、`settings.xml`，**互不聚合、互不 reactor 依赖**；它们之间唯一的耦合是 Maven 坐标（本地仓库 / Nexus 中的制品）。
>
> **命名区分（避免混淆）**：工程根目录（= Git 仓库名）是 `cb-common/`，父聚合 POM 坐标是 `com.cb:cb-common-starter-parent`（packaging=pom）；其下主制品子模块的目录与坐标均为 `cb-common-starter`（`com.cb:cb-common-starter`），业务项目只依赖这一个坐标。外层 `cb-common/` 是“工程 / 聚合器”，内层 `cb-common-starter/` 是“制品模块”。**目录名与 Maven 坐标是两套独立命名**：外层目录由 `cb-common-starter/` 更名为 `cb-common/`（与 GitHub 仓库 `cb-common` 对齐），父坐标与主制品坐标均不变。

## 1. 目录结构

```text
cb-common-two-projects/
├── README.md                         # 本说明（双工程总览）
├── verify-demo.ps1                   # demo 一键端到端验证脚本（HTTP+WS，自动启停）
├── cb-common/                        # Project 1：库 / 发布工程（父聚合，artifactId=cb-common-starter-parent）
│   ├── pom.xml                       # 父 POM：com.cb:cb-common-starter-parent（3 个库模块 + Nexus 发布）
│   ├── settings.xml                  # 本地构建用（aliyun 镜像 + 本地仓库）
│   ├── settings-nexus.xml            # Nexus 凭据模板（发布时替换账号密码）
│   ├── README.md
│   ├── cb-common-dependencies/       # BOM：统一版本（独立不继承父 POM）
│   ├── cb-common-core/               # 纯 Java 核心：com.cb.common.log.core（traceId 上下文/生成器/MDC）
│   └── cb-common-starter/            # 自动配置 starter（主制品，瘦 jar，包 com.cb.common.log.*）
├── cb-common-starter-single/         # Project 1 的单模块版（合并 core+starter，一个 pom/jar，坐标 cb-common-starter-single）
└── cb-common-demo/                   # Project 2：引用方 Demo（mvn test/package/run）
    ├── pom.xml                       # 独立 parent=spring-boot-starter-parent，import BOM，依赖 starter 坐标
    ├── settings.xml
    ├── README.md
    └── src/main/java/com/cb/demo/    # 包名 com.cb.demo（controller/service/ws + 启动类）
```

### 1.1 Java 包结构（按能力归拢 `com.cb.common.log.*`）

```text
cb-common-core（com.cb:cb-common-core）
└── com.cb.common.log.core/          # TraceConfig / TraceContextManager / TraceScope / TraceIdGenerator / UuidTraceIdGenerator

cb-common-starter（com.cb:cb-common-starter）
└── com.cb.common.log/
    ├── autoconfigure/              # CbCommonLogAutoConfiguration（@AutoConfiguration 入口）
    ├── config/                     # CbCommonLogProperties（配置前缀 cb.common.log）
    ├── aspect/                    # ControllerLogAspect / ServiceLogAspect / @LogOperation
    ├── support/                    # LogFormatters（中立工具：截断 / 未来脱敏）
    ├── web/                        # TraceIdFilter / HttpAccessLogFilter
    └── websocket/                  # WsTraceHandlerDecorator / WsTraceHandshakeInterceptor
```

> 配置属性前缀 `cb.common.log` 是 Properties key，与 Java 包名 `com.cb.common.log` 同名但互不影响；二期新增能力时平行使用 `com.cb.common.<能力>.*`（如 `com.cb.common.ratelimit.*`）。

## 2. 两个工程的关系

```mermaid
flowchart LR
    subgraph P1["Project 1 · cb-common 工程（库 / 发布方，主制品 cb-common-starter）"]
        direction TB
        BOM["cb-common-dependencies<br/>BOM"]
        CORE["cb-common-core<br/>com.cb.common.log.core"]
        ST["cb-common-starter<br/>com.cb.common.log.*（主制品）"]
        BOM --> CORE --> ST
    end

    REPO[("本地仓库 ~/.m2<br/>或 Nexus")]

    subgraph P2["Project 2 · cb-common-demo（应用 / 引用方）"]
        APP["Spring Boot 应用<br/>com.cb.demo"]
    end

    ST -->|"mvn install / deploy<br/>发布坐标制品"| REPO
    REPO -->|"Maven 坐标依赖<br/>com.cb:cb-common-starter"| APP
    APP -.->|"不依赖 starter 源码<br/>无 reactor 聚合"| P1
```

**关键边界**：

- demo 工程的 `pom.xml` 里**没有** `<module>../cb-common/...</module>`，也没有指向发布工程源码目录的依赖；它只声明 `com.cb:cb-common-starter` 坐标。
- 在 demo 工程执行 `mvn clean test` 时，Maven 是从本地仓库（或 Nexus）解析 starter 的 jar，而不是现场编译 starter 源码。
- 改了 starter 源码后，必须先在 Project 1（`cb-common` 工程根目录）重新 `mvn install`（或 `deploy`），Project 2 才能用到新版本——这正是“独立工程 + 制品解耦”的意义。

## 3. 构建 / 发布 / 引用时序

```mermaid
sequenceDiagram
    autonumber
    participant Dev as 开发者
    participant S as cb-common 工程
    participant M2 as 本地仓库 / Nexus
    participant D as cb-common-demo 工程

    Dev->>S: 修改 starter 源码（cb-common/cb-common-starter）
    Dev->>S: mvn -s settings.xml clean install
    S->>S: 编译 + 单测（core / starter）
    S->>M2: 安装 parent/BOM/core/starter 4 个制品
    Note over M2: 本地仓库 ~/.m2/repository/com/cb
    Dev->>D: mvn -s settings.xml clean test
    D->>M2: 解析 cb-common-starter（连带 BOM/core 传递）
    M2-->>D: 返回 starter 瘦 jar 与依赖
    D->>D: 自动装配 + 4 个集成测试
    Dev->>D: mvn package / java -jar（端口 8088）
    Dev->>D: 验证 HTTP traceId 与 WebSocket
    Note over S,M2: 正式发布：mvn -s settings-nexus.xml clean deploy
    S->>M2: SNAPSHOT→maven-snapshots / Release→maven-releases
    Note over D: 其他业务项目与 demo 一样，只依赖 starter 一个坐标
```

## 4. 快速开始（按顺序）

```powershell
# 第 1 步：构建并安装 starter 到本地仓库（在发布工程根 cb-common 执行）
cd C:\Users\Administrator\Desktop\项目基础包建设\cb-common-two-projects\cb-common
mvn -s settings.xml clean install

# 第 2 步：在独立 demo 工程跑测试（从本地仓库解析 starter）
cd ..\cb-common-demo
mvn -s settings.xml clean test

# 第 3 步：打包并端到端验证（自动启动 8088，结束自动停进程并释放端口）
mvn -s settings.xml package -DskipTests
pwsh -ExecutionPolicy Bypass -File ..\verify-demo.ps1
```

## 5. 坐标与制品对照

| 制品 | 坐标 | 来源工程 | demo 是否直接依赖 |
|---|---|---|---|
| 父 POM | `com.cb:cb-common-starter-parent:1.0.0-SNAPSHOT` | cb-common（根目录） | 否（demo 用 spring-boot-starter-parent） |
| BOM | `com.cb:cb-common-dependencies:1.0.0-SNAPSHOT` | cb-common（根目录） | 是（import，管理版本） |
| 核心 | `com.cb:cb-common-core:1.0.0-SNAPSHOT` | cb-common（根目录） | 否（由 starter 传递引入） |
| **Starter** | `com.cb:cb-common-starter:1.0.0-SNAPSHOT` | cb-common/cb-common-starter（根工程下同名子模块） | **是（唯一直接依赖）** |
| Demo 应用 | `com.cb:cb-common-demo:1.0.0-SNAPSHOT` | cb-common-demo | —（不发布 Nexus，仅本地运行） |

> 业务项目接入时，只需在自己的 pom 里 import `cb-common-dependencies` BOM 并依赖 `cb-common-starter`，与 `cb-common-demo` 的写法完全一致。

---


## 6. 发布到 Nexus

1. 填写 `cb-common/settings-nexus.xml` 的账号密码（`<server><id>` 为 `nexus-releases`、`nexus-snapshots`，必须与父 POM 的 `distributionManagement` 一致）。
2. 修改 `cb-common/pom.xml` 中 `cb.nexus.releases.url` / `cb.nexus.snapshots.url` 为真实 Nexus 地址（当前为 `http://nexus.local/...` 占位）。
3. 执行发布：

```powershell
# SNAPSHOT：进入 maven-snapshots，可重复覆盖
mvn -s settings-nexus.xml clean deploy

# 正式版：先把版本从 1.0.0-SNAPSHOT 改为 1.0.0，再 deploy，进入 maven-releases
mvn -s settings-nexus.xml clean deploy
```

- `1.0.0-SNAPSHOT` 进 `maven-snapshots`，可重复覆盖；
- 正式版 `1.0.0` 进 `maven-releases`，不可覆盖，建议同时打 Git tag。

## 7. 已验证结果

### 2026-12-13 21:57（外层工程目录更名 `cb-common-starter` → `cb-common`，Maven 坐标不变）

- **目录更名**：发布工程外层根目录由 `cb-common-two-projects/cb-common-starter/` 更名为 `cb-common-two-projects/cb-common/`，与 GitHub 仓库 `huangzhiqiu/cb-common` 对齐；内层主制品子模块目录 `cb-common/cb-common-starter/` 保持不变。
- **坐标不变**：父聚合 POM 仍为 `com.cb:cb-common-starter-parent`，主制品仍为 `com.cb:cb-common-starter`，BOM / core 坐标与 `<module>` 相对路径均不变；因此 `cb-common-demo` 的依赖、本地仓库与 Nexus 制品不受影响，无需改任何 pom。
- **文档同步**：4 个 README 中指向外层工程目录的绝对 / 相对路径、目录树、构建命令与命名说明同步更新；历史变更条目（19:29、18:39、早前）保留原貌，不回改。
- **回归验证**：更名后在 `cb-common/` 执行 `mvn -s settings.xml clean install`，Reactor 4 个项目 BUILD SUCCESS（约 5.8s），`cb-common-core` 7 个 + `cb-common-starter` 4 个单测全部通过，parent / BOM / core / starter 4 个制品正常装入本地仓库。

### 2026-12-13 19:29（方案 A 命名落地：根目录 `cb-common-starter` + 父坐标 `cb-common-starter-parent`，回归通过）

- **命名结构**：发布工程根目录由 `cb-common-parent/` 更名为 `cb-common-starter/`（= Git 仓库名）；父聚合 POM 坐标由 `com.cb:cb-common-parent` 改为 `com.cb:cb-common-starter-parent`（packaging=pom）；主制品子模块坐标 `com.cb:cb-common-starter` 与目录名保持不变，形成外层 `cb-common-starter/`（工程）与内层 `cb-common-starter/`（制品模块）同名两层；starter / core 两个子模块的 `<parent>` 同步指向新父坐标，BOM 仍独立、不继承父 POM。
- **starter 工程**：`clean install` Reactor 4 模块（cb-common-starter-parent / cb-common-dependencies / cb-common-core / cb-common-starter）BUILD SUCCESS，starter 4 个单测 + core 7 个单测通过；新父 POM 与 starter jar 装入本地仓库 `com/cb/cb-common-starter-parent`、`com/cb/cb-common-starter`，旧坐标 `com/cb/cb-common-parent` 已清理。
- **demo 工程**：`clean package` → `Tests run: 4, Failures: 0, Errors: 0`，fat jar 22.21 MB；日志确认从仓库 jar 自动装配 `com.cb.common.log.web.*`，Controller / Service / HTTP 日志均带 traceId / spanId。
- **端到端（8088）**：自动生成 traceId `19a707e9ccbc4e77bd6aebf9268e0ad3` 并回写；透传 `demo-fixed-001`；POST echo 返回 `demo-echo:hi`；WS 回显 `demo received: hello-ws`，连接级 traceId=`demo-ws-001`、各事件独立 spanId；脚本结束自动停进程并释放 8088。
- **命名演变**：工程根目录历经 `cb-common-starter`（早期单 reactor）→ `cb-common-parent`（双工程版）→ `cb-common-starter`（本次方案 A：根目录=仓库名，父坐标加 `-parent` 后缀，主制品坐标不变）→ `cb-common`（21:57 外层目录与 GitHub 仓库对齐，坐标仍不变）。

### 2026-12-13 18:39（包结构归拢 + 工程根更名后回归，JDK 21.0.12 + Spring Boot 4.1.3）

- **starter 工程（cb-common-starter 根工程，父坐标 cb-common-starter-parent）**：Reactor 4 个项目 BUILD SUCCESS，starter 4 个单测 + core 7 个单测通过，4 个制品装入本地仓库；starter 瘦 jar（约 25KB）内含 `AutoConfiguration.imports`（指向 `com.cb.common.log.autoconfigure.CbCommonLogAutoConfiguration`）、`spring-configuration-metadata.json`、`spring-autoconfigure-metadata.properties`。
- **demo 工程**：`mvn clean test` → `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0`，BUILD SUCCESS；日志确认新包名 `com.cb.common.log.web.*` 的 Filter / Aspect / WebSocket 装饰器从仓库 jar 自动装配。
- **端到端（8088）**：
  - 无 header 自动生成 traceId `e649ea1ad7bf40c9937a1cc889e47c47`（32 位十六进制）并回写响应头；
  - 请求头 `X-Trace-Id: demo-fixed-001` 原样透传并回写；
  - POST `/demo/echo` 返回 `demo-echo:hi`；
  - WebSocket `/ws/demo` 握手 `101`，回显 `demo received: hello-ws`；连接级 traceId=`demo-ws-001`，连接 / 入站 / 关闭各事件拥有独立 spanId。

### 2026-12-13 早前（重构前基线：包名 `com.cb.common.*`、工程根目录名 `cb-common-starter`）

- 自动生成 traceId `9588181c9ad8467985f3f6e294daea55`；透传 / echo / WS 结果与上一致。

## 8. 与历史工程的关系

本双工程版是**推荐的最终结构**，与桌面上早期过程版本的关系如下：

| 目录 | 定位 | 处置建议 |
|---|---|---|
| `cb-common-two-projects/`（本目录） | 两个独立 Project 的干净交付版 | **保留并作为主线** |
| `cb-common-demo/`（桌面主目录下的旧工程，非本目录） | 早期单 reactor 聚合工程（parent+BOM+core+starter+sample 同仓） | 已被本版取代；确认本版无误后可归档或删除 |
| `cb-common-consumer-demo/`（桌面主目录下的旧工程） | 验证“独立消费者”可行性的临时工程 | 内容已重构进本目录 `cb-common-demo/`；可归档或删除 |

> 旧目录与旧 zip 未被自动删除，以免误删历史产物；是否清理由你决定。

## 9. 常见问题

**Q1：为什么 demo 不能直接 `mvn test`，要先 install starter？**
A：两个工程已完全独立，demo 不包含 starter 源码，Maven 只能从本地仓库 / Nexus 解析坐标。首次或 starter 有改动时，先在 `cb-common` 工程根目录 `install`（或 `deploy`）。

**Q2：为什么 demo 用 8088 而不是 8080？**
A：本机 8080 正运行你的 Python 影音服务（`J:\MovieLibrary\server.py`），为避免冲突，demo 固定使用 8088；可在 `cb-common-demo/src/main/resources/application.yml` 修改 `server.port`。

**Q3：为什么 Nexus 上会有 parent/BOM/core 多个制品，而不是只有 starter？**
A：Maven 依赖链要求 starter 的父 POM、import 的 BOM、compile 传递的 core 都可被解析。业务项目仍只直接依赖 starter 一个坐标，其余由 Maven 自动传递。若希望 Nexus 上只出现一个制品，可改用 `cb-common-starter-single` 单模块版（代价是失去 core 的独立复用与分层）。

**Q4：demo 为什么不继承 cb-common-starter-parent？**
A：为了让“引用方”完全独立、贴近真实业务项目：它的 parent 直接用 Spring Boot 官方 parent，仅通过 import `cb-common-dependencies` BOM 获得内部版本管理。这也验证了“任意外部 Spring Boot 项目都能接入”。

**Q5：为什么工程根目录叫 cb-common、主制品子模块却叫 cb-common-starter？父 POM 坐标为什么带 -parent 后缀？**
A：外层 `cb-common/` 是**工程 / Git 仓库根目录（聚合器）**，与 GitHub 仓库 `cb-common` 同名；其 Maven 坐标是 `com.cb:cb-common-starter-parent`（packaging=pom，负责聚合 BOM/core/starter 三个模块与发布配置）。内层 `cb-common-starter/` 是**主制品子模块**，目录与坐标 `com.cb:cb-common-starter`（jar，业务项目实际依赖的就是它）同名。父子坐标必须不同（同一 reactor 内 groupId:artifactId 不能重复），所以父 POM 用 `-parent` 后缀区分；磁盘上的 `cb-common/cb-common-starter/` 是“工程根 / 制品模块”两层。注意：**目录名（cb-common）与 Maven 坐标（cb-common-starter）是两套独立命名**，改目录名不影响坐标、demo 依赖与 Nexus 制品。

## 10. 交付物清单

- `cb-common/`：可发布的库工程（父聚合 + `cb-common-dependencies` / `cb-common-core` / `cb-common-starter` 三模块，含源码、测试、settings、Nexus 模板、README；主制品坐标仍为 `com.cb:cb-common-starter`）。
- `cb-common-starter-single/`：单模块版发布工程（把多模块合并为一个 pom / 一个普通 starter jar，坐标 `com.cb:cb-common-starter-single`，便于快速接入与对比，详见其 README）。
- `cb-common-demo/`：独立引用 demo（源码、测试、settings、README）。
- `verify-demo.ps1`：一键端到端验证脚本（自动启停、HTTP+WS 断言）。
- 本 README：双工程总览、包结构、Mermaid 结构图与时序图、发布与接入说明。
