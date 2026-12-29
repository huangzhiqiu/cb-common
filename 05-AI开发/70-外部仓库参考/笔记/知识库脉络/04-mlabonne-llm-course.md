# 04 · mlabonne/llm-course 脉络

> 仓库：<https://github.com/mlabonne/llm-course>
> 本地：[`../../mlabonne-llm-course/`](../../mlabonne-llm-course/)
> 版本：`7abd96e`（2026-12-29）｜约 1.6 MB｜许可 Apache-2.0
> 形态：**单 README 路线图 + 外链 Colab/notebook**，仓库本身几乎不含代码（仅 README 等，实测 1 个 md）。

## 一句话定位

公认的 LLM 学习路线图：从机器学习数学、Python、神经网络、NLP，到 LLM 架构、预训练/后训练、微调、量化与工具，适合做“我该补哪一块”的导航，而不是直接读源码。

## 真实结构（README 章节）

- Notebooks：`Tools`、`Fine-tuning`、`Quantization`、`Other`。
- LLM Fundamentals：数学、Python、神经网络、NLP。
- The LLM Scientist：LLM 架构、Pre-Training、Post-Training Datasets 等。
- 另有 LLM Engineer / 应用与部署相关章节（以 README 实际目录为准）。

## Java 后端推荐用法

- 作为**查漏补缺清单**：已具备工程能力者，重点看“应用开发、RAG、微调概念、量化与部署成本”，数学/训练部分按需。
- 微调/量化只在需要本地模型或私有化时深入；与 cb-common 的 Java 技术栈无直接代码复用。
- 外链 notebook 需在线运行，不在本地克隆内；引用时记录链接与采集日期。

## 与本库映射

| 用途 | 落点 |
|---|---|
| 学习路线/术语 | [`00-新手路线`](../../../00-新手路线/README.md)、[`31-AGENTS专题`](../../../31-AGENTS专题/README.md) |
| RAG/应用概念 | [`07-llm-universe`](./07-datawhalechina-llm-universe.md)、[`10-openai-cookbook`](./10-openai-openai-cookbook.md) |
| 模型部署/微调 | [`06-self-llm`](./06-datawhalechina-self-llm.md) |

## 注意

- 仓库是**索引而非完整教程**，内容主要在外部 Colab；不要误以为本地有全部代码。
- 许可 Apache-2.0；路线图本身可个人学习引用。

## 待精读

- [ ] 按 README 路线给 00 新手路线补“LLM 应用/部署”可选分支（仅链接与一句话说明）。
