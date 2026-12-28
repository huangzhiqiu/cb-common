# cb-common-starter（parent 方式 · 版本基座父 POM）

> 一个**只做版本管理**的 common 包：`packaging=pom`，不含任何 Java 代码与自动装配。
> 业务工程把它当 `<parent>` 继承，之后声明 Spring Boot 或常用 common 包依赖时**都不用写版本号**。
>
> 上级总览：[../README.md](../README.md)

- 坐标：`com.cb.parent:cb-common-starter:1.0.0-SNAPSHOT`（`packaging=pom`）
- 当前基线：Spring Boot **4.1.4** / JDK **21** / Maven **3.9+**（Enforcer 守门）
- 受管 common 包：`commons-lang3`（覆盖 Boot 托管的 3.20.0 → 3.22.0）、`guava`、`hutool-all`、`fastjson2`、`commons-collections4`、`commons-io`、`jsoup`
- 引用方示例：[../cb-common-demo/](../cb-common-demo/)

## 1. 设计要点

```mermaid
flowchart LR
    P["cb-common-starter<br/>packaging=pom"]
    P --> PROP["properties<br/>spring-boot.version + 7 个 common 包版本<br/>java.version / 插件版本"]
    P --> DM["dependencyManagement<br/>① 7 个 common 包（直接声明，优先）<br/>② spring-boot-dependencies（import）"]
    P --> PM["pluginManagement<br/>compiler / resources / surefire<br/>spring-boot-maven-plugin(repackage) / enforcer"]
    P --> ENF["build/plugins<br/>maven-enforcer-plugin（所有子工程自动执行）"]
```

| 设计选择 | 原因 |
|---|---|
| **不继承 `spring-boot-starter-parent`**，改为 `import spring-boot-dependencies:${spring-boot.version}` | `spring-boot.version` 成为普通属性：子工程 `<properties>` 或 `-Dspring-boot.version=...` 即可覆盖，CI 多版本矩阵友好；继承 parent 则版本被锁死在 `<parent><version>` |
| common 包直接写在 `dependencyManagement` | 直接声明的条目优先于 import 进来的 BOM；可独立于 Spring Boot 升级，也能覆盖 Boot 已托管但想升级的库（如 commons-lang3） |
| 插件配置放在 `pluginManagement` | 子工程 `<build><plugins>` 只写坐标（如 `spring-boot-maven-plugin`）即自动继承版本与 `repackage` execution |
| Enforcer 放在 `build/plugins` | `pluginManagement` 里的插件不会自动执行；放这里才能对所有子工程做构建期守门 |
| 不放 `<dependencies>`、不放 Nexus 凭据 | 保持纯净：不把任何库强塞给宿主，也不锁死宿主的技术选型 |

## 2. POM 区块说明

### 2.1 `<properties>`

| 属性 | 默认值 | 说明 |
|---|---|---|
| `spring-boot.version` | 4.1.4 | **唯一 Spring Boot 开关**，同时驱动 BOM import 与 `spring-boot-maven-plugin` 版本 |
| `commons-lang3.version` | 3.22.0 | 覆盖 Spring Boot 4.1.4 BOM 的 3.20.0 |
| `guava.version` | 33.8.0-jre | Boot BOM 未托管 |
| `hutool.version` | 5.8.48 | 坐标 `cn.hutool:hutool-all` |
| `fastjson2.version` | 2.0.66 | 坐标 `com.alibaba.fastjson2:fastjson2` |
| `commons-collections4.version` | 4.6.0 | 坐标 `org.apache.commons:commons-collections4` |
| `commons-io.version` | 2.22.0 | 坐标 `commons-io:commons-io` |
| `jsoup.version` | 1.24.1 | 坐标 `org.jsoup:jsoup` |
| `java.version` / `maven.compiler.release` | 21 | 编译 release 与 Enforcer 基线一致 |
| `project.build.sourceEncoding` / `project.reporting.outputEncoding` | UTF-8 | 同时作为资源过滤的 properties 读取编码 |
| `maven-compiler-plugin.version` | 3.15.0 | 开启 `<parameters>true</parameters>` |
| `maven-resources-plugin.version` | 3.3.1 | 资源过滤分隔符 `@`，兼容 Spring 配置中的 `${...}` 占位符 |
| `maven-surefire-plugin.version` | 3.5.6 | — |
| `maven-enforcer-plugin.version` | 3.5.0 | — |

### 2.2 Enforcer 规则（所有子工程自动继承执行）

| 规则 | 配置 | 作用 | 失败表现 |
|---|---|---|---|
| `requireJavaVersion` | `[21,)` | 守住 JDK 21 基线 | `BUILD FAILURE` |
| `requireMavenVersion` | `[3.9,)` | 守住 Maven 3.9 基线 | `BUILD FAILURE` |
| `requireProperty` | `property=spring-boot.version`，正则 `^4\.(1|2)\.\d+([.\-].+)?$` | 只允许 Spring Boot 4.1.x / 4.2.x；出现 5.x 或低于 4.1 时必须显式调整本 POM 白名单 | `BUILD FAILURE` + 中文 `regexMessage`（含当前值） |

跳过方式：`-Denforcer.skip=true`（仅应急，不推荐长期使用）。白名单正则写在 `pom.xml` 的 `cb-enforce-version-baseline` execution 中，未来升级到 4.3+ 时同步修改正则即可。

## 3. 升级操作

### 3.1 升级 Spring Boot

```xml
<!-- pom.xml <properties>：只改这一行 -->
<spring-boot.version>4.1.4</spring-boot.version>
```

随后执行 `mvn clean install` 发布基座新版本（建议同步递增基座自身版本 `1.0.0-SNAPSHOT` → 正式版或新快照），业务工程升级 `<parent><version>` 即可。跟随 BOM 的 Jackson / JUnit / Lombok / Caffeine 等会一起升级；7 个显式声明的 common 包版本保持不变。

### 3.2 升级 common 包

改 `<properties>` 中对应属性（如 `hutool.version`），`mvn clean install` 即可。无需改动 `dependencyManagement`。

### 3.3 新增一个 common 包

1. `<properties>` 增加 `<xxx.version>1.2.3</xxx.version>`；
2. `dependencyManagement` 增加对应 `groupId / artifactId / version`（`version` 引用上面的属性）；
3. 在 Demo 中加一个无版本号的 `<dependency>` 与冒烟测试，运行 `mvn clean test` 验证。

## 4. 构建与发布

```powershell
$mvn = "C:\Users\Administrator\.m2\wrapper\dists\apache-maven-3.9.8-bin\337e6d14\apache-maven-3.9.8\bin\mvn.cmd"
$settings = "C:\Users\Administrator\Desktop\项目基础包建设\cb-common-two-projects\cb-common\settings.xml"

# 安装到本地仓库（~/.m2/repository/com/cb/parent/cb-common-starter/1.0.0-SNAPSHOT/）
& $mvn -s $settings -f "C:\Users\Administrator\Desktop\项目基础包建设\cb-common-parent-projects\cb-common-starter\pom.xml" clean install
```

> 当前未配置 `distributionManagement`；需要发布到 Nexus 时，按仓库实际地址补充 `distributionManagement` 并在 `settings.xml` 配置对应 server 凭据即可（参考 `../cb-common-two-projects/cb-common/pom.xml` 的写法）。

## 5. 验证结果（2026-12-20）

- `mvn clean install`：BUILD SUCCESS，`Rule 0 RequireJavaVersion`、`Rule 1 RequireMavenVersion`、`Rule 2 RequireProperty` 全部 passed。
- 临时子工程验证：显式声明 `commons-lang3:3.99.0` 即使写在 import 之后也会生效（直接声明优先于导入 BOM），已据此修正注释说明。
- 子工程 `-Dspring-boot.version=4.2.0` → BUILD SUCCESS；`-Dspring-boot.version=3.5.16` → BUILD FAILURE（RequireProperty 拦截）。