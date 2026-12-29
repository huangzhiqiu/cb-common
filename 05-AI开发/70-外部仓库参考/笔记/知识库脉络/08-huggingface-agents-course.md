# 08 · huggingface/agents-course 脉络

> 仓库：<https://github.com/huggingface/agents-course>
> 本地：[`../../huggingface-agents-course/`](../../huggingface-agents-course/)
> 版本：`59956ca`（2026-12-29）｜约 4 MB｜许可 Apache-2.0
> 形态：Hugging Face 官方 **Agents 课程**（`units/` 分单元 + `quiz/` 测验 + `scripts/`），轻量、偏概念与 HF 生态；实测约 25 md。

## 一句话定位

快速建立 Agent 基本术语、工具/记忆/规划与 HF 生态（smolagents 等）的认知，适合作为微软课之外的轻量补充和测验。

## 真实结构

- `units/`：课程单元（按章节编号）；`quiz/`：随堂测验；`scripts/`：辅助脚本。
- `README.md` 含 Content、Prerequisites、贡献说明与引用方式。

## 推荐用法

- 作为 [`03-microsoft-ai-agents-for-beginners`](./03-microsoft-ai-agents-for-beginners.md) 的**对照与查漏**：同一概念用两种组织方式看，便于确认理解。
- 若使用 smolagents/Hub 模型，注意其 Python 与 HF 账号体系；Java 后端只借鉴架构，不引入该运行时。
- quiz 可作为团队培训的自测题来源（遵循 Apache-2.0 与署名要求）。

## 与本库映射

| 主题 | 落点 |
|---|---|
| Agent 概念/术语 | [`43/Agent与Skill的关系`](../../../43-Skills技能体系/Agent与Skill的关系.md)、[`50/01-上下文工程`](../../../团队内部实践（仅本地留存）/01-AGENTS与Skills上下文工程.md) |
| 工具调用/记忆/规划 | [`03-ai-agents`](./03-microsoft-ai-agents-for-beginners.md)、[`09-claude-cookbooks`](./09-anthropics-claude-cookbooks.md) |
| 团队培训/测验 | [`团队内部实践（仅本地留存）`](../../../团队内部实践（仅本地留存）/README.md) |

## 注意

- 课程更新可能调整单元与框架；引用注明采集日期。
- 未执行脚本，未配置 HF Token。

## 待精读

- [ ] 把 units 中与“上下文、工具、记忆、评测”相关的条目整理成一页团队培训清单。
