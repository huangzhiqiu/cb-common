# cb-common 包 Spring Boot 升级与多版本兼容方案

> 项目：项目基础包建设（`cb-common-starter` 及后续 `cb-cbol-*` 业务 Starter）
> 整理日期：2026-12-12
> 目标：common 包要频繁跟随 Spring Boot 升级，同时保证下游 CB 应用升级不炸、多版本共存可控
>
> 后续追问与落地：能否“专门写一个 starter 做升级”见 [cb-common-SpringBoot升级专用Starter方案对比.md](cb-common-SpringBoot升级专用Starter方案对比.md)；推荐的「版本基座父 POM + Enforcer 守门 + starter 运行时版本守卫」落地设计见 [cb-common-SpringBoot版本基座实施方案.md](cb-common-SpringBoot版本基座实施方案.md)。

---

## 0. 结论先行（推荐）

先区分两个不同的诉求，方案不一样：

| 诉求 | 含义 | 对应策略 |
|---|---|---|
| 纵向：common 自己跟 SB 升级 | common 仓库主动跟进 SB 补丁/小版本/大版本 | 单基线 + BOM + CI 矩阵 + 升级 SOP（§3） |
| 横向：common 被多个不同 SB 版本的应用依赖 | 老应用还在 SB2/3，新应用在 SB4 | core 纯逻辑 + 多版本适配 Starter（§4）或分支维护 |

结合你们现状（JDK21 + Spring Boot 4.1，CB 应用为新建 Chat Tool 体系），推荐：

1. 主线只支持一个基线：Spring Boot 4.1.x（JDK21，Jakarta EE 11），CI 同时验证 4.2.x；不要现在就背 SB2/3 兼容包袱——SB 2.7 / 3.5 的 OSS 支持均已结束（见 §1），维护双栈收益低、成本高。
2. 结构上现在就按"core 纯逻辑 + starter 容器适配"分层，但制品先只发布 SB4 一个 Starter。未来若真有无法升级的老应用，只需新增 spring-boot3-starter / spring-boot2-starter 适配模块，核心逻辑不重写（Archimedes 已验证此模式，见 §4）。
3. 版本治理靠 BOM + SemVer + 兼容矩阵：common 不反向锁死宿主的 SB 版本，所有 spring/jakarta 依赖 optional=true，让下游用自己的 SB 版本。
4. 升级靠流水线而非人肉：Renovate 自动提补丁 PR、CI 多版本矩阵、japicmp 做 API 兼容检查、大版本用 OpenRewrite + properties-migrator 机械迁移 + 灰度。

> 一句话：单基线快跑 + 分层预留多版本能力 + 流水线兜底，而不是一开始就做双 Starter。

---

## 1. 先看清现状：Spring Boot 版本时间线（2026-12）

数据来源：Spring 官方 API / endoflife.date（截至 2026-12-12）。

| SB 版本 | 首发 | OSS 支持结束 | 商业支持结束 | 最新补丁 | 对 common 的建议 |
|---|---|---|---|---|---|
| 4.2 | 2026-11 | 2027-12-31 | 2028-12-31 | 4.2.0 | 刚发布，CI 可并行验证，生产观察 1~2 个补丁后跟进 |
| 4.1 | 2026-06 | 2027-07-31 | 2028-07-31 | 4.1.3 | 当前主线基线（eap 用 4.1.2，建议升到 4.1.3） |
| 4.0 | 2025-11 | 2026-12-31（约 3 周后结束） | 2027-12-31 | 4.0.10 | 不建议新立项使用，直接上 4.1 |
| 3.5 | 2025-05 | 2026-06-30（已结束） | 2032-06-30 | 3.5.16 | 仅商业支持；无商业合同不建议兼容 |
| 3.4 / 3.3 | 2024 | 已结束 | 2026 年内陆续结束 | — | 不兼容 |
| 2.7 | 2022-05 | 2023-06（已结束） | 商业延长至 2029 | — | javax 时代，仅存量老系统过渡 |

### Spring Boot 4.x 关键变化（影响 common 包）

- 基线：JDK 17 最低（推荐 21 LTS，可上 25）；Spring Framework 7；Jakarta EE 11（Servlet 6.1、Tomcat 11、Hibernate ORM 7、Bean Validation 3.1、JUnit 6、Kotlin 2.3）。
- Jackson 3：包名 tools.jackson.*，spring-boot-starter-json 默认用 Jackson 3；Jackson 2 自动配置已弃用、未来 4.x 移除；BOM 属性由 jackson-bom.version（Jackson 3）与 jackson-2-bom.version（Jackson 2）分开管理。
- 测试：@MockBean / @SpyBean 被 Spring Framework 的 @MockitoBean / @MockitoSpyBean 取代；@SpringBootTest 不再自动装配 MockMvc/WebClient/TestRestTemplate，需显式 @AutoConfigureMockMvc 等。
- 模块化：Spring Boot 代码库完整模块化；自动配置仍走 META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports。
- 升级路径：官方建议先升到 3.5 清掉弃用项（编译器还会警告），再跨到 4.0；4.1 又移除了 4.0 中弃用的 API。

> 对 common 的直接影响：javax 包袱可以彻底丢掉（统一 jakarta）；测试代码里的 MockBean 要换；不要依赖 SB 内部不稳定类，只依赖稳定的 spring-* / jakarta.* API。

---

## 2. 三种兼容策略对比与决策

| 策略 | 做法 | 优点 | 缺点 | 适用场景 |
|---|---|---|---|---|
| A. 单基线 + BOM + 流水线（推荐） | 只支持 SB4.1/4.2 + JDK21，BOM 统一版本，CI 矩阵 + 升级 SOP | 最简单、维护成本最低、升级快、无 javax/jakarta 双栈 | 无法服务 SB2/3 老应用 | 所有 CB 应用都能统一到 SB4（你们当前情况） |
| B. core + 多版本 Starter | core 纯逻辑；boot2-starter(javax/SB2.7)、boot3-starter(jakarta/SB3.x)、boot4-starter 薄适配 | 核心逻辑复用，老应用可接入；版本隔离干净 | 要维护多套适配与 CI 矩阵；长期有 EOL 包袱 | 存在短期无法升级的 SB2/3 应用，且要长期共存 |
| C. 分支维护 | main 跟 SB4，release/3.x 分支维护 SB3.5（eap 即 dev/boot4 双分支） | 大版本差异大时最省心，适配代码可各自演进 | 核心 bugfix 要双分支 cherry-pick，易漏；分支多了混乱 | 老版本与新版本差异极大、适配层无法共用 |
| D. 单模块条件装配/反射双适配（不推荐） | 一个 jar 里用 @ConditionalOnClass + 反射同时兼容 javax/jakarta | 制品少 | 同一编译单元不能同时引用 javax/jakarta 类，需隔离源码/反射，复杂易错，测试矩阵大 | 仅适合极小型工具库 |
| E. Maven profile/classifier 出多版本 jar（不推荐） | 同一源码按 profile 切依赖与源码目录，产出 xxx-boot2/xxx-boot3 | 单仓库多制品 | 构建/发布/CI 复杂，IDE 体验差 | 历史遗留，新库不建议 |

### 决策树

```mermaid
flowchart TD
    Q1{"是否存在短期无法升级到 SB4 的应用？"} -->|否，全部 SB4/JDK21| A["策略 A：单基线 SB4.1/4.2 + BOM + 流水线<br/>结构预留 core/starter 分层"]
    Q1 -->|是| Q2{"老应用数量与维护周期？"}
    Q2 -->|少量、过渡 1 个版本周期| B["策略 B：core + boot3/boot2 适配 Starter<br/>明确 EOL 与淘汰计划"]
    Q2 -->|差异极大、长期并行| C["策略 C：分支维护（main=SB4，release/3.x=SB3.5）"]
    A --> R["CI 矩阵 + Renovate + japicmp + 升级 SOP（§3.5/§3.6）"]
    B --> R
    C --> R
```

> 建议：现在按 A 落地，但包结构按 B 的分层写（core 不碰容器 API，starter 做适配）。这样未来切到 B 只是"加模块"，不是"重写"。

---

## 3. 策略 A 落地：单基线 + BOM + 升级流水线

### 3.1 版本基线与 BOM 设计

版本属性（父 POM）：

```xml
<properties>
    <java.version>21</java.version>
    <maven.compiler.release>21</maven.compiler.release>
    <!-- 主线基线；CI 用 -Dspring-boot.version=4.2.0 验证新版 -->
    <spring-boot.version>4.1.3</spring-boot.version>
    <cb-common.version>1.0.0-SNAPSHOT</cb-common.version>
    <flatten-maven-plugin.version>1.7.2</flatten-maven-plugin.version>
    <maven-compiler-plugin.version>3.14.0</maven-compiler-plugin.version>
    <maven-surefire-plugin.version>3.5.3</maven-surefire-plugin.version>
</properties>
```

BOM 模块 cb-common-dependencies（发布给下游）：

- 只管理 com.cb:* 内部制品版本 + 少数必须对齐的三方库；
- 不要强制 import 某个 SB BOM 去锁死宿主。下游应用自己的 SB parent / 第一个 import spring-boot-dependencies 优先，common 只声明"最低支持 SB 4.1"；
- common 仓库内部的父 POM 可以 import spring-boot-dependencies（用 ${spring-boot.version}），保证编译/测试可复现。

```xml
<!-- cb-common-dependencies/pom.xml：只管内部版本，不反向锁宿主 SB -->
<project>
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.cb</groupId>
  <artifactId>cb-common-dependencies</artifactId>
  <version>${cb-common.version}</version>
  <packaging>pom</packaging>
  <dependencyManagement>
    <dependencies>
      <dependency><groupId>com.cb</groupId><artifactId>cb-common-core</artifactId><version>${cb-common.version}</version></dependency>
      <dependency><groupId>com.cb</groupId><artifactId>cb-common-starter</artifactId><version>${cb-common.version}</version></dependency>
      <!-- 仅在确实需要统一的三方库时在此声明，例如 caffeine -->
    </dependencies>
  </dependencyManagement>
</project>
```

下游 CB 应用接入方式（推荐）：

```xml
<dependencyManagement>
  <dependencies>
    <!-- 1) 宿主自己的 SB BOM 放最前，优先级最高 -->
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-dependencies</artifactId>
      <version>${spring-boot.version}</version>
      <type>pom</type><scope>import</scope>
    </dependency>
    <!-- 2) 再引入 cb BOM 管内部制品 -->
    <dependency>
      <groupId>com.cb</groupId>
      <artifactId>cb-common-dependencies</artifactId>
      <version>1.0.0</version>
      <type>pom</type><scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>

<dependencies>
  <dependency><groupId>com.cb</groupId><artifactId>cb-common-starter</artifactId></dependency>
</dependencies>
```

```mermaid
flowchart TD
    subgraph DOWN["下游 CB 应用 dependencyManagement"]
        B1["① 宿主自己的 spring-boot-dependencies<br/>优先级最高，决定框架 / SB 版本"]
        B2["② cb-common-dependencies BOM<br/>只管 com.cb:* 内部制品版本"]
    end
    B1 --> B2
    B2 --> DEP["引入 com.cb:cb-common-starter<br/>容器依赖 optional，由宿主提供"]
```

### 3.2 模块结构（现在就分层，未来可平滑拆多版本）

```text
cb-common（父 POM，packaging=pom，${cb-common.version}）
├── cb-common-dependencies        # BOM：内部制品版本（不锁宿主 SB）
├── cb-common-core                # 纯 Java：trace 解析/MDC Scope/脱敏/模型/工具，零 spring-web/servlet 依赖
└── cb-common-starter             # SB4/jakarta 适配 + 自动装配（日志切面、traceId、WebSocket）
    └── src/main/java/com/cb/common/log/
        ├── trace/                # 纯逻辑（可放 core，也可放 starter 内但不依赖 servlet）
        ├── web/                  # jakarta Filter、body wrapper
        ├── aspect/               # Controller/Service AOP
        ├── websocket/            # HandshakeInterceptor、HandlerDecorator、ChannelInterceptor
        └── autoconfigure/        # @AutoConfiguration + @EnableConfigurationProperties
    └── src/main/resources/META-INF/spring/
        └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
```

分层原则：core 不 import 任何 jakarta.servlet / org.springframework.web 类型；所有容器相关代码放 starter。这样未来加 cb-common-springboot3-starter 时，core 直接复用。

```mermaid
flowchart TD
    CORE["cb-common-core<br/>纯 Java：trace 解析 / MDC Scope / 脱敏 / 模型 / 工具<br/>不 import jakarta.servlet / spring-web / AOP"]
    STAR["cb-common-starter<br/>SB4 / jakarta 适配 + 自动装配<br/>Filter / AOP / WebSocket 切面"]
    STAR -->|compile 传递| CORE
    STAR -. optional 容器依赖 .-> WEB["spring-web / websocket / servlet / AOP"]
    WEB -. 不传递，由宿主提供 .-> HOST["宿主应用"]
```

### 3.3 Starter 依赖与自动装配规范（升级友好的关键）

所有容器/框架依赖必须 optional=true（参考 Archimedes 实证），由宿主应用提供，避免 common 把某个 SB 版本强制传递下去：

```xml
<dependencies>
  <dependency><groupId>com.cb</groupId><artifactId>cb-common-core</artifactId><version>${project.version}</version></dependency>

  <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-autoconfigure</artifactId><optional>true</optional></dependency>
  <dependency><groupId>org.springframework</groupId><artifactId>spring-webmvc</artifactId><optional>true</optional></dependency>
  <dependency><groupId>org.springframework</groupId><artifactId>spring-websocket</artifactId><optional>true</optional></dependency>
  <dependency><groupId>org.springframework</groupId><artifactId>spring-messaging</artifactId><optional>true</optional></dependency>
  <dependency><groupId>jakarta.servlet</groupId><artifactId>jakarta.servlet-api</artifactId><optional>true</optional></dependency>

  <!-- 仅测试需要，不传递 -->
  <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId><scope>test</scope></dependency>
  <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-websocket</artifactId><scope>test</scope></dependency>
  <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-test</artifactId><scope>test</scope></dependency>
</dependencies>
```

自动装配类规范：

```java
@AutoConfiguration
@EnableConfigurationProperties(CbCommonLogProperties.class)
@ConditionalOnProperty(prefix = "cb.common.log", name = "enabled", havingValue = "true", matchIfMissing = true)
public class CbCommonLogAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(name = "jakarta.servlet.Filter")
    public TraceIdFilter traceIdFilter(TraceContextManager manager, CbCommonLogProperties props) {
        return new TraceIdFilter(manager, props);
    }
}
```

- 用 @ConditionalOnClass / @ConditionalOnWebApplication / @ConditionalOnProperty 保证"引入即生效、可开关、缺类不炸"；
- 对外只暴露稳定的 com.cb.common.* 公共 API（注解、配置 key、工具类），内部实现可随升级重构；
- 配置全部走 @ConfigurationProperties，不硬编码；
- 只依赖稳定的 spring-* / jakarta.* API，不碰 SB 内部类（org.springframework.boot.* 里非 autoconfigure 的内部实现），降低小版本升级时的 API 变动风险。

### 3.4 语义化版本与兼容矩阵

- common 制品版本用 SemVer：MAJOR.MINOR.PATCH；
  - PATCH：bugfix、不改变公共 API；
  - MINOR：向后兼容的新能力（新注解/新配置项）；
  - MAJOR：不兼容的公共 API 变更，或最低支持的 SB 大版本上移（如 1.x 支持 SB4，2.x 只支持 SB5）。
- common 版本与 SB 版本解耦：不要把 SB 版本写进 common 版本号；用兼容矩阵声明。
- 每个 release 在 README / 文档维护矩阵（参考 Spring Initializr 的 compatibilityRange 思路）：

| cb-common | 最低 SB | 已验证 SB | JDK | 制品 | 状态 |
|---|---|---|---|---|---|
| 1.0.x | 4.1 | 4.1.3 / 4.2.0 | 21 | cb-common-starter（jakarta） | 当前主线 |
| 1.x 兼容线（可选） | 3.5 | 3.5.x | 17/21 | cb-common-springboot3-starter | 仅在有老应用时启用，随 3.5 商业支持周期 |
| 0.x（不建议） | 2.7 | 2.7.18 | 8/17 | cb-common-springboot2-starter | EOL 候选，只做过渡 |

---

### 3.5 升级流水线（解决"经常升级"）

```mermaid
flowchart LR
    R["Renovate / Dependabot<br/>提补丁 / 小版本 PR"] --> CI["CI 多版本矩阵<br/>4.1.x / 4.2.x × JDK21"]
    CI --> API["japicmp / Revapi<br/>公共 API 兼容检查"]
    API --> T["装配切片 + 最小 sample 冒烟"]
    T --> REL["发布 SNAPSHOT / Release<br/>更新兼容矩阵"]
```

（1）依赖机器人：Renovate（推荐）或 Dependabot。renovate.json 示例（SB 补丁自动合并，minor/major 人工评审）：

```json
{
  "$schema": "https://docs.renovatebot.com/renovate-schema.json",
  "extends": ["config:recommended", ":dependencyDashboard", ":semanticCommits"],
  "packageRules": [
    {
      "matchManagers": ["maven"],
      "matchPackageNames": ["org.springframework.boot:**", "org.springframework:**", "jakarta.**:**"],
      "groupName": "spring-boot-ecosystem",
      "automerge": false
    },
    { "matchUpdateTypes": ["patch"], "automerge": true, "automergeType": "pr" },
    { "matchUpdateTypes": ["minor", "major"], "automerge": false }
  ]
}
```

（2）CI 多版本矩阵（GitHub Actions 示例，矩阵取值为 GitHub 表达式）：

```yaml
name: ci
on: [push, pull_request]
jobs:
  verify:
    runs-on: ubuntu-latest
    strategy:
      fail-fast: false
      matrix:
        java: [21]
        spring-boot: [4.1.3, 4.2.0]
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: ${{ matrix.java }} }
      - name: Build & verify (SB ${{ matrix.spring-boot }})
        run: mvn -B verify -Dspring-boot.version=${{ matrix.spring-boot }}
```

父 POM 用 `<spring-boot.version>4.1.3</spring-boot.version>` 作为默认值，命令行 -Dspring-boot.version=... 可覆盖，从而同一套代码跑多版本。

（3）API 兼容性检查（防止升级时破坏下游）。用 japicmp（Maven 插件）或 Revapi 对比上一 release 的公共 API，MAJOR 版本前强制零破坏性变更（或显式记录迁移说明）。oldVersion 填当前上一个已发布版本，例如 1.0.0：

```xml
<plugin>
  <groupId>com.github.siom79.japicmp</groupId>
  <artifactId>japicmp-maven-plugin</artifactId>
  <version>0.23.1</version>
  <configuration>
    <oldVersion><dependency>
      <groupId>com.cb</groupId><artifactId>cb-common-starter</artifactId>
      <version>1.0.0</version>
    </dependency></oldVersion>
    <onlyModified>true</onlyModified>
    <failOnModification>true</failOnModification>
    <ignoreMissingClasses>true</ignoreMissingClasses>
  </configuration>
</plugin>
```

（4）自动装配与冒烟测试：

- 用 ApplicationContextRunner 做切片测试：验证不同 SB 版本下 AutoConfiguration 装配、@ConditionalOnProperty 开关、缺类降级；
- 每个 SB 版本维护一个最小 sample 应用（引 starter + MockMvc + WebSocket 测试）做端到端冒烟；
- 测试覆盖：traceId 解析/清理、HTTP/Service/WebSocket 切面、脱敏、跨线程透传。

（5）发布：内部 Nexus 或 Maven Central；参考 log-record 配置 source/javadoc/GPG 签名；CI 打 tag 自动发布，SNAPSHOT 供下游提前验证。

### 3.6 大版本升级 SOP（如 4.x → 5.x）

```mermaid
flowchart TD
    S1["1. 读官方迁移指南 + release notes，拉分支"] --> S2["2. 升到当前大版本末版，清掉 deprecated 警告"]
    S2 --> S3["3. OpenRewrite recipe 机械迁移"]
    S3 --> S4["4. properties-migrator 清配置，报告清零后移除"]
    S4 --> S5["5. CI 矩阵 + 全量测试 + japicmp，小步提交"]
    S5 --> S6["6. 选 1 个非核心应用灰度验证"]
    S6 --> S7["7. 分批全量，更新兼容矩阵与文档"]
```

1. 读官方迁移指南 + release notes（Spring Boot 官方 Upgrading Spring Boot 与项目 wiki），先在分支上操作；
2. 先清弃用：跨大版本前先升到当前大版本最后一个小版本（如 4.x 末版），按编译器警告清掉 deprecated API；
3. OpenRewrite 机械迁移（3.x→4.0 用 org.openrewrite.java.spring.boot4.UpgradeSpringBoot_4_0，含 Spring Framework 7 / Security 7 / Cloud 2025.1 / 测试注解 / 配置属性 / 模块化 starter）：

```bash
mvn -U org.openrewrite.maven:rewrite-maven-plugin:run \
  -Drewrite.recipeArtifactCoordinates=org.openrewrite.recipe:rewrite-spring:RELEASE \
  -Drewrite.activeRecipes=org.openrewrite.java.spring.boot4.UpgradeSpringBoot_4_0
```

4. 配置属性迁移：加 spring-boot-properties-migrator（runtime）启动，按报告清理重命名/移除的配置，spring.properties.migrator.fail=on-warning 可让问题直接失败；迁移完移除该依赖；

5. 跑 CI 矩阵 + 全量测试 + japicmp，小步提交、逐块 review；
6. 灰度：先选 1 个非核心 CB 应用升级验证，观察日志/trace/WebSocket，再分批全量；
7. 升级完成后更新兼容矩阵与 README。

> 补丁/小版本（4.1.3→4.1.x、4.1→4.2）通常无破坏性变更，走 Renovate PR + CI 矩阵即可，不必走完整 SOP。

---

## 4. 若必须兼容老版本：策略 B（core + 多版本 Starter，Archimedes 实证）

当确实存在短期无法升级的 SB2.7/SB3.5 应用时，按 Archimedes 的成熟结构扩展：

```text
cb-common（父 POM，packaging=pom；不导入任何 SB BOM，只定义版本属性）
├── cb-common-core                        # 纯 Java，零 servlet/spring-web 依赖
├── cb-common-spring-boot2-starter       # SB2.7.18 + javax：Filter/Interceptor 薄壳 + spring.factories
├── cb-common-spring-boot3-starter       # SB3.5 / SB4.x + jakarta：薄壳 + AutoConfiguration.imports
└── cb-common-dependencies                # 给下游的 BOM（按目标 SB 提供对应 BOM 或分 BOM）
```

```mermaid
flowchart TD
    CORE["cb-common-core<br/>纯逻辑，零容器依赖，多版本复用"]
    B2["cb-common-spring-boot2-starter<br/>SB2.7 + javax 薄壳"]
    B3["cb-common-spring-boot3-starter<br/>SB3.5 / SB4.x + jakarta 薄壳"]
    B4["cb-common-spring-boot4-starter<br/>当前主线"]
    B2 --> CORE
    B3 --> CORE
    B4 --> CORE
    B2 -. 各模块独立 import 对应 SB BOM 隔离 .-> BOMX["版本互不污染"]
    B3 -.-> BOMX
    B4 -.-> BOMX
```

关键规则（来自 Archimedes 根 POM 注释与模块 POM）：

1. 父 POM 不导入任何 Spring Boot BOM，只定义 spring-boot2.version=2.7.18、spring-boot3.version=3.5.x、spring-boot4.version=4.1.3；注释明确："两套 BOM 必须按模块隔离，否则版本互相污染"。
2. 每个适配 starter 模块各自 import 对应版本的 spring-boot-dependencies：

```xml
<!-- cb-common-spring-boot3-starter/pom.xml 片段 -->
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-dependencies</artifactId>
      <version>${spring-boot3.version}</version>
      <type>pom</type><scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

3. core 提供纯逻辑（如 TraceContextManager / TraceScope / TraceIdGenerator），boot2/boot3 starter 各写一个容器薄壳（TraceIdFilter 分别用 javax.servlet / jakarta.servlet）委托 core；

4. 所有 spring-* / jakarta.* / javax.* 依赖 optional=true，test 作用域才引 starter；
5. 自动装配注册：boot2 用 META-INF/spring.factories（EnableAutoConfiguration=...），boot3/4 用 META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports；
6. CI 矩阵按适配层展开：boot2 跑 SB2.7.18 × JDK8/17；boot3 跑 SB3.5 × JDK17/21；boot4 跑 SB4.1/4.2 × JDK21；
7. 明确 EOL 与淘汰计划：SB2.7 / 3.5 的 OSS 支持均已结束，兼容线只做过渡，在兼容矩阵和 README 标注"计划于 X 版本后移除"，推动老应用升级，避免长期背双栈。

> 替代方案 C（分支维护，eap 模式）：main 跟 SB4，release/3.x 跟 SB3.5，适合适配层差异大、无法共用 core 的情况；代价是核心修复要双分支 cherry-pick。

---

## 5. 升级 Checklist（可直接贴到团队 Wiki）

补丁 / 小版本升级（如 4.1.3 → 4.1.4 / 4.2.0）：

- [ ] Renovate 自动提 PR，确认变更仅为依赖版本
- [ ] CI 矩阵（4.1.x / 4.2.x × JDK21）全绿
- [ ] ApplicationContextRunner 装配测试 + sample 冒烟通过
- [ ] japicmp 无意外公共 API 破坏
- [ ] 合并、打 tag、发布 SNAPSHOT/Release
- [ ] 下游 CB 应用升级 common 版本，跑回归

大版本升级（如 4.x → 5.x）：

- [ ] 读官方迁移指南 + release notes，列出影响清单
- [ ] 先升到当前大版本末版，清掉所有 deprecated 警告
- [ ] 新分支跑 OpenRewrite 迁移 recipe，小步提交、逐块 review
- [ ] 加 spring-boot-properties-migrator 启动清配置，报告清零后移除
- [ ] 处理测试注解迁移（@MockBean→@MockitoBean 等）、Jackson 3 / Jakarta 命名空间
- [ ] CI 矩阵 + 全量测试 + japicmp 通过
- [ ] 选 1 个非核心应用灰度，验证日志/trace/WebSocket/定时任务
- [ ] 分批全量，更新兼容矩阵与文档

---

## 6. 对 cb-common-starter 的具体落地建议

结合前面的日志/trace/WebSocket 需求，按本方案组织：

1. 现在就建 cb-common-core + cb-common-starter 两个模块（即使第一期只发 SB4）：trace 解析、TraceScope、脱敏、@LogOperation 等纯逻辑放 core；Filter/AOP/WebSocket 适配与自动装配放 starter。
2. starter 只依赖 SB4.1 体系（jakarta），所有容器依赖 optional；AutoConfiguration.imports 注册。
3. BOM 只管 com.cb:*，不锁宿主 SB；下游应用自己 import spring-boot-dependencies。
4. CI 先跑 4.1.3 + 4.2.0 双版本，把"经常升级"变成"机器人提 PR + 矩阵兜底"。
5. WebSocket 适配代码（握手拦截器 / HandlerDecorator / ChannelInterceptor）全部放 starter，core 只放 trace 上下文与 MDC 编排，未来若出 boot3 适配可直接复用。
6. 业务操作日志（@OperationLog + SpEL + DIFF）若要做，独立成 cb-common-operatelog-starter，同样遵守 optional + BOM + 矩阵，不与技术日志耦合。

---

## 7. 参考来源

- Spring Boot 4.0 发布公告（2025-11-20）：https://spring.io/blog/2025/11/20/spring-boot-4-0-0-available-now/
- Spring Boot 官方升级指南（含 properties-migrator）：https://docs.spring.io/spring-boot/4.2/upgrading.html
- Spring Boot 版本支持时间线（endoflife.date）：https://endoflife.date/spring-boot
- Spring 官方 generations API：https://api.spring.io/projects/spring-boot/generations
- Spring Boot 4 迁移要点（BellSoft）：https://bell-sw.com/blog/how-to-migrate-a-spring-boot-3-project-to-spring-boot-4
- OpenRewrite Spring Boot 4 迁移 recipe：https://github.com/openrewrite/rewrite-spring/blob/main/src/main/resources/META-INF/rewrite/spring-boot-40.yml
- Vaadin《Spring Boot 3.5→4 迁移 Playbook》：https://vaadin.com/blog/spring-boot-4-migration-playbook-for-teams-upgrading-from-3.5
- Spring Boot Starter 官方开发指南（starter 为空 jar、不引可选依赖）：https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.developing-auto-configuration
- 本地实证：02-参考资料/01-github参考/Archimedes（core + boot2/boot3 双 starter、模块级 BOM 隔离）、02-参考资料/01-github参考/log-record（core + 双版本 starter、Maven Central 发布）、02-参考资料/01-github参考/eap-common-boot4（BOM + 多 starter + 分支）

