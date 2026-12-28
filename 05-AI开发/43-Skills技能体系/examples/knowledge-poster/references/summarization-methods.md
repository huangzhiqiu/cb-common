# 如何把视频 / 文章 / 会议总结成可上海报的知识

> 目标不是“把原文缩短”，而是**先理解、再甄别、后结构化、最后压缩成一张图能承载的知识**。
> 本文件是方法论；字段怎么填见 [`poster-data-schema.md`](poster-data-schema.md)，排版约束见 [`visual-design.md`](visual-design.md)。
> 访问/核验日期：2026-12-28。

## 0. 底线：先分清“事实”和“转述”

- 有官方字幕/原文/逐字稿：可直接引用，并保留时间戳或章节。
- **拿不到逐字稿时，禁止编造时间轴、原话、命令、数字**。只能依据简介、评论、作者其他公开资料做交叉整理，并明确标注“未逐字转录 / 二手整理 / 作者自述（非受控实验）”。
- 数字、人名、仓库名、版本号、许可证、链接必须回官方来源核验；海报页脚写清来源与整理日期。
- 海报是**二次整理稿**，不是官方原图；与官方资料冲突时，以官方为准并在笔记“待核实”登记。

## 1. 五步流程

### 第 1 步：采集与定位
- 记录来源：标题、作者/UP、发布日期、时长或篇幅、原始 URL、采集日期。
- 取正文优先级：官方字幕/文字稿 > 平台接口/简介 > 作者博客/官方仓库 > 高可信二手解读；评论只作线索，不作结论。
- 明确受众与产物：给谁看（自己/团队/公开）、要解决什么问题、要海报还是长笔记。**一张海报只证明一个核心信息**；信息过多时拆成多篇/多图，不要塞进一张。

### 第 2 步：提取四类信息
边读边把内容分到四个篮子（可在笔记中用小标题或表格）：

| 类别 | 提取什么 | 海报去向 |
|---|---|---|
| 事实/数据 | 定义、数字、版本、仓库、流程步骤、命令 | 卡片描述、页脚来源 |
| 观点/主张 | 作者的核心判断、口号、方法论、取舍 | 人物卡 core、ideas、summary |
| 证据/案例 | 支撑主张的实验、案例、对比、反例 | 卡片描述（精简）或长笔记 |
| 行动项/边界 | 可执行动作、落地条件、适用与不适用、风险 | focus、阶段产出、待办 |

提取时保留“术语 + 一句解释”的配对，而不是只抄术语（例如 `TDD｜先写会失败的测试，再改代码`）。

### 第 3 步：甄别与合并
- 去重：同一观点换了三种说法，合并成一条；区分“结论”和“支持结论的例子”。
- 归类：判断内容的真实叙事结构，不要硬套三阶段。常见结构：
  - **流程/阶段/时间线**：有先后、有产出 → 多列泳道（需求→实施→复盘）。
  - **并列方法/技能/工具**：无先后、可并列 → 卡片网格或四宫格。
  - **对比/取舍**：两方案、新旧、优劣 → 左右对比矩阵（当前模板不支持时，先出结构化笔记或新增变体）。
  - **层级/优先级**：金字塔、依赖顺序、约束优先级 → 虚线框/倒金字塔/层级图。
  - **论点—论据**：一个主张下多条理由与证据 → 金字塔结构。
- 归类时用 MECE 自检：同一层的分组**不重叠、合起来不遗漏**；发现重叠就合并，发现缺口就补一个“其他/风险”或在笔记中标注。

### 第 4 步：结构化（金字塔 / SCQA / 流程）
- **结论先行（金字塔原理）**：先写一句话主结论，再用 2–4 个分组理由支撑，每个理由下挂证据。思考时可以自下而上（先堆事实），呈现时自上而下（先给答案）。
- **SCQA 开场**：Situation 背景 → Complication 冲突/变化 → Question 问题 → Answer 结论。适合写海报副标题和笔记开头。
- **流程型内容**：按“阶段名 + 该阶段目标 + 关键动作 + 阶段产出”组织；阶段之间的箭头/编号表达先后依赖。
- 结构化的产物是一份**内容骨架（outline）**，先确认骨架成立，再做视觉，避免“好看但没说清”。

### 第 5 步：压缩与理解检验
- **费曼复述**：遮住原文，用大白话把每条讲给“不懂该主题的人”听；只能重复术语、举不出例子、讲不清边界的，说明还没理解，回原文补。
- **康奈尔三栏**：右侧记要点，左侧事后补关键词/疑问，底部用 2–3 句自己的话总结；底部总结写不出来，说明需要重读。
- **海报文案压缩**：
  - 主标题 ≤ 约 20 个汉字；副标题一句话说清“范围 + 对象”。
  - 每张卡片：标题（术语/名称）1–2 行，描述 1–3 行；删掉寒暄、重复修饰、无法验证的形容词。
  - 一条信息只在一个区块出现；详细论证、代码、时间轴放配套长笔记，海报只做索引。
- 最后写**一句话总结**（summary）：尽量是“动作 + 结果/取舍”，而不是口号堆砌。

## 2. 内容类型 → 海报区块的映射

| 素材特征 | 推荐结构 | 模板字段 |
|---|---|---|
| 1–2 位核心人物/来源，各有身份、出处、主张 | 顶部人物卡 | `people[]` |
| 有明确先后阶段，每阶段多个动作/技能 | 多列阶段泳道 | `stages[]` + `cards[]` |
| 某阶段的产出、闭环、优先级公式 | 列底虚线框/产出文字 | `stages[].footer` |
| 跨阶段的底层原则/思想（2–4 条） | 底部思想宫格 | `ideas[]` |
| 当前最该做的一件事/聚焦点 | 红色聚焦条 | `focus` |
| 全文一句话金句 | 底部总结 | `summary` |
| 来源、整理口径、版权 | 页脚 | `footer` |

不适合海报的内容（大段代码、多张数据图表、严格的时间轴、复杂对比矩阵）：**仍写成结构化 Markdown 笔记**，海报只放结论与索引，不要为了套模板而丢失信息。

## 3. 与既有资料库的衔接

- 在 cb-common / 项目资料库中，一篇外部内容先按 `60-编程最佳实践/_模板-外部内容总结.md` 成稿（一句话结论 → 背景问题 → 核心观点 → 可落地动作 → 本库映射 → 待核实 → 来源），再从中抽取海报 `DATA`。
- 海报 HTML、导出 PNG 放该篇笔记的 `参考资料/`，并在笔记中引用；模板本身的演进放 `60-编程最佳实践/templates/`。
- 若总结出的是可复用流程/脚本/规则，回链到对应专题（如 Skills、Worktree、HomeRepo、模板与落地），不要只留在海报里。

## 4. 参考来源（均为公开资料，访问于 2026-12-28）

**结构化表达 / 金字塔原理 / SCQA / MECE**
- Leaders Loop — Structured communication: Pyramid Principle, SCQA, MECE：<https://leadersloop.com/toolkit/structured-communication/>
- The Strategy Toolkit — Pyramid Principle (SCQA)：<https://thebastrategytoolkit.com/frameworks/pyramid-principle/>
- Hacking the Case Interview — Pyramid Principle 与 Issue Tree：<https://www.hackingthecaseinterview.com/pages/pyramid-principle>
- Sage 教材章节 — Structuring a Presentation（Minto Pyramid Principle）：<https://uk.sagepub.com/sites/default/files/upm-assets/122278_book_item_122278.pdf>

**笔记法 / 理解检验 / 复述**
- Cornell Alumni — Cornell Notes 起源与三栏用法（Walter Pauk）：<https://alumni.cornell.edu/cornellians/cornell-notes/>
- RemNote — Cornell notes: method, template & examples：<https://www.remnote.com/blog/cornell-notes>
- William & Mary — Study Techniques（康奈尔 + 费曼技巧）：<https://www.wm.edu/offices/studentsuccess/academic-wellbeing/documents/academic_wellbeing_study_techniques_with_alt_text.pdf>
- 少数派 — 康奈尔 + 费曼 + 卡片盒的完整闭环（中文实践）：<http://www.shturl.cc/567cf57c3e7773b04b41b54f316c4378>

**信息图 / 视觉层级 / 数据叙事**
- Visme — 12 Infographic Best Practices（一个主点、统一配色、来源页脚）：<https://visme.co/blog/infographic-best-practices/>
- Pineable — How to Design an Infographic（先定一条信息与受众、先写故事再设计、事实核查）：<https://pineable.com/blog/infographic-design-guide>
- Infographic Guides — Visual Hierarchy（字号/对比/箭头引导，强调要克制）：<https://infographic-guides.com/infographic-design-tips/>
- Maricopa Open Digital Press — Visual Hierarchy and Information Design：<https://open.maricopa.edu/english101healy/chapter/civic-action-project-part-2-designing-an-infographic/>
