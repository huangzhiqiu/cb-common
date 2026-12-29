# 09 · anthropics/claude-cookbooks 脉络

> 仓库：<https://github.com/anthropics/claude-cookbooks>（原 `anthropics/anthropic-cookbook` 已迁移/改名）
> 本地：[`../../anthropics-claude-cookbooks/`](../../anthropics-claude-cookbooks/)
> 版本：`6456e20`（2026-12-29）｜约 403 MB｜许可 MIT
> 形态：Anthropic 官方 **Claude 能力与工程实践 notebook/配方集**；实测约 96 md、106 ipynb，目录按能力与场景组织。

## 一句话定位

最贴近“真实用 Claude 做开发/Agent/评测/降本”的官方示例库，可直接对照本库的 AGENTS、Skills、子代理评审、成本与评测实践。

## 真实结构（顶层能力目录）

`capabilities`（基础能力）、`tool-use-and-integration`（工具使用与集成，README 分类）、`coding`（编程）、`claude_agent_sdk`（Agent SDK）、`evals`（评测）、`patterns`（模式）、`extended_thinking`（扩展思考）、`cost_optimization`（成本优化）、`latency_optimization`（时延优化）、`managed_agents`（托管 Agent）、`finetuning`、`multimodal`、`observability`、`misc`、`fable_5_fallback_billing` 等。

## Java 后端推荐路径

1. 编程工作流：`coding`、`patterns`，对照 Claude Code/Cursor 与本库 `31` AGENTS、`50` 团队实践。
2. Agent 工程：`claude_agent_sdk`、`tool-use-and-integration`、`managed_agents`，理解工具、权限、多步执行与子代理。
3. 质量与成本：`evals`、`cost_optimization`、`latency_optimization`、`observability`，把“可观测、可评测、可降本”落到 CI/日志/trace。
4. 高级能力：`extended_thinking`、`multimodal`、`finetuning` 按需。

## 与本库映射

| 官方主题 | 本库落点 |
|---|---|
| CLAUDE.md/指令/上下文 | [`31-AGENTS专题`](../../../31-AGENTS专题/README.md)、[`30-模板`](../../../30-模板与落地/)、[`50/01`](../../../团队内部实践（仅本地留存）/01-AGENTS与Skills上下文工程.md) |
| 子代理/独立评审/Plan | [`50/04-Subagent评审`](../../../团队内部实践（仅本地留存）/04-Subagent独立代码评审.md)、[`50/02`](../../../团队内部实践（仅本地留存）/02-Plan模式与Autopilot自主巡航.md) |
| Skills 生态 | [`43-Skills`](../../../43-Skills技能体系/README.md)、[`50/05-Skills清单`](../../../团队内部实践（仅本地留存）/05-团队Skills获取清单.md)、[`12-awesome-copilot`](./12-github-awesome-copilot.md) |
| 评测/成本/可观测 | [`60-最佳实践`](../../../60-编程最佳实践/README.md)、cb-common 日志与 traceId、[`41-Graphify`](../../../41-Graphify代码图谱/README.md) |

## 注意

- notebook 运行需 Anthropic API Key 与 Python 环境；**Key 不得入库**。
- 官方示例面向 Claude 最新模型与 SDK，API/字段变化快，引用注明日期。
- 未执行任何 notebook；MIT 许可下可参考代码，但仍需遵守 Anthropic 使用条款与公司合规。

## 待精读

- [ ] `coding` 与 `evals`：沉淀“任务拆解—测试—评审—评测”的可复用清单。
- [ ] `cost_optimization`/`latency_optimization`：形成团队模型路由、上下文裁剪与缓存策略建议。
