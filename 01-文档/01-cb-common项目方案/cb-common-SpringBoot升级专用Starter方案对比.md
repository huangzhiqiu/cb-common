# 专门写一个 Starter 来做 Spring Boot 版本升级？—— 机制、方案对比与结论

> 所属项目：项目基础包建设（cb-common）
> 整理日期：2026-12-19
> 问题来源：能否"专门写一个 starter"来负责 Spring Boot 版本升级，让业务工程引入后跟着升？
> 关联文档：[cb-common-springboot升级与多版本兼容方案.md](cb-common-springboot升级与多版本兼容方案.md)（总体升级策略） · [cb-common-SpringBoot版本基座实施方案.md](cb-common-SpringBoot版本基座实施方案.md)（推荐组合的落地设计）

---

## 0. 结论速览

| 问题 | 结论 |
|---|---|
| 写一个 jar starter，业务一引就自动升级 Spring Boot？ | **做不到**。Spring Boot 版本由业务工程的构建期 `parent` / `dependencyManagement` 决定，starter 只是运行期 classpath 上的一个 jar，没有权限改它 |
| 那"升级这件事"能不能 starter 化？ | 可以，但载体是 **pom 制品的「版本基座父 POM」**（不是 jar），业务通过 `<parent>` 继承或 BOM 导入拿到版本基线 |
| starter 在升级体系里负责什么？ | **只做三件事**：提供能力（不锁宿主版本）、运行期版本守卫（fail-fast 可行动报错）、迁移期辅助（体检/工具） |
| 推荐组合 | **版本基座父 POM（构建期，真正开关） + Enforcer 守门（构建期） + starter 运行时版本守卫（运行期）**，见《cb-common-SpringBoot版本基座实施方案.md》 |

一句话：**升级是业务方构建期的决策，不是依赖方的运行时行为**；不要写"升级 starter"，要写"版本基座 + 能力 starter + 迁移工具"。

---

## 1. 为什么 jar starter 不能替业务方"升级 Spring Boot"

### 1.1 三条 Maven 机制

1. **parent 不传递**：starter 工程里的 `<parent>spring-boot-starter-parent</parent>` 只对 starter 自己（及其子模块）生效，不会变成消费工程的 parent。
2. **依赖 POM 里的 `<dependencyManagement>` 不被消费方采纳**：它只管理声明它的工程及其子模块；消费方只有自己的 POM / parent，或用 `<scope>import</scope>` 显式导入的 BOM 才算数。
3. **消费方自己的 `dependencyManagement` 优先级高于传递依赖的版本**：业务 parent 是 `spring-boot-starter-parent:3.5` 时，你的 starter 就算写着 `spring-boot-autoconfigure:4.1.3`（compile 传递），Maven 解析时也会被业务 BOM 压回 3.5；而 starter 的字节码是按 4.1 API 编译的 → `NoSuchMethodError` / `ClassNotFoundException` / 自动配置类加载失败。再加上 3.x→4.x 还有 Jakarta EE 11、Jackson 3、模块拆分等不兼容，靠换依赖版本不可能"透明升级"。

```mermaid
flowchart LR
    subgraph P["starter 工程（acme-spring-boot-starter-parent）"]
        PP["parent: spring-boot-starter-parent"]
        DM["dependencyManagement / properties / build plugins"]
        DEP["dependencies: spring-boot-starter, acme-spring-boot"]
    end
    subgraph C["业务工程（acme-demo）"]
        CP["自己的 parent / BOM / dependencyManagement"]
        CD["自己的 dependencies"]
    end
    DEP -->|"✅ 传递：版本与传递依赖"| CD
    PP -. "❌ 不继承（parent 不是传递关系）" .-> C
    DM -. "❌ 不被采纳（依赖方的 dependencyManagement 无效）" .-> C
```

### 1.2 版本解析优先顺序

```mermaid
flowchart TD
    S["业务工程依赖某构件，如 spring-boot-autoconfigure"] --> Q1{"业务 POM / parent 的 dependencyManagement<br/>是否管理了它的版本？（含 import 的 BOM）"}
    Q1 -->|"是"| V1["✅ 采用业务管理的版本<br/>（dependencyManagement 优先于传递依赖）"]
    Q1 -->|"否"| Q2{"依赖路径上是否出现多个版本？"}
    Q2 -->|"是"| V2["Maven 依赖仲裁：最近者优先，同深度先声明者优先"]
    Q2 -->|"否"| V3["采用传递依赖声明的版本"]
```

**场景推演**：业务工程 `parent = spring-boot-starter-parent:3.5`，引入某"升级 starter"（compile 依赖 SB 4.1.3）。

```mermaid
flowchart LR
    A["业务 parent: spring-boot-starter-parent:3.5<br/>BOM 管理 spring-boot-autoconfigure = 3.5.x"] --> B["Maven 解析：管理版本优先<br/>spring-boot-autoconfigure 解析为 3.5.x"]
    B --> C["starter 的 4.1 编译字节码跑在 3.5 / Spring 6 运行时上"]
    C --> D["NoSuchMethodError / ClassNotFoundException<br/>自动配置类加载失败"]
```

### 1.3 唯一的例外（别误解）

如果业务工程**从零开始、没有任何 Spring Boot parent / BOM**，那么因为它自己没管理任何版本，引你的 starter 时确实会按 starter 的 compile 依赖拿到 `spring-boot-starter:4.1.3` —— 这正好是官方要求「starter 必须直接或间接引用核心 `spring-boot-starter`」的意义：**全新空项目只引 starter 就有 Spring Boot 核心**。但对已有自己 parent / BOM 的存量应用完全不成立，**不能把"升级"寄托在它身上**。

| POM 内容 | starter 里有 | 传给业务工程吗 | 说明 |
|---|---|---|---|
| `<parent>spring-boot-starter-parent</parent>` | ✅ | ❌ 不继承 | 只沿"子 POM → 父 POM"向上找 |
| `<dependencies>`（spring-boot-starter、acme-spring-boot） | ✅ | ✅ 传递（compile/runtime） | 依赖方唯一得到的东西 |
| `<dependencyManagement>`（直接写或 import 的 BOM） | ✅ | ❌ 不传递 | 只有业务自己用 `<scope>import</scope>` 导入才生效 |
| `<properties>`（如 `java.version`） | ✅ | ❌ 不传递 | |
| `<build><plugins>` / `pluginManagement`（repackage、Enforcer、compiler） | ✅ | ❌ 不传递 | 只有 parent 的插件配置才会被继承 |

---

## 2. 可行方案总览

```mermaid
flowchart TB
    subgraph BUILD["构建期：决定版本（真正的升级开关）"]
        PARENT["版本基座父 POM / BOM<br/>spring-boot.version = 4.1.3<br/>Enforcer 版本守门"]
    end
    subgraph RUNTIME["运行期：提供能力（不控制版本）"]
        STARTER["cb-common-starter<br/>自动配置 + 可选依赖 + 启动版本守卫"]
        CORE["cb-common-core<br/>纯 Java 逻辑"]
    end
    subgraph MIG["迁移期：让升级可执行（不常驻生产）"]
        RW["OpenRewrite recipes"]
        PM["spring-boot-properties-migrator"]
        GA["升级体检助手"]
    end
    APP["业务应用"] -->|"parent 继承 / BOM 导入"| PARENT
    APP -->|"dependency 坐标"| STARTER
    STARTER --> CORE
    APP -.->|"迁移分支 / test scope"| RW
    RW -.-> PM
    PM -.-> GA
```

| 方案 | 制品形态 | 升级开关落点 | 业务方要改什么 | 跨大版本 | 评价 |
|---|---|---|---|---|---|
| **A. 可继承的版本基座父 POM** | `pom` | 父 POM 自身版本，或父 POM 里的 `spring-boot.version` 属性 | `<parent>` 一行（或覆盖一个属性），可由 Renovate 提 PR | 每个大版本一条父 POM 线 | ⭐ 推荐，最正统：BOM、插件、Enforcer 都能继承 |
| **B. 纯 BOM 导入** | `pom` | 业务 `dependencyManagement` 里 import 的 BOM 版本与顺序 | 不改 parent，但多写 import 且顺序敏感 | 可以，但靠业务自觉 | 适合公司已有统一 parent、不能换 parent 的场景；带不了插件与 Enforcer |
| **C. 多版本线 starter（core + starter-bootN）** | `jar` | 不改 SB 版本，只提供对应版本线的能力制品 | 换大版本时换 starter 制品线 | 每个大版本一份制品 | 老应用短期无法升级时才做；是"适配"，不是"升级器" |
| **D. 升级体检 / 迁移助手** | `jar`（test scope / migration profile） | 不改版本 | 迁移期临时加 | — | 让升级"可执行、可验证"，不常驻生产 |
| **E. 自动化流水线** | 无制品 | CI | 无 | 全版本 | Renovate + CI 多版本矩阵 + japicmp + OpenRewrite，是"经常升级不靠人"的兜底 |
| **F. 反模式** | — | — | — | — | starter 里塞 SB 依赖强拉版本、shade/relocate SB、构建期改业务 pom、同一 jar 反射兼容 javax/jakarta —— 无效或有类冲突 |

---

## 3. 各方案详解

### 3.1 方案 A：可继承的版本基座父 POM（推荐主轴）

这是唯一能"真正控制版本"的载体。两种写法：

#### A1 继承官方 parent（最简单）

```xml
<!-- cb-spring-boot-parent：parent = spring-boot-starter-parent -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.1.3</version>
    <relativePath/>
</parent>
<artifactId>cb-spring-boot-parent</artifactId>
<packaging>pom</packaging>
```

- 优点：官方 parent 的插件管理、资源过滤、repackage execution 等全部现成继承，几乎零配置；
- 代价：Spring Boot 版本被 parent 版本锁死，每个 SB 大/小版本线要发一个父 POM 版本（如 `cb-spring-boot-parent:4.1.3`、`4.2.0`）；
- 升级动作：业务改 `<parent><version>`（Maven 的 parent 版本不能写成 `<properties>` 里的变量，只能靠 Renovate 等工具去改或占位符 `${revision}` 从 CI 注入）。

#### A2 自己 import Spring Boot BOM（属性可覆盖，CI 矩阵友好）

```xml
<!-- cb-spring-boot-parent（packaging=pom） -->
<properties>
    <spring-boot.version>4.1.3</spring-boot.version>
</properties>
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-dependencies</artifactId>
            <version>${spring-boot.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

- 业务工程在自己的 `<properties>` 里重定义 `<spring-boot.version>4.2.0</spring-boot.version>` 即可只升 SB 不改 parent 版本；
- CI 可直接 `mvn verify -Dspring-boot.version=4.2.0` 跑多版本矩阵；
- **实测记录（2026-12-19）**：父 POM import `spring-boot-dependencies:${spring-boot.version}`（默认 4.1.3），子工程覆盖 `spring-boot.version=4.2.0` 后 `mvn dependency:tree` 解析出 `spring-boot-starter:4.2.0`、`spring-core:7.1.0` —— 属性覆盖链路成立；
- 注意：import BOM **拿不到**官方 parent 的插件 execution 配置，要在 `pluginManagement` 里自己补 `spring-boot-maven-plugin` 的版本和 `repackage` execution（详见《版本基座实施方案》）。

### 3.2 方案 B：纯 BOM 导入（不占 parent 槽位）

公司已有统一 parent、不能换时使用：把一个 `cb-spring-boot-bom`（或直接 `spring-boot-dependencies`）放进业务 `<dependencyManagement>`。

```xml
<dependencyManagement>
    <dependencies>
        <!-- 先 import 的 BOM 优先；自家显式条目永远最优先 -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-dependencies</artifactId>
            <version>${spring-boot.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
        <dependency>
            <groupId>com.cb</groupId>
            <artifactId>cb-common-dependencies</artifactId>
            <version>1.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

优先级：**业务自己写的 `dependencyManagement` 条目 > 先 import 的 BOM > 后 import 的 BOM > 传递依赖**。  
局限：带不了 `pluginManagement`（repackage、compiler、Enforcer 得业务 parent 自己配）；升级仍需业务主动改 import 或属性。

### 3.3 方案 C：多版本线 starter（core + starter-bootN）

starter 只做"能力层"：同一大版本内（如 4.1 编译 → 4.1 / 4.2 运行）一份 starter 兼容；**跨大版本不共享 jar**，每个大版本一条制品线（`cb-common-springboot3-starter`、`cb-common-starter`(SB4)…），纯逻辑放 `cb-common-core` 复用。只有真的存在短期无法升级的存量应用时才启用，对应《升级与多版本兼容方案》§2 的策略 B。

### 3.4 方案 D：迁移 / 体检工具（让升级可执行）

- **官方 `spring-boot-properties-migrator`**：迁移期临时加入，启动时报告废弃/重命名的配置键，报告清零后移除，不要常驻生产；
- **OpenRewrite recipe**：机械迁移（`org.openrewrite.java.spring.boot4.UpgradeSpringBoot_4_0` 等），可把 `rewrite.yml` 放进基座仓库统一分发；
- **自研升级体检助手**（可选）：迁移 profile / test scope 下启动时打印报告——SB 版本、残留 `javax.servlet`、旧 starter 坐标、Jackson 2 自动配置、被禁用的 SB 内部 API 等。

### 3.5 方案 E：自动化流水线

Renovate/Dependabot 提版本 PR → CI 多版本矩阵（`-Dspring-boot.version=4.1.3,4.2.0`）→ japicmp/Revapi 公共 API 兼容检查 → 冒烟测试。详见《cb-common-springboot升级与多版本兼容方案》§3.5。

### 3.6 方案 F：反模式清单

| 做法 | 为什么不行 |
|---|---|
| 在 starter 的 `<dependencyManagement>` 写 SB 4.1.3 想让业务升上去 | 依赖方 POM 的 `dependencyManagement` 不被消费方采纳，完全无效 |
| 在 starter 用 compile 依赖强带 `spring-boot-autoconfigure:4.1.3` | 业务 parent/BOM 的管理版本优先，会被压回旧版；starter 编译与运行时版本错配 → 运行时异常。只有"没有任何 SB BOM 的空工程"才会按它解析 |
| 把 Spring Boot 类 shade/relocate 进 starter | 同一 FQN 双版本类冲突，Spring Boot 依赖服务端资源与反射，不可行 |
| 构建期 Maven 插件去改写业务工程的 pom | 侵入式、不可预测、破坏可复现构建，团队不会接受 |
| 一个 jar 用反射同时兼容 javax/jakarta 双大版本 | 同一编译单元不能同时引用两套不兼容 API；复杂易错、测试矩阵爆炸（《升级与多版本兼容方案》策略 D 已评估，不推荐） |
| Maven profile 同源码出 boot2/boot3 多 jar | 构建/发布/IDE 体验差（策略 E 已评估，不推荐） |

---

## 4. 决策建议

```mermaid
flowchart TD
    Q{"是否存在短期无法升到 SB4 的存量应用？"}
    Q -->|"否：全部新项目或都能升 SB4"| A["A 版本基座父 POM<br/>+ 现有 SB4 能力 starter"]
    Q -->|"是"| C["C 多版本线 starter<br/>core + starter-bootN<br/>配合 A 版本基座"]
    A --> E["E 流水线：Renovate + CI 多版本 + japicmp"]
    C --> E
    A --> D["D 迁移期：OpenRewrite<br/>+ properties-migrator + 体检"]
    C --> D
```

| 场景 | 推荐组合 |
|---|---|
| 全新项目（当前主推：SB 4.1.x + JDK 21） | A 版本基座父 POM + `cb-common-starter` + E 流水线 |
| 公司已有统一 parent 不能换 | B 纯 BOM 导入 + 业务 parent 自行补插件/Enforcer |
| 存量 SB3 应用短期无法升 SB4 | C 多版本线 starter（复用 core）+ 明确淘汰计划 + D 迁移工具 |
| 想"一引就升级" | **不可行**；改成升级父 POM 版本（一行，Renovate 自动 PR）+ 迁移工具 |

---

## 5. 与现有升级方案的关系

《[cb-common-springboot升级与多版本兼容方案.md](cb-common-springboot升级与多版本兼容方案.md)》§2 对比过策略 A–E（单基线+BOM+流水线 / core+多版本 Starter / 分支维护 / 反射双适配 / profile 多 jar），结论不变；本篇是它的一个具体追问——**"专门写一个 starter 来做升级"**——的回答：

- 策略 A 的"单基线 + BOM + 流水线"里的 BOM/父 POM 才是升级开关；starter 只做能力与守门；
- 策略 B 的"core + 多版本 Starter"是方案 C，只在有老应用时启用；
- 策略 D/E、shade 等归入方案 F 反模式。

**下一步落地设计**（父 POM 怎么写、Enforcer 规则、starter 运行时版本守卫的类与测试）见《[cb-common-SpringBoot版本基座实施方案.md](cb-common-SpringBoot版本基座实施方案.md)》。

---

## 6. 参考依据

- Maven — Introduction to the Dependency Mechanism（dependencyManagement 优先于依赖仲裁、BOM import 优先级）：<https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html>
- Maven Enforcer Plugin（`requireProperty` / `requireJavaVersion` 等规则）：<https://maven.apache.org/enforcer/maven-enforcer-plugin/>
- Spring Boot 4.1 Reference — Build Systems（parent / 不用 parent 时 import `spring-boot-dependencies`）：<https://docs.spring.io/spring-boot/4.1/reference/using/build-systems.html>
- 本仓库既有文档：《cb-common-springboot升级与多版本兼容方案.md》《cb-common基座架构方案-官方依据与选型对比.md》《Spring-Boot-Starter官方指引解读与cb-common落地对照.md》