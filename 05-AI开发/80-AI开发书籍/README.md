# 80 · AI 开发书籍精读库

> 目录：`05-AI开发/80-AI开发书籍`  
> 整理日期：2027-01-01（目录分类版；内容优化版 2026-12-31）  
> 范围：目录内 **9 个电子书文件** → 去重后 6 本书、共 62 章  
> 产出：6 篇逐章精读笔记 + 1 份章节精读模板 + 本总索引；笔记内嵌 **68 张 Mermaid 图**（62 张章节图 + 6 张全书章节地图），可直接修改源码。

> **阅读约定（先看）**
> - **核心脉络（原文要点）**：依据本地电子书对应章节的抽取摘要整理并重排，**是结构化摘要而非全文逐字转写**；公式、完整代码与案例细节请回查原书。
> - **最佳实践 / 工程落地（原书建议 + 笔记延伸）**：综合原书观点与笔记作者的工程化延伸，默认不逐条区分；对外引用请以原书为准。
> - **精读建议**：每章标题下有 `★ 重点` / `速览` 标记与原文定位（PDF 页码或 EPUB 章节锚点）；每本书开头新增「全书 5 条核心结论」。

## 1. 这个目录是什么

把本地收集的 AI 开发相关电子书，按「**一本书一篇笔记、每章独立小节**」整理成可检索、可修改的知识库：

- 每章固定结构：**原文定位 → 一句话 → 核心脉络（原文要点）→ Mermaid 图 → 最佳实践 / 工程落地（原书建议 + 笔记延伸）**；
- 每本书开头有「**全书 5 条核心结论**」，每章有 `★ 重点` / `速览` 精读建议，便于团队分享时先抓重点；
- Mermaid 图**直接以内嵌代码块保存**，不渲染成图片，方便后续改文字、改流程；
- 笔记为**原创摘要 + 工程化建议**，不复制原书大段正文；电子书原件仅本地学习使用，**不要提交 Git**。

### 1.1 目录结构

按主题分为 3 类，笔记与对应 `电子书/` 放在同一分类下；根目录只保留总索引和模板：

```text
80-AI开发书籍/
├── README.md                         # 本总索引
├── _模板-章节精读.md                 # 新增笔记模板
├── .gitignore                        # 忽略电子书原件，防止误提交
├── 提示工程与生成式AI/
│   ├── 02-大模型提示工程-构建大模型应用的科学与艺术.md
│   ├── 03-Prompt-Engineering-for-Generative-AI.md
│   └── 电子书/                       # 3 个文件（仅本地推荐，不入库）
├── AI工程与服务化/
│   ├── 01-AI工程-大模型应用开发实战.md
│   ├── 04-FastAPI构建生成式AI服务.md
│   ├── 05-gRPC与云原生应用开发.md
│   └── 电子书/                       # 5 个文件（仅本地保存，不入库）
└── AI辅助开发/
    ├── 06-Vibe-Coding-AI编程手册.md
    └── 电子书/                       # 1 个文件（仅本地保存，不入库）
```

> 分类只改变存放位置，笔记内的 01–06 全局编号、章节号与 Mermaid 图保持不变，便于跨文档引用。

## 2. 书单总览（6 本 · 62 章）

| 编号 | 分类 | 笔记 | 本地源文件（主源） | 作者 | 章节 | 核心主题 | 推荐指数 |
|---|---|---|---|---|---|---:|---|---|
| 01 | AI工程与服务化 | [AI工程：大模型应用开发实战](./AI工程与服务化/01-AI工程-大模型应用开发实战.md) | `AI工程大模型应用开发实战(完善目录).epub` | Chip Huyen | 10 | 评估驱动、提示/RAG/Agent、微调、数据、推理优化、系统架构 | ★★★★★ |
| 02 | 提示工程与生成式AI | [大模型提示工程：构建大模型应用的科学与艺术](./提示工程与生成式AI/02-大模型提示工程-构建大模型应用的科学与艺术.md) | `大模型提示工程 构建大模型应用的科学与艺术 [转换版].pdf` | John Berryman、Albert Ziegler | 11 | 文本补全本质、提示词内容与工程化组装、输出控制、智能体、工作流、评估 | ★★★★★ |
| 03 | 提示工程与生成式AI | [Prompt Engineering for Generative AI](./提示工程与生成式AI/03-Prompt-Engineering-for-Generative-AI.md) | `Prompt Engineering for Generative AI (James Phoenix, Michael Taylor).pdf` | James Phoenix、Michael Taylor | 10 | 五大提示原则、ChatGPT 文本技巧、LangChain、RAG、Agent、图像生成 | ★★★★☆ |
| 04 | AI工程与服务化 | [FastAPI 构建生成式 AI 服务](./AI工程与服务化/04-FastAPI构建生成式AI服务.md) | `Building Generative AI Services with FastAPI.epub` | Alireza Parandeh | 12 | 模型接入、类型安全、并发、SSE/WebSocket、数据库、认证、护栏、测试、部署 | ★★★★☆ |
| 05 | AI工程与服务化 | [gRPC 与云原生应用开发](./AI工程与服务化/05-gRPC与云原生应用开发.md) | `gRPC与云原生应用开发：以Go和Java为例（图灵图书）.pdf` | Kasun Indrasiri、Danesh Kuruppu | 8 | gRPC 通信模式、底层原理、安全、生产运行、生态（Go/Java 示例） | ★★★★☆ |
| 06 | AI辅助开发 | [Vibe Coding：AI 编程完全手册](./AI辅助开发/06-Vibe-Coding-AI编程手册.md) | `Vibe Coding AI 编程完全手册 (谭星星 著).pdf` | 谭星星 | 11 | 三大驱动模型、从 0 到 1 流程、提示词、非技术参与、风险、工程化、人机协作 | ★★★☆☆ |

> 说明：未标注出版社、出版年份与 ISBN——电子书文件未提供可靠书目信息，不做编造；表格中的「推荐指数」为基于内容体系完整度与对本团队的适用度的主观分级。

### 2.1 为什么 9 个文件只有 6 本书（去重口径）

| 实际书籍 | 目录中的文件 | 重复原因 |
|---|---|---|
| 01 AI 工程 | `AI工程大模型应用开发实战(完善目录).epub`（主源）、`AI工程大模型应用开发实战.pdf`、`AI Engineering (Chip Huyen).epub` | 同一本 *AI Engineering* 的中文 EPUB/PDF 与英文 EPUB 副本（共 3 份） |
| 02 大模型提示工程 | `大模型提示工程 构建大模型应用的科学与艺术 [转换版].pdf`（主源）、`Prompt Engineering for LLMs (John Berryman, Albert Ziegler).epub` | 同一本 *Prompt Engineering for LLMs* 的中文译本与英文原版 |
| 03 Prompt Engineering for Generative AI | `... (James Phoenix, Michael Taylor).pdf` | 唯一 |
| 04 FastAPI 生成式 AI 服务 | `Building Generative AI Services with FastAPI.epub` | 唯一 |
| 05 gRPC 与云原生应用开发 | `gRPC与云原生应用开发...pdf` | 唯一 |
| 06 Vibe Coding | `Vibe Coding AI 编程完全手册 (谭星星 著).pdf` | 唯一 |

## 3. 阅读路径

```mermaid
flowchart LR
    START["想解决什么问题？"] --> Q1{"要建立 AI 工程全局观？"}
    Q1 -- "是" --> B1["01 AI 工程<br/>先读 1 · 3 · 4 · 10 章"]
    Q1 -- "否" --> Q2{"主要写提示词/做 LLM 应用？"}
    Q2 -- "是" --> B2["02 提示工程<br/>原理 + 工程化组装 + 评估"]
    B2 --> B3["03 Prompt Engineering for GenAI<br/>技巧 + LangChain + 图像"]
    Q2 -- "否" --> Q3{"要把 AI 服务做成后端？"}
    Q3 -- "是" --> B4["04 FastAPI 生成式 AI 服务<br/>并发 · 流式 · 鉴权 · 部署"]
    Q3 -- "否" --> Q4{"关注服务间通信/云原生？"}
    Q4 -- "是" --> B5["05 gRPC 与云原生<br/>通信模式 · 安全 · 生产"]
    Q4 -- "否" --> B6["06 Vibe Coding<br/>AI 辅助开发流程与心法"]
```

### 3.1 三条推荐路线

1. **提示工程与 LLM 应用路线（最快上手）**：`02`（原理与组装）→ `03`（技巧与 LangChain）→ `01` 第 5–7、10 章（评估、RAG/Agent、微调、架构）。
2. **AI 服务后端工程路线（适合 Java/后端）**：`01`（评估与架构）→ `04`（FastAPI 服务化全套：并发/流式/DB/鉴权/护栏/测试/部署）→ `05`（gRPC 与服务通信）→ 需要图形界面生成时读 `03` 第 7–9 章。
3. **团队 AI 辅助研发路线**：`06`（Vibe Coding 流程与协作）→ `02` 第 5–7 章（提示词工程化）→ `01` 第 10 章（反馈与架构），配合 `05-AI开发/50-团队AI实践-20261224` 与 `44-PromptEngineering书单` 一起看。

## 4. 章节速查（62 章）

### 01 · AI 工程：大模型应用开发实战（10 章）
1 基于基础模型构建 AI 应用入门 · 2 理解基础模型 · 3 评估方法论 · 4 评估 AI 系统 · 5 提示工程 · 6 RAG 与智能体 · 7 微调 · 8 数据集工程 · 9 推理优化 · 10 AI 工程架构与用户反馈

### 02 · 大模型提示工程：构建大模型应用的科学与艺术（11 章）
1 提示工程导论 · 2 理解大语言模型 · 3 从文本补全模型到对话模型 · 4 大语言模型应用设计 · 5 提示词内容设计 · 6 提示词工程化组装 · 7 驾驭大语言模型 · 8 对话智能体 · 9 大语言模型应用工作流 · 10 大语言模型应用评估 · 11 展望大语言模型的未来

### 03 · Prompt Engineering for Generative AI（10 章）
1 The Five Principles of Prompting · 2 Introduction to LLMs for Text Generation · 3 Standard Practices for Text Generation with ChatGPT · 4 Advanced Techniques for Text Generation with LangChain · 5 Vector Databases with FAISS and Pinecone · 6 Autonomous Agents with Memory and Tools · 7 Introduction to Diffusion Models for Image Generation · 8 Standard Practices for Image Generation with Midjourney · 9 Advanced Techniques for Image Generation with Stable Diffusion · 10 Building AI-Powered Applications

### 04 · FastAPI 构建生成式 AI 服务（12 章）
1 Introduction · 2 Getting Started with FastAPI · 3 AI Integration and Model Serving · 4 Implementing Type-Safe AI Services · 5 Achieving Concurrency in AI Workloads · 6 Real-Time Communication with Generative Models · 7 Integrating Databases into AI Services · 8 Authentication and Authorization · 9 Securing AI Services · 10 Optimizing AI Services · 11 Testing AI Services · 12 Deployment of AI Services

### 05 · gRPC 与云原生应用开发（8 章）
1 gRPC 入门 · 2 开始使用 gRPC · 3 gRPC 的通信模式 · 4 gRPC 的底层原理 · 5 gRPC：超越基础知识 · 6 安全的 gRPC · 7 在生产环境中运行 gRPC · 8 gRPC 的生态系统

### 06 · Vibe Coding：AI 编程完全手册（11 章）
1 核心方法论 · 2 实战流程：从 0 到 1 · 3 三大驱动模型深度实践 · 4 提示词工程：与 AI 对话的艺术 · 5 非技术人员参与指南 · 6 成功心法与风险规避 · 7 完整项目演练：构建 AI 聊天机器人 · 8 驱动模式扩展 · 9 从原型到工程：AI 驱动的软件全生命周期 · 10 人机协同新范式 · 11 未来已来

## 5. 六本书怎么配合看（概念对照）

```mermaid
flowchart TB
    subgraph PRINCIPLE["模型与提示原理"]
        B1["01 AI 工程<br/>基础模型 · 评估 · RAG/Agent"]
        B2["02 大模型提示工程<br/>补全本质 · 提示组装 · 评估"]
    end
    subgraph PRACTICE["提示与应用实战"]
        B3["03 Prompt Engineering for GenAI<br/>LangChain · 图像生成"]
        B6["06 Vibe Coding<br/>AI 辅助开发流程"]
    end
    subgraph SERVICE["服务化与基础设施"]
        B4["04 FastAPI 生成式 AI 服务<br/>并发 · 流式 · 鉴权 · 部署"]
        B5["05 gRPC 与云原生<br/>通信 · 安全 · 生产运行"]
    end
    PRINCIPLE --> PRACTICE --> SERVICE
    B1 -. "评估/架构贯穿" .-> SERVICE
```

| 主题 | 看哪本 | 互补关系 |
|---|---|---|
| 基础模型如何工作、如何评估 | 01 第 2–4 章；02 第 2–3、10 章 | 01 偏系统与指标；02 偏词元/补全/提示设计心智 |
| 提示词工程 | 02 第 5–7 章（最系统）；03 第 1、3 章（技巧多）；01 第 5 章（含防御） | 先 02 建框架，再 03 收技巧，用 01 第 5 章补安全 |
| RAG 与 Agent | 01 第 6 章（体系最完整）；03 第 5–6 章（LangChain 代码）；02 第 8–9 章（Agent 与工作流边界） | 01 讲架构与故障模式；03 给实现；02 讲工作流何时优于 Agent |
| 微调与数据 | 01 第 7–8 章 | 同书配套：先决策是否微调，再讲数据工程 |
| 服务化与部署 | 04 全书（FastAPI 全链路）；05 全书（gRPC 与云原生） | 04 面向 Python AI API 服务；05 面向跨语言高性能服务通信（书内示例含 Java/Go） |
| AI 辅助研发与人机协作 | 06 全书；01 第 10 章 | 06 偏个体/团队流程与心理；01 偏产品架构与用户反馈飞轮 |
| 图像生成 | 03 第 7–9 章 | Midjourney 提示方法 + Stable Diffusion 可控生成 |

## 6. 维护指南（新增书籍 / 修改笔记）

1. 复制 [`_模板-章节精读.md`](./_模板-章节精读.md) 为 `NN-书名短名.md`（编号延续 `07、08…`），放进对应分类目录（`提示工程与生成式AI/`、`AI工程与服务化/`、`AI辅助开发/`）；电子书原件放进该分类下的 `电子书/`。
2. 先抽取电子书目录与章节文本；按章写「原文定位 → 一句话 → 核心脉络（原文要点）→ Mermaid → 最佳实践 / 工程落地（原书建议 + 笔记延伸）」。
3. 每章标题下补原文定位（PDF 页码 / EPUB 锚点）与 `★ 重点` / `速览` 标记；每本书开头写「全书 5 条核心结论」。
4. Mermaid 图直接写 ```` ```mermaid ```` 代码块，**不要**渲染成 PNG 替换（用户偏好可修改的源码）。
5. 更新本 README 的「书单总览」「章节速查」「阅读路径」三处，并确保链接带分类目录前缀。
6. 提交前校验：每章有定位行、小节标题与 Mermaid 块、相对链接可打开；**只提交 `.md` 与 `.gitignore`，不提交 `.pdf/.epub`**（`.gitignore` 已忽略各级 `电子书/`、`*.pdf`、`*.epub`）。

### 6.1 质量口径与优化记录（2026-12-31）

- **底稿边界**：六篇笔记基于电子书章节抽取摘要（非全文逐字转写）整理，已明确写入各文件「阅读约定」；重点章节的公式/完整代码/案例细节仍需回查原书。
- **归因边界**：`核心脉络` 以原书要点为主；`最佳实践 / 工程落地` 综合原书建议与笔记作者延伸，默认不逐条标注，引用时请以原书为准。
- **可追溯性**：62 章均已补充原文定位（PDF 页码或 EPUB 章节锚点）与精读建议。
- **重点导航**：每本书新增「全书 5 条核心结论」，各章标注 `★ 重点` / `速览`。
- **Mermaid 校验**：68 张图已用 Mermaid CLI 12.2.0 + Edge 逐张渲染验证，68/68 通过（仅校验语法与可渲染性，不代表图表叙事最优）。
- **待办**：重点章节（01 第 3–9 章、02 第 5–10 章、04 第 5–11 章）如需「全文级精读」，应再做一轮原文对照补全公式、完整代码与案例。

### 6.2 版权与保密口径（遵守仓库 AGENTS.md）

- 电子书原件（含 z-library 来源标注的文件）属于第三方版权内容：**仅本地学习，不 `git add`、不传播**；
- 本目录的 `*.md` 笔记是原创摘要与工程化建议，未整段复制原文、未搬运原文配图；
- 已在本目录新增 `.gitignore`，忽略各级 `电子书/`、`*.pdf`、`*.epub`；未修改 Git 全局配置，也未执行任何 Git 提交。
