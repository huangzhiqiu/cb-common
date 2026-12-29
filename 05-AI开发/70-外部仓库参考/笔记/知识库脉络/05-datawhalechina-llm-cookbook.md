# 05 · datawhalechina/llm-cookbook 脉络

> 仓库：<https://github.com/datawhalechina/llm-cookbook>
> 本地：[`../../datawhalechina-llm-cookbook/`](../../datawhalechina-llm-cookbook/)
> 版本：`3c336be`（2026-12-29）｜约 395 MB｜许可 **CC BY-NC-SA 4.0**（README 声明，无独立 LICENSE 文件）
> 形态：面向开发者的《大模型手册》，吴恩达大模型系列课程中文翻译与实战；实测约 140 md、73 ipynb，含 `content/`、`docs/`、`figures/`、`utils/`、`Env-Setup.md`。

## 一句话定位

中文、面向开发者的 LLM 应用入门 notebook 合集，适合快速跟做 Prompt、LangChain、RAG、Agent 等经典练习；**内容为课程翻译，时效性与原版同步，引用需注明**。

## 真实结构

- `content/`：按课程/章节组织的正文与 notebook（具体小节以目录为准）。
- `docs/`：文档站配置/生成内容；`figures/`：配图；`utils/`：辅助代码。
- `Env-Setup.md`：环境与 Key 配置；`pyproject.toml`、`uv.lock`：Python 依赖。

## Java 后端推荐路径

1. 先读 `Env-Setup.md`，确认 Python 环境与模型 Key（仅本地练习，**不要把 Key 写入仓库或文档**）。
2. Prompt 与基础调用 → LangChain 链/检索 → RAG 与向量库 → Agent/工具调用。
3. 学的是**流程与概念**；Java 落地用 Spring AI / 自有 HTTP 封装，不照搬 Python SDK。
4. 与本库 [`30-模板与落地`](../../../30-模板与落地/)、[`41-Graphify`](../../../41-Graphify代码图谱/README.md) 的 RAG/图谱方案对照。

## 与本库映射

| 主题 | 落点 |
|---|---|
| Prompt/对话工程 | [`60-编程最佳实践`](../../../60-编程最佳实践/README.md)、[`31-AGENTS`](../../../31-AGENTS专题/README.md) |
| RAG/知识库 | [`07-llm-universe`](./07-datawhalechina-llm-universe.md)、[`41-Graphify`](../../../41-Graphify代码图谱/README.md) |
| Agent/工具调用 | [`03-ai-agents-for-beginners`](./03-microsoft-ai-agents-for-beginners.md)、[`43-Skills`](../../../43-Skills技能体系/README.md) |

## 注意

- **CC BY-NC-SA 4.0**：仅个人学习，不得商用、不得随外层仓库公开分发原文/翻译；衍生内容需相同协议。
- 首次 clone 因 Windows 长路径失败，已用 `git -c core.longpaths=true` 解决；更新若再报错同样处理。
- 未运行 notebook；依赖与模型接口可能随版本变化。

## 待精读

- [ ] 选 RAG 与 Agent 两部分，提炼“检索—上下文—工具—引用”的最小闭环，作为 Java 侧实现的需求清单。
