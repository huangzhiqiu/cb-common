# 11 · dair-ai/Prompt-Engineering-Guide 脉络

> 仓库：<https://github.com/dair-ai/Prompt-Engineering-Guide>
> 本地：[`../../dair-ai-prompt-engineering-guide/`](../../dair-ai-prompt-engineering-guide/)
> 版本：`5767372`（2026-12-29）｜约 147 MB｜许可 MIT（`LICENSE.md`）
> 形态：DAIR.AI 经典**提示词工程指南**站点（Next.js），含 `guides/`、`lecture/`、`notebooks/`、`pages/`，实测约 12 md、12 ipynb（正文多为页面组件/Markdown 内容）。

## 一句话定位

提示词工程的系统化方法、论文与教学材料，适合作为“为什么这样写 Prompt”的理论依据；与本库已做的土豆姐四阶路线、上下文工程互补。

## 真实结构

- `guides/`：指南正文（技术、技巧、应用）；`lecture/`：课程讲义；`notebooks/`：可运行示例。
- `pages/`、`components/`、`ar-pages/`：Next.js 站点页面与多语言（阿拉伯语等）。
- 根 `CLAUDE.md`：该项目自身的 Agent 指令，可作 AGENTS 写法参考。

## 推荐阅读

1. 基础技巧：零样本/少样本、角色、指令清晰、分隔符、结构化输出、思维链/自一致性等（以 `guides/` 实际目录为准）。
2. 高级主题：ReAct、推理与反思、提示词优化、评测、错误处理与抗注入。
3. 结合 [`60-编程最佳实践/04-土豆姐提示词四阶路线.md`](../../../60-编程最佳实践/04-土豆姐提示词四阶路线.md)：前者是中文工程实践，本仓提供方法与论文出处。
4. 把可固化的规则迁移到 AGENTS/技能/CI，而不是停留在“提示词技巧”。

## 与本库映射

| 主题 | 落点 |
|---|---|
| 提示词方法/论文引用 | [`60-编程最佳实践`](../../../60-编程最佳实践/README.md)、[`01-liyupi 脉络`](../01-liyupi-ai-guide-知识库脉络.md) |
| 上下文/指令/角色 | [`31-AGENTS`](../../../31-AGENTS专题/README.md)、[`43-Skills`](../../../43-Skills技能体系/README.md) |
| 评测与回归 | [`50/04-Subagent评审`](../../../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md)、[`09-claude-cookbooks`](./09-anthropics-claude-cookbooks.md) |

## 注意

- 站点内容更新频繁，引用具体技巧时记录采集日期与原文链接。
- 理论示例多为通用 LLM；企业内模型的实际效果需用评测集验证，不能照搬。
- 未运行站点或 notebook。

## 待精读

- [ ] 整理一份“提示词技巧 → 可执行约束（AGENTS/测试/评审）”映射表，避免只收藏不落地。
