# 10 · *Hands-On Large Language Models*（延伸阅读）

> 编号：`10`　|　类型：英文原著（延伸阅读，非纯提示工程书）
> 作者：Jay Alammar、Maarten Grootendorst
> 出版：O'Reilly Media，2024-09　|　约 428 页　|　ISBN / 定价：以出版社页面为准（本目录未单独登记）
> 详情 / 书评：[MasterPrompting 书单与说明](https://masterprompting.net/blog/best-books-on-prompt-engineering-and-ai-agents)
> 推荐等级：延伸阅读（懂原理，才能写好提示）　|　核对日期：2026-12-30
> 关联专题：[`44`](README.md)、[`70-外部仓库参考`](../70-外部仓库参考/README.md)

---

## 1. 一句话定位

用可运行的代码讲清大模型“里面是什么、为什么这样表现”：Transformer 架构、语义检索、微调、上下文学习——想弄明白“提示为什么有效/无效”的开发者值得读。

## 2. 作者背景（为什么值得读）

- **Jay Alammar**：以可视化讲解 Transformer、大模型原理闻名（如 *The Illustrated Transformer*，公开常识）。
- **Maarten Grootendorst**：机器学习工程师，创建了 BERTopic 等开源工具（公开常识）。
- 书评为 O'Reilly 2024-09 出版，约 428 页，定位是“不需要研究背景、边跑 notebook 边理解”。

## 3. 内容地图

> 依据书评公开描述整理，**未逐章通读**。

| 板块 | 主要内容（概括） | 对后端/应用开发的价值 |
|---|---|---|
| Transformer 与表示 | 词元、注意力、模型内部表示（配代码讲解） | 理解上下文窗口、token 计费、为什么长提示效果会衰减 |
| 语义检索 | Embedding、向量检索与语义搜索 | 做 RAG、知识库时的检索原理基础 |
| 微调与上下文学习 | 微调方法；上下文学习（in-context learning） | 明白什么时候靠“写提示/给示例”就够，什么时候才需要微调 |
| 综合应用 | 以 notebook 串起文本生成、分类、检索等任务（以原书目录为准） | 为 [02](02-大模型提示工程实战.md) 的 LangChain/RAG 实操打底 |

## 4. 适合谁 / 不适合谁

- **适合**：能跑 Python notebook、想把 LLM 原理补齐的应用开发者；做 RAG/语义检索需要理解 embedding 的人。
- **不适合**：只想要提示技巧、不打算碰代码的人；需要严格生产工程治理的直接看 [08](08-PromptEngineeringInPractice.md)、[09](09-AI工程-延伸阅读.md)。

## 5. 怎么读（建议顺序 + 配套）

1. **先跑通书里 1–2 个 notebook**，感受 token 与上下文窗口。
2. 重点看 Embedding / 语义检索章节，为 RAG 打基础。
3. 读到“上下文学习”时，回头对照 [01](01-大模型提示工程-构建大模型应用的科学与艺术.md) 的“文本补全引擎”视角。

> **走完你将得到**：对 token、上下文、embedding、微调的基本判断力，能解释“这个提示为什么这样写”。

```mermaid
flowchart LR
    A["Transformer 架构<br/>词元 / 注意力"] --> B["语义检索<br/>Embedding / 向量搜索"]
    B --> C["微调与上下文学习"]
    C --> D["文本生成 / 分类等应用"]
```

## 6. 与本库的映射

| 书中主题 | 本库落点 | 说明 |
|---|---|---|
| Embedding 与语义检索 | [`70-外部仓库参考`](../70-外部仓库参考/README.md) | `mlabonne/llm-course`、`datawhalechina/llm-universe` 有配套练习 |
| 上下文窗口与成本 | [`30-模板与落地`](../30-模板与落地/AGENTS-java-springboot-template.md) | 可把 token 预算、截断策略写成工程约束 |
| 微调 vs 提示 | [01](01-大模型提示工程-构建大模型应用的科学与艺术.md) | 两本书分别从工程与原理角度回答“该选哪条路线” |

## 7. 边界与注意

- **定位**：偏模型原理与代码实验，不是提示工程方法论书，作为 [01](01-大模型提示工程-构建大模型应用的科学与艺术.md) / [02](02-大模型提示工程实战.md) 的底层补充。
- **时效**：架构章节稳定，notebook 的库调用可能需更新。
- **版权**：本页只记录书目信息与原创导读摘要，不复制原文、代码或配图。

## 8. 来源链接

- 书评与内容说明：<https://masterprompting.net/blog/best-books-on-prompt-engineering-and-ai-agents>
