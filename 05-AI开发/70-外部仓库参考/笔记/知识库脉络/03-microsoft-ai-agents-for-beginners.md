# 03 · microsoft/ai-agents-for-beginners 脉络

> 仓库：<https://github.com/microsoft/ai-agents-for-beginners>
> 本地：[`../../microsoft-ai-agents-for-beginners/`](../../microsoft-ai-agents-for-beginners/)
> 版本：`f0de570`（2026-12-29）｜约 922 MB｜许可 MIT
> 形态：微软 **AI Agent 系统课**（15 个单元），每单元含 README、代码、notebook；实测约 3643 md、2240 ipynb（含多语言）。

## 一句话定位

从“什么是 Agent”到工具、RAG、规划、多 Agent、记忆、协议与生产化的完整课程，是本批与团队 Agent/Skill 实践最贴合的系统教材。

## 真实结构（单元）

`00-course-setup`、`01-intro-to-ai-agents`、`02-explore-agentic-frameworks`、`03-agentic-design-patterns`、`04-tool-use`、`05-agentic-rag`、`06-building-trustworthy-agents`、`07-planning-design`、`08-multi-agent`、`09-metacognition`、`10-ai-agents-production`、`11-agentic-protocols`、`12-context-engineering`、`13-agent-memory`、`14-microsoft-agent-framework`。

## Java 后端推荐路径

1. 建立概念：`01`、`02`（框架对比）、`03`（设计模式）。
2. 核心能力：`04` 工具调用、`05` Agentic RAG、`12` 上下文工程、`13` 记忆。
3. 复杂协作：`07` 规划、`08` 多 Agent、`09` 元认知/自检。
4. 工程与落地：`06` 可信与安全、`10` 生产化（可观测、评测、成本、降级）、`11` 协议（MCP/A2A 等）、`14` 微软 Agent 框架（仅作了解，不绑定）。

## 与本库映射

| 主题 | 本库落点 |
|---|---|
| 上下文工程、规划、自主巡航 | [`50/01-AGENTS与Skills上下文工程`](../../../团队内部实践（仅本地留存）/01-AGENTS与Skills上下文工程.md)、[`50/02-Plan模式与Autopilot`](../../../团队内部实践（仅本地留存）/02-Plan模式与Autopilot自主巡航.md) |
| 多 Agent / 独立评审 | [`50/04-Subagent独立代码评审`](../../../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md)、[`43-Skills`](../../../43-Skills技能体系/README.md) |
| 工具调用 / 协议 / MCP | [`30-模板与落地`](../../../30-模板与落地/)、[`31-AGENTS专题`](../../../31-AGENTS专题/README.md)；协议以官方规范为准 |
| 记忆、RAG、评测、生产化 | [`41-Graphify`](../../../41-Graphify代码图谱/README.md)、[`60-最佳实践`](../../../60-编程最佳实践/README.md)；生产可观测接入 cb-common 日志/trace |
| Agent 与 Skill 的边界 | [`43/Agent与Skill的关系.md`](../../../43-Skills技能体系/Agent与Skill的关系.md) |

## 注意

- 代码以 Python/微软生态为主；**学架构与流程，不照搬 SDK**。
- `11-agentic-protocols`、`12-context-engineering`、`13-agent-memory` 等较新，时效性强，引用注明日期与版本。
- 未执行脚本；多语言目录使文件数偏大。

## 待精读

- [ ] `04`+`12`：工具调用与上下文预算，对照本库 AGENTS/技能的加载策略。
- [ ] `08`+`10`：多 Agent 评审与生产评测/回滚，结合 50 团队实践产出团队规范补充。
