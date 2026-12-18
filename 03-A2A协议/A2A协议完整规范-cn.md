> **【本地渲染中文版】**
> 本文为 A2A Protocol v1.0 规范全文的中文翻译，由本地渲染版翻译而来。
> 原文中的 `{{ proto_to_table(...) }}` 宏占位符已由 **a2a.proto 的真实字段定义** 渲染为表格。
> 术语约定：MUST=必须、MUST NOT=不得、SHOULD=应当、MAY=可以（依据 RFC 2119）；字段名、枚举值、代码、链接保持英文原文。
> 权威来源：<https://a2a-protocol.org/latest/specification/> ｜ 数据模型定义：同目录 `a2a.proto`

---
# Agent2Agent（A2A）协议规范

> **最新发布版本** [`1.0.0`](https://a2a-protocol.org/v1.0.0/specification)
> **历史版本**

- [`0.3.0`](https://a2a-protocol.org/v0.3.0/specification)
- [`0.2.6`](https://a2a-protocol.org/v0.2.6/specification)
- [`0.1.0`](https://a2a-protocol.org/v0.1.0/specification)

各版本之间的变更请参阅[发布说明](https://github.com/a2aproject/A2A/releases)。

## 1. 引言

Agent2Agent（A2A）协议是一项开放标准，旨在促进相互独立、且可能不透明的 AI 智能体系统之间的通信与互操作。在一个智能体可能由不同框架、不同语言或不同厂商构建的生态中，A2A 提供了共同的语言和交互模型。

本文档是 A2A 协议的详细技术规范，其首要目标是使智能体能够：

- 发现彼此的能力；
- 协商交互模态（文本、文件、结构化数据）；
- 管理协作任务；
- 安全地交换信息以实现用户目标，**而无需访问彼此的内部状态、记忆或工具。**

### 1.1. A2A 的关键目标

- **互操作性：** 弥合不同智能体系统之间的通信鸿沟。
- **协作：** 使智能体能够委派任务、交换上下文，并围绕复杂的用户请求协同工作。
- **可发现性：** 允许智能体动态发现并理解其他智能体的能力。
- **灵活性：** 支持多种交互模式，包括同步请求/响应、用于实时更新的流式传输，以及用于长时运行任务的异步推送通知。
- **安全性：** 依托标准 Web 安全实践，促成适合企业环境的安全通信模式。
- **异步性：** 原生支持长时运行任务以及可能涉及"人在回路"（human-in-the-loop）的交互。

### 1.2. 指导原则

- **简单：** 复用现有的、被充分理解的标准（HTTP、JSON-RPC 2.0、服务器发送事件 SSE）。
- **企业就绪：** 通过对齐成熟的企业实践，解决认证、授权、安全、隐私、链路追踪和监控问题。
- **异步优先：** 为（可能非常）长时运行的任务和人在回路交互而设计。
- **模态无关：** 支持交换多种内容类型，包括文本、音视频（通过文件引用）、结构化数据/表单，以及可能嵌入的 UI 组件（例如在 Part 中引用的 iframe）。
- **不透明执行：** 智能体基于已声明的能力和已交换的信息进行协作，无需共享其内部思考、计划或工具实现。

若想更宏观地理解 A2A 的用途与收益，请参阅[什么是 A2A？](./topics/what-is-a2a.md)。

### 1.3. 规范结构

本规范由三个不同的层组织而成，它们协同提供完整的协议定义：

```mermaid
graph TB
    subgraph L1 ["A2A Data Model"]
        direction LR
        A[Task] ~~~ B[Message] ~~~ C[AgentCard] ~~~ D[Part] ~~~ E[Artifact] ~~~ F[Extension]
    end

    subgraph L2 ["A2A Operations"]
        direction LR
        G[Send Message] ~~~ H[Send Streaming Message] ~~~ I[Get Task] ~~~ J[List Tasks] ~~~ K[Cancel Task] ~~~ L[Get Agent Card]
    end

    subgraph L3 ["Protocol Bindings"]
        direction LR
        M[JSON-RPC Methods] ~~~ N[gRPC RPCs] ~~~ O[HTTP/REST Endpoints] ~~~ P[Custom Bindings]
    end

    %% Dependencies between layers
    L1 --> L2
    L2 --> L3
```

**第 1 层：规范化数据模型（Canonical Data Model）** 定义所有 A2A 实现都必须理解的核心数据结构和消息格式。它们以 Protocol Buffer 消息表达，与具体协议无关。

**第 2 层：抽象操作（Abstract Operations）** 描述 A2A 智能体必须支持的基础能力和行为，独立于它们在特定协议上如何暴露。

**第 3 层：协议绑定（Protocol Bindings）** 提供抽象操作和数据结构到具体协议绑定（JSON-RPC、gRPC、HTTP/REST）的具体映射，包括方法名、端点模式以及协议特定行为。

这种分层方式确保：

- 核心语义在所有协议绑定之间保持一致；
- 可以在不改变基础数据模型的情况下增加新的协议绑定；
- 开发者可以独立于绑定细节来理解 A2A 操作；
- 通过对规范化数据模型的共同理解来维持互操作性。

### 1.4 规范性内容

除本文档定义的协议要求外，`spec/a2a.proto` 文件是所有协议数据对象及请求/响应消息的唯一权威规范性定义。为方便工具链和网站使用，可能会发布一个生成的 JSON 产物（`spec/a2a.json`，在构建时生成、不提交到代码库），但它属于非规范性的构建产物。SDK 语言绑定、Schema 以及任何其他派生形式**必须**从 proto 重新生成（直接生成或通过代码生成），而不是手工编辑。

**变更控制与废弃生命周期：**

- **引入：** 当 proto 消息或字段被重命名时，会加入新名称；已发布的旧名称在下一个主版本之前保持可用，但标记为 deprecated（已废弃）。
- **文档：** 引入重大破坏性变更时，必须通过附属文档提供迁移指南。
- **锚点：** 旧版文档锚点必须保留（以隐藏 HTML 锚点形式），以避免外部入站链接失效。
- **SDK/Schema 别名：** SDK 和 JSON Schema 应当提供已废弃的别名类型/定义，以维持向后兼容。
- **移除：** 被废弃的名称，其移除时间不应早于替代名称引入之后的下一个主版本。

**自动化生成：**

文档构建过程会即时生成 `specification/json/a2a.json`（该文件不纳入源码版本控制）。未来的改进可能会发布 OpenAPI v3 + JSON Schema 打包产物，以增强工具支持。

**理由：**

以 proto 文件作为规范性来源，可确保协议中立、减少规范漂移，并为生态系统提供确定性的演进路径。

## 2. 术语

### 2.1. 需求关键词

本文档中的关键词 "MUST"（必须）、"MUST NOT"（不得）、"REQUIRED"（必需）、"SHALL"（应）、"SHALL NOT"（不应）、"SHOULD"（应当）、"SHOULD NOT"（不应当）、"RECOMMENDED"（推荐）、"MAY"（可以）和 "OPTIONAL"（可选）应按照 [RFC 2119](https://datatracker.ietf.org/doc/html/rfc2119) 的描述解释。

### 2.2. 核心概念

A2A 围绕若干关键概念展开。详细解释请参阅[核心概念指南](./topics/key-concepts.md)。

- **A2A 客户端（A2A Client）：** 代表用户或其他系统向 A2A 服务端发起请求的应用或智能体。
- **A2A 服务端（远程智能体，A2A Server / Remote Agent）：** 暴露符合 A2A 规范的端点、处理任务并提供响应的智能体或智能体系统。
- **Agent Card（智能体名片）：** 由 A2A 服务端发布的 JSON 元数据文档，描述其身份、能力、技能、服务端点和认证要求。
- **Message（消息）：** 客户端与远程智能体之间的一个通信回合，具有 `role`（`"user"` 或 `"agent"`），并包含一个或多个 `Part`。
- **Task（任务）：** A2A 管理的基本工作单元，由唯一 ID 标识。任务是有状态的，并沿定义好的生命周期推进。
- **Part（内容片段）：** Message 或 Artifact 中最小的内容单位。Part 可包含文本、文件引用或结构化数据。
- **Artifact（产出物）：** 智能体作为任务结果生成的输出（例如文档、图片、结构化数据），由多个 `Part` 组成。
- **Streaming（流式传输）：** 通过协议特定的流式机制，为任务提供实时增量更新（状态变化、产出物分块）。
- **Push Notifications（推送通知）：** 通过服务端主动向客户端提供的 webhook URL 发起 HTTP POST 请求来投递异步任务更新，适用于长时运行或客户端会断开的场景。
- **Context（上下文）：** 一个可选标识符，用于在逻辑上对相关任务和消息分组。
- **Extension（扩展）：** 智能体在核心 A2A 规范之外提供额外功能或数据的机制。

## 3. A2A 协议操作

本节以与绑定无关的方式描述 A2A 协议的核心操作。无论底层使用哪种绑定机制，这些操作定义了所有 A2A 实现都必须支持的基础能力。

### 3.1. 核心操作

以下操作定义了所有 A2A 实现都必须支持的基础能力，与具体使用的协议绑定无关。关于这些操作到各协议方法名和端点的快速映射，请参阅[第 5.3 节（方法映射参考）](#53-method-mapping-reference)。各协议特定的实现细节请参阅：

- [第 9 节：JSON-RPC 协议绑定](#9-json-rpc-protocol-binding)
- [第 10 节：gRPC 协议绑定](#10-grpc-protocol-binding)
- [第 11 节：HTTP+JSON/REST 协议绑定](#11-httpjsonrest-protocol-binding)

#### 3.1.1. 发送消息（Send Message）

发起智能体交互的主要操作。客户端向智能体发送一条消息，收到的要么是一个用于跟踪处理过程的任务，要么是一条直接响应消息。

**输入：**

- [`SendMessageRequest`](#321-sendmessagerequest)：包含消息、配置和元数据的请求对象

**输出：**

- [`Task`](#411-task)：表示消息处理过程的任务对象；或
- [`Message`](#414-message)：直接响应消息（用于不需要任务跟踪的简单交互）

**错误：**

- [`ContentTypeNotSupportedError`](#332-error-handling)：请求消息 Part 中提供的某种媒体类型不受该智能体支持。
- [`UnsupportedOperationError`](#332-error-handling)：向处于终态（`TASK_STATE_COMPLETED`、`TASK_STATE_FAILED`、`TASK_STATE_CANCELED`、`TASK_STATE_REJECTED`）的任务发送消息时，这些任务不能再接受消息。
- [`TaskNotFoundError`](#332-error-handling)：任务 ID 不存在或不可访问。

**行为：**

智能体可以创建一个新的 `Task` 来异步处理所提供的消息，也可以对简单交互直接返回一条 `Message` 响应。该操作必须立即返回任务信息或响应消息。当返回 [`Task`](#411-task) 时，任务处理可以在响应之后异步继续。

#### 3.1.2. 发送流式消息（Send Streaming Message）

与 Send Message 类似，但在处理过程中通过流式方式实时推送更新。

**输入：**

- [`SendMessageRequest`](#321-sendmessagerequest)：包含消息、配置和元数据的请求对象

**输出：**

- [`Stream Response`](#323-stream-response) 对象，包含：
    - 初始响应：[`Task`](#411-task) 对象或 [`Message`](#414-message) 对象
    - 在返回 `Task` 之后的后续事件，可以是 [`TaskStatusUpdateEvent`](#421-taskstatusupdateevent) 和 [`TaskArtifactUpdateEvent`](#422-taskartifactupdateevent) 对象流
- 最终完成指示

**错误：**

- [`UnsupportedOperationError`](#332-error-handling)：该智能体不支持流式传输（见[能力校验](#334-capability-validation)）。
- [`UnsupportedOperationError`](#332-error-handling)：向处于终态（`TASK_STATE_COMPLETED`、`TASK_STATE_FAILED`、`TASK_STATE_CANCELED`、`TASK_STATE_REJECTED`）的任务发送消息。
- [`ContentTypeNotSupportedError`](#332-error-handling)：请求消息 Part 中的某种媒体类型不受支持。
- [`TaskNotFoundError`](#332-error-handling)：任务 ID 不存在或不可访问。

**行为：**

该操作必须建立一条流式连接以接收实时更新。流必须遵循以下两种模式之一：

1. **仅消息流：** 如果智能体返回 [`Message`](#414-message)，则流中必须恰好包含一个 `Message` 对象，然后立即关闭。不提供任务跟踪或更新。

2. **任务生命周期流：** 如果智能体返回 [`Task`](#411-task)，则流必须以该 Task 对象开头，随后是零个或多个 [`TaskStatusUpdateEvent`](#421-taskstatusupdateevent) 或 [`TaskArtifactUpdateEvent`](#422-taskartifactupdateevent) 对象。当任务到达终态（`TASK_STATE_COMPLETED`、`TASK_STATE_FAILED`、`TASK_STATE_CANCELED`、`TASK_STATE_REJECTED`）时，流必须关闭。

对于带状态/产出物更新的复杂处理，智能体可以返回 `Task`；对于没有任务开销的直接流式响应，也可以返回 `Message`。实现必须就进度和中间结果提供即时反馈。

#### 3.1.3. 查询任务（Get Task）

获取先前发起的任务的当前状态（包括状态、产出物，可选包含历史）。通常用于轮询通过 Send Message 发起的任务状态，或在收到推送通知后、流结束后获取任务的最终状态。

**输入：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明的路由标识符。当 Agent Card 中所选 `AgentInterface` 设置了该字段时，必须与其 `tenant` 值一致。 |
| `id` | `string` | 2 | ✅ | 要获取的任务的资源 ID。 |
| `history_length` | `int32 (可选)` | 3 |  | 从任务历史中返回的最近消息的最大数量。未设置表示客户端不限制；值为 0 表示不包含任何消息。服务端返回的消息数不得超过该值，但可以采用更小的上限。 |

关于 `historyLength` 的细节见[历史长度语义](#324-history-length-semantics)。

**输出：**

- [`Task`](#411-task)：所请求任务的当前状态和产出物

**错误：**

- [`TaskNotFoundError`](#332-error-handling)：任务 ID 不存在或不可访问。

#### 3.1.4. 列出任务（List Tasks）

获取任务列表，支持可选的过滤和分页。该方法允许客户端跨不同上下文或按特定状态条件发现和管理多个任务。

**输入：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识符，规则同上。 |
| `context_id` | `string` | 2 |  | 按上下文 ID 过滤任务，以获取特定会话或对话中的任务。 |
| `status` | `TaskState` | 3 |  | 按当前状态过滤任务。 |
| `page_size` | `int32 (可选)` | 4 |  | 返回任务的最大数量。服务端可能返回更少。未指定时最多返回 50 条；最小值为 1，最大值为 100。 |
| `page_token` | `string` | 5 |  | 来自上一次 `ListTasks` 调用的分页令牌（`ListTasksResponse.next_page_token`）。提供它以获取下一页。 |
| `history_length` | `int32 (可选)` | 6 |  | 每个任务历史中包含的最大消息数。 |
| `status_timestamp_after` | `google.protobuf.Timestamp` | 7 |  | 过滤状态更新时间晚于给定 ISO 8601 时间戳（例如 `"2023-10-27T10:00:00Z"`）的任务。仅返回状态时间戳大于等于该值的任务。 |
| `include_artifacts` | `bool (可选)` | 8 |  | 返回的任务是否包含产出物。默认为 false 以减小载荷。 |

当 `includeArtifacts` 为 false（默认）时，响应中每个 Task 对象都必须完全省略 artifacts 字段，不应以空数组或 null 形式出现。当 `includeArtifacts` 为 true 时，应包含 artifacts 字段及其实际内容（若任务没有产出物则可能为空数组）。

**输出：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tasks` | `Task[]` | 1 | ✅ | 符合指定条件的任务数组。 |
| `next_page_token` | `string` | 2 | ✅ | 用于获取下一页结果的令牌；没有更多结果时为空字符串。 |
| `page_size` | `int32` | 3 | ✅ | 本次响应使用的页大小。 |
| `total_size` | `int32` | 4 | ✅ | 可用任务总数（分页前）。 |

关于 `nextPageToken` 的注意事项：响应中必须始终存在 `nextPageToken` 字段。当没有更多结果可取（即最后一页）时，该字段必须设置为空字符串（`""`）。客户端应通过检查空字符串判断是否还有更多页。

**错误：**

除标准协议错误外，本操作没有特有的错误。

**行为：**

该操作必须仅返回已认证客户端可见的任务，并必须使用基于游标的分页以保证性能和一致性。任务必须按最后更新时间倒序排列。实现必须实施适当的授权作用域控制，确保客户端只能访问被授权的任务。详细安全要求见[第 13.1 节 数据访问与授权作用域](#131-data-access-and-authorization-scoping)。

***分页策略：***

本方法使用基于游标的分页（通过 `pageToken`/`nextPageToken`），而非基于偏移量的分页，以在大数据集下获得更好的性能和一致性。游标分页避免了"深分页问题"——跳过大量记录对数据库而言效率很低。该方式与 gRPC 规范一致（同样使用 `page_token`/`next_page_token`）。

***排序：***

实现必须按任务状态时间戳倒序返回任务（最近更新的在前）。这保证分页一致，并允许客户端高效监控最近的任务活动。

#### 3.1.5. 取消任务（Cancel Task）

请求取消一个进行中的任务。服务端会尝试取消，但不保证成功（例如任务可能已经完成或失败，或者在当前阶段不支持取消）。

**输入：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识符，规则同上。 |
| `id` | `string` | 2 | ✅ | 要取消的任务的资源 ID。 |
| `metadata` | `google.protobuf.Struct` | 3 |  | 用于传递附加上下文或参数的灵活键值映射。 |

**输出：**

- 带有取消状态的更新后 [`Task`](#411-task)

**错误：**

- [`TaskNotCancelableError`](#332-error-handling)：任务处于不可取消状态（例如已完成、已失败或已取消）。
- [`TaskNotFoundError`](#332-error-handling)：任务 ID 不存在或不可访问。

**行为：**

该操作尝试取消指定任务并返回其更新后的状态。

#### 3.1.6. 订阅任务（Subscribe to Task）

<span id="79-taskssubscribe"></span>

建立一条流式连接，以接收某个已有任务的更新。

**输入：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识符，规则同上。 |
| `id` | `string` | 2 | ✅ | 要订阅的任务的资源 ID。 |

**输出：**

- [`Stream Response`](#323-stream-response) 对象，包含：
    - 初始响应：表示当前状态的 [`Task`](#411-task) 对象
    - [`TaskStatusUpdateEvent`](#421-taskstatusupdateevent) 和 [`TaskArtifactUpdateEvent`](#422-taskartifactupdateevent) 对象流

**错误：**

- [`UnsupportedOperationError`](#332-error-handling)：该智能体不支持流式传输（见[能力校验](#334-capability-validation)）。
- [`TaskNotFoundError`](#332-error-handling)：任务 ID 不存在或不可访问。
- [`UnsupportedOperationError`](#332-error-handling)：对处于终态（`TASK_STATE_COMPLETED`、`TASK_STATE_FAILED`、`TASK_STATE_CANCELED`、`TASK_STATE_REJECTED`）的任务尝试该操作。

**行为：**

该操作支持实时监控任务进度，可用于任何非终态任务。当任务到达终态（`TASK_STATE_COMPLETED`、`TASK_STATE_FAILED`、`TASK_STATE_CANCELED`、`TASK_STATE_REJECTED`）时，流必须终止。

该操作必须将一个 `Task` 对象作为流中的第一个事件返回，表示订阅时刻任务的当前状态。这可以避免在调用 `GetTask` 与调用 `SubscribeToTask` 之间丢失信息。

#### 3.1.7. 创建推送通知配置（Create Push Notification Config）

<span id="75-taskspushnotificationconfigset"></span>
<span id="317-create-push-notification-config"></span>

为任务创建推送通知配置，以便通过 webhook 接收异步更新。

**输入：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识符，规则同上。 |
| `id` | `string` | 2 |  | 推送通知配置的详细信息。该推送通知配置的唯一标识符（例如 UUID）。 |
| `task_id` | `string` | 3 |  | 该配置关联的任务 ID。 |
| `url` | `string` | 4 | ✅ | 通知应发送到的 URL。 |
| `token` | `string` | 5 |  | 对该任务或会话唯一的令牌。 |
| `authentication` | `AuthenticationInfo` | 6 |  | 发送通知所需的认证信息。 |

**输出：**

- [`TaskPushNotificationConfig`](#431-taskpushnotificationconfig)：已创建并分配 ID 的配置

**错误：**

- [`PushNotificationNotSupportedError`](#332-error-handling)：该智能体不支持推送通知（见[能力校验](#334-capability-validation)）。
- [`TaskNotFoundError`](#332-error-handling)：任务 ID 不存在或不可访问。

**行为：**

该操作必须建立一个用于接收任务更新通知的 webhook 端点。任务更新发生时，智能体将向配置的 webhook URL 发送带有 [`StreamResponse`](#323-stream-response) 载荷的 HTTP POST 请求（细节见[推送通知载荷](#433-push-notification-payload)）。仅当智能体支持推送通知能力时该操作才可用。配置必须持续存在，直到任务完成或被显式删除。

 <span id="tasks-push-notification-config-operations"></span><span id="grpc-push-notification-operations"></span><span id="push-notification-operations"></span>

#### 3.1.8. 查询推送通知配置（Get Push Notification Config）

<span id="76-taskspushnotificationconfigget"></span>

获取某个任务的已有推送通知配置。

**输入：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识符，规则同上。 |
| `task_id` | `string` | 2 | ✅ | 父任务资源 ID。 |
| `id` | `string` | 3 | ✅ | 要获取的配置的资源 ID。 |

**输出：**

- [`TaskPushNotificationConfig`](#431-taskpushnotificationconfig)：所请求的配置

**错误：**

- [`PushNotificationNotSupportedError`](#332-error-handling)：该智能体不支持推送通知。
- [`TaskNotFoundError`](#332-error-handling)：推送通知配置不存在。

**行为：**

该操作必须返回配置详情，包括 webhook URL 和通知设置。如果配置不存在或客户端无访问权限，操作必须失败。

#### 3.1.9. 列出推送通知配置（List Push Notification Configs）

获取某个任务的全部推送通知配置。

**输入：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 4 |  | 可选。不透明路由标识符，规则同上。 |
| `task_id` | `string` | 1 | ✅ | 父任务资源 ID。 |
| `page_size` | `int32` | 2 |  | 返回配置的最大数量。 |
| `page_token` | `string` | 3 |  | 来自上一次 `ListTaskPushNotificationConfigsRequest` 调用的分页令牌。 |

**输出：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `configs` | `TaskPushNotificationConfig[]` | 1 |  | 推送通知配置列表。 |
| `next_page_token` | `string` | 2 |  | 获取下一页结果的令牌；没有更多结果时为空。 |

**错误：**

- [`PushNotificationNotSupportedError`](#332-error-handling)：该智能体不支持推送通知。
- [`TaskNotFoundError`](#332-error-handling)：任务 ID 不存在或不可访问。

**行为：**

该操作必须返回指定任务的所有活动推送通知配置；对于配置很多的任务，可以支持分页。

#### 3.1.10. 删除推送通知配置（Delete Push Notification Config）

移除某个任务的一条推送通知配置。

**输入：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识符，规则同上。 |
| `task_id` | `string` | 2 | ✅ | 父任务资源 ID。 |
| `id` | `string` | 3 | ✅ | 要删除的配置的资源 ID。 |

**输出：**

- 删除确认（具体形式由实现决定）

**错误：**

- [`PushNotificationNotSupportedError`](#332-error-handling)：该智能体不支持推送通知。
- [`TaskNotFoundError`](#332-error-handling)：任务 ID 不存在。

**行为：**

该操作必须永久删除指定的推送通知配置。删除后不再向所配置的 webhook 发送通知。该操作必须是幂等的——多次删除同一配置效果相同。

#### 3.1.11. 获取扩展 Agent Card（Get Extended Agent Card）

在客户端完成认证后，获取可能更详细版本的 Agent Card。仅当 `AgentCard.capabilities.extendedAgentCard` 为 `true` 时该端点才可用。

**输入：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识符，规则同上。 |

**输出：**

- [`AgentCard`](#441-agentcard)：完整的 Agent Card 对象，可能包含公开名片中没有的额外详情或技能。

**错误：**

- [`UnsupportedOperationError`](#332-error-handling)：该智能体不支持认证扩展名片（见[能力校验](#334-capability-validation)）。
- [`ExtendedAgentCardNotConfiguredError`](#332-error-handling)：智能体声明支持，但未配置扩展 Agent Card。

**行为：**

- **认证：** 客户端必须使用公开 `AgentCard.securitySchemes` 和 `AgentCard.security` 字段中声明的方案之一对请求进行认证。
- **扩展信息：** 该操作可以根据客户端的认证级别返回不同详情，包括公开 Agent Card 中没有的额外技能、能力或配置。
- **名片替换：** 获取扩展名片的客户端，在认证会话期间或名片版本变更之前，应当用从该端点收到的内容替换其缓存的公开 Agent Card。
- **可用性：** 仅当公开 Agent Card 声明 `capabilities.extendedAgentCard: true` 时，该操作才可用。

扩展 Agent Card 的详细安全指南见[第 13.3 节 扩展 Agent Card 访问控制](#133-extended-agent-card-access-control)。

### 3.2. 操作参数对象

本节定义多个操作共用的参数对象。

#### 3.2.1. SendMessageRequest

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识符，规则同前。 |
| `message` | `Message` | 2 | ✅ | 要发送给智能体的消息。 |
| `configuration` | `SendMessageConfiguration` | 3 |  | 发送请求的配置。 |
| `metadata` | `google.protobuf.Struct` | 4 |  | 用于传递附加上下文或参数的灵活键值映射。 |

#### 3.2.2. SendMessageConfiguration

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `accepted_output_modes` | `string[]` | 1 |  | 客户端准备在响应 Part 中接受的媒体类型列表。智能体应当据此调整输出。 |
| `task_push_notification_config` | `TaskPushNotificationConfig` | 2 |  | 智能体发送任务更新推送通知的配置。在 `SendMessage` 请求中携带此配置时，任务 id 应为空。 |
| `history_length` | `int32 (可选)` | 3 |  | 响应中返回的最近历史消息最大数量；语义同前。 |
| `return_immediately` | `bool` | 4 |  | 为 `true` 时，即使处理仍在进行，操作也在创建任务后立即返回。为 `false`（默认）时，操作必须等待任务到达终态（`COMPLETED`、`FAILED`、`CANCELED`、`REJECTED`）或中断态（`INPUT_REQUIRED`、`AUTH_REQUIRED`）后才返回。 |

**执行模式：**

[`SendMessageConfiguration`](#322-sendmessageconfiguration) 中的 `return_immediately` 字段控制操作是立即返回还是等待任务完成。操作默认阻塞：

- **阻塞（`return_immediately: false` 或未设置）：** 操作必须等待任务到达终态（`TASK_STATE_COMPLETED`、`TASK_STATE_FAILED`、`TASK_STATE_CANCELED`、`TASK_STATE_REJECTED`）或中断态（`TASK_STATE_INPUT_REQUIRED`、`TASK_STATE_AUTH_REQUIRED`）后才返回。响应必须包含最新任务状态以及全部产出物和状态信息。这是默认行为。

- **非阻塞（`return_immediately: true`）：** 操作必须在创建任务后立即返回，即使处理仍在进行。返回的任务处于进行中状态（例如 `TASK_STATE_WORKING`、`TASK_STATE_INPUT_REQUIRED`）。调用方有责任通过[查询任务](#313-get-task)轮询更新、通过[订阅任务](#316-subscribe-to-task)订阅，或通过推送通知接收更新。

在以下情况下 `return_immediately` 字段无效：

- 操作直接返回 [`Message`](#414-message) 而非任务时；
- 流式操作（始终实时返回更新）；
- 已配置的推送通知（其运行独立于执行模式）。

#### 3.2.3. Stream Response

<span id="323-stream-response"></span>
<span id="72-messagestream"></span>

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `task` | `Task ⟨oneof payload⟩` | 1 |  | 包含任务当前状态的 Task 对象。 |
| `message` | `Message ⟨oneof payload⟩` | 2 |  | 包含智能体消息的 Message 对象。 |
| `status_update` | `TaskStatusUpdateEvent ⟨oneof payload⟩` | 3 |  | 表示任务状态更新的事件。 |
| `artifact_update` | `TaskArtifactUpdateEvent ⟨oneof payload⟩` | 4 |  | 表示任务产出物更新的事件。 |

该包装器使流式端点能够通过单条响应流返回不同类型的更新，同时保持类型安全。

#### 3.2.4. 历史长度语义

`historyLength` 参数出现在多个操作中，控制响应返回多少任务历史。该参数在所有操作中遵循一致语义：

- **未设置/未定义：** 不限制；服务端返回其默认数量的历史（由实现定义，可能是全部历史）。
- **0：** 不返回历史；应当省略 `history` 字段。
- **> 0：** 最多返回任务历史中最近的这么多条消息。

#### 3.2.5. 元数据（Metadata）

用于在操作中传递附加上下文或参数的灵活键值映射。元数据键必须是字符串，值可以是任意合法 JSON 值。可以使用[扩展](#46-extensions)为特定用例的元数据值赋予强类型。

#### 3.2.6 服务参数（Service Parameters）

一种键值映射，用于传递横向适用的上下文或参数；键为大小写不敏感的字符串，值为大小写敏感的字符串。这些服务参数键值对的传输机制由具体协议绑定定义（例如基于 HTTP 的绑定使用 HTTP 请求头，gRPC 绑定使用 gRPC metadata）。自定义协议绑定必须在其绑定规范中说明服务参数如何传输。

**标准 A2A 服务参数：**

| 名称 | 描述 | 示例值 |
| :--- | :--- | :--- |
| `A2A-Extensions` | 客户端希望在本次请求中使用的扩展 URI 的逗号分隔列表 | `https://example.com/extensions/geolocation/v1,https://standards.org/extensions/citations/v1` |
| `A2A-Version` | 客户端使用的 A2A 协议版本。若该版本不受支持，智能体返回 [`VersionNotSupportedError`](#332-error-handling) | `0.3` |

由于服务参数名可能需要与底层传输协议或基础设施定义的其他参数共存，本规范定义的所有服务参数都以 `a2a-` 为前缀。

### 3.3. 操作语义

#### 3.3.1. 幂等性

- **Get 类操作**（Get Task、List Tasks、Get Extended Agent Card）天然幂等。
- **Send Message** 操作可以是幂等的。智能体可利用 `messageId` 检测重复消息。
- **Cancel Task** 操作是幂等的——多次取消请求效果相同。如果任务已被取消并清除，重复的取消请求可能返回 `TaskNotFoundError`。

#### 3.3.2. 错误处理

所有操作都可能返回以下类别的错误。服务端必须返回恰当的错误，并应当提供可操作的信息以帮助客户端解决问题。

**错误类别与服务端要求：**

- **认证错误：** 凭证无效或缺失
    - 对于认证凭证无效或缺失的请求，服务端必须拒绝。
    - 服务端应当在错误响应中包含认证质询信息。
    - 服务端应当指明需要哪种认证方案。
    - 错误码示例：HTTP `401 Unauthorized`、gRPC `UNAUTHENTICATED`、JSON-RPC 自定义错误。
    - 场景示例：缺少 bearer token、API key 过期、OAuth token 无效。

- **授权错误：** 对所请求操作的权限不足
    - 当已认证客户端缺少所需权限时，服务端必须返回授权错误。
    - 服务端应当指出缺少哪个权限或 scope（同时不泄露客户端无权访问的资源的敏感信息）。
    - 服务端不得揭示客户端无权访问的资源是否存在。
    - 错误码示例：HTTP `403 Forbidden`、gRPC `PERMISSION_DENIED`、JSON-RPC 自定义错误。
    - 场景示例：尝试访问其他用户创建的任务、OAuth scope 不足。

- **校验错误：** 输入参数或消息格式无效
    - 服务端必须在处理前校验所有输入参数。
    - 服务端应当指明哪个/哪些参数校验失败以及原因。
    - 服务端应当给出合法参数值或格式的指引。
    - 错误码示例：HTTP `400 Bad Request`、gRPC `INVALID_ARGUMENT`、JSON-RPC `-32602 Invalid params`。
    - 场景示例：任务 ID 格式无效、缺少必需的消息 Part、不支持的内容类型。

- **资源错误：** 请求的任务不存在或不可访问
    - 当请求的资源不存在或已认证客户端不可访问时，服务端必须返回未找到错误。
    - 服务端不应当区分"不存在"和"未授权"，以防信息泄露。
    - 错误码示例：HTTP `404 Not Found`、gRPC `NOT_FOUND`、JSON-RPC 自定义错误（见 A2A 特定错误）。
    - 场景示例：任务 ID 不存在、任务已被删除、配置未找到。

- **系统错误：** 智能体内部故障或临时不可用
    - 对于临时故障和永久性错误，服务端应当返回恰当的错误码。
    - 服务端可以包含重试指引（例如 HTTP 的 Retry-After 头）。
    - 服务端应当记录系统错误日志以便诊断。
    - 错误码示例：HTTP `500 Internal Server Error` 或 `503 Service Unavailable`、gRPC `INTERNAL` 或 `UNAVAILABLE`、JSON-RPC `-32603 Internal error`。
    - 场景示例：数据库连接失败、下游服务超时、超出限流。

**错误载荷结构：**

无论使用哪种绑定，A2A 协议中的所有错误响应都必须传达以下信息：

1. **错误码（Error Code）：** 错误类型的机器可读标识符（例如字符串码、数字码或协议特定状态）。
2. **错误消息（Error Message）：** 错误的人类可读描述。
3. **错误详情（Error Details，可选）：** 提供额外结构化错误信息的对象数组。数组中的每个对象必须包含一个 `@type` 键以标识对象类型（使用 [ProtoJSON `Any` 表示](https://protobuf.dev/programming-guides/json/)）。适用时应当使用 [`google.rpc` 错误模型](https://cloud.google.com/apis/design/errors#error_model)中的已知类型（例如 `ErrorInfo`、`BadRequest`）。错误详情可用于：
    - 受影响的字段或参数；
    - 上下文信息（例如任务 ID、时间戳）；
    - 解决建议。

协议绑定必须将这些元素映射到其原生错误表示，同时保持语义。具体错误格式示例见各绑定章节：[JSON-RPC 错误处理](#95-error-handling)、[gRPC 错误处理](#106-error-handling)、[HTTP/REST 错误处理](#116-error-handling)。

**A2A 特定错误：**

| 错误名 | 描述 |
| :--- | :--- |
| `TaskNotFoundError` | 指定的任务 ID 不对应任何存在或可访问的任务。它可能无效、已过期，或已完成并被清除。 |
| `TaskNotCancelableError` | 试图取消一个不处于可取消状态的任务（例如已到达 `TASK_STATE_COMPLETED`、`TASK_STATE_FAILED`、`TASK_STATE_CANCELED`、`TASK_STATE_REJECTED` 等终态）。 |
| `PushNotificationNotSupportedError` | 客户端尝试使用推送通知功能，但服务端智能体不支持（即 `AgentCard.capabilities.pushNotifications` 为 `false`）。 |
| `UnsupportedOperationError` | 本服务端智能体实现不支持所请求的操作或其某个特定方面。 |
| `ContentTypeNotSupportedError` | 请求消息 Part 中提供的、或为某个 Artifact 隐含的媒体类型，不被智能体或被调用的具体技能支持。 |
| `InvalidAgentResponseError` | 智能体返回的响应不符合当前方法的规范。 |
| `ExtendedAgentCardNotConfiguredError` | 当所请求操作需要扩展 Agent Card 时，智能体未配置扩展名片。 |
| `ExtensionSupportRequiredError` | 服务端要求使用 Agent Card 中标记为 `required: true` 的扩展，但客户端未在请求中声明支持。 |
| `VersionNotSupportedError` | 智能体不支持请求中（通过 `A2A-Version` 服务参数）指定的 A2A 协议版本。 |

#### 3.3.3. 异步处理

A2A 操作为异步任务执行而设计。操作立即返回 [`Task`](#411-task) 或 [`Message`](#414-message) 对象；返回 Task 时，处理在后台继续。客户端通过轮询、流式或推送通知获取任务更新（见[第 3.5 节](#35-task-update-delivery-mechanisms)）。智能体可以接受针对非终态任务的额外消息，以实现多轮交互（见[第 3.4 节](#34-multi-turn-interactions)）。

#### 3.3.4. 能力校验

智能体在其 [`AgentCard`](#441-agentcard) 中声明可选能力。当客户端尝试使用需要某项能力、而 Agent Card 未声明支持的操作或功能时，智能体必须返回恰当的错误响应：

- **推送通知：** 若 `AgentCard.capabilities.pushNotifications` 为 `false` 或不存在，与推送通知配置相关的操作（创建、查询、列出、删除）必须返回 [`PushNotificationNotSupportedError`](#332-error-handling)。
- **流式：** 若 `AgentCard.capabilities.streaming` 为 `false` 或不存在，尝试使用 `SendStreamingMessage` 或 `SubscribeToTask` 操作必须返回 [`UnsupportedOperationError`](#332-error-handling)。
- **扩展 Agent Card：** 若 `AgentCard.capabilities.extendedAgentCard` 为 `false` 或不存在，调用 Get Extended Agent Card 操作必须返回 [`UnsupportedOperationError`](#332-error-handling)。若智能体声明支持但未配置扩展名片，则必须返回 [`ExtendedAgentCardNotConfiguredError`](#332-error-handling)。
- **扩展：** 当服务端要求使用 Agent Card 中标记为 `required: true` 的扩展而客户端未声明支持时，智能体必须返回 [`ExtensionSupportRequiredError`](#332-error-handling)。

客户端在尝试需要可选能力的操作前，应当通过检查 Agent Card 来校验能力支持。

### 3.4. 多轮交互

A2A 协议通过上下文标识符和任务引用来支持多轮对话，使智能体能够在多次交互间保持对话连续性。

#### 3.4.1. 上下文标识符语义

`contextId` 是在逻辑上对多个相关 [`Task`](#411-task) 和 [`Message`](#414-message) 对象分组的标识符，为一系列交互提供连续性。

**生成与分配：**

- 处理不包含 `contextId` 字段的 [`Message`](#414-message) 时，智能体可以生成新的 `contextId`。
- 若智能体生成新的 `contextId`，必须将其包含在响应中（[`Task`](#411-task) 或 [`Message`](#414-message)）。
- 智能体可以接受并保留客户端提供的 `contextId` 值。
- 若智能体无法接受客户端提供的 `contextId`，必须返回错误拒绝请求，且不得在响应中生成新的 `contextId`。
- 除非客户端理解服务端将如何处理该 `contextId`，否则不应当向服务端提供客户端自行生成的 `contextId`。
- 客户端应当将服务端生成的 `contextId` 值视为不透明标识符。

**分组与作用域：**

- `contextId` 在逻辑上把属于同一会话上下文的多个 [`Task`](#411-task) 和 [`Message`](#414-message) 对象分组。
- 具有相同 `contextId` 的所有任务和消息应当被视为同一会话的一部分。
- 智能体可以使用 `contextId` 在多次交互间维护内部状态、对话历史或 LLM 上下文。
- 智能体可以实施上下文过期或清理策略，并应当记录这些策略。

#### 3.4.2. 任务标识符语义

`taskId` 是 [`Task`](#411-task) 对象的唯一标识符，表示具有定义生命周期的有状态工作单元。

**生成与分配：**

- 响应 [`Message`](#414-message) 创建新任务时，任务 ID 由服务端生成。
- 智能体必须为每个创建的新任务生成唯一的 `taskId`。
- 生成的 `taskId` 必须包含在返回给客户端的 [`Task`](#411-task) 对象中。
- 客户端在 [`Message`](#414-message) 中包含 `taskId` 时，它必须引用一个已存在的任务。
- 若提供的 `taskId` 不对应已有任务，智能体必须返回 [`TaskNotFoundError`](#332-error-handling)。
- **不支持**使用客户端提供的 `taskId` 来创建新任务。

#### 3.4.3. 多轮对话模式

A2A 协议支持多种多轮交互模式：

**上下文连续性：**

- [`Task`](#411-task) 对象通过 `contextId` 字段维护对话上下文。
- 客户端可以在后续消息中包含 `contextId`，以表示延续先前的交互。
- 客户端可以使用 `taskId`（带或不带 `contextId`）来继续或细化某个特定任务。
- 客户端可以使用不带 `taskId` 的 `contextId`，在已有对话上下文中启动新任务。
- 若只提供了 `taskId`，智能体必须从该任务推断 `contextId`。
- 对于 `contextId` 与 `taskId` 不匹配的消息（即提供的 `contextId` 与被引用 [`Task`](#411-task) 的 `contextId` 不同），智能体必须拒绝。

**需要输入状态：**

- 智能体可以在处理过程中通过将任务转换到 `input-required` 状态来请求额外输入。
- 客户端通过发送带有相同 `taskId` 和 `contextId` 的新消息来继续交互。

**跟进消息：**

- 客户端可以发送带 `taskId` 引用的额外消息，以继续或细化已有任务。
- 客户端应当使用 [`Message`](#414-message) 中的 `referenceTaskIds` 字段显式引用相关任务。
- 智能体应当利用被引用的任务来理解跟进请求的上下文和意图。

**上下文继承：**

- 在同一 `contextId` 内创建的新任务可以继承先前交互的上下文。
- 智能体应当利用共享的 `contextId` 提供与上下文相关的响应。

### 3.5. 任务更新投递机制

A2A 协议为客户端接收任务进度和完成更新提供三种互补机制。

#### 3.5.1. 更新机制概览

**轮询（Get Task）：**

- 客户端定期调用 Get Task（[第 3.1.3 节](#313-get-task)）检查任务状态。
- 实现简单，适用于所有协议绑定。
- 延迟较高，可能产生不必要的请求。
- 最适合：简单集成、更新不频繁、客户端位于严格防火墙之后的场景。

**流式（Streaming）：**

- 事件发生时实时投递。
- 操作：Send Streaming Message（[第 3.1.2 节](#312-send-streaming-message)）和 Subscribe to Task（[第 3.1.6 节](#316-subscribe-to-task)）。
- 延迟低，对频繁更新效率高。
- 需要持久连接支持。
- 最适合：交互式应用、实时仪表盘、实时进度监控。
- 需要 `AgentCard.capabilities.streaming` 为 `true`。

**推送通知（WebHook）：**

- 任务状态变化时，智能体向客户端注册的端点发送 HTTP POST 请求。
- 客户端无需维护持久连接。
- 异步投递，客户端必须可通过 HTTP 访问。
- 最适合：服务端到服务端集成、长时运行任务、事件驱动架构。
- 操作：创建（[第 3.1.7 节](#317-create-push-notification-config)）、查询（[第 3.1.8 节](#318-get-push-notification-config)）、列出（[第 3.1.9 节](#319-list-push-notification-configs)）、删除（[第 3.1.10 节](#3110-delete-push-notification-config)）。
- 事件类型：TaskStatusUpdateEvent（[第 4.2.1 节](#421-taskstatusupdateevent)）、TaskArtifactUpdateEvent（[第 4.2.2 节](#422-taskartifactupdateevent)）、WebHook 载荷（[第 4.3 节](#43-push-notification-objects)）。
- 需要 `AgentCard.capabilities.pushNotifications` 为 `true`。
- 无论智能体使用哪种协议绑定，WebHook 调用都使用普通 HTTP 以及 HTTP 协议绑定中定义的 JSON 载荷。

#### 3.5.2. 流式事件投递

**事件顺序：**

所有实现都必须按事件生成顺序投递。无论使用哪种协议绑定，传输过程中都不得重排事件。

**每个任务的多条流：**

智能体可以为同一任务向一个或多个客户端提供多条并发流。这允许多个客户端（或同一客户端的多条连接）独立订阅并接收任务进度更新。

当一个任务存在多条活动流时：

- 事件必须广播到该任务的所有活动流；
- 每条流必须以相同顺序接收相同事件；
- 关闭其中一条流不得影响同一任务的其他活动流。

- 任务生命周期独立于任何单条流的生命周期。

该能力支持如下场景：

- 多名团队成员监控同一个长时运行任务；
- 客户端在网络中断后通过打开新流重连任务；
- 不同应用或仪表盘展示同一任务的实时更新。

#### 3.5.3. 推送通知投递

推送通知通过向客户端注册的 webhook 端点发送 HTTP POST 来投递。投递语义和可靠性保证在[第 4.3 节](#43-push-notification-objects)定义。

### 3.6 版本管理

使用中的 A2A 协议具体版本由对应规范版本的 `Major.Minor`（主.次）元素标识（例如 `1.0`）。规范使用的补丁版本号不影响协议兼容性。请求、响应和 Agent Card 中不应当使用补丁版本号，客户端与服务端协商协议版本时也不得考虑补丁号。

#### 3.6.1 客户端职责

客户端必须在每个请求中发送 `A2A-Version` 头，以便在智能体升级到新版本后保持兼容（0.3 客户端除外——请求头为空时按 0.3 处理）。发送 `A2A-Version` 头还能让智能体了解生态中的版本使用情况，为原地版本升级的风险评估提供参考。

**带版本头的 HTTP GET 请求示例：**

```http
GET /tasks/task-123 HTTP/1.1
Host: agent.example.com
A2A-Version: 1.0
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Accept: application/json
```

客户端可以用请求参数而非请求头的方式提供 `A2A-Version`。

**带版本请求参数的 HTTP GET 示例：**

```http
GET /tasks/task-123?A2A-Version=1.0 HTTP/1.1
Host: agent.example.com
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Accept: application/json
```

#### 3.6.2 服务端职责

智能体必须按所请求 `A2A-Version`（匹配 `Major.Minor`）的语义处理请求。若该接口不支持此版本，智能体必须返回 [`VersionNotSupportedError`](#332-error-handling)。

智能体必须将空值解释为 0.3 版本。

智能体可以在相同或不同 URL 下，为同一传输暴露多个不同版本的接口。

#### 3.6.3 工具支持

实现 A2A 协议的工具库和 SDK 必须提供机制帮助客户端管理协议版本，例如协商所使用的传输和协议版本。需要协议最新特性的客户端智能体，应配置为请求特定版本，并避免自动回退到旧版本，以防功能被静默削减。

### 3.7 消息与产出物

在 A2A 协议中，消息和产出物用途不同。A2A 定义的核心交互模型是：客户端发送消息以发起一个任务，该任务产生一个或多个产出物。

消息扮演若干关键角色：

- **任务发起：** 客户端向智能体发送消息以发起新任务。
- **澄清消息：** 智能体可在发起任务前向客户端回发消息请求澄清。
- **状态消息：** 智能体将消息附加到状态更新事件上，告知客户端任务进度、请求额外输入或提供信息性更新。
- **任务交互：** 客户端发送消息，为进行中的任务提供额外输入或指令。

消息不应用于交付任务输出。结果应通过与任务关联的 Artifact 返回。这种分离清晰区分了通信（消息）与数据输出（产出物）。

任务历史字段包含任务执行期间交换的消息。但并不保证所有消息都持久化在任务历史中；例如瞬时信息消息可能不被存储。任务创建之前交换的消息也可能不存入任务历史。由智能体决定哪些消息持久化到任务历史。

使用流式获取任务更新的客户端，在断开后重连时可能收不到全部状态更新消息。不得将消息视为关键信息的可靠投递机制。

智能体可以选择将所有包含重要信息的消息持久化到任务历史，以确保客户端稍后可取。但除非通过带外协商约定，客户端不得依赖此行为。

## 4. 协议数据模型

A2A 协议使用 Protocol Buffers 定义规范化数据模型。所有协议绑定必须提供功能等价的这些数据结构表示。

### 4.1. 核心对象

<a id="Task"></a>

#### 4.1.1. Task

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `id` | `string` | 1 | ✅ | 任务的唯一标识符（例如 UUID），新任务由服务端生成。 |
| `context_id` | `string` | 2 |  | 交互集合（任务和消息）的上下文唯一标识符（例如 UUID）。 |
| `status` | `TaskStatus` | 3 | ✅ | 任务的当前状态，包含 `state` 和一条 `message`。 |
| `artifacts` | `Artifact[]` | 4 |  | 任务的一组输出产出物。 |
| `history` | `Message[]` | 5 |  | 任务的交互历史。 |
| `metadata` | `google.protobuf.Struct` | 6 |  | 用于存储任务自定义元数据的键值对象。 |

<a id="TaskStatus"></a>

#### 4.1.2. TaskStatus

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `state` | `TaskState` | 1 | ✅ | 任务的当前状态。 |
| `message` | `Message` | 2 |  | 与该状态关联的消息。 |
| `timestamp` | `google.protobuf.Timestamp` | 3 |  | 记录该状态时的 ISO 8601 时间戳。例如 `"2023-10-27T10:00:00Z"`。 |

<a id="TaskState"></a>

#### 4.1.3. TaskState

| 值 | 数值 | 说明 |
| :--- | :-- | :--- |
| `TASK_STATE_UNSPECIFIED` | 0 | 任务处于未知或不确定状态。 |
| `TASK_STATE_SUBMITTED` | 1 | 表示任务已成功提交并被确认。 |
| `TASK_STATE_WORKING` | 2 | 表示智能体正在积极处理任务。 |
| `TASK_STATE_COMPLETED` | 3 | 表示任务已成功完成。终态。 |
| `TASK_STATE_FAILED` | 4 | 表示任务以错误结束。终态。 |
| `TASK_STATE_CANCELED` | 5 | 表示任务在完成前被取消。终态。 |
| `TASK_STATE_INPUT_REQUIRED` | 6 | 表示智能体需要额外的用户输入才能继续。中断态。 |
| `TASK_STATE_REJECTED` | 7 | 表示智能体决定不执行该任务。可在最初创建任务时、或之后智能体判断无法/不愿继续时作出。终态。 |
| `TASK_STATE_AUTH_REQUIRED` | 8 | 表示需要认证才能继续。中断态。 |

<a id="Message"></a>

#### 4.1.4. Message

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `message_id` | `string` | 1 | ✅ | 消息的唯一标识符（例如 UUID），由消息创建者生成。 |
| `context_id` | `string` | 2 |  | 可选。消息的上下文 id。设置后消息将关联到给定上下文。 |
| `task_id` | `string` | 3 |  | 可选。消息的任务 id。设置后消息将关联到给定任务。 |
| `role` | `Role` | 4 | ✅ | 标识消息发送方。 |
| `parts` | `Part[]` | 5 | ✅ | Parts 是消息内容的容器。 |
| `metadata` | `google.protobuf.Struct` | 6 |  | 可选。随消息提供的任意元数据。 |
| `extensions` | `string[]` | 7 |  | 存在于本消息或为本消息贡献的扩展 URI。 |
| `reference_task_ids` | `string[]` | 8 |  | 本消息为获取额外上下文而引用的任务 ID 列表。 |

<a id="Role"></a>

#### 4.1.5. Role

| 值 | 数值 | 说明 |
| :--- | :-- | :--- |
| `ROLE_UNSPECIFIED` | 0 | 角色未指定。 |
| `ROLE_USER` | 1 | 消息由客户端发往服务端。 |
| `ROLE_AGENT` | 2 | 消息由服务端发往客户端。 |

<a id="Part"></a>

#### 4.1.6. Part

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `text` | `string ⟨oneof content⟩` | 1 |  | `text` 部分的字符串内容。 |
| `raw` | `bytes ⟨oneof content⟩` | 2 |  | 文件的原始字节内容。JSON 序列化时编码为 base64 字符串。 |
| `url` | `string ⟨oneof content⟩` | 3 |  | 指向文件内容的 `url`。 |
| `data` | `google.protobuf.Value ⟨oneof content⟩` | 4 |  | 作为 JSON 值的任意结构化 `data`（对象、数组、字符串、数字、布尔或 null）。 |
| `metadata` | `google.protobuf.Struct` | 5 |  | 可选。与该 Part 关联的元数据。 |
| `filename` | `string` | 6 |  | 可选的文件名（例如 `"document.pdf"`）。 |
| `media_type` | `string` | 7 |  | Part 内容的媒体类型（MIME 类型），例如 `"text/plain"`、`"application/json"`、`"image/png"`。所有 Part 类型都可用。 |

<a id="Artifact"></a>

#### 4.1.7. Artifact

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `artifact_id` | `string` | 1 | ✅ | 产出物的唯一标识符（例如 UUID），在同一任务内必须唯一。 |
| `name` | `string` | 2 |  | 产出物的人类可读名称。 |
| `description` | `string` | 3 |  | 可选。产出物的人类可读描述。 |
| `parts` | `Part[]` | 4 | ✅ | 产出物内容，至少包含一个 Part。 |
| `metadata` | `google.protobuf.Struct` | 5 |  | 可选。随产出物包含的元数据。 |
| `extensions` | `string[]` | 6 |  | 存在于本产出物或为本产出物贡献的扩展 URI。 |

### 4.2. 流式事件

<a id="TaskStatusUpdateEvent"></a>

#### 4.2.1. TaskStatusUpdateEvent

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `task_id` | `string` | 1 | ✅ | 发生变化的任务 ID。 |
| `context_id` | `string` | 2 | ✅ | 该任务所属上下文的 ID。 |
| `status` | `TaskStatus` | 3 | ✅ | 任务的新状态。 |
| `metadata` | `google.protobuf.Struct` | 4 |  | 可选。与任务更新关联的元数据。 |

<a id="TaskArtifactUpdateEvent"></a>

#### 4.2.2. TaskArtifactUpdateEvent

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `task_id` | `string` | 1 | ✅ | 该产出物所属任务的 ID。 |
| `context_id` | `string` | 2 | ✅ | 该任务所属上下文的 ID。 |
| `artifact` | `Artifact` | 3 | ✅ | 被生成或更新的产出物。 |
| `append` | `bool` | 4 |  | 为 true 时，该产出物内容应追加到先前发送的同 ID 产出物之后。 |
| `last_chunk` | `bool` | 5 |  | 为 true 时，表示这是该产出物的最后一块。 |
| `metadata` | `google.protobuf.Struct` | 6 |  | 可选。与产出物更新关联的元数据。 |

### 4.3. 推送通知对象

<a id="TaskPushNotificationConfig"></a>

#### 4.3.1. TaskPushNotificationConfig

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识符，规则同前。 |
| `id` | `string` | 2 |  | 推送通知配置详情。该配置的唯一标识符（例如 UUID）。 |
| `task_id` | `string` | 3 |  | 该配置关联的任务 ID。 |
| `url` | `string` | 4 | ✅ | 通知应发送到的 URL。 |
| `token` | `string` | 5 |  | 对该任务或会话唯一的令牌。 |
| `authentication` | `AuthenticationInfo` | 6 |  | 发送通知所需的认证信息。 |

<a id="PushNotificationAuthenticationInfo"></a>

#### 4.3.2. AuthenticationInfo

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `scheme` | `string` | 1 | ✅ | 来自 [IANA 注册表](https://www.iana.org/assignments/http-authschemes/)的 HTTP 认证方案。例如 `Bearer`、`Basic`、`Digest`。方案名按 [RFC 9110 第 11.1 节](https://www.rfc-editor.org/rfc/rfc9110#section-11.1)大小写不敏感。 |
| `credentials` | `string` | 2 |  | 推送通知凭证。格式取决于方案（例如 Bearer 方案为 token）。 |

#### 4.3.3. 推送通知载荷

任务更新发生时，智能体向配置的 webhook URL 发送 HTTP POST 请求。载荷使用与流式操作相同的 [`StreamResponse`](#323-stream-response) 格式，使推送通知能投递与实时流相同的事件类型。

**请求格式：**

```http
POST {webhook_url}
Authorization: {authentication_scheme} {credentials}
Content-Type: application/a2a+json

{
  /* StreamResponse object - one of: */
  "task": { /* Task object */ },
  "message": { /* Message object */ },
  "statusUpdate": { /* TaskStatusUpdateEvent object */ },
  "artifactUpdate": { /* TaskArtifactUpdateEvent object */ }
}
```

**载荷结构：**

webhook 载荷是一个 [`StreamResponse`](#323-stream-response) 对象，恰好包含以下之一：

- **task**：带当前任务状态的 [`Task`](#411-task) 对象；
- **message**：包含消息响应的 [`Message`](#414-message) 对象；
- **statusUpdate**：表示状态变化的 [`TaskStatusUpdateEvent`](#421-taskstatusupdateevent)；
- **artifactUpdate**：表示产出物更新的 [`TaskArtifactUpdateEvent`](#422-taskartifactupdateevent)。

**认证：**

智能体必须按 [`TaskPushNotificationConfig.authentication`](#432-authenticationinfo) 字段的规定，在请求头中包含认证凭证。格式遵循标准 HTTP 认证模式（Bearer token、Basic auth 等）。

**客户端职责：**

- 客户端必须以 HTTP 2xx 状态码响应以确认成功接收；
- 由于可能重复投递，客户端应当幂等地处理通知；
- 客户端必须校验任务 ID 与预期任务匹配；
- 客户端应当实施适当的安全措施以验证通知来源。

**服务端保证：**

- 对于每个配置的 webhook，智能体必须至少尝试投递一次；
- 对于失败的投递，智能体可以实现带指数退避的重试逻辑；
- 智能体应当为 webhook 请求设置合理超时（建议 10–30 秒）；
- 在连续失败达到配置次数后，智能体可以停止尝试投递。

推送通知的详细安全指南见[第 13.2 节 推送通知安全](#132-push-notification-security)。

### 4.4. 智能体发现对象

<a id="AgentCard"></a>

#### 4.4.1. AgentCard

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `name` | `string` | 1 | ✅ | 智能体的人类可读名称。例如 `"Recipe Agent"`。 |
| `description` | `string` | 2 | ✅ | 智能体的人类可读描述，帮助用户和其他智能体理解其用途。例如"帮助用户处理食谱和烹饪的智能体"。 |
| `supported_interfaces` | `AgentInterface[]` | 3 | ✅ | 有序的支持接口列表，第一项为首选。 |
| `provider` | `AgentProvider` | 4 |  | 智能体的服务提供者。 |
| `version` | `string` | 5 | ✅ | 智能体版本。例如 `"1.0.0"`。 |
| `documentation_url` | `string (可选)` | 6 |  | 提供智能体额外文档的 URL。 |
| `capabilities` | `AgentCapabilities` | 7 | ✅ | 智能体支持的 A2A 能力集合。 |
| `security_schemes` | `map<string, SecurityScheme>` | 8 |  | 与该智能体认证所用的安全方案详情。 |
| `security_requirements` | `SecurityRequirement[]` | 9 |  | 联系该智能体的安全要求。 |
| `default_input_modes` | `string[]` | 10 | ✅ | 智能体跨所有技能支持的交互模态集合，可被单个技能覆盖。以媒体类型定义。 |
| `default_output_modes` | `string[]` | 11 | ✅ | 该智能体支持作为输出的媒体类型。 |
| `skills` | `AgentSkill[]` | 12 | ✅ | 技能表示智能体的能力。它主要是描述性概念，代表智能体较可能成功完成的一组更聚焦的行为。 |
| `signatures` | `AgentCardSignature[]` | 13 |  | 为该 `AgentCard` 计算的 JSON Web 签名。 |
| `icon_url` | `string (可选)` | 14 |  | 可选。智能体图标的 URL。 |

<a id="AgentProvider"></a>

#### 4.4.2. AgentProvider

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `url` | `string` | 1 | ✅ | 智能体提供者网站或相关文档的 URL。例如 `"https://ai.google.dev"`。 |
| `organization` | `string` | 2 | ✅ | 智能体提供者的组织名称。例如 `"Google"`。 |

<a id="AgentCapabilities"></a>

#### 4.4.3. AgentCapabilities

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `streaming` | `bool (可选)` | 1 |  | 表示智能体是否支持流式响应。 |
| `push_notifications` | `bool (可选)` | 2 |  | 表示智能体是否支持发送推送通知以异步更新任务。 |
| `extensions` | `AgentExtension[]` | 3 |  | 智能体支持的协议扩展列表。 |
| `extended_agent_card` | `bool (可选)` | 4 |  | 表示智能体是否支持在认证后提供扩展 Agent Card。 |

#### 4.4.4. AgentExtension

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `uri` | `string` | 1 |  | 标识该扩展的唯一 URI。 |
| `description` | `string` | 2 |  | 该智能体如何使用此扩展的人类可读描述。 |
| `required` | `bool` | 3 |  | 为 true 时，客户端必须理解并遵守该扩展的要求。 |
| `params` | `google.protobuf.Struct` | 4 |  | 可选。扩展特定的配置参数。 |

<a id="AgentSkill"></a>

#### 4.4.5. AgentSkill

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `id` | `string` | 1 | ✅ | 智能体技能的唯一标识符。 |
| `name` | `string` | 2 | ✅ | 技能的人类可读名称。 |
| `description` | `string` | 3 | ✅ | 技能的详细描述。 |
| `tags` | `string[]` | 4 | ✅ | 描述技能能力的一组关键词。 |
| `examples` | `string[]` | 5 |  | 该技能可处理的示例提示或场景。 |
| `input_modes` | `string[]` | 6 |  | 该技能支持的输入媒体类型集合，覆盖智能体默认值。 |
| `output_modes` | `string[]` | 7 |  | 该技能支持的输出媒体类型集合，覆盖智能体默认值。 |
| `security_requirements` | `SecurityRequirement[]` | 8 |  | 该技能所需的安全方案。 |

<a id="AgentInterface"></a>

#### 4.4.6. AgentInterface

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `url` | `string` | 1 | ✅ | 该接口可用的 URL 或地址。对于基于 HTTP 的传输，生产环境必须是合法的绝对 HTTPS URL；对于 gRPC，地址格式应为 `"hostname:port"`。例如 `"https://api.example.com/a2a/v1"`、`"grpc.example.com:443"`。 |
| `protocol_binding` | `string` | 2 | ✅ | 该 URL 支持的协议绑定。这是开放形式的字符串，便于扩展其他绑定。官方核心支持 `JSONRPC`、`GRPC` 和 `HTTP+JSON`。 |
| `tenant` | `string` | 3 |  | 可选。当单个 A2A 端点后服务多个智能体/租户时，用于将请求路由到特定智能体或租户的不透明字符串。设置后，客户端发送到该接口的所有请求消息的 `tenant` 字段都必须包含此值。服务端负责解释该值并据此路由；协议不定义其格式或语义。 |
| `protocol_version` | `string` | 4 | ✅ | 该接口暴露的 A2A 协议版本。每个主版本使用其最新支持的次版本。例如 `"0.3"`、`"1.0"`。 |

<a id="AgentCardSignature"></a>

#### 4.4.7. AgentCardSignature

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `protected` | `string` | 1 | ✅ | 签名的受保护 JWS 头。始终是 base64url 编码的 JSON 对象。 |
| `signature` | `string` | 2 | ✅ | 计算得到的签名，base64url 编码。 |
| `header` | `google.protobuf.Struct` | 3 |  | 未受保护的 JWS 头值。 |

### 4.5. 安全对象

<a id="Security"></a>
<a id="SecurityScheme"></a>

#### 4.5.1. SecurityScheme

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `api_key_security_scheme` | `APIKeySecurityScheme ⟨oneof scheme⟩` | 1 |  | 基于 API key 的认证。 |
| `http_auth_security_scheme` | `HTTPAuthSecurityScheme ⟨oneof scheme⟩` | 2 |  | HTTP 认证（Basic、Bearer 等）。 |
| `oauth2_security_scheme` | `OAuth2SecurityScheme ⟨oneof scheme⟩` | 3 |  | OAuth 2.0 认证。 |
| `open_id_connect_security_scheme` | `OpenIdConnectSecurityScheme ⟨oneof scheme⟩` | 4 |  | OpenID Connect 认证。 |
| `mtls_security_scheme` | `MutualTlsSecurityScheme ⟨oneof scheme⟩` | 5 |  | 双向 TLS 认证。 |

<a id="APIKeySecurityScheme"></a>

#### 4.5.2. APIKeySecurityScheme

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `description` | `string` | 1 |  | 该安全方案的可选描述。 |
| `location` | `string` | 2 | ✅ | API key 的位置。合法值为 `"query"`、`"header"` 或 `"cookie"`。 |
| `name` | `string` | 3 | ✅ | 要使用的请求头、查询参数或 cookie 参数的名称。 |

<a id="HTTPAuthSecurityScheme"></a>

#### 4.5.3. HTTPAuthSecurityScheme

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `description` | `string` | 1 |  | 可选描述。 |
| `scheme` | `string` | 2 | ✅ | Authorization 头中使用的 HTTP 认证方案名，定义见 RFC7235（例如 `"Bearer"`）。该值应注册在 IANA 认证方案注册表中。 |
| `bearer_format` | `string` | 3 |  | 向客户端提示 bearer token 的格式（例如 `"JWT"`），主要用于文档。 |

<a id="OAuth2SecurityScheme"></a>

#### 4.5.4. OAuth2SecurityScheme

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `description` | `string` | 1 |  | 可选描述。 |
| `flows` | `OAuthFlows` | 2 | ✅ | 包含所支持 OAuth 2.0 流程配置信息的对象。 |
| `oauth2_metadata_url` | `string` | 3 |  | OAuth2 授权服务器元数据的 URL [RFC 8414](https://datatracker.ietf.org/doc/html/rfc8414)。必须使用 TLS。 |

<a id="OpenIdConnectSecurityScheme"></a>

#### 4.5.5. OpenIdConnectSecurityScheme

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `description` | `string` | 1 |  | 可选描述。 |
| `open_id_connect_url` | `string` | 2 | ✅ | OIDC 提供者元数据的 [OpenID Connect Discovery URL](https://openid.net/specs/openid-connect-discovery-1_0.html)。 |

<a id="MutualTlsSecurityScheme"></a>

#### 4.5.6. MutualTlsSecurityScheme

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `description` | `string` | 1 |  | 可选描述。 |

<a id="OAuthFlows"></a>

#### 4.5.7. OAuthFlows

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `authorization_code` | `AuthorizationCodeOAuthFlow ⟨oneof flow⟩` | 1 |  | OAuth 授权码流程配置。 |
| `client_credentials` | `ClientCredentialsOAuthFlow ⟨oneof flow⟩` | 2 |  | OAuth 客户端凭证流程配置。 |
| `implicit` | `ImplicitOAuthFlow ⟨oneof flow⟩` | 3 |  | 已废弃：请改用授权码 + PKCE。 |
| `password` | `PasswordOAuthFlow ⟨oneof flow⟩` | 4 |  | 已废弃：请改用授权码 + PKCE 或设备码流程。 |
| `device_code` | `DeviceCodeOAuthFlow ⟨oneof flow⟩` | 5 |  | OAuth 设备码流程配置。 |

<a id="AuthorizationCodeOAuthFlow"></a>

#### 4.5.8. AuthorizationCodeOAuthFlow

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `authorization_url` | `string` | 1 | ✅ | 该流程使用的授权 URL。 |
| `token_url` | `string` | 2 | ✅ | 该流程使用的令牌 URL。 |
| `refresh_url` | `string` | 3 |  | 用于获取刷新令牌的 URL。 |
| `scopes` | `map<string, string>` | 4 | ✅ | OAuth2 安全方案可用的 scope。 |
| `pkce_required` | `bool` | 5 |  | 表示该流程是否需要 PKCE（RFC 7636）。公共客户端应始终使用 PKCE，并推荐所有客户端使用。 |

<a id="ClientCredentialsOAuthFlow"></a>

#### 4.5.9. ClientCredentialsOAuthFlow

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `token_url` | `string` | 1 | ✅ | 该流程使用的令牌 URL。 |
| `refresh_url` | `string` | 2 |  | 获取刷新令牌的 URL。 |
| `scopes` | `map<string, string>` | 3 | ✅ | 可用 scope。 |

<a id="DeviceCodeOAuthFlow"></a>

#### 4.5.10. DeviceCodeOAuthFlow

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `device_authorization_url` | `string` | 1 | ✅ | 设备授权端点 URL。 |
| `token_url` | `string` | 2 | ✅ | 令牌 URL。 |
| `refresh_url` | `string` | 3 |  | 获取刷新令牌的 URL。 |
| `scopes` | `map<string, string>` | 4 | ✅ | 可用 scope。 |

### 4.6. 扩展

A2A 协议支持扩展，以便在保持向后兼容和互操作性的同时，提供核心规范之外的额外功能或数据。扩展使智能体能够声明额外能力（例如协议增强或厂商特定特性），与不支持特定扩展的客户端保持兼容，在不修改核心协议的情况下通过实验性或领域特定特性促进创新，并为社区开发的特性成为核心规范的一部分提供标准化路径。

#### 4.6.1. 扩展声明

智能体在 [`AgentCard`](#441-agentcard) 中使用 `extensions` 字段声明其支持的扩展，该字段是 [`AgentExtension`](#444-agentextension) 对象数组。

*示例：智能体在 Agent Card 中声明扩展支持：*

```json
{
  "name": "Research Assistant Agent",
  "description": "AI agent for academic research and fact-checking",
  "supportedInterfaces": [
    {
      "url": "https://research-agent.example.com/a2a/v1",
      "protocolBinding": "HTTP+JSON",
      "protocolVersion": "0.3",
    }
  ],
  "capabilities": {
    "streaming": false,
    "pushNotifications": false,
    "extensions": [
      {
        "uri": "https://standards.org/extensions/citations/v1",
        "description": "Provides citation formatting and source verification",
        "required": false
      },
      {
        "uri": "https://example.com/extensions/geolocation/v1",
        "description": "Location-based search capabilities",
        "required": false
      }
    ]
  },
  "defaultInputModes": ["text/plain"],
  "defaultOutputModes": ["text/plain"],
  "skills": [
    {
      "id": "academic-research",
      "name": "Academic Research Assistant",
      "description": "Provides research assistance with citations and source verification",
      "tags": ["research", "citations", "academic"],
      "examples": ["Find peer-reviewed articles on climate change"],
      "inputModes": ["text/plain"],
      "outputModes": ["text/plain"]
    }
  ]
}
```

客户端通过特定绑定的机制（如 HTTP 头、gRPC metadata 或 JSON-RPC 请求参数）表明希望启用特定扩展，这些机制标识其在交互期间希望使用的扩展标识符。

*示例：HTTP 客户端使用请求头启用扩展：*

```http
POST /message:send HTTP/1.1
Host: agent.example.com
Content-Type: application/a2a+json
Authorization: Bearer token
A2A-Extensions: https://example.com/extensions/geolocation/v1,https://standards.org/extensions/citations/v1

{
  "message": {
    "role": "ROLE_USER",
    "parts": [{"text": "Find restaurants near me"}],
    "extensions": ["https://example.com/extensions/geolocation/v1"],
    "metadata": {
      "https://example.com/extensions/geolocation/v1": {
        "latitude": 37.7749,
        "longitude": -122.4194
      }
    }
  }
}
```

#### 4.6.2. 扩展点

扩展可以在若干定义良好的扩展点集成到 A2A 协议中：

**消息扩展：**

消息可以被扩展，使客户端能够为所发送消息提供额外的强类型上下文或参数；也可以扩展 TaskStatus 消息，以包含关于任务进度的额外信息。

*示例：使用 extensions 和 metadata 数组的位置扩展：*

```json
{
  "role": "ROLE_USER",
  "parts": [
    {"text": "Find restaurants near me"}
  ],
  "extensions": ["https://example.com/extensions/geolocation/v1"],
  "metadata": {
    "https://example.com/extensions/geolocation/v1": {
      "latitude": 37.7749,
      "longitude": -122.4194,
      "accuracy": 10.0,
      "timestamp": "2025-10-21T14:30:00Z"
    }
  }
}
```

**产出物扩展：**

Artifact 可以包含扩展数据，以提供关于所生成内容的强类型上下文或元数据。

*示例：带引用扩展的研究来源产出物：*

```json
{
  "artifactId": "research-summary-001",
  "name": "Climate Change Summary",
  "parts": [
    {
      "text": "Global temperatures have risen by 1.1°C since pre-industrial times, with significant impacts on weather patterns and sea levels."
    }
  ],
  "extensions": ["https://standards.org/extensions/citations/v1"],
  "metadata": {
    "https://standards.org/extensions/citations/v1": {
      "sources": [
        {
          "title": "Global Temperature Anomalies - 2023 Report",
          "authors": ["Smith, J.", "Johnson, M."],
          "url": "https://climate.gov/reports/2023-temperature",
          "accessDate": "2025-10-21",
          "relevantText": "Global temperatures have risen by 1.1°C"
        }
      ]
    }
  }
}
```

#### 4.6.3. 扩展版本与兼容性

扩展应当在其 URI 标识符中包含版本信息，使客户端和智能体能够在交互中协商兼容的扩展版本。对扩展的破坏性变更必须使用新的 URI。

如果客户端请求的扩展版本智能体不支持，智能体应当在该次交互中忽略该扩展并在没有它的情况下继续；除非该扩展在 AgentCard 中被标记为 `required`，此时智能体必须返回表明扩展不受支持的错误。智能体不得自动回退到该扩展的先前版本。

## 5. 协议绑定要求与互操作性

### 5.1. 功能等价要求

当一个智能体支持多种协议时，所有受支持协议都必须：

- **功能相同：** 提供相同的操作和能力集合；
- **行为一致：** 对相同请求返回语义等价的结果；
- **错误处理相同：** 使用恰当的协议特定错误码一致地映射错误；
- **认证等价：** 支持 AgentCard 中声明的相同认证方案。

### 5.2. 协议选择与协商

- **智能体声明：** 智能体必须在其 AgentCard 中声明所有受支持的协议。
- **客户端选择：** 客户端可以选择智能体声明的任意协议。
- **回退行为：** 客户端应当实现针对备选协议的回退逻辑。

### 5.3. 方法映射参考

| 功能 | JSON-RPC 方法 | gRPC 方法 | REST 端点 |
| :--- | :--- | :--- | :--- |
| 发送消息 | `SendMessage` | `SendMessage` | `POST /message:send` |
| 发送流式消息 | `SendStreamingMessage` | `SendStreamingMessage` | `POST /message:stream` |
| 查询任务 | `GetTask` | `GetTask` | `GET /tasks/{id}` |
| 列出任务 | `ListTasks` | `ListTasks` | `GET /tasks` |
| 取消任务 | `CancelTask` | `CancelTask` | `POST /tasks/{id}:cancel` |
| 订阅任务 | `SubscribeToTask` | `SubscribeToTask` | `POST /tasks/{id}:subscribe` |
| 创建推送配置 | `CreateTaskPushNotificationConfig` | 同名 | `POST /tasks/{id}/pushNotificationConfigs` |
| 查询推送配置 | `GetTaskPushNotificationConfig` | 同名 | `GET /tasks/{id}/pushNotificationConfigs/{configId}` |
| 列出推送配置 | `ListTaskPushNotificationConfigs` | 同名 | `GET /tasks/{id}/pushNotificationConfigs` |
| 删除推送配置 | `DeleteTaskPushNotificationConfig` | 同名 | `DELETE /tasks/{id}/pushNotificationConfigs/{configId}` |
| 获取扩展名片 | `GetExtendedAgentCard` | `GetExtendedAgentCard` | `GET /extendedAgentCard` |

### 5.4. 错误码映射

[第 3.3.2 节](#332-error-handling)定义的所有 A2A 特定错误都必须映射到绑定特定的错误表示。下表给出每种标准协议绑定的规范映射：

| A2A 错误类型 | JSON-RPC 码 | gRPC 状态 | HTTP 状态 |
| :--- | :--- | :--- | :--- |
| `TaskNotFoundError` | `-32001` | `NOT_FOUND` | `404 Not Found` |
| `TaskNotCancelableError` | `-32002` | `FAILED_PRECONDITION` | `400 Bad Request` |
| `PushNotificationNotSupportedError` | `-32003` | `FAILED_PRECONDITION` | `400 Bad Request` |
| `UnsupportedOperationError` | `-32004` | `FAILED_PRECONDITION` | `400 Bad Request` |
| `ContentTypeNotSupportedError` | `-32005` | `INVALID_ARGUMENT` | `400 Bad Request` |
| `InvalidAgentResponseError` | `-32006` | `INTERNAL` | `500 Internal Server Error` |
| `ExtendedAgentCardNotConfiguredError` | `-32007` | `FAILED_PRECONDITION` | `400 Bad Request` |
| `ExtensionSupportRequiredError` | `-32008` | `FAILED_PRECONDITION` | `400 Bad Request` |
| `VersionNotSupportedError` | `-32009` | `FAILED_PRECONDITION` | `400 Bad Request` |

**自定义绑定要求：**

自定义协议绑定必须定义等价的错误码映射，保留每种 A2A 错误类型的语义。绑定规范应当提供类似的映射表，说明每种 A2A 错误类型在自定义绑定原生错误格式中如何表示。

绑定特定的错误结构和示例见：

- [JSON-RPC 错误处理](#95-error-handling)
- [gRPC 错误处理](#106-error-handling)
- [HTTP/REST 错误处理](#116-error-handling)

### 5.5. JSON 字段命名约定

A2A 协议数据模型的所有 JSON 序列化，字段名都必须使用 **camelCase**，而不是 Protocol Buffer 定义中的 snake_case。

**命名约定：**

- Proto 字段 `protocol_version` → JSON 字段 `protocolVersion`
- Proto 字段 `context_id` → JSON 字段 `contextId`
- Proto 字段 `default_input_modes` → JSON 字段 `defaultInputModes`
- Proto 字段 `push_notification_config` → JSON 字段 `pushNotificationConfig`

**枚举值：**

- 枚举值必须按 [ProtoJSON 规范](https://protobuf.dev/programming-guides/json/)表示，即按 Protocol Buffer 定义中的字符串名（通常为 SCREAMING_SNAKE_CASE）序列化。

**示例：**

- Proto 枚举 `TASK_STATE_INPUT_REQUIRED` → JSON 值 `"TASK_STATE_INPUT_REQUIRED"`
- Proto 枚举 `ROLE_USER` → JSON 值 `"ROLE_USER"`

> 注：这遵循 [ADR-001](../adrs/adr-001-protojson-serialization.md) 采纳的 ProtoJSON 规范。

### 5.6. 数据类型约定

本节记录整个 A2A 协议中常用数据类型的约定，尤其是它们在协议绑定中的应用。

#### 5.6.1. 时间戳

A2A 协议在 Protocol Buffer 定义中对所有时间戳字段使用 [`google.protobuf.Timestamp`](https://protobuf.dev/reference/protobuf/google.protobuf/#timestamp)。序列化为 JSON 时（JSON-RPC、HTTP/REST 或其他基于 JSON 的绑定），这些时间戳必须表示为 UTC 时区的 ISO 8601 格式字符串。

**格式要求：**

- **格式：** ISO 8601 日期与时间组合表示；
- **时区：** UTC（以 `Z` 后缀表示）；
- **精度：** 可用时应当使用毫秒精度；
- **模式：** `YYYY-MM-DDTHH:mm:ss.sssZ`。

**示例：**

```json
{
  "timestamp": "2025-10-28T10:30:00.000Z",
  "createdAt": "2025-10-28T14:25:33.142Z",
  "lastModified": "2025-10-31T17:45:22.891Z"
}
```

**实现说明：**

- Protocol Buffer 的 `google.protobuf.Timestamp` 以自 Unix 纪元（1970-01-01 00:00:00 UTC）起的秒数加纳秒表示时间；
- 使用标准 Protocol Buffer JSON 编码时，JSON 序列化会自动将其转换为 ISO 8601 格式；
- 客户端和服务端必须正确解析和生成 ISO 8601 时间戳；
- 毫秒精度不可用时，小数秒部分可以省略或填零；
- 时间戳不得包含 `Z` 以外的时区偏移（所有时间均为 UTC）。

### 5.7. 字段存在性与可选性

`specification/a2a.proto` 中的 Protocol Buffer 定义使用 [`google.api.field_behavior`](https://github.com/googleapis/googleapis/blob/master/google/api/field_behavior.proto) 注解指示字段是否为 `REQUIRED`。这些注解既是文档，也是实现的校验提示。

**必填字段：**

标记为 `[(google.api.field_behavior) = REQUIRED]` 的字段表示在合法消息中必须存在且被赋值。实现应当校验这些要求，并拒绝缺少必填字段的消息。标记为必填的数组必须至少包含一个元素。

**可选字段存在性：**

Protocol Buffer 的 `optional` 关键字用于区分字段是被显式赋值还是被省略。这一区分在两种场景下至关重要：

1. **显式默认值：** 规范中部分字段定义了不同于 Protocol Buffer 隐式默认值的默认值。当字段未显式提供时，实现应应用该默认值。

2. **Agent Card 规范化：** 对 Agent Card 创建密码学签名时，需要生成规范化的 JSON 表示。`optional` 关键字使实现能够区分被显式设置的字段（应包含在规范形式中）与被省略的字段（应从规范化中排除）。这确保 Agent Card 可被重建并与其签名精确匹配。

**无法识别的字段：**

实现应当忽略消息中无法识别的字段，以在协议演进时保持前向兼容。

### 5.8. 自定义绑定标识

自定义协议绑定应当通过 URI 标识。使用 URI 作为标识符可在所有实现者之间提供全局唯一标识。

Agent Card 的 `supportedInterfaces` 条目中的 `protocolBinding` 字段应当是一个 URI：

```json
{
  "supportedInterfaces": [
    {
      "url": "wss://agent.example.com/a2a/websocket",
      "protocolBinding": "https://example.com/bindings/websocket/v1",
      "protocolVersion": "1.0"
    }
  ]
}
```

当绑定引入破坏性变更时，必须使用新的 URI，以便客户端区分不兼容版本：

```text
https://example.com/bindings/websocket/v1  →  https://example.com/bindings/websocket/v2
```

## 6. 常见工作流与示例

本节给出不同绑定下常见 A2A 交互的说明性示例。

### 6.1. 基本任务执行

**场景：** 客户端提问并收到一个已完成任务的响应。

**请求：**

```http
POST /message:send HTTP/1.1
Host: agent.example.com
Content-Type: application/a2a+json
Authorization: Bearer token

{
  "message": {
    "role": "ROLE_USER",
    "parts": [{"text": "What is the weather today?"}],
    "messageId": "msg-uuid"
  }
}
```

**响应：**

```http
HTTP/1.1 200 OK
Content-Type: application/a2a+json

{
  "task": {
    "id": "task-uuid",
    "contextId": "context-uuid",
    "status": {"state": "TASK_STATE_COMPLETED"},
    "artifacts": [{
      "artifactId": "artifact-uuid",
      "name": "Weather Report",
      "parts": [{"text": "Today will be sunny with a high of 75°F"}]
    }]
  }
}
```

### 6.2. 流式任务执行

**场景：** 客户端请求一个带实时更新的长时运行任务。

**请求：**

```http
POST /message:stream HTTP/1.1
Host: agent.example.com
Content-Type: application/a2a+json
Authorization: Bearer token

{
  "message": {
    "role": "ROLE_USER",
    "parts": [{"text": "Write a detailed report on climate change"}],
    "messageId": "msg-uuid"
  }
}
```

**SSE 响应流：**

```http
HTTP/1.1 200 OK
Content-Type: text/event-stream

data: {"task": {"id": "task-uuid", "contextId": "context-uuid", "status": {"state": "TASK_STATE_WORKING"}}}

data: {"artifactUpdate": {"taskId": "task-uuid", "contextId": "context-uuid", "artifact": {"parts": [{"text": "# Climate Change Report\n\n"}]}}}

data: {"statusUpdate": {"taskId": "task-uuid", "contextId": "context-uuid", "status": {"state": "TASK_STATE_COMPLETED"}}}
```

### 6.3. 多轮交互

**场景：** 智能体需要额外输入才能完成任务。

**初始请求：**

```http
POST /message:send HTTP/1.1
Host: agent.example.com
Content-Type: application/a2a+json
Authorization: Bearer token

{
  "message": {
    "role": "ROLE_USER",
    "parts": [{"text": "Book me a flight"}],
    "messageId": "msg-1"
  }
}
```

**响应（需要输入）：**

```http
HTTP/1.1 200 OK
Content-Type: application/a2a+json

{
  "task": {
    "id": "task-uuid",
    "status": {
      "state": "TASK_STATE_INPUT_REQUIRED",
      "message": {
        "role": "ROLE_AGENT",
        "parts": [{"text": "I need more details. Where would you like to fly from and to?"}]
      }
    }
  }
}
```

**跟进请求：**

```http
POST /message:send HTTP/1.1
Host: agent.example.com
Content-Type: application/a2a+json
Authorization: Bearer token

{
  "message": {
    "taskId": "task-uuid",
    "role": "ROLE_USER",
    "parts": [{"text": "From San Francisco to New York"}],
    "messageId": "msg-2"
  }
}
```

### 6.4. 版本协商错误

**场景：** 客户端请求了不受支持的协议版本。

**请求：**

```http
POST /message:send HTTP/1.1
Host: agent.example.com
Content-Type: application/a2a+json
Authorization: Bearer token
A2A-Version: 0.5

{
  "message": {
    "role": "ROLE_USER",
    "parts": [{"text": "Hello"}],
    "messageId": "msg-uuid"
  }
}
```

**响应：**

```http
HTTP/1.1 400 Bad Request
Content-Type: application/problem+json

{
  "type": "https://a2a-protocol.org/errors/version-not-supported",
  "title": "Protocol Version Not Supported",
  "status": 400,
  "detail": "The requested A2A protocol version 0.5 is not supported by this agent",
  "supportedVersions": ["0.3"]
}
```

### 6.5. 任务列表与管理

**场景：** 客户端希望查看来自特定上下文的所有任务，或具有某一状态的所有任务。

#### 请求：特定上下文的所有任务

**请求：**

```http
GET /tasks?contextId=c295ea44-7543-4f78-b524-7a38915ad6e4&pageSize=10&historyLength=3 HTTP/1.1
Host: agent.example.com
Authorization: Bearer token
```

**响应：**

```http
HTTP/1.1 200 OK
Content-Type: application/a2a+json

{
  "tasks": [
    {
      "id": "3f36680c-7f37-4a5f-945e-d78981fafd36",
      "contextId": "c295ea44-7543-4f78-b524-7a38915ad6e4",
      "status": {
        "state": "TASK_STATE_COMPLETED",
        "timestamp": "2024-03-15T10:15:00Z"
      }
    }
  ],
  "totalSize": 5,
  "pageSize": 10,
  "nextPageToken": ""
}
```

#### 请求：所有上下文中处于 working 状态的任务

**请求：**

```http
GET /tasks?status=TASK_STATE_WORKING&pageSize=20 HTTP/1.1
Host: agent.example.com
Authorization: Bearer token
```

**响应：**

```http
HTTP/1.1 200 OK
Content-Type: application/a2a+json

{
  "tasks": [
    {
      "id": "789abc-def0-1234-5678-9abcdef01234",
      "contextId": "another-context-id",
      "status": {
        "state": "TASK_STATE_WORKING",
        "message": {
          "role": "ROLE_AGENT",
          "parts": [
            {
              "text": "Processing your document analysis..."
            }
          ],
          "messageId": "msg-status-update"
        },
        "timestamp": "2024-03-15T10:20:00Z"
      }
    }
  ],
  "totalSize": 1,
  "pageSize": 20,
  "nextPageToken": ""
}
```

#### 分页示例

**请求：**

```http
GET /tasks?contextId=c295ea44-7543-4f78-b524-7a38915ad6e4&pageSize=10&pageToken=base64-encoded-cursor-token HTTP/1.1
Host: agent.example.com
Authorization: Bearer token
```

**响应：**

```http
HTTP/1.1 200 OK
Content-Type: application/a2a+json

{
  "tasks": [
    /* ... additional tasks */
  ],
  "totalSize": 15,
  "pageSize": 10,
  "nextPageToken": "base64-encoded-next-cursor-token"
}
```

#### 校验错误示例

**请求：**

```http
GET /tasks?pageSize=150&historyLength=-5&status=TASK_STATE_RUNNING HTTP/1.1
Host: agent.example.com
Authorization: Bearer token
```

**响应：**

```http
HTTP/1.1 400 Bad Request
Content-Type: application/problem+json

{
  "status": 400,
  "detail": "Invalid parameters",
  "errors": [
    {
      "field": "pageSize",
      "message": "Must be between 1 and 100 inclusive, got 150"
    },
    {
      "field": "historyLength",
      "message": "Must be non-negative integer, got -5"
    },
    {
      "field": "status",
      "message": "Invalid status value 'TASK_STATE_RUNNING'. Must be one of: TASK_STATE_SUBMITTED, TASK_STATE_WORKING, TASK_STATE_COMPLETED, TASK_STATE_FAILED, TASK_STATE_CANCELED, TASK_STATE_REJECTED, TASK_STATE_INPUT_REQUIRED, TASK_STATE_AUTH_REQUIRED"
    }
  ]
}
```

### 6.6. 推送通知的设置与使用

**场景：** 客户端请求一个耗时较长的报告生成，并希望完成时通过 webhook 收到通知。

**带推送通知配置的初始请求：**

```http
POST /message:send HTTP/1.1
Host: agent.example.com
Content-Type: application/a2a+json
Authorization: Bearer token

{
  "message": {
    "role": "ROLE_USER",
    "parts": [
      {
        "text": "Generate the Q1 sales report. This usually takes a while. Notify me when it's ready."
      }
    ],
    "messageId": "6dbc13b5-bd57-4c2b-b503-24e381b6c8d6"
  },
  "configuration": {
    "taskPushNotificationConfig": {
      "url": "https://client.example.com/webhook/a2a-notifications",
      "authentication": {
        "scheme": "Bearer",
        "credentials": "secure-client-token-for-task-aaa"
      }
    }
  }
}
```

**响应（任务已提交）：**

```http
HTTP/1.1 200 OK
Content-Type: application/a2a+json

{
  "task": {
    "id": "43667960-d455-4453-b0cf-1bae4955270d",
    "contextId": "c295ea44-7543-4f78-b524-7a38915ad6e4",
    "status": {
      "state": "TASK_STATE_SUBMITTED",
      "timestamp": "2024-03-15T11:00:00Z"
    }
  }
}
```

**稍后：服务端向 Webhook POST 通知：**

```http
POST /webhook/a2a-notifications HTTP/1.1
Host: client.example.com
Authorization: Bearer secure-client-token-for-task-aaa
Content-Type: application/a2a+json

{
  "statusUpdate": {
    "taskId": "43667960-d455-4453-b0cf-1bae4955270d",
    "contextId": "c295ea44-7543-4f78-b524-7a38915ad6e4",
    "status": {
      "state": "TASK_STATE_COMPLETED",
      "timestamp": "2024-03-15T18:30:00Z"
    }
  }
}
```

### 6.7. 文件交换（上传与下载）

**场景：** 客户端发送一张图片供分析，智能体返回修改后的图片。

**带文件上传的请求：**

```http
POST /message:send HTTP/1.1
Host: agent.example.com
Content-Type: application/a2a+json
Authorization: Bearer token

{
  "message": {
    "role": "ROLE_USER",
    "parts": [
      {
        "text": "Analyze this image and highlight any faces."
      },
      {
        "raw": "iVBORw0KGgoAAAANSUhEUgAAAAUA..."
        "filename": "input_image.png",
        "mediaType": "image/png",
      }
    ],
    "messageId": "6dbc13b5-bd57-4c2b-b503-24e381b6c8d6"
  }
}
```

**带文件引用的响应：**

```http
HTTP/1.1 200 OK
Content-Type: application/a2a+json

{
  "task": {
    "id": "43667960-d455-4453-b0cf-1bae4955270d",
    "contextId": "c295ea44-7543-4f78-b524-7a38915ad6e4",
    "status": {
      "state": "TASK_STATE_COMPLETED",
      "timestamp": "2024-03-15T12:05:00Z"
    },
    "artifacts": [
      {
        "artifactId": "9b6934dd-37e3-4eb1-8766-962efaab63a1",
        "name": "processed_image_with_faces.png",
        "parts": [
          {
            "url": "https://storage.example.com/processed/task-bbb/output.png?token=xyz",
            "filename": "output.png",
            "mediaType": "image/png"
          }
        ]
      }
    ]
  }
}
```

### 6.8. 结构化数据交换

**场景：** 客户端要求以特定 JSON 格式返回未解决的支持工单列表。

**请求：**

```http
POST /message:send HTTP/1.1
Host: agent.example.com
Content-Type: application/a2a+json
Authorization: Bearer token

{
  "message": {
    "role": "ROLE_USER",
    "parts": [
      {
        "text": "Show me a list of my open IT tickets",
        "metadata": {
          "mediaType": "application/json",
          "schema": {
            "type": "array",
            "items": {
              "type": "object",
              "properties": {
                "ticketNumber": { "type": "string" },
                "description": { "type": "string" }
              }
            }
          }
        }
      }
    ],
    "messageId": "85b26db5-ffbb-4278-a5da-a7b09dea1b47"
  }
}
```

**带结构化数据的响应：**

```http
HTTP/1.1 200 OK
Content-Type: application/a2a+json

{
  "task": {
    "id": "d8c6243f-5f7a-4f6f-821d-957ce51e856c",
    "contextId": "c295ea44-7543-4f78-b524-7a38915ad6e4",
    "status": {
      "state": "TASK_STATE_COMPLETED",
      "timestamp": "2025-04-17T17:47:09.680794Z"
    },
    "artifacts": [
      {
        "artifactId": "c5e0382f-b57f-4da7-87d8-b85171fad17c",
        "parts": [
          {
            "text": "[{\"ticketNumber\":\"REQ12312\",\"description\":\"request for VPN access\"},{\"ticketNumber\":\"REQ23422\",\"description\":\"Add to DL - team-gcp-onboarding\"}]"
          }
        ]
      }
    ]
  }
}
```

### 6.9. 获取认证后的扩展 Agent Card

**场景：** 客户端发现公开 Agent Card 表明支持认证扩展名片，希望获取完整详情。

**第 1 步：客户端获取公开 Agent Card：**

```http
GET /.well-known/agent-card.json HTTP/1.1
Host: example.com
```

**响应包含：**

```json
{
  "capabilities": {
    "extendedAgentCard": true
  },
  "securitySchemes": {
    "google": {
      "openIdConnectSecurityScheme": {
        "openIdConnectUrl": "https://accounts.google.com/.well-known/openid-configuration"
      }
    }
  }
}
```

### 第 2 步：客户端获取凭证（带外 OAuth 2.0 流程）

### 第 3 步：客户端获取认证后的扩展 Agent Card

```http
GET /extendedAgentCard HTTP/1.1
Host: agent.example.com
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**响应：**

```http
HTTP/1.1 200 OK
Content-Type: application/a2a+json

{
  "name": "Extended Agent with Additional Skills",
  "skills": [
    /* Extended skills available to authenticated users */
  ]
}
```

## 7. 认证与授权

A2A 将智能体视为标准企业应用，依赖成熟的 Web 安全实践。身份信息在协议层处理，而不是在 A2A 语义内部。

企业安全方面的完整指南见[企业级特性](./topics/enterprise-ready.md)。

### 7.1. 协议安全

生产部署必须使用加密通信（基于 HTTP 的绑定使用 HTTPS，gRPC 使用 TLS）。实现应当使用现代 TLS 配置（推荐 TLS 1.3+）和强密码套件。

### 7.2. 服务端身份验证

A2A 客户端应当在 TLS 握手期间，通过受信任的证书颁发机构（CA）校验 A2A 服务端的 TLS 证书，以验证其身份。

### 7.3. 客户端认证流程

1. **发现需求：** 客户端通过 AgentCard 的 `securitySchemes` 字段发现服务端要求的认证方案。
2. **获取凭证（带外）：** 客户端通过特定于所需认证方案的带外流程获取必要凭证。
3. **传递凭证：** 客户端在每个 A2A 请求中，通过符合协议的请求头或 metadata 携带这些凭证。

### 7.4. 服务端认证职责

A2A 服务端应：

- 基于所提供的凭证及其声明的认证要求，对每个传入请求进行认证；
- 对认证质询或拒绝使用恰当的绑定特定错误码；
- 在错误响应中提供相关的认证质询信息。

### 7.5. 服务端授权职责

认证通过后，A2A 服务端基于已认证身份和自身策略对请求授权。授权逻辑由实现决定，可以考虑：

- 请求的具体技能；
- 在任务中尝试的操作；
- 数据访问策略；
- OAuth scope（如适用）。

### 7.6. 任务内授权

在执行任务过程中，智能体可能需要获得执行某项操作的授权。例如：

- 智能体需要 OAuth 访问令牌才能调用某个 API 或另一个智能体；
- 智能体在采取破坏性操作前需要人工批准。

下文将表示已批准授权的对象称为凭证（credential）。

智能体可以有多种获取授权的方式，例如直接向人发送消息。

A2A 通过 `TASK_STATE_AUTH_REQUIRED` 任务状态，让智能体能够把授权的完成委派给客户端。这为智能体提供了一条通过把责任移交给客户端来请求授权的回退路径。

#### 7.6.1 任务内授权中智能体的职责

为请求客户端完成授权，智能体应：

1. 必须使用一个 Task 跟踪其正在执行的操作；
2. 必须将 TaskState 转换为 `TASK_STATE_AUTH_REQUIRED`；
3. 必须包含一条 TaskStatus 消息说明所需授权，除非授权细节已通过带外方式或扩展协商确定。

除非已通过带外方式或扩展协商好带内机制，否则智能体必须安排通过带外方式接收凭证。

若凭证通过带外接收，智能体在将 TaskState 设为 `TASK_STATE_AUTH_REQUIRED` 后，应当维护与客户端之间的所有活动响应流。收到凭证后，智能体可以立即继续任务处理，而不要求客户端发送跟进消息。

当任务处于 `TASK_STATE_AUTH_REQUIRED` 时，智能体应当支持接收发往该任务的消息。这使客户端能够协商、修正或拒绝授权请求。

#### 7.6.2 任务内授权中客户端的职责

收到处于 `TASK_STATE_AUTH_REQUIRED` 的任务后，客户端应采取某种行动来解决智能体的授权请求。

客户端可以：

- 向该任务发送响应消息，以协商、修正或拒绝授权请求；
- 联系其他人、智能体或服务来完成授权请求；
- 通过带外或扩展协商的方式直接完成授权请求。

如果客户端本身是一个正在处理任务的 A2A 智能体，它可以通过将自己的任务转换到 `TASK_STATE_AUTH_REQUIRED`，进一步把授权请求委派给自己的客户端。该客户端应当遵循[任务内授权智能体职责](#761-in-task-authorization-agent-responsibilities)。这可以形成一条由 `TASK_STATE_AUTH_REQUIRED` 任务组成的链。

客户端可能不知道智能体何时通过带外收到凭证并随后继续处理。如果客户端没有与智能体保持活动响应流，就有错过任务更新的风险。为避免这一点，客户端应当采取以下之一：

- 使用[订阅任务](#316-subscribe-to-task)操作订阅该任务的事件流；
- 若智能体支持，使用[创建推送通知配置](#317-create-push-notification-config)操作注册 webhook 接收事件；
- 使用[查询任务](#313-get-task)操作开始轮询任务。

#### 7.6.3 任务内授权的安全考虑

智能体应当通过安全通道（如 HTTPS）带外接收任务内授权请求的凭证。这确保凭证直接提供给智能体。

带内凭证交换可以通过带外方式或使用扩展协商。带内交换可能允许凭证在多个 A2A 智能体组成的链中传递，使链中的每个智能体都能接触到这些凭证。

若使用带内凭证交换，建议遵循以下安全实践：

- 凭证应当绑定到发起请求的智能体，使得只有该智能体能使用凭证。这确保在 A2A 请求链中传播的凭证只能由请求方智能体使用。
- 包含敏感信息的凭证应当只能被发起请求的智能体读取，例如对凭证加密。

#### 7.6.4 任务内授权的范围

`TASK_STATE_AUTH_REQUIRED` 状态表示继续处理任务需要额外授权。A2A 协议不定义响应此状态而获得的授权决定或凭证的范围、表示、有效期或撤销语义。

智能体不得把 `TASK_STATE_AUTH_REQUIRED` 状态转换本身视为对任何特定操作的授权。任何由此产生的授权决定或凭证的含义与范围，必须由智能体实现、凭证签发方或 A2A 扩展定义。

如果实现要求对特定操作授权，则由实现负责定义如何标识被授权的操作，以及在执行操作前如何校验该授权。

除非实现、凭证签发方或扩展显式定义了该行为，否则不得假定任务处于 `TASK_STATE_AUTH_REQUIRED` 时获得的凭证或授权决定可授权该任务上的后续消息。

## 8. 智能体发现：Agent Card

<span id="5-agent-discovery-the-agent-card"></span>

### 8.1. 目的

A2A 服务端必须提供 Agent Card。Agent Card 描述服务端的身份、能力、技能和交互要求。客户端利用这些信息发现合适的智能体并配置交互。

更多发现策略见[智能体发现指南](./topics/agent-discovery.md)。

### 8.2. 发现机制

客户端可以通过以下方式找到 Agent Card：

- **Well-Known URI：** 访问 `https://{server_domain}/.well-known/agent-card.json`（缓存指引见[第 8.6 节](#86-caching)）。
- **注册中心/目录：** 查询经过整理的智能体目录。
- **直接配置：** 预先配置的 Agent Card URL 或内容。

### 8.3. 协议声明要求

AgentCard 必须正确声明所支持的协议：

#### 8.3.1. 支持接口声明

- `supportedInterfaces` 字段应当按偏好顺序声明所有受支持的协议组合；
- `supportedInterfaces` 的第一项代表首选接口；
- 每个接口必须准确声明其传输协议和 URL；
- 如果同一端点提供多种传输，可以复用 URL。

#### 8.3.2. 客户端协议选择

客户端必须遵循以下规则：

1. 若存在 `supportedInterfaces`，解析它并选择第一个受支持的传输；
2. 当多个选项都受支持时，优先选择有序列表中更靠前的条目；
3. 为所选传输使用正确的 URL；
4. 将每个请求消息中的 `tenant` 字段设置为所选 `AgentInterface` 条目中声明的完全相同的值（若该条目未设置 `tenant`，则省略该字段）。

### 8.4. Agent Card 签名

Agent Card 可以使用 [RFC 7515](https://datatracker.ietf.org/doc/html/rfc7515) 定义的 JSON Web Signature（JWS）进行数字签名，以确保真实性和完整性。签名使客户端能够验证 Agent Card 未被篡改且确实来自所声称的提供者。

#### 8.4.1. 规范化要求

签名前，必须使用 [RFC 8785](https://datatracker.ietf.org/doc/html/rfc8785) 定义的 JSON 规范化方案（JCS）对 Agent Card 内容进行规范化。这确保不同 JSON 实现生成和验证签名的方式一致。

**规范化规则：**

1. **字段存在性与默认值处理：** 规范化前，JSON 表示必须遵循[第 5.7 节](#57-field-presence-and-optionality)定义的 Protocol Buffer 字段存在性语义。这确保规范形式准确反映哪些字段被显式提供、哪些被省略，从而在重建 Agent Card 时能够验证签名：
    - **未显式设置的可选字段：** 标记为 `optional` 且未显式设置的字段必须从 JSON 对象中省略；
    - **被显式设为默认值的可选字段：** 标记为 `optional` 且被显式赋值（即使该值等于默认值）的字段必须包含在 JSON 对象中；
    - **必填字段：** 标记为 `REQUIRED` 的字段必须始终存在，即使其值等于默认值；
    - **默认值：** 具有默认值的字段必须省略，除非该字段标记为 `REQUIRED` 或带有 `optional` 关键字。

2. **符合 RFC 8785：** Agent Card JSON 必须按 RFC 8785 规范化，它规定：
    - 对象属性按可预测顺序排列（按键名字典序）；
    - 数字、字符串和其他原始值的表示保持一致；
    - 移除无关空白。

3. **排除签名字段：** `signatures` 字段本身必须从被签名内容中排除，以避免循环依赖。

**默认值移除示例：**

原始 Agent Card：

```json
{
  "name": "Example Agent",
  "description": "An example agent that echoes messages.",
  "supportedInterfaces": [
    {
      "url": "https://example.com/a2a/v1",
      "protocolBinding": "JSONRPC",
      "protocolVersion": "1.0"
    }
  ],
  "version": "1.0.0",
  "capabilities": {
    "streaming": false,
    "pushNotifications": false,
    "extensions": []
  },
  "defaultInputModes": ["text/plain"],
  "defaultOutputModes": ["text/plain"],
  "skills": [
    {
      "id": "echo",
      "name": "Echo",
      "description": "Echoes the input.",
      "tags": ["echo"]
    }
  ]
}
```

应用规范化规则：

- `name`："Example Agent"——必填字段 → **包含**；
- `description`："An example agent that echoes messages."——必填字段 → **包含**；
- `supportedInterfaces`：数组——必填字段 → **包含**；
- `version`："1.0.0"——必填字段 → **包含**；
- `capabilities`：对象——必填字段 → **包含**（处理完子字段后）：
    - `streaming`：false——可选字段，JSON 中存在（显式设置）→ **包含**；
    - `pushNotifications`：false——可选字段，JSON 中存在（显式设置）→ **包含**；
    - `extensions`：[]——repeated 字段（非必填）且为空数组 → **省略**；
- `defaultInputModes`：["text/plain"]——必填字段 → **包含**；
- `defaultOutputModes`：["text/plain"]——必填字段 → **包含**；
- `skills`：数组——必填字段 → **包含**。

应用 RFC 8785 后：

```json
{"capabilities":{"pushNotifications":false,"streaming":false},"defaultInputModes":["text/plain"],"defaultOutputModes":["text/plain"],"description":"An example agent that echoes messages.","name":"Example Agent","skills":[{"description":"Echoes the input.","id":"echo","name":"Echo","tags":["echo"]}],"supportedInterfaces":[{"protocolBinding":"JSONRPC","protocolVersion":"1.0","url":"https://example.com/a2a/v1"}],"version":"1.0.0"}
```

#### 8.4.2. 签名格式

签名使用 [RFC 7515](https://datatracker.ietf.org/doc/html/rfc7515) 定义的 JSON Web Signature（JWS）格式。[`AgentCardSignature`](#447-agentcardsignature) 对象用三个字段表示 JWS 组成部分：

- **`protected`**（必填，string）：base64url 编码的 JSON 对象，包含 JWS 受保护头；
- **`signature`**（必填，string）：base64url 编码的签名值；
- **`header`**（可选，object）：JWS 未受保护头，作为 JSON 对象（不做 base64url 编码）。

**JWS 受保护头参数：**

受保护头必须包含：

- `alg`：签名算法（如 `"ES256"`、`"RS256"`）；
- `typ`：对于 JWS 应当设为 `"JOSE"`；
- `kid`：用于标识签名密钥的 Key ID。

受保护头可以包含：

- `jku`：指向包含公钥的 JSON Web Key Set（JWKS）的 URL。

**签名生成流程：**

1. **准备载荷：**
    - 从 Agent Card 中移除具有默认值的属性；
    - 排除 `signatures` 字段；
    - 使用 RFC 8785 规范化所得 JSON，生成规范载荷。

2. **创建受保护头：**
    - 用必填头参数（`alg`、`typ`、`kid`）和任意可选参数（`jku`）构造 JSON 对象；
    - 将头序列化为 JSON；
    - 对序列化后的头做 base64url 编码，得到 `protected` 字段值。

3. **计算签名：**
    - 构造 JWS 签名输入：`ASCII(BASE64URL(UTF8(JWS Protected Header)) || '.' || BASE64URL(JWS Payload))`；
    - 使用 `alg` 头参数指定的算法和私钥对签名输入签名；
    - 对所得签名字节做 base64url 编码，得到 `signature` 字段值。

4. **组装 AgentCardSignature：**
    - 将 `protected` 设为第 2 步得到的 base64url 编码受保护头；
    - 将 `signature` 设为第 3 步得到的 base64url 编码签名值；
    - 可选地将 `header` 设为包含任意未受保护头参数的 JSON 对象。

**示例：**

给定规范 Agent Card 载荷和签名密钥，签名生成结果为：

```json
{
  "protected": "eyJhbGciOiJFUzI1NiIsInR5cCI6IkpPU0UiLCJraWQiOiJrZXktMSIsImprdSI6Imh0dHBzOi8vZXhhbXBsZS5jb20vYWdlbnQvandrcy5qc29uIn0",
  "signature": "QFdkNLNszlGj3z3u0YQGt_T9LixY3qtdQpZmsTdDHDe3fXV9y9-B3m2-XgCpzuhiLt8E0tV6HXoZKHv4GtHgKQ"
}
```

其中 `protected` 值解码后为：

```json
{"alg":"ES256","typ":"JOSE","kid":"key-1","jku":"https://example.com/agent/jwks.json"}
```

#### 8.4.3. 签名验证

验证 Agent Card 签名的客户端必须：

1. 从 `signatures` 数组中提取签名；
2. 使用 `kid` 和 `jku`（或从受信任密钥库）获取公钥；
3. 从收到的 Agent Card 中移除具有默认值的属性；
4. 排除 `signatures` 字段；
5. 使用 RFC 8785 规范化所得 JSON；
6. 针对规范化载荷验证签名。

**安全考虑：**

- 客户端在信任 Agent Card 前应当至少验证一个签名；
- 公钥应当通过安全通道（HTTPS）获取；
- 客户端可以为已知智能体提供者维护受信任密钥库；
- 过期或已吊销的密钥不得用于验证；
- 可以存在多个签名以支持密钥轮换。

### 8.5. Agent Card 示例

```json
{
  "name": "GeoSpatial Route Planner Agent",
  "description": "Provides advanced route planning, traffic analysis, and custom map generation services. This agent can calculate optimal routes, estimate travel times considering real-time traffic, and create personalized maps with points of interest.",
  "supportedInterfaces": [
    {"url": "https://georoute-agent.example.com/a2a/v1", "protocolBinding": "JSONRPC", "protocolVersion": "1.0"},
    {"url": "https://georoute-agent.example.com/a2a/grpc", "protocolBinding": "GRPC", "protocolVersion": "1.0"},
    {"url": "https://georoute-agent.example.com/a2a/json", "protocolBinding": "HTTP+JSON", "protocolVersion": "1.0"}
  ],
  "provider": {
    "organization": "Example Geo Services Inc.",
    "url": "https://www.examplegeoservices.com"
  },
  "iconUrl": "https://georoute-agent.example.com/icon.png",
  "version": "1.2.0",
  "documentationUrl": "https://docs.examplegeoservices.com/georoute-agent/api",
  "capabilities": {
    "streaming": true,
    "pushNotifications": true,
    "extendedAgentCard": true
  },
  "securitySchemes": {
    "google": {
      "openIdConnectSecurityScheme": {
        "openIdConnectUrl": "https://accounts.google.com/.well-known/openid-configuration"
      }
    }
  },
  "securityRequirements": [{ "schemes": { "google": { "list": ["openid", "profile", "email"] } } }],
  "defaultInputModes": ["application/json", "text/plain"],
  "defaultOutputModes": ["application/json", "image/png"],
  "skills": [
    {
      "id": "route-optimizer-traffic",
      "name": "Traffic-Aware Route Optimizer",
      "description": "Calculates the optimal driving route between two or more locations, taking into account real-time traffic conditions, road closures, and user preferences (e.g., avoid tolls, prefer highways).",
      "tags": ["maps", "routing", "navigation", "directions", "traffic"],
      "examples": [
        "Plan a route from '1600 Amphitheatre Parkway, Mountain View, CA' to 'San Francisco International Airport' avoiding tolls.",
        "{\"origin\": {\"lat\": 37.422, \"lng\": -122.084}, \"destination\": {\"lat\": 37.7749, \"lng\": -122.4194}, \"preferences\": [\"avoid_ferries\"]}"
      ],
      "inputModes": ["application/json", "text/plain"],
      "outputModes": [
        "application/json",
        "application/vnd.geo+json",
        "text/html"
      ]
    },
    {
      "id": "custom-map-generator",
      "name": "Personalized Map Generator",
      "description": "Creates custom map images or interactive map views based on user-defined points of interest, routes, and style preferences. Can overlay data layers.",
      "tags": ["maps", "customization", "visualization", "cartography"],
      "examples": [
        "Generate a map of my upcoming road trip with all planned stops highlighted.",
        "Show me a map visualizing all coffee shops within a 1-mile radius of my current location."
      ],
      "inputModes": ["application/json"],
      "outputModes": [
        "image/png",
        "image/jpeg",
        "application/json",
        "text/html"
      ]
    }
  ],
  "signatures": [
    {
      "protected": "eyJhbGciOiJFUzI1NiIsInR5cCI6IkpPU0UiLCJraWQiOiJrZXktMSIsImprdSI6Imh0dHBzOi8vZXhhbXBsZS5jb20vYWdlbnQvandrcy5qc29uIn0",
      "signature": "QFdkNLNszlGj3z3u0YQGt_T9LixY3qtdQpZmsTdDHDe3fXV9y9-B3m2-XgCpzuhiLt8E0tV6HXoZKHv4GtHgKQ"
    }
  ]
}
```

### 8.6. 缓存

相对于客户端获取 Agent Card 的频率，其内容变化并不频繁。服务端和客户端应当使用标准 HTTP 缓存机制以减少不必要的网络开销。

#### 8.6.1. 服务端要求

- Agent Card HTTP 端点应当包含 `Cache-Control` 响应头，其 `max-age` 指令应与智能体预期更新频率相匹配；
- Agent Card HTTP 端点应当包含由 Agent Card 的 `version` 字段或卡片内容哈希派生的 `ETag` 响应头；
- Agent Card HTTP 端点可以包含 `Last-Modified` 响应头。

#### 8.6.2. 客户端要求

- 获取 Agent Card 时，客户端应当遵循 [RFC 9111](https://datatracker.ietf.org/doc/html/rfc9111) 定义的 HTTP 缓存语义；
- 缓存的 Agent Card 过期后，客户端应当使用条件请求（携带已存 `ETag` 的 `If-None-Match`，或 `If-Modified-Since`）以避免重复下载未变化的卡片；
- 当服务端未包含缓存头时，客户端可以采用实现特定的默认缓存时长。

## 9. JSON-RPC 协议绑定

JSON-RPC 协议绑定提供简单的、基于 HTTP 的接口：方法调用使用 JSON-RPC 2.0，流式传输使用 Server-Sent Events。

### 9.1. 协议要求

- **协议：** 基于 HTTP(S) 的 JSON-RPC 2.0；
- **Content-Type：** 请求和响应均为 `application/json`；
- **方法命名：** 采用与 gRPC 约定一致的 PascalCase 方法名（如 `SendMessage`、`GetTask`）；
- **流式：** Server-Sent Events（`text/event-stream`）。

### 9.2. 服务参数传输

[第 3.2.6 节](#326-service-parameters)定义的 A2A 服务参数必须使用标准 HTTP 请求头传输，因为 JSON-RPC 2.0 运行在 HTTP(S) 之上。

**服务参数要求：**

- 服务参数名必须作为 HTTP 头字段传输；
- 按 HTTP 规范（RFC 7230），服务参数键不区分大小写；
- 同一服务参数（如 `A2A-Extensions`）的多个值应当在单个头字段中以逗号分隔。

**带 A2A 服务参数的请求示例：**

```http
POST /rpc HTTP/1.1
Host: agent.example.com
Content-Type: application/json
Authorization: Bearer token
A2A-Version: 0.3
A2A-Extensions: https://example.com/extensions/geolocation/v1,https://standards.org/extensions/citations/v1

{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "SendMessage",
  "params": { /* SendMessageRequest */ }
}
```

### 9.3. 基本请求结构

所有 JSON-RPC 请求都必须遵循标准 JSON-RPC 2.0 格式：

```json
{
  "jsonrpc": "2.0",
  "id": "unique-request-id",
  "method": "category/action",
  "params": { /* method-specific parameters */ }
}
```

### 9.4. 核心方法

#### 9.4.1. `SendMessage`

发送消息以发起或继续一个任务。

**请求：**

```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "SendMessage",
  "params": { /* SendMessageRequest object */ }
}
```

**引用对象：** [`SendMessageRequest`](#321-sendmessagerequest)、[`Message`](#414-message)

**响应：**

```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "result": {
    /* SendMessageResponse object, contains one of:
     * "task": { Task object }
     * "message": { Message object }
    */
  }
```

**引用对象：** [`Task`](#411-task)、[`Message`](#414-message)

#### 9.4.2. `SendStreamingMessage`

发送消息，并通过 Server-Sent Events 订阅实时更新。

**请求：** 与 `SendMessage` 相同。

**响应：** HTTP 200，`Content-Type: text/event-stream`。

```text
data: {"jsonrpc": "2.0", "id": 1, "result": { /* StreamResponse object */ }}

data: {"jsonrpc": "2.0", "id": 1, "result": { /* StreamResponse object */ }}
```

**引用对象：** [`StreamResponse`](#323-stream-response)

#### 9.4.3. `GetTask`

查询任务的当前状态。

**请求：**

```json
{
  "jsonrpc": "2.0",
  "id": 2,
  "method": "GetTask",
  "params": {
    "id": "task-uuid",
    "historyLength": 10
  }
}
```

#### 9.4.4. `ListTasks`

列出任务，支持可选过滤和分页。

**请求：**

```json
{
  "jsonrpc": "2.0",
  "id": 3,
  "method": "ListTasks",
  "params": {
    "contextId": "context-uuid",
    "status": "TASK_STATE_WORKING",
    "pageSize": 50,
    "pageToken": "cursor-token"
  }
}
```

#### 9.4.5. `CancelTask`

取消正在进行的任务。

**请求：**

```json
{
  "jsonrpc": "2.0",
  "id": 4,
  "method": "CancelTask",
  "params": {
    "id": "task-uuid"
  }
}
```

#### 9.4.6. `SubscribeToTask`

<span id="936-taskssubscribe"></span>

订阅任务流，以接收一个尚未处于终态的任务的更新。

**请求：**

```json
{
  "jsonrpc": "2.0",
  "id": 5,
  "method": "SubscribeToTask",
  "params": {
    "id": "task-uuid"
  }
}
```

**响应：** SSE 流（格式与 `SendStreamingMessage` 相同）。

**错误：** 若任务处于终态（`TASK_STATE_COMPLETED`、`TASK_STATE_FAILED`、`TASK_STATE_CANCELED` 或 `TASK_STATE_REJECTED`），返回 `UnsupportedOperationError`。

#### 9.4.7. 推送通知配置方法

- `CreateTaskPushNotificationConfig`：创建推送通知配置；
- `GetTaskPushNotificationConfig`：查询推送通知配置；
- `ListTaskPushNotificationConfigs`：列出推送通知配置；
- `DeleteTaskPushNotificationConfig`：删除推送通知配置。

#### 9.4.8. `GetExtendedAgentCard`

获取扩展 Agent Card。

**请求：**

```json
{
  "jsonrpc": "2.0",
  "id": 6,
  "method": "GetExtendedAgentCard"
}
```

### 9.5. 错误处理

JSON-RPC 错误响应使用标准的 [JSON-RPC 2.0 错误对象](https://www.jsonrpc.org/specification#error_object)结构，它与[第 3.3.2 节](#332-error-handling)定义的通用 A2A 错误模型映射如下：

- **错误码：** 映射到 `error.code`（数字型 JSON-RPC 错误码）；
- **错误消息：** 映射到 `error.message`（人类可读字符串）；
- **错误详情：** 映射到 `error.data`（对象数组，每个对象包含 `@type` 键，使用 ProtoJSON 的 `Any` 表示）。

**标准 JSON-RPC 错误码：**

| JSON-RPC 错误码 | 错误名 | 标准消息 | 说明 |
| :--- | :--- | :--- | :--- |
| `-32700` | `JSONParseError` | "Invalid JSON payload" | 服务端收到无效 JSON |
| `-32600` | `InvalidRequestError` | "Request payload validation error" | 发送的 JSON 不是合法的 Request 对象 |
| `-32601` | `MethodNotFoundError` | "Method not found" | 请求的方法不存在或不可用 |
| `-32602` | `InvalidParamsError` | "Invalid parameters" | 方法参数无效 |
| `-32603` | `InternalError` | "Internal error" | 服务端发生内部错误 |

**A2A 特定错误码：**

A2A 特定错误使用 `-32001` 到 `-32099` 范围的码。A2A 错误类型到 JSON-RPC 错误码的完整映射见[第 5.4 节（错误码映射）](#54-error-code-mappings)。

**错误详情对象：**

`data` 数组中的每个对象都必须包含一个标识对象类型的 `@type` 键。实现应当使用 `google.rpc.ErrorInfo` 等已知类型细化错误报告，或使用 `google.rpc.BadRequest` 为校验错误附加结构化数据。额外的错误上下文可以作为 `data` 数组中的更多对象包含。

**错误响应结构：**

```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "error": {
    "code": -32602,
    "message": "Invalid parameters",
    "data": [
      {
        "@type": "type.googleapis.com/google.rpc.BadRequest",
        "fieldViolations": [
          {
            "field": "message.parts",
            "description": "At least one part is required"
          }
        ]
      }
    ]
  }
}
```

**A2A 特定错误响应示例：**

```json
{
  "jsonrpc": "2.0",
  "id": 2,
  "error": {
    "code": -32001,
    "message": "Task not found",
    "data": [
      {
        "@type": "type.googleapis.com/google.rpc.ErrorInfo",
        "reason": "TASK_NOT_FOUND",
        "domain": "a2a-protocol.org",
        "metadata": {
          "taskId": "nonexistent-task-id",
          "timestamp": "2025-11-09T10:30:00.000Z"
        }
      }
    ]
  }
}
```

## 10. gRPC 协议绑定

gRPC 协议绑定使用基于 HTTP/2 的 Protocol Buffers 提供高性能、强类型接口。gRPC 绑定借助 [API 指南](https://google.aip.dev/general)简化 gRPC 到 HTTP 的映射。

### 10.1. 协议要求

- **协议：** 基于 HTTP/2 与 TLS 的 gRPC；
- **定义：** 使用 `specification/a2a.proto` 中的规范性 Protocol Buffers 定义；
- **序列化：** Protocol Buffers 版本 3；
- **服务：** 实现 `A2AService` gRPC 服务。

### 10.2. 服务参数传输

[第 3.2.6 节](#326-service-parameters)定义的 A2A 服务参数必须使用 gRPC metadata（请求头）传输。

**服务参数要求：**

- 服务参数名必须作为 gRPC metadata 键传输；
- metadata 键不区分大小写，且 gRPC 会自动转为小写；
- 同一服务参数（如 `A2A-Extensions`）的多个值应当在单个 metadata 条目中以逗号分隔。

**带 A2A 服务参数的 gRPC 请求示例：**

```go
// Go example using gRPC metadata
md := metadata.Pairs(
    "authorization", "Bearer token",
    "a2a-version", "0.3",
    "a2a-extensions", "https://example.com/extensions/geolocation/v1,https://standards.org/extensions/citations/v1",
)
ctx := metadata.NewOutgoingContext(context.Background(), md)

// Make the RPC call with the context containing metadata
response, err := client.SendMessage(ctx, request)
```

**Metadata 处理：**

- 实现必须从 gRPC metadata 中提取 A2A 服务参数进行处理；
- 服务端应当从 metadata 校验必填服务参数（如 `A2A-Version`）；
- 按 gRPC 约定，metadata 中的服务参数键会被规范化为小写。

### 10.3. 服务定义

| RPC 方法 | 请求类型 | 返回类型 | REST 映射 |
| :--- | :--- | :--- | :--- |
| `SendMessage` | `SendMessageRequest` | `SendMessageResponse` | `POST /message:send` |
| `SendStreamingMessage` | `SendMessageRequest` | `stream StreamResponse` | `POST /message:stream` |
| `GetTask` | `GetTaskRequest` | `Task` | `GET /tasks/{id}` |
| `ListTasks` | `ListTasksRequest` | `ListTasksResponse` | `GET /tasks` |
| `CancelTask` | `CancelTaskRequest` | `Task` | `POST /tasks/{id}:cancel` |
| `SubscribeToTask` | `SubscribeToTaskRequest` | `stream StreamResponse` | `GET /tasks/{id}:subscribe` |
| `CreateTaskPushNotificationConfig` | `TaskPushNotificationConfig` | `TaskPushNotificationConfig` | `POST /tasks/{task_id}/pushNotificationConfigs` |
| `GetTaskPushNotificationConfig` | `GetTaskPushNotificationConfigRequest` | `TaskPushNotificationConfig` | `GET /tasks/{task_id}/pushNotificationConfigs/{id}` |
| `ListTaskPushNotificationConfigs` | `ListTaskPushNotificationConfigsRequest` | `ListTaskPushNotificationConfigsResponse` | `GET /tasks/{task_id}/pushNotificationConfigs` |
| `DeleteTaskPushNotificationConfig` | `DeleteTaskPushNotificationConfigRequest` | `google.protobuf.Empty` | `DELETE /tasks/{task_id}/pushNotificationConfigs/{id}` |
| `GetExtendedAgentCard` | `GetExtendedAgentCardRequest` | `AgentCard` | `GET /extendedAgentCard` |

> 说明：本表由 `a2a.proto` 中的 `service A2AService` 定义直接生成。注意 `SubscribeToTask` 的 REST 映射在 proto 中为 **GET**（第 5.3 节方法映射表写作 POST），以 proto 为准；实际实现时两边都建议接受。

### 10.4. 核心方法

#### 10.4.1. SendMessage

向智能体发送消息。

**请求：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识；当 Agent Card 所选 `AgentInterface` 设置了该字段时，必须与其 `tenant` 值一致。 |
| `message` | `Message` | 2 | ✅ | 要发送给智能体的消息。 |
| `configuration` | `SendMessageConfiguration` | 3 |  | 发送请求的配置。 |
| `metadata` | `google.protobuf.Struct` | 4 |  | 用于传递额外上下文或参数的灵活键值映射。 |

**响应：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `task` | `Task ⟨oneof payload⟩` | 1 |  | 由该消息创建或更新的任务。 |
| `message` | `Message ⟨oneof payload⟩` | 2 |  | 来自智能体的消息。 |

#### 10.4.2. SendStreamingMessage

发送消息并接收流式更新。

**请求：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识；设置时必须与所选 `AgentInterface` 的 `tenant` 一致。 |
| `message` | `Message` | 2 | ✅ | 要发送给智能体的消息。 |
| `configuration` | `SendMessageConfiguration` | 3 |  | 发送请求的配置。 |
| `metadata` | `google.protobuf.Struct` | 4 |  | 额外上下文或参数的灵活键值映射。 |

**响应：** 服务端流式返回 [`StreamResponse`](#323-stream-response) 对象。

#### 10.4.3. GetTask

查询任务状态。

**请求：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识；设置时必须与所选 `AgentInterface` 的 `tenant` 一致。 |
| `id` | `string` | 2 | ✅ | 要查询任务的资源 ID。 |
| `history_length` | `int32 (可选)` | 3 |  | 从任务历史中返回的最近消息最大数量。未设置表示客户端不限制；为零表示不包含任何消息。服务端返回的消息数不得超过该值，但可以采用更小的上限。 |

**响应：** 见 [`Task`](#411-task) 对象定义。

#### 10.4.4. ListTasks

带过滤条件列出任务。

**请求：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识；设置时必须与所选 `AgentInterface` 的 `tenant` 一致。 |
| `context_id` | `string` | 2 |  | 按上下文 ID 过滤任务，以获取特定会话或对话中的任务。 |
| `status` | `TaskState` | 3 |  | 按当前状态过滤任务。 |
| `page_size` | `int32 (可选)` | 4 |  | 返回任务的最大数量。服务端可能返回更少。未指定时最多返回 50 个；最小值 1，最大值 100。 |
| `page_token` | `string` | 5 |  | 从上一次 `ListTasks` 调用的 `ListTasksResponse.next_page_token` 获得的分页令牌，提供它以获取下一页。 |
| `history_length` | `int32 (可选)` | 6 |  | 每个任务历史中包含的最大消息数。 |
| `status_timestamp_after` | `google.protobuf.Timestamp` | 7 |  | 过滤状态在给定 ISO 8601 时间戳（如 `"2023-10-27T10:00:00Z"`）之后更新的任务。仅返回状态时间戳大于或等于该值的任务。 |
| `include_artifacts` | `bool (可选)` | 8 |  | 返回的任务是否包含 artifacts。默认为 false 以减小载荷。 |

**响应：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tasks` | `Task[]` | 1 | ✅ | 符合条件的任务数组。 |
| `next_page_token` | `string` | 2 | ✅ | 获取下一页结果的令牌；没有更多结果时为空。 |
| `page_size` | `int32` | 3 | ✅ | 本次响应使用的页大小。 |
| `total_size` | `int32` | 4 | ✅ | 可用任务总数（分页前）。 |

#### 10.4.5. CancelTask

取消正在运行的任务。

**请求：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识；设置时必须与所选 `AgentInterface` 的 `tenant` 一致。 |
| `id` | `string` | 2 | ✅ | 要取消任务的资源 ID。 |
| `metadata` | `google.protobuf.Struct` | 3 |  | 额外上下文或参数的灵活键值映射。 |

**响应：** 见 [`Task`](#411-task) 对象定义。

#### 10.4.6. SubscribeToTask

通过流式订阅任务更新。若任务处于终态，返回 `UnsupportedOperationError`。

**请求：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识；设置时必须与所选 `AgentInterface` 的 `tenant` 一致。 |
| `id` | `string` | 2 | ✅ | 要订阅任务的资源 ID。 |

**响应：** 服务端流式返回 [`StreamResponse`](#323-stream-response) 对象。

#### 10.4.7. CreateTaskPushNotificationConfig

为任务创建推送通知配置。

**请求：** 见 [`TaskPushNotificationConfig`](#431-taskpushnotificationconfig) 对象定义。

**响应：** 见 [`TaskPushNotificationConfig`](#431-taskpushnotificationconfig) 对象定义。

#### 10.4.8. GetTaskPushNotificationConfig

查询任务的现有推送通知配置。

**请求：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识；设置时必须与所选 `AgentInterface` 的 `tenant` 一致。 |
| `task_id` | `string` | 2 | ✅ | 父任务资源 ID。 |
| `id` | `string` | 3 | ✅ | 要查询配置的资源 ID。 |

**响应：** 见 [`TaskPushNotificationConfig`](#431-taskpushnotificationconfig) 对象定义。

#### 10.4.9. ListTaskPushNotificationConfigs

列出任务的所有推送通知配置。

**请求：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 4 |  | 可选。不透明路由标识；设置时必须与所选 `AgentInterface` 的 `tenant` 一致。 |
| `task_id` | `string` | 1 | ✅ | 父任务资源 ID。 |
| `page_size` | `int32` | 2 |  | 返回配置的最大数量。 |
| `page_token` | `string` | 3 |  | 从上一次 `ListTaskPushNotificationConfigsRequest` 调用收到的分页令牌。 |

**响应：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `configs` | `TaskPushNotificationConfig[]` | 1 |  | 推送通知配置列表。 |
| `next_page_token` | `string` | 2 |  | 获取下一页结果的令牌；没有更多结果时为空。 |

#### 10.4.10. DeleteTaskPushNotificationConfig

删除任务的某项推送通知配置。

**请求：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识；设置时必须与所选 `AgentInterface` 的 `tenant` 一致。 |
| `task_id` | `string` | 2 | ✅ | 父任务资源 ID。 |
| `id` | `string` | 3 | ✅ | 要删除配置的资源 ID。 |

**响应：** `google.protobuf.Empty`

#### 10.4.11. GetExtendedAgentCard

认证后获取智能体的扩展能力卡片。

**请求：**

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识；设置时必须与所选 `AgentInterface` 的 `tenant` 一致。 |

**响应：** 见 [`AgentCard`](#441-agentcard) 对象定义。

### 10.5. gRPC 特定数据类型

#### 10.5.1. TaskPushNotificationConfig

推送通知配置的资源包装器。这是 gRPC 特定类型，用于面向资源的操作，在提供配置数据的同时给出完整资源名。

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `tenant` | `string` | 1 |  | 可选。不透明路由标识；设置时必须与所选 `AgentInterface` 的 `tenant` 一致。 |
| `id` | `string` | 2 |  | 推送通知配置详情。该配置的唯一标识符（如 UUID）。 |
| `task_id` | `string` | 3 |  | 与此配置关联的任务 ID。 |
| `url` | `string` | 4 | ✅ | 通知应发送到的 URL。 |
| `token` | `string` | 5 |  | 对此任务或会话唯一的令牌。 |
| `authentication` | `AuthenticationInfo` | 6 |  | 发送通知所需的认证信息。 |

### 10.6. 错误处理

gRPC 错误响应使用标准 [gRPC status](https://grpc.io/docs/guides/error/) 结构和 [google.rpc.Status](https://github.com/googleapis/googleapis/blob/master/google/rpc/status.proto)，它与[第 3.3.2 节](#332-error-handling)定义的通用 A2A 错误模型映射如下：

- **错误码：** 映射到 `status.code`（gRPC 状态码枚举）；
- **错误消息：** 映射到 `status.message`（人类可读字符串）；
- **错误详情：** 映射到 `status.details`（重复的 `google.protobuf.Any` 消息）。

**A2A 错误表示：**

对于 A2A 特定错误，实现必须在 `status.details` 数组中包含一条 `google.rpc.ErrorInfo` 消息：

- `reason`：去掉 "Error" 后缀的 UPPER_SNAKE_CASE 形式 A2A 错误类型（如 `TASK_NOT_FOUND`）；
- `domain`：设为 `"a2a-protocol.org"`；
- `metadata`：可选的额外错误上下文映射。

A2A 错误类型到 gRPC 状态码的完整映射见[第 5.4 节（错误码映射）](#54-error-code-mappings)。

**错误响应示例：**

```proto
// Standard gRPC invalid argument error
status {
  code: INVALID_ARGUMENT
  message: "Invalid request parameters"
  details: [
    {
      type: "type.googleapis.com/google.rpc.BadRequest"
      field_violations: [
        {
          field: "message.parts"
          description: "At least one part is required"
        }
      ]
    }
  ]
}
```

**A2A 特定错误响应示例：**

```proto
// A2A-specific task not found error
status {
  code: NOT_FOUND
  message: "Task with ID 'task-123' not found"
  details: [
    {
      type: "type.googleapis.com/google.rpc.ErrorInfo"
      reason: "TASK_NOT_FOUND"
      domain: "a2a-protocol.org"
      metadata: {
        task_id: "task-123"
        timestamp: "2025-11-09T10:30:00Z"
      }
    }
  ]
}
```

### 10.7. 流式

gRPC 流式使用服务端流式 RPC 提供实时更新。`StreamResponse` 消息提供可能流式事件的联合：

| 字段 | 类型 | # | 必填 | 说明 |
| :--- | :--- | :-- | :--- | :--- |
| `task` | `Task ⟨oneof payload⟩` | 1 |  | 包含任务当前状态的 Task 对象。 |
| `message` | `Message ⟨oneof payload⟩` | 2 |  | 包含来自智能体消息的 Message 对象。 |
| `status_update` | `TaskStatusUpdateEvent ⟨oneof payload⟩` | 3 |  | 表示任务状态更新的事件。 |
| `artifact_update` | `TaskArtifactUpdateEvent ⟨oneof payload⟩` | 4 |  | 表示任务产出物更新的事件。 |

## 11. HTTP+JSON/REST 协议绑定

HTTP+JSON 协议绑定使用标准 HTTP 方法和 JSON 载荷提供 RESTful 接口。

### 11.1. 协议要求

- **协议：** 带 JSON 载荷的 HTTP(S)；
- **Content-Type：** 请求和响应应当使用 `application/a2a+json`；
- **方法：** 标准 HTTP 动词（GET、POST、PUT、DELETE）；
- **URL 模式：** 基于资源的 RESTful URL；
- **流式：** 使用 Server-Sent Events 提供实时更新。

### 11.2. 服务参数传输

[第 3.2.6 节](#326-service-parameters)定义的 A2A 服务参数必须使用标准 HTTP 请求头传输。

**服务参数要求：**

- 服务参数名必须作为 HTTP 头字段传输；
- 按 HTTP 规范（RFC 9110），服务参数键不区分大小写；
- 同一服务参数（如 `A2A-Extensions`）的多个值应当在单个头字段中以逗号分隔。

**带 A2A 服务参数的请求示例：**

```http
POST /message:send HTTP/1.1
Host: agent.example.com
Content-Type: application/a2a+json
Authorization: Bearer token
A2A-Version: 0.3
A2A-Extensions: https://example.com/extensions/geolocation/v1,https://standards.org/extensions/citations/v1

{
  "message": {
    "role": "ROLE_USER",
    "parts": [{"text": "Find restaurants near me"}]
  }
}
```

### 11.3. URL 模式与 HTTP 方法

#### 11.3.1. 消息操作

- `POST /message:send`：发送消息；
- `POST /message:stream`：发送消息并流式返回（SSE 响应）。

#### 11.3.2. 任务操作

- `GET /tasks/{id}`：查询任务状态；
- `GET /tasks`：列出任务（带查询参数）；
- `POST /tasks/{id}:cancel`：取消任务；
- `POST /tasks/{id}:subscribe`：订阅任务更新（SSE 响应；终态任务返回错误）。

#### 11.3.3. 推送通知配置

- `POST /tasks/{id}/pushNotificationConfigs`：创建配置；
- `GET /tasks/{id}/pushNotificationConfigs/{configId}`：查询配置；
- `GET /tasks/{id}/pushNotificationConfigs`：列出配置；
- `DELETE /tasks/{id}/pushNotificationConfigs/{configId}`：删除配置。

#### 11.3.4. Agent Card

- `GET /extendedAgentCard`：获取认证后的扩展 Agent Card。

### 11.4. 请求/响应格式

所有请求和响应都使用在结构上等价于 Protocol Buffer 定义的 JSON 对象。

**发送消息示例：**

```http
POST /message:send
Content-Type: application/a2a+json

{
  "message": {
    "messageId": "uuid",
    "role": "ROLE_USER",
    "parts": [{"text": "Hello"}]
  },
  "configuration": {
    "acceptedOutputModes": ["text/plain"]
  }
}
```

**引用对象：** [`SendMessageRequest`](#321-sendmessagerequest)、[`Message`](#414-message)

**响应：**

```http
HTTP/1.1 200 OK
Content-Type: application/a2a+json

{
  "task": {
    "id": "task-uuid",
    "contextId": "context-uuid",
    "status": {
      "state": "TASK_STATE_COMPLETED"
    }
  }
}
```

**引用对象：** [`Task`](#411-task)

### 11.5. 请求参数的查询参数命名

不支持请求体的 HTTP 方法（GET、DELETE）必须将操作请求参数作为路径参数或查询参数传输。本节定义如何把 Protocol Buffer 字段名映射为查询参数名。

**命名约定：**

查询参数名必须使用 `camelCase`，以匹配 Protocol Buffer 字段名的 JSON 序列化。这确保与 POST 操作的请求体保持一致。

**映射示例：**

| Protocol Buffer 字段 | 查询参数名 | 用法示例 |
| :--- | :--- | :--- |
| `context_id` | `contextId` | `?contextId=uuid` |
| `page_size` | `pageSize` | `?pageSize=50` |
| `page_token` | `pageToken` | `?pageToken=cursor` |
| `task_id` | `taskId` | `?taskId=uuid` |

**用法示例：**

带过滤列出任务：

```http
GET /tasks?contextId=uuid&status=TASK_STATE_WORKING&pageSize=50&pageToken=cursor
```

带历史查询任务：

```http
GET /tasks/{id}?historyLength=10
```

**字段类型处理：**

- **字符串：** 直接作为查询参数值传递；
- **布尔值：** 表示为小写字符串（`true`、`false`）；
- **数字：** 表示为十进制字符串；
- **枚举：** 使用其字符串值表示（如 `status=TASK_STATE_WORKING`）；
- **Repeated 字段：** 多个值可以通过重复参数名传递（如 `?tag=value1&tag=value2`），或以逗号分隔值传递（如 `?tag=value1,value2`）；
- **嵌套对象：** 查询参数不支持；需要嵌套对象的操作必须使用带请求体的 POST；
- **日期时间/时间戳：** 表示为 ISO 8601 字符串（如 `2025-11-09T10:30:00Z`）。

**URL 编码：**

所有查询参数值都必须按 [RFC 3986](https://www.rfc-editor.org/rfc/rfc3986.html) 正确进行 URL 编码。

### 11.6. 错误处理

HTTP 错误响应使用 [google.rpc.Status](https://github.com/googleapis/googleapis/blob/master/google/rpc/status.proto) 的 JSON 表示，它与[第 3.3.2 节](#332-error-handling)定义的通用 A2A 错误模型映射如下：

- **错误码：** 映射到 HTTP 状态码和 `error.code` 字段；
- **错误消息：** 映射到 `error.message` 字段（人类可读字符串）；
- **错误详情：** 映射到 `error.details` 数组（对象数组，每个对象包含 `@type` 键，使用 ProtoJSON `Any` 表示）。

**错误详情对象：**

`details` 数组中的每个对象都必须包含标识其类型的 `@type` 键。实现应当使用 `google.rpc.BadRequest` 等已知类型为校验错误附加结构化数据。额外错误上下文可以作为 `details` 数组中的更多对象包含。

**A2A 错误表示：**

由于多个 A2A 错误类型可能映射到同一 HTTP 状态码（例如 `TaskNotCancelableError` 和 `PushNotificationNotSupportedError` 都映射到 `400 Bad Request`），对于 A2A 特定错误，实现必须在 `details` 数组中包含一个 `google.rpc.ErrorInfo` 对象：

- `@type`：设为 `"type.googleapis.com/google.rpc.ErrorInfo"`；
- `reason`：去掉 "Error" 后缀的 UPPER_SNAKE_CASE 形式 A2A 错误类型（如 `TASK_NOT_FOUND`、`TASK_NOT_CANCELABLE`）；
- `domain`：设为 `"a2a-protocol.org"`。

A2A 错误类型到 HTTP 状态码的完整映射见[第 5.4 节（错误码映射）](#54-error-code-mappings)。

**错误响应示例：**

```http
HTTP/1.1 404 Not Found
Content-Type: application/a2a+json

{
  "error": {
    "code": 404,
    "status": "NOT_FOUND",
    "message": "The specified task ID does not exist or is not accessible",
    "details": [
      {
        "@type": "type.googleapis.com/google.rpc.ErrorInfo",
        "reason": "TASK_NOT_FOUND",
        "domain": "a2a-protocol.org",
        "metadata": {
          "taskId": "task-123",
          "timestamp": "2025-11-09T10:30:00.000Z"
        }
      }
    ]
  }
}
```

`taskId`、`timestamp` 等扩展字段提供额外上下文以帮助诊断错误。

### 11.7. 流式

<span id="stream-response"></span>

REST 流式使用 Server-Sent Events，其 `data` 字段包含协议数据对象的 JSON 序列化：

```http
POST /message:stream
Content-Type: application/a2a+json

{ /* SendMessageRequest object */ }
```

**引用对象：** [`SendMessageRequest`](#321-sendmessagerequest)

**响应：**

```http
HTTP/1.1 200 OK
Content-Type: text/event-stream

data: { /* StreamResponse object */ }

data: { /* StreamResponse object */ }
```

**引用对象：** [`StreamResponse`](#323-stream-response)

流式响应是简单的线性有序序列：首先是一个 `Task`（或单个 `Message`），然后是零个或多个状态/产出物更新事件，直到任务达到终态或中断状态，此时流关闭。实现应当避免对事件重排，并可以选择在关闭前重新发送最终 `Task` 快照。

## 12. 自定义绑定指南

虽然 A2A 协议提供三种标准绑定（JSON-RPC、gRPC、HTTP+JSON/REST），实现者仍可以创建自定义协议绑定以支持额外的传输机制或通信模式。自定义绑定必须遵守[第 5 章（协议绑定要求与互操作性）](#5-protocol-binding-requirements-and-interoperability)定义的所有要求。本节提供开发自定义绑定的额外指南。

### 12.1. 绑定要求

自定义协议绑定必须：

1. **实现所有核心操作：** 支持[第 3 章（A2A 协议操作）](#3-a2a-protocol-operations)定义的所有操作；
2. **保留数据模型：** 使用与[第 4 章（协议数据模型）](#4-protocol-data-model)功能等价的数据结构；
3. **保持语义：** 确保操作行为与抽象操作定义一致；
4. **完整文档化：** 提供全面的绑定规范文档。

### 12.2. 数据类型映射

自定义绑定必须为以下类型提供清晰映射：

- **Protocol Buffer 类型：** 定义每种 Protocol Buffer 消息类型如何表示；
- **时间戳：** 遵循[第 5.6.1 节（时间戳）](#561-timestamps)的约定；
- **二进制数据：** 指定二进制内容的编码（如文本协议使用 base64）；
- **枚举：** 定义枚举值的表示（如字符串、整数）。

### 12.3. 服务参数传输

如[第 3.2.6 节（服务参数）](#326-service-parameters)所规定，自定义协议绑定必须说明服务参数如何传输。绑定规范必须涵盖：

1. **传输机制：** 传输服务参数键值对的协议特定方法；
2. **值约束：** 对服务参数值的任何限制（如字符编码、大小限制）；
3. **保留名称：** 绑定自身保留的服务参数名；
4. **回退策略：** 当协议缺少原生请求头支持时如何处理（例如在 metadata 中传递服务参数）。

**文档要求示例：**

- **支持原生请求头：** “服务参数使用 HTTP 请求头传输。服务参数键不区分大小写，且必须符合 RFC 7230。服务参数值必须是 UTF-8 字符串。”
- **无请求头的协议：** “服务参数被序列化为 JSON 对象，并在请求 metadata 字段 `a2a-service-parameters` 中传输。”

### 12.4. 错误映射

自定义绑定必须：

1. **映射标准错误：** 为[第 3.2.2 节（错误处理）](#332-error-handling)定义的所有 A2A 特定错误类型提供映射；
2. **保留错误信息：** 确保客户端可以访问错误详情；
3. **使用恰当的码：** 在适用时映射到协议原生错误码；
4. **文档化错误格式：** 明确错误响应的结构。

### 12.5. 流式支持

若绑定支持流式操作：

1. **定义流机制：** 说明流式如何实现（如 WebSockets、长轮询、分块编码）；
2. **事件顺序：** 明确流式事件的顺序保证；
3. **重连：** 定义连接中断与恢复时的行为；
4. **流终止：** 说明如何发出流完成信号。

若不支持流式，绑定必须在 Agent Card 中清楚记录这一限制。

### 12.6. 认证与授权

自定义绑定必须：

1. **支持标准方案：** 实现 Agent Card 中声明的认证方案；
2. **文档化集成方式：** 说明凭证在协议中如何传输；
3. **处理质询：** 定义认证质询如何传达；
4. **保持安全：** 遵循传输协议的安全最佳实践。

### 12.7. Agent Card 声明

自定义绑定必须在 Agent Card 中声明：

1. **传输标识符：** 使用 URI 标识绑定（见[第 5.8 节](#58-custom-binding-identification)）；
2. **端点 URL：** 提供该绑定可用的完整 URL。

**示例：**

```json
{
  "supportedInterfaces": [
    {
      "url": "wss://agent.example.com/a2a/websocket",
      "protocolBinding": "https://example.com/bindings/websocket/v1"
    }
  ]
}
```

### 12.8. 互操作性测试

自定义绑定实现者应当：

1. **对照参考实现测试：** 验证行为与标准绑定一致；
2. **记录差异：** 清楚注明与标准绑定行为的任何偏差；
3. **提供示例：** 包含请求和响应示例；
4. **测试边界情况：** 验证对错误条件、大载荷和长时任务的处理。

## 13. 安全考虑

本节汇总实现和运行 A2A 智能体的安全指南与最佳实践。更多企业安全考虑见[企业级特性](./topics/enterprise-ready.md)。

### 13.1. 数据访问与授权范围

实现必须基于已认证调用方的授权边界确保恰当的范围限制。这适用于所有访问或列出任务及其他资源的操作。

**授权原则：**

- 服务端必须对每个 [A2A 协议操作](#3-a2a-protocol-operations)请求实施授权检查；
- 实现必须按智能体授权模型定义的调用方授权访问边界限定结果范围；
- 即使请求中未指定 `contextId` 或其他过滤参数，实现也必须将结果限定在调用方授权访问边界内；
- 授权模型由智能体定义，可以基于：
    - 用户身份（基于用户的授权）；
    - 组织角色或用户组（基于角色的授权）；
    - 项目或工作区成员关系（基于项目的授权）；
    - 组织或租户边界（多租户授权）；
    - 特定于智能体领域的自定义授权逻辑。

**需要范围限制的操作：**

- [`List Tasks`](#314-list-tasks)：必须仅返回根据智能体授权模型对已认证客户端可见的任务；
- [`Get Task`](#313-get-task)：必须根据智能体授权模型验证已认证客户端是否有权访问所请求任务；
- 任务相关操作（取消、订阅、推送通知配置）：必须根据智能体授权模型验证客户端具有恰当访问权限。

**实现要求：**

- 授权边界由每个智能体的授权模型定义，而非协议规定；
- 授权检查必须在任何可能泄露授权范围之外资源是否存在的数据库查询或操作之前进行；
- 智能体应当记录其授权模型和访问控制策略。

另见[第 3.1.4 节 List Tasks（安全说明）](#314-list-tasks)中针对具体操作的要求。

### 13.2. 推送通知安全

实现推送通知时，智能体（作为 webhook 调用方）和客户端（作为 webhook 接收方）都负有安全责任。

**智能体（Webhook 调用方）要求：**

- 智能体必须按 [`PushNotificationConfig.authentication`](#432-authenticationinfo) 的规定在 webhook 请求中包含认证凭证；
- 智能体应当为 webhook 请求设置合理超时（建议 10–30 秒）；
- 智能体应当对失败投递实现带指数退避的重试逻辑；
- 连续失败达到配置次数后，智能体可以停止尝试投递；
- 智能体应当校验 webhook URL 以防止 SSRF（服务端请求伪造）攻击：
    - 拒绝私有 IP 段（127.0.0.0/8、10.0.0.0/8、172.16.0.0/12、192.168.0.0/16）；
    - 拒绝 localhost 和链路本地地址；
    - 在适当场景使用 URL 允许列表。

**客户端（Webhook 接收方）要求：**

- 客户端必须使用所提供的认证凭证验证 webhook 的真实性；
- 客户端应当校验载荷中的任务 ID 与其创建的预期任务匹配；
- 客户端必须以 HTTP 2xx 状态码响应以确认成功接收；
- 由于可能重复投递，客户端应当幂等地处理通知；
- 客户端应当实施限流以防止 webhook 洪泛；
- 客户端应当为 webhook URL 使用 HTTPS 端点以确保机密性。

**配置安全：**

- Webhook URL 应当使用 HTTPS 以保护传输中载荷的机密性；
- [`TaskPushNotificationConfig`](#431-taskpushnotificationconfig) 中的认证令牌应当被视为密钥并定期轮换；
- 智能体应当安全存储推送通知配置和凭证；
- 客户端应当为每项推送通知配置使用唯一的、单一用途的令牌。

另见[第 4.3 节 推送通知对象](#43-push-notification-objects)和[第 4.3.3 节 推送通知载荷](#433-push-notification-payload)。

### 13.3. 扩展 Agent Card 访问控制

扩展 Agent Card 功能允许智能体向已认证客户端提供超出公开 Agent Card 范围的额外能力或信息。

**访问控制要求：**

- [`Get Extended Agent Card`](#3111-get-extended-agent-card) 操作必须要求认证；
- 智能体必须使用公开 `AgentCard.securitySchemes` 和 `AgentCard.security` 字段中声明的方案之一对请求认证；
- 智能体可以根据已认证客户端的身份或授权级别返回不同的扩展卡片内容；
- 智能体应当设置恰当的缓存头，以控制客户端对扩展卡片的缓存。

**基于能力的访问：**

- 扩展卡片可以包含公开卡片中没有的额外技能；
- 扩展卡片可以暴露更详细的能力信息（如速率限制、配额）；
- 扩展卡片可以包含组织特定或用户特定的配置；
- 智能体应当记录不同认证级别下可用的能力。

**安全考虑：**

- 扩展卡片不应包含一旦泄露可能被利用的敏感信息（如内部服务 URL、未掩码的凭证）；
- 在扩展卡片中返回特权信息前，智能体必须验证客户端具有恰当权限；
- 获取扩展卡片的客户端应当在已认证会话期间，用扩展版本替换其缓存的公开 Agent Card；
- 智能体应当恰当地为扩展卡片版本化，并响应客户端缓存失效处理。

**可用性声明：**

- 智能体通过 `AgentCard.capabilities.extendedAgentCard` 声明扩展卡片支持；
- 当 `capabilities.extendedAgentCard` 为 `false` 或不存在时，该操作必须返回 [`UnsupportedOperationError`](#332-error-handling)；
- 当声明支持但未配置扩展卡片时，该操作必须返回 [`ExtendedAgentCardNotConfiguredError`](#332-error-handling)。

另见[第 3.1.11 节 Get Extended Agent Card](#3111-get-extended-agent-card)和[第 3.3.4 节 能力校验](#334-capability-validation)。

### 13.4. 通用安全最佳实践

**传输安全：**

- 生产部署必须使用加密通信（基于 HTTP 的绑定使用 HTTPS，gRPC 使用 TLS）；
- 实现应当使用现代 TLS 配置（推荐 TLS 1.3+）和强密码套件；
- 使用基于 HTTP 的绑定时，智能体应当强制启用 HSTS（HTTP Strict Transport Security）头；
- 实现应当禁用已废弃的 SSL/TLS 版本（SSLv3、TLS 1.0、TLS 1.1）。

**输入校验：**

- 智能体必须在处理前校验所有输入参数；
- 智能体应当对消息大小、文件大小和请求复杂度设置合理限制；
- 智能体应当清理或校验文件内容类型，并拒绝意外的媒体类型。

**凭证管理：**

- API key、令牌和其他凭证必须作为密钥对待；
- 凭证应当定期轮换；
- 凭证应当仅通过加密连接传输；
- 智能体应当实现凭证吊销机制；
- 智能体应当记录认证失败并实施限流，以防止暴力破解。

**审计与监控：**

- 智能体应当记录安全相关事件（认证失败、授权拒绝、可疑请求）；
- 智能体应当对异常模式（快速创建任务、过多取消）实施监控；
- 智能体应当为敏感操作提供审计追踪；
- 除非必要且受到恰当保护，日志不得包含敏感信息（凭证、个人数据）。

**限流与防滥用：**

- 智能体应当对所有操作实施限流；
- 超过限流时，智能体应当返回恰当的错误响应；
- 智能体可以对不同操作或用户层级实施不同限流。

**数据隐私：**

- 智能体必须遵守适用的数据保护法规；
- 智能体应当为用户提供请求删除其数据的机制；
- 智能体应当实施恰当的数据保留策略；
- 智能体应当尽量减少对敏感或个人信息的日志记录。

**自定义绑定安全：**

- 自定义协议绑定必须在其规范中处理安全考虑；
- 自定义绑定应当遵循与标准绑定相同的安全原则；
- 自定义绑定必须记录认证集成和凭证传输方式。

另见[第 12.6 节 认证与授权（自定义绑定）](#126-authentication-and-authorization)。

## 14. IANA 考虑

本节提供 A2A 协议媒体类型、HTTP 头和 well-known URI 的注册模板，拟提交给互联网号码分配局（IANA）。

### 14.1. 媒体类型注册

#### 14.1.1. application/a2a+json

**类型名（Type name）：** `application`

**子类型名（Subtype name）：** `a2a+json`

**必填参数：** 无

**可选参数：**

- 无

**编码考虑：** 二进制（JSON 文本必须使用 UTF-8 编码）。

**安全考虑：**

该媒体类型与 RFC 8259 第 12 节所述所有基于 JSON 的格式具有共同的安全考虑。此外：

- 处理前必须依据 A2A 协议 schema 校验内容；
- 实现必须清理用户提供的内容以防止注入攻击；
- 必须校验 A2A 消息中的文件引用，以防止服务端请求伪造（SSRF）；
- 必须按 A2A 规范第 7 章实施认证与授权；
- 任务历史和产出物中的敏感信息必须按适用数据保护法规受到保护。

**互操作性考虑：**

A2A 协议支持多种协议绑定。本媒体类型用于 HTTP+JSON/REST 绑定。

**已发布规范：**

Agent2Agent (A2A) Protocol Specification，见：<https://a2a-protocol.org/latest/specification>

**使用该媒体类型的应用：**

实现 A2A 协议进行智能体间通信的 AI 智能体平台、智能体工作流系统、多智能体协作工具和企业自动化系统。

**片段标识符考虑：** 无。

**附加信息：**

- **该类型的已废弃别名：** 无；
- **魔数（Magic number(s)）：** 无；
- **文件扩展名：** .a2a.json；
- **Macintosh 文件类型代码：** TEXT。

**进一步信息联系人：**

A2A Protocol Working Group，<a2a-protocol@example.org>

**预期用途：** COMMON

**使用限制：** 无

**作者：** A2A Protocol Working Group

**变更控制者：** A2A Protocol Working Group

**临时注册：** 否

### 14.2. HTTP 头字段注册

> 注：以下 HTTP 头表示[第 3.2.6 节](#326-service-parameters)定义的抽象 A2A 服务参数在基于 HTTP 的协议绑定中的实现。这些注册特定于 HTTP/HTTPS 传输。

#### 14.2.1. A2A-Version 头

**头字段名：** A2A-Version

**适用协议：** HTTP

**状态：** Standard

**作者/变更控制者：** A2A Protocol Working Group

**规范文档：** A2A 协议规范第 3.2.5 节。

**相关信息：**

A2A-Version 头字段指示客户端正在使用的 A2A 协议版本。其值必须采用 `Major.Minor` 格式（如 `"0.3"`）。若智能体不支持该版本，返回 `VersionNotSupportedError`。

**示例：**

```text
A2A-Version: 0.3
```

#### 14.2.2. A2A-Extensions 头

**头字段名：** A2A-Extensions

**适用协议：** HTTP

**状态：** Standard

**作者/变更控制者：** A2A Protocol Working Group

**规范文档：** A2A 协议规范第 3.2.5 节。

**相关信息：**

A2A-Extensions 头字段包含以逗号分隔的扩展 URI 列表，表示客户端希望在本次请求中使用的扩展。扩展使智能体能够在保持向后兼容的同时提供核心 A2A 规范之外的额外功能。

**示例：**

```text
A2A-Extensions: https://example.com/extensions/geolocation/v1,https://standards.org/extensions/citations/v1
```

### 14.3. Well-Known URI 注册

**URI 后缀：** agent-card.json

**变更控制者：** A2A Protocol Working Group

**规范文档：** A2A 协议规范第 8.2 节。

**相关信息：**

`.well-known/agent-card.json` URI 提供了一个标准化位置，用于发现 A2A 智能体的能力、支持的协议、认证要求和可用技能。该 URI 处的资源必须返回 A2A 规范第 4.4.1 节定义的 AgentCard 对象。

**状态：** Permanent

**安全考虑：**

- Agent Card 可以包含关于智能体能力的公开信息，但不应包含敏感凭证或内部实现细节；
- 实现应当支持 HTTPS，以确保 Agent Card 的真实性和完整性；
- Agent Card 可以按 AgentCardSignature 对象（第 4.4.7 节）的规定使用 JSON Web Signature（JWS）签名；
- 存在签名时，客户端应当验证签名，以确保 Agent Card 未被篡改；
- 通过认证端点获取的扩展 Agent Card（第 3.1.11 节）可以包含额外信息，并且必须实施恰当的访问控制。

**示例：**

```text
https://agent.example.com/.well-known/agent-card.json
```

---

## 附录 A. 迁移与旧版兼容性

本附录列出被重命名的协议消息和对象、其旧标识符，以及计划中的废弃/移除时间表。在声明的最早移除版本之前，所有旧名称和锚点必须保持可解析。

| 旧名称 | 当前名称 | 最早移除版本 | 说明 |
| :--- | :--- | :--- | :--- |
| `MessageSendParams` | `SendMessageRequest` | >= 0.5.0 | 为清晰起见重命名请求载荷（request 与 params 之辨） |
| `SendMessageSuccessResponse` | `SendMessageResponse` | >= 0.5.0 | 统一成功响应命名 |
| `SendStreamingMessageSuccessResponse` | `StreamResponse` | >= 0.5.0 | 更短、与绑定无关的流式响应名 |
| `SetTaskPushNotificationConfigRequest` | `CreateTaskPushNotificationConfigRequest` | >= 0.5.0 | 显式表达“创建”意图 |
| `ListTaskPushNotificationConfigSuccessResponse` | `ListTaskPushNotificationConfigsResponse` | >= 0.5.0 | 一致地移除响应后缀 |
| `GetAuthenticatedExtendedCardRequest` | `GetExtendedAgentCardRequest` | >= 0.5.0 | 从命名中移除 "Authenticated" |

计划生命周期（示例时间线，按发布策略调整）：

1. 0.3.x：引入新名称；记录旧名称；添加别名。
2. 0.4.x：在 SDK 和 schema 中将旧名称标记为“已废弃”；添加警告说明。
3. ≥0.5.0：经评审后旧名称可被移除；更新迁移附录。

### A.1 旧版文档锚点

隐藏的锚点 span 用于保留旧的入站链接：

<!-- Legacy inbound link compatibility anchors (old spec numbering & names) -->
<span id="32-supported-transport-protocols"></span>
<span id="324-transport-extensions"></span>
<span id="35-method-mapping-and-naming-conventions"></span>
<span id="5-agent-discovery-the-agent-card"></span>
<span id="53-recommended-location"></span>
<span id="55-agentcard-object-structure"></span>
<span id="56-transport-declaration-and-url-relationships"></span>
<span id="563-client-transport-selection-rules"></span>
<span id="57-sample-agent-card"></span>
<span id="6-protocol-data-objects"></span>
<span id="61-task-object"></span>
<span id="610-taskpushnotificationconfig-object"></span>
<span id="611-json-rpc-structures"></span>
<span id="612-jsonrpcerror-object"></span>
<span id="63-taskstate-enum"></span>
<span id="69-pushnotificationauthenticationinfo-object"></span>
<span id="711-messagesendparams-object"></span>
<span id="72-messagestream"></span>
<span id="721-sendstreamingmessageresponse-object"></span>
<span id="731-taskqueryparams-object"></span>
<span id="741-listtasksparams-object"></span>
<span id="742-listtasksresult-object"></span>
<span id="751-taskidparams-object-for-taskscancel-and-taskspushnotificationconfigget"></span>
<span id="77-taskspushnotificationconfigget"></span>
<span id="771-gettaskpushnotificationconfigparams-object-taskspushnotificationconfigget"></span>
<span id="781-listtaskpushnotificationconfigparams-object-taskspushnotificationconfiglist"></span>
<span id="791-deletetaskpushnotificationconfigparams-object-taskspushnotificationconfigdelete"></span>
<span id="8-error-handling"></span>
<span id="82-a2a-specific-errors"></span>
<!-- Legacy renamed message/object name anchors -->
<span id="messagesendparams"></span>
<span id="sendmessagesuccessresponse"></span>
<span id="sendstreamingmessagesuccessresponse"></span>
<span id="settaskpushnotificationconfigrequest"></span>
<span id="listtaskpushnotificationconfigsuccessresponse"></span>
<span id="getauthenticatedextendedcardrequest"></span>
<span id="938-agentgetauthenticatedextendedcard"></span>

每个旧版 span 应放置在当前对象标题附近（在详细对象章节编辑时插入）。若曾存在带数字前缀的精确锚点（如 `#414-message`），且已知其历史形式，应额外添加匹配该形式的 span。

### A.2 迁移指南

客户端实现应当：

- 对所有新集成立即优先使用新名称；
- 在 schema/类型允许时实现双重处理（如联合类型或向后兼容解码器）；
- 在首次废弃公告版本之后，收到旧命名对象时记录警告。

服务端实现可以：

- 在重叠期内同时接受旧形式和当前形式的请求消息；
- 响应中仅输出当前形式（推荐），并提供明确的升级说明。

#### A.2.1 破坏性变更：移除 Kind 鉴别字段

**1.0 版本在多态对象的表示方式上引入破坏性变更**，影响 `Part` 类型和流式事件类型。

**旧模式（v0.3.x）：**

对象使用内联 `kind` 字段作为鉴别器来标识对象类型：

**示例 1 - TextPart：**

```json
{
  "kind": "text",
  "text": "Hello, world!"
}
```

**示例 2 - FilePart：**

```json
{
  "kind": "file",
  "file": {
    "name": "diagram.png",
    "mimeType": "image/png",
    "fileWithBytes": "iVBORw0KGgo..."
  }
}
```

**当前模式（v1.0）：**

对象现在使用 **JSON 成员名本身**标识类型。成员名充当鉴别器，值结构取决于具体类型：

**示例 1 - TextPart：**

```json
{
  "text": "Hello, world!"
}
```

**示例 2 - FilePart：**

```json
{
  "raw": "iVBORw0KGgo...",
  "filename": "diagram.png",
  "mediaType": "image/png"
}
```

**受影响类型：**

1. **Part 联合类型：**
   - **TextPart**：
     - 旧：`{ "kind": "text", "text": "..." }`
     - 新：`{ "text": "..." }`（成员存在即鉴别）
   - **FilePart**：
     - 旧：`{ "kind": "file", "file": { "name": "...", "mimeType": "...", "fileWithBytes": "..." } }`
     - 新：`{ "raw": "...", "filename": "...", "mediaType": "..." }`（或用 `url` 替代 `raw`）
   - **DataPart**：
     - 旧：`{ "kind": "data", "data": {...} }`
     - 新：`{ "data": {...}, "mediaType": "application/json" }`

2. **流式事件类型：**
   - **TaskStatusUpdateEvent**：
     - 旧：`{ "kind": "status-update", "taskId": "...", "status": {...} }`
     - 新：`{ "statusUpdate": { "taskId": "...", "status": {...} } }`
   - **TaskArtifactUpdateEvent**：
     - 旧：`{ "kind": "artifact-update", "taskId": "...", "artifact": {...} }`
     - 新：`{ "artifactUpdate": { "taskId": "...", "artifact": {...} } }`

**迁移策略：**

对于从 0.3.x 之前版本升级的**客户端**：

1. 更新解析器，使其预期以成员名作为鉴别器的包装对象；
2. 构造请求时使用新的包装格式；
3. 基于智能体 `supportedInterfaces` 条目中的 `protocolVersion` 实现版本检测；
4. 考虑在过渡期内通过检测并处理两种格式来保持向后兼容。

对于从 0.3.x 之前版本升级的**服务端**：

1. 更新序列化逻辑以输出包装对象；
2. **破坏性：** `kind` 字段不再是协议的一部分，不应再输出；
3. 更新反序列化逻辑以预期带成员名的包装对象；
4. 确保 AgentCard 中的每个 `AgentInterface` 声明正确的 `protocolVersion`（如 `"1.0"` 或更高）。

**理由：**

此变更与现代 API 设计实践及 Protocol Buffers 的 `oneof` 语义一致，即字段名本身充当类型鉴别器。该方式：

- 减少冗余（无需同时有字段名和 `kind` 值）；
- 使 JSON-RPC 与 gRPC 表示更紧密对齐；
- 简化从 schema 定义生成代码；
- 消除在 schema 语言中表示继承结构的需要；
- 提升强类型语言中的类型安全。

#### A.2.2 破坏性变更：扩展 Agent Card 字段迁移位置

**1.0 版本将扩展 Agent Card 能力**从顶层字段迁移到 capabilities 对象，以保持架构一致性。

**旧结构（1.0 之前）：**

```json
{
  "supportsExtendedAgentCard": true,
  "capabilities": {
    "streaming": true
  }
}
```

**当前结构（1.0+）：**

```json
{
  "capabilities": {
    "streaming": true,
    "extendedAgentCard": true
  }
}
```

**Proto 变更：**

- 移除：`AgentCard.supports_extended_agent_card`（字段 13）；
- 新增：`AgentCapabilities.extended_agent_card`（字段 5）。

**迁移步骤：**

对于**智能体实现**：

1. 从顶层 AgentCard 移除 `supportsExtendedAgentCard`；
2. 在 `capabilities` 对象中添加 `extendedAgentCard`；
3. 更新校验为：`agentCard.capabilities?.extendedAgentCard`。

对于**客户端实现**：

1. 更新能力检查为：`agentCard.capabilities?.extendedAgentCard`；
2. 临时回退（过渡期）：

   ```javascript
   const supported = agentCard.capabilities?.extendedAgentCard ||
                     agentCard.supportsExtendedAgentCard;
   ```

3. 待智能体生态完成迁移后移除回退。

对于 **SDK 开发者**：

1. 从更新后的 proto 重新生成代码；
2. 更新类型定义；
3. 在发布说明中记录该破坏性变更。

**理由：**

所有启用特定操作的可选特性（`streaming`、`pushNotifications`）都位于 `AgentCapabilities` 中。迁移 `extendedAgentCard` 可实现：

- 架构一致性；
- 更好的可发现性；
- 语义正确性（它本身是一种能力）。

### A.3 未来自动化

一旦 proto→schema 生成流水线落地，本附录将部分自动生成（旧名称映射表来自维护中的清单）。在此之前，编辑必须手动完成，并在影响 `a2a.proto` 的 PR 中评审。

## 附录 B. 与 MCP（模型上下文协议）的关系

A2A 与 MCP 是为智能体系统不同方面设计的互补协议：

- **[模型上下文协议（MCP）](https://modelcontextprotocol.io/)：** 聚焦于标准化 AI 模型和智能体如何连接并交互**工具、API、数据源及其他外部资源**。它定义描述工具能力（类似 LLM 的函数调用）、传递输入和接收结构化输出的方式。可以把 MCP 看作智能体*使用*某项具体能力或访问某个资源的“操作手册”。
- **Agent2Agent 协议（A2A）：** 聚焦于标准化独立的、通常不透明的 **AI 智能体如何作为对等方彼此通信与协作**。A2A 提供应用层协议，使智能体能够相互发现、协商交互方式、管理共享任务，并交换会话上下文或复杂结果。它关注智能体之间如何*合作*或*委派*工作。

**二者如何协同：**

A2A 客户端智能体可能请求 A2A 服务端智能体执行复杂任务。服务端智能体进而可能使用 MCP 与若干底层工具、API 或数据源交互，以收集信息或执行完成该 A2A 任务所需的操作。

更详细的比较见 [A2A 与 MCP 指南](./topics/a2a-and-mcp.md)。

---

