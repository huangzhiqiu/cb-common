# cb-common 打包发布与外部引用指南

> 版本：`1.0.0-SNAPSHOT`（2026-12-13 整理）
> 适用工程：`cb-common-demo`（groupId `com.cb`），Spring Boot 4.1.3 / JDK 21 / Maven 3.9
> 目标：公共包可独立 `mvn install` 到本地仓库、可 `mvn deploy` 到 Nexus，其他项目通过 Maven 坐标引用；并提供已实测通过的独立消费者 `cb-common-consumer-demo`。

---

## 0. 结论速览

- **本地仓库已打通**：库模块（parent / dependencies / core / starter）已 `mvn clean install` 到 `~/.m2/repository/com/cb`，starter 工程 14 个测试全绿。
- **外部引用已验证**：独立工程 `cb-common-consumer-demo` 不依赖源码、只从本地仓库解析坐标，4 个测试全绿，并完成真实 HTTP / WebSocket 端到端验证。
- **Nexus 发布配置已就绪**：父 POM 已加 `distributionManagement`（地址为占位），`settings-nexus.xml` 已提供凭据模板；填入真实 Nexus 地址与账号后，一条 `mvn deploy` 即可上传。
- **引用方式**：消费者 import `com.cb:cb-common-dependencies` BOM，再依赖 `com.cb:cb-common-starter`，并按需引入 web / websocket / aspectjweaver（starter 中这些是 optional，不传递）。

---

## 1. 整体流程

```mermaid
flowchart LR
    A["cb-common-demo 源码<br/>core / starter / sample"] --> B["mvn clean install<br/>装入本地仓库 ~/.m2"]
    B --> C["cb-common-consumer-demo<br/>独立项目引用并验证"]
    A --> D["mvn deploy<br/>上传 Nexus hosted 仓库"]
    D --> E["其他业务项目<br/>从 Nexus 拉取坐标引用"]
    C -. "验证通过后发布" .-> D
```

---

## 2. 制品清单与坐标

| 模块 | groupId : artifactId | 版本 | packaging | 是否发布 | 作用 |
|---|---|---|---|---|---|
| 父 POM | `com.cb:cb-common-demo-parent` | 1.0.0-SNAPSHOT | pom | 是 | 统一插件、属性、`distributionManagement` |
| BOM | `com.cb:cb-common-dependencies` | 1.0.0-SNAPSHOT | pom | 是 | import `spring-boot-dependencies`，管理内部 core/starter 版本 |
| 核心 | `com.cb:cb-common-core` | 1.0.0-SNAPSHOT | jar | 是 | 纯 Java：trace 上下文、生成器、SPI（无 Spring 依赖） |
| Starter | `com.cb:cb-common-starter` | 1.0.0-SNAPSHOT | jar | 是 | 自动配置 + Filter / AOP / WebSocket 适配（瘦 jar，约 24KB） |
| 示例 | `com.cb:cb-common-sample` | 1.0.0-SNAPSHOT | jar（fat） | **否** | 可运行演示，`maven.install.skip` / `maven.deploy.skip=true` |

> 说明：`cb-common-starter` 是**瘦 jar**（不含第三方依赖，框架依赖全部 optional），约 24KB；`cb-common-sample` 是 Spring Boot `repackage` 后的 fat jar（约 23MB），只用于本地演示，**不安装、不发布**，避免把可执行应用当成库传给其他项目。

```mermaid
flowchart TD
    subgraph REL["发布到本地仓库 / Nexus 的 4 个制品"]
        P["父 POM pom"]
        B["BOM pom"]
        C["core jar 瘦"]
        S["starter jar 瘦 约24KB"]
    end
    subgraph SKIP["不安装 / 不发布"]
        SAM["sample fat jar 约23MB<br/>install.skip / deploy.skip=true"]
    end
    S --> C
    REL --> S
    SKIP -. 仅本地演示 .-> SAM
```

---

## 3. 第一步：打包到本地仓库

### 3.1 环境

- JDK 21（`JAVA_HOME` 指向 Corretto 21）；
- Maven 3.9.8（本机绝对路径：`C:\Users\Administrator\.m2\wrapper\dists\apache-maven-3.9.8-bin\337e6d14\apache-maven-3.9.8\bin\mvn.cmd`）；
- 工程自带 `settings.xml`：`localRepository=${user.home}/.m2/repository`，central 走 aliyun 镜像。

### 3.2 一条命令完成安装（已验证）

在 `cb-common-demo` 根目录执行：

```powershell
mvn -s settings.xml clean install
```

- 全量构建 4 个模块并跑全部测试（core 7 + starter 4 + sample 3 = 14，全绿）；
- `cb-common-sample` 因配置了 `maven.install.skip=true`，日志显示 `Skipping artifact installation`，**不会**进入本地仓库；
- 其余 4 个库制品装入 `~/.m2/repository/com/cb/`。

### 3.3 只构建并安装库模块（可选）

若不想构建 sample，可在根目录用 `-pl` 显式选择库模块（`-am` 同时构建其依赖的 core）：

```powershell
mvn -s settings.xml clean install -pl cb-common-dependencies,cb-common-core,cb-common-starter -am
```

### 3.4 核对本地仓库制品

```powershell
# 1) com\cb 下应只有 4 个目录，没有 cb-common-sample
Get-ChildItem "$env:USERPROFILE\.m2\repository\com\cb" -Directory

# 2) 查看 starter jar 内关键条目
jar tf "$env:USERPROFILE\.m2\repository\com\cb\cb-common-starter\1.0.0-SNAPSHOT\cb-common-starter-1.0.0-SNAPSHOT.jar"
```

starter jar 内应包含：

```text
META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
META-INF/spring-configuration-metadata.json
META-INF/spring-autoconfigure-metadata.properties
com/cb/common/autoconfigure/CbCommonLogAutoConfiguration.class
com/cb/common/web/TraceIdFilter.class
com/cb/common/web/HttpAccessLogFilter.class
com/cb/common/aspect/ControllerLogAspect.class
com/cb/common/aspect/ServiceLogAspect.class
com/cb/common/websocket/WsTraceHandshakeInterceptor.class
com/cb/common/websocket/WsTraceHandlerDecorator.class
```

> 两个 metadata 文件由 `spring-boot-configuration-processor`（配置元数据，供 IDE 补全）与 `spring-boot-autoconfigure-processor`（自动配置元数据，启动预过滤加速）在编译期生成，均为 optional，不传递。


---

## 4. 第二步：发布到 Nexus（配置已就绪，填地址即可）

### 4.1 父 POM 已配置 distributionManagement

`cb-common-demo/pom.xml` 中已加入（地址为占位，替换为团队真实 Nexus）：

```xml
<properties>
    <!-- 替换为真实 Nexus 地址；也可用 -Dcb.nexus.releases.url=... 临时覆盖 -->
    <cb.nexus.releases.url>http://nexus.local/repository/maven-releases/</cb.nexus.releases.url>
    <cb.nexus.snapshots.url>http://nexus.local/repository/maven-snapshots/</cb.nexus.snapshots.url>
</properties>

<distributionManagement>
    <repository>
        <id>nexus-releases</id>
        <name>CB Common Releases</name>
        <url>${cb.nexus.releases.url}</url>
    </repository>
    <snapshotRepository>
        <id>nexus-snapshots</id>
        <name>CB Common Snapshots</name>
        <url>${cb.nexus.snapshots.url}</url>
    </snapshotRepository>
</distributionManagement>
```

> `repository` / `snapshotRepository` 的 `id` 必须与 `settings-nexus.xml` 中 `<server><id>` 完全一致，Maven 才会带上对应账号密码。

### 4.2 凭据模板 settings-nexus.xml

工程根目录已提供 `settings-nexus.xml`，核心是 `<servers>`：

```xml
<servers>
    <server>
        <id>nexus-releases</id>
        <username>REPLACE_WITH_NEXUS_USER</username>
        <password>REPLACE_WITH_NEXUS_PASSWORD</password>
    </server>
    <server>
        <id>nexus-snapshots</id>
        <username>REPLACE_WITH_NEXUS_USER</username>
        <password>REPLACE_WITH_NEXUS_PASSWORD</password>
    </server>
</servers>
```

安全建议：

- 优先把真实凭据放到用户级 `~/.m2/settings.xml`，**不要**把明文密码提交到 Git；`settings-nexus.xml` 仅作模板。
- 生产环境可用 Maven 密码加密：`mvn --encrypt-master-password` 生成主密码，再用 `mvn --encrypt-password` 加密仓库密码，写入 `{...}` 形式。
- CI 发布时用流水线凭据变量注入，避免落盘。

### 4.3 发布命令

填好地址与凭据后，在 `cb-common-demo` 根目录执行：

```powershell
# 发布当前 1.0.0-SNAPSHOT（自动进入 snapshots 仓库，可重复部署覆盖）
mvn -s settings-nexus.xml clean deploy

# 也可不改 pom，用命令行临时覆盖 Nexus 地址
mvn -s settings-nexus.xml clean deploy `
  -Dcb.nexus.releases.url=http://nexus.example.com/repository/maven-releases/ `
  -Dcb.nexus.snapshots.url=http://nexus.example.com/repository/maven-snapshots/
```

正式发布流程：

1. 把版本从 `1.0.0-SNAPSHOT` 改为 `1.0.0`（父 POM、BOM、各模块、`cb-common.version` 一并改）；
2. `mvn -s settings-nexus.xml clean deploy`，正式版进入 **releases** 仓库（通常禁止重复部署）；
3. 打 Git tag `v1.0.0`，写 CHANGELOG；
4. 后续开发再切回 `1.0.1-SNAPSHOT`。

> `cb-common-sample` 已设置 `maven.deploy.skip=true`，`mvn deploy` 时不会上传示例 fat jar。

### 4.4 Nexus 仓库规划建议

| 仓库 | 类型 | 策略 | 用途 |
|---|---|---|---|
| `maven-snapshots` | hosted | 允许重复部署 | 日常 `x.y.z-SNAPSHOT` |
| `maven-releases` | hosted | 禁止重复部署 | 正式版本 `x.y.z` |
| `maven-public` | group | 聚合 releases + snapshots + central 代理 | 给业务项目统一拉取地址 |

业务项目的 `settings.xml` 可把 `mirrorOf` 设为 `*` 指向 `maven-public`，即可同时拉到内部制品与第三方依赖。

```mermaid
flowchart LR
    SNAP["maven-snapshots<br/>hosted · 允许重复部署"]
    RELX["maven-releases<br/>hosted · 禁止重复部署"]
    CENTRAL["central 代理仓库"]
    GROUP["maven-public · group<br/>聚合 releases + snapshots + central"]
    BIZ["业务项目<br/>mirrorOf=* 拉取 public"]
    SNAP --> GROUP
    RELX --> GROUP
    CENTRAL --> GROUP
    GROUP --> BIZ
```

### 4.5 常见发布问题

| 现象 | 原因与处理 |
|---|---|
| `401 Unauthorized` / `403 Forbidden` | `<server><id>` 与 pom 不一致、账号密码错误，或账号无 deploy 权限 |
| `409 Repository does not allow updating assets` | releases 仓库禁止覆盖同名正式版，需递增版本号 |
| 制品没有上传 | 检查模块是否设了 `maven.deploy.skip=true`，或 `distributionManagement` 未生效 |
| 上传超时 / 连接失败 | 核对 Nexus 地址、网络、仓库是否为 hosted（不能用 group/proxy 作为部署目标） |
| 拉不到 SNAPSHOT | 业务项目需开启 snapshot 仓库（Nexus group 默认包含；Maven 可加 `<repositories>` 或用 mirror） |

---

## 5. 第三步：其他项目引用

### 5.1 推荐方式：import BOM + 依赖 starter（版本不写死）

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.1.3</version>
    <relativePath/>
</parent>

<dependencyManagement>
    <dependencies>
        <!-- 统一管理 com.cb 内部制品版本 -->
        <dependency>
            <groupId>com.cb</groupId>
            <artifactId>cb-common-dependencies</artifactId>
            <version>1.0.0-SNAPSHOT</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <!-- 引入即自动装配，无需 @ComponentScan 扫描 com.cb.common -->
    <dependency>
        <groupId>com.cb</groupId>
        <artifactId>cb-common-starter</artifactId>
    </dependency>

    <!-- 按需引入 starter 中为 optional 的能力依赖（见 5.3） -->
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-websocket</artifactId></dependency>
    <dependency><groupId>org.aspectj</groupId><artifactId>aspectjweaver</artifactId></dependency>
</dependencies>
```

### 5.2 直接写坐标（不 import BOM）

若不使用 BOM，可直接指定版本：

```xml
<dependency>
    <groupId>com.cb</groupId>
    <artifactId>cb-common-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

### 5.3 optional 依赖必须由消费者按需引入

starter 把以下框架依赖标记为 `optional`，**不会传递**给宿主，以避免强制绑定技术栈：

| starter 能力 | 消费者需额外引入 | 说明 |
|---|---|---|
| HTTP Filter / HTTP 访问日志 | `spring-boot-starter-web` | 提供 Servlet、Spring MVC |
| Controller / Service AOP 切面 | `org.aspectj:aspectjweaver` | SB4 已移除 `spring-boot-starter-aop` 聚合 starter，直接用 aspectjweaver（版本由 BOM 管理） |
| WebSocket  trace 装饰 | `spring-boot-starter-websocket` | 提供 `spring-websocket` / `spring-messaging` |
| 日志实现 | `spring-boot-starter-logging` | 通常由 `spring-boot-starter-web` 传递引入 |

> 缺某类依赖时，starter 中对应的嵌套 `@Configuration` 会因 `@ConditionalOnClass` 自动回退，不会导致启动失败。

### 5.4 配置项与 IDE 提示

所有配置前缀为 `cb.common.log.*`，均有默认值（零配置可用）；starter 已生成 `spring-configuration-metadata.json`，IDE 会自动补全与悬停说明。常用项：

| 配置键 | 默认值 | 说明 |
|---|---|---|
| `cb.common.log.enabled` | `true` | 总开关 |
| `cb.common.log.trace.enabled` | `true` | traceId 解析 / MDC / 响应头 |
| `cb.common.log.trace.header-name` | `X-Trace-Id` | 透传与回写的请求头名 |
| `cb.common.log.trace.response-header` | `true` | 是否回写响应头 |
| `cb.common.log.trace.use-project-trace-id` | `false` | 是否优先复用宿主 MDC 已有 traceId |
| `cb.common.log.trace.max-length` | `256` | 透传 traceId 最大长度，超长截断 |
| `cb.common.log.http.enabled` | `true` | HTTP 访问日志 |
| `cb.common.log.http.slow-threshold-ms` | `1000` | 慢请求告警阈值 |
| `cb.common.log.service.enabled` | `true` | Service 切面日志 |
| `cb.common.log.service.log-args/log-result` | `true` | 是否记录入参 / 出参 |
| `cb.common.log.websocket.enabled` | `true` | WebSocket 消息级日志 |
| `cb.common.log.websocket.max-payload-length` | `4096` | 载荷截断长度 |

### 5.5 为什么不需要扫描 starter 包

starter 通过 jar 内 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 被 Spring Boot 启动时读取并加载自动配置类，因此消费者**不需要** `@ComponentScan("com.cb.common")`，也不要为了它去扩大 `@SpringBootApplication(scanBasePackages=...)`。是否装配由 `@ConditionalOnClass` / `@ConditionalOnProperty` / `@ConditionalOnMissingBean` 决定。


---

## 6. 独立消费者 demo（已实测通过）

### 6.1 位置与依赖关系

独立工程位于 `项目基础包建设/cb-common-consumer-demo/`，与 `cb-common-demo` 平级。它**不继承** `cb-common-demo-parent`、**不依赖** starter 源码，只通过坐标从本地仓库 / Nexus 解析制品。

```mermaid
graph TD
    subgraph 本地仓库["~/.m2/repository/com/cb"]
        BOM["cb-common-dependencies<br/>1.0.0-SNAPSHOT (pom)"]
        CORE["cb-common-core<br/>1.0.0-SNAPSHOT (jar)"]
        ST["cb-common-starter<br/>1.0.0-SNAPSHOT (jar)"]
    end
    CONSUMER["cb-common-consumer-demo<br/>独立 Spring Boot 4.1.3 应用"] -->|import BOM| BOM
    CONSUMER -->|依赖 starter| ST
    ST -->|compile 传递| CORE
    CONSUMER -. optional 显式引入 .-> WEB["spring-boot-starter-web"]
    CONSUMER -. optional 显式引入 .-> WS["spring-boot-starter-websocket"]
    CONSUMER -. optional 显式引入 .-> AOP["aspectjweaver"]
```

### 6.2 与源码工程的区别

| 维度 | `cb-common-demo` | `cb-common-consumer-demo` |
|---|---|---|
| 角色 | starter 源码 / 构建工程 | 外部业务项目（引用方） |
| parent | `cb-common-demo-parent` | `spring-boot-starter-parent:4.1.3` |
| 对 starter 的依赖 | 同 reactor 模块源码 | 仅 Maven 坐标（本地仓库 / Nexus） |
| 用途 | 开发、测试、发布 | 验证“安装 / 发布后能否被外部引用” |
| 端口 | 8080 | 8081（错开便于同时启动） |

### 6.3 复现步骤

```powershell
# 1) 先把 starter 安装到本地仓库（在 cb-common-demo 目录）
mvn -s settings.xml clean install

# 2) 进入独立消费者，跑测试
cd ..\cb-common-consumer-demo
mvn -s settings.xml clean test

# 3) 打包并运行
mvn -s settings.xml package -DskipTests
java -jar target\cb-common-consumer-demo-1.0.0-SNAPSHOT.jar
```

### 6.4 实测结果（2026-12-13，SB 4.1.3 / JDK 21）

**单元 / 切片测试**：`mvn clean test` → `Tests run: 4, Failures: 0, Errors: 0`。其中 `starterAutoConfigurationBeansAreRegistered` 直接断言 `TraceContextManager`、`TraceIdFilter` 等 Bean 已由自动配置注册，证明“只引坐标、不写扫描”即可装配。

**真实 HTTP（端口 8081）**：

| 请求 | 结果 |
|---|---|
| `GET /consumer/hello?name=Benson`（无 header） | 200，自动生成并回写 `X-Trace-Id=d2e121e17214444daa0878bfa66ad098` |
| `GET /consumer/hello?name=world`（带 `X-Trace-Id: consumer-fixed-001`） | 200，响应头原样回写 `consumer-fixed-001` |
| `POST /consumer/echo` | 200，自动生成 traceId，返回 `{"data":"consumer-echo:hi","code":0}` |

服务端日志中同一请求的 `CONTROLLER_LOG` → `SERVICE_LOG` → `HTTP_ACCESS` 共享同一 traceId，spanId 各自独立。

**真实 WebSocket（`ws://localhost:8081/ws/consumer`）**：

- 握手返回 `101`，透传 `X-Trace-Id=consumer-ws-002`；
- 发送 `hello-ws` 收到回显 `consumer received: hello-ws`；
- 连接建立 / 入站消息 / 关闭分别生成独立 spanId，共享连接级 traceId；
- 正常以 `1000` 关闭。

> 消费者源码、`pom.xml`、`settings.xml`、`README.md` 已随 `cb-common-consumer-demo.zip` 一并交付，可直接解压复现。

---

## 7. 版本升级与多版本

- **SNAPSHOT 日常迭代**：starter 每次 `mvn deploy` 覆盖同名 SNAPSHOT；消费者构建时加 `-U` 强制拉取最新：`mvn -U clean test`。
- **正式版升级**：starter 发布 `1.0.0` 后，消费者把 `cb-common.version`（BOM）或直接依赖版本改为 `1.0.0` 即可。
- **Spring Boot 基线**：当前推荐单基线 SB 4.1.x + JDK 21；若存量系统仍在 SB2/javax 或 SB3/jakarta，需走独立 starter / 分支双轨，详见《cb-common-springboot升级与多版本兼容方案.md》。
- **升级 starter 内部依赖**：统一在 `cb-common-dependencies` BOM 收敛版本，避免在各业务项目里散落版本号。

---

## 8. 发布前 Checklist

**构建与测试**

- [ ] `mvn -s settings.xml clean test` 全绿（core / starter / sample）
- [ ] starter jar 内含 `AutoConfiguration.imports` 与两个 `*-metadata` 文件
- [ ] 本地仓库 `com/cb` 下无 `cb-common-sample`（skip 生效）

**Nexus 发布**

- [ ] 版本号正确：迭代用 `x.y.z-SNAPSHOT`，正式版用 `x.y.z`
- [ ] 父 POM `distributionManagement` 地址为真实 Nexus，且 `<id>` 与 `settings-nexus.xml` 的 `<server><id>` 一致
- [ ] 凭据已配置，且明文密码未提交 Git（优先 `~/.m2/settings.xml` 或 CI 变量 / 加密）
- [ ] `mvn -s settings-nexus.xml clean deploy` 成功，Nexus 对应仓库可见制品
- [ ] 正式版发布后打 Git tag 并更新 CHANGELOG

**外部引用验证**

- [ ] 用独立消费者（非 reactor）从本地仓库 / Nexus 解析成功
- [ ] 消费者 `mvn clean test` 全绿，HTTP / WS 端到端验证通过
- [ ] 消费者按需引入了 web / websocket / aspectjweaver 等 optional 能力依赖
- [ ] README / 配置项表 / 兼容矩阵已同步更新

---

## 9. 参考资料

**官方文档**

- Spring Boot 4.1《Creating Your Own Auto-configuration》：<https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html>
- Spring Boot《Configuration Metadata》：<https://docs.spring.io/spring-boot/reference/configuration/metadata.html>
- Apache Maven Deploy Plugin：<https://maven.apache.org/plugins/maven-deploy-plugin/>
- Sonatype Nexus Repository 文档（hosted / group 仓库与部署凭据）：<https://help.sonatype.com/repomanager3>

**本项目内部资料**

- 《Spring-Boot-Starter最佳实践.md》
- 《cb-common-springboot升级与多版本兼容方案.md》
- 《cb-common-starter-参考导读与落地方案.md》
- 《新增15个GitHub参考库对照说明.md》
- `cb-common-demo/README.md`（starter 工程说明与 SB4.1 踩坑）
- `cb-common-consumer-demo/README.md`（独立消费者复现步骤）