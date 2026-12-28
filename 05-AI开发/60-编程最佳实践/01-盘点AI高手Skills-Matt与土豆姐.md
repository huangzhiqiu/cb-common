# 01-盘点外网 AI 高手的 Skills：Matt Pocock 与土豆姐（Lauren Tan）的驾驭 AI 思想

> 编号：`01`
> 类型：视频（B站二次解读）
> 来源平台：B站
> 作者 / UP：**技术爬爬虾**
> 原始链接：<https://www.bilibili.com/video/BV1vfyczoE7U/>
> 发布日期：2026-12-12；收录日期：2026-12-28
> 时长：**20 分 42 秒**（接口实测 1242 秒，单 P）
> 标签：`Skills` `AI工作流` `验证` `多Agent编排` `重构`
> 关联专题：[`43-Skills技能体系`](../43-Skills技能体系/README.md)、[`42-GitWorktree并行开发`](../42-GitWorktree并行开发/README.md)、[`团队内部实践（仅本地留存）`](../团队内部实践（仅本地留存）/README.md)、[`31-AGENTS专题`](../31-AGENTS专题/README.md)
> 状态：**已整理（无字幕）**——事实主要来自视频标题/简介、UP 主简介与公开二手资料交叉；具体演示命令、时间轴与逐字表述请以原视频为准。

---

## 1. 一句话结论

视频以两位外网高热度 AI 工程师的技能仓库为纲——**Matt Pocock 的 `mattpocock/skills`** 与 **Lauren Tan（网名 Poteto，中文区称“土豆姐”）的 `pstack`**——说明一个共同转向：**驾驭 AI 的关键不是多写提示词，而是把“先想清楚、小步验证、把纠错固化进代码与流程、让多个 Agent 分工并行”沉淀成可复用的 Skill、Playbook 与工程门禁。**

> 【来源可确认】以上人物、仓库名与“以两个仓库 Skills 为纲、拆解驾驭 AI 经验、几个核心 Skill 实际演示”的结构，来自视频标题与 UP 主简介。
>
> 【外部补充】`pstack` 的具体机制、口号、数据来自公开资料（见 §7），并非视频逐字转录；文末列出待核实项。

---

## 1.1 视频信息图（用户提供的二次整理稿）

> 下图由用户提供，是对视频内容的**二次整理信息图**（图内自称“内容整理自视频，用户提供文稿”），**非 B 站官方素材**；其中 14 个 skill 的归类、措辞与“土豆姐 GitHub 为 peacestack”等表述，需以原视频和两个官方仓库为准（见 §6 待核实）。本地存档：[`参考资料/01-外网AI高手Skills拆解-信息图.png`](参考资料/01-外网AI高手Skills拆解-信息图.png)（2560×3160）。

![外网顶尖 AI 高手 Skills 仓库拆解：土豆姐 × Matt Pocock 的 14 个核心 skill 与驾驭 AI 的思想](参考资料/01-外网AI高手Skills拆解-信息图.png)

图中把 14 个 skill 按「① 需求设计 → ② 计划实施 → ③ 复盘审核」三阶段组织，并提炼四条核心思想：**验证先行、约束优于提醒、术语即能力、纠正即环境改进**；一句话总结为“把需求问清，把验证做硬，把纠错变成环境改进”。

### 1.2 可编辑复刻版（HTML 模板渲染）

为便于换内容复用，已按上图的结构与配色做了**数据驱动的 HTML 复刻版**（内容与上图一致，文字可编辑、可导出 PDF/PNG）：

- 渲染图：[`参考资料/02-外网AI高手Skills-HTML复刻版.png`](参考资料/02-外网AI高手Skills-HTML复刻版.png)
- 源文件：[`templates/知识图解海报/知识图解海报模板.html`](templates/知识图解海报/知识图解海报模板.html)
- 换内容方法：见 [`templates/知识图解海报/内容填写指南.md`](templates/知识图解海报/内容填写指南.md)（改顶部 `DATA`，或按指南 §4 提供资料表单）。

![外网顶尖 AI 高手 Skills 仓库拆解（HTML 复刻版）](参考资料/02-外网AI高手Skills-HTML复刻版.png)

> 后续：同一位 Lauren Tan（poteto）与 Matt Pocock 的 65 分钟原声访谈整理见 [`02-pstack访谈-从人肉代理到黑灯工厂.md`](02-pstack访谈-从人肉代理到黑灯工厂.md)，补充了验证 CLI、失败转 lint、内外循环、coordinator 与采样评审的运行细节；其中 PR 数量与公司归属口径需以官方来源复核。

---

## 2. 背景与问题

视频简介给出的背景是：两位作者分别代表“前端/TypeScript 教学体系”和“高频 AI 辅助交付”的实践路径，GitHub 上都有高星技能仓库；普通开发者的痛点是——

1. 提示词写了很多，但 AI 仍然“凭感觉改代码”，缺少计划与验收；
2. 一次让 Agent 做太大的改动，难以验证、容易回滚；
3. 同样的纠错反复发生，只靠在 `AGENTS.md` 里加文字， Agent 不一定遵守；
4. 多任务、多模型并行时，缺少隔离、分工与评审，容易互相污染或产出低质代码。

视频的回答是把这些经验**产品化**为技能与工作流，而不是停留在个人技巧。

---

## 3. 核心观点

### 3.1 从“写提示词”转向“设计 Agent 的工作方式”

两位作者的共同点是：把反复使用的流程做成**自包含的 Skill / Playbook / 原则集**，让 Agent 在正确的时机被触发，而不是每次靠人重新描述。

- Matt 的技能集强调“对齐 → 规格 → 拆工单 → 实现 → 评审”的工程流水线（本库已系统整理，见 [`43`](../43-Skills技能体系/README.md)）。
- 土豆姐的 `pstack` 则用一个严谨模式入口（`/poteto-mode`）+ 若干 playbook（修 bug、做功能、重构、性能、原型、长时间自主任务等）+ 原则与技能，把“先深入、再动手”的工作方式固化。

> 【外部补充】`pstack` 被描述为：先做计划、一次只走一小步、每步验证、必要时让多个 helper 并行；口号是 **“if you want to go fast, go deep first”（想快，先深入）**。来源见 §7。

```mermaid
flowchart LR
    A["模糊需求"] --> B["先深入：澄清/计划/规格"]
    B --> C["拆成可验证的小步骤"]
    C --> D["小步实现 + 每步检查"]
    D --> E["评审/测试/提交"]
    E -->|失败则回到 B 或 C| B
```

### 3.2 验证才是瓶颈：把“检查”做进流程与代码

视频与土豆姐公开演讲的一个强观点是：**当生成代码变得便宜，真正的瓶颈变成验证（verification）**。因此她把大量精力放在运行时检查、测试、UI 测试、形式化验证等可重复手段上，并为项目维护专门的“验证技能”和检查清单。

> 【外部补充】据其在 AI Engineer Code Summit 的演讲报道，她称团队大部分 token 已用于验证，产品代码多数不再需要深度人工评审；该数据为**演讲自述、非受控实验**，且“月约 11,000 个 PR、revert 率约 0.5%”等数字应谨慎引用。来源见 §7。

对 Java 后端的映射很直接：

- 每一步改动都应有可执行的验证：单元测试、切片测试、集成测试、`mvn test`、Enforcer/依赖收敛、BOM 与版本校验；
- 发版前用技能把“版本、依赖、测试、变更说明”等检查清单跑完（本库已有 [`cb-common-release-check`](../43-Skills技能体系/examples/cb-common-release-check/SKILL.md) 样例）。

### 3.3 纠错要落到“环境”，而不是只再加一条文字规则

这是最值得落地的一条：**每次纠正 Agent，尽量把教训转成代码设计、lint/架构规则、测试或 CI 门禁，而不是只在 `AGENTS.md` 增加一句描述。** 因为可执行检查比自然语言约束更可重复、更不容易被模型忽略。

> 【外部补充】土豆姐的做法被概括为：“每次纠正一个 Agent，就尝试把纠正变成代码设计、lint 规则或测试，而不是再往 `AGENTS.md` 加一行”；其团队还通过架构约束（如禁止特定 import 方向、限制某些 API 使用、收敛注释等）把规则固化进工程。来源见 §7。

```mermaid
flowchart TD
    E["Agent 犯了一个错"] --> Q{"能否变成可执行检查？"}
    Q -- 能 --> C["测试 / ArchUnit / Checkstyle / Enforcer / CI"]
    Q -- 不能（需判断/偏好） --> A["写入 AGENTS.md 或 Skill 说明"]
    C --> R["下次自动拦截，可重复"]
    A --> R2["依赖模型遵守，需评审与示例支撑"]
```

> 【本库落地】在 cb-common / 业务仓中：
> - 模块依赖方向、禁止循环依赖、Spring Boot 版本与 BOM 收敛，优先用 **Maven Enforcer、ArchUnit、依赖扫描**等固化；
> - “禁止 `git add -A`、精确路径提交”这类 Git 纪律，可通过提交钩子/脚本与评审共同保证，而不只是文档提醒；
> - 代码风格用 formatter + Checkstyle/Spotless，避免靠口头约定。

### 3.4 多模型与多 Worker：强模型编排、便宜模型执行、隔离后评审

视频后半段涉及“多个 Agent 并行”的思想（具体演示未逐字核验）。外部资料对 `pstack` 的描述包括：

- **Worker**：一个 worker 做一个明确任务；
- **Swarm**：多个 worker 并行做不同任务；
- **Arena**：多个 worker 做同一任务，由“裁判”选最优；
- **Interrogate**：派 worker 尝试推翻当前方案，提前暴露弱点；
- 只读 worker 仅授予搜索/读取权限；会写的 worker 在**独立 Git worktree** 中工作，评审通过后再应用到主工作区。
- 模型分工：用更强的模型（如 Opus）做编排/评审，用更便宜的模型执行具体改动（【外部补充】，见 §7）。

```mermaid
sequenceDiagram
    participant U as 用户
    participant O as 编排 Agent（强模型/计划）
    participant W1 as Worker A（worktree）
    participant W2 as Worker B（worktree）
    participant R as 评审/测试门禁
    U->>O: 一个较大的需求
    O->>O: 拆成独立小任务与验收标准
    par 并行
        O->>W1: 任务 A（隔离 worktree）
        O->>W2: 任务 B（隔离 worktree）
    end
    W1-->>O: 改动 + 自测
    W2-->>O: 改动 + 自测
    O->>R: 汇总后跑测试/评审/对抗检查
    R-->>U: 合入建议与待确认项（不自动 push）
```

> 【本库落地】
> - 并行改动用一任务一 worktree，操作与 Windows 注意事项见 [`42-GitWorktree并行开发`](../42-GitWorktree并行开发/README.md)；
> - 子代理做代码评审、对照 spec 把关，见 [`团队内部实践（仅本地留存）`](../团队内部实践（仅本地留存）/README.md)；
> - 多 worker 不等于可以直接合并：必须经过测试、评审与人工确认，且 worktree 不隔离凭据/网络权限，最小授权仍要做。

### 3.5 任务分级：不同任务用不同 Playbook

两位作者都强调“按任务类型选流程”，而不是所有需求都走同一种重型流程：

- 修 bug：先复现/补失败测试 → 最小改动 → 验证 → draft PR；
- 新功能：澄清与规格 → 拆工单 → 小步实现；
- 重构：先有 characterization/测试保护，再小步重构；
- 性能/原型：允许更快的探索，但结论要沉淀；
- 长时间自主任务：需要明确边界、检查点、可中断与可回滚。

> 【本库落地】对应 Matt 技能集中的 `grill-with-docs`、`to-spec`、`to-tickets`、`implement`、`tdd`、`code-review` 等（见 [`43` 的逐个说明](../43-Skills技能体系/mattpocock技能逐个说明.md)）；Java 侧把测试命令替换为 Maven Wrapper 相关命令。

---

## 4. 可落地动作（按优先级）

1. **先给高频纠错建“可执行检查”清单**：列出最近被纠正最多的 5 类问题，逐类判断能否变成测试、ArchUnit/Enforcer、formatter、CI 门禁或提交钩子；不能自动化的再写进 `AGENTS.md`。
2. **每个跨模块改动带验证命令**：在任务说明/技能里写清 `mvnw test`、依赖收敛、BOM 校验、发版自检等命令与通过标准；参考 [`cb-common-release-check`](../43-Skills技能体系/examples/cb-common-release-check/SKILL.md)。
3. **大需求先规格与拆票**：用 plan/规格模式对齐目标、验收与边界，再拆成可独立验证的小工单（对应 50 的 plan/autopilot 与 43 的 `to-spec`/`to-tickets`）。
4. **并行任务一律 worktree 隔离**：一个任务一个 worktree，完成后跑测试与子代理评审，人工确认后再合入；不自动 `push`、不 `git add -A`（见 42/50）。
5. **建立“技能/Playbook 索引”**：把团队反复做的发版、重构、修 bug、跨仓改动沉淀为 Skill，而不是散落在聊天记录；新增技能按 43 的编写规范与安全审查流程入库。
6. **度量验证投入**：记录缺陷是否在 CI/测试阶段被拦截、回滚率、评审轮次等，用数据判断“哪些规则值得自动化”，而不是凭感觉加文档。

---

## 5. 与本库的映射

| 视频/外部观点 | 本库对应 | 状态/下一步 |
|---|---|---|
| Matt 的 Skills 工程流水线 | [`43-Skills技能体系`](../43-Skills技能体系/README.md)、[`mattpocock技能逐个说明`](../43-Skills技能体系/mattpocock技能逐个说明.md)、官方 main 快照 `参考资料/mattpocock-skills-main/` | 已系统整理；官方源码已离线下载 |
| 土豆姐 `pstack` / `/poteto-mode` / playbook | 暂无专门目录；候选下载 `cursor/plugins` 的 `pstack/` | **待办**：可在 43 或 60 下载并逐技能拆解（见 §6） |
| 纠错落到代码/测试/架构约束 | [`30-模板与落地`](../30-模板与落地/AGENTS-java-springboot-template.md)、[`31-AGENTS专题`](../31-AGENTS专题/README.md)、`cb-common-release-check` | 可进一步补 ArchUnit/Enforcer/Checkstyle 示例 |
| 先深入、计划与规格先行 | [`团队内部实践（仅本地留存）`](../团队内部实践（仅本地留存）/README.md)（plan/Autopilot）、43 的 grill/to-spec | 已覆盖理念；可补 Java 版 spec 模板 |
| 多 worker/并行/隔离/评审 | [`42-GitWorktree并行开发`](../42-GitWorktree并行开发/README.md)、50 的子代理评审 | 已覆盖操作层；多模型编排可另立专题 |
| 验证是瓶颈、测试优先 | 43 的 `tdd`/`code-review`、30 的测试命令 | 可结合 cb-common 补集成测试与覆盖率门禁 |
| 跨仓/多项目协作 | [`40-HomeRepo家仓库模式`](../40-HomeRepo家仓库模式/README.md) | 已覆盖导航与中枢；pstack 若涉及多仓可回链 |

---

## 6. 边界、数据可信度与待核实

- **无字幕/逐字稿**：本机匿名调用 B 站接口未返回字幕；视频具体演示的 Skill 名称、命令、时间轴、数字均**未逐字核验**，需对照原视频。
- **`pstack` 事实来自二手资料**：其仓库位置（`cursor/plugins` 的 `pstack/`）、MIT 协议、安装命令、版本号（有资料称 2026-10 为 `0.15.15`）、Claude Code 适配版路径等，可能随版本变化；正式引用或下载前以官方仓库为准。
- **PR/回滚等数据为演讲自述**：“月约 11,000 PR、revert 约 0.5%、token 主要用于验证”等来自会议演讲的媒体报道，**不是受控实验结论**，且与具体团队规模、模型与流程强相关，不能直接套用到 cb-common 团队。
- **待核实清单**：
  1. 视频中实际演示的是哪几个核心 Skill、对应命令与输出；
  2. `pstack` 当前官方安装方式与 Claude Code/其他 Agent 适配情况；
  3. 土豆姐所述架构禁令（如 import 方向、注释比例等）的原文与适用范围；
  4. 若后续下载 `pstack` 源码，按 43 的第三方技能安全流程审计脚本/hooks，不直接执行。

---

## 7. 来源

- B站原视频（UP：技术爬爬虾）：<https://www.bilibili.com/video/BV1vfyczoE7U/>
- Matt Pocock 官方仓库：<https://github.com/mattpocock/skills>（本库已下载 main 快照，见 [`43/参考资料`](../43-Skills技能体系/参考资料/资料来源.md)）
- 土豆姐 `pstack` 官方仓库入口：<https://github.com/cursor/plugins>（`pstack/` 目录；未在本次下载）
- 公开二手整理（Lauren Tan AI 用法全集）：<https://ythx-101.github.io/lauren-tan-ai/>
- pstack 工作流与安装说明（Cloudsail，2026-11）：<https://cloudsail.com/blog/pstack-workflows/>
- 演讲数据报道（Sulat，2026-11-16）：<https://news.sulat.com/2026/11/16/lauren-tan-ai-engineer-talk/>
- 社区移植包说明（含 pstack 机制概述，非官方）：<https://www.npmjs.com/package/pi-pstack-workflow-kit>
- 本库关联：[`43-Skills技能体系`](../43-Skills技能体系/README.md)、[`42-GitWorktree并行开发`](../42-GitWorktree并行开发/README.md)、[`团队内部实践（仅本地留存）`](../团队内部实践（仅本地留存）/README.md)
