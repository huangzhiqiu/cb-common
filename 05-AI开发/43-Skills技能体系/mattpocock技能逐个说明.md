# mattpocock/skills 47 个技能逐个说明（v1.3.0）

> 整理日期：2026-12-28。
> 数据来源：本地离线快照 [`参考资料/mattpocock-skills-1.3.0/mattpocock-skills/`](参考资料/mattpocock-skills-1.3.0/mattpocock-skills/) 中每个技能 `SKILL.md` 的 `name`/`description`，并对照官方 `README.md` 的分类。
> 说明：
> - **User-invoked（用户触发）**：通常由你显式输入 `/技能名` 启动，负责编排流程。
> - **Model-invoked（模型触发）**：Agent 判断任务匹配时自动加载，承载可复用纪律；也可被用户显式调用。
> - 目录状态：`engineering`/`productivity` 为正式分类；`in-progress` 是实验中（可能变动）；`misc` 是独立工具；`personal` 是作者个人工作流；`deprecated` 已被官方归入废弃目录（**目录里没有写“由谁替代”，下文“可参考的新技能”仅按功能重叠推断，不是官方声明**）。
> - 技能名即命令/目录名；中文为便于理解的翻译，**精确行为以各 `SKILL.md` 原文为准**。

---

## 0. 先看这张“我要做什么 → 用哪个”速查

| 我想做的事 | 首选技能 | 备选/配套 |
|---|---|---|
| 需求模糊，想被追问清楚 | `/grill-me`（通用）、`/grill-with-docs`（代码+沉淀 ADR/术语） | `grilling`（模型自动追问） |
| 把已聊清楚的需求落成 spec | `/to-spec` | `to-tickets` |
| 把计划拆成带依赖的工单 | `/to-tickets` | `wayfinder`（超大任务地图） |
| 直接按 spec/工单实现 | `/implement` | 内部驱动 `tdd`，收尾 `code-review` |
| 测试先行 / 红绿重构 | `tdd` | `implement` |
| 排查疑难 bug、性能回退 | `diagnosing-bugs` | `research`（查资料） |
| 设计模块边界/接口、找架构坏味道 | `codebase-design`、`improve-codebase-architecture` | `prototype` 先验证形态 |
| 固化领域术语/统一语言/ADR | `domain-modeling` | `grill-with-docs`（边问边写） |
| 对改动做双轴代码评审 | `code-review` | 并行子代理（见 `团队内部实践（仅本地留存）`） |
| 提交并推送 | `commit-and-push` | `git-guardrails-claude-code` 防危险命令 |
| 处理 merge/rebase 冲突 | `resolving-merge-conflicts` | — |
| 调研某个技术问题并留档 | `research` | — |
| issue/PR 分流与状态推进 | `triage` | `setup-matt-pocock-skills`（先配置） |
| 把当前会话交接给另一个 Agent | `handoff` | `claude-handoff`（后台新代理） |
| 跨会话教我一个新概念 | `teach` | — |
| 写/改一个好技能 | `writing-great-skills` | — |
| 写文章/长文 | `writing-fragments`→`writing-beats`→`writing-shape`、`edit-article` | — |
| 做前端 UI/设计系统 | `pro-max-design-system`→`pro-max-ui-builder`→`pro-max-assets`→`pro-max-ui-audit` | `prototype` |
| 给仓库加提交前检查 | `setup-pre-commit` | — |
| TS 测试断言/依赖边界 | `migrate-to-shoehorn`、`setup-ts-deep-modules` | — |
| 管理 Obsidian 笔记 | `obsidian-vault` | — |
| 不知道该用哪个 | `/ask-matt`（技能路由器） | — |

> 对 **Java 后端**（你当前的 cb-common/messaging-app）：`pro-max-*`、`writing-*`、`obsidian-vault`、`migrate-to-shoehorn`、`setup-ts-deep-modules` 是前端/TS/写作/笔记专项，基本用不上；优先看 **工程类 + git 安全 + 领域建模**。

---

## 1. 工程类 `engineering/`（23 个）

### 1.1 用户显式触发（9 个，负责编排）

| 技能 | 一句话用途 | 什么时候用 / 怎么工作 |
|---|---|---|
| `ask-matt` | **技能路由器**：判断当前情况适合哪个 skill 或流程 | 不确定该用哪个技能时先问它；它是本仓用户技能的入口导航。 |
| `grill-with-docs` | 无情追问以打磨计划/设计，**追问过程中同步产出文档**（ADR、术语表） | 开始一个改动前，希望把需求、术语、架构决策一次性沉淀；是作者最推荐的技能之一。 |
| `triage` | 让 issue 和外部 PR 沿“分诊角色”状态机流转：分类、验证、必要时追问，并写出 Agent 可直接执行的简报 | 有一批 issue/PR 需要分类、补信息、转成可开发任务时。 |
| `improve-codebase-architecture` | 扫描代码库寻找“深化模块/可改进架构”的机会，生成**可视化 HTML 报告**，你选中后再逐个追问打磨 | 代码变成“一团泥”、想系统找架构改进点时；可每隔几天跑一次。 |
| `setup-matt-pocock-skills` | **每仓首次使用前的初始化**：配置 issue 跟踪器（GitHub/Linear/本地文件）、triage 标签词表、领域文档目录布局 | 安装技能后在每个仓库跑一次；否则 `triage`/`to-spec` 等不知道往哪写。 |
| `to-spec` | 把**当前对话综合成一份 spec** 并发布到 issue 跟踪器；不额外访谈，只总结已经讨论清楚的内容 | 需求已聊透，需要落成正式规格/工单时。 |
| `to-tickets` | 把计划、spec 或当前对话拆成一组“探路弹（tracer-bullet）”工单，并声明每张单的阻塞关系 | 大需求要拆成可并行/有先后的小任务；可写成本地每单一个文件，或在真实跟踪器建原生阻塞链接。 |
| `implement` | 按 spec 或一组 tickets 实现工作，在预先约定的接缝处驱动 TDD，提交前用 `code-review` 收尾 | 规格/工单就绪后，让 Agent 端到端实现并自测、自审。 |
| `wayfinder` | 把**超过单个 Agent 会话容量**的大块工作规划成 issue 上的“决策工单共享地图”，逐个解决直到路径清晰 | 大型跨模块改造、需要很多轮对话才能摸清的任务；强调“先探路、再开工”。 |

### 1.2 模型可自动触发（10 个，承载工程纪律）

| 技能 | 一句话用途 | 什么时候用 / 怎么工作 |
|---|---|---|
| `prototype` | 做**一次性原型**回答设计问题（状态/逻辑可用可运行终端程序验证，或给多个截然不同的 UI 变体切换对比） | 不确定状态模型、交互形态或 UI 长什么样时，用最小成本试错。 |
| `precision-prototype` | 先反复访谈**精确尺寸、规模、位置、控制功能**，再做单个高细节一次性原型 | 对像素/布局/操作精度要求高的界面（如硬件面板、复杂表单），避免原型“大概像”。 |
| `diagnosing-bugs` | 难 bug 与性能回退的纪律化诊断循环：**复现→最小化→假设→插桩→修复→回归测试** | 你说“debug/诊断一下”，或现象是报错、崩溃、失败、变慢时。 |
| `research` | 针对**高可信一手来源**调研问题，把结论写成带引用的 Markdown 存入仓库；可作为后台 agent 运行 | 需要查 API 事实、技术选型、规范原文，且希望结论留档可追溯时。 |
| `tdd` | 测试驱动开发：**红—绿—重构**，一次做一个垂直切片 | 要先写失败测试、补集成测试，或明确要求 test-first 时。 |
| `domain-modeling` | 构建并持续打磨项目领域模型：对照术语表挑战用词、用边界场景压测、内联更新 `CONTEXT.md` 和 ADR | 术语混乱、需要统一语言、记录架构决策，或其他技能需要维护领域模型时。 |
| `codebase-design` | 深模块设计的共享词汇与纪律：**小接口背后藏大量行为、放在干净接缝、可仅经接口测试** | 设计/改进模块接口、寻找深化机会、决定接缝位置、让代码更可测/更易被 Agent 导航时。 |
| `code-review` | 对固定点（commit/branch/tag/merge-base）以来的 diff 做**双轴评审**：① Standards 是否符合仓库规范（含 Fowler 坏味道基线）；② Spec 是否忠实实现原始 issue/PRD；两轴用**并行子代理**分别评审，互不污染 | 提交前/PR 前自动评审；也可被 `implement` 调用。 |
| `resolving-merge-conflicts` | 逐个 hunk 处理进行中的 merge/rebase 冲突，依据每侧的**原始来源意图**解决，然后完成操作；明确**不要 `--abort`** | 出现合并冲突、rebase 冲突时。 |
| `commit-and-push` | 审计本地改动、拉取远端最新、撰写带**理由与影响范围**的描述性提交信息，然后 push | 你要求提交、推送、同步远端或交付时。 |

### 1.3 Pro Max 前端 UI 工作流（4 个，README 参考章节未展开，按其描述）

这是一组有明确步骤顺序的**前端界面设计/实现流水线**，面向 Web UI，不适合 Java 后端逻辑。

| 技能 | 步骤与用途 |
|---|---|
| `pro-max-design-system` | 第 1 步（前置）：生成一套高主张、强观点的 UI/UX 设计系统（token、风格、组件基调）。 |
| `pro-max-ui-builder` | 第 2 步：严格基于设计系统的 token 构建 UI，保证视觉一致。 |
| `pro-max-assets` | 第 3 步：用真实视觉素材（库存照片、图标）填充组件，**不依赖 AI 生成图**。 |
| `pro-max-ui-audit` | 第 4 步：审计最终 UI 的对比度、微动画、响应式布局与可访问性。 |

---

## 2. 效率类 `productivity/`（5 个）

| 技能 | 触发方式 | 一句话用途 |
|---|---|---|
| `grill-me` | 用户显式 `/grill-me` | 对计划或设计进行无情访谈，直到决策树的每个分支都被澄清；偏通用（非代码）。 |
| `grilling` | 模型自动触发 | `grill-me`/`grill-with-docs` 背后可复用的“追问循环”；模型在任务适合时自动访谈你。 |
| `handoff` | 用户显式 `/handoff` | 把当前对话压缩成交接文档，让另一个 Agent 能接着干。 |
| `teach` | 用户显式 `/teach` | 在当前目录作为“有状态教学工作区”，跨多个会话教你一个新技能/概念。 |
| `writing-great-skills` | 用户显式 | 编写与优化技能的方法论参考：让一个技能可预测、可触发的词汇与原则（与本库 [`编写自定义Skill.md`](编写自定义Skill.md) 互补）。 |

---

## 3. 实验中 `in-progress/`（9 个，状态不稳定）

> 这些技能在 v1.3.0 仍标为进行中，接口/行为可能随版本变化，适合试用与反馈，不建议作为强依赖的团队规范。

| 技能 | 一句话用途 |
|---|---|
| `batch-grill-me` | 一次性把当前所有“前沿未决问题”成批抛出，再逐轮追问。 |
| `claude-handoff` | 把对话交给一个**全新的后台 Agent**，让它立刻接续工作（与 `handoff` 的“产出文档”不同，这个是直接派活）。 |
| `loop-me` | 在本工作区内，针对你想构建的工作流（workflow）的 spec 进行追问打磨。 |
| `setup-ts-deep-modules` | 给 TypeScript 仓接入 `dependency-cruiser`，强制每个包成为深模块：实现藏在子目录，只能经入口文件访问（用户触发）。 |
| `to-questionnaire` | 把你无法独自回答的决策，转成一份可发给他人填写的问卷。 |
| `wizard` | 生成一个交互式 bash 向导，带人完成一次性手工流程（第三方安装、一次性迁移、A→B 状态切换）：打开 URL、捕获输入、逐步确认，并写入 `.env` 与 GitHub Actions secrets。 |
| `writing-fragments` | 写作“探索”阶段：挖掘原始素材碎片，暂不组织结构。 |
| `writing-beats` | 写作“利用”阶段：把素材组装成一段段旅程节拍，要求每个术语在被后续节拍依赖前先落地。 |
| `writing-shape` | 写作“利用”阶段：把原始素材逐段塑造成一篇完整文章。 |

---

## 4. 独立工具 `misc/`（4 个）

| 技能 | 一句话用途 | 注意 |
|---|---|---|
| `git-guardrails-claude-code` | 配置 Claude Code 的 hooks，在 `push`、`reset --hard`、`clean`、`branch -D` 等危险 git 命令执行前拦截。 | 属本地防护；与你“禁止 `git add -A`、精确路径提交”的纪律目标一致，但它是 Claude Code 专用 hook，opencode/其他工具需另配。 |
| `setup-pre-commit` | 用 Husky + `lint-staged` 给仓库加提交时的 Prettier、类型检查、测试钩子。 | 面向 JS/TS 生态；Java 项目应改用 Maven/Checkstyle/Spotless 等对应方案。 |
| `migrate-to-shoehorn` | 把测试文件里的 `as` 类型断言迁移到 `@total-typescript/shoehorn`（TS 测试数据工厂）。 | 仅 TypeScript。 |
| `scaffold-exercises` | 生成带章节、题目、解答、讲解且能通过 lint 的练习目录骨架。 | 课程/教学内容用。 |

---

## 5. 个人工作流 `personal/`（2 个）

| 技能 | 一句话用途 |
|---|---|
| `edit-article` | 编辑改进文章：重组章节、提升清晰度、收紧文字。 |
| `obsidian-vault` | 在 Obsidian 仓库中搜索、创建、整理笔记，支持 wikilink 与索引笔记。 |

---

## 6. 已废弃 `deprecated/`（4 个）

> 官方已把它们移入 `deprecated/` 目录；下列“功能重叠的新技能”是**按描述推断，并非官方明确的替代声明**。新流程不建议继续依赖，若历史仓库已在用，可在迁移时对照新版。

| 废弃技能 | 原用途 | 可参考的功能重叠新技能（推断） |
|---|---|---|
| `design-an-interface` | 基于《设计两次》，用并行子代理生成多个截然不同的模块接口设计再比较。 | `codebase-design`、`prototype` |
| `qa` | 交互式 QA：你对话式报 bug，Agent 探查代码库并创建面向用户、使用领域语言的持久 GitHub issue。 | `triage`（issue 状态机）、`diagnosing-bugs` |
| `request-refactor-plan` | 通过深度访谈生成含微小提交步骤的重构计划，并落成 GitHub issue。 | `improve-codebase-architecture`、`to-tickets`、`wayfinder` |
| `ubiquitous-language` | 从对话抽取 DDD 统一语言词表（`UBIQUITOUS_LANGUAGE.md`），标记歧义并提出规范术语（`disable-model-invocation: true`）。 | `domain-modeling`（维护 `CONTEXT.md`/术语/ADR） |

---

## 7. 推荐的一条主工作流（把技能串起来）

Matt 这套技能的典型闭环不是“每个都用”，而是按任务阶段调用：

```mermaid
flowchart LR
    A["需求模糊<br/>grill-with-docs / grill-me"] --> B["需求定稿<br/>to-spec"]
    B --> C["拆工单<br/>to-tickets / wayfinder"]
    C --> D["实现<br/>implement（内含 tdd）"]
    D --> E["双轴评审<br/>code-review（并行子代理）"]
    E -->|有问题| D
    E --> F["提交推送<br/>commit-and-push（需确认）"]
    G["疑难 bug"] --> H["diagnosing-bugs"]
    I["架构腐化"] --> J["improve-codebase-architecture → codebase-design"]
    K["术语/ADR"] --> L["domain-modeling"]
```

- **大任务**：`wayfinder` 先探路，再 `to-tickets` 拆分，避免一个会话塞不下。
- **小需求**：可直接 `grill-with-docs` → `implement`（TDD + review）→ `commit-and-push`。
- **跨会话**：用 `handoff` 压缩上下文；并行工作区配合 `42-GitWorktree`。

---

## 8. 落到你的 Java/cb-common 场景

1. **技能不含 Java 命令**：`tdd`、`implement`、`code-review` 只给流程，具体测试/构建命令要由项目 `AGENTS.md` 提供（如 `.\mvnw.cmd -pl <module> test`、`mvn validate`），否则 Agent 会按通用习惯猜测。
2. **提交安全优先于自动化**：`commit-and-push` 会拉远端并 push，而外层 Git 仓有大量无关脏改动。应在 `AGENTS.md`/技能约束中明确“只精确暂存当前模块路径、禁止 `git add -A`、push 前需用户确认”；必要时用 `git-guardrails-claude-code` 加 hook（仅 Claude Code）。
3. **`code-review` 正好对应你的评审诉求**：双轴中的 Standards 对照 cb-common 编码/BOM/Enforcer 规范，Spec 对照原始需求；可作为“spawn 子代理做 code review”的标准 prompt 模板（见 `团队内部实践（仅本地留存）`）。
4. **领域沉淀**：cb-common 的模块术语、BOM/Starter/版本守卫等概念用 `domain-modeling` 维护到 `CONTEXT.md`/ADR，与 `40-HomeRepo` 的共享术语一致。
5. **不必安装全部 47 个**：建议先装 `setup-matt-pocock-skills` + `grill-with-docs`、`to-spec`、`to-tickets`、`implement`、`tdd`、`code-review`、`commit-and-push`、`diagnosing-bugs`；前端/TS/写作/Obsidian/废弃类按需再开。安装方式与安全审查见 [`README.md`](README.md)。

---

## 9. 如何自行核对原文

每个技能的完整指令、参数与示例在快照目录：

```text
参考资料/mattpocock-skills-1.3.0/mattpocock-skills/skills/<分类>/<技能名>/SKILL.md
```

- 分类目录：`engineering/`、`productivity/`、`in-progress/`、`misc/`、`personal/`、`deprecated/`。
- 扁平安装副本（`npx skills` 实际复制的形态）在 `.agents/skills/<技能名>/`。
- 官方 README 的 Reference 只展开了 24 个核心技能；其余以各 `SKILL.md` frontmatter 与目录状态为准。
