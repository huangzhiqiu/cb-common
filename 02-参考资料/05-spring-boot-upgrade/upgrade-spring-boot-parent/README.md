# upgrade-spring-boot-parent（版本基座父 POM · parent 方式示例）

> 专门面向「Spring Boot 版本升级」的基座示例：用一个独立的**父 POM** 作为升级开关，集中管理 Spring Boot BOM 基线、插件版本与 Enforcer 版本守门；starter 与业务工程都通过 `<parent>` 继承它。
>
> 配套方案文档：[cb-common-SpringBoot版本基座实施方案.md](../../../01-文档/01-cb-common项目方案/cb-common-SpringBoot版本基座实施方案.md)（§2 父 POM 设计、§3 Enforcer 守门） · [cb-common-SpringBoot升级专用Starter方案对比.md](../../../01-文档/01-cb-common项目方案/cb-common-SpringBoot升级专用Starter方案对比.md)（为什么 jar starter 不能升级版本）。上级资料索引：[../README-资料说明.md](../README-资料说明.md)。

- 坐标：`com.example.upgrade:upgrade-spring-boot-parent:4.1.3`（`packaging=pom`）
- 基线：Spring Boot **4.1.3** / Spring Framework 7 / JDK **21** / Maven 3.9+
- 关联工程：`upgrade-version-guard-starter`（继承本 POM 的版本守卫 starter）、`upgrade-version-guard-demo`（继承本 POM 的独立消费工程）

---

## 1. 这个基座解决什么问题

一个 jar 形态的 starter **无法**把业务工程的 Spring Boot 版本升级上去（消费方 `dependencyManagement` 优先于传递依赖，详见方案对比文档 §1）。真正的升级开关必须放在**构建期的 POM** 里。本示例采用方案文档推荐的 **parent 方式**（模式 A）：

| 交付件 | 形态 | 解决什么 |
|---|---|---|
| ① 版本基座父 POM（本工程） | `pom`（发布给业务 `<parent>`） | 一处 `spring-boot.version` 管住 SB BOM、插件版本；升级只改一行（或一个属性） |
| ② Enforcer 守门（写在本 POM 里） | 构建插件（随 parent 继承） | 构建期硬拦截：JDK 低于 21、SB 基线不在白名单内直接 `BUILD FAILURE`，中文提示 |
| ③ 运行时版本守卫（`upgrade-version-guard-starter`） | jar 代码 | 运行期软兜底：实际运行的 SB 低于最低基线时启动即失败，由 FailureAnalyzer 输出中文指引 |

### 1.1 分层与制品关系

```mermaid
flowchart TB
    subgraph BUILD["构建期（升级开关 + 硬守门）"]
        BP["upgrade-spring-boot-parent:4.1.3<br/>pom · 版本对齐 SB 基线<br/>import SB BOM + pluginManagement + Enforcer"]
    end
    subgraph RUNTIME["运行期（能力 + 软守卫）"]
        ST["upgrade-version-guard-starter<br/>启动版本守卫 Guard"]
    end
    APP["业务工程 / 示例 demo"]
    APP -->|"&lt;parent&gt; 继承"| BP
    ST -->|"&lt;parent&gt; 继承"| BP
    APP -->|"dependency 坐标"| ST
    BP -.->|"dependencyManagement import"| SBOFF["spring-boot-dependencies:${spring-boot.version}"]
```

### 1.2 为什么是 parent 方式，而不是 import BOM 方式

| 对比项 | parent 方式（本示例） | import BOM 方式（方案文档模式 C） |
|---|---|---|
| 业务接入 | `<parent>` 指向基座 POM | 只在自己的 `dependencyManagement` 里 import BOM |
| 插件版本 / `repackage` execution | 继承基座 `pluginManagement`，业务只写坐标 | 拿不到，业务需自行配置 |
| Enforcer 守门 | 自动继承执行 | **不生效**，需业务父 POM / CI 自行补规则 |
| 适用场景 | 新项目、可改造的旧项目 | 不能换 parent 的存量工程 |

> 基座 POM **不继承** `spring-boot-starter-parent`，而是 `import` `spring-boot-dependencies:${spring-boot.version}`：这样 `spring-boot.version` 可以被子工程属性或 `-D` 参数覆盖，CI 多版本矩阵更友好（已实测：覆盖为 4.2.0 后依赖树解析出 `spring-boot-starter:4.2.0`、`spring-core:7.1.0`）。

---

## 2. POM 区块说明

| 区块 | 内容 | 说明 |
|---|---|---|
| `<properties>` | `spring-boot.version=4.1.3`、`java.version=21`、`maven.compiler.release`、编码、插件版本 | **唯一版本来源** |
| `<dependencyManagement>` | `import` `spring-boot-dependencies:${spring-boot.version}` | 管理所有 SB 生态依赖；子工程重定义属性即可覆盖 |
| `<pluginManagement>` | compiler / surefire / spring-boot-maven-plugin（含 `repackage` execution）/ enforcer | import BOM 拿不到官方 parent 的插件配置，这里补齐 |
| `<build><plugins>` | maven-enforcer-plugin（含执行） | 放这里才会被全部子工程自动继承执行 |
| 不放入 | 任何 `<dependencies>`、业务 starter、Nexus 凭据 | 保持基座纯净，不锁宿主、不泄密 |

### 2.1 Enforcer 规则清单

| 规则 | 配置 | 作用 | 失败表现 |
|---|---|---|---|
| `requireJavaVersion` | `[21,)` | 守住 JDK 21 基线（SB 4 推荐版本） | `BUILD FAILURE`，提示 Rule 0 失败 |
| `requireProperty` | `property=spring-boot.version`，regex `^4\.(1\|2)\.\d+([.\-].+)?$` | 白名单：只允许 4.1.x / 4.2.x；出现 5.x 或低于 4.1 必须显式改基座 | `BUILD FAILURE` + 中文 `regexMessage`（带当前值） |

**边界（必须知道）**：Enforcer 检查的是**属性 `spring-boot.version`**，不是最终解析出的每个 jar 版本；如果业务在自己 `dependencyManagement` 里硬编码了旧 `spring-boot:*` 版本，属性检查会通过 → 由 starter 里的运行期 Guard 按**实际运行版本**兜底拦截。应急跳过：`-Denforcer.skip=true`（不推荐长期使用）。

---

## 3. 目录结构

```text
upgrade-spring-boot-parent/
├── pom.xml          # 基座父 POM：SB BOM import + 插件管理 + Enforcer
├── README.md        # 本文件
└── .gitignore
```

---

## 4. 构建、安装与升级

需要 JDK 21 与 Maven 3.9+（本机已验证环境：Corretto 21.0.12 + Maven 3.9.8）。

```powershell
# 先把基座父 POM 装入本地仓库（starter 与 demo 都是它的子工程，必须先 install）
$mvn = "C:\Users\Administrator\.m2\wrapper\dists\apache-maven-3.9.8-bin\337e6d14\apache-maven-3.9.8\bin\mvn.cmd"
$settings = "C:\Users\Administrator\Desktop\项目基础包建设\cb-common-two-projects\cb-common\settings.xml"
& $mvn -s $settings clean install
```

### 4.1 三种升级方式

**方式 A：改基座属性（主线升级）** — 维护者把 `pom.xml` 的 `spring-boot.version` 升到新基线，发布基座新版本，业务升级 parent 版本号。

**方式 B：子工程覆盖小版本** — 不改基座版本，业务子工程在自己的 `<properties>` 覆盖：

```xml
<properties>
    <!-- 覆盖基座默认的 4.1.3；Enforcer 白名单允许 4.1.x / 4.2.x -->
    <spring-boot.version>4.2.0</spring-boot.version>
</properties>
```

**方式 C：CI 多版本矩阵** — 命令行覆盖，不改文件：

```powershell
& $mvn -s $settings verify "-Dspring-boot.version=4.2.0"
```

### 4.2 实测结果（2026-12-19，本机 Corretto 21.0.12 + Maven 3.9.8）

- [x] `mvn install` 后 `~/.m2/repository/com/example/upgrade/upgrade-spring-boot-parent/4.1.3/` 存在 `upgrade-spring-boot-parent-4.1.3.pom`
- [x] `help:effective-pom` 可见 `spring-boot-dependencies:4.1.3` import 展开后的托管条目（托管版本 4.1.3），以及 `spring-boot-maven-plugin:4.1.3` 的 `repackage` execution
- [x] 临时子工程覆盖 `spring-boot.version=4.2.0` → `mvn validate` 两条 Enforcer 规则均通过，effective-pom 属性为 `4.2.0`
- [x] 临时子工程 `spring-boot.version=3.5.16` → `mvn validate` **BUILD FAILURE**，`RequireProperty` 失败并输出中文 `regexMessage`（“仅允许 Spring Boot 4.1.x / 4.2.x”）
- [x] `requireJavaVersion [21,)` 在本机 JDK 21 下通过；JDK < 21 场景未在本机实测（规则行为见 Enforcer 文档）

> 验证用的临时子工程在跑完后已删除，未进入仓库。

---

## 5. 参考出处

- Maven — Introduction to the Dependency Mechanism（依赖管理优先于依赖仲裁、BOM import 优先级）：<https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html>
- Maven Enforcer Plugin（`requireJavaVersion` / `requireProperty`）：<https://maven.apache.org/enforcer/maven-enforcer-plugin/>
- Spring Boot 4.1 Reference — Build Systems（parent 与 "without the parent POM" 的 BOM import 方式）：<https://docs.spring.io/spring-boot/4.1/reference/using/build-systems.html>
- 本仓库：[cb-common-SpringBoot版本基座实施方案.md](../../../01-文档/01-cb-common项目方案/cb-common-SpringBoot版本基座实施方案.md)
