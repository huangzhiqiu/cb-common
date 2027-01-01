# 03 · 《Prompt Engineering for Generative AI》

> 作者：James Phoenix、Michael Taylor
> 本地文件：`Prompt Engineering for Generative AI (James Phoenix, Michael Taylor).pdf`（598 页）
> 范围：第 1–10 章（共 10 章，逐章独立整理）
> 整理日期：2026-12-31　|　口径：基于电子书章节的原创摘要 + 工程化建议，不复制原文；页码为本地 PDF 页码
> 定位：前半本（1–4、10 章）讲**文本生成与 LangChain 工程化**，中间（5–6 章）讲**RAG 与 Agent**，后半本（7–9 章）讲**扩散模型图像生成（Midjourney / Stable Diffusion）**。相比 02 号书更偏「实用技巧 + 框架实战」。

> **阅读约定（先看）**
> - **核心脉络（原文要点）**：依据本地电子书对应章节的抽取摘要整理并重排，**是结构化摘要而非逐字原文**；公式、完整代码与案例细节请回查原书。
> - **最佳实践 / 工程落地（原书建议 + 笔记延伸）**：综合原书观点与笔记作者的工程化延伸，默认不逐条区分；对外引用请以原书为准。
> - **精读建议**：`★ 重点` = 建议精读；`速览` = 先掌握结论，需要时再回查原文。每章标题下附本地 PDF 页码或 EPUB 章节锚点。

## 1. 一句话定位

用 **五大提示原则（给方向、定格式、给示例、评质量、分任务）** 贯穿文本生成、LangChain 应用、RAG、Agent 与图像生成，最终落到一个端到端「AI 博客写作应用」的完整工作流。

- **适合**：想快速掌握「能落地的 Prompt 技巧 + LangChain 代码模式 + 图像生成」的工程师与 AI 应用开发者。
- **对 Java 开发者的价值**：LangChain 的链式编排、输出解析、RAG、Memory 都能在 Spring AI / LangChain4j 中找到对应概念；图像部分可只取「修饰词/负面词/权重/一致性」等提示方法论。

## 2. 章节地图

```mermaid
flowchart LR
    C1["第1章 五大提示原则"] --> C2["第2章 文本生成 LLM 基础"]
    C2 --> C3["第3章 ChatGPT 标准文本技巧"]
    C3 --> C4["第4章 LangChain 进阶编排"]
    C4 --> C5["第5章 向量库与 RAG"]
    C5 --> C6["第6章 有记忆与工具的 Agent"]
    C6 --> C7["第7章 扩散模型与图像模型概览"]
    C7 --> C8["第8章 Midjourney 标准实践"]
    C8 --> C9["第9章 Stable Diffusion 进阶"]
    C9 --> C10["第10章 端到端 AI 应用：博客写作"]
```

## 3. 怎么读

1. **必读第 1、3、4 章**：先拿到可复用的提示原则与 LangChain 编排方法；只做文本应用可跳过 7–9 章。
2. **要做知识库问答读第 5、6 章**：RAG 与 Agent 的基础实现。
3. **要学图像生成读第 7–9 章**：先理解扩散模型差异，再学 Midjourney 提示词与 Stable Diffusion 可控生成。
4. **第 10 章**是总复习：把前九章能力组合成一个真实应用。

## 4. 全书 5 条核心结论

1. 五大提示原则：给方向、定格式、给示例、评质量、分任务——适用于从文本到图像几乎全部生成任务。
2. 复杂文本应用靠编排：LangChain 的模板、LCEL、输出解析、少样本模板与文档链（Stuff/Refine/Map-Reduce/Map-Rerank）。
3. RAG 用嵌入与向量库补上下文；智能体用工具、记忆与规划扩展行动边界；两者都有不可靠性，需要防御与评估。
4. 图像提示可以模块化：格式/媒介、艺术风格、质量增强词、负面词、权重、参考图与局部重绘。
5. 端到端 AI 应用是多步骤流水线：调研 → 访谈 → 大纲 → 正文 → 风格 → 标题 → 配图，每一步都可单独验证与迭代。

---

## 第 1 章　The Five Principles of Prompting（五大提示原则）

> 原文定位：Chapter 1 · p.17–69　|　精读建议：★ 重点

> **一句话**：提示工程不是「求模型给好答案」，而是用五个原则迭代出**稳定可复现**的好提示：给方向 → 定格式 → 给示例 → 评质量 → 分任务。

**核心脉络（原文要点）**

- **定义**：提示工程是发现「能可靠产出有用/期望结果」的提示词的过程；提示词是给模型的指令（文本 LLM 或扩散模型等）。
- **五大原则**：
  1. **Give Direction（给方向）**：明确目标、受众、语气、约束、要做/不要做什么；模糊提示只能得到「互联网平均值」。
  2. **Specify Format（指定格式）**：模型是万能转换器，可输出 JSON/YAML/CSV/Markdown/Mermaid/表格等；格式越明确越易被程序解析。
  3. **Provide Examples（给示例）**：少样本示例比抽象描述更能锚定风格与结构；示例质量决定输出分布。
  4. **Evaluate Quality（评估质量）**：从「盲试（blind prompting）」转为有反馈的评估闭环：定义标准、批量对比、打分、迭代。
  5. **Divide Labor（拆分任务）**：不要在单次调用里塞太多要求；长而复杂的提示会降低质量，拆成多步/多角色/多调用。
- **贯穿示例**：产品命名提示从朴素版逐条应用五个原则优化（明确方向 → 指定列表/格式 → 给好名字示例 → 评估多样性/相关性 → 拆分生成、筛选、评分任务）。

```mermaid
flowchart LR
    P["初始提示"] --> D["① Give Direction<br/>目标 · 受众 · 约束"]
    D --> F["② Specify Format<br/>JSON / 列表 / 结构化"]
    F --> E["③ Provide Examples<br/>少样本锚定风格"]
    E --> Q["④ Evaluate Quality<br/>标准 · 样本集 · 评分"]
    Q --> L["⑤ Divide Labor<br/>拆成多步/多调用"]
    L -. "评估反馈迭代" .-> D
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 写任何提示先过五问：方向清楚吗？格式能直接解析吗？有示例吗？怎么判断好？能不能拆成两步？
- 建立小型评估集与评分标准（相关性、风格、格式合规、长度），每次改提示都回归对比。
- 用「工作流」思维而非「超级提示」：把复杂需求拆给不同调用/角色，并在中间步骤做验证。

---

## 第 2 章　Introduction to Large Language Models for Text Generation

> 原文定位：Chapter 2 · p.69–88　|　精读建议：速览

> **一句话**：LLM 的本质是对 token 向量做 Transformer 注意力运算、再按概率逐 token 采样生成文本；选型要理解各家模型、开闭源、量化与 LoRA 的取舍。

**核心脉络（原文要点）**

- **文本生成模型**：能从海量数据学习、生成接近人类水平的文本，已泛化到写作、编程、实时交互等场景。
- **向量表示**：文本先分 token，再编码为数值向量；向量承载语义相似度，是嵌入与检索的基础。
- **Transformer 架构**：注意力机制建模上下文关系，比 RNN 更能并行处理长距离依赖。
- **概率式生成**：每一步根据上下文预测下一个 token 的概率分布并采样，因此输出有随机性（温度/top-p 等影响）——也是提示词能影响输出的原因。
- **演进与模型家族**：早期词向量/RNN 到 Transformer；GPT-3.5-turbo / ChatGPT；GPT-4；Google Gemini；Meta Llama 与开源模型；Mistral；Anthropic Claude；GPT-4V 多模态。
- **效率技术**：**量化（Quantization）** 降低显存/成本，**LoRA** 低成本适配；开源模型本地部署与微调。
- **模型对比**：从能力、上下文长度、成本、延迟、隐私、多模态、是否可微调等维度做选择（模型迭代快，书中对比仅代表成书时点）。

```mermaid
flowchart LR
    T["文本输入"] --> TK["Tokenizer<br/>切分为 token"]
    TK --> E["Embedding 向量表示"]
    E --> A["Transformer 注意力层<br/>建模上下文关系"]
    A --> P["输出 token 概率分布"]
    P --> S["采样解码<br/>温度 / top-p"]
    S --> O["生成文本"]
    O -. "逐 token 追加" .-> TK
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 选型前明确三件事：任务难度、数据合规（能否出域/需本地部署）、延迟与成本预算。
- 理解「概率生成」意味着同一提示多次输出不同：生产应用要配评测与约束，而不是追求提示一次完美。
- 开源模型先看量化版本与 LoRA 生态；自托管要评估 GPU 与运维成本，不要只看模型 License。

---

## 第 3 章　Standard Practices for Text Generation with ChatGPT

> 原文定位：Chapter 3 · p.88–193　|　精读建议：★ 重点

> **一句话**：掌握一组可复用的文本生成套路：列表与层级列表、结构化输出（JSON/YAML）、文本特征解耦、摘要与分块、情感分析、由少到多、角色提示、减少幻觉与分类投票。

**核心脉络（原文要点）**

- **列表生成**：普通列表、层级列表（文章大纲/目录）；让模型去重、精炼、重排；复杂结构尽量要 JSON/YAML 而非用正则硬切。
- **结构化输出**：
  - 生成 JSON；生成/过滤 YAML payload；处理非法/空 payload 的兜底；
  - 其他格式：CSV 模拟数据、Mermaid 图、表格、Markdown 等；
  - 生成后要有 Schema 校验、解析失败重试与兜底。
- **文本风格与转换**：
  - **Explain Like I'm Five**（用小学生能懂的话解释）；
  - 万能翻译（跨自然语言、跨数据结构、自然语言 ↔ 代码）；
  - **Ask for Context**：要求模型先补足背景/假设再回答；
  - **Text Style Unbundling**：让 LLM 识别文本特征 → 用特征生成新内容 → 提取指定特征（可迁移写作风格）。
- **摘要与上下文限制**：上下文窗口有限；长文本要**分块（chunking）**：句子检测（spaCy）、简单分块算法、**滑动窗口**、现成分块库、用 **tiktoken** 编码估算 token 用量；分块要保留语义完整与重叠。
- **情感分析与局限**：提示技巧可提升效果；但存在反讽、领域语境、标注偏差等限制。
- **Least to Most**：先让模型规划架构/步骤，再逐个实现函数并加测试；适合编程任务，挑战是步骤间依赖与错误累积。
- **Role Prompting**：给模型设定角色与专长；提升领域表达，但并不能保证事实正确，需配合知识/工具。
- **减少幻觉的战术**：
  - **提供参考文献/上下文**（with Reference）；
  - 给模型「思考时间」；
  - **内心独白（Inner Monologue）**：先列出思考再给答案；
  - **Self-Eval**：让模型自评并修订输出。
- **分类任务**：提示做分类器；**多数投票（majority vote）** 提升稳定性；按标准（criteria）评估。
- **Meta Prompting**：让模型写/优化提示词（元提示）。

```mermaid
flowchart TB
    IN["输入文本/任务"] --> KIND{"任务类型"}
    KIND -- "列表/结构" --> FMT["列表 · 层级 · JSON/YAML/CSV"]
    KIND -- "长文本" --> CH["分块 + 滑动窗口<br/>tiktoken 估算"]
    KIND -- "风格迁移" --> ST["特征解耦：识别 → 用特征生成 → 提取"]
    KIND -- "复杂推理/编码" --> LTM["Least to Most<br/>先规划后实现 + 测试"]
    KIND -- "分类/判断" --> CL["分类提示 + 多数投票 + 标准评估"]
    KIND -- "防幻觉" --> HF["给参考 + 思考时间 + 内心独白 + 自评"]
    FMT --> V["Schema 校验 + 兜底"]
    CH --> SUM["摘要 / 问答"]
    ST --> OUT["可控风格输出"]
    LTM --> OUT
    CL --> OUT
    HF --> OUT
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 结构化输出三件套：明确 Schema + 少样本示例 + 解析失败重试；不要让正则去猜模型自由文本。
- 长文档处理先算 token：分块要有重叠（sliding window），并记录来源位置以便引用。
- 减少幻觉不要只靠「请勿编造」：给可信上下文、要求引用原文、不确定时明确说不知道，并加自评/校验。
- 分类/敏感判断用多次采样多数投票，或让模型按评分细则输出分数与理由。

---

## 第 4 章　Advanced Techniques for Text Generation with LangChain

> 原文定位：Chapter 4 · p.193–283　|　精读建议：★ 重点

> **一句话**：LangChain 把模型调用、提示模板、输出解析、工具与检索串成可复用流水线；核心是 LCEL 管道、少样本模板、文本切分与文档链（stuff/refine/map-reduce/map-rerank）。

**核心脉络（原文要点）**

- **LangChain 基础**：Python/TypeScript 包；环境安装；**Chat Models**（消息角色：system/user/assistant）；**流式输出**；一次生成多个候选（n）；**Prompt Templates** 消除硬编码字符串；**LCEL** 用 `|` 管道组合 runnable；模板 + 聊天模型 + **Output Parser**（Pydantic/JSON 解析）。
- **评估与函数调用**：LangChain Evals；OpenAI Function Calling 与并行调用；LangChain 中集成 function calling；用其做结构化数据提取与查询规划（query planning）。
- **少样本模板**：固定长度示例、格式化示例、按长度选择示例；少样本的局限（占 token、示例偏差、动态选择）。
- **提示的保存与加载**：把提示模板序列化到仓库/配置中做版本管理。
- **数据连接**：Document Loaders 加载文件/网页；Text Splitters 按长度/Token 切分、递归字符切分（recursive character splitting）。
- **任务分解与链**：
  - Prompt Chaining / Sequential Chain；`itemgetter` 与字典键提取；LCEL 结构化链；
  - **Document Chains 四策略**：
    - **Stuff**：全部塞进一个提示（简单，但受上下文限制）；
    - **Refine**：逐块迭代精炼答案（质量好但串行慢）；
    - **Map Reduce**：各块并行摘要再合并（吞吐好，细节可能丢失）；
    - **Map Re-rank**：各块打分选最相关再汇总（适合问答/检索）。

```mermaid
flowchart LR
    subgraph LCEL["LCEL 链"]
        P["PromptTemplate"] --> M["ChatModel"]
        M --> O["OutputParser / Pydantic"]
    end
    DOC["Document Loaders"] --> SP["Text Splitters"]
    SP --> CH{"Document Chain 选择"}
    CH -- "短文档" --> ST["Stuff<br/>一次全塞入"]
    CH -- "长文高质量摘要" --> RF["Refine<br/>逐块迭代"]
    CH -- "大批量摘要" --> MR["Map-Reduce<br/>并行后合并"]
    CH -- "问答/检索" --> RR["Map-Rerank<br/>打分再汇总"]
    ST --> LCEL
    RF --> LCEL
    MR --> LCEL
    RR --> LCEL
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 生产中所有 Prompt 都用模板管理并做版本化；把输出解析失败当作一等异常处理。
- 长文摘要/问答按成本和质量选链：吞吐优先 Map-Reduce，质量优先 Refine，检索问答用 Map-Rerank（现代做法可再叠加向量检索）。
- 流式输出用于交互体验；批量/后台任务用非流式并记录 token 成本。
- Java 对照：LCEL ≈ Spring Integration 管道/函数式 `Function` 组合；OutputParser ≈ `ObjectMapper` + 校验；DocumentChain ≈ 批处理分片策略。

---

## 第 5 章　Vector Databases with FAISS and Pinecone

> 原文定位：Chapter 5 · p.283–334　|　精读建议：★ 重点

> **一句话**：RAG 通过「检索相关资料 → 塞进上下文 → 让模型基于证据回答」降低幻觉；核心组件是嵌入、分块、向量库（FAISS 本地 / Pinecone 托管）与元数据过滤。

**核心脉络（原文要点）**

- **RAG（检索增强生成）**：按相似度检索最相关文档，插入 Prompt 作为上下文，让模型参考未训练过的私有/新数据；减少幻觉、提高准确性。
- **Embeddings**：用预训练模型把文本转为向量，语义相近的文本向量距离更近；向量库按相似度检索。
- **文档加载与处理**：PDF/网页/手册等 → 文本提取 → 分块（沿用第 4 章切分策略）。
- **FAISS 内存检索**：本地/内存向量索引，适合原型与小规模；需自己管理持久化与扩容。
- **LangChain RAG**：LangChain 覆盖加载、切分、嵌入、向量存储、检索器、问答链；LlamaIndex 等专注 RAG 的框架可对比。
- **Pinecone 等托管向量库**：Chroma、Weaviate、Pinecone 等；托管方案省运维、支持规模扩展。
- **Self-Querying（自查询检索）**：让 LLM 把用户问题解析为「语义查询 + 元数据过滤条件」（如日期、类别），提高检索精度。
- **其他检索机制**：关键词/BM25、元数据过滤、混合检索、重排等（书中作为向量检索之外的替代/补充）。

```mermaid
flowchart LR
    subgraph ING["离线索引"]
        D["文档 PDF/网页"] --> S["切分 Chunk"]
        S --> E["Embedding 模型"]
        E --> V[("向量库<br/>FAISS / Pinecone")]
        S --> META["元数据<br/>来源 · 时间 · 分类"]
        META --> V
    end
    subgraph Q["在线问答"]
        QRY["用户问题"] --> QE["Embed + 可选 Self-Query"]
        QE --> RET["相似度检索 Top-K"]
        V --> RET
        RET --> CTX["拼装上下文 + 引用"]
        CTX --> LLM["LLM 生成回答"]
        LLM --> ANS["回答 + 来源引用"]
    end
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- RAG 质量取决于「切分 + 嵌入 + 检索 + 上下文拼装」每一步：分块保留标题/路径元数据；检索结果带来源方便引用与排障。
- 用 Self-Querying/元数据过滤解决「时间范围、类别、权限」类问题；权限过滤必须在检索层做，不能靠提示词。
- 小规模原型用 FAISS/in-memory，生产按数据量、多租户隔离、运维成本选托管向量库。
- 建立检索评测集：命中率/召回率、答案忠实度、引用正确率；不要只凭体感调 Top-K。

---

## 第 6 章　Autonomous Agents with Memory and Tools

> 原文定位：Chapter 6 · p.334–399　|　精读建议：★ 重点

> **一句话**：Agent = LLM 推理 + 工具调用 + 记忆 + 编排循环；从 CoT 到 ReAct、OpenAI Functions、Plan-and-Execute、Tree of Thoughts，能力越强越需要控制不可靠性。

**核心脉络（原文要点）**

- **Chain-of-Thought（CoT）**：引导模型分步推理；是 Agent 的推理基础。
- **Agent 组成**：输入、目标/奖励函数、可用动作（工具）、环境反馈；在循环中观察 → 思考 → 行动。
- **ReAct（Reason + Act）**：交替进行推理与行动，调用工具并把结果带回下一轮；书中有从零 Python 实现帮助理解。
- **使用工具**：LLM 只输出文本，通过工具访问数据库、读写文件、搜索、调用 API 等。
- **OpenAI Functions / Function Calling**：以 JSON Schema 声明函数，模型选择调用哪个及参数；比 ReAct 更确定、适合单步明确动作；**对比**：简单/确定性动作优先 Functions，多步顺序执行、需要灵活推理与外部观察用 ReAct。LangChain 支持工具调用与自定义 Agent（LCEL）。
- **Agent Toolkits**：内置工具集与自定义标准 Agent。
- **记忆（Memory）**：
  - 长期记忆（跨会话持久化，如向量库/数据库）vs 短期记忆（当前对话上下文）；
  - QA 对话 Agent 中的短期记忆；LangChain 状态保存与查询；
  - 记忆类型：`ConversationBufferMemory`、`ConversationBufferWindowMemory`、`ConversationSummaryMemory`、`ConversationSummaryBufferMemory`、`ConversationTokenBufferMemory`（按完整度、窗口、摘要、token 预算取舍）。
- **高级 Agent 框架**：Plan-and-Execute（先规划再执行）；Tree of Thoughts（多路径探索评估）；Callbacks（全局构造器回调、请求级回调、verbose 日志）；Token 计数。
- **风险**：Agent 不可靠、可能循环/越权/成本失控，需限制工具权限、步数上限、人工审批与监控。

```mermaid
flowchart TB
    G["目标/用户请求"] --> P["Plan 规划<br/>可选 Plan-and-Execute / ToT"]
    P --> R["Reason 推理<br/>CoT"]
    R --> D{"选择动作"}
    D -- "调用工具" --> T["Tool / Function / Bing/DB"]
    T --> O["观察结果"]
    O --> M["记忆更新<br/>Buffer / Window / Summary / Token"]
    M --> R
    D -- "可回答" --> A["最终答案"]
    R -. "Token 计数 & 回调监控" .-> OBS["Callbacks / 日志"]
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 从简单的 Function Calling/单工具开始，不要一上来做自治多 Agent；每个工具都做参数校验、超时、权限最小化。
- 加「最大循环步数、最大 token/花费预算、重复动作检测」防死循环；高风险动作（写库、付款、发消息）必须人工确认。
- Memory 选型：短对话用 Buffer/Window；长对话用 Summary/SummaryBuffer；多轮问答注意摘要丢信息，长期事实放数据库/向量检索。
- Java 对照：Agent 循环 ≈ 状态机/工作流引擎；Function Calling ≈ 工具路由；Memory ≈ 会话上下文存储 + 摘要压缩。

---

## 第 7 章　Introduction to Diffusion Models for Image Generation

> 原文定位：Chapter 7 · p.399–415　|　精读建议：速览

> **一句话**：扩散模型从随机噪声逐步去噪生成图像；DALL·E、Midjourney、Stable Diffusion、Gemini 各有取舍，文本生成之外还有文生视频等延伸。

**核心脉络（原文要点）**

- **扩散模型原理**：2015 年提出；前向过程给图像加噪，训练模型学习反向去噪；生成时从随机噪声出发逐步去噪得到图像；DALL·E 2（2022）标志质量跃升。
- **主流模型定位**：
  - **OpenAI DALL·E**：2021 发布 DALL·E，后续 DALL·E 2/3 与 GPT 集成，提示理解与文字渲染见长。
  - **Midjourney**：审美与艺术风格表现强，Discord/Web 使用，提示词高度风格化。
  - **Stable Diffusion**：开源、可本地跑、可用 ControlNet/LoRA/DreamBooth 深度定制，社区生态大。
  - **Google Gemini / Imagen / Ideogram**：Imagen 未公开发布；Gemini 多模态；Ideogram 以文字渲染为特色。
- **Text to Video**：文生视频、图生视频、视频生视频延伸，Stable Diffusion 社区推动。
- **模型对比**：按任务选择——写实/艺术/文字排版/可控性/成本/是否可本地部署。

```mermaid
flowchart LR
    N["随机噪声图<br/>或文本条件"] --> D["扩散模型 U-Net / Transformer<br/>文字/图像条件注入"]
    D --> DN["逐步去噪<br/>多步迭代"]
    DN --> IMG["生成图像"]
    TXT["文本提示 + 风格/质量修饰"] --> D
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 先明确图像目标（写实摄影 / 插画 / 海报文字 / 可控编辑）再选工具：要本地可控选 Stable Diffusion，要快速出图选 Midjourney 等。
- 扩散模型同样吃提示工程：清晰主体 + 风格 + 构图 + 质量修饰 + 负面词；多次采样择优。
- 商用前确认素材版权、平台条款与生成物许可；涉及真实品牌/人物要合规。

---

## 第 8 章　Standard Practices for Image Generation with Midjourney

> 原文定位：Chapter 8 · p.415–461　|　精读建议：速览

> **一句话**：Midjourney 提示词可拆成可复用的「乐高块」：格式/媒介、艺术风格、质量增强、负面词、权重、参考图与局部编辑；先反向拆解好图，再组装与改写。

**核心脉络（原文要点）**

- **Format Modifiers**：指定图像格式/媒介——摄影、油画、水彩、素描、3D 渲染、像素画等。
- **Art Style Modifiers**：风格、艺术家、艺术运动、电影/摄影镜头语言等；可复用大师风格提升氛围。
- **Reverse Engineering Prompts（反向拆解）**：拿一张喜欢的图，让 AI 或人分析其风格/构图/光线，还原成可复用提示词。
- **Quality Boosters（质量增强词）**：高细节、8K、电影级光照、获奖摄影等审美相关词汇。
- **Negative Prompts（负面词）**：排除不想要的概念；Midjourney 常用 `--no` 参数（原书示例基于 v5，具体参数请以当前版本官方文档为准）。
- **Weighted Terms（权重）**：给关键词加权/降权，控制画面元素比例（Midjourney 使用 `::` 权重语法；同样注意版本差异）。
- **Prompting with an Image**：图像提示/参考图（图生图、风格参考、角色参考）。
- **Inpainting / Outpainting**：局部重绘（改细节）与扩图（向外扩展画面）。
- **Consistent Characters（角色一致性）**：用参考图、角色描述与一致提示模板，保持跨图同一角色。
- **Prompt Rewriting**：对同一需求重写提示词以探索更多变体。
- **Meme Unbundling / Meme Mapping**：拆解梗图/模板的结构并映射到新主题。
- **Prompt Analysis**：分析提示词结构、效果归因、沉淀模板。

```mermaid
flowchart TB
    IDEA["画面想法/参考图"] --> B["提示词乐高块"]
    B --> B1["主体与场景"]
    B --> B2["格式/媒介 + 艺术风格"]
    B --> B3["质量增强词"]
    B --> B4["负面词 --no"]
    B --> B5["权重 :: / 参数"]
    B1 --> P["组合提示词"]
    B2 --> P
    B3 --> P
    B4 --> P
    B5 --> P
    P --> G["生成多版"]
    G --> R{"满意？"}
    R -- "局部问题" --> IN["Inpaint / Outpaint / 变体"]
    R -- "否" --> AN["反向拆解 + 重写提示"]
    AN --> P
    IN --> R
    R -- "是" --> SAVE["记录提示词模板"]
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 建立个人「风格词库」与负面词清单；把验证过的提示词按主题归档，记录参数与种子。
- 先出小图/多版探索构图，再放大与局部重绘；一致性角色用固定参考图 + 固定描述模板。
- 反向拆解好图是学习提示词最快的方式：分析风格/镜头/光线/配色/构图再重写。

---

## 第 9 章　Advanced Techniques for Image Generation with Stable Diffusion

> 原文定位：Chapter 9 · p.461–520　|　精读建议：速览

> **一句话**：Stable Diffusion 的强项是开源可控：本地/Web UI 运行、图生图、放大、CLIP 反推、局部重绘、ControlNet 结构控制、SAM 抠图与 DreamBooth 定制模型。

**核心脉络（原文要点）**

- **运行 Stable Diffusion**：开源模型，需 NVIDIA/AMD GPU 或 Apple Silicon；本地免费、可离线。
- **AUTOMATIC1111 Web UI**：功能丰富的社区 Web 界面，集成多模型与扩展。
- **Img2Img**：给参考图 + 文本提示进行图生图，控制风格和结构保留程度（去噪强度）。
- **Upscaling**：放大分辨率并补充细节。
- **Interrogate CLIP**：用 CLIP 反推图片对应提示词（图 → prompt）。
- **Inpainting / Outpainting**：画布蒙版局部重绘/扩图。
- **ControlNet**：用姿态骨架、线稿、深度图、边缘等条件精确控制构图与姿势。
- **SAM（Segment Anything Model）**：分割图像中的人物/物体生成精确蒙版，配合局部重绘。
- **DreamBooth Fine-Tuning**：少量主题图微调模型，学习特定人物/物体/风格。
- **Stable Diffusion XL Refiner**：对基础模型输出做精修提升细节质量。

```mermaid
flowchart LR
    PROMPT["Prompt + 模型选择"] --> BASE["SD 基础生成 / Img2Img"]
    REF["参考图/草图"] --> CTRL["ControlNet<br/>姿态 · 线稿 · 深度"]
    CTRL --> BASE
    BASE --> REFINER["SDXL Refiner 精修"]
    REFINER --> UP["Upscale 放大细节"]
    UP --> EDIT["Inpaint / Outpaint<br/>蒙版局部编辑"]
    SAM["SAM 自动分割蒙版"] --> EDIT
    IMG["已有图"] --> CLIP["Interrogate CLIP 反推提示"]
    CLIP --> PROMPT
    FEW["主题少量图片"] --> DB["DreamBooth / LoRA 微调"] --> BASE
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 可控生成工作流：草图/姿态 → ControlNet 控结构 → 提示词控风格 → Refiner 提质量 → Inpaint 修细节。
- 图生图先调去噪强度（保留原图 vs 创意重绘）找到平衡；批量生成时固定种子便于对比与复现。
- 主题定制（DreamBooth/LoRA）需要干净且多样化的数据；注意授权与肖像/商标合规。
- 本地部署注意显存与模型许可；生产环境把生成流程封装成可追踪参数（模型/提示/种子/ControlNet 权重）的服务。

---

## 第 10 章　Building AI-Powered Applications（端到端 AI 博客写作应用）

> 原文定位：Chapter 10 · p.520–598　|　精读建议：★ 重点

> **一句话**：把五大原则落地为一个多步骤 AI 内容应用：主题调研 → 专家访谈 → 生成大纲 → 生成正文 → 风格改写 → 标题优化 → 配图 → UI。

**核心脉络（原文要点）**

1. **Topic Research（主题调研）**：通过 Google 搜索结果抓取与摘要（LangChain 文档加载器 + 搜索库）收集最新资料，避免模型只靠训练记忆。
2. **Expert Interview（专家访谈）**：让 LLM 生成针对性问题，结合用户回答与调研摘要，补足独特观点与细节。
3. **Generate Outline（生成大纲）**：`BlogOutlineGenerator` 输入主题、问答与调研摘要，产出结构化大纲。
4. **Text Generation（正文生成）**：`ContentGenerator` 结合 SEO 要求与多种 LLM 技巧（提示、示例、格式）生成文章。
5. **Writing Style（风格改写）**：提取用户写作特征，将文章改写为特定个人风格。
6. **Title Optimization（标题优化）**：生成多个标题候选，A/B 对比并用点赞/点踩反馈评估效果。
7. **AI Blog Images（配图）**：根据文章内容生成一致视觉风格的插图。
8. **User Interface（界面集成）**：用 Web 界面串起调研、访谈、大纲、正文、配图全流程，形成可交互产品。

```mermaid
flowchart LR
    T["主题输入"] --> R["① 主题调研<br/>搜索 + 摘要"]
    R --> I["② AI 专家访谈<br/>问题 + 用户回答"]
    I --> O["③ 生成大纲"]
    O --> W["④ 生成正文<br/>SEO + 提示技巧"]
    W --> S["⑤ 风格改写<br/>用户写作特征"]
    S --> TI["⑥ 标题优化<br/>多候选 A/B + 反馈"]
    S --> IM["⑦ 生成配图<br/>一致视觉风格"]
    TI --> UI["⑧ 界面集成<br/>Web App"]
    IM --> UI
    UI -. "用户反馈/点赞点踩" .-> TI
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 复杂 AI 应用 = 多个可验证步骤的组合：每一步都定义输入/输出 Schema 与质量检查，失败可单独重试。
- 引入外部检索（搜索/私有库）增强事实性，并在输出中标注来源；不要单靠模型记忆写事实性内容。
- 用用户反馈（点赞/点踩、A/B）驱动提示与标题模板优化；把成功 Prompt 版本化。
- 工程化建议：编排层（LangChain/LangGraph 或 Spring AI/LangChain4j）与模型调用解耦；成本/延迟按步骤监控；内容发布前加敏感/事实审核。
