# 04 · 《Building Generative AI Services with FastAPI》

> 作者：Alireza Parandeh
> 本地文件：`Building Generative AI Services with FastAPI (Alireza Parandeh).epub`
> 范围：第 1–12 章（共 12 章，逐章独立整理）
> 整理日期：2026-12-31　|　口径：基于电子书章节的原创摘要 + 工程化建议，不复制原文；章节顺序与英文 EPUB 目录一致
> 定位：这不是一本讲模型训练的书，而是**用 FastAPI 把生成式 AI 模型封装成可并发、可鉴权、可测试、可部署的生产服务**的完整工程书，并贯穿一个 Capstone 项目（RAG/对话服务）。

> **阅读约定（先看）**
> - **核心脉络（原文要点）**：依据本地电子书对应章节的抽取摘要整理并重排，**是结构化摘要而非逐字原文**；公式、完整代码与案例细节请回查原书。
> - **最佳实践 / 工程落地（原书建议 + 笔记延伸）**：综合原书观点与笔记作者的工程化延伸，默认不逐条区分；对外引用请以原书为准。
> - **精读建议**：`★ 重点` = 建议精读；`速览` = 先掌握结论，需要时再回查原文。每章标题下附本地 PDF 页码或 EPUB 章节锚点。

## 1. 一句话定位

以 FastAPI 为主线，覆盖 GenAI 服务从 0 到 1 的 12 个工程课题：**模型接入与托管 → 类型安全 → 并发 → 实时流式 → 数据库 → 认证鉴权 → 安全护栏 → 性能优化 → 测试 → 容器化部署**。

- **适合**：Python 后端 / 平台工程师；正在把 LLM、图像、语音模型做成对外 API 服务的团队。
- **对 Java 开发者的价值**：书中的工程分层、并发模型、SSE/WebSocket、仓库模式、限流与测试策略，可直接映射到 Spring Boot / WebFlux / Netty 项目（每章附 Java 对照）。

## 2. 章节地图

```mermaid
flowchart LR
    A["第1章 导论<br/>为什么做 GenAI 服务"] --> B["第2章 FastAPI 入门<br/>结构 · 分层"]
    B --> C["第3章 模型接入与托管<br/>文本/音频/视觉/视频/3D"]
    C --> D["第4章 类型安全<br/>Pydantic 校验"]
    D --> E["第5章 并发<br/>异步 · 线程池 · 外部推理"]
    E --> F["第6章 实时通信<br/>SSE · WebSocket"]
    F --> G["第7章 数据库<br/>SQLAlchemy · Repository"]
    G --> H["第8章 认证与授权<br/>JWT · OAuth · RBAC"]
    H --> I["第9章 安全护栏<br/>审核 · 限流"]
    I --> J["第10章 性能优化<br/>缓存 · 批处理 · 量化"]
    J --> K["第11章 测试<br/>单测 · 集成 · E2E"]
    K --> L["第12章 部署<br/>Docker · GPU · 镜像瘦身"]
```

## 3. 怎么读

- **第一遍通读 1、2、5、6、12 章**：把「FastAPI + 异步 + 流式 + 容器」的骨架先立起来。
- **做服务时按需查阅 3、4、7、8、9、10 章**：每一章都是生产化的一项必答题。
- **上线前重点看第 9、11 章**：护栏、限流与 GenAI 测试是区别于普通 CRUD 服务的关键。

## 4. 全书 5 条核心结论

1. FastAPI 最适合做 GenAI 服务的 API 与编排层：利用 ASGI 异步、依赖注入与 Lifespan 预加载，把重模型放到外部推理服务。
2. 类型安全是服务契约的核心：请求/响应/配置都用 Pydantic 模型校验，模型生成的 JSON 也要复核后再交给下游。
3. 并发关键是识别阻塞点：异步 I/O 用事件循环，同步阻塞库交给线程池，长任务放后台；实时输出用 SSE/WebSocket 并处理断开。
4. 生产化必答题：数据库与 Repository 分层、认证授权、输入/输出护栏、限流、缓存/批处理/量化、结构化输出。
5. GenAI 测试要分层并容忍随机性：黄金评测集 + mock/fake 外部模型 + 语义断言；部署用 Docker，处理好 GPU、存储、权限与镜像瘦身。

---

## 第 1 章　Introduction（导论）

> 原文定位：Chapter 1 · EPUB `ch01.html`　|　精读建议：速览

> **一句话**：生成式 AI 服务把「模型能力」变成「可被应用调用的服务」；FastAPI 是构建这类服务的轻量、异步、类型友好载体。

**核心脉络（原文要点）**

- **GenAI 定义**：机器学习的一个子集，用训练好的模型生成新内容（文本、图像、音频、视频、3D 等）。
- **为什么 GenAI 服务会驱动未来应用**（书中列举的 7 类价值）：
  1. 促进创作过程（facilitating the creative process）；
  2. 给出上下文相关的解决方案；
  3. 个性化用户体验；
  4. 缩短客户问题响应时间；
  5. 作为复杂系统（数据库、开发工具）的自然语言接口；
  6. 自动化行政/手工事务；
  7. 规模化、民主化内容生成。
- **如何构建 GenAI 服务**：从模型选型、接口设计、提示与上下文、数据与持久化，到部署运维的系统工程；**为什么用 FastAPI**：ASGI 异步、自动文档、类型校验（Pydantic）、依赖注入、WebSocket/SSE 支持、生态成熟。
- **采纳障碍**：可信度/准确性仍是核心顾虑——书中引用 Stack Overflow 2024 开发者调查：72% 开发者看好 AI 工具，但仅 43% 信任其准确性。
- **Capstone 项目**：贯穿全书的综合实践（后续章节逐步加入流式、数据库、鉴权、护栏、测试与部署）。

```mermaid
flowchart LR
    U["用户/应用"] --> S["GenAI Service<br/>FastAPI 接口层"]
    S --> P["Prompt 组装<br/>上下文 · 参数"]
    P --> M["生成模型<br/>文本/图像/音频…"]
    M --> G["后处理与护栏<br/>格式校验 · 审核"]
    G --> D["返回/流式输出"]
    S -.-> DB["会话/数据存储"]
    S -.-> OBS["监控与计费"]
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 先定位 GenAI 服务在应用路线图中的角色：是「辅助功能」还是「核心产品接口」，决定 SLA、护栏与成本预算。
- 把「信任」做成产品能力：可追溯引用、置信提示、人工兜底、输出校验。
- 用 Capstone 思路：每章能力都加到同一个可运行服务上，而不是散落 demo。

---

## 第 2 章　Getting Started with FastAPI

> 原文定位：Chapter 2 · EPUB `ch02.html`　|　精读建议：速览

> **一句话**：FastAPI 是基于 ASGI 的现代 Python Web 框架：路由像 Flask、异步原生、校验靠类型、文档自动生成；但要先理解它的分层与边界。

**核心脉络（原文要点）**

- **环境与最小服务**：创建隔离环境（如 conda `genaiservice`，Python 3.11）→ 安装 FastAPI 与依赖 → 用装饰器定义路由 → 启动 ASGI 服务。
- **主要特性**：Flask 风格路由；同步/异步混用；内置后台任务；自定义中间件与 CORS；灵活的服务层；数据校验与序列化；丰富插件生态；自动 OpenAPI 文档；依赖注入系统；Lifespan 事件；安全与认证组件；WebSocket、GraphQL、自定义响应。
- **项目结构演化**：扁平结构（小项目）→ 嵌套结构（按 API/服务分层）→ 模块化结构（按业务域拆分）；书强调**渐进式重组**，不要一开始过度设计。
- **架构模式**：洋葱/分层架构（路由 → 服务 → 仓储/模型），保证业务逻辑与框架解耦。
- **与其他框架对比**：兼顾 Flask 简洁与异步性能、类型约束；但不是「AI 推理引擎」，不负责模型训练。
- **FastAPI 的局限（重要）**：模型内存管理效率低；线程数有限；受 GIL 限制；不支持推理请求的**微批处理**；难以高效拆分 CPU/GPU 负载；依赖冲突；不适合直接承载资源密集型 AI 工作负载。
- **工具链**：托管虚拟环境、uv/conda、代码检查与格式化（如 ruff，供 CI/CD 使用）。

```mermaid
flowchart TB
    C["客户端"] --> R["路由层<br/>FastAPI Router / 校验"]
    R --> S["服务层<br/>业务编排"]
    S --> A["AI/模型客户端<br/>外部推理服务"]
    S --> P["仓储层<br/>DB / 外部系统"]
    R -.-> DI["依赖注入<br/>配置 · 会话 · 鉴权"]
    L["Lifespan 事件"] -.-> A
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 起步用扁平结构，等模块出现再演化为分层/模块化，避免「第一天就微服务」。
- 把 FastAPI 当 **API 网关 + 编排层**：模型推理交给专用推理服务器（vLLM/Triton/云模型 API），自身保持无状态、易扩展。
- 用 `async` 明确区分 I/O 密集型与 CPU 密集型路径；同步阻塞代码不要塞进 async 路由。
- Java 对照：FastAPI Router ≈ Spring MVC Controller；Pydantic ≈ Bean Validation；Depends ≈ Spring DI；Lifespan ≈ `@PostConstruct`/`ApplicationRunner`。

---

## 第 3 章　AI Integration and Model Serving

> 原文定位：Chapter 3 · EPUB `ch03.html`　|　精读建议：★ 重点

> **一句话**：不同模态的生成模型都有对应接入方式；服务策略的关键是「模型可替换、预加载省时、重推理外置」。

**核心脉络（原文要点）**

- **模型类型与机制**：
  - **语言模型**：Transformer 与 RNN 的区别；文本生成与 token 解码。
  - **音频模型**：TTS、语音转写等（处理声波/梅尔谱等表示）。
  - **视觉模型**：扩散模型做图像生成、增强与理解。
  - **视频模型**：多帧序列，最耗资源，通常需要 GPU。
  - **3D 模型**：与图像不同的几何/表示生成路径。
- **服务策略三原则**：
  1. **Be Model Agnostic（模型无关）**：把模型封装在接口之后，尽量做到请求级可切换，不把某一家 SDK 泄漏到业务层。
  2. **Be Compute Efficient（计算高效）**：用 FastAPI **Lifespan** 在启动时预加载模型，避免每次请求冷加载。
  3. **Be Lean（保持轻薄）**：把重模型放到外部推理服务（如专用推理服务器、Hugging Face 端点、云 API），FastAPI 只做代理/编排。
- **工程细节**：Hugging Face 模型加载、异步调用、流式输出、中间件做服务监控；可用 Gradio/Streamlit 等快速搭 UI 做原型；多模态组合输出（音视频+字幕）与 `python-multipart` 文件上传。

```mermaid
flowchart LR
    C["客户端"] --> F["FastAPI 服务<br/>编排 · 校验 · 鉴权"]
    F --> I["模型适配接口<br/>Model Adapter"]
    I --> L["本地轻量模型<br/>Lifespan 预加载"]
    I --> E["外部推理服务<br/>GPU 集群 / 云 API"]
    F --> MW["中间件<br/>日志 · 指标 · 追踪"]
    MW -.-> M["监控系统"]
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 所有模型调用都经过统一 Adapter（`generate()` / `stream()`），业务代码只依赖接口。
- 启动时预加载/预连接，并设置健康检查与优雅关闭；大模型尽量不要和 Web 进程绑死。
- 对视频/3D/大模型设置超时、队列与配额；用中间件记录延迟、token 数、错误率与成本。
- 模型接入日志注意脱敏；外部模型服务要有降级与熔断。

---

## 第 4 章　Implementing Type-Safe AI Services

> 原文定位：Chapter 4 · EPUB `ch04.html`　|　精读建议：速览

> **一句话**：用 Python 类型注解 + Pydantic 模型把「请求/响应/配置」都变成可校验、可序列化、可文档化的契约。

**核心脉络（原文要点）**

- **类型安全的价值**：在多人协作的大项目里更早发现类型错误、提升 IDE 补全与可读性；类型注解本身不改变运行时行为，但可在 CI 做静态检查。
- **工具层次**：
  - **Type Annotations**：变量/参数/返回值标注（Python 3.5+）。
  - **`Annotated`**：复用类型并附加元数据（Python 3.9+）。
  - **Dataclasses**：标准库数据结构（3.7+），适合内部传输对象。
  - **Pydantic `BaseModel`**：运行时校验 + 序列化 + 自定义验证器/序列化器；FastAPI 请求响应校验的基石。
- **Pydantic 进阶**：嵌套/组合模型、字段约束（长度/范围/正则）、自定义字段与模型校验器、计算字段、模型导出/序列化、用 Pydantic（Settings）解析环境变量。
- **Dataclasses vs Pydantic**：内部纯数据结构可用 dataclass；跨越 API/外部输入边界用 Pydantic 做强制校验。
- **面向 GenAI 的校验**：提示词长度/token 限制、消息角色枚举、文件类型与大小、模型输出结构（structured output）校验。

```mermaid
flowchart LR
    REQ["HTTP 请求体"] --> PV["Pydantic 入参模型<br/>类型 · 约束 · 校验器"]
    PV -- "校验失败" --> ERR["422 统一错误响应"]
    PV -- "通过" --> SVC["服务层<br/>类型化对象"]
    SVC --> OUT["Pydantic 响应模型<br/>字段映射 · 计算字段"]
    OUT --> RES["JSON 响应 + OpenAPI 文档"]
    ENV["环境变量"] -.-> SET["Pydantic Settings"] -.-> SVC
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 定义「一问一答」的清晰 Schema：请求模型、响应模型、错误模型分离；不要直接把 ORM/第三方 SDK 对象暴露给 API。
- 在边界做校验：字段级 `Field` 约束 + 跨字段 `model_validator`；对模型生成的 JSON 也要用 Pydantic 复核后再给下游。
- 配置用 Pydantic Settings 从 `.env` 读取，缺失必填项时启动即失败。
- Java 对照：Pydantic ≈ Jackson/Bean Validation；`Annotated` 约束 ≈ 自定义注解；Settings ≈ `@ConfigurationProperties`。

---

## 第 5 章　Achieving Concurrency in AI Workloads

> 原文定位：Chapter 5 · EPUB `ch05.html`　|　精读建议：★ 重点

> **一句话**：GenAI 服务既要能同时服务多用户（I/O 并发），又不能被慢推理拖死（计算卸载/后台任务）；核心是识别阻塞点并正确使用事件循环与线程池。

**核心脉络（原文要点）**

- **I/O 密集型优化**：用 `async/await` 做异步编程（同步 vs 异步对比）；调用模型供应商 API 时用异步客户端；理解 FastAPI 的**事件循环 + 线程池**：`async def` 路由在事件循环执行，`def` 路由交给线程池；**最大的坑**是在 `async` 函数里调用阻塞库导致整个主服务被卡住。
- **两个实战项目**：
  - **Talk to the Web（网页抓取问答）**：异步抓取 + 内容提取 + 模型总结；使用异步 HTTP 客户端，控制并发与超时。
  - **Talk to Documents（RAG 最小闭环）**：文档切分 → 向量化 → 存向量库 → 语义检索 → 拼上下文交模型回答。
- **计算/内存密集型推理**：多线程/多进程/异步各自适用边界；**外部化模型服务（externalizing model serving）**；长耗时推理任务交给后台队列/任务系统，不阻塞请求；条件允许时用批处理/连续批处理。

```mermaid
sequenceDiagram
    autonumber
    participant C as 客户端
    participant R as FastAPI 路由(async)
    participant EL as 事件循环
    participant TP as 线程池
    participant M as 外部模型/向量库
    C->>R: POST /chat
    R->>EL: await 异步 I/O
    EL->>M: 异步 HTTP / 检索
    Note over R,TP: 阻塞型依赖（如某些同步 SDK）走线程池，避免卡住事件循环
    R->>TP: run_in_threadpool(同步阻塞调用)
    TP-->>R: 结果
    M-->>R: 结果/流
    R-->>C: 响应 / 流式输出
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 路由里凡是大模型调用/HTTP/数据库/文件 I/O，优先使用异步驱动；不确定的同步库放到线程池或 `run_in_threadpool`。
- 用 `asyncio.Semaphore` 限制对模型供应商与抓取目标的并发；加超时、重试（指数退避）与降级。
- 请求级不要做重计算：预加载、缓存 embedding、批量化离线处理；长任务走队列并返回任务 ID。
- RAG 最小实践：先做「切分 + 向量检索 + 引用来源」，再逐步加 re-rank、多路召回。
- Java 对照：`async/await` ≈ WebFlux/CompletableFuture；线程池阻塞风险 ≈ 在 Netty EventLoop 里做阻塞调用。

---

## 第 6 章　Real-Time Communication with Generative Models

> 原文定位：Chapter 6 · EPUB `ch06.html`　|　精读建议：★ 重点

> **一句话**：LLM 输出是逐 token 的，用户不想等整段生成完；用 SSE 做单向流、用 WebSocket 做双向流，并先比较轮询与长轮询的代价。

**核心脉络（原文要点）**

- **五种 Web 通信机制对比**：短轮询（regular/short polling）、长轮询（long polling）、SSE（服务器单向推送、基于 HTTP、可自动重连）、WebSocket（全双工长连接）、普通请求响应；从实时性、连接开销、浏览器兼容、实现复杂度、代理友好度等维度取舍。
- **SSE 实现**：用 FastAPI 的 `StreamingResponse` 返回 `text/event-stream`；GET 方式适合简单流；POST 方式通过请求体传上下文；每次 yield 一个事件。
- **WebSocket 实现**：`@app.websocket_route` / `WebSocket` 对象；接收用户消息、逐 token 发送、处理断开；**异常处理**（客户端中断、模型错误、心跳/超时）；区分系统消息与增量内容。
- **流式 API 设计**：事件协议（`start` / `delta` / `end` / `error`）、客户端取消、断线重连与幂等、背压；用于原型/测试的 mocked streaming 端点（不依赖真实模型也能联调）。
- **注意**：SSE 返回内容要正确转义防 XSS；对外部 API 的重试可用指数退避降低限流错误。

```mermaid
flowchart TB
    Q{"需要实时推送吗？"}
    Q -- "否" --> H["普通 HTTP 请求"]
    Q -- "是，服务端单向推送" --> S["SSE<br/>StreamingResponse · text/event-stream"]
    Q -- "是，双向交互/语音/多模态" --> W["WebSocket<br/>全双工长连接"]
    subgraph ALT["不推荐但需了解"]
        P1["短轮询：定时请求"]
        P2["长轮询：挂起请求直到有数据"]
    end
    S --> A["事件设计<br/>start · delta · end · error"]
    W --> B["连接管理<br/>鉴权 · 心跳 · 断线清理"]
    A --> U["客户端增量渲染"]
    B --> U
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 纯文本聊天优先 **SSE**：简单、走 HTTP、可复用网关鉴权与压缩；需要用户边生成边打断/双向多模态再选 **WebSocket**。
- 流式端点要处理客户端断开：取消上游模型请求、释放连接、记录部分输出。
- 统一事件格式与错误事件；前端按 `delta` 拼接，`end` 后落库（第 7 章会讲实时流式数据存储）。
- 不要对每 token 做一次数据库写入；按块/结束时批量落库。

---

## 第 7 章　Integrating Databases into AI Services

> 原文定位：Chapter 7 · EPUB `ch07.html`　|　精读建议：速览

> **一句话**：不是所有 AI 服务都需要数据库；一旦需要保存会话、用户、任务状态，就用 SQLAlchemy + Repository/Service 分层，并管好 Schema 迁移。

**核心脉络（原文要点）**

- **是否需要数据库**：先判断数据生命周期（会话历史、用户配置、反馈、审计、向量元数据）；无状态服务/纯转发不必强上数据库。
- **数据库选型**：关系型（PostgreSQL 等）适合强一致、结构化、事务数据；非关系型适合文档、KV、宽表、向量等场景；按访问模式与一致性需求选择。
- **实战项目：把 LLM 对话存入 PostgreSQL**：
  1. 设计 ER 图/表结构（会话、消息、角色、时间戳等）；
  2. 定义 SQLAlchemy ORM 模型；
  3. 创建数据库引擎（engine）与会话管理（Session/sessionmaker，FastAPI 依赖注入）；
  4. 实现 CRUD 端点（Pydantic ↔ ORM 映射）；
  5. **Repository 模式**隔离开访问与业务逻辑，**Service 层**编排业务事务。
- **Schema 变更管理**：迁移脚本/版本化演进，不手改生产表结构；迁移纳入 CI/CD。
- **实时流式数据存储**：流式响应时为避免每 token 写库，在流结束或按批次保存；保证失败时能保存部分结果。
- **查询性能**：索引、分页、只取需要字段、N+1 问题、连接池配置。

```mermaid
flowchart LR
    API["FastAPI 路由"] --> SVC["Service 层<br/>业务规则 · 事务边界"]
    SVC --> REPO["Repository 层<br/>CRUD 接口"]
    REPO --> ORM["SQLAlchemy ORM 模型"]
    ORM --> DB[("PostgreSQL")]
    API -. "Pydantic Schema" .-> SVC
    DB -. "索引/迁移" .-> MIG["Schema 迁移工具"]
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 小服务也要分层：路由不写 SQL，业务逻辑不依赖 ORM 细节，方便单测与换库。
- 会话表按 `user_id` 建索引；查询会话历史必须分页；大文本/向量另存（对象存储/向量库）。
- 对 LLM 输出落库要做长度截断与转义；保存模型名、token 数、耗时等元数据便于审计与计费。
- 流式场景：先创建 message 记录（状态 generating），流中累计，结束更新完整内容与状态。
- Java 对照：Repository ≈ Spring Data JPA Repository；Service 事务边界 ≈ `@Transactional`；SQLAlchemy Session ≈ EntityManager。

---

## 第 8 章　Authentication and Authorization

> 原文定位：Chapter 8 · EPUB `ch08.html`　|　精读建议：★ 重点

> **一句话**：认证回答「你是谁」，授权回答「你能做什么」；FastAPI 服务从 Basic/JWT/OAuth2 到 RBAC/ABAC/ReBAC 逐步建立完整身份与权限体系。

**核心脉络（原文要点）**

- **认证策略**：
  - **Basic Auth**：每次请求带用户名/密码（Base64），简单但必须配 HTTPS，通常只用于内部/测试。
  - **JWT**：登录后签发带签名的 Token（含 `sub`、过期时间、角色等声明）；服务端无状态校验；讲解签名、过期、刷新、撤销与常见攻击面。
  - **OAuth2 / OIDC 单点登录**：以 GitHub 为身份提供方实现授权码流程（Authorization Code Flow）；客户端 ID/Secret、回调地址、换取 Token；区分不同 OAuth2 Flow 适用场景。
- **授权模型**：
  - **RBAC**（基于角色）：用户→角色→权限，简单直观。
  - **ReBAC**（基于关系）：如「文档所有者/协作者」这类关系授权。
  - **ABAC**（基于属性）：按用户/资源/环境属性规则判断。
  - **Hybrid**：组合多种模型满足复杂场景。
- **安全细节**：密码加盐哈希（bcrypt/passlib，足够长的 salt）；Token 不落明文日志；密钥放环境变量/密钥管理；HTTPS、CSRF、Token 过期与刷新。

```mermaid
sequenceDiagram
    autonumber
    participant U as 用户
    participant App as FastAPI 服务
    participant IdP as GitHub OAuth / 身份提供方
    U->>App: 访问受保护资源
    App->>U: 重定向授权页
    U->>IdP: 登录并同意授权
    IdP->>App: 回调 + 授权码
    App->>IdP: 用 code 换 access token
    IdP-->>App: access token / 用户信息
    App-->>U: 签发 JWT（含 sub/角色/过期）
    U->>App: 带 Bearer JWT 访问 API
    App->>App: 验签 + 校验过期 + 授权（RBAC/ABAC）
    App-->>U: 200 或 403
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 业务 API 用短期 JWT + 刷新机制；权限校验放在依赖注入/中间件，禁止只靠前端隐藏按钮。
- 对 AI 服务额外做「模型/资源访问控制」：不同租户可调用的模型、token 配额、数据分区隔离。
- 管理后台与用户 API 分离角色；对外文档标明 401（未认证）与 403（无权限）。
- Java 对照：FastAPI Security/OAuth2 ≈ Spring Security FilterChain + OAuth2 Resource Server；RBAC ≈ 方法级 `@PreAuthorize`。

---

## 第 9 章　Securing AI Services

> 原文定位：Chapter 9 · EPUB `ch09.html`　|　精读建议：★ 重点

> **一句话**：GenAI 服务除了传统安全，还要防「滥用模型」：输入/输出护栏、阈值调优、API 限流与流式节流。

**核心脉络（原文要点）**

- **威胁模型**：恶意/滥用使用（生成不当内容、刷量、越狱提示、资源耗尽）；既要保护用户，也要保护服务与模型成本。
- **Guardrails（护栏）**：引导应用向预期结果、拦截不当输入输出的检测控制。
  - **输入护栏**：检测并拦截恶意/不当提示（如毒性、越狱、敏感信息、超长输入）。
  - **输出护栏**：在返回用户或传给下游之前校验生成内容（如毒性、合规、格式/事实校验）。
  - **阈值**：按指标（可读性、毒性等）实验确定阈值与误杀/漏放的平衡。
- **实现审核护栏**：书中用类似 **G-Eval** 的方法（用 LLM/评估器按评分准则给内容打分）作为 moderation guardrail。
- **限流与节流**：
  - API 限流策略（按用户/IP/Token 的固定窗口、滑动窗口、令牌桶等）；
  - FastAPI 中的限流实现（中间件/依赖 + Redis 计数）；
  - **实时流节流**：限制并发流数量、token 速率、单连接时长，防止慢连接占满资源。

```mermaid
flowchart LR
    IN["用户输入"] --> IG["输入护栏<br/>注入/毒性/长度/敏感信息"]
    IG -- "拦截" --> REJ["拒绝并返回标准错误"]
    IG -- "通过" --> RL["限流/配额<br/>用户 · IP · Token"]
    RL -- "超限" --> R429["429 Too Many Requests"]
    RL --> MODEL["模型生成"]
    MODEL --> OG["输出护栏<br/>G-Eval 审核 · 格式校验"]
    OG -- "拦截/重写" --> SAFE["安全响应/兜底文案"]
    OG -- "通过" --> OUT["返回或流式输出"]
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 护栏分层：规则/正则做快速硬拦截 + 模型评估器做语义审核 + 业务校验做最后防线。
- 阈值不能拍脑袋：用标注集评估误报率/漏报率，上线后监控拦截率并定期调参。
- 限流要分层：网关入口限流 + 应用用户配额 + 模型供应商配额；流式接口单独限并发。
- 所有拒绝请求记审计日志（脱敏），用于识别攻击与优化护栏。

---

## 第 10 章　Optimizing AI Services

> 原文定位：Chapter 10 · EPUB `ch10.html`　|　精读建议：速览

> **一句话**：优化的目标只有两个——更好的输出质量、更低的延迟/成本；手段从缓存、批处理、量化、结构化输出到提示工程与微调逐层加重。

**核心脉络（原文要点）**

- **性能类优化**：
  - **批处理（Batch Processing）**：批量提交/批处理 API 提高吞吐、降成本；注意延迟与失败重试粒度。
  - **缓存**：关键词缓存、语义缓存（相近问题复用答案）、上下文/提示前缀缓存（KV cache/上下文缓存）；权衡命中率、成本与答案新鲜度。
  - **模型量化（Quantization）**：压缩权重降低显存与延迟，适合自托管模型；用质量评估确认可接受的精度损失。
- **质量类优化**：
  - **结构化输出（Structured Outputs）**：让模型按 JSON Schema 输出，便于下游数据管道；输出仍需校验与清洗。
  - **提示工程（Prompt Engineering）**：清晰指令、少样本示例、上下文组织、系统提示与约束；低成本先试。
  - **微调（Fine-Tuning）**：提示工程无法满足时，用自有数据调整模型参数；需要数据准备、评测与再部署成本。

```mermaid
flowchart TD
    S["目标：质量↑ 或 延迟/成本↓"] --> C["先试低成本手段<br/>缓存 · 结构化输出 · 提示工程"]
    C --> Q{"效果达标？"}
    Q -- "是" --> DONE["上线并持续监控"]
    Q -- "否，吞吐/成本问题" --> B["批处理 · 量化 · 外部推理调优"]
    Q -- "否，质量天花板" --> F["微调 Fine-Tuning"]
    B --> E["离线评测 + 线上 A/B"]
    F --> E
    E --> DONE
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 先度量再优化：建立质量评测集 + 延迟/成本看板；避免过早微调。
- 缓存要有失效策略（模型版本/提示版本/知识更新时间），并对语义缓存设置相似度阈值。
- 结构化输出用 Schema 约束 + 解析失败重试/兜底，绝不直接信任模型返回的 JSON。
- 微调前先穷尽「提示工程 + RAG + 少样本」；微调后保留回滚到基础模型的能力。

---

## 第 11 章　Testing AI Services

> 原文定位：Chapter 11 · EPUB `ch11.html`　|　精读建议：★ 重点

> **一句话**：GenAI 测试比普通服务更难：输出不稳定、调用慢且贵、需要回归与偏见/对抗评估；靠测试规划、分层策略与 mock 边界来控制。

**核心脉络（原文要点）**

- **测试类型**：单元测试（单函数/组件隔离）、集成测试（多个组件/外部依赖）、端到端测试（整个服务链路）、行为测试（按需求/场景验证）。
- **核心难题**：确定「测什么、测到多细」；决定哪些 mock、哪些 fake、哪些用真实模型/服务。
- **测试规划**：
  - **V&V**：先验证需求正确（Validation），再确认实现符合需求（Verification）；
  - **测试维度**：范围、覆盖率、全面性；
  - **测试数据四类**：有效数据、无效数据、边界/极端数据、对抗性数据；
  - **测试阶段**：单元 → 集成 → 回归 → 灰度/生产验证；
  - **环境**：本地、CI、预发、生产隔离；覆盖边界、代码覆盖率、幂等性。
- **GenAI 特殊挑战**：输出随机/不稳定（flaky）、慢且贵、提示或模型变更导致回归、偏见、对抗攻击、测试覆盖无边界。
- **实战：为 RAG 系统写测试**：
  - 单元：文本切分、提示模板组装、引用格式化；
  - 集成：检索 + 模型 + 数据库链路（外部模型用 mock/录放）；
  - 端到端：提问 → 回答 → 引用/格式校验；
  - 使用 fixtures、参数化批量输入；对模型输出断言用「结构 + 关键事实/语义相似度 + LLM-as-judge」组合而非逐字相等。

```mermaid
flowchart TB
    T["测试规划 V&V"] --> U["单元测试<br/>切分 · 提示模板 · 校验器"]
    T --> I["集成测试<br/>检索 + 模型 + DB<br/>mock / fake 外部模型"]
    T --> E["端到端测试<br/>HTTP 请求 → 完整响应"]
    U --> G["质量门禁<br/>覆盖率 · 回归集 · 成本/延迟上限"]
    I --> G
    E --> G
    G --> C["CI/CD 流水线<br/>每次提交自动执行"]
    A["对抗/偏见用例<br/>越狱 · 敏感内容 · 边界输入"] --> G
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 把外部模型调用隔离在 Adapter 后：单元测试用 fake（确定性输出），集成测试用录制响应或小模型，E2E 只在受控环境跑真实调用。
- 维护「黄金评测集」：固定输入集 + 断言（格式、包含关键事实、引用可追溯、拒答策略），模型/提示变更必须回归。
- 对 flaky 输出用多次采样统计或语义断言；对耗时/成本设阈值，超限报警。
- 安全测试纳入 CI：提示注入、越狱、超长输入、恶意文件、跨租户越权。
- 测试金字塔：大量快而便宜的单元测试 + 少量真实集成/E2E；不要把所有测试都压给真实 LLM。

---

## 第 12 章　Deployment of AI Services

> 原文定位：Chapter 12 · EPUB `ch12.html`　|　精读建议：★ 重点

> **一句话**：部署从 VM、Serverless、托管平台到 Docker 容器多种路径；Docker 是 GenAI 服务最通用的打包方式，但要处理 GPU、网络、存储、权限与镜像体积。

**核心脉络（原文要点）**

- **部署选项对比**：
  - **虚拟机（VM）**：自控强、隔离好、适合自有机房/GPU；运维成本高。
  - **Serverless Functions**：按调用计费、弹性好；有超时、冷启动、包体积与 GPU 限制。
  - **托管应用平台**：平台代管扩缩容与运行环境；灵活性折中。
  - **容器（Docker）**：环境一致、可移植、部署到任何支持的编排平台（K8s/RunPod 等）。
- **Docker 基础**：Docker Engine/Client/Server 架构；镜像构建（Dockerfile）、容器镜像仓库（Registry）；镜像层与联合文件系统、容器存储卷（Volume）、容器网络（bridge/host 等）；GPU 驱动（NVIDIA Container Toolkit/CUDA）与权限问题的处理。
- **Docker Compose**：多服务编排（API + Redis + DB + 模型服务），启用 GPU 访问（`gpus`/runtime 配置）。
- **镜像优化**：多阶段构建、选小基础镜像、合并与排序层（先拷贝依赖清单再拷贝代码）、`.dockerignore` 排除大文件与密钥、清理缓存降低镜像体积和构建时间；`docker init` 快速生成初始 Dockerfile/Compose。

```mermaid
flowchart LR
    DEV["开发环境<br/>代码 · Dockerfile"] --> B["docker build<br/>多阶段 · .dockerignore"]
    B --> IMG["容器镜像<br/>瘦身 · 非 root 用户"]
    IMG --> REG["镜像仓库 Registry"]
    REG --> RUN["运行目标<br/>VM / Serverless / 托管平台 / K8s"]
    RUN --> API["FastAPI 服务"]
    API --> GPU["GPU / 外部模型服务"]
    API --> STORE["Volume / 数据库"]
    CM["Docker Compose<br/>本地/小规模编排"] -.-> RUN
```

**最佳实践 / 工程落地（原书建议 + 笔记延伸）**

- 镜像「瘦、可重建、无密钥」：`.dockerignore` 排除 `.env`、模型权重与缓存；密钥运行时注入，不写进镜像层。
- 模型权重与镜像分离：放对象存储/模型仓库/挂载卷，避免镜像膨胀与重新构建。
- 容器以非 root 运行，限制资源（CPU/内存/GPU），配置健康检查与优雅停机；GPU 容器确认驱动/工具链兼容。
- Serverless 只适合轻量、短时、可冷启动的编排层；长耗时推理/流式服务优先容器或托管端点。
- 上线前跑一次完整测试（第 11 章），并对部署做回滚预案与基础监控（延迟、错误率、token 成本）。
