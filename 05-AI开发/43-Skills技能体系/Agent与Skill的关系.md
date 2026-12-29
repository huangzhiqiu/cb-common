# Agent 与 Skill 的联系和区别

> 编号：`43-概念-01`
> 类型：原创概念辨析（面向 Java 后端 / AI 辅助编程落地）
> 建立日期：2026-12-29
> 关联：[`README`](README.md)、[`编写自定义Skill.md`](编写自定义Skill.md)、[`mattpocock技能逐个说明.md`](mattpocock技能逐个说明.md)、[`pstack技能逐个说明.md`](pstack技能逐个说明.md)、[`31-AGENTS专题`](../31-AGENTS专题/README.md)、[`42-GitWorktree并行开发`](../42-GitWorktree并行开发/README.md)、[`60-编程最佳实践`](../60-编程最佳实践/README.md)
> 状态：概念整理；具体目录、字段与触发机制以各 Agent 工具官方文档和本机版本为准。

---

## 1. 一句话结论

**Agent 是“会思考、能动手、持有上下文和权限的执行主体”；Skill 是“按需加载的标准化能力包（流程 + 脚本 + 模板 + 约束）”。**

Agent 负责感知、规划、决策、调用工具与纠错；Skill 负责告诉 Agent 在某类任务上“按什么步骤、用什么脚本和资料、什么算完成”。二者是**运行时主体**与**可复用能力资产**的关系：

- Agent 加载并执行 Skill；
- Skill 本身没有独立的推理循环，不能脱离 Agent 自主运行；
- 一个 Agent 可挂多个 Skill，同一个 Skill 可被多个 Agent、多个项目复用。

> 类比：Agent 像一名有账号权限、能自己判断的员工；Skill 像岗位 SOP、操作手册、可执行脚本和检查清单。员工读了 SOP，才按统一标准做事。

---

## 2. 先把分层看清楚

Agent、Skill、Tool/MCP 不是同一层，容易被混为一谈：

```mermaid
flowchart TD
    U["用户请求 / 外部事件"] --> A["Agent 运行时<br/>LLM + 上下文/记忆 + 规划-行动-观察循环 + 权限"]
    A -->|按需发现并加载| S["Skill 能力包<br/>SKILL.md + references + scripts + templates"]
    S -->|编排并调用| T["Tool / CLI / MCP<br/>读文件、跑命令、查库、连外部系统"]
    A -->|直接调用| T
    A -->|派生/委派| B["Sub-agent / Worker<br/>独立上下文、工具与技能集"]
    B --> T
```

- **LLM** 提供推理与语言能力，但本身不持有项目状态、不能直接操作本地文件。
- **Tool / CLI / MCP** 是“手和外部系统接口”：执行一个原子动作（读文件、跑 Maven、查数据库、操作浏览器）。
- **Skill** 是“怎么用这些手的方法论与资产”：何时触发、分几步、引用哪份文档、跑哪个脚本、如何验收。
- **Agent** 是把模型、工具、上下文、权限和 Skill 组织成一个能完成任务的运行实例。

Skill 内部可以调用脚本（`scripts/`），但 **Skill 不是一个 MCP 工具，也不是一个常驻服务**；脚本被 Agent 执行，Skill 提供的是“在什么场景、以什么顺序执行”的指令与资源。

---

## 3. 核心区别对照

| 维度 | Agent（智能体） | Skill（技能） |
|---|---|---|
| 本质 | 运行中的执行主体：模型 + 上下文 + 循环 + 工具/权限 | 静态的自包含能力目录：`SKILL.md` + 脚本/参考/模板 |
| 推理与决策 | 有：规划、选工具、处理失败、决定是否求助 | 无独立推理；内容是给 Agent 的指令与知识 |
| 上下文/记忆 | 持有会话状态、任务进度，上下文随对话增长 | 默认只暴露 `name + description`；正文与资源按需加载（渐进披露） |
| 状态 | 有会话/任务状态，可被中断、恢复、派生 | 无运行时状态；文件即资产，可被复制、版本化 |
| 生命周期 | 一次会话或一个任务的运行实例，可创建/终止/并行派生 | 长期存在的文件，可随 Git 提交、打 tag、发版、分发 |
| 触发方式 | 用户请求、事件、上层编排或调度 | 模型按 `description` 自动匹配，或用户 `/skill`、路由 Agent 显式调用 |
| 复用范围 | 与具体会话、权限、工作目录绑定 | 跨 Agent、跨模型、跨项目复用（需路径/兼容性适配） |
| 典型产物 | 代码改动、PR、运行结果、决策与汇报 | 标准流程、检查脚本、模板、术语表、验收清单 |
| Java 类比（有边界） | 带模型的应用实例/服务，接收请求并调度下游、持有会话状态 | 带说明书和脚本的 `starter`：自动配置 + 模板 + 约定 + 校验 |

> Java 类比的边界：Skill 不只是代码 jar，它大量是自然语言流程与判断规则；它更接近“**可被 AI 读取的 starter + 操作手册 + 校验脚本**”。

---

## 4. 协作生命周期

1. **发现**：Agent 启动时扫描技能目录，只把每个 Skill 的 `name`、`description` 放进上下文（第 1 层），用于判断是否匹配。
2. **路由**：请求命中描述时自动加载；或由用户显式调用，或由 `poteto-mode` 这类路由型 Skill/主 Agent 点名。
3. **加载**：命中后读取 `SKILL.md` 正文（第 2 层），需要细节时再读 `references/`、执行 `scripts/`（第 3 层）。
4. **执行**：Agent 按指令调用工具/CLI/MCP，产出文件、运行测试并自检。
5. **沉淀**：同一错误反复出现、或一套流程被证明有效后，把经验固化为新的 Skill、脚本、测试或 CI 规则，形成闭环。

```mermaid
flowchart LR
    A["发现元数据"] --> B["路由/触发"]
    B --> C["加载正文与资源"]
    C --> D["执行+实证验收"]
    D --> E{"是否反复出错/流程可复用?"}
    E -->|是，且能机器判定| F["变成脚本/测试/CI/架构约束"]
    E -->|是，需判断与资料| G["沉淀为 Skill"]
    E -->|否| H["仅保留在会话/文档"]
```

---

## 5. 五组容易混淆的概念

### 5.1 Skill vs Tool / MCP / CLI

- Tool/MCP 解决“**能不能做某个动作、连到哪个系统**”；Skill 解决“**在什么场景、按什么流程、用哪些工具和脚本、达到什么标准**”。
- 一个 Skill 可以编排多个工具；一个 MCP Server 也可以被多个 Skill 调用。
- 例：`cb-common-release-check` Skill 内部调用 Maven、Git、校验脚本；这些命令和 MCP 是工具层，发布检查的顺序、准入条件和失败处理是 Skill 层。

### 5.2 Skill vs `AGENTS.md` / `CLAUDE.md`

- `AGENTS.md` 等是**常驻项目规则与事实源**，每次会话都在上下文里，适合必须每次生效的硬约束（JDK 版本、构建命令、提交边界、禁止 `git add -A`）。
- Skill 是**按需触发的专项流程包**，平时只占一行描述，适合复杂但非每次都用的任务（发布检查、海报导出、需求澄清）。
- 原则：**能被机器判定的强制规则，优先落成脚本/测试/CI，而不是只写进自然语言文档；`AGENTS.md` 只保留自动化无法覆盖的内容。** 这与 [`60` 第 04 篇](../60-编程最佳实践/04-土豆姐提示词四阶路线.md) 的“规则大扫除”和纠错倒金字塔一致。

### 5.3 Skill vs Slash Command vs Plugin

- **Slash Command**：用户显式输入 `/xxx`，通常是单个提示模板或固定操作，颗粒度较小。
- **Skill**：自包含目录，可含多步流程、参考文档、脚本、模板与示例，能被模型自动触发。
- **Plugin**：分发与安装机制，一个插件可打包多个 Skill、Command、Hook、Agent；它是“包”，不是“技能本身”。
- 详见 README §3。

### 5.4 Agent vs Sub-agent / Orchestrator

“Agent”在实践中有两层含义，需要分开：

1. **运行时主 Agent**：当前对话的执行者，持有主上下文。
2. **可配置的子 Agent（Sub-agent）**：由主 Agent 派生、拥有独立上下文、工具集与权限的专门执行者（如代码评审、并行原型、测试验证）。

多 Agent 编排（coordinator/worker、swarm、arena、worktree 隔离）解决的是**分工、并行、上下文隔离与权限边界**；Skill 解决的是**每个执行者遵循的流程与规范**。

- pstack 的 `coordinator`/`worker`/`arena` 属于编排模式；`tdd`、`architect`、`principle-*` 属于被调用的 Skill。
- 子 Agent 不是“更高级的 Skill”：它有独立循环和上下文，能被委派任务；Skill 没有自主循环。

> 注意：多 Agent 并行的隔离主要靠独立上下文与 worktree；**worktree 不隔离文件系统权限、网络和密钥**，权限仍需单独控制（见 [`42`](../42-GitWorktree并行开发/README.md)）。

> 三者集中辨析（`AGENTS.md` 规则文件 / 主 Agent 运行时 / Subagent 派生执行体，含一次提交前合规的完整流转）见 [`31-AGENTS专题/07`](../31-AGENTS专题/07-AGENTS-Agent-Subagent关系.md)。

### 5.5 “业务状态机”不是 AI Agent

在 聊天应用 等业务系统里，Spring StateMachine/COLA 状态机描述的是**业务流程的确定性状态流转**；它不是会自主决策、调用模型的 AI Agent。二者可以结合（AI 产出建议、状态机负责合法流转与审计），但不要因为都叫“状态/流程”就混为一谈。

---

## 6. 该做成 Agent、Skill，还是脚本/测试？

新增能力前，先用下面的决策树判断落点：

```mermaid
flowchart TD
    Q0["要固化的能力是什么？"] --> Q1{"能否被机器确定性判定/必须每次强制？"}
    Q1 -->|是| C1["脚本 / 测试 / 类型 / Lint / CI / 架构约束<br/>（硬约束优先，不依赖模型自觉）"]
    Q1 -->|否| Q2{"是否只是固定参数的一次性命令或模板？"}
    Q2 -->|是| C2["Slash Command / 模板 / CLI 封装"]
    Q2 -->|否| Q3{"是否需要多步判断、读资料、跨任务复用、按需加载？"}
    Q3 -->|是| C3["Skill（SKILL.md + references + scripts + examples）"]
    Q3 -->|否| Q4{"是否需要独立上下文、并行、权限隔离或长任务自主循环？"}
    Q4 -->|是| C4["子 Agent / 专门 Agent 定义"]
    Q4 -->|否| C5["留在 AGENTS.md/文档/会话模板，保持最小"]
```

几个判断要点：

- **强制且可判定 → 变硬**：版本矩阵、依赖收敛、禁用非法跨模块 import、提交前测试，优先 Enforcer/ArchUnit/测试/CI，而不是写“请不要……”。
- **需要模型理解与灵活判断 → Skill**：需求澄清、领域建模、海报总结、代码评审思路。
- **需要隔离与并行 → 子 Agent**：多个方案原型、多模块并行评审、独立浏览器验证；但要接受更高 token 成本与权限风险。
- **需要长期运行、有状态、跨系统调度 → 独立服务/工作流引擎**：这已经超出“一个 Skill”或“一个会话 Agent”的范围。
- 这些落点**不互斥**：一个 Skill 内部可以调用 CI 脚本；一个子 Agent 可以加载多个 Skill；硬约束也可以被 Skill 在流程中主动调用。

---

## 7. 与本库的映射

| 概念 | 本库中的实例 | 说明 |
|---|---|---|
| 主 Agent 运行时 | Claude Code / opencode / IDEA 中的 AI 会话 | 具体能力与目录随工具变化 |
| 自定义 Skill | [`examples/knowledge-poster/`](examples/knowledge-poster/SKILL.md)、[`examples/cb-common-release-check/`](examples/cb-common-release-check/) | 可提交、可共享、随 Git 版本化 |
| 第三方 Skill | mattpocock 47 个、pstack 34 个（见逐个说明文档） | 只读快照 + 审计后安装；脚本未默认执行 |
| 路由型 Skill | pstack `poteto-mode` | 负责在多步任务中选择并点名应遵循的原则 |
| 原子原则 Skill | pstack 20 个 `principle-*`、`tdd`、`architect` | 被显式/路由调用；`disable-model-invocation` 防止模型误触发 |
| 子 Agent / 编排 | 并行代码评审、多原型、pstack coordinator/worker/arena（仅文档与快照） | 属编排层；实际运行需另行配置与权限审查 |
| 常驻规则 | [`31-AGENTS专题`](../31-AGENTS专题/README.md)、各仓 `AGENTS.md` | 只保留自动化无法覆盖的内容 |
| 工具/MCP/CLI | 地图等插件、`skills` CLI、Maven/Git/浏览器自动化 | 提供原子动作与外部连接 |
| 硬约束 | cb-common 的 BOM、Enforcer、版本矩阵、ArchUnit/测试/CI | 可机器判定的强制规则，优先于自然语言 |
| 代码级能力 | cb-common starter、Web/Socket 切面与 traceId | 与 Skill 平行；Skill 可调用其发布/校验脚本，但不替代它 |
| 业务状态机 | 聊天应用 的 Spring StateMachine/COLA 状态流转 | 确定性业务流程，不是 AI Agent |

---

## 8. 创建前自检清单

**做成 Skill 之前：**

- [ ] 这个流程是否会反复出现，而不是一次性操作？
- [ ] 能否用脚本、测试、Lint、CI 强制？若能，是否应先变硬？
- [ ] 触发条件是否清晰：`description` 是否写清“什么时候用、什么时候不用”，避免误触发？
- [ ] 是否自包含：所需脚本、模板、参考资料、示例都在技能目录内，且无密钥？
- [ ] 正文是否足够短（建议 `< 500` 行），细节是否拆到 `references/`？
- [ ] 是否给出可验收的完成标准（运行命令、产物、截图/测试/数据）？
- [ ] 是否明确权限边界与危险操作（删除、推送、发布、网络访问）需要人工确认？

**做成子 Agent / 编排之前：**

- [ ] 是否确实需要独立上下文、并行、隔离权限或长任务自主循环？
- [ ] 任务是否可验证、可回滚；失败后如何合并与兜底？
- [ ] 并行度与 token/成本是否可接受，是否有采样评审而非全量人工？
- [ ] worktree/容器是否真正隔离了文件系统、网络与密钥？
- [ ] 主 Agent 与子 Agent 的职责、交接物和失败升级路径是否定义清楚？

---

## 9. 边界与时效

- 本文是对通用 Agent/Skill 工程实践的原创整理，**不是某一家厂商的官方定义**；不同产品对“Agent”“Sub-agent”“Skill”“Plugin”“Command”的命名、目录、frontmatter 字段和触发方式存在差异。
- 本机当前以 Claude Code / opencode / VS Code / IDEA 等为实践对象，技能目录、`skills` CLI 版本与安装行为见 README §4、§7；后续工具升级后以官方文档与实际 `--help`/目录结构为准。
- 第三方技能（mattpocock、pstack）仅离线阅读与审计，未默认执行其中脚本；安装与运行前按 README §5 做来源、脚本、权限与密钥审查。
- 本文不替代 `31-AGENTS专题`、`40-HomeRepo`、`42-GitWorktree`、`60-编程最佳实践` 的权威内容；冲突时以对应专题最新版本为准。

## 10. 参考

- 本库：[`README`](README.md)、[`编写自定义Skill.md`](编写自定义Skill.md)、[`mattpocock技能逐个说明.md`](mattpocock技能逐个说明.md)、[`pstack技能逐个说明.md`](pstack技能逐个说明.md)
- 规则与编排：[`31-AGENTS专题`](../31-AGENTS专题/README.md)、[`42-GitWorktree并行开发`](../42-GitWorktree并行开发/README.md)、[`40-HomeRepo家仓库模式`](../40-HomeRepo家仓库模式/README.md)
- 外部官方文档（README §9 已收录）：
  - Anthropic Agent Skills 概览：<https://platform.claude.com/docs/en/agents-and-tools/agent-skills/overview>
  - Skill 编写最佳实践：<https://docs.anthropic.com/en/docs/agents-and-tools/agent-skills/best-practices>
  - 工程博客：<https://www.anthropic.com/engineering/equipping-agents-for-the-real-world-with-agent-skills>
