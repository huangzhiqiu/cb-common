# 03 · Java / Spring Boot 多模块实战

> 本篇把 Graphify 落到你的真实技术栈：**JDK 21、Spring Boot、Maven 多模块（`mvnw`）、cb-common 公共基座、聊天应用（WebSocket / 状态机 / 多模块拆分）**。
>
> 核心心态：**Graphify 是一张「带证据标签的结构线索图」，不是 Java 编译器，也不是 Spring 容器的运行时调用真相。** 它擅长跨文件静态关系与影响面初筛；对依赖注入、AOP、事件、动态 SQL、反射等运行时装配，必须回源码、IDE 调用层级和测试确认。

---

## 目录

1. [第一次该在哪个仓库建图](#1-第一次该在哪个仓库建图)
2. [多模块与忽略规则](#2-多模块与忽略规则)
3. [推荐的本地建图步骤](#3-推荐的本地建图步骤)
4. [Java 能解析到什么程度](#4-java-能解析到什么程度)
5. [Spring 生态的能力边界（重要）](#5-spring-生态的能力边界重要)
6. [典型问题查询配方](#6-典型问题查询配方)
7. [与重构、测试、小步提交闭环结合](#7-与重构测试小步提交闭环结合)
8. [文档/SQL/ADR 要不要一起建](#8-文档sqladr-要不要一起建)
9. [多仓库与 Home Repo 配合](#9-多仓库与-home-repo-配合)
10. [保鲜、Hook 与 CI 的克制用法](#10-保鲜hook-与-ci-的克制用法)
11. [30 分钟验收清单](#11-30-分钟验收清单)

---

## 1. 第一次该在哪个仓库建图

**不建议**直接在 `C:\Users\Administrator\Desktop\项目基础包建设` 外层目录建图，原因：

- 该目录是外层 Git 仓，且包含大量第三方参考克隆（`01`–`04` 下的十几个 repo）、文档、图片和与 Java 工程无关的内容；
- 图会混入大量外部代码节点，社区聚类和 god node 被噪声主导；
- `graphify-out/` 容易包含你不打算分析的路径与片段，误提交风险高。

推荐顺序：

1. **第一个图**：选一个较小、可编译、模块数少的 Maven 模块或一个独立小服务（几百个 Java 文件以内），验证解析质量与查询习惯。
2. **第二个图**：在 `cb-common` 的**聚合工程根目录**（含根 `pom.xml`、能看到各 starter 模块）建图，便于分析模块间依赖与公共 API。
3. **再之后**：聊天应用 这类多模块、含 WebSocket/状态机的应用，按聚合根或业务域拆图。

> 开源 Graphify 一张图对应一个本地文件夹。若聚合根通过相对路径包含所有模块源码，在聚合根运行即可覆盖；若模块分散在不同目录且没有共同父目录，需要选共同祖先（可能引入无关文件）或分仓建图后通过 MCP 多实例/文档关联。

---

## 2. 多模块与忽略规则

Graphify 的文件探测会遵守 `.gitignore`，并支持 `.graphifyignore`（语法类似忽略规则）。对 Maven 工程，建议确保以下内容被忽略：

```gitignore
# 构建产物
target/
**/target/
build/
out/

# 生成代码（MapStruct / QueryDSL / 注解处理器 / Protobuf 等）
**/generated-sources/
**/generated-test-sources/

# 依赖与二进制
*.jar
*.war
*.class
.mvn/wrapper/

# IDE（按需）
.idea/
*.iml
.vscode/

# Graphify 自身产物（默认不提交，见 02 篇）
graphify-out/
```

若仓库根的 `.gitignore` 已忽略 `target/`（Maven 项目通常已有），Graphify 会自动跳过；`.graphifyignore` 用于**只对 Graphify 生效**、不想影响 Git 的额外排除，例如：

```text
# .graphifyignore
**/target/
**/generated-sources/
**/src/test/resources/fixtures/
large-vendor-sources/
docs/reference-clones/
```

> 不要为了图小而忽略 `src/main/java` 下的业务模块；排除的应是构建产物、生成代码、第三方源码与大体积夹具。

---

## 3. 推荐的本地建图步骤

在选定的 Maven 聚合根（Windows PowerShell）：

```powershell
cd D:\path\to\cb-common   # 示例：换成你的实际路径

# 纯代码、零模型调用起步
graphify extract . --code-only
graphify cluster-only . --no-label

# 看枢纽：通常是核心自动配置、公共工具、基础 Service
graphify god-nodes --top 15

# 看总体统计（节点/边/社区/置信标签数量）
# 可通过 MCP graph_stats，或查看 GRAPH_REPORT.md 开头
start graphify-out\GRAPH_REPORT.md
start graphify-out\graph.html
```

如果工程含较多 SQL/DDL（例如有 `schema.sql`、Flyway/Liquibase 脚本、MyBatis XML），可安装 SQL grammar extra 后再抽取：

```powershell
uv tool install "graphifyy[sql,terraform]"
graphify extract . --code-only
```

> SQL extra 提升对 `.sql` 等文件的解析，但**不等于理解 MyBatis 动态 SQL 与 Mapper 接口绑定**（见下节）。

查询时优先使用真实符号名，例如：

```powershell
graphify query "TraceId"
graphify query "WebSocket"
graphify path "AuthController" "UserMapper" --undirected
graphify explain "CommonResult"
```

---

## 4. Java 能解析到什么程度

Graphify 的代码抽取基于 tree-sitter Java grammar，属于**语法/AST 级**解析。相对可靠的 `EXTRACTED` 关系通常包括：

- `package`、`import`、类型声明（class/interface/enum/record）；
- 方法、构造器、字段的定义与位置；
- 显式的方法调用、字段访问、`new` 对象创建；
- `extends` / `implements` 等显式继承与实现；
- 同文件/可由导入直接确定的类型引用。

跨文件解析器会进一步尝试绑定调用目标（`INFERRED`），但 Java 的很多关系**不是简单 import 就能唯一确定**：重载、接口多实现、泛型擦除、静态导入、内部类、Lombok 生成方法等都可能导致 `INFERRED` 分数不高或被标 `AMBIGUOUS`。

因此：

- `EXTRACTED` 边：可作为较可靠的静态事实引用（仍建议点开行号核对版本/分支）。
- `INFERRED` 边：看置信度，作为候选调用关系。
- `AMBIGUOUS` 边：存在多个候选目标，**不要当成唯一结论**。

---

## 5. Spring 生态的能力边界（重要）

Spring 的核心是运行时容器与动态代理，大量调用关系在源码里没有直接的「A 调用 B 实现」语句。下表列出常见机制在图中的典型表现与你的验证手段。

| 机制 | 静态图可能的表现 | 为什么不完整 / 易误判 | 正确验证方式 |
|---|---|---|---|
| **依赖注入**（`@Autowired`/构造器注入接口） | 能看到字段/构造参数类型是接口；接口到实现类的绑定可能是 `INFERRED`/`AMBIGUOUS` | 一个接口多个实现、`@Qualifier`、`@Primary`、条件装配、`@Profile`、配置类 `@Bean` 决定最终实现 | 看 `@Qualifier`/配置类；IDEA「Go to Implementation」「Find Usages」；ApplicationContext/测试 |
| **AOP / 切面**（日志、事务、权限、traceId） | 切点表达式与被切方法之间可能没有显式调用边；切面可能表现为相对孤立的社区 | 代理在运行时生成，`execution(* ..)` 表达式匹配不是普通方法调用 | 核对切点表达式、`@Around` 通知；写集成测试观察调用链/日志 |
| **`@Transactional`** | 看不到「开启/提交/回滚事务」的运行时边 | 事务由代理与事务管理器织入，自调用还会导致代理失效 | 结合传播级别与自调用规则，用测试验证回滚 |
| **事件机制**（`ApplicationEventPublisher` / `@EventListener`） | 发布点与监听者可能无直接调用边，或被低置信关联 | 发布/订阅是运行时分派，事件类型层级与条件过滤增加不确定性 | 搜事件类型与 `@EventListener`/`ApplicationListener`；链路日志 |
| **MyBatis / JPA** | Mapper 接口方法、XML statement、SQL 表之间可能部分关联；动态 SQL 分支难完整 | Mapper 是动态代理实现；XML 与接口靠命名空间/id 绑定；`<if>`/`<foreach>` 是运行时 SQL | IDEA MyBatis 插件跳转、XML id 对照、实际 SQL 日志、测试库验证 |
| **WebSocket**（`@MessageMapping`/Handler/拦截器） | 能看到类与注解，但消息类型→Handler→Service 的路由可能断裂 | 消息按类型/目的地在运行时分派，可能还有自定义编解码与代理层 | 抓消息类型与路由配置；用集成测试/客户端模拟验证 |
| **状态机**（Spring StateMachine / COLA） | 状态、事件、Action 可能形成较分散节点 | 转换由配置与运行时事件驱动，守卫/动作是反射或 Bean 名关联 | 对照状态机配置与状态图，写状态转换测试 |
| **反射 / SPI / 注解处理器** | `Class.forName`、字符串类名、`ServiceLoader`、生成代码可能缺边 | 目标在编译期/运行时才确定；生成源码默认被忽略 | 查 `META-INF/services`、注解处理器产物、配置文件 |
| **Feign / HTTP / MQ 跨服务** | 跨进程没有语言级调用边；最多靠 URL/topic 字符串形成弱关联 | 调用发生在网络与序列化层，不属于同一 AST | 接口契约、配置、消息 topic 清单、链路追踪（traceId） |
| **Lombok / MapStruct** | 生成的 getter/builder/转换方法可能缺失或被当成未使用 | 方法在编译期生成，源码中不存在 | 不据「未引用」删除；看 `target/generated-sources` 与编译结果 |

**结论**：当 Graphify 告诉你「某方法没有调用方 / 某 Bean 未被使用」时，在 Spring 工程里这**极可能是静态解析盲区，而不是可安全删除的证据**。官方 FAQ 也明确：先确认动态与外部调用方，再提最小改动与测试。

---

## 6. 典型问题查询配方

下面是结合你日常开发的提问方式。CLI/MCP/助手对话均可；MCP 工具名见括号。

### 6.1 调用链追踪

- 「Controller 到数据库」：
  - 先定位入口：`graphify query "XxxController"`（`query_graph`）；
  - 再追路径：`graphify path "XxxController" "XxxMapper" --undirected`（`shortest_path`）；
  - 对断裂处（如 Mapper、事件、WebSocket 路由）回到 IDE 与 XML/配置补齐。
- 「谁调用了 `cb-common` 的这个公共方法」：
  - `graphify explain "MethodName"` 看邻居与度数（`get_node`/`get_neighbors`）；
  - 多实现/重载时用更完整的类名与方法签名。

### 6.2 改动影响面（blast radius）

- 改公共类/方法前：
  1. `graphify god-nodes --top 20` 确认它是否枢纽；
  2. `get_neighbors` / `query_graph`（BFS，`depth` 2–3）取候选调用方；
  3. 列出 `INFERRED`/`AMBIGUOUS` 边，用 IDE Find Usages 与编译器核对；
  4. 在改动分支运行相关模块测试。
- PR 影响（需 GitHub CLI 与 GitHub 仓库）：`list_prs` / `get_pr_impact` / `graphify prs`；本地 Git 仓库则以 `update` 后的图 + 人工 diff 为主。

### 6.3 模块边界与循环依赖

- 查看聚类社区：`get_community` 或打开 `graph.html` / Obsidian canvas，观察节点是否按 Maven 模块/业务域聚集。
- 若一个社区横跨多个本应独立的模块，或存在异常「桥接节点」，可能提示耦合过重、循环依赖或公共类放错位置。
- Graphify 的模块聚类是**基于源码关系的无监督结果**，不等同于 Maven 模块依赖；模块循环依赖仍以 `mvn dependency:tree`、Enforcer 规则和编译结果为准（与你 cb-common 的 Enforcer 守门方案互补）。

### 6.4 WebSocket / 日志切面 / traceId 专题

- 用 `query "WebSocket"`、`query "TraceId"`、`query "LogAspect"` 找候选节点与社区；
- 对 `@MessageMapping`、切面切点、拦截器注册等运行时绑定，把图当「文件清单生成器」：让它帮你列出相关类与配置，再逐个核对路由/切点；
- 跨进程（客户端→网关→服务→MQ）无法连成一条静态边，需要结合 traceId 日志与链路追踪。

### 6.5 新人 onboarding

- 先读 `GRAPH_REPORT.md` 的 God Nodes、社区与建议问题，建立「核心抽象地图」；
- 用 `explain` 逐个认识核心 Service/自动配置类；
- 让助手基于图给出「模块职责 + 关键入口 + 不确定点」，但要求每条结论附 `file:line`，并明确哪些是 `AMBIGUOUS`。

---

## 7. 与重构、测试、小步提交闭环结合

建议把 Graphify 放在「理解与列影响面」这一步，而不是让它直接改代码：

```mermaid
flowchart LR
    A["要改的公共 API/行为"] --> B["Graphify 取候选调用链与影响面"]
    B --> C["标注 INFERRED/AMBIGUOUS 盲区"]
    C --> D["IDEA 调用层级 + 编译器 + 配置/XML 核对"]
    D --> E["新分支小步修改 + 补/改测试"]
    E --> F["mvnw test / 相关模块验证"]
    F --> G["精确 Git 提交（只 add 本次文件）"]
    G --> H["graphify update 刷新图"]
```

- 与你的 Git 习惯一致：**新分支、小步提交、不 `git add -A`**；Graphify 产物默认不进提交。
- 对 cb-common 这类被多方引用的基座，影响面分析后优先保证二进制/API 兼容、BOM/版本与 Enforcer 规则，而不是仅凭图判断「没人用就删」。
- 若使用 AI 助手按图改代码，在任务描述中要求：
  - 先列出将修改的文件与调用方；
  - 对动态绑定（Spring/MyBatis/WebSocket）显式说明不确定性；
  - 给出需要运行的 `mvnw` 测试命令；
  - 不自动安装 hook、不自动提交、不修改全局配置。

---

## 8. 文档/SQL/ADR 要不要一起建

- **纯代码图（`--code-only`）**：免费、快、无外发，适合日常调用链与影响面分析，应作为默认。
- **纳入 Markdown/ADR/SQL/配置**：能建立「文档↔代码」「表结构↔实体/Mapper」的跨文件关联，但语义抽取会调用模型（助手模型、云端 key 或本地 Ollama），产生 token 与数据外发。
- 折中方案：
  - 只对 `docs/`、`db/`、`*.sql` 等非代码语料单独建一个图，或在你确认模型后端与成本后全量抽取；
  - 敏感架构文档使用 `--code-only` 或本地 Ollama（`graphifyy[ollama]` + `OLLAMA_MODEL`）；
  - 把 ADR、Home Repo 的 `docs/areas/*.md` 作为语义节点，帮助回答「为什么这么设计」，但文档与代码的关联边多为 `INFERRED`，需核对。

---

## 9. 多仓库与 Home Repo 配合

在 [40-HomeRepo家仓库模式](../40-HomeRepo家仓库模式/README.md) 的体系下：

- Home 仓负责「有哪些仓库、各自职责、共享规范、跨仓导航」；Graphify 负责「单个仓库内部结构」。
- 可在 Home 的业务域文档或仓库指针后补充图谱元信息，例如：

  ```markdown
  - cb-common（公共基座）: D:\code\cb-common。
    图谱：graphify-out/（在仓根运行 graphify extract . --code-only）；
    更新：graphify update .；MCP：graphify-mcp D:\code\cb-common\graphify-out\graph.json。
    注意：Spring 注入与自动配置绑定以 IDE/配置类为准。
  ```

- 跨仓的 HTTP/Feign/MQ 关系不属于任一单仓 AST，建议在 Home 的 `docs/areas/*.md` 或 ADR 中用文字/时序图维护契约，Graphify 单图不会自动把多个 Git 仓库连成一张调用图（托管版面向跨仓场景，但是否上云需评估）。
- 若要让 opencode 同时查多个本地图，可注册多个 MCP server 别名（`graphify-cbcommon`、`graphify-chattool`），或在不同工作目录启动对应进程。

---

## 10. 保鲜、Hook 与 CI 的克制用法

| 方式 | 建议 |
|---|---|
| 手动 `graphify update .` | **推荐起步**。在完成一组改动、准备做影响分析或让 agent 查图前运行；纯代码增量成本低。 |
| `graphify watch .` | 本地高频重构时可开一个终端；文档变更仍需手动语义更新。 |
| `graphify hook install` | **谨慎**。会修改当前仓库 `.git/hooks` 并在 checkout/merge/rebase 后运行；不要在含大量无关改动的外层仓或团队共享仓贸然安装。先 `graphify hook status`，确认已有 hook 未被破坏。 |
| CI 建图 | 可在独立 job 固定版本运行 `extract --code-only` + `cluster-only --no-label` 并归档报告；先作为**参考产物**，不要立刻设为合并门禁。 |
| 团队共享 `graph.json` | 仅在代码可共享的内部仓库评估；注意产物含路径/片段，且版本 schema 随 `0.x` 变化。 |

---

## 11. 30 分钟验收清单

在一个小模块上完成后，用下列问题检验图谱是否有用（并记录答错/断裂的位置）：

1. `god-nodes` 前 10 是否符合你对核心类的认知？有没有把第三方生成类、测试夹具误当枢纽？
2. 选一条已知的 `Controller → Service → Mapper/Repository` 链路，`path`/`query` 能命中几跳？哪些边是 `INFERRED`/`AMBIGUOUS`？
3. 找一个接口多实现的 Spring 注入点，看图是否正确区分实现，还是标了歧义？
4. 找一个 `@EventListener` 或 WebSocket 消息分发点，确认静态图在哪里断裂——这正是需要 IDE/测试补位的地方。
5. `GRAPH_REPORT.md` 建议的「疑似未使用方法」中，是否有 Lombok/MyBatis/Spring 入口被误报？（预期会有，切勿直接删除。）
6. 改动一个方法后运行 `graphify update .`，确认 `graph.json` 与报告刷新、耗时可接受。
7. 在 opencode/MCP 中调用一次 `graph_stats` 与 `query_graph`，确认绝对路径与进程正常。

把第 3–5 项的典型盲区记录到本目录或项目 ADR，形成「本仓 Graphify 可信度说明」，后续让 AI 使用图谱时一并参考。
