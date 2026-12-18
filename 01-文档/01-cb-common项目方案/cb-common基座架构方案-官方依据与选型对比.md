# cb-common 基座架构方案：官方依据、选型对比与推荐路线

> 目标：把 `cb-common` 做成团队公共**基座**，核心诉求是能持续跟随 Spring Boot 升级；**新项目**直接引用，**旧项目**可平滑改造接入。
> 本文回答：官方怎么推荐、有哪几种可行架构路线、各自代价与失效条件、推荐哪条、落地时如何保证可实施 / 可验证 / 可迁移 / 可回滚。
>
> 配套文档：
> - 升级流水线与大版本迁移 SOP：[`cb-common-springboot升级与多版本兼容方案.md`](cb-common-springboot升级与多版本兼容方案.md)
> - Starter 工程规范与最佳实践：[`../02-Starter开发规范/Spring-Boot-Starter最佳实践.md`](../02-Starter开发规范/Spring-Boot-Starter最佳实践.md)
> - 官方指引逐条解读与落地对照：[`../02-Starter开发规范/Spring-Boot-Starter官方指引解读与cb-common落地对照.md`](../02-Starter开发规范/Spring-Boot-Starter官方指引解读与cb-common落地对照.md)

## 0. 结论先行

**推荐路线（方案 A：单基线 + 分层预留 + BOM 不锁宿主 + 流水线兜底）：**

1. **主线只背一个基线**：Spring Boot 4.1.x（JDK 21、Jakarta EE 11），CI 并行验证 4.2.x；现阶段不为 SB2/3 维护兼容栈——3.5 及更早 OSS 支持均已结束（见 §3.1），背双栈收益低、成本高。
2. **结构现在就分层**：`core`（纯 Java、零容器依赖）+ `starter`（自动装配与容器适配）。这样未来若真有升不上去的老应用，扩展为多版本适配只是"加模块"，不是重写。
3. **版本治理靠 BOM 与契约**：内部 BOM 只管 `com.cb:*` 制品版本，**不反向锁死宿主的 Spring Boot 版本**；容器/框架依赖全部 `optional`，由宿主提供。
4. **升级靠流水线而非人肉**：依赖机器人提 PR、CI 多版本矩阵、API 兼容检查、大版本用官方迁移指南 + OpenRewrite 机械迁移 + 灰度（细节见配套升级 SOP）。

> 一句话：**单基线快跑，分层预留多版本能力，BOM 与契约守住兼容，流水线兜底升级**；不要在第一期就做双 Starter。

**裁决的边界（已知 / 未知）：**

| 类别 | 内容 |
|---|---|
| 已验证（本轮读取工程当前 revision） | 父 POM / starter / core / dependencies 的坐标、依赖作用域、自动配置与属性类，见 §2 |
| 官方已核对（2026-12-18） | SB 版本生命周期、官方 starter 规范、BOM 依赖管理观点、升级指南与 properties-migrator、OpenRewrite recipe 范围，见 §3 |
| **未知（PARTIAL，需先盘点再定）** | ① 存量下游应用的 SB/JDK 版本清单；② 是否存在必须长期留在 SB3.5 的应用；③ 真实 Nexus 地址与账号（当前为占位）。这些直接决定是否触发方案 B，判别动作见 §7.4 |

---

## 1. 问题界定：两类消费者，两种接入路径

基座 common 同时服务两类项目，架构必须分别满足：

```mermaid
flowchart LR
    subgraph CB["cb-common 基座"]
        CORE["core 纯 Java 内核"]
        STAR["starter 自动装配 / 适配"]
        BOM["dependencies BOM 版本治理"]
        STAR --> CORE
        BOM --> CORE
        BOM --> STAR
    end
    NEW["新项目（SB4 / JDK21）"] -->|引 starter 即装配| STAR
    OLD1["旧应用：可升级到 SB4"] -->|先自身升级，再引 starter| STAR
    OLD2["旧应用：短期无法升级（SB3.5/2.7）"] -.->|方案 B 触发后| ADAPT["预留：多版本适配模块（暂不实现）"]
    ADAPT --> CORE
```

- **新项目**：引入 `cb-common-starter` 一个依赖，按条件自动装配日志 / traceId / WebSocket 能力，可开关、可被自定义 Bean 覆盖。
- **可改造的旧应用**：先把自身升到 SB4/JDK21（迁移路径见配套 SOP），再以同样方式引用基座。
- **短期升不上去的旧应用**：本期不提供适配；一旦盘点确认存在，再按方案 B 增加对应版本的薄适配模块，`core` 逻辑直接复用。

> 关键区分：**纵向**（common 自己跟随 SB 升级）与**横向**（common 被不同 SB 版本的应用依赖）是两件事，策略不同，不能混在一个设计里。

---

## 2. 证据基线：工程当前现状（本轮读取）

以下事实来自本轮对磁盘当前 revision 的读取，作为方案落点的对照基准。

### 2.1 工程坐标与模块

| 模块 | 坐标 / 角色 | 关键事实（读取自 POM） |
|---|---|---|
| 父工程 | `com.cb:cb-common-starter-parent:1.0.0-SNAPSHOT`（pom） | 继承 `spring-boot-starter-parent:4.1.3`；`java.version=21`；模块 `dependencies / core / starter`；`distributionManagement` 指向占位 Nexus（`http://nexus.local/...`，地址待替换） |
| BOM | `com.cb:cb-common-dependencies:1.0.0-SNAPSHOT`（pom） | `import` `spring-boot-dependencies:4.1.3`；管理 `cb-common-core`、`cb-common-starter` 版本；独立 BOM 不继承业务父 POM，避免循环 |
| 内核 | `com.cb:cb-common-core` | 纯 Java：trace 上下文 / 作用域 / ID 生成；仅 `slf4j-api`（optional）+ test 作用域 `spring-boot-starter-test`，无 servlet / spring-web 编译依赖 |
| 装配 | `com.cb:cb-common-starter` | SB4/jakarta 适配 + 自动装配；日志切面、traceId、HTTP/Service/WebSocket 能力 |

### 2.2 starter 依赖作用域现状（读取自 `cb-common-starter/pom.xml`）

| 依赖 | 作用域 / 标记 | 设计意图 |
|---|---|---|
| `cb-common-core` | 编译依赖 | 复用纯内核 |
| `org.projectlombok:lombok` | `provided` + `optional` | 编译期生成访问器，不向下游传递 |
| `slf4j-api` | `optional` | 门面，运行时由宿主日志实现提供 |
| `spring-boot-configuration-processor` | `optional` | 编译期生成配置键元数据 |
| `spring-boot-autoconfigure-processor` | `optional` | 编译期生成条件预过滤元数据 |
| `spring-boot-autoconfigure` / `aspectjweaver` / `spring-web` / `jakarta.servlet-api` / `spring-websocket` / `spring-messaging` | `optional` | 容器/框架能力，由宿主提供，不强制传递版本 |
| `spring-boot-starter-test` / `-web` / `-websocket` | `test` | 仅测试期，不传递 |

### 2.3 自动装配现状（读取自 `autoconfigure` / `config` 包）

- `CbCommonLogAutoConfiguration`：`@AutoConfiguration` + `@EnableConfigurationProperties(CbCommonLogProperties.class)` + 总开关 `@ConditionalOnProperty(cb.common.log.enabled, matchIfMissing=true)`。
- 三个嵌套 `@Configuration(proxyBeanMethods=false)` 能力类：Servlet 过滤器、AOP 切面、WebSocket，分别用 `@ConditionalOnClass(name=...)` 保护可选依赖。
- 属性类 `CbCommonLogProperties`：前缀 `cb.common.log`，嵌套 `trace / http / service / websocket`，访问器由 Lombok 生成。
- 登记文件：`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`（4.1 现行机制，未使用 `spring.factories` 注册自动配置）。

> 现状与官方规范的逐条符合性（16 项对照、待补项）见官方指引解读文档 §4.2，本文不重复展开。

---

## 3. 官方依据（2026-12-18 核对）

### 3.1 Spring Boot 版本生命周期（决策"背几个基线"的事实基础）

数据来源：Spring 官方 generations API（`api.spring.io/projects/spring-boot/generations`）与 endoflife.date，核对于 2026-12-18。

| SB 版本 | 首发 | OSS 支持结束 | 商业支持结束 | 最新 OSS 补丁 | 对基座的建议 |
|---|---|---|---|---|---|
| 4.2.x | 2026-11-30 | 2027-12-31 | 2028-12-31 | 4.2.1 | 新特性线，CI 并行验证，生产观察补丁后跟进 |
| 4.1.x | 2026-06-30 | 2027-07-31 | 2028-07-31 | 4.1.4 | **当前主线基线**（工程现用 4.1.3，可跟进补丁） |
| 4.0.x | 2025-11-30 | 2026-12-31（约两周后） | 2027-12-31 | 4.0.11 | 不建议新立项使用，直接上 4.1/4.2 |
| 3.5.x | 2025-05-31 | 2026-06-30（已结束） | 2032-06-30（仅商业合同） | 3.5.16 | 无商业合同不兼容 |
| 3.4 / 3.3 及更早 | 2024 及以前 | 已结束 | 陆续结束 | — | 不兼容 |
| 2.7.x | 2022-05 | 2023-06（已结束） | 2029-06（仅商业合同） | 2.7.18 | javax 时代，仅存量过渡 |

**结论：** 免费开源修复只覆盖 4.0 / 4.1 / 4.2；3.5 及更早 OSS 已 EOL。基座第一期对齐 4.1、验证 4.2，不背 2.x/3.x 兼容栈。

### 3.2 官方对 Starter / 自动配置的硬性建议

来自官方《Creating Your Own Auto-configuration》（4.1，本地归档见 `02-参考资料/02-spring-boot-starter/`）：

- 自动配置类标注 `@AutoConfiguration`，登记在 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`，一行一个全限定类名；自动配置不被组件扫描、自身不开扫描。
- 可选依赖用 `@ConditionalOnClass` 保护；默认 Bean 用 `@ConditionalOnMissingBean` 允许覆盖；功能开关用 `@ConditionalOnProperty`。
- 配置键使用自有命名空间，不占用 `spring` / `server` / `management`。
- **starter 模块本质是空依赖聚合 jar**：不应包含对典型用法非必需的可选依赖；容器/框架依赖由宿主提供。
- 第三方 starter 命名**不以 `spring-boot` 开头**。

### 3.3 官方对依赖管理（BOM）的观点

- `spring-boot-dependencies` 是一套经过针对性测试的精选依赖版本集；官方明确：**覆盖其中版本可能引发兼容问题，需谨慎**；Spring Framework 版本由 SB BOM 管理，不建议自行指定。
- 不继承 `spring-boot-starter-parent` 时，可用 `scope=import` 引入 SB BOM 获取依赖管理。
- 对共享库作者的推论（结合 starter 规范）：**库自身不要把某个 SB 版本强制传递给宿主**；把可能与宿主冲突的容器依赖标记 `optional`，让宿主的 BOM / 版本决定实际版本。

### 3.4 官方升级指南要点

来自官方《Upgrading Spring Boot》：

- 升级说明始终是对应版本 release notes 的第一项；跨多个版本时，必须回看中间跳过版本的 notes。
- **properties-migrator**：以 `runtime` 依赖加入，启动时分析环境、打印诊断并临时迁移重命名/移除的配置；`spring.properties.migrator.fail` 取值 `never`（默认）/ `on-error` / `on-warning`；`@PropertySource` 后期加入的属性不纳入；迁移完成后必须移除该依赖。
- 大版本跨迁（如 3.x→4.x）参考官方 wiki 迁移指南；OpenRewrite 的 `UpgradeSpringBoot_4_0` recipe 可机械完成 BOM/parent 升级、starter 重命名、测试注解替换、属性迁移、Framework 7 / Security 7 / Hibernate 7.1 等链式改造；但 recipe 对 Jackson 2 走保守路线（加兼容 shim、保留 Jackson 2 imports），完整迁到 Jackson 3 需人工二遍。

> 升级流水线（Renovate/Dependabot、CI 矩阵、japicmp、灰度 SOP）的具体配置见配套《升级与多版本兼容方案》§3.5/§3.6，本文聚焦架构选型。

---

## 4. 候选方案对比

下列候选是机制不同的完整路线，按同一组约束比较：消费者为新项目 + 可改造旧项目；基座要能跟随 SB 升级；团队当前为 JDK21/SB4 体系。

### 4.1 候选一览

| 维度 | A. 单基线 + 分层预留（推荐） | B. core + 多版本适配 Starter | C. 分支维护 | D. 单 jar 条件/反射双栈适配 | E. Maven profile/classifier 出多版本 jar |
|---|---|---|---|---|---|
| 机制 | 只发 SB4 一个 starter；core 与装配分层；未来加适配模块 | core 纯逻辑；boot2/boot3/boot4 各一个薄 starter 分别适配 | main 跟 SB4，release/3.x 分支维护 SB3.5 | 一个 jar 内用 `@ConditionalOnClass` + 反射同时兼容 javax/jakarta | 同一源码按 profile 切依赖与源码目录，产出多 classifier 制品 |
| Owner | 基座团队一个主线 | 基座团队维护多套适配 + 多 CI 矩阵 | 基座团队双分支 cherry-pick | 基座团队 | 基座团队 |
| 最大代价 | 服务不了未升级的老应用（需先升级） | 多套适配代码、多版本测试矩阵、EOL 包袱长期挂着 | 核心修复要双分支同步，易漏；分支增多混乱 | 同一编译单元不能同时引用 javax/jakarta 类，需隔离源码/反射，复杂易错 | 构建/发布/CI 复杂，IDE 体验差 |
| 失效条件 | 出现短期无法升到 SB4、又必须用基座能力的应用 | 老应用清零或全部升级后，适配线失去存在意义 | 差异大到适配层无法共用时被迫选它 | 仅适合极小型工具库；能力稍复杂即失控 | 历史遗留方案，新库不建议 |
| 恢复成本 | 低：退回上一发布版本即可 | 中：废弃适配模块需确认无消费者，观察一个窗口 | 高：分支合并/回退易丢修复 | 高：双栈纠缠后拆出单栈成本大 | 高：构建脚本与产物约定难以回退 |
| 适用场景 | 所有 CB 应用都能统一到 SB4（当前判断） | 存在短期无法升级的 SB2/3 应用且要长期共存 | 新旧版本差异极大、适配层无法共用 | 不推荐 | 不推荐 |

### 4.2 决策树

```mermaid
flowchart TD
    Q1{"盘点：是否存在短期无法升级到 SB4 的应用？"} -->|否，全部 SB4/JDK21| A["方案 A：单基线 SB4.1/4.2 + core/starter 分层<br/>BOM 不锁宿主 + 流水线兜底"]
    Q1 -->|是| Q2{"老应用数量与维护周期？"}
    Q2 -->|少量、过渡一个版本周期| B["方案 B：core + boot3/boot2 薄适配 starter<br/>明确 EOL 与淘汰计划"]
    Q2 -->|差异极大、长期并行| C["方案 C：分支维护（main=SB4，release/3.x=SB3.5）"]
    A --> G["CI 矩阵 + 依赖机器人 + API 兼容检查 + 升级 SOP"]
    B --> G
    C --> G
```

### 4.3 被拒绝方案的决定性理由

- **D（单 jar 双栈适配）**：javax 与 jakarta 类型在同一编译单元不可共存，靠反射/类隔离绕开，条件判断与测试矩阵复杂度随能力数量线性上升；与官方"能力拆独立嵌套配置类、可选依赖 optional"的方向相悖。仅当是无容器 API 的纯工具库时才可考虑，本基座含 Filter/AOP/WebSocket 容器适配，不适用。
- **E（profile/classifier 多制品）**：构建与发布矩阵复杂、IDE 解析体验差；现代实践用"多模块 + 各自 BOM 隔离"替代（方案 B 的模块级隔离即 Archimedes 实证模式）。
- **C（分支维护）**：只有在适配层无法共用 core 时才省心；代价是核心 bugfix 双分支 cherry-pick 易漏。当前 core 已按纯 Java 设计，具备共用条件，优先不选 C。

---

## 5. 推荐方案（A）的采用合同

### 5.1 模块结构与依赖边界

```mermaid
flowchart TD
    PARENT["cb-common-starter-parent（pom）<br/>统一版本/插件/Nexus；继承 SB4.1.3 parent；JDK21"]
    BOM["cb-common-dependencies（BOM）<br/>只管 com.cb:* 版本；不反向锁宿主 SB"]
    CORE["cb-common-core<br/>纯 Java 内核：trace 上下文/作用域/ID 生成/脱敏/模型<br/>零 servlet/spring-web 编译依赖"]
    STAR["cb-common-starter<br/>自动装配：条件注解 + @Bean + 配置属性 + 容器适配"]
    FUT["（预留，暂不实现）cb-common-springboot3-starter<br/>若方案 B 触发时新增，复用 core"]
    PARENT --> BOM
    PARENT --> CORE
    PARENT --> STAR
    STAR --> CORE
    FUT -.-> CORE
```

**依赖边界规则：**

1. `core` 不 import 任何 `jakarta.servlet` / `org.springframework.web` / AOP / WebSocket 类型；这些只出现在 `starter`。
2. `starter` 中所有容器/框架依赖 `optional=true`；编译期工具（Lombok、两个 processor）`provided/optional`；测试依赖 `test` 作用域。
3. BOM 只管理内部制品版本与确实需要统一的少数三方库；**不把宿主的 SB 版本钉死**。下游应用自己的 SB BOM 在其 `dependencyManagement` 中优先 import。
4. 对外只暴露稳定的 `com.cb.common.*` 公共 API（注解、配置键、工具类、SPI）；内部实现可随升级重构。

### 5.2 对外契约面（向后兼容的冻结基线）

| 契约面 | 现状 / 约定 | 兼容约束 |
|---|---|---|
| 公共 API 包 | `com.cb.common.*`（注解、上下文管理器、配置类） | 新增类/方法属 MINOR；删除/改签名/改返回类型属 MAJOR，须走版本升级与迁移说明 |
| 配置键 | 前缀 `cb.common.log`（自有命名空间） | 新增配置项带默认值、向后兼容；重命名/移除属 MAJOR |
| 自动配置注册 | `AutoConfiguration.imports` 登记 | 自动配置类全名变更需配 `AutoConfiguration.replacements` |
| 依赖坐标 | `com.cb:cb-common-core` / `cb-common-starter` / `cb-common-dependencies` | 坐标不变；版本号 SemVer |
| 运行时依赖假设 | 宿主提供日志门面、Servlet/AOP/WebSocket 能力（可选） | 缺能力时对应能力静默不装配，不致启动失败 |

### 5.3 版本治理

- **SemVer**：`MAJOR.MINOR.PATCH`。PATCH=bugfix 不改公共 API；MINOR=向后兼容新能力；MAJOR=不兼容 API 变更，或最低支持 SB 大版本上移。
- **版本解耦**：common 版本号不内嵌 SB 版本；用兼容矩阵声明"哪个 common 支持哪个 SB 范围"。
- **兼容矩阵**（随发布维护）：

| cb-common | 最低 SB | 已验证 SB | JDK | 制品 | 状态 |
|---|---|---|---|---|---|
| 1.0.x | 4.1 | 4.1.3 / 4.2.x | 21 | `cb-common-starter`（jakarta） | 当前主线 |
| 1.x 兼容线（可选，方案 B 触发后） | 3.5 | 3.5.x | 17/21 | `cb-common-springboot3-starter` | 仅在有老应用时启用，随商业支持周期淘汰 |

### 5.4 下游接入方式（推荐）

宿主应用自身先 import 自己的 SB BOM（优先级最高），再引入基座 BOM 与 starter：

```xml
<dependencyManagement>
  <dependencies>
    <!-- 1) 宿主自己的 SB BOM 放最前，决定框架版本 -->
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-dependencies</artifactId>
      <version>${spring-boot.version}</version>
      <type>pom</type><scope>import</scope>
    </dependency>
    <!-- 2) 再引入基座 BOM 管内部制品版本 -->
    <dependency>
      <groupId>com.cb</groupId>
      <artifactId>cb-common-dependencies</artifactId>
      <version>1.0.0</version>
      <type>pom</type><scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>

<dependencies>
  <dependency>
    <groupId>com.cb</groupId>
    <artifactId>cb-common-starter</artifactId>
  </dependency>
</dependencies>
```

---

## 6. 关键性质设计：可验证 / 可迁移 / 可恢复

```mermaid
flowchart TD
    BASE["基座 cb-common<br/>契约面冻结 + 版本治理"]
    C1["向后兼容<br/>旧消费者编译运行不报错"]
    C2["可迁移<br/>core 复用，薄壳扩多版本"]
    C3["可回滚<br/>上一制品可读，版本切回"]
    C4["可验证<br/>切片测试 + 矩阵 + API 对比 + 冒烟"]
    BASE --> C1
    BASE --> C2
    BASE --> C3
    BASE --> C4
    C1 -. 由可验证守护 .-> C4
    C2 -. 分层前提 .-> BASE
```

### 6.1 向后兼容（Backward Compatible）

| 检查项 | 判定方式 / oracle |
|---|---|
| 旧 reader 读新 writer 输出 | 基座对外 API/配置键：旧消费者在新 common 版本下编译与运行不报错；新增字段/配置项有默认值，旧代码不感知 |
| 新 reader 读旧 writer 输出 | 配置绑定：旧 `application.yml`（既有键）在新版本仍可绑定；重命名键由 properties-migrator 过渡期提示 |
| 演进证据边界 | 仅对已纳入契约面的 API/配置键作兼容承诺；未公开的内部类、内部包不承诺兼容 |
| 共存窗口 | 下游升级 common 版本时，允许与宿主自身 SB 升级分两步走；先升 common 补丁，再升 SB 大版本 |

> 反例自查：若在 MINOR 版本删除一个公共方法或改配置键默认值，旧消费者会在编译/启动期失败——此类变更必须标 MAJOR 并附迁移说明，不得混入 PATCH/MINOR。

### 6.2 可迁移（可扩展到多版本）

- `core` 与容器适配分离，是未来扩展适配模块的前提：新增 `cb-common-springboot3-starter` 时，只写容器薄壳委托 core，不改内核。
- 自动配置按能力拆嵌套配置类，缺类时整体跳过某能力，不牵连其他能力装配。
- 迁移路径：老应用先升自身 SB/JDK，再引基座；基座侧不承担把老应用"拉起来"的适配义务（除非方案 B 触发）。

### 6.3 可回滚（Rollback）

| 项 | 设计 |
|---|---|
| 不可变 prior state | 上一已发布 common 版本制品在 Nexus/本地仓库完整可读、仍受支持；回滚目标即该版本 |
| 切换点与范围 | 回滚 = 下游把 common 依赖版本改回上一发布版；边界覆盖代码、配置键、自动装配，不含数据库/消息等持久状态 |
| 前置条件与窗口 | common 制品不产生持久状态写入；回滚不涉及在途业务消息回放；若新版本引入了新配置键，回滚后这些键被忽略（不报错） |
| 回滚 oracle | 回滚后下游应用启动、traceId 链路、HTTP/Service/WS 日志行为与上一版本一致；以应用冒烟 + 装配测试为判据，而非仅看构建成功 |

> 反例自查：若新版本在发布流程中引入了无法回退的契约（如强制宿主升到某 SB 版本、写入不可丢弃的配置），则该版本不可回滚——发布前必须在契约评审中拦截。

### 6.4 可验证（每个测试能推翻哪种错误机制）

| 测试 | 推翻的错误机制 |
|---|---|
| `ApplicationContextRunner` 默认装配 | 推翻"自动配置未被 imports 加载 / 条件误判不匹配" |
| 用户自定义 Bean 覆盖回退 | 推翻"`@ConditionalOnMissingBean` 未让位、覆盖了用户 Bean" |
| `FilteredClassLoader` 模拟缺类 | 推翻"缺可选依赖时 NoClassDefFoundError / 启动失败" |
| 属性绑定用例（`withPropertyValues`） | 推翻"配置键前缀/嵌套绑定错误、默认值失效" |
| CI 多版本矩阵（4.1.x / 4.2.x × JDK21） | 推翻"在另一受支持 SB 小版本下编译或装配破裂" |
| japicmp / Revapi 对比上一发布版 | 推翻"PATCH/MINOR 意外破坏公共 API" |
| 最小 sample 应用端到端冒烟 | 推翻"切片测试通过但真实上下文装配链路断裂" |

---

## 7. 落地切片与路线

### 7.1 现状对照（基于 §2 证据基线）

| 项 | 现状 | 判定 |
|---|---|---|
| 分层：core 纯内核 / starter 装配 | core 无容器编译依赖，starter 承载适配 | ✅ 已具备 |
| 容器/框架依赖 optional | 全部 optional | ✅ 已具备 |
| BOM 不锁宿主 SB | BOM 管内部制品；框架版本由宿主 BOM 决定 | ✅ 方向正确（内部父 POM 继承 SB parent 仅用于可复现编译） |
| 条件保护与可覆盖 | `@ConditionalOnClass/MissingBean/Property` 齐备 | ✅ 已具备 |
| 配置键自有命名空间 | `cb.common.log` | ✅ 已具备 |
| 多版本适配扩展位 | 结构预留，未实现 boot3 starter | 🟡 预留，按需触发 |
| 多版本 CI 矩阵 / API 兼容检查 / 装配测试体系 | 现有直接单元测试，矩阵与 japicmp 待补 | ⚠️ 二期补强 |
| 下游接入文档与兼容矩阵 | 发布指南已有，矩阵待随版本维护 | ⚠️ 待补 |

### 7.2 分阶段路线

```mermaid
flowchart LR
    P1["一期（当前）<br/>单基线 SB4.1/4.2<br/>core+starter 分层<br/>BOM+optional 边界<br/>补齐装配/降级测试"]
    P2["二期（治理强化）<br/>CI 多版本矩阵<br/>japicmp API 兼容门禁<br/>依赖机器人 PR<br/>兼容矩阵与接入文档"]
    P3["三期（按需扩展）<br/>盘点确认有老应用后<br/>新增 boot3 薄适配 starter<br/>复用 core，明确 EOL 淘汰计划"]
    P1 --> P2 --> P3
```

### 7.3 一期到二期的待补动作（不改变架构方向）

1. 配置属性字段补纯文本 Javadoc（完善配置元数据 description）。
2. 显式声明 Lombok 处理器先于 configuration-processor 运行。
3. 补 `ApplicationContextRunner` 装配/覆盖回退/缺类降级/属性绑定用例。
4. CI 增加 4.1.x / 4.2.x 矩阵；接入 japicmp 对比上一发布版。
5. 维护兼容矩阵 README；Nexus 地址与账号替换为真实值。

### 7.4 开放决定与待校准项（PARTIAL）

| 待定项 | 为什么影响方案 | 最小判别动作 |
|---|---|---|
| 存量下游应用 SB/JDK 版本清单 | 决定方案 A 是否够用，还是必须触发方案 B | 盘点各在用应用的 SB 版本、JDK、是否商用支持；一周内出清单 |
| 是否存在必须长期留在 SB3.5 的应用 | 若有且长期，需评估 boot3 适配线而非推升级 | 与应用 owner 确认升级时间表与约束 |
| 真实 Nexus 仓库地址 / 账号 / 仓库策略 | 决定发布链路能否落地；当前 POM 为占位 | 提供仓库 id、URL、账号凭证配置方式 |
| starter 是否传递核心 `spring-boot-starter` | 若基座要被"空项目直接引用"，需传递核心 starter；若宿主必为 SB 应用，现状可接受 | 确认基座消费者类型（是否存在非 SB 应用） |

> 以上各项未确认前，架构结论保持"方案 A 落地、方案 B 预留"；不把未盘点出的老应用兼容写成已承诺能力。

---

## 8. 落地检查清单

**架构与边界**
- [ ] core 不依赖 servlet / spring-web / AOP / WebSocket 类型
- [ ] starter 容器依赖全部 `optional`，测试依赖 `test` 作用域
- [ ] BOM 只管内部制品，不锁宿主 SB 版本
- [ ] 公共 API 限定在 `com.cb.common.*`，内部实现不对外承诺
- [ ] 配置键使用自有命名空间，不占用 `spring/server/management`

**兼容与治理**
- [ ] 版本号 SemVer；PATCH/MINOR/MAJOR 边界清晰
- [ ] 维护 common ↔ SB ↔ JDK 兼容矩阵
- [ ] 新增配置项带默认值；破坏性变更标 MAJOR 并附迁移说明
- [ ] 回滚可退到上一发布制品，回滚后行为有冒烟 oracle

**验证**
- [ ] 装配 / 覆盖回退 / 缺类降级 / 属性绑定四类测试齐备
- [ ] CI 多版本矩阵（4.1.x / 4.2.x × JDK21）全绿
- [ ] japicmp 无意外公共 API 破坏
- [ ] 最小 sample 端到端冒烟通过

---

## 9. 参考来源

- Spring 官方 generations API（版本生命周期）：https://api.spring.io/projects/spring-boot/generations
- endoflife.date · Spring Boot：https://endoflife.date/spring-boot
- 官方《Creating Your Own Auto-configuration》(4.1)：https://docs.spring.io/spring-boot/4.1/reference/features/developing-auto-configuration.html
- 官方《Upgrading Spring Boot》：https://docs.spring.io/spring-boot/4.2/upgrading.html
- 官方依赖管理（spring-boot-dependencies BOM）：https://docs.spring.io/spring-boot/4.0-SNAPSHOT/gradle-plugin/managing-dependencies.html
- OpenRewrite Spring Boot 4 迁移 recipe：https://github.com/openrewrite/rewrite-spring/blob/main/src/main/resources/META-INF/rewrite/spring-boot-40.yml
- 本地归档：`02-参考资料/02-spring-boot-starter/`
- 本地实证参考库：`02-参考资料/01-github参考/Archimedes`（core + boot2/boot3 双 starter、模块级 BOM 隔离）、`log-record`、`eap-common-boot4`
