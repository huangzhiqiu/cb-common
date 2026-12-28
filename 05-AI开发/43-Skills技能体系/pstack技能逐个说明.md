# pstack 技能集逐个说明（Lauren Tan / poteto，34 个 skills）

> 整理日期：2026-12-28。
> 数据来源：本地离线浅克隆 [`参考资料/pstack-skills-main/pstack/skills/`](参考资料/pstack-skills-main/pstack/skills/)，逐目录读取每个 `SKILL.md` 的 `name`/`description`/正文。
> 原始仓库：<https://github.com/poteto/plugins/tree/main/pstack/skills>（`poteto/plugins` 是 Cursor 官方插件规格仓，`pstack` 是其中一个插件；作者 Lauren Tan，网名 poteto）。
> 许可：`pstack/LICENSE` 为 **MIT**，Copyright (c) 2026 Lauren Tan。可借鉴、修改、署名后使用；本库仅作离线阅读，**未执行其中任何脚本/hooks，也未作为已安装技能**。
>
> 口径与时效（重要）：
> - 本次为 `--depth 1` sparse 克隆，`pstack/skills` 路径最后一次提交为 `74dd229`（2026-06-06，`pstack: sync README with shipped principles and playbooks (#126)`）；仓库 `main` 整体在 2026-10-27 仍有推送，但该 `skills/` 目录此后未见新提交。作者在 X/演讲中提到的 **playbooks、agents、automations、独立 principles 目录、`/goal` `/loop` `/swarm` 等**不在本次 `skills/` 34 个目录内，本文不臆造其行为。
> - 技能名即目录名/命令名；中文为便于理解的翻译，**精确触发词、步骤与参数以各 `SKILL.md` 原文为准**。
> - 与本库外部总结的关系：这套技能的思想与 [`60-编程最佳实践/02`](../60-编程最佳实践/02-pstack访谈-从人肉代理到黑灯工厂.md)、[`03`](../60-编程最佳实践/03-信任曲线与GrokBot团队工作坊.md) 完全同源；本文只回答“每个 skill 是干什么的”，机制与落地背景见那两篇。

---

## 0. 先看这张“我要做什么 → 用哪个”速查

| 我想做的事 | 首选技能 | 配套 / 原则 |
|---|---|---|
| 非平凡改动的总入口、让 Agent 按 pstack 风格工作 | `/poteto-mode`（路由器/主模式） | 启动先读 principles，回复需命名被采用的原则 |
| 写代码前先定类型/签名/模块边界 | `/architect` | `principle-foundational-thinking`、`exhaust-the-design-space` |
| 多个方案并行试、择优并嫁接优点 | `/arena` | `principle-exhaust-the-design-space` |
| 没有现成 playbook 的大迁移/多段改造/无人值守任务 | `/figure-it-out` | `show-me-your-work`、`sequence-verifiable-units` |
| 搞懂“这段代码怎么跑、归属哪层” | `/how`（可带 critique 多模型挑架构问题） | `principle-minimize-reader-load` |
| 搞懂“为什么这么设计/迁移背景/取舍” | `/why`（并行查 7 类证据） | `how` 管运行时行为，`why` 管动机 |
| 修 bug 且有便宜的本地回归测试 | `/tdd` | `fix-root-causes`、`sequence-verifiable-units` |
| 多模型对抗评审、找盲点（不自动改） | `/interrogate` | 评审结论需综合，而非照单全收 |
| 长时间/夜间自治任务留下可审计决策链 | `/show-me-your-work` | TSV 日志；`principle-sequence-verifiable-units` |
| 把我的工作习惯固化成一个 `-mode` 技能 | `/automate-me` | 内部用 `create-skill` + `unslop` |
| 从一次复杂会话提炼经验并改技能 | `/reflect` | 输出是对现有 skill 的具体编辑 |
| 配置每个角色用哪个模型 | `/setup-pstack` | 写常驻规则 `pstack-models.mdc` |
| 清理文案里的 AI 腔（任何写作） | `unslop`（被要求常驻应用） | — |
| 读改 TS/TSX | `typescript-best-practices` | `type-system-discipline` |
| 重复纠正同一问题，想让它以后自动被拦住 | `encode-lessons-in-structure` | lint/类型/测试/脚本/ArchUnit |
| 重构删旧 API、迁移调用方 | `migrate-callers-then-delete-legacy-apis`、`subtract-before-you-add`、`outcome-oriented-execution` | 同波迁移、面向终态 |
| 多 Agent/并发写同一文件或状态 | `separate-before-serializing-shared-state`、`make-operations-idempotent` | 先消除共享，再用结构串行化 |
| 可逆工作不想被“要不要做”卡住 | `never-block-on-the-human` | 不可逆/高风险动作才等确认 |

> 对 **Java 后端 / cb-common**：`typescript-best-practices` 是 TS 专项，基本用不上（其背后的 `type-system-discipline` 通用原则可迁移到 Java 枚举/sealed 类、值对象、边界校验）；`how/why/tdd/architect/interrogate/figure-it-out/show-me-your-work` 与 20 条原则是重点。`automate-me/reflect` 可用于把本库的 Java 协作规范沉淀成自定义技能（见 [`编写自定义Skill.md`](编写自定义Skill.md)）。

---

## 1. 编排与流程技能（14 个）

这一组是用户显式触发的“流程/命令”，以及少量可被模型按语义自动加载的查询与写作技能。下表“触发”列中，**显式**表示该 `SKILL.md` 带 `disable-model-invocation: true`（默认不被模型自动唤起，由用户 `/命令` 或路由器调用）；**自动**表示未标记该字段、可按任务语义触发。

| 技能 | 触发 | 它做什么 / 关键工作方式 |
|---|---|---|
| `poteto-mode` | 显式（路由器） | pstack 的**总入口与风格约束**。多步任务第一步是建 todo 并完整阅读 Principles；回复中必须点名“哪条原则决定了哪个具体选择”，没有落到实际选择的引用视为跳过了叶技能。非平凡改动路由到 `how`；遇到“哪种方案/该怎么做/这是什么”的分叉，先判断能否用实验（跑行为、计时、看输出、跑 eval）得到答案，能验证就不先问人；只有真正的产品/偏好判断才留给人类。 |
| `architect` | 显式 | **实现前先草图**：类型、函数签名、类形状、模块边界，用 `not implemented` 体和伪代码表达；综合多个模型视角后再按草图填代码。若实现证明草图错误，就推翻重做。开始前建分阶段 todo，避免自治模式下阶段静默丢失。 |
| `arena` | 显式 | **并行竞争方案**：对同一任务 fan-out N 个候选，逐个通读，选最强者为基座，把其他候选里的最佳想法嫁接进去，再验证合成结果。用于“一次尝试容易锁死错误形态”的非平凡产物。 |
| `figure-it-out` | 显式 | 当没有更窄的 playbook 适用时，**现场设计一套可审计的工作流**：大规模迁移、多部分的雄心改动、或人离开后才审查的工作。按任务规模调整严谨度，跑假设循环，并用 `show-me-your-work` 留决策记录；优先更严谨——“做错东西的成本远高于谨慎的成本”。 |
| `interrogate` | 显式 | **多模型对抗评审**：每个配置的模型用相同提示词与评分标准独立审查；对抗信号来自模型多样性（不同盲点/先验/推理方式），而不是人为分配角色。多模型一致是高置信信号，单模型发现也值得读但置信较低。产出是综合裁决，**不自动应用修改**。 |
| `automate-me` | 显式 | 把用户的工作约定转成一个个性化 `-mode` 技能（如 `jay-mode`），让 Agent 按“这个人的方式”工作。编排三步：内联挖掘近期对话中的偏好、调用 Cursor 内置 `create-skill` 编写、用 `unslop` 做散文纪律；可从最近 transcript 抽取新鲜证据。 |
| `reflect` | 显式 | 派 **3 个并行评审子代理**扫描当前对话，提炼可复用经验，并把每条经验路由成对**现有某个 skill 的具体编辑**。适用于复杂任务刚干净落地、踩到死胡同找到可行路径、或用户中途纠正方法时。 |
| `show-me-your-work` | 显式 | 为长时间/无人值守工作保留**可审查决策轨迹**：单个 TSV 日志，每行一条决策（what/why/evidence/result），证据用指针而非散文；默认本地，需要让审查者信任结果时再提交。随附 `references/decision-log-template.tsv` 表头模板，TSV 可在 GitHub 渲染为可排序表格。 |
| `tdd` | 显式（有条件） | 仅在用户明确要 TDD/失败测试/回归测试，**或** bug 有便宜的本地测试目标时使用；若测试路径不清、昂贵、重集成、需要大量夹具或生产态数据，则不硬造测试，改用最接近的可行验证。流程是先理解 bug、选最窄可执行检查、让失败行为可执行，再改生产代码。 |
| `how` | 自动（也可显式） | 回答“X 是怎么工作的”、改代码前的走查、归属/分层问题（“该放哪、哪个包负责、是不是这一层”）。产出资深工程师入职级别的架构解释与运行时心智模型，而非带注释源码。两种模式：**Explain**（默认）与 **Critique**（解释后派多个模型独立找架构问题）。 |
| `why` | 自动（也可显式） | 回答“为什么这样设计/为什么选 Y”、设计理由、回归与事后复盘、带数据阈值的决策。运行时枚举可用 MCP，**并行查询 7 类证据**：源码历史、issue/工单、长文档、实时团队聊天、基础设施可观测性、错误/异常追踪、产品分析数仓；带置信度综合。查不到的类别也是一等证据。`how` 回答“是什么/怎么跑”，`why` 回答“为什么是这个形状”。 |
| `setup-pstack` | 自动/配置 | 按角色配置 pstack 使用的模型：探测当前会话可传给 `Task` 子代理的模型 slug（以实际可用为准，不写未确认的 slug），写入常驻规则 `~/.cursor/rules/pstack-models.mdc`；各技能读取它，缺行时回退内置默认，因此这是覆盖层而非必需。 |
| `typescript-best-practices` | 自动 | 读改任何 `.ts/.tsx` 时应用；先遵循 `type-system-discipline`，再落到 TS 语法：判别联合替代可选字段袋、品牌类型防混用、外部数据用 `unknown` 而非 `any`、尽量不用 `as` 强转、收窄层级为判别式 switch > `in` > `typeof/instanceof` > 用户类型守卫 > `as`。 |
| `unslop` | 自动（要求常驻） | 删掉任何写作里的“AI 腔”，加入人的声音。流程：扫描典型 AI 模式→改写并保留含义与语气→补充灵魂（具体、有立场的表达）→自查“哪里一看就是 AI 生成”。描述明确写了 **Must always apply**。 |

> 补充：快照里 `poteto-mode` 目录有 18 个文件、`why` 有 13 个、`how`/`interrogate`/`reflect` 各 5 个、`architect` 与 `show-me-your-work` 各 3 个，多为 `references/` 模板与分阶段脚本；需要逐文件展开时直接看本地目录。

---

## 2. 原则技能（20 个 `principle-*`）

这 20 个在该快照中**全部标记为 `disable-model-invocation: true`**：它们不是靠模型语义自动弹出的独立命令，而是被 `poteto-mode` 等路由器在对应场景**显式读取/引用的原子纪律**。每个原则正文都给出“为什么”和“模式”。按主题聚类如下。

### 2.1 验证、根因与可验证交付（3）

| 原则 | 一句话纪律 | 典型场景 |
|---|---|---|
| `prove-it-works` | 完成前用**真实产物**证明有效（真跑功能、读实际值、看真实 diff），不接受代理信号、自报“已完成”或“能编译”。 | 任何声称做完的任务；避免文件时间戳、缓存截图、Agent 自述带来的错误推断。 |
| `fix-root-causes` | 调试先复现、连续追问“为什么”直到根因，在根因处修；拒绝用 nil 检查/守卫去压掉崩溃症状。 | 修 bug、处理偶发异常；症状补丁会累积成难推理的系统。 |
| `sequence-verifiable-units` | 把工作切成每个都能验证的小单元，当前单元绿了再做下一个；提交/PR 按“先红后绿、先基线后处理、先脚手架后功能”的顺序堆叠，让审查者能重放证明。 | 批量编辑、sweep、迁移；多提交/多 PR 的交付顺序。 |

### 2.2 结构、类型与可读性（6）

| 原则 | 一句话纪律 | 典型场景 |
|---|---|---|
| `foundational-thinking` | 写逻辑前先定核心类型与数据结构、理清并发参与者共享什么；结构决策保护选项价值，代码级决策保护简洁。 | 新模块/新状态模型；数据结构晚改等于重写，早改常是一行 diff。 |
| `type-system-discipline` | 类型检查器是证明助手：让非法状态不可表示、品牌化语义原语、外部数据在边界解析、不向编译器撒谎、穷尽变体、从权威 schema 派生。 | 任意静态类型语言；Java 可对应枚举/sealed 类、值对象、边界 DTO 校验。 |
| `boundary-discipline` | 校验、类型收窄、错误处理集中在系统边界（CLI、配置、网络、外部 API）；内部信任类型，业务逻辑放纯函数，shell 薄而机械。 | 适配第三方接口/配置/网关；避免校验散落在各层。 |
| `minimize-reader-load` | 用“问答之间的跳转层数”和“读者要记住的隐藏状态”两个轴衡量可维护性；折叠只有一个调用方的包装、收敛可变作用域。 | 代码评审、重构；读者负担比圈复杂度/行数更贴近真实成本。 |
| `laziness-protocol` | 写代码对 Agent 很便宜，反而容易过度工程；像疲惫的人类维护者一样，优先删除、保持扁平层级、合并重复决策、最小 diff、质疑信号透传。 | 重构、评估 diff 规模、想加抽象/层级/新参数时。 |
| `subtract-before-you-add` | 演进系统时先删死代码、冗余校验和占位引用，再在更简单的基座上添加；先砍到最小再打磨。 | 加新功能/重构/重写前的减法顺序。 |

### 2.3 变更、迁移与经验固化（4）

| 原则 | 一句话纪律 | 典型场景 |
|---|---|---|
| `migrate-callers-then-delete-legacy-apis` | 引入新内部 API 时，在**同一波**迁移调用方并删除旧 API，而不是长期保留兼容层；临时适配器要限时、例外化。 | 接口演进、BOM/坐标/旧方法清理；更新测试以断言新契约，删除只保护旧实现细节的测试。 |
| `outcome-oriented-execution` | 面向**可验证的目标终态**收敛，不为维持平滑中间态而写一次性兼容代码；计划内、有范围、可逆的中间破坏可接受，但结束前必须跑最终验证。 | 大型重写/迁移的阶段边界；避免临时兼容层变长期债务。 |
| `redesign-from-first-principles` | 把新需求当作“第一天就存在的基础假设”重新设计，而不是硬贴在旧设计上；把变更传播到所有引用（类型、文档、示例、理由）。 | 集成新需求到既有设计；保留选项价值，避免补丁式叠加。 |
| `encode-lessons-in-structure` | 第二次写下同一条指令、或反复出现同一纠正时，把它编码成 lint、元数据标记、运行时检查或脚本，而不是再加一段文字。 | 重复 PR 评论、重复出错；文本规则易被忽略，结构机制无需对方配合即可强制。 |

### 2.4 并发、状态与幂等（2）

| 原则 | 一句话纪律 | 典型场景 |
|---|---|---|
| `separate-before-serializing-shared-state` | 并发参与者可能写同一文件/分支/键/状态前，先问是否真需要同一个可变对象；**默认消除共享**（各自拥有文件/键/分支/目录，在读取或汇报边界合并），只有单一写入者是真实不变量时才用锁/串行阶段/单写者/CAS 做结构串行化。 | 多 Agent 并行、多 worker 写同一 `state.json`、同分支推送；约定和提示不是并发控制。 |
| `make-operations-idempotent` | 让命令、生命周期步骤、处理循环在崩溃、重启、重试后都收敛到同一终态：扫描存量状态、按内容等价清理、用 PID 检测陈旧锁等。 | 发版、定时任务、消息消费、断点续跑；“跑两次会怎样、上次中途崩了会怎样”。 |

### 2.5 授权、工具与方案选择（4）

| 原则 | 一句话纪律 | 典型场景 |
|---|---|---|
| `never-block-on-the-human` | 对可逆工作先做并展示结果，让人类事后纠偏，而不是反复问“要不要这样做”；把确认留给真正不可逆的动作。代码可回滚、可评审，等待才是昂贵的瓶颈。 | 自治模式下的常规改动；数据删除、生产发布、资金/合规等单向门仍需确认。 |
| `build-the-lever` | 非琐碎工作就造一个能完成或证明它的工具（codemod、脚本、生成器、可重跑检查、子代理遵循的 skill），而不是手工做；工具是审查者可重跑的产物。 | 批量编辑、重复分析、迁移、校验；确定性杠杆胜过大量 fan-out 手工执行。 |
| `exhaust-the-design-space` | 面对没有先例的新交互/架构决策，先做 2–3 个竞争原型或草图并排比较，再投入实现。 | 全新 UI、多个可行架构、依赖“手感”的产品决策。 |
| `experience-first` | 当实现便利与用户体验冲突时选体验；少而精的成品胜过十个粗糙功能，先原型再投入、打磨过渡/对齐/间距/反馈/错误态。 | 产品取舍、功能膨胀；对纯后端/基础设施任务权重较低。 |

### 2.6 上下文与认知成本（1）

| 原则 | 一句话纪律 | 典型场景 |
|---|---|---|
| `guard-the-context-window` | 上下文窗口在单会话内有限且不可恢复：大输出、长文件、重复读取、fan-out 规划路由给子代理，主线程只保留摘要而非原始载荷；不读用不到的文件，高频模板内联进 skill。 | 长会话、大量日志/截图、多文件调研；与 `42-GitWorktree`/子代理分工配合。 |

---

## 3. 与 mattpocock 技能集的对照

两者是同一时代的两套 AI 工程技能体系，**不是简单重复**；`mattpocock/skills` 偏“扁平的用户流程 + 模型技能”，pstack 偏“**一个路由器（`poteto-mode`）+ 原子原则叶技能 + playbook**”的闭环。

| pstack 技能 | 近似的 mattpocock / 本库概念 | 差异与可借鉴点 |
|---|---|---|
| `tdd` | mattpocock `tdd`、本库 `50` 的红绿循环 | pstack 更克制：测试路径不现实时**允许不写**，用最接近的验证替代，避免为流程而造脆弱测试。 |
| `architect` | `implement` 前的设计、`codebase-design`/`improve-codebase-architecture` | pstack 强调先产出可执行的“草图（签名+伪码）”并允许被实现证伪。 |
| `interrogate` | `code-review`（多代理双轴评审）、`50` 的 Subagent 评审 | pstack 明确“**按模型多样性而非人设**取信号”，且评审结果**不自动改代码**；一致性作为置信度。 |
| `arena` / `exhaust-the-design-space` | `prototype`、`precision-prototype` | 从“做一个原型”升级为“并行多候选 + 嫁接优点 + 验证合成”。 |
| `reflect` | mattpocock 的技能编写/`teach`，本库 `knowledge-poster` 的经验沉淀 | pstack 的产出是**对现有 skill 的具体 diff**，并派 3 个评审子代理扫描对话，闭环更自动。 |
| `show-me-your-work` | 本库 `40-HomeRepo` 的 ADR/决策记录、`30` 的决策日志 | 用**单一可排序 TSV** 承载“决策-证据-结果”，为无人值守/事后审查设计，轻量且可提交。 |
| `how` / `why` | `research`、`diagnosing-bugs`、`codebase-design` | `why` 最有特色：运行时枚举 MCP 并并行查 7 类证据源，把“考古”结构化；离线/无 MCP 时不可用。 |
| 20 个 `principle-*` | mattpocock 散落在各技能里的工程纪律、`31-AGENTS` 规则 | pstack 把每条纪律做成**可被路由器显式引用的原子技能**，并要求回复点名“哪条原则改变了哪个选择”，防止原则变成空口号。 |
| `figure-it-out` | `to-tickets`/`wayfinder`/`implement` | 当没有现成 playbook 时**现场生成可审计流程**，而不是硬套固定工单模板。 |
| `automate-me` | 自定义 skill 编写（本库 `编写自定义Skill.md`） | 从个人 transcript 挖掘偏好，编排 `create-skill`+`unslop`，产出个性化 `-mode`。 |
| `unslop` | 写作类技能（mattpocock `writing-*`） | 不做长文结构，只做“去 AI 腔 + 加人声”，并要求常驻。 |

> 重要：这些是**功能重叠推断，不是官方映射**；pstack 与 mattpocock 是两个独立作者的体系，技能名、触发方式、目录结构均不同。

---

## 4. 在 cb-common / Java 后端的落地建议

不建议把整个 Cursor 插件直接装进 Java 仓（含模型 slug、MCP 证据源、脚本与 Cursor 专属约定，且快照未审计）。更稳妥的是**借原则与流程，自建 Java 版叶技能/检查**：

1. **把“重复纠正”编码成结构（最高优先级）**：`encode-lessons-in-structure` + `type-system-discipline` + `boundary-discipline`。
   - 模块依赖、包边界、禁用 API（如跨模块直接引内部实现、在 controller 写业务逻辑）用 **ArchUnit/Enforcer** 固化；
   - 外部 DTO/配置/网络入参在边界校验，内部用强类型与 sealed/enum 表达非法状态；
   - 重复出现的 PR 评论（如异常吞掉、`@Transactional` 误用）转成 Checkstyle/SpotBugs/Error Prone 规则或测试。
2. **小步可验证交付**：`sequence-verifiable-units` + `tdd`。每个提交是“已知绿 → 一处改动 → 跑 `.\mvnw.cmd -pl <module> test`”；修复 bug 先写能失败的回归测试；测试成本过高时按 `tdd` 的豁免条件选最近的可行验证（集成测试/契约测试/ArchUnit）。
3. **API/BOM 迁移同波清理**：`migrate-callers-then-delete-legacy-apis`、`outcome-oriented-execution`、`subtract-before-you-add`。升级 Spring Boot/版本坐标时，迁移调用方与删除旧坐标/兼容层放在同一波，避免长期双轨；分阶段验证边界。
4. **多 Agent 并行的状态与幂等**：`separate-before-serializing-shared-state`、`make-operations-idempotent`。多个 worktree/云 Agent 不要共写同一工作区文件或同一分支；各自独立分支/状态文件，在合并边界汇总。发版、Nexus 上传、数据库脚本等可重试操作要幂等（按内容/坐标判重、幂等键、陈旧锁检测）。
5. **长任务决策留痕**：`show-me-your-work` 的 TSV 可用于 cb-common 大重构、版本升级、Nexus 发布的决策记录（what/why/evidence/result），与 [`examples/cb-common-release-check`](examples/cb-common-release-check/) 的只读检查互补；需要时提交到 `43` 或 `40-HomeRepo`。
6. **自治边界**：`never-block-on-the-human` 只适用于可逆改动；依赖升级、删除旧 API、发布、数据变更仍保留人工确认（与 [`60` 第 02/03 篇](../60-编程最佳实践/README.md) 的“可验证+可回滚才自动合并”一致）。
7. **路由与命名引用**：借鉴 `poteto-mode` 的“先读原则、回复点名采用了哪条原则及具体选择”，在本库 Java 自定义技能里要求 Agent 在结论后给出 `Principles Named`，避免技能被空引用；但规则正文仍以 `30-模板` 与 `31-AGENTS` 为唯一事实源，不把 pstack 原文当强制规范。

---

## 5. 来源、许可与待核实

- 官方仓库：<https://github.com/poteto/plugins>（`poteto/plugins`，Cursor 插件规格与官方插件仓）；pstack 技能目录：<https://github.com/poteto/plugins/tree/main/pstack/skills>。
- 本地快照：`参考资料/pstack-skills-main/`（sparse 浅克隆，仅 `pstack/skills`，34 个技能目录，约 0.5 MB）。
  - 锚点提交：`74dd229`，提交时间 2026-06-06（UTC-7），标题 `pstack: sync README with shipped principles and playbooks (#126)`。
  - 克隆日期：2026-12-28；克隆方式 `git clone --depth 1 --filter=blob:none --sparse` + `git sparse-checkout set pstack/skills`。
- 许可：`pstack/LICENSE` 为 **MIT License，Copyright (c) 2026 Lauren Tan**（仓库级 GitHub API 未返回 license 字段；以 pstack 目录内 LICENSE 为准）。
- 待核实/时效：
  - 本快照只覆盖 `skills/`；作者后续版本的 **playbooks、agents、automations（Benny）、routines、`/goal` `/loop` `/swarm`、独立 principles 目录**未包含，行为以官方最新 README 与代码为准。
  - `how`/`why`/`setup-pstack` 依赖 Cursor 模型 slug、MCP 数据源与 `~/.cursor` 配置；在 opencode/IDEA/CI 中不能直接等价运行。
  - 本文是离线二手整理，未执行任何技能脚本；正式安装/使用前应审计 `references/` 与脚本，并按官方安装方式（Cursor 插件或 `skills` CLI）操作。
- 关联阅读：[`mattpocock技能逐个说明.md`](mattpocock技能逐个说明.md)、[`../60-编程最佳实践/02-pstack访谈-从人肉代理到黑灯工厂.md`](../60-编程最佳实践/02-pstack访谈-从人肉代理到黑灯工厂.md)、[`../60-编程最佳实践/03-信任曲线与GrokBot团队工作坊.md`](../60-编程最佳实践/03-信任曲线与GrokBot团队工作坊.md)。
