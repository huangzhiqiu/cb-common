# 02 · AI Guide 精选 12 仓知识地图（批量克隆与导航）

> 类型：**多个外部仓库的批量知识地图 / 阅读路径 / 本库映射**（2026-12-29 克隆整理）
> 与 [`01-liyupi-ai-guide-知识库脉络.md`](01-liyupi-ai-guide-知识库脉络.md) 的关系：01 是单仓深度脉络；本文件是 12 个精选仓的**横向总入口与分类导航**。02–13 的逐仓单篇已于 2026-12-29 拆到 [`知识库脉络/`](知识库脉络/README.md)，每篇含元信息、真实结构、Java 路径、本库映射与待精读；本文件继续承载跨仓路线与排障。
> 来源：GitHub REST API 元数据（2026-12-29）+ 本地浅克隆实测；commit 为 `--depth 1` 克隆当日默认分支短哈希。
> 克隆方式：[`../clone-ai-guides.ps1`](../clone-ai-guides.ps1) + [`../ai-guides-list.psv`](../ai-guides-list.psv)；日志在 [`../clone-logs/`](../clone-logs/)。
> 许可：仅个人学习；CC BY-NC-SA 类文档**不得商用/公开分发原文**；`llm-universe` 与 `awesome-ai-agents` 许可需使用前复核。

---

## 1. 一页结论

- 本次新增 **11 个浅克隆**（编号 02–11、13），`github/awesome-copilot`（编号 12）**复用 01 区已有克隆**，不重复下载。
- 实际工作区体积约 **4.6 GB**（含 `.git`；GitHub API 的 size 含对象估算，明显偏大，如 generative-ai API 显示 7GB、本地约 1.27GB）。
- 按用途分三类：**A 系统入门/路线/部署微调（4）**、**B Agent/RAG/官方应用示例（5）**、**C 提示词/指令技能/资源导航（3，其中 1 个复用）**。
- 对 Java 后端 + Agent/Skill 体系，优先顺序：**03 AI Agents 入门、07 LLM Universe（RAG）、09 Claude Cookbooks、10 OpenAI Cookbook、12 awesome-copilot（复用）、11 提示词指南**。
- 所有仓仅离线克隆，**未执行其中脚本/hooks**；notebook 与代码示例运行前需自行配置模型 Key、依赖与网络。

```mermaid
flowchart LR
  R["70 区 AI Guide 精选 12 仓"]
  R --> A["A 入门/路线/部署<br/>02 生成式AI课 · 04 LLM路线 · 05 吴恩达中文 · 06 开源模型微调"]
  R --> B["B Agent/RAG/示例<br/>03 Agent课 · 07 RAG应用 · 08 HF Agent课 · 09 Claude Cookbook · 10 OpenAI Cookbook"]
  R --> C["C 提示词/技能/导航<br/>11 提示词指南 · 12 awesome-copilot(复用) · 13 Agent清单"]
```

---

## 2. 总表（编号 / 体积 / 版本 / 许可 / 入口）

| # | 仓库（本地目录） | 体积 | commit | 许可 | 一句话定位 |
|---|---|---:|---|---|---|
| 02 | [microsoft/generative-ai-for-beginners](https://github.com/microsoft/generative-ai-for-beginners) · [`microsoft-generative-ai-for-beginners/`](../microsoft-generative-ai-for-beginners/) | 1273.7 MB | `899f0de` | MIT | 微软 21 课生成式 AI 入门：LLM 对比、负责任 AI、Prompt 基础/进阶、文本/聊天/搜索/图像/低代码应用、函数调用等 |
| 03 | [microsoft/ai-agents-for-beginners](https://github.com/microsoft/ai-agents-for-beginners) · [`microsoft-ai-agents-for-beginners/`](../microsoft-ai-agents-for-beginners/) | 921.6 MB | `f0de570` | MIT | 微软 10+ 课 AI Agent：框架、设计模式、工具调用、Agentic RAG、可信 Agent、规划、多 Agent、元认知、生产化 |
| 04 | [mlabonne/llm-course](https://github.com/mlabonne/llm-course) · [`mlabonne-llm-course/`](../mlabonne-llm-course/) | 1.6 MB | `7abd96e` | Apache-2.0 | LLM 学习路线（数学/基础/应用）+ Colab，体小、适合做路线索引 |
| 05 | [datawhalechina/llm-cookbook](https://github.com/datawhalechina/llm-cookbook) · [`datawhalechina-llm-cookbook/`](../datawhalechina-llm-cookbook/) | 395.2 MB | `3c336be` | **CC BY-NC-SA 4.0**（README 声明） | 吴恩达大模型系列课程中文翻译与实战 notebook |
| 06 | [datawhalechina/self-llm](https://github.com/datawhalechina/self-llm) · [`datawhalechina-self-llm/`](../datawhalechina-self-llm/) | 470.4 MB | `4da223b` | Apache-2.0 | 开源 LLM/MLLM 本地部署、全参/LoRA 微调、多硬件（含昇腾/沐曦/MLX）支持 |
| 07 | [datawhalechina/llm-universe](https://github.com/datawhalechina/llm-universe) · [`datawhalechina-llm-universe/`](../datawhalechina-llm-universe/) | 231.7 MB | `a1d24dd` | **根目录/README 未检出标准许可，使用前复核**（DataWhale 多数教程为 CC BY-NC-SA） | 面向开发者的大模型应用开发：Prompt、知识库、RAG、Agent、项目实战（`docs/`、`notebook/`） |
| 08 | [huggingface/agents-course](https://github.com/huggingface/agents-course) · [`huggingface-agents-course/`](../huggingface-agents-course/) | 4.0 MB | `59956ca` | Apache-2.0 | Hugging Face 官方 Agent 课程（`units/` 分单元、quiz、脚本），轻量 |
| 09 | [anthropics/claude-cookbooks](https://github.com/anthropics/claude-cookbooks) · [`anthropics-claude-cookbooks/`](../anthropics-claude-cookbooks/) | 403.1 MB | `6456e20` | MIT | Anthropic 官方 cookbook（原 `anthropic-cookbook` 已迁移）：`capabilities`、`coding`、`evals`、`claude_agent_sdk`、`cost_optimization`、`extended_thinking`、`finetuning`、`managed_agents` 等 |
| 10 | [openai/openai-cookbook](https://github.com/openai/openai-cookbook) · [`openai-openai-cookbook/`](../openai-openai-cookbook/) | 807.9 MB | `789c726` | MIT | OpenAI 官方示例与指南：`examples/`、`articles/`、RAG、函数调用、批处理、评测、`AGENTS.md` 等 |
| 11 | [dair-ai/Prompt-Engineering-Guide](https://github.com/dair-ai/Prompt-Engineering-Guide) · [`dair-ai-prompt-engineering-guide/`](../dair-ai-prompt-engineering-guide/) | 147.0 MB | `5767372` | MIT | 提示词工程指南（`guides/`、`notebooks/`、`lecture/`、论文与资源），Next.js 站点源码 |
| 12 | [github/awesome-copilot](https://github.com/github/awesome-copilot) · **复用 `01-通用规范/AI协作规范/awesome-copilot/`** | 约 265 MB（01 区 2026-12-25 实测） | 见 01 区 | MIT | 社区 instructions/agents/**skills**/配置合集；本次未重复克隆（90 清单编号 5，197 instructions/487 skills）。`create-agentsmd` 上游路径变动需在该仓内重新搜索 |
| 13 | [e2b-dev/awesome-ai-agents](https://github.com/e2b-dev/awesome-ai-agents) · [`e2b-dev-awesome-ai-agents/`](../e2b-dev-awesome-ai-agents/) | 6.7 MB | `9b68490` | `LICENSE.md`（GitHub 标 NOASSERTION，**列表混合许可，引用单个项目时逐一看其协议**） | 自治 AI Agent 项目/产品资源导航（README 为主） |

> 体积为 2026-12-29 工作区递归文件实测（含嵌套 `.git`），更新后会变化；精确大小与耗时见 [`clone-logs/`](../clone-logs/) 最新 `clone-summary-*.psv`。

---

## 3. 分类阅读路径（按角色）

### 3.1 想系统补 LLM / 生成式 AI 基础

1. **04 llm-course**（最轻，先建立数学/应用路线）→ 2. **02 generative-ai-for-beginners** 的 `00-course-setup` 与 `01-05`（概念、LLM 对比、负责任使用、Prompt）→ 3. 中文跟随 **05 llm-cookbook** 跑 notebook。
- 注意：02 有 11+ 课且含图像/低代码，**Java 后端可重点看文本生成、聊天应用、搜索/RAG、函数调用、集成**，图像/低代码部分按需。

### 3.2 想做 Agent / RAG / 后端应用落地（最贴合本库）

1. **07 llm-universe**（中文、RAG 与知识库应用，上手快）→ 2. **03 ai-agents-for-beginners** 的 `04-tool-use`、`05-agentic-rag`、`07-planning-design`、`08-multi-agent`、`09-metacognition`、`10-production`；3. 概念与轻量练习用 **08 agents-course**。
2. 官方代码范式：**09 claude-cookbooks**（`coding`、`claude_agent_sdk`、`evals`、`cost_optimization`、`managed_agents`）与 **10 openai-cookbook**（`examples/` 中 RAG、function-calling、batch、evaluation）。
3. 部署/本地模型/微调：**06 self-llm**（仅在需要本地化模型或 LoRA 时深入；与 cb-common 生产栈关系较弱）。

### 3.3 提示词、指令与 Skill/Agent 模板

- **11 Prompt Engineering Guide**：系统方法与论文；与本库 60-04、31 AGENTS、43 Skills 互相印证。
- **12 awesome-copilot（复用）**：直接检索 `skills/`、`agents/`、`instructions/`，是 43 技能体系与 50 团队实践的外部来源；新增技能仍需按 43 §5 审计。
- **13 awesome-ai-agents**：当“找还有哪些 Agent 项目/框架”的导航页，不适合作为教程精读。

---

## 4. 与本库的映射（不复制原文，只做衔接）

| 外部仓主题 | 本库落点 | 衔接方式 |
|---|---|---|
| RAG / 知识库 / 检索增强 | [`30-模板与落地`](../../30-模板与落地/)、[`41-Graphify代码图谱`](../../41-Graphify代码图谱/README.md)、`02-参考资料` | 07/10 的 RAG 示例用于理解检索链路；生产约束（日志、traceId、BOM、测试）以 cb-common 为准 |
| Agent 设计模式、多 Agent、规划、可观测、生产化 | [`团队内部实践（仅本地留存）`](../../团队内部实践（仅本地留存）/README.md)、[`43-Skills技能体系`](../../43-Skills技能体系/README.md)、[`Agent与Skill的关系.md`](../../43-Skills技能体系/Agent与Skill的关系.md) | 03/08/09 提供概念与示例；团队内部平台/内网/合规以 50 README 保密口径为准 |
| 提示词工程、上下文、幻觉、评测 | [`60-编程最佳实践`](../../60-编程最佳实践/README.md)、[`04-土豆姐提示词四阶路线.md`](../../60-编程最佳实践/04-土豆姐提示词四阶路线.md) | 11 的方法与 01 鱼皮脉络交叉验证；单篇可执行结论走 60 编号 |
| CLAUDE.md / AGENTS / instructions / skills 生态 | [`31-AGENTS专题`](../../31-AGENTS专题/README.md)、[`30-模板与落地`](../../30-模板与落地/)、[`43`](../../43-Skills技能体系/README.md) | 12 复用仓是模板与技能候选库；`create-agentsmd` 需在该仓重新定位（原 prompts 路径 404） |
| 本地模型部署 / 微调 / 多硬件 | 暂无可直接落地的 Java 后端专题 | 仅在需要模型本地化时单开专题；引用注明硬件与版本 |
| 模型动态 / 行业资讯 | 无长期沉淀 | 时效性内容按来源日期引用，不进入长期规范 |

---

## 5. 下载、更新与故障记录

- **网络**：本机直连 `github.com:443` 会被重置；已在脚本默认使用本地代理 `http://127.0.0.1:7897`（仅通过 `git -c http.proxy=...` 生效，**未改全局 git config**）。不需要时代理传 `-Proxy ''`。
- **长路径**：`datawhalechina/llm-cookbook` 首次 checkout 因 Windows 长路径失败，已用 `git -c core.longpaths=true clone` 成功（`3c336be`，503 文件）。后续若其他中文/深路径仓报同类错误，同样加该参数。
- **断点续跑**：脚本对已有有效 HEAD 的目录跳过；失败残留（无 HEAD）会自动删除重建。重跑：
  ```powershell
  & "C:\Users\Administrator\Desktop\项目基础包建设\05-AI开发\70-外部仓库参考\clone-ai-guides.ps1"
  ```
- **更新**：`git -C <目录> pull --ff-only`，或按 [`90-维护与仓库清单/更新瘦身与Git忽略.md`](../../90-维护与仓库清单/更新瘦身与Git忽略.md) 的递归方式。
- **忽略**：11 个克隆目录已加入根 `.gitignore` 的 70 段（`05-AI开发/70-外部仓库参考/<dir>/`）；本地图、清单、脚本、日志不被忽略。

---

## 6. 逐仓深度脉络（已拆）

02–13 已按统一六段模板拆为单篇，目录为 [`知识库脉络/`](知识库脉络/README.md)，总索引：[`知识库脉络/README.md`](知识库脉络/README.md)。

| 编号 | 单篇 |
|---|---|
| 02 | [microsoft-generative-ai-for-beginners](知识库脉络/02-microsoft-generative-ai-for-beginners.md) |
| 03 | [microsoft-ai-agents-for-beginners](知识库脉络/03-microsoft-ai-agents-for-beginners.md) |
| 04 | [mlabonne-llm-course](知识库脉络/04-mlabonne-llm-course.md) |
| 05 | [datawhalechina-llm-cookbook](知识库脉络/05-datawhalechina-llm-cookbook.md) |
| 06 | [datawhalechina-self-llm](知识库脉络/06-datawhalechina-self-llm.md) |
| 07 | [datawhalechina-llm-universe](知识库脉络/07-datawhalechina-llm-universe.md) |
| 08 | [huggingface-agents-course](知识库脉络/08-huggingface-agents-course.md) |
| 09 | [anthropics-claude-cookbooks](知识库脉络/09-anthropics-claude-cookbooks.md) |
| 10 | [openai-openai-cookbook](知识库脉络/10-openai-openai-cookbook.md) |
| 11 | [dair-prompt-engineering-guide](知识库脉络/11-dair-prompt-engineering-guide.md) |
| 12 | [github-awesome-copilot（复用 01 区）](知识库脉络/12-github-awesome-copilot.md) |
| 13 | [e2b-awesome-ai-agents](知识库脉络/13-e2b-awesome-ai-agents.md) |

每份固定包含：元信息（commit/许可/采集日）、一句话定位、真实目录结构、Java 后端阅读路径、与本库映射、注意与待精读。新增外部仓仍走 [`70/README.md`](../README.md) §2 的登记与 `.gitignore` 流程，并在 `知识库脉络/` 加一篇、在总索引登记。

## 7. 待办

- [ ] 复核 `datawhalechina/llm-universe` 的准确许可（仓库主页/作者声明），并在 70 总表与 90 清单补登。
- [x] 02–13 已拆单仓脉络（2026-12-29，见 §6）；后续逐篇精读时，把可执行结论回链 30/31/43/50/60。
- [ ] 12 awesome-copilot 已在 01 区；如在 70 区需要独立入口，可在 70 README 做相对链接，不做第二份克隆。
