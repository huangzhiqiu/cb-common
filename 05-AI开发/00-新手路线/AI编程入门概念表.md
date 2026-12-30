# AI 编程入门概念全表（术语地图）

> 面向第一次系统接触 AI 编程的 Java 后端开发者。按“**模型基础 → 知识检索 → Agent 执行 → 协作资产 → 工程落地 → 安全合规**”六层组织，每条给一句话解释、关键区分和本库深入链接。
>
> 建立日期：2026-12-29。通用定义综合自 Google Cloud、NN/g、Claude Code 官方词汇表与公开 Agent 术语资料；工具专属字段/路径以官方文档和本机版本为准。
>
> **这张表是“地图”不是“背诵清单”**：Lv1–2 只需掌握前两层与 AGENTS/验证相关条目，其余在遇到痛点时回来查。学习阶段对应 [`README.md`](README.md) 的六阶路线。

---

## 0. 怎么用这张表

- **看不懂某个词**：先看“一句话”和“关键区分”，再点“本库深入”。
- **知道概念但不会用**：直接看它在哪个等级出现（见文末 [§8 入门优先级](#8-入门优先级按等级)）。
- **和已有术语表的分工**：[`../31-AGENTS专题/术语表.md`](../31-AGENTS专题/术语表.md) 偏“指令文件、工具版本、本机实测”；本表偏“全量通用概念 + 新手解释”，两者互补。
- **想深入某个概念**：看 [`概念详解/README.md`](概念详解/README.md) 的 12 簇系列（每簇一篇自包含长文，含 Mermaid 图、最佳实践、反模式、自检清单）：
  [C01 模型与提示工程](概念详解/01-模型与提示工程.md) ·
  [C02 上下文记忆与RAG](概念详解/02-上下文记忆与RAG检索.md) ·
  [C03 模型适配与评测](概念详解/03-模型适配与评测.md) ·
  [C04 Agent运行时与工具调用](概念详解/04-Agent运行时与工具调用.md) ·
  [C05 MCP与外部系统集成](概念详解/05-MCP与外部系统集成.md) ·
  [C06 工作流编排与多智能体](概念详解/06-工作流编排与多智能体.md) ·
  [C07 AGENTS规则与多工具同步](概念详解/07-AGENTS规则与多工具同步.md) ·
  [C08 Skill命令与插件生态](概念详解/08-Skill命令与插件生态.md) ·
  [C09 Hook权限与安全边界](概念详解/09-Hook权限与安全边界.md) ·
  [C10 Java工程化与可观测](概念详解/10-Java工程化与可观测.md) ·
  [C11 代码图谱Worktree与HomeRepo](概念详解/11-代码图谱Worktree与HomeRepo.md) ·
  [C12 开源许可与外部仓库](概念详解/12-开源许可与外部仓库.md)

```mermaid
flowchart TD
    A["① 模型与提示<br/>LLM/Token/上下文/幻觉"] --> B["② 知识与检索<br/>RAG/Embedding/微调"]
    B --> C["③ Agent 与执行<br/>工具调用/MCP/循环/子代理"]
    C --> D["④ 协作资产<br/>AGENTS/Skill/命令/Hook/插件"]
    D --> E["⑤ 工程落地<br/>BOM/traceId/Worktree/评测"]
    E --> F["⑥ 安全与合规<br/>权限/注入/密钥/许可"]
```

---

## 1. 模型与生成式 AI 基础

| 术语（中/英） | 一句话解释 | 关键区分 / 入门提醒 | 本库深入 |
|---|---|---|---|
| 人工智能 / AI | 让机器完成通常需要人类智能的任务的技术总称。 | 范围最大；AI 不等于大模型，也不等于 Agent。 | — |
| 生成式 AI / Generative AI | 能生成文本、代码、图片、音频等新内容的 AI。 | 输出是“生成”的，可能出错，需要验证。 | — |
| 大语言模型 / LLM | 基于海量文本/代码训练、按概率生成下一个 token 的模型。 | 它本质是“概率续写”，不是数据库查询，也不天然知道你的项目事实。 | [`../70-外部仓库参考/笔记/01-liyupi-ai-guide-知识库脉络.md`](../70-外部仓库参考/笔记/01-liyupi-ai-guide-知识库脉络.md) |
| 基础模型 / Foundation Model | 大规模预训练得到的通用模型，可再微调或用于多种任务。 | 基础模型 ≠ 已对齐的助手；开箱输出可能不稳定。 | — |
| 推理模型 / Reasoning Model | 会在回答前进行内部推理（更长思考链）的模型。 | 更慢、更贵，适合复杂规划/代码/数学；简单任务用普通模型更划算。 | — |
| Token（词元） | 模型处理文本的最小单位，可能是一个字、词的一部分或标点。 | 中文、代码、JSON 的 token 消耗通常高于英文散文；计费和上下文限制都按 token。 | — |
| 上下文窗口 / Context Window | 单次请求能容纳的最大 token 数，包含输入、历史、检索结果、工具输出和待生成内容。 | 窗口不是“记忆”；超长文档、日志、对话会被截断，需要检索/压缩/分层。 | [`../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md`](../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md) |
| 温度 / Temperature | 控制输出随机性的参数；越低越确定、越保守。 | 即使温度为 0，也不保证每次完全一致；代码任务仍要测试。 | — |
| 幻觉 / Hallucination | 模型编造看似合理但不符合事实的方法、API、文件路径、引用或测试结果。 | 最危险的是“语气自信的错误”；必须用真实命令、代码核对和测试兜底。 | [`../60-编程最佳实践/04-土豆姐提示词四阶路线.md`](../60-编程最佳实践/04-土豆姐提示词四阶路线.md) |
| 接地 / Grounding | 把模型输出绑定到可验证的来源（文档、代码、数据库、检索结果）。 | 接地是降低幻觉的手段，但检索到的材料仍可能过时或错误，需人工/测试校验。 | [`../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md`](../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md) |
| 提示词 / Prompt | 给模型的指令、问题、上下文和输出要求的集合。 | 不是“魔法咒语”；清晰目标、上下文、约束、验收比堆形容词更重要。 | [`../60-编程最佳实践/04-土豆姐提示词四阶路线.md`](../60-编程最佳实践/04-土豆姐提示词四阶路线.md) |
| 系统提示 / System Prompt | 设定角色、规则、工具使用策略的最高层指令。 | 通常由工具/Agent 框架注入；项目级常驻规则更多通过 AGENTS.md 进入上下文。 | [`../31-AGENTS专题/01-从零认识AGENTS.md.md`](../31-AGENTS专题/01-从零认识AGENTS.md.md) |
| 上下文工程 / Context Engineering | 主动选择、裁剪、组织、检索和压缩进入模型窗口的信息。 | 核心是“给对的信息、在对的时机、用对的格式”，而不是把所有资料都塞进去。 | 团队内部实践（仅本地留存） |
| 上下文压缩 / Compaction | 长会话中对历史进行摘要、裁剪或清理，以释放窗口。 | 压缩可能丢失细节；关键决策、约束和未完成项应沉淀到文件/文档。 | [`../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md`](../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md) |
| 记忆 / Memory | 跨会话保留的用户偏好、项目事实或经验。 | 单次上下文 ≠ 长期记忆；记忆可被查看、更正、删除，不能存密钥。 | [`../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md`](../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md) |
| 多模态 / Multimodal | 模型能处理文本、图片、音频、视频等多种输入/输出。 | 截图、报错图、设计稿可作为输入，但图中文字仍需核对，不能替代可执行验证。 | — |
| 思维链 / Chain-of-Thought（CoT） | 让模型展示中间推理步骤的方法或训练方式。 | 对现代推理模型，显式要求“一步步想”未必更好，甚至可能有害；看具体模型。 | — |
| 结构化输出 / Structured Output | 要求模型按 JSON Schema 等固定格式返回，便于程序解析。 | 适合 Agent 编排、表单、抽取；但格式合法不代表内容正确，仍需业务校验。 | [`../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md`](../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md) |

---

## 2. 知识检索、RAG 与模型适配

| 术语（中/英） | 一句话解释 | 关键区分 / 入门提醒 | 本库深入 |
|---|---|---|---|
| 检索增强生成 / RAG | 先从外部知识库检索相关片段，再让模型基于片段生成答案。 | 解决“模型不知道私有/最新知识”和“引用来源”问题；检索质量决定答案上限。 | [`../70-外部仓库参考/笔记/知识库脉络/07-datawhalechina-llm-universe.md`](../70-外部仓库参考/笔记/知识库脉络/07-datawhalechina-llm-universe.md) |
| 嵌入 / Embedding | 把文本/图像等转成一串数字向量，语义相近的内容在向量空间中距离更近。 | 是语义检索的基础；不同模型的向量不能混用。 | [`../70-外部仓库参考/笔记/知识库脉络/05-datawhalechina-llm-cookbook.md`](../70-外部仓库参考/笔记/知识库脉络/05-datawhalechina-llm-cookbook.md) |
| 向量数据库 / Vector Database | 专门存储向量并支持相似度检索的数据库（如 PGVector、Milvus 等）。 | 解决“按语义找相似内容”，不等同于普通关系库的精确查询。 | — |
| 语义检索 / Semantic Search | 按含义而非仅关键词匹配来查找内容。 | 能匹配“换了说法”的问题，但可能引入语义相近但无关的片段。 | [`../41-Graphify代码图谱/README.md`](../41-Graphify代码图谱/README.md) |
| 重排序 / Rerank | 对向量初筛出的候选片段用更精细的模型再次打分排序。 | 常用于提升 Top-K 相关性；成本和延迟更高。 | — |
| 引用溯源 / Citation | 让答案标注来源文档、版本、位置，便于人工核验。 | 没有引用的“知识库回答”难以审计；引用片段仍需确认是否被正确理解。 | [`../31-AGENTS专题/概念详解/01-AGENTS.md概念原理与最佳实践.md`](../31-AGENTS专题/概念详解/01-AGENTS.md概念原理与最佳实践.md) |
| 微调 / Fine-tuning | 用自有数据在预训练模型上继续训练，适配风格、任务或格式。 | **微调不是补事实的首选**：缺知识用 RAG/检索，格式问题用结构化输出，稳定行为/风格才考虑微调。 | [`../70-外部仓库参考/笔记/知识库脉络/06-datawhalechina-self-llm.md`](../70-外部仓库参考/笔记/知识库脉络/06-datawhalechina-self-llm.md) |
| 低秩适配 / LoRA | 一种只训练少量低秩矩阵、冻结原模型权重的轻量微调方法。 | 成本低于全量微调，但仍需数据、GPU、评测与版本管理。 | [`../70-外部仓库参考/笔记/知识库脉络/06-datawhalechina-self-llm.md`](../70-外部仓库参考/笔记/知识库脉络/06-datawhalechina-self-llm.md) |
| 提示词工程 / Prompt Engineering | 设计、迭代和评测输入指令，以稳定获得期望输出。 | 与“调模型参数”不同；可沉淀为模板、Skill、评测集和 CI 回归。 | [`../60-编程最佳实践/04-土豆姐提示词四阶路线.md`](../60-编程最佳实践/04-土豆姐提示词四阶路线.md) |
| 评测集 / Eval Set | 一组带期望结果的固定任务，用于衡量提示词、模型或 Agent 改动的效果。 | 没有评测就无法判断“改规则是否让其他场景变差”；评测应包含失败案例。 | [`../00-新手路线/README.md`](README.md) Lv6 |

---

## 3. Agent、工具调用与编排

| 术语（中/英） | 一句话解释 | 关键区分 / 入门提醒 | 本库深入 |
|---|---|---|---|
| AI 智能体 / Agent | 以模型为推理核心，能规划、调用工具、观察结果并循环执行多步任务的系统。 | Agent 会“行动”，不只是聊天；但它仍是概率系统，需要校验、权限和人在环。 | [`../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md`](../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md) |
| Agent 循环 / Agent Loop | “感知/理解 → 决策 → 调用工具 → 观察结果 → 再决策”的重复过程。 | 循环会消耗 token、可能失败或跑偏，需要步数/超时/重试/终止条件。 | [`../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md`](../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md) |
| 工具调用 / Function/Tool Calling | 模型决定调用某个函数/工具，并按参数 schema 生成入参，由外部程序执行。 | 模型只“请求调用”，真正执行、鉴权和副作用在工具/服务侧；不能把模型输出直接当 SQL/命令执行。 | [`../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md`](../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md) |
| 工具 / Tool | 暴露给 Agent 的原子能力，通常含名称、描述、参数 schema 和执行实现。 | 描述质量决定模型何时正确调用；工具应单一职责、可校验、可审计。 | [`../43-Skills技能体系/Agent与Skill的关系.md`](../43-Skills技能体系/Agent与Skill的关系.md) |
| 模型上下文协议 / MCP | 标准化 Agent/模型连接外部工具与数据的开放协议（Client/Server 模式）。 | MCP 是“接口与连接协议”，不是模型、不是 RAG、也不是安全边界；接入仍需权限、审计和最小授权。 | [`../43-Skills技能体系/README.md`](../43-Skills技能体系/README.md) |
| Agent 间协议 / A2A | 用于不同 Agent 之间发现、通信和任务交接的开放协议（如 Google 提出的 Agent2Agent）。 | MCP 主要连接“工具/数据”，A2A 主要连接“其他 Agent”；都不替代业务系统的权限与幂等。 | — |
| 工作流 / Workflow | 按预设步骤和条件编排的确定性或半确定性流程。 | 能用固定流程表达的，优先工作流/脚本，而不是让模型每次自由决策。 | [`../43-Skills技能体系/Agent与Skill的关系.md`](../43-Skills技能体系/Agent与Skill的关系.md) §6 |
| 编排器 / Orchestrator | 负责拆解任务、分派 Worker、汇总结果和处理失败的主 Agent 或调度组件。 | 编排者持有全局目标与最终责任；Worker 只负责子任务。 | [`../31-AGENTS专题/概念详解/03-Subagent编排隔离与最佳实践.md`](../31-AGENTS专题/概念详解/03-Subagent编排隔离与最佳实践.md) |
| 多智能体 / Multi-Agent | 多个分工明确的 Agent 协作完成复杂任务（如实现、测试、评审、安全）。 | 不是“Agent 越多越好”；协调成本、token、合并冲突和错误传播会上升，需明确交接与验收。 | [`../31-AGENTS专题/概念详解/03-Subagent编排隔离与最佳实践.md`](../31-AGENTS专题/概念详解/03-Subagent编排隔离与最佳实践.md) |
| 子代理 / Subagent | 主 Agent 派生的、拥有独立上下文和受限工具/权限的专项执行体。 | 适合隔离上下文、并行、独立评审；它不是更高级的 Skill，也不自动拥有主 Agent 权限。 | [`../31-AGENTS专题/概念详解/03-Subagent编排隔离与最佳实践.md`](../31-AGENTS专题/概念详解/03-Subagent编排隔离与最佳实践.md) |
| 并行扇出/汇合 / Fan-out/Fan-in | 把任务拆给多个 Worker 并行执行，再把结果统一收集、校验和合并。 | 切片要可独立验证；汇合后必须跑集成测试，并行各自通过不等于整体通过。 | [`../31-AGENTS专题/概念详解/03-Subagent编排隔离与最佳实践.md`](../31-AGENTS专题/概念详解/03-Subagent编排隔离与最佳实践.md) |
| 钩子 / Hook | 在会话开始、工具调用前后、文件编辑等生命周期事件触发的确定性脚本。 | Hook 不经过 LLM，适合格式化、拦截、日志、校验等“必须执行”的副作用；AGENTS.md 是建议，Hook/CI 才是强制。 | [`../31-AGENTS专题/概念详解/01-AGENTS.md概念原理与最佳实践.md`](../31-AGENTS专题/概念详解/01-AGENTS.md概念原理与最佳实践.md) |
| 权限 / 沙箱 / Permission | 限制 Agent 可执行的命令、可读写的目录、网络访问和可使用的凭据。 | 隔离的是“能做什么”；worktree、容器不等于完整安全沙箱，网络、密钥、全局配置仍可能共享。 | [`../42-GitWorktree并行开发/README.md`](../42-GitWorktree并行开发/README.md) |
| 人在环 / Human-in-the-loop | 高风险动作（提交、推送、发布、删除、付费、外发）由人确认后执行。 | 人不是“事后看结果”，而是在关键决策点授权并留痕。 | [`../../AGENTS.md`](../../AGENTS.md) |
| 规划模式 / Plan Mode | 先只读调研、输出方案与影响面，人工批准后再实现的工作模式。 | 减少跑偏和无关改动；计划应包含非目标、测试、风险、回滚。 | 团队内部实践（仅本地留存） |
| 自主巡航 / Autopilot | 在预授权范围内让 Agent 连续执行多步操作。 | 必须限定范围、预算、步数、暂停条件和人工审批点；不能把生产危险操作交给自动巡航。 | 团队内部实践（仅本地留存） |

---

## 4. AI 编程协作资产

| 术语（中/英） | 一句话解释 | 关键区分 / 入门提醒 | 本库深入 |
|---|---|---|---|
| AGENTS.md | 放在仓库里、给 AI 编码工具读的项目指令文件（纯 Markdown、无 schema）。 | 是“给 Agent 的 README”，负责命令、边界、禁区；它是上下文不是沙箱。 | [`../31-AGENTS专题/README.md`](../31-AGENTS专题/README.md) |
| CLAUDE.md | Claude Code 的持久项目指令文件，可被加载，也可通过 `@AGENTS.md` 导入或直接识别 AGENTS.md。 | 不同工具历史文件名不同；多工具应维护单一事实源，用导入/生成脚本同步。 | [`../31-AGENTS专题/04-多工具适配与单一事实源.md`](../31-AGENTS专题/04-多工具适配与单一事实源.md) |
| 模块化指令 / Instructions | 按文件类型或路径生效的规则，如 Copilot `.github/instructions/*.instructions.md`、Cursor `.mdc`、Claude `.claude/rules/`。 | 用 `applyTo`/`paths` 等把规则限定到匹配文件，避免全局规则膨胀。 | [`../31-AGENTS专题/术语表.md`](../31-AGENTS专题/术语表.md) |
| 规则漂移 / Rule Drift | 多份工具规则副本随时间不一致。 | 只手写根 AGENTS.md，其余由脚本生成/导入，并在 CI 做 `-Check`。 | [`../30-模板与落地/三工具共享AGENTS.md方案.md`](../30-模板与落地/三工具共享AGENTS.md方案.md) |
| 技能 / Skill | 自包含的能力包：`SKILL.md` + 参考文档、脚本、模板、示例，按需加载。 | AGENTS 是每次常驻的规则；Skill 是命中后才加载的专项流程；Skill 不是 MCP 工具，也不是子代理。 | [`../43-Skills技能体系/README.md`](../43-Skills技能体系/README.md) |
| 渐进式披露 / Progressive Disclosure | Skill 只常驻 name+description，正文和资源在需要时分层加载。 | 用于控制上下文；`SKILL.md` 建议保持精简（经验值 < 500 行），细节拆 references。 | [`../43-Skills技能体系/README.md`](../43-Skills技能体系/README.md) |
| 斜杠命令 / Slash Command | 用户输入 `/xxx` 显式触发的命令，通常是固定提示模板或操作。 | 颗粒度比 Skill 小；适合 `/commit`、`/review` 这类明确动作。 | [`../43-Skills技能体系/Agent与Skill的关系.md`](../43-Skills技能体系/Agent与Skill的关系.md) |
| 插件 / Plugin | 把 Skill、命令、Hook、Agent、MCP 等打包分发的安装单元。 | 插件是“包/分发机制”，不是单项能力；安装前审计来源与脚本。 | [`../43-Skills技能体系/README.md`](../43-Skills技能体系/README.md) |
| skills CLI | 用于搜索、安装、更新、移除技能的命令行工具（如 `npx skills`）。 | 会克隆仓库并复制技能文件；不要在文档仓根随意做项目级安装。 | [`../43-Skills技能体系/README.md`](../43-Skills技能体系/README.md) |
| 自定义子代理定义 | 用 Markdown/配置声明一个专项角色（名称、描述、工具、权限、提示词）。 | 是“岗位说明书”，区别于全局 AGENTS.md；具体目录与字段随工具变化。 | [`../31-AGENTS专题/概念详解/03-Subagent编排隔离与最佳实践.md`](../31-AGENTS专题/概念详解/03-Subagent编排隔离与最佳实践.md) |
| 规格驱动开发 / Spec-Driven | 先写需求规格（Specify），再拆计划、任务、实现与收敛（如 Spec Kit 流程）。 | 适合复杂跨模块需求；小 bugfix 不必套重型流程。 | [`../00-新手路线/README.md`](README.md) Lv3 |
| 代码评审 / Code Review | 人工或自动检查改动的正确性、边界、安全、可维护性与测试。 | AI Reviewer 是第一道筛子，不替代人工评审、CI 和测试。 | 团队内部实践（仅本地留存） |
| 提交信息规范 / Conventional Commits | `type(scope): 描述` 形式的提交约定。 | 提交信息必须与真实 diff 一致；精确 `git add <文件>`，不要 `git add -A`。 | [`../01-通用规范/Git与工程规范/`](../01-通用规范/Git与工程规范/) |

---

## 5. Java 后端工程化与可观测

| 术语（中/英） | 一句话解释 | 关键区分 / 入门提醒 | 本库深入 |
|---|---|---|---|
| Maven 多模块 / Reactor | 一个父工程聚合多个子模块，统一构建、依赖与版本。 | 模块依赖方向要显式约束（如 web→service→dao→common），禁止反向依赖。 | [`../31-AGENTS专题/05-Java多模块落地与持续演进.md`](../31-AGENTS专题/05-Java多模块落地与持续演进.md) |
| BOM（物料清单） | 统一仲裁依赖版本的 POM 导入方式。 | 解决多模块版本不一致；升级 JDK/Spring Boot 大版本需迁移矩阵与回滚预案。 | [`../30-模板与落地/AGENTS-java-springboot-template.md`](../30-模板与落地/AGENTS-java-springboot-template.md) |
| 测试金字塔 / 单元-集成测试 | 大量快速单元测试 + 适量集成测试 + 少量端到端测试。 | AI 生成的测试不能只覆盖 happy path，更不能删断言或 `@Disabled` 来“变绿”。 | [`../00-新手路线/README.md`](README.md) Lv2 |
| traceId / MDC | 为一次请求生成链路 ID，并通过日志上下文在各线程/服务间透传。 | 异步、线程池、WebSocket 推送时要手动/框架级透传，否则日志断链。 | cb-common 日志切面（[`../30-模板与落地/`](../30-模板与落地/)） |
| 超时 / 重试 / 幂等 | 外部调用的可靠性策略：限制等待、失败退避重试、重复请求不产生重复副作用。 | 重试必须配合幂等键和熔断/限流，否则可能放大故障或重复扣款/发消息。 | [`../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md`](../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md) |
| 代码图谱 / Graphify | 静态分析生成代码结构、调用关系与影响面的图谱。 | 注入、AOP、反射、SPI、WebSocket 等边可能是推断结果（INFERRED/AMBIGUOUS），需回源码抽查，不能当编译器事实。 | [`../41-Graphify代码图谱/README.md`](../41-Graphify代码图谱/README.md) |
| Git Worktree | 同一仓库的多个工作目录，各自对应独立分支，可并行开发。 | 隔离工作区与分支，但不隔离网络、端口、数据库、密钥、全局配置和 stash。 | [`../42-GitWorktree并行开发/README.md`](../42-GitWorktree并行开发/README.md) |
| HomeRepo（家仓库） | 跨多个业务仓共享规则、技能、术语、脚本与 ADR 的中枢仓库模式。 | 只放跨仓公共资产；各业务仓的构建命令、模块边界仍留在自己的 AGENTS.md。 | [`../40-HomeRepo家仓库模式/README.md`](../40-HomeRepo家仓库模式/README.md) |
| 业务状态机 / State Machine | 用确定性状态与迁移约束业务流程（如 Spring StateMachine、COLA）。 | 它不是会自主决策的 AI Agent；可由 AI 生成建议，状态机负责合法流转、幂等与审计。 | [`../43-Skills技能体系/Agent与Skill的关系.md`](../43-Skills技能体系/Agent与Skill的关系.md) §5.5 |
| 持续集成 / CI | 提交后自动构建、测试、扫描和门禁。 | 能机器判定的规则（断链、漂移、测试、依赖、密钥）优先进 CI，而不是只写在文档里。 | [`../31-AGENTS专题/概念详解/01-AGENTS.md概念原理与最佳实践.md`](../31-AGENTS专题/概念详解/01-AGENTS.md概念原理与最佳实践.md) |
| Pre-commit Hook | 提交前自动执行的本地检查脚本。 | 本库根 `.githooks/pre-commit` 做辅助拦截；通过 hook 不等于内容合规，仍需人工确认。 | [`../../AGENTS.md`](../../AGENTS.md) |
| 采纳率 / AI 代码行数 | 衡量 AI 生成代码被接受或提交比例的过程指标。 | 不能单独代表质量；应结合缺陷、返工、评审问题、任务周期与测试结果。 | [`../00-新手路线/README.md`](README.md) Lv5 |

---

## 6. 安全、合规与供应链

| 术语（中/英） | 一句话解释 | 关键区分 / 入门提醒 | 本库深入 |
|---|---|---|---|
| 提示注入 / Prompt Injection | 外部内容（网页、issue、日志、文档）隐藏指令，诱导模型越权或泄露信息。 | 外部数据应视为“数据”而非“指令”；敏感工具操作仍需确认。 | [`../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md`](../31-AGENTS专题/概念详解/02-Agent运行时原理与最佳实践.md) |
| 密钥与凭据 / Secret | API Key、Token、数据库密码、私钥、连接串等敏感信息。 | 不进对话、日志、提交物和截图；用环境变量、本地 `settings.xml`、密钥管理服务。 | [`../../AGENTS.md`](../../AGENTS.md) |
| 最小权限 / Least Privilege | 只授予完成任务所需的最小访问范围和有效期。 | Agent/子代理使用独立账号；生产写权限、内网、数据库默认不开放。 | [`../31-AGENTS专题/概念详解/03-Subagent编排隔离与最佳实践.md`](../31-AGENTS专题/概念详解/03-Subagent编排隔离与最佳实践.md) |
| 数据脱敏 / 数据合规 | 对个人信息、客户数据、内部字段做脱敏、授权与出境控制。 | 公司/客户资料、内网地址、会议纪要不进公开仓库和第三方模型。 | [`../../AGENTS.md`](../../AGENTS.md) |
| 开源许可证 / License | 规定代码能否使用、修改、再分发及是否需开源/署名的法律条款。 | MIT/Apache-2.0/BSD 较宽松；CC BY-NC-SA 限非商业且衍生需相同协议；无 LICENSE 默认保留版权。 | [`../70-外部仓库参考/README.md`](../70-外部仓库参考/README.md) |
| 供应链安全 / Supply Chain | 第三方依赖、安装脚本、Skill/Hook、MCP 与插件的来源和执行风险。 | 安装前审计仓库、脚本、网络请求、权限与许可；不在含生产凭据的仓库跑来源不明的 `npx`/`uvx`。 | [`../43-Skills技能体系/README.md`](../43-Skills技能体系/README.md) |
| 第三方整仓克隆 | 把外部仓库浅克隆到本地参考目录。 | 通常用 `.gitignore` 留在本地、不进外层提交；保留 LICENSE 与来源记录。 | [`../70-外部仓库参考/README.md`](../70-外部仓库参考/README.md) |
| 可审计性 / Audit | 记录谁、在何时、用什么身份执行了什么操作与审批。 | 关键写操作、发布、删除、权限变更要留日志与 Git 历史，便于追溯。 | [`../../AGENTS.md`](../../AGENTS.md) |

---

## 7. 本库特有“黑话”索引

这些不是通用 AI 术语，而是本项目长期使用的名称，新手遇到时按链接查看：

| 名称 | 含义 | 位置 |
|---|---|---|
| `cb-common` | 面向所有 CB 应用共享的 Java 公共基座/starter（HTTP/Service/WebSocket 日志、traceId、BOM 等）。 | [`../30-模板与落地/`](../30-模板与落地/) |
| 知识库脉络 | 对外部整仓做的导读/地图（每仓一篇 + 总索引），只做导航与映射，不复制受许可约束原文。 | [`../70-外部仓库参考/笔记/知识库脉络/README.md`](../70-外部仓库参考/笔记/知识库脉络/README.md) |
| HomeRepo | 跨仓共享规则、技能、术语、脚本的中枢仓库模式。 | [`../40-HomeRepo家仓库模式/README.md`](../40-HomeRepo家仓库模式/README.md) |
| Graphify | 代码结构/调用关系图谱工具与本库专题。 | [`../41-Graphify代码图谱/README.md`](../41-Graphify代码图谱/README.md) |
| 六阶路线 Lv1–Lv6 | 从“会对话能验证”到“多智能体/平台化”的能力升级路径。 | [`README.md`](README.md) |
| 三工具同步 | 根 AGENTS.md 到 opencode/VS Code/IDEA 等入口的生成、导入与漂移校验。 | [`../30-模板与落地/三工具共享AGENTS.md方案.md`](../30-模板与落地/三工具共享AGENTS.md方案.md) |

---

## 8. 入门优先级（按等级）

不必一次背完。按 [`README.md`](README.md) 的阶段，建议优先掌握：

| 阶段 | 先搞懂的概念 |
|---|---|
| Lv1 新手村 | Token、上下文窗口、幻觉、提示词五要素、结构化输出、验证（测试/真实输出）、AGENTS.md 是什么 |
| Lv2 学徒 | 上下文工程、代码解释与单测、报错排查、Conventional Commits、评测意识、温度/随机性 |
| Lv3 组队 | AGENTS.md 分层加载、Plan、模块依赖/BOM、小步提交、RAG 与引用、代码图谱（选学） |
| Lv4 工匠 | Skill、Slash Command、Plugin、MCP、Hook、多工具单一事实源、Worktree、权限边界 |
| Lv5 长老 | CI/Pre-commit、规则漂移、最小权限、密钥与合规、许可证、供应链审计、度量指标 |
| Lv6 架构师 | Subagent/多智能体编排、A2A、工作流、微调/LoRA、评测集、RAG 平台化、可观测与降级 |

> 原则：**先用起来，遇到具体痛点再回查对应概念；能变成脚本/测试/CI 的规则，不要只停留在名词记忆。**

---

## 9. 参考来源

**外部权威/公开资料（2026-12-29 检索）：**

- Google Cloud《生成式 AI 术语表》（LLM、RAG、接地等）：<https://docs.cloud.google.cn/docs/ai-ml/generative-ai/glossary?hl=zh-cn>
- Nielsen Norman Group《AI Glossary》（Context、Token、Temperature、Memory 等）：<https://www.nngroup.com/articles/artificial-intelligence-glossary/>
- Claude Code 官方 Glossary（AGENTS.md/CLAUDE.md、Hook、MCP、Rules、Skill）：<https://code.claude.com/docs/en/glossary>
- Anthropic《Extend Claude Code》（Skill/Hook/Subagent/Plugin/MCP 分工）：<https://docs.anthropic.com/en/docs/claude-code/features-overview>
- Claude Code 自定义 Subagent 文档（`name/description/tools/skills` 字段）：<https://code.claude.com/docs/en/sub-agents>
- 公开 Agent 术语汇编（Agent loop、Tool、A2A、Embedding 等）：<https://aiseason.tech/ai-agents-glossary>、<https://spaceandstory.co/blog/agentic-ai-glossary>

**本库来源：**

- 入门六阶路线：[`README.md`](README.md)
- AGENTS 术语与版本核实：[`../31-AGENTS专题/术语表.md`](../31-AGENTS专题/术语表.md)
- Agent/Skill/Subagent 辨析：[`../43-Skills技能体系/Agent与Skill的关系.md`](../43-Skills技能体系/Agent与Skill的关系.md)
- 概念详解系列（12 簇，自包含重写）：[`概念详解/README.md`](概念详解/README.md)
- 更早的专题级概念详解（31 专题）：[`../31-AGENTS专题/概念详解/README.md`](../31-AGENTS专题/概念详解/README.md)
- 外部仓库知识库：[`../70-外部仓库参考/笔记/知识库脉络/README.md`](../70-外部仓库参考/笔记/知识库脉络/README.md)

> 注：外部资料中的工具字段、协议与模型行为更新较快；涉及具体配置时，以官方文档、本机 `--help`/版本实测和本库 `术语表.md` 的核实日期为准。
