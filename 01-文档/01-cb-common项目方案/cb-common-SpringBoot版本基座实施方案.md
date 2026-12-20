# cb-common Spring Boot 版本基座实施方案 —— 版本基座父 POM + Enforcer 守门 + starter 运行时版本守卫

> 所属项目：项目基础包建设（cb-common）
> 整理日期：2026-12-19
> 状态：**方案设计（待评审，未实施）** —— 本文定义目标架构、完整样例、接入方式与验收标准；代码改动尚未落盘
> 关联文档：[cb-common-SpringBoot升级专用Starter方案对比.md](cb-common-SpringBoot升级专用Starter方案对比.md)（为什么 jar starter 不能升级、方案对比） · [cb-common-springboot升级与多版本兼容方案.md](cb-common-springboot升级与多版本兼容方案.md)（总体策略/流水线） · [cb-common打包发布与引用指南.md](cb-common打包发布与引用指南.md)

---

## 0. 摘要

**目标**：把上一轮讨论确定的组合落成可实施设计，解决"Spring Boot 经常升级，common 包怎么跟、业务项目怎么升、旧项目怎么改造"：

| 交付件 | 形态 | 解决什么 |
|---|---|---|
| ① 版本基座父 POM `cb-spring-boot-parent` | `pom`（发布给业务 `<parent>`） | **真正的升级开关**：一处 `spring-boot.version` 管住 SB BOM、插件版本；业务升级只改一行（或一个属性） |
| ② Enforcer 守门（写在父 POM 里） | 构建插件（随 parent 继承） | 构建期硬拦截：Spring Boot 基线不合法、JDK 低于 21 直接 `BUILD FAILURE`，中文提示 |
| ③ starter 运行时版本守卫 `CbSpringBootVersionGuard` | 代码（放在 `cb-common-starter` 内） | 运行期软兜底：实际运行的 Spring Boot 低于最低基线时启动即失败，由 `FailureAnalyzer` 输出中文可行动报错；高于基线但未验证只告警 |

**非目标**（明确不做）：不修改业务方实际运行的 Spring Boot 版本（做不到，见《方案对比》§1）；不做跨大版本单 jar；不改动现有 starter 业务能力；不影响 acme 教学工程（它保持直接继承官方 `spring-boot-starter-parent`，作为官方最小骨架对照）。

**关键设计决策**：

| # | 决策点 | 选择 | 理由 |
|---|---|---|---|
| D1 | 升级开关放哪 | 构建期 `pom` 制品，而非 jar starter | 消费方 `dependencyManagement` 优先于传递依赖，jar 无法强拉版本 |
| D2 | 基座父 POM 用继承官方 parent 还是 import BOM | **import `spring-boot-dependencies:${spring-boot.version}`** | `spring-boot.version` 可被业务/CI 覆盖（已实测）；CI 多版本矩阵友好 |
| D3 | Enforcer 放哪 | 父 POM 的 `<build><plugins>` | 依赖 POM 的插件配置不被继承，只有 parent 才会；放 parent 才能覆盖全部子工程 |
| D4 | Guard 放哪 | 现有 `cb-common-starter` 内，`cb.common.guard.enabled` 可关 | 所有使用方开箱即得兜底；应急可关闭；独立模块会多一个依赖坐标 |
| D5 | 版本号 | 子工程 `com.cb:cb-spring-boot-parent` 版本与 SB 基线对齐（`4.1.3`） | 一眼看出对应 Spring Boot 版本；同基线的基座修订用四位 `4.1.3.1` |

---

## 1. 总体设计

### 1.1 分层与制品关系

```mermaid
flowchart TB
    subgraph BUILD["构建期（升级开关 + 硬守门）"]
        BP["com.cb:cb-spring-boot-parent:4.1.3<br/>pom · 版本对齐 SB 基线<br/>SB BOM import + pluginManagement + Enforcer"]
        BOM["com.cb:cb-common-dependencies<br/>pom · 只管 com.cb:* 内部版本"]
    end
    subgraph RUNTIME["运行期（能力 + 软守卫）"]
        ST["com.cb:cb-common-starter<br/>自动配置 + 启动版本守卫 Guard"]
        CORE["com.cb:cb-common-core<br/>纯 Java 内核"]
    end
    APP["业务工程（新项目 / 改造后的旧项目）"]
    APP -->|"parent 继承"| BP
    APP -->|"dependencyManagement import"| BOM
    APP -->|"dependency 坐标"| ST
    ST --> CORE
    ST -.->|"运行时读取真实版本<br/>SpringBootVersion.getVersion()"| SB["classpath 上的 Spring Boot"]
    BP -.->|"dependencyManagement import"| SBOFF["spring-boot-dependencies:${spring-boot.version}"]
```

> 三者**正交无环**：`cb-spring-boot-parent` 不 import `cb-common-dependencies`（后者本身构建依赖前者，反向引用会成环）；业务工程需要 `com.cb:*` 时自行 import `cb-common-dependencies`（与现状一致）。基座只负责 Spring Boot 基线，不引入任何运行期依赖。

### 1.2 目标工程布局（现状 → 目标）

```text
cb-common-two-projects/
├── cb-spring-boot-parent/        # 【新增】版本基座父 POM（独立 Maven 工程，packaging=pom）
│   ├── pom.xml
│   └── README.md
├── cb-common/                    # 库工程（构建父 POM 改为继承 cb-spring-boot-parent）
│   ├── pom.xml                   #   cb-common-starter-parent：parent = com.cb:cb-spring-boot-parent:4.1.3
│   ├── cb-common-dependencies/   #   BOM（不变）
│   ├── cb-common-core/           #   （不变）
│   └── cb-common-starter/        #   【新增】com.cb.common.guard.* + compatibility.properties + spring.factories
└── cb-common-demo/               # 消费工程（parent 改为 cb-spring-boot-parent，作为首个试点）
```

发布顺序（重要）：`cb-spring-boot-parent` 是其他工程的 parent，**必须先 install / deploy**；内部库工程 `cb-common` 的父 POM 依赖它；业务再引用它。

> 可运行原型示例（parent 方式，教学对照）：`02-参考资料/05-spring-boot-upgrade/` 下的 `upgrade-spring-boot-parent`（基座父 POM + Enforcer）、`upgrade-version-guard-starter`（运行时版本守卫）、`upgrade-version-guard-demo`（独立消费工程），已在本机 `mvn` 实测通过；坐标使用 `com.example.upgrade`，正式落地到 cb-common 时替换为 `com.cb`。

### 1.3 制品与版本策略

| 制品 | 坐标 | 打包 | 版本策略 | 职责 |
|---|---|---|---|---|
| 版本基座父 POM（新增） | `com.cb:cb-spring-boot-parent` | pom | 与 SB 基线对齐：`4.1.3`；仅基座配置修订用四位 `4.1.3.1` | SB BOM import、插件管理、Enforcer |
| 内部 BOM（现有） | `com.cb:cb-common-dependencies` | pom | SemVer `1.0.0-SNAPSHOT` → `1.0.0` | 管理 `com.cb:*` 内部制品版本（沿用《升级与多版本兼容方案》§3.1：不抢宿主 SB 版本） |
| 能力内核（现有） | `com.cb:cb-common-core` | jar | SemVer | 纯 Java，容器无关 |
| 能力 Starter（现有，加守卫） | `com.cb:cb-common-starter` | jar | SemVer | 自动配置 + trace/日志切面 + 运行时版本守卫 |
| （可选）迁移工具 | `cb-common-migration-tool` | jar / recipe | 随需 | OpenRewrite recipe、体检助手（不在本期范围） |

**兼容矩阵**（与《升级与多版本兼容方案》§3.4 一致，并在 starter 的 `compatibility.properties` 内置一份供守卫读取）：

| cb-spring-boot-parent | 最低 SB | 已验证 SB | JDK | cb-common-starter | 状态 |
|---|---|---|---|---|---|
| 4.1.3 | 4.1.0 | 4.1.3 / 4.2.0 | 21+ | 1.0.x | 当前主线 |
| 4.2.0（规划） | 4.2.0 | 4.2.x | 21+ | 1.x | 观察 1~2 个补丁后跟进 |

---

## 2. 版本基座父 POM `cb-spring-boot-parent` 设计

### 2.1 职责清单

| 区块 | 内容 | 说明 |
|---|---|---|
| `<properties>` | `spring-boot.version=4.1.3`、`java.version=21`、`maven.compiler.release`、编码、插件版本 | **唯一版本来源** |
| `<dependencyManagement>` | `import` `spring-boot-dependencies:${spring-boot.version}` | 管理所有 SB 生态依赖；子工程重定义属性即可覆盖（已实测） |
| `<pluginManagement>` | compiler / surefire / **spring-boot-maven-plugin（含 repackage execution）** / enforcer | import BOM 拿不到官方 parent 的插件配置，这里补齐 |
| `<build><plugins>` | maven-enforcer-plugin（含执行） | 放这里才会被全部子工程自动继承执行 |
| 不放入 | 任何 `<dependencies>`、业务 starter、Nexus 凭据 | 保持基座纯净，不锁宿主、不泄密（凭据放 `settings-nexus.xml` / CI Secret） |

### 2.2 参考 POM（完整样例）

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.cb</groupId>
    <artifactId>cb-spring-boot-parent</artifactId>
    <version>4.1.3</version>
    <packaging>pom</packaging>
    <name>cb-spring-boot-parent</name>
    <description>cb 版本基座父 POM：Spring Boot BOM 基线、插件管理与 Enforcer 版本守门（发布给业务工程继承）</description>

    <properties>
        <!-- 唯一版本来源：改这一行即切换 Spring Boot 基线；CI/业务可用 -Dspring-boot.version=... 或子工程 properties 覆盖 -->
        <spring-boot.version>4.1.3</spring-boot.version>

        <java.version>21</java.version>
        <maven.compiler.release>${java.version}</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>

        <!-- 插件版本集中在此，不散落到业务工程 -->
        <maven-compiler-plugin.version>3.15.0</maven-compiler-plugin.version>
        <maven-surefire-plugin.version>3.5.6</maven-surefire-plugin.version>
        <maven-enforcer-plugin.version>3.5.0</maven-enforcer-plugin.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <!-- 不继承 spring-boot-starter-parent，改为 import 官方 BOM：
                 业务子工程重定义 spring-boot.version 即可单独升级。
                 实测（2026-12-19）：覆盖为 4.2.0 后解析出 spring-boot-starter:4.2.0、spring-core:7.1.0。 -->
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>${spring-boot.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <build>
        <pluginManagement>
            <plugins>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-compiler-plugin</artifactId>
                    <version>${maven-compiler-plugin.version}</version>
                    <configuration>
                        <release>${maven.compiler.release}</release>
                        <!-- 保留方法参数名（Spring 6+ 绑定与日志友好），对齐官方 parent 的默认行为 -->
                        <parameters>true</parameters>
                    </configuration>
                </plugin>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-surefire-plugin</artifactId>
                    <version>${maven-surefire-plugin.version}</version>
                </plugin>
                <!-- 业务应用在 <build><plugins> 里只写 groupId:artifactId 即继承这里的版本与 repackage execution -->
                <plugin>
                    <groupId>org.springframework.boot</groupId>
                    <artifactId>spring-boot-maven-plugin</artifactId>
                    <version>${spring-boot.version}</version>
                    <executions>
                        <execution>
                            <id>repackage</id>
                            <goals>
                                <goal>repackage</goal>
                            </goals>
                        </execution>
                    </executions>
                </plugin>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-enforcer-plugin</artifactId>
                    <version>${maven-enforcer-plugin.version}</version>
                </plugin>
            </plugins>
        </pluginManagement>

        <!-- 放在 build/plugins：所有继承本 POM 的子工程自动执行（只在 pluginManagement 里不会自动跑） -->
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-enforcer-plugin</artifactId>
                <executions>
                    <execution>
                        <id>cb-enforce-spring-boot-baseline</id>
                        <goals>
                            <goal>enforce</goal>
                        </goals>
                        <configuration>
                            <rules>
                                <requireJavaVersion>
                                    <version>[21,)</version>
                                </requireJavaVersion>
                                <requireProperty>
                                    <property>spring-boot.version</property>
                                    <regex>^4\.(1|2)\.\d+([.\-].+)?$</regex>
                                    <regexMessage>cb 基座仅允许 Spring Boot 4.1.x / 4.2.x，当前 spring-boot.version=${spring-boot.version}。请升级到允许的基线，或改用对应的 cb 版本基座。</regexMessage>
                                </requireProperty>
                            </rules>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

> 说明：`spring-boot-maven-plugin` 的 `repackage` execution 只在业务工程声明了该插件时才生效；库工程（如 `cb-common-*`）不声明就不会把库打成 fat jar。发布 `cb-spring-boot-parent` 自身到 Nexus 的 `distributionManagement` 沿用现有 cb-common 的发布配置，不在本样例展开（见《cb-common打包发布与引用指南》）。

### 2.3 业务工程接入方式

**模式 A（推荐）：`<parent>` 继承基座 + import 内部 BOM**

```xml
<parent>
    <groupId>com.cb</groupId>
    <artifactId>cb-spring-boot-parent</artifactId>
    <version>4.1.3</version>
    <relativePath/>
</parent>

<artifactId>my-app</artifactId>

<dependencyManagement>
    <dependencies>
        <!-- 内部制品版本（com.cb:*）由 cb-common-dependencies 统一管理 -->
        <dependency>
            <groupId>com.cb</groupId>
            <artifactId>cb-common-dependencies</artifactId>
            <version>1.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>com.cb</groupId>
        <artifactId>cb-common-starter</artifactId>
        <!-- 版本由 cb-common-dependencies 管理 -->
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
        <!-- 版本由 cb-spring-boot-parent 里的 SB BOM 管理 -->
    </dependency>
</dependencies>

<build>
    <plugins>
        <!-- 只写坐标：版本与 repackage execution 继承自基座 pluginManagement -->
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
        </plugin>
    </plugins>
</build>
```

**模式 B：只升（或降）Spring Boot 小版本，不改 parent 版本**

```xml
<properties>
    <!-- 覆盖 cb-spring-boot-parent 默认的 4.1.3；Enforcer 白名单允许 4.1.x / 4.2.x -->
    <spring-boot.version>4.2.0</spring-boot.version>
</properties>
```

已实测：子工程覆盖 `spring-boot.version=4.2.0` 后，依赖树解析出 `spring-boot-starter:4.2.0`、`spring-core:7.1.0`。CI 也可 `mvn verify -Dspring-boot.version=4.2.0` 跑矩阵，无需改文件。

**模式 C：不能换 parent 的存量工程**

- 在业务自己的 `<dependencyManagement>` 里 `import` `spring-boot-dependencies:${spring-boot.version}`（或把基座的 dependencyManagement 另发一份 `cb-spring-boot-bom` 供 import）；
- 注意优先级：**业务自己写的 `dependencyManagement` 条目 > 先 import 的 BOM > 后 import 的 BOM > 传递依赖**；
- 此模式**带不了** `pluginManagement` 与 Enforcer（不会自动继承），业务父 POM/CI 需自行补 spring-boot-maven-plugin 的 `repackage` 与规则检查（或在 CI 里单独跑 enforcer）。

---

## 3. 构建期 Enforcer 守门设计

### 3.1 规则清单

| 规则 | 配置 | 作用 | 失败表现 |
|---|---|---|---|
| `requireJavaVersion` | `[21,)` | 守住 JDK 21 基线（SB 4 推荐版本） | `BUILD FAILURE`，提示 Rule 0 失败 |
| `requireProperty` | `property=spring-boot.version`，regex `^4\.(1\|2)\.\d+([.\-].+)?$` | 白名单：只允许 4.1.x / 4.2.x；出现 5.x 或低于 4.1 必须显式改基座 | `BUILD FAILURE` + 中文 `regexMessage`（带当前值） |
| （可选，稳定后再开）`dependencyConvergence` / `requireUpperBoundDeps` | 依赖收敛 | 防止依赖打架 | 对老项目可能噪音大，默认不开，按项目逐步启用 |
| （可选）`bannedDependencies` | 例：排除版本区间 `(,4.1.0)` 的 `org.springframework.boot:*` | 防止有人在 `dependencyManagement` 里硬编码旧版本绕过属性检查 | 视项目情况启用 |

### 3.2 生效时机

`enforce` goal 默认绑定 `validate` 阶段 → 构建最早期就拦截，不会浪费编译时间。业务命令不变（`mvn clean package` 自动跑）；应急跳过：`-Denforcer.skip=true`（不推荐长期使用）。

### 3.3 局限（必须知道的边界）

- Enforcer 检查的是**属性 `spring-boot.version`**，不是最终解析出的每个 jar 版本；如果业务在自己 `dependencyManagement` 里硬编码了 `spring-boot:*:3.5.x`，属性检查会通过 → 由 §4 的运行期 Guard 按**实际运行版本**兜底拦截（启动直接失败）；
- 只有继承 `cb-spring-boot-parent` 的工程才会获得 Enforcer；模式 C 不生效。

---

## 4. starter 运行时版本守卫（`CbSpringBootVersionGuard`）

### 4.1 目标与非目标

- **目标**：在应用启动阶段读取**实际运行**的 Spring Boot 版本（`SpringBootVersion.getVersion()`），低于兼容矩阵最低基线时 fail-fast，并由 `FailureAnalyzer` 输出"当前版本 / 最低要求 / 怎么办"的中文指引；高于基线但不在已验证矩阵内只打 WARN，不阻断。
- **非目标**：不修改版本、不修复 classpath、不阻止满足最低基线的版本启动。

### 4.2 新增文件清单（全部位于 `cb-common-starter` 模块）

| 文件 | 作用 |
|---|---|
| `com/cb/common/guard/CbSpringBootVersionGuard.java` | `ApplicationContextInitializer`：读取版本 → 判定 → 抛异常或告警 |
| `com/cb/common/guard/CbSpringBootVersionIncompatibleException.java` | 专用异常，携带实际版本、最低版本 |
| `com/cb/common/guard/CbSpringBootVersionFailureAnalyzer.java` | `AbstractFailureAnalyzer`：把异常翻译为可读的中文 `FailureAnalysis` |
| `com/cb/common/guard/SemVer.java` | 轻量版本比较（包内工具）：数字段比较、忽略 `-SNAPSHOT` 等后缀、`sameMinor` |
| `resources/META-INF/cb-common/compatibility.properties` | 兼容矩阵数据（守卫随包读取） |
| `resources/META-INF/spring.factories` | SPI 登记 Guard 与 FailureAnalyzer（⚠️ 只放这两类 key；**不要**放 `EnableAutoConfiguration`，自动配置仍走 imports 文件） |
| `src/test/java/com/cb/common/guard/CbSpringBootVersionGuardTests.java` | 6~7 个用例（见 §4.5） |

`compatibility.properties`：

```properties
# cb-common 与 Spring Boot 兼容矩阵（随 starter 打包，启动守卫读取；与文档 §1.3 矩阵手工保持同步）
cb-common.compatibility.min-spring-boot=4.1.0
cb-common.compatibility.tested-spring-boot=4.1.3,4.2.0
```

`META-INF/spring.factories`（Spring Boot 4.1 仍用 `spring.factories` 承载 initializer / failure analyzer 等 SPI；自动配置注册仍在 `AutoConfiguration.imports`，见 `02-参考资料/02-spring-boot-starter/README-资料说明.md` §4）：

```properties
org.springframework.context.ApplicationContextInitializer=\
com.cb.common.guard.CbSpringBootVersionGuard

org.springframework.boot.diagnostics.FailureAnalyzer=\
com.cb.common.guard.CbSpringBootVersionFailureAnalyzer
```

### 4.3 启动判定流程

```mermaid
flowchart TD
    A["应用启动：CbSpringBootVersionGuard.initialize"] --> B{"cb.common.guard.enabled<br/>（缺省 true）？"}
    B -->|"false"| Z["跳过守卫（应急开关）"]
    B -->|"true"| C["读取运行时版本 SpringBootVersion.getVersion()"]
    C --> D{"版本可解析？"}
    D -->|"否 / 为 null"| W1["log.warn 无法识别版本，放行"]
    D -->|"是"| E{"actual 不低于 min-spring-boot（4.1.0）？"}
    E -->|"否（低于基线）"| X["抛 CbSpringBootVersionIncompatibleException<br/>FailureAnalyzer 输出中文描述 + 行动建议"]
    E -->|"是"| F{"actual 的主.次版本在 tested-spring-boot 列表内？"}
    F -->|"否"| W2["log.warn 未在已验证矩阵内，继续启动"]
    F -->|"是"| OK["正常放行"]
```

### 4.4 代码骨架

```java
package com.cb.common.guard;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringBootVersion;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

/**
 * cb-common 运行时 Spring Boot 版本守卫（仅兜底，不负责升级）。
 * 包可见构造器允许单测注入版本供应函数，避免依赖真实 jar manifest。
 */
@Slf4j
public class CbSpringBootVersionGuard implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    static final String ENABLED_PROPERTY = "cb.common.guard.enabled";
    static final String COMPATIBILITY_RESOURCE = "META-INF/cb-common/compatibility.properties";

    private final Supplier<String> versionSupplier;

    public CbSpringBootVersionGuard() {
        this(SpringBootVersion::getVersion);
    }

    CbSpringBootVersionGuard(Supplier<String> versionSupplier) {
        this.versionSupplier = versionSupplier;
    }

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        Environment env = context.getEnvironment();
        if (!env.getProperty(ENABLED_PROPERTY, Boolean.class, true)) {
            return;
        }
        String actual = versionSupplier.get();
        if (actual == null || actual.isBlank()) {
            log.warn("[cb-common] 未能识别当前 Spring Boot 版本，跳过版本守卫");
            return;
        }
        Compatibility compatibility = loadCompatibility();
        if (SemVer.compare(actual, compatibility.minVersion()) < 0) {
            throw new CbSpringBootVersionIncompatibleException(actual, compatibility.minVersion());
        }
        boolean tested = compatibility.testedVersions().stream()
                .anyMatch(v -> SemVer.sameMinor(actual, v));
        if (!tested) {
            log.warn("[cb-common] 当前 Spring Boot 版本 {} 不在已验证矩阵 {} 内，继续启动；如遇异常请反馈",
                    actual, compatibility.testedVersions());
        }
    }

    /** 读取兼容矩阵；读取失败只告警并回退内置默认值，守卫自身不成为新的故障点。 */
    private static Compatibility loadCompatibility() {
        Properties props = new Properties();
        try (InputStream in = CbSpringBootVersionGuard.class.getClassLoader()
                .getResourceAsStream(COMPATIBILITY_RESOURCE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ex) {
            log.warn("[cb-common] 读取兼容矩阵失败，使用内置默认值", ex);
        }
        String min = props.getProperty("cb-common.compatibility.min-spring-boot", "4.1.0");
        List<String> tested = Arrays
                .stream(props.getProperty("cb-common.compatibility.tested-spring-boot", "4.1.3,4.2.0").split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        return new Compatibility(min, tested);
    }

    record Compatibility(String minVersion, List<String> testedVersions) {
    }
}
```

```java
package com.cb.common.guard;

public class CbSpringBootVersionIncompatibleException extends IllegalStateException {

    private final String actualVersion;
    private final String minimumVersion;

    public CbSpringBootVersionIncompatibleException(String actualVersion, String minimumVersion) {
        super("Spring Boot " + actualVersion + " 低于 cb-common 要求的最低版本 " + minimumVersion);
        this.actualVersion = actualVersion;
        this.minimumVersion = minimumVersion;
    }

    public String getActualVersion() {
        return actualVersion;
    }

    public String getMinimumVersion() {
        return minimumVersion;
    }
}
```

```java
package com.cb.common.guard;

import org.springframework.boot.diagnostics.AbstractFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysis;

public class CbSpringBootVersionFailureAnalyzer
        extends AbstractFailureAnalyzer<CbSpringBootVersionIncompatibleException> {

    @Override
    protected FailureAnalysis analyze(Throwable rootFailure, CbSpringBootVersionIncompatibleException cause) {
        String description = "cb-common 与当前 Spring Boot 版本不兼容：当前 "
                + cause.getActualVersion() + "，最低要求 " + cause.getMinimumVersion() + "。";
        String action = "请将 spring-boot.version（或 parent 版本）升级到 " + cause.getMinimumVersion()
                + " 及以上；若暂时无法升级，请改用与当前 Spring Boot 版本对应的 cb-common 制品线；"
                + "应急情况下可临时设置 cb.common.guard.enabled=false 关闭守卫（不推荐长期使用）。";
        return new FailureAnalysis(description, action, cause);
    }
}
```

> `SemVer` 工具类约定：按 `.` 切数字前缀逐段比较，缺段补 0，忽略 `-SNAPSHOT` 等后缀；`sameMinor` 比较主.次两段。实现一个小型包内工具类即可（几十行），不引第三方依赖。

### 4.5 测试设计（`CbSpringBootVersionGuardTests`）

用 `new GenericApplicationContext()` + `MockEnvironment`（或 `ApplicationContextRunner` 的 `withInitializer(...)`），通过包可见构造器注入版本供应函数，**不依赖真实 jar manifest 版本**：

| # | 输入 | 期望 |
|---|---|---|
| 1 | 版本 `4.1.3`（tested） | 不抛异常，正常通过 |
| 2 | 版本 `4.2.0`（tested） | 不抛异常，正常通过 |
| 3 | 版本 `4.3.0`（≥ 4.1.0，未验证） | 不抛异常（仅 WARN 日志） |
| 4 | 版本 `3.5.16`（低于 4.1.0） | 抛 `CbSpringBootVersionIncompatibleException`，异常含 actual=3.5.16 / minimum=4.1.0 |
| 5 | 版本 `3.5.16` + `cb.common.guard.enabled=false` | 不抛异常（开关生效） |
| 6 | 版本供应返回 `null` / 空串 | 不抛异常（仅 WARN） |
| 7 | 直接调用 `CbSpringBootVersionFailureAnalyzer.analyze` | `description` 含实际/最低版本，`action` 含升级与应急关闭建议 |

### 4.6 开关与观测

- 总开关：`cb.common.guard.enabled=false`（默认 `true`），应急用，配置在业务 `application.yml` 即可；
- 日志统一带 `[cb-common]` 前缀；未验证版本 WARN 一次性输出。

---

## 5. 双层防线对比与协作

| 层 | 组件 | 时机 | 检查对象 | 失败表现 | 覆盖的绕过场景 | 应急跳过 |
|---|---|---|---|---|---|---|
| 构建期（硬） | Enforcer（父 POM） | `mvn validate`（构建最早期） | `spring-boot.version` 属性、JDK 版本 | `BUILD FAILURE` + 中文规则消息 | 属性写错、低于基线、越过大版本 | `-Denforcer.skip=true` |
| 运行期（软兜底） | Guard（starter） | 应用启动 | 实际 `SpringBootVersion.getVersion()` | 启动失败 + `FailureAnalyzer` 报告 | 绕过 parent、业务硬编码旧 `dependencyManagement`、制品/环境混搭 | `cb.common.guard.enabled=false` |

两层**互补不重复**：Enforcer 让问题在构建期就暴露、不产生制品；Guard 对"最终实际跑起来的版本"负责，是最后一道保险。

### 一次标准升级的时序

```mermaid
sequenceDiagram
    autonumber
    participant Dev as 基座维护者
    participant Repo as cb-common 仓库 / 私服
    participant CI as CI 多版本矩阵
    participant App as 业务工程
    Dev->>Repo: 改 spring-boot.version = 4.2.0 并本地构建
    Repo->>CI: CI 以 4.1.3 与 4.2.0 双版本跑测试
    CI-->>Repo: 全绿，发布 cb-spring-boot-parent:4.2.0 与新版 starter
    App->>App: parent 版本或 spring-boot.version 改为 4.2.0
    App->>App: mvn verify：Enforcer 通过
    App->>App: 启动：Guard 读取 4.2.0，在 tested 矩阵内，放行
    Note over App: 未升级的老应用：parent/Enforcer 继续守旧基线，或走多版本线 starter
```

---

## 6. 落地步骤（建议按 PR / 提交拆分）

| 步骤 | 内容 | 改动范围 | 验证 |
|---|---|---|---|
| S1 | 新增独立 Maven 工程 `cb-common-two-projects/cb-spring-boot-parent/`（§2.2 的 pom + 中文 README：接入方式、升级说明、兼容矩阵） | 新目录 2 个文件 | `mvn install`；`help:effective-pom` 确认 SB BOM 4.1.3；临时子工程覆盖属性为 4.2.0 / 3.5.16 / JDK<21 验证 Enforcer 通过与拦截 |
| S2 | `cb-common` 库工程父 POM 改造：`cb-common-starter-parent` 的 `<parent>` 从 `spring-boot-starter-parent:4.1.3` 改为 `com.cb:cb-spring-boot-parent:4.1.3`，清理重复的 SB parent 依赖（`relativePath` 按工程布局处理或先 install 基座） | `cb-common/pom.xml` 及必要的模块 pom | `mvn -s settings.xml clean test` 全绿（预期 core 7 + starter 11），`clean install` 成功；`cb-common-demo` 回归通过 |
| S3 | `cb-common-starter` 增加 Guard 全套文件（§4.2），`spring.factories`、`compatibility.properties`、6~7 个单测 | starter 源码 + 资源 + 测试 | 新增测试全绿；在 `cb-common-demo` 启动回归，日志无告警 |
| S4 | `cb-common-demo` 改为业务接入试点：`<parent>` 从 `spring-boot-starter-parent` 换成 `cb-spring-boot-parent:4.1.3`，保留 `cb-common-dependencies` import | `cb-common-demo/pom.xml` | `mvn clean test` 4 个集成测试全绿 |
| S5 | CI 与自动化：矩阵增加 `-Dspring-boot.version=4.1.3` 与 `4.2.0` 两档；Renovate 跟进 SB 补丁；发布基座与 starter 到私服 | CI 配置、renovate.json | 两档矩阵全绿；Renovate PR 能正常跑 |
| S6 | 文档同步：更新《升级与多版本兼容方案》兼容矩阵、starter README 配置项（加 `cb.common.guard.enabled`）、本方案状态改为"已实施" | 文档若干 | Mermaid 校验通过、链接可达 |

> 备注：`acme` / `acme-demo` 教学工程保持直接继承官方 `spring-boot-starter-parent`，用于对照官方最小骨架，**不接入** `cb-spring-boot-parent`。

---

## 7. 风险与对策

| 风险 | 影响 | 对策 |
|---|---|---|
| 业务在自己的 `dependencyManagement` 硬编码旧 SB 版本，`spring-boot.version` 属性却是 4.1.3 | Enforcer 属性检查通过，实际解析到 3.5.x | 运行期 Guard 按真实版本拦截（启动失败+中文指引）；可按需启用 Enforcer `bannedDependencies` 在构建期也拦；代码评审关注显式版本 |
| 业务 import 了别的 BOM 覆盖基座（子 POM 的 `dependencyManagement` 优先于继承自 parent 的） | 实际版本偏离基线 | 同上：Guard 兜底；文档明确"基座提供默认值，最终以有效 POM 为准" |
| `SpringBootVersion.getVersion()` 在特殊打包/裁剪环境返回 null | Guard 误伤启动 | 设计为 null/空白仅 WARN 放行；不阻断 |
| 兼容矩阵 `compatibility.properties` 与文档漂移 | 守卫误报/漏报 | 矩阵作为发布 checklist 一项；S6 与 README 同步；后续可由 CI 根据测试矩阵生成 |
| Enforcer 阻断大版本升级（如 5.0.0） | 业务构建失败 | 这是设计意图（必须显式升级基座）；提示消息给出当前值与允许范围 |
| Enforcer 的 `dependencyConvergence` 对老项目噪音大 | 老项目难以接入 | 默认不启用，只保留 `requireJavaVersion` + `requireProperty` 两条核心规则 |
| 守卫自身异常（读资源失败等）导致业务起不来 | 新增故障源 | 读取失败降级为内置默认值 + WARN；只有"确实低于最低基线"才抛异常 |
| `cb-spring-boot-parent` 与 `cb-common-dependencies` 成环 | 构建失败 | 设计上让两者正交：基座不 import 内部 BOM，由业务工程分别使用（§1.1） |
| 基座父 POM 发布顺序错（业务先于基座发布拉取） | 解析不到 parent | 发布文档明确：先 `cb-spring-boot-parent`，再 `cb-common` 各模块，再通知业务升级 |

---

## 8. 验收清单

- [ ] `mvn install` 后 `~/.m2/repository/com/cb/cb-spring-boot-parent/4.1.3/` 存在 pom
- [ ] `mvn help:effective-pom` 可见 `spring-boot-dependencies:4.1.3` 的 import 与 `spring-boot-maven-plugin:4.1.3` 的 `repackage` execution
- [ ] 子工程覆盖 `spring-boot.version=4.2.0` → `dependency:tree` 解析 `spring-boot-starter:4.2.0`（已实测机制可行）
- [ ] 子工程 `spring-boot.version=3.5.16` → `mvn validate` 失败，输出中文 `regexMessage`
- [ ] 子工程 JDK < 21 → 构建失败并提示 `requireJavaVersion`
- [ ] `cb-common-starter` 新增 `CbSpringBootVersionGuardTests` 全绿（≥ 6 用例）
- [ ] `cb-common-demo` 换 parent 为 `cb-spring-boot-parent` 后 `mvn clean test` 4 个集成测试全绿，启动无 Guard 告警
- [ ] 人为让 Guard 面对 `3.5.16`：启动失败并出现 `FailureAnalyzer` 的中文 `description` / `action`
- [ ] `cb.common.guard.enabled=false` 时 Guard 不拦截
- [ ] CI 矩阵 `-Dspring-boot.version=4.1.3` 与 `4.2.0` 两档全绿
- [ ] 文档兼容矩阵、starter README（配置项新增 `cb.common.guard.enabled`）、本方案状态已同步

---

## 9. 参考依据

- Maven — Introduction to the Dependency Mechanism（依赖管理优先于依赖仲裁、BOM import 优先级）：<https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html>
- Maven Enforcer Plugin（`requireJavaVersion` / `requireProperty` / `dependencyConvergence` / `bannedDependencies`）：<https://maven.apache.org/enforcer/maven-enforcer-plugin/>
- Spring Boot 4.1 Reference — Build Systems（parent 与 "without the parent POM" 的 BOM import 方式）：<https://docs.spring.io/spring-boot/4.1/reference/using/build-systems.html>
- Spring Boot 4.1 Reference — Developing Auto-configuration（官方 Starter 二分骨架、`AutoConfiguration.imports`）：<https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html>
- 本仓库：《cb-common-SpringBoot升级专用Starter方案对比.md》《cb-common-springboot升级与多版本兼容方案.md》《cb-common基座架构方案-官方依据与选型对比.md》《Spring-Boot-Starter官方指引解读与cb-common落地对照.md》《cb-common打包发布与引用指南.md》