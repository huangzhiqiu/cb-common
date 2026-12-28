---
name: knowledge-poster
description: 把视频、文章、播客、会议、演讲等长内容总结成结构化知识，并生成中文知识海报/信息图（数据驱动的可编辑 HTML，可导出 2x PNG 或 PDF）。当用户要求“总结并做成图/一图读懂/信息图/海报/知识卡片/图解”，或提供一张排版成熟的截图、要求“复刻同款效果但换不同内容”时使用。覆盖资料提取、事实甄别、结构化（金字塔/SCQA/MECE、阶段泳道、思想宫格）、HTML 模板填充、无头浏览器导出与归档。
---

# Knowledge Poster：从资料到可编辑知识海报

把“看不懂的长内容”压缩成“一张能讲清的图”，并保证内容可核对、版式可复用。

## 工作流

1. **确认输入与产物**
   - 输入：视频/文章/链接/文稿/截图，或用户直接给的结构化文字。
   - 产物：先判断是“只做结构化笔记”还是“笔记 + 海报”。大段代码、多张数据图表、复杂对比矩阵不适合单张海报，保留为 Markdown 笔记，海报只做索引。
   - 若在 cb-common/项目资料库中工作，外部内容先按 `60-编程最佳实践/_模板-外部内容总结.md` 成稿，再抽海报数据。

2. **总结与甄别**
   - 按 [`references/summarization-methods.md`](references/summarization-methods.md) 执行：采集 → 提取（事实/观点/证据/行动）→ 去重归类 → 结构化 → 费曼复述压缩。
   - 无逐字稿时明确标注“未逐字转录/二手整理”，**不得编造时间轴、原话、命令、数字**；人名、仓库、版本、数据回官方来源核验。

3. **选结构、映射字段**
   - 流程/阶段用多列泳道；并列方法用卡片网格；优先级/约束用虚线框或倒金字塔；跨阶段原则用思想宫格；当前重点用聚焦条。
   - 字段、资料表单、默认编排见 [`references/poster-data-schema.md`](references/poster-data-schema.md)。
   - 一张海报只证明一个核心信息；卡片文案“术语 + 一句解释”，描述控制在 1–3 行。

4. **生成 HTML**
   - 复制 [`assets/poster-template.html`](assets/poster-template.html) 到目标目录（建议命名 `NN-主题-海报.html`）。
   - 只改顶部 `const DATA`，不要改渲染函数；新增区块时再扩展模板并同步字段文档。
   - 颜色语义：蓝=需求/输入，绿=实施/验证，橙=复盘/输出，紫=思想，红=聚焦条。

5. **渲染并人工验收**
   - 用 [`scripts/export-png.ps1`](scripts/export-png.ps1) 导出 2x PNG（自动查找本机 Edge/Chrome）：
     ```powershell
     .\scripts\export-png.ps1 -Html ".\NN-主题-海报.html" -Out ".\参考资料\NN-海报.png" -Height 1800
     ```
   - 必须实际打开 PNG 检查：文字溢出/截断、列高失衡、底部大片空白、对比不足。被截断就增大 `-Height`，空白过多就减小；每次只调一个变量。
   - 打印/PDF：浏览器打开后“打印 → 另存 PDF”，开启背景图形。

6. **归档与登记**
   - 源 HTML 放模板/海报目录，PNG 放对应笔记 `参考资料/`，笔记正文引用图片并登记来源、整理日期、待核实项。
   - 在对应 README/索引登记；若总结出可复用流程或脚本，回链到 Skills/Worktree/HomeRepo/模板等专题。

## 资源

- [`references/summarization-methods.md`](references/summarization-methods.md)：五步总结法、四类信息提取、金字塔/SCQA/MECE、康奈尔+费曼、参考来源。
- [`references/poster-data-schema.md`](references/poster-data-schema.md)：DATA 字段字典、可复制资料表单、默认结构选型。
- [`references/visual-design.md`](references/visual-design.md)：视觉层级、配色字体、间距密度、导出验收。
- [`assets/poster-template.html`](assets/poster-template.html)：零依赖、数据驱动的中文海报模板（阶段/卡片/人物/思想数量自适应）。
- [`scripts/export-png.ps1`](scripts/export-png.ps1)：无头浏览器导出 PNG。

## 硬约束

- 海报是二次整理稿，页脚必须有来源；与官方资料冲突时以官方为准并标注。
- 不把无法核实的数字、原话、时间轴写成确定事实；作者自述数据标注“自述/非受控实验”。
- 不在海报里堆完整代码与长论证；信息过载时拆成多图或保留长笔记。
- 模板为单文件离线页面，不依赖外部 CDN；需要新增字体/图表库时先评估离线与可移植性。
