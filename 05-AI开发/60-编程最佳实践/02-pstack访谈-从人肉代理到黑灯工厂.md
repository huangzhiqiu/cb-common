# 02-pstack 作者访谈：停止做人肉代理，把验证、环境与上下文做成系统

> 编号：`02`
> 类型：视频（访谈 / 直播对谈）
> 来源平台：B 站（搬运/中文字幕版）；英文原直播在 YouTube
> 作者 / UP：山人自有GoodIdea（B 站）；受访人 Lauren Tan（poteto），对谈 Matt Pocock
> 原始链接：<https://www.bilibili.com/video/BV1AjH66gETc/>
> 原始英文直播：<https://www.youtube.com/watch?v=MN9dGgmLyso>
> 发布日期：2026-10-04（B 站）；英文直播约 2026-10-03　收录日期：2026-12-28
> 时长 / 篇幅：约 65 分 36 秒（3936s），单 P
> 标签：`AI工作流` `验证` `Skill工程化` `约束即代码` `内外循环` `多Agent编排` `采样评审`
> 关联专题：[`43-Skills技能体系`](../43-Skills技能体系/README.md)、[`40-HomeRepo家仓库模式`](../40-HomeRepo家仓库模式/README.md)、[`42-GitWorktree并行开发`](../42-GitWorktree并行开发/README.md)、[`31-AGENTS专题`](../31-AGENTS专题/README.md)、[`30-模板与落地`](../30-模板与落地/AGENTS-java-springboot-template.md)
> 状态：**未取到官方逐字字幕**（匿名 player 接口字幕数为 0、wbi 签名仍为空）；本文依据视频简介、第三方逐字稿/时间轴与中文深度整理交叉编写，**非逐字转录**。

---

## 1. 一句话结论

当模型本身不再是瓶颈，真正的瓶颈是**人充当了 Agent 与工具、运行结果、外部上下文之间的“人肉代理（meat proxy）”**；解法是按“**先让它能验证 → 把确定性部分固化成 CLI/规则/类型 → 把外部上下文接进内外循环 → 再用采样评审和协调者支撑规模自治**”的顺序，把人从每个中转点移除，信任阶梯才爬得上去。

> 与 [01 篇](01-盘点AI高手Skills-Matt与土豆姐.md) 的关系：01 是“土豆姐 × Matt 有哪些 skill、各自干什么”的**清单拆解**；本篇是同一场方法论的**原声访谈与系统运行机制**——为什么验证是第一技能、2500 个 PR 从哪来、夜间自动合并的边界在哪。

## 2. 背景与问题

- 受访人 Lauren Tan（网名 poteto，pstack 作者；曾在 Meta React 团队，访谈时在 Cursor / 相关资料称 SpaceX AI，参与 Agent 窗口与 Grokbot 类应用）描述：早期让单个 Agent 写代码时，自己大量时间花在“盯一个 Agent、手工把 DevTools 里的火焰图/堆快照结果转述给它、再回去看结果”。
- 她把这个角色称为 **meat proxy（肉代理）**：人成了 Agent 与 Chrome DevTools、Slack、Linear、X、邮件、客户反馈之间的人工信使。
- 规模化后的问题：Agent 数量与 PR 数量上升，但“每个结果都要人确认、每条外部信息都要人转述、每个 PR 都要人逐条评审”会让瓶颈重新回到人身上，且 Agent 越多排队等答案的问题越多。
- 访谈试图回答：**怎样才能让 Agent 自己观察结果、自己拿上下文、自己修到可合并；人在什么位置介入、什么时候放权、哪些决策不能自动合并。**

## 3. 核心观点

1. **没有可观测结果，就没有真正的 loop。**
   验证是她在 Cursor 写的第一个 skill，也是第一个真正抬高信任阶梯的技能。给 Agent“手和眼睛”：能启动应用、像真实用户一样点击交互、取 trace/heap snapshot/日志，再据此修改。Agent 看不到自己改动的结果就无法迭代；“loop”这个词若缺了验证这一环，实际仍然是“你在 loop”。有了可评分的目标，才能做 hill climbing（爬坡式优化）。

2. **把工作分成“判断”与“机械”两段，机械段交给 CLI/脚本。**
   Agent 的工作是一条从判断到机械的梯度。验证脚手架（Playwright/Chrome DevTools Protocol 的胶水、环境启动、诊断采集）、确定性的批量迁移（如基于 AST 的 code mod）不应每个 Agent 每次重写；把它们收进 skill 自带的 CLI/脚本，模型只保留需要思考的部分。好处同时是**省上下文、省 wall-clock、结果一致**。

3. **每个重复失败，都应变成环境里的一条硬约束，而不是当场纠正那个 Agent。**
   她的固定问法是：“怎么把这个失败变成 lint 规则？怎么让代码库使这件事不可能发生？”TypeScript 类型收窄是类比——压缩可表示的合法路径，让“简单的做法”同时是“正确的做法”。早期 Grokbot 有 8 个超过万行的 god file；后来用“每个功能独立目录 + 注册/发现机制 + 严格 lint”，让每件事基本只有一种做法。约束在错误发生的当下返回，而不是靠人反复提醒。

4. **内循环朝“意图快照”构建，外循环负责把真实世界的新信息拉进来。**
   内循环是 Agent 围绕你最初的意图与代码快照推进；但意图会过期，新的 bug 报告、需求、基础设施限制落在 Slack/Linear/X/邮件里。若不把这些外部通道接进工作流，人就仍是信使。做法是让 Agent 订阅 Slack 频道，收到报告后先分诊、复现、确认在 main 上仍存在（并区分用户环境/数据/依赖），再决定是否改代码。

5. **批量问题要聚合，协调者不亲自写代码。**
   一份报告对应一个 Agent 会重复劳动并丢失关联；多个略有差异的报告往往指向同一个更高层根因。用 coordinator（她类比主厨/幕僚长 chief of staff）持有任务清单、聚合相关缺陷、委派子 Agent；她同时运行十多个协调者。另一个手段是“只记录不修复”的 sweep 例程：后台扫描坏的 React 模式并写入文档，隔几天集中看，会发现 20 条发现其实是同一个问题，从而做一次结构性修复。

6. **规模化评审从“逐条阻塞”改为“采样 + 纠偏流程”。**
   Matt Pocock 概括为 **sampling instead of blocking（采样而非阻塞）**：不可能尝遍每道菜，改为合并后读提交历史、抽样审查；单个 Agent 的一次性捷径不必处理，**多个 Agent 重复同一捷径**才是信号，此时去改 skill、lint、类型与模板，而不是在某个对话里纠正一次。

7. **黑灯工厂成立的前提是验证、约束与可逆性；单向门要保留人工。**
   全自动模式会为每个 PR 派生验证 Agent 群，对运行中的应用 fuzz、找回归并自修，再达到可合并状态；夜间 Agent 可自行合并，早上读 commit。但她明确边界：在数据丢失、法律、医疗等难以程序化验证的“单向门”领域，她没有通用答案；能否放权取决于**领域是否可验证 + 决策是否可逆**，而不是单纯相信模型。

8. **领域知识与意图表达更值钱；历史会话是“真实流程”的矿。**
   模型越强，瓶颈越转向“把意图和愿景清晰传达给 Agent”，有深度领域知识且略懂技术的人优势更大。TDD 等术语的作用是让 Agent 换一种思考顺序（先写预期行为/测试），而不只是得到测试代码。她的 `recall` skill 来自一个具体痛点：新会话需要继承旧会话的上下文，于是把“回看历史会话、压缩上下文”固化成 skill。她预计 skill 会越来越小：去年的 skill 写了大量具体命令，现在更多只保留 workflow 与决策准则。

```mermaid
flowchart TD
    A["人充当 meat proxy：<br/>转述结果 / 标准 / 外部反馈"] --> B["① 验证：给 Agent 手和眼<br/>跑应用·点击·取 trace·hill climb"]
    B --> C["② 固化机械与约束：<br/>CLI/脚本 + lint/类型/目录架构"]
    C --> D["③ 接通外循环：<br/>Slack/Issue/告警 → 分诊复现"]
    D --> E["④ 编排与聚合：<br/>coordinator + sweep 记录缓冲"]
    E --> F["⑤ 采样评审与环境纠偏：<br/>合并后抽样，重复失败改规则"]
    F --> G["条件性自治：<br/>可验证 + 可逆 → 夜间自修自合并<br/>单向门/不可验证 → 保留人工"]
    H["历史会话中的人工纠正"] -->|提炼为 skill/lint/AGENTS| C
    F -.重复模式.-> C
```

> 标注区分：
> - 【来源可确认】视频简介、第三方逐字稿中反复出现的概念（meat proxy、verification、CLI、lint、inner/outer loop、coordinator、sampling、one-way door、recall）与章节时间轴。
> - 【外部补充】具体数字、公司/产品归属、Dune/Grokbot 等名称与“每月 2500 PR”的解释，来自 B 站简介及 pjfp、minkeyrink、xiaohu 等二手整理；**非官方字幕逐字引用**。
> - 【本库落地】结合 cb-common、Java/Maven、多仓与现有专题的建议，不是受访者原话。

## 4. 可落地动作（先验证，再固化，再接上下文）

1. **先补“验证 skill”，而不是先加更多提示词。**
   让 Agent 能一条命令完成：构建/启动服务/健康检查/关键接口或页面操作/日志与截图断言；把验证结果（通过、失败堆栈、trace）结构化输出。对应 [`43`](../43-Skills技能体系/README.md) 的 Create Verification、[`30`](../30-模板与落地/AGENTS-java-springboot-template.md) 的测试与门禁。
2. **把重复的机械步骤收进脚本/CLI。**
   构建、依赖与许可证检查、格式化、版本升级 code mod、多模块发布等写成可重复脚本（可放 cb-common 的 scripts 或独立 CLI），skill 只描述何时调用、如何判读结果；避免每个 Agent 每次重写诊断工具。
3. **把高频错误转成 CI 硬规则。**
   用 Maven Enforcer（依赖/版本/收敛）、ArchUnit（模块依赖与包边界）、Checkstyle/SpotBugs/Error Prone、覆盖率门槛等，让违规在提交/构建时立即失败；架构约定（每功能独立包、注册式扩展）也用测试固化，而不是靠评审口头提醒。
4. **接通“外循环”，让缺陷自己进入任务。**
   为 Issue/告警/反馈建立标准化入口（复现步骤、环境、版本、日志），Agent 先复现并确认是否仍存在于主干，再改代码；上下文中枢可参考 [`40-HomeRepo`](../40-HomeRepo家仓库模式/README.md) 的多仓导航与指针机制。
5. **相关缺陷聚合 + 只读扫描缓冲。**
   用 coordinator/批量任务把同一根因的报告合并；对依赖违规、重复代码、过期 TODO 等做“只记录不自动改”的定期扫描，先看趋势再做结构性修复，避免逐文件打补丁。
6. **评审改为采样 + 环境纠偏。**
   合并后抽样读提交历史；当同一类问题在多个 Agent/多个 PR 重复出现，优先改 skill、lint、类型、模板与 CI，而不是逐条纠正。PR 描述与变更切片要小、可回滚。
7. **明确自动合并的边界。**
   仅在“可自动验证 + 可逆 + 有回滚/审计/预算控制”的范围内放开夜间自动合并；生产数据、不可逆发布、法律/合规相关变更保留人工。自动合并应有独立验证 Agent 群、token 预算、灰度与快速 revert 预案（呼应 [`cb-common-release-check`](../43-Skills技能体系/examples/cb-common-release-check/SKILL.md)）。
8. **定期挖掘历史会话与人工纠正。**
   把每次“不得不介入/反复解释”的点沉淀为 skill、AGENTS 规则、检查项或测试（recall 思路）；这与 [`31-AGENTS专题`](../31-AGENTS专题/README.md) 的“规则来自真实纠错”一致。

## 5. 与本库的映射

| 访谈要点 | 本库对应 | 状态/下一步 |
|---|---|---|
| 验证是第一技能、验证自动维护 | 01 篇 Create Verification；[`43`](../43-Skills技能体系/README.md)；[`30`](../30-模板与落地/AGENTS-java-springboot-template.md) | 待为 cb-common 设计统一验证命令与示例 skill |
| 确定性步骤进 CLI/脚本 | 30 模板、cb-common 脚本化发布 | 可把升级、依赖检查、格式化沉淀为脚本 |
| 失败→lint/类型/架构约束 | Enforcer/ArchUnit/SpotBugs；[`31`](../31-AGENTS专题/README.md) | 待补 ArchUnit 模块边界示例 |
| 内/外循环、外部上下文接入 | [`40-HomeRepo`](../40-HomeRepo家仓库模式/README.md)、Issue 模板 | 待设计缺陷反馈→复现→修复的标准流程 |
| coordinator、批量聚合、并行隔离 | [`42-GitWorktree`](../42-GitWorktree并行开发/README.md)、[`团队内部实践（仅本地留存）`](../团队内部实践（仅本地留存）/README.md) | 多 Agent 编排方案待沉淀 |
| 采样评审、合并后纠偏 | 代码评审规范（待建）、`cb-common-release-check` | 可在 50 或 30 增加“采样+规则纠偏”流程 |
| recall：历史会话→skill | [`43`](../43-Skills技能体系/README.md)、[`31`](../31-AGENTS专题/README.md) | 可做会话复盘→规则的模板 |
| 单向门/可验证性/自动合并边界 | 发布检查、回滚与灰度 | 与发布流程/发布检查 skill 合并设计 |

## 6. 边界、数据可信度与待核实

- **字幕**：B 站匿名 `x/player/v2` 与 wbi 签名 `x/player/wbi/v2` 均返回 0 条字幕（可能需登录或风控）；B 站简介称“附完整英中双语字幕”，但本次未取得，**未逐字引用**。本文的措辞来自第三方自动转写/摘要，可能存在识别误差。
- **PR 数字口径冲突（重要）**：
  - B 站标题/简介与多数二手稿写“每月约 **2500** 个 PR”；受访人在逐字稿中强调其中大量是代码整理/维护（gardening），**不能等同于 2500 个新功能**，PR 数量主要反映“工作被切得多细”。
  - 另有片段出现“3,000 full”等说法；日文整理站还提到另一公开场合“10 月约 11,000 PR、revert 约 0.5%、信任体系约 6 个月建成”。这些可能来自不同时间/不同统计口径或不同演讲，**不要混用为同一组数字**；引用时必须注明场合与口径。
  - “revert≈0.5%”“约 6 个月”等均为**作者自述、非独立受控验证**。
- **公司/产品归属时效**：访谈时公司名称（Cursor / 资料中的 SpaceX AI）、Grokbot、Dune 框架、pstack 安装方式与版本均可能随时间变化；以官方仓库与当前招聘/公告为准。pstack 入口仍见 `cursor/plugins`（见 01 篇待核实）。
- **时间轴**：第 3 节章节时间来自第三方整理（pjfp/minkeyrink），非 B 站官方章节，精度可能有偏差；如需精确引用原话与时间点，应在登录态取得官方双语字幕或回看原视频。
- **待核实清单**：
  1. 官方字幕下载与逐字校对；
  2. 2500 / 3000 / 11000 三组数字各自的统计口径、时间窗与来源场合；
  3. Dune、Grokbot、pstack 的准确名称、仓库与许可证；
  4. coordinator/verifier swarm 的具体工具实现与 token 成本；
  5. “夜间自动合并”的实际触发条件、回滚与审计机制。

## 7. 来源

- B 站原始视频：<https://www.bilibili.com/video/BV1AjH66gETc/>（UP：山人自有GoodIdea，2026-10-04，约 65:36）
- 英文原直播（Matt Pocock 频道）：<https://www.youtube.com/watch?v=MN9dGgmLyso>
- 第三方逐字稿与章节时间轴（minkeyrink）：<https://minkeyrink.com/insights/shipping-1000s-of-prs.html>
- 第三方要点整理（PJFP，含章节与引语）：<https://pjfp.com/poteto-pstack-meat-proxy-coding-agents-spacex/>
- 中文深度解读（XiaoHu.AI）：<https://xiaohu.ai/en/article/poteto-agent-engineering/>
- 相关中文搬运/章节参考：<https://www.bilibili.com/video/BV1v3Hr6aEG1/>
- 本地海报：`参考资料/03-pstack访谈-从人肉代理到黑灯工厂.png`；可编辑源：`海报/02-pstack访谈-信任阶梯与验证闭环.html`

## 8. 同主题延伸

- [03 信任曲线与 GrokBot 团队工作坊](03-信任曲线与GrokBot团队工作坊.md)：同一条信任阶梯在工作坊中的具体落地物——`control-glass` + `feature map`、Benny 证据化复现、Dune 硬约束与 600+ PR 重构还债、技能盲测，以及“人上移到目标与验收”的分工。本篇偏访谈机制与内外循环，03 偏可直接照搬的工具、证据与架构约束。
