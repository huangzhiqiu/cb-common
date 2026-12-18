# A2A 协议入门教程（从零开始）

> 面向完全没有接触过多智能体协议的同学。
> 目标：读完之后你能说清楚 A2A 是什么、解决什么问题、由哪几个零件组成、一次调用长什么样，并且知道怎么动手写第一个 Agent。

---

## 0. 这份文档怎么用

目录里一共有这些文件，先别急着全打开：

| 文件 | 作用 | 什么时候看 |
| :--- | :--- | :--- |
| `A2A协议入门教程.md` | 就是你正在看的这份，用人话讲原理 | **先从头读到尾** |
| `A2A协议完整规范.md` | 官方规范全文（约 3600 行 Markdown） | 写代码卡住时按章节查 |
| `a2a.proto` | 协议的"宪法"：所有数据结构的形式化定义 | 想知道某个字段类型时查 |
| `官方-什么是A2A.md` | 官方简短介绍 | 需要英文原版表述时看 |
| `官方-核心概念.md` | 官方概念表 | 同上 |
| `v1.0版本变更说明.md` | v0.3 → v1.0 改了什么 | 你看到旧教程对不上时看 |

**建议节奏**：本文第 1～4 章通读一遍（约 25 分钟），然后跳到第 7 章看一次完整调用，剩下的按需回来查。

---

## 1. 先说痛点：为什么需要这么一个协议

假设你所在的公司有三种 AI 能力：

- 一个客服 Agent，擅长处理退换货
- 一个财务 Agent，擅长算账和开发票
- 一个物流 Agent，擅长查运单

现在用户问："我上周买的东西要退，能退多少钱？"

理想情况下，客服 Agent 应该自己去找财务和物流问。但现实是：

- 客服 Agent 是 Python + LangGraph 写的
- 财务 Agent 是 Java + Spring AI 写的
- 物流 Agent 是某 SaaS 厂商提供的，代码你根本看不到

**每加一条"A 找 B 办事"的线，就要写一套定制胶水代码**：A 要知道 B 的 URL、B 的鉴权方式、B 的请求格式、B 的返回格式、B 报错怎么解析……N 个 Agent 就有 N² 条胶水线。

这跟 2000 年代"每接一个第三方支付就写一套对接代码"是一模一样的困境。当时是 HTTP + REST 把这件事标准化了。

**A2A 就是 Agent 世界的这套标准。** 它规定：

> 只要你的 Agent 实现了 A2A，别的 Agent 不需要任何定制代码，就能发现你、把活派给你、拿到结果。

一句话记住区别：

- **MCP**：让 Agent 会**用工具**（Agent ↔ 工具/数据）
- **A2A**：让 Agent 会**找人办事**（Agent ↔ Agent）

---

## 2. 一张图看懂它和 MCP 的关系

两者不是竞争，是上下两层：

```mermaid
flowchart TB
    subgraph Left["Agent A（你的客服 Agent）"]
        A1["LLM 推理"]
        A2["本地子 Agent"]
    end
    subgraph Right["Agent B（外部财务 Agent）"]
        B1["别人的 LLM"]
        B2["别人的框架"]
    end

    Left <-->|"A2A<br/>横向：Agent 之间协作"| Right

    A1 <-->|MCP<br/>纵向：接工具| T1["数据库 / 内部 API"]
    B1 <-->|MCP| T2["ERP / 开票系统"]
```

官方原话是 **"MCP 是纵向集成层，A2A 是横向编排层"**。
你完全可以只用 MCP 不用 A2A（单 Agent 场景），也可以两个都用（多 Agent 协作场景）。

> 记忆法：**MCP 管"向下伸手"，A2A 管"横向握手"。**

---

## 3. 三个最核心的比喻

在看字段之前，先用三个现实比喻把概念钉住。

### 3.1 Agent Card = 名片 / 菜单

你去一家餐厅，先看门口的菜单：卖什么、多少钱、营业时间。

Agent Card 就是这个菜单，是一个**公开的 JSON 文件**，放在对方域名的固定位置：

```
https://财务agent.example.com/.well-known/agent-card.json
```

别人只要拿到这个 URL，就知道：

- 你能干什么（`skills`：开发票、查账、核销）
- 怎么联系你（`supportedInterfaces`：URL + 用哪种协议）
- 要什么凭证（`securitySchemes`：要 Bearer Token）
- 你支不支持流式返回、支不支持推送通知（`capabilities`）

**关键点：名片上只写"我能做什么"，绝不写"我怎么做到的"。** 这是 A2A 的设计底线，下面会反复提到。

### 3.2 Task = 一张工单

别的 Agent 把活派给你，这个活不是"一次对话"，而是**一张带状态的工单**。

工单有唯一编号（`id`），会经历"已提交 → 处理中 → 已完成"这样的状态变化，可以中途被取消，也可以在跑完之后产出交付物。这就比"发个 HTTP 请求等返回"强得多——因为真实任务经常要跑几分钟、要来回确认、要中途查进度。

### 3.3 Message / Part / Artifact = 对话内容 vs 交付物

- **Message**：一句话/一个来回，有角色（谁说的），由若干个 Part 组成
- **Part**：内容的最小单位，可以是纯文本、文件、URL、结构化 JSON
- **Artifact**：任务**产出的结果**，比如一份报告、一张图、一个表格

区别 Message 和 Artifact 很重要：

> **Message 是"过程"，Artifact 是"成果"。**
> 中间告诉你"我正在查数据库"是 Message；最后那份 PDF 报告是 Artifact。

---

## 4. 核心概念逐个拆

下面每个概念都配了对应字段，字段以 `a2a.proto` 为准（JSON 里字段名是 camelCase，比如 `context_id` 写成 `contextId`）。

### 4.1 两个角色：Client 与 Server

| 角色 | 官方叫法 | 通俗说 |
| :--- | :--- | :--- |
| 发起方 | A2A Client | 派活的那个 Agent |
| 接收方 | A2A Server / Remote Agent | 干活的那个 Agent |

注意这是**单次交互中的位置**，不是身份。同一个 Agent 在 A 场景里是 Client，在 B 场景里可能是 Server。这种对等性是多 Agent 协作能成立的前提。

### 4.2 Agent Card（智能体名片）

核心字段（v1.0）：

```json
{
  "name": "GeoSpatial Route Planner Agent",
  "description": "提供路线规划、交通分析和自定义地图生成",
  "supportedInterfaces": [
    {"url": "https://geo.example.com/a2a/v1", "protocolBinding": "JSONRPC", "protocolVersion": "1.0"},
    {"url": "https://geo.example.com/a2a/grpc", "protocolBinding": "GRPC", "protocolVersion": "1.0"}
  ],
  "provider": {"organization": "Example Geo Inc.", "url": "https://example.com"},
  "version": "1.2.0",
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
  "securityRequirements": [{"schemes": {"google": {"list": ["openid", "profile"]}}}],
  "defaultInputModes": ["application/json", "text/plain"],
  "defaultOutputModes": ["application/json", "image/png"],
  "skills": [
    {
      "id": "route-optimizer-traffic",
      "name": "考虑实时路况的路线优化",
      "description": "计算两点或多点之间的最优驾车路线，考虑实时路况、封路和用户偏好",
      "tags": ["maps", "routing", "traffic"],
      "examples": ["从公司到机场，避开收费路段怎么走？"],
      "inputModes": ["application/json", "text/plain"],
      "outputModes": ["application/json", "text/html"]
    }
  ]
}
```

几个容易忽略但很实用的字段：

- **`supportedInterfaces`**：一个 Agent 可以同时暴露 JSON-RPC、gRPC、REST 三套接口，**排在第一个的是首选**。客户端实现方可以挑最顺手的。
- **`capabilities`**：这是"能力开关"，客户端发请求前要先看。对方 `streaming: false`，你就别调流式接口，会直接报 `UnsupportedOperationError`。
- **`skills[].examples`**：给 LLM 看的示例提示词。上层 Agent 就是靠这个判断"这个活该不该派给对面"。
- **`securitySchemes`**：直接用 OpenAPI 3.2 的 Security Scheme 定义，所以 OAuth2、OIDC、mTLS、API Key 全都支持。
- **`signatures`**：Agent Card 可以用 JWS 签名，防止别人伪造一个名片骗你的 Agent 把数据送出去。

**发现方式有三种**（规范里没规定注册中心的 API，这点是现状）：

1. **Well-Known URI**：`https://{domain}/.well-known/agent-card.json`（推荐）
2. **注册中心**：企业内/公开的 Agent 目录，按 skill、tag 检索
3. **直接配置**：配置文件里写死，或通过私有 API 拿

### 4.3 Task（任务）

```json
{
  "id": "task-uuid",
  "contextId": "context-uuid",
  "status": {
    "state": "TASK_STATE_WORKING",
    "message": {"role": "ROLE_AGENT", "parts": [{"text": "正在查询您的订单..."}]},
    "timestamp": "2026-12-17T10:00:00Z"
  },
  "artifacts": [],
  "history": [],
  "metadata": {}
}
```

- `id`：任务唯一编号，服务端生成（一般是 UUID）
- `contextId`：把相关的多个 Task 归到同一个"会话"里，实现多轮上下文
- `status`：当前状态 + 一句给用户看的说明 + 时间戳
- `artifacts`：产出物列表
- `history`：历史消息，可以用 `historyLength` 控制返回多少条（大数据量时很重要）

### 4.4 任务状态机（重点）

A2A 只有 9 个状态，但分成三类，**这个分类决定你能做什么操作**：

```mermaid
stateDiagram-v2
    [*] --> TASK_STATE_SUBMITTED: 客户端发来消息
    TASK_STATE_SUBMITTED --> TASK_STATE_WORKING: Agent 开始处理
    TASK_STATE_WORKING --> TASK_STATE_WORKING: 持续产出 Artifact
    TASK_STATE_WORKING --> TASK_STATE_INPUT_REQUIRED: 缺信息，要用户补充
    TASK_STATE_INPUT_REQUIRED --> TASK_STATE_WORKING: 用户补充后继续
    TASK_STATE_WORKING --> TASK_STATE_AUTH_REQUIRED: 需要额外授权
    TASK_STATE_AUTH_REQUIRED --> TASK_STATE_WORKING: 授权完成
    TASK_STATE_WORKING --> TASK_STATE_COMPLETED: 成功
    TASK_STATE_WORKING --> TASK_STATE_FAILED: 出错
    TASK_STATE_WORKING --> TASK_STATE_CANCELED: 被取消
    TASK_STATE_SUBMITTED --> TASK_STATE_REJECTED: 拒绝接单
    TASK_STATE_COMPLETED --> [*]
    TASK_STATE_FAILED --> [*]
    TASK_STATE_CANCELED --> [*]
    TASK_STATE_REJECTED --> [*]
```

三类要记牢：

| 类别 | 包含状态 | 含义 |
| :--- | :--- | :--- |
| **终态 Terminal** | `COMPLETED` / `FAILED` / `CANCELED` / `REJECTED` | 结束了，**不能再发消息**，发就报 `UnsupportedOperationError` |
| **中断态 Interrupted** | `INPUT_REQUIRED` / `AUTH_REQUIRED` | **暂停了，等你回复**，这是多轮交互的入口 |
| **进行态** | `SUBMITTED` / `WORKING` | 还在跑 |

> 代码里最容易踩的坑：把"任务已结束"和"任务卡住了"混为一谈。
> 终态要归档；中断态要主动回话。判断依据就是这两个集合。

### 4.5 Message 与 Part（过程）

```json
{
  "messageId": "msg-uuid",
  "role": "ROLE_USER",
  "contextId": "context-uuid",
  "taskId": "task-uuid",
  "parts": [
    {"text": "帮我查一下上周的订单"},
    {"url": "https://example.com/order.pdf", "mediaType": "application/pdf", "filename": "order.pdf"}
  ],
  "metadata": {}
}
```

- `role`：只有两个值，`ROLE_USER`（客户端发的）和 `ROLE_AGENT`（服务端发的）
- `messageId`：**由发送方生成**，用于去重和审计
- `contextId` / `taskId`：可选。服务端消息必须带 `contextId`；如果同时带 `taskId` 和 `contextId`，两者必须自洽
- `referenceTaskIds`：引用其他任务，做跨任务关联

**Part 是个"四选一"结构**（proto 里的 `oneof`），这是 A2A 支持多模态的根本：

| Part 类型 | 字段 | 用途 |
| :--- | :--- | :--- |
| 文本 | `text` | 普通对话 |
| 内联字节 | `raw` | 小文件，JSON 里是 base64 |
| 文件引用 | `url` | **大文件推荐走这个**，别塞 base64 |
| 结构化数据 | `data` | 任意 JSON，做结构化交互 |

外加 `mediaType`（MIME 类型）、`filename`、`metadata`。

> 实践建议：超过 1MB 的内容一律用 `url`。base64 会让 payload 膨胀 33%，还会撑爆网关。

### 4.6 Artifact（成果）

```json
{
  "artifactId": "artifact-uuid",
  "name": "Weather Report",
  "description": "今日天气报告",
  "parts": [{"text": "今天晴，最高 24℃"}],
  "metadata": {}
}
```

和 Message 长得很像，区别在于语义：**Artifact 是任务的可交付产物，可能被流式分块推送、可能被增量追加。**

对应两个流式事件：

- `TaskStatusUpdateEvent`：状态变了（开始干活、需要输入、完成……）
- `TaskArtifactUpdateEvent`：产出物有更新，带 `append`（是否追加到已有 Artifact）和 `lastChunk`（是否最后一块）

### 4.7 Context（上下文）

就是一个 ID，用来把"同一件事"的多个 Task 串起来。

比如一次预订行程，可能要开三个 Task：查航班、订酒店、订车。它们共享一个 `contextId`，这样每个 Agent 都知道"我们说的是同一趟旅行"。

> 注意：`contextId` 在规范里是**可选**的，而且它只是一个逻辑分组标识，**不是权限凭证**。安全分析论文 A2ABREAK 明确指出的漏洞之一就是"未受保护的 contextId 会导致跨客户端上下文注入"。生产实现里必须自己做隔离校验。

### 4.8 三种拿更新的方式

任务可能跑很久，怎么知道进度？A2A 给了三条路，按场景选：

| 方式 | 机制 | 适用场景 |
| :--- | :--- | :--- |
| **轮询** | 反复调 `GetTask` | 最简单，任务几秒到几分钟 |
| **流式 Streaming** | SSE（JSON-RPC/HTTP）或 gRPC stream，服务端持续推 | 任务几十秒，用户要看到实时进度 |
| **推送通知 Push** | 你给一个 webhook URL，服务端完成时 POST 过来 | **任务很长 / 客户端会掉线**（移动端、异步批处理） |

推送通知的配置是单独的资源（`TaskPushNotificationConfig`），可以增删查——这意味着你可以为一个任务挂多个 webhook。

---

## 5. 十一个核心操作

规范把所有能力收敛成 11 个操作。这是 v1.0 的完整清单，**记这张表就够了**：

| # | 功能 | JSON-RPC | gRPC | REST |
| :-- | :--- | :--- | :--- | :--- |
| 1 | 发消息 | `SendMessage` | `SendMessage` | `POST /message:send` |
| 2 | 发消息（流式） | `SendStreamingMessage` | `SendStreamingMessage` | `POST /message:stream` |
| 3 | 查任务 | `GetTask` | `GetTask` | `GET /tasks/{id}` |
| 4 | 列任务 | `ListTasks` | `ListTasks` | `GET /tasks` |
| 5 | 取消任务 | `CancelTask` | `CancelTask` | `POST /tasks/{id}:cancel` |
| 6 | 订阅任务更新 | `SubscribeToTask` | `SubscribeToTask` | `POST /tasks/{id}:subscribe` |
| 7 | 建推送配置 | `CreateTaskPushNotificationConfig` | 同名 | `POST /tasks/{id}/pushNotificationConfigs` |
| 8 | 查推送配置 | `GetTaskPushNotificationConfig` | 同名 | `GET /tasks/{id}/pushNotificationConfigs/{configId}` |
| 9 | 列推送配置 | `ListTaskPushNotificationConfigs` | 同名 | `GET /tasks/{id}/pushNotificationConfigs` |
| 10 | 删推送配置 | `DeleteTaskPushNotificationConfig` | 同名 | `DELETE /tasks/{id}/pushNotificationConfigs/{configId}` |
| 11 | 拿扩展名片 | `GetExtendedAgentCard` | 同名 | `GET /extendedAgentCard` |

只要实现这 11 个，任何 A2A 客户端都能和你对话。

### 关于 `returnImmediately`（很关键）

`SendMessage` 有个配置项 `returnImmediately`：

- `false`（默认）：**一直等到任务进入终态或中断态才返回**。适合短任务。
- `true`：一建好 Task 立刻返回，后续靠轮询/流式/推送拿结果。适合长任务。

选错的后果很直观：长任务用默认值，客户端会挂住几分钟甚至超时。

### 关于 `acceptedOutputModes`

发送时可以声明"我能接收什么格式"，服务端**应该**据此裁剪输出。比如你的前端渲染不了 HTML，就只声明 `application/json`，免得对面给你一堆 HTML 回来。

---

## 6. 三种传输绑定（Binding）

同一套协议语义，三种"普通话口音"：

| 维度 | JSON-RPC | gRPC | HTTP+JSON (REST) |
| :--- | :--- | :--- | :--- |
| 传输 | HTTP POST + JSON-RPC 2.0 | HTTP/2 + Protobuf | 标准 REST |
| 流式 | SSE (`text/event-stream`) | 原生 server stream | SSE |
| Content-Type | `application/a2a+json` | `application/grpc` | `application/a2a+json` |
| 方法命名 | PascalCase（`SendMessage`） | 同 proto | 路径 + HTTP 动词 |
| 优点 | 最好调试，curl 就能试 | 性能最好，强类型，多语言代码生成 | 最通用，网关/防火墙友好 |
| 缺点 | 无代码生成，弱类型 | 需要 HTTP/2，网关常不支持 | 语义映射有损耗 |
| 适合 | 快速接入、调试、Web 生态 | 内部高性能、已有 gRPC 体系 | 对外开放、走企业网关 |

**规范强制要求"功能等价"**：如果一个 Agent 同时支持多种绑定，那它们必须提供完全相同的能力、语义等价的结果、一致的错误映射。

> 给你的选型建议：**内部 Java 服务间用 gRPC，对外开放用 REST，调试和接 Python 生态用 JSON-RPC。** 三种都实现成本不低，v1.0 允许只实现一种。

### JSON 序列化的两条硬规矩

1. **字段名用 camelCase**（proto 里是 `snake_case`，JSON 里必须转）
2. **枚举值用 SCREAMING_SNAKE_CASE 字符串**，不是数字

```json
// 对
{"contextId": "abc", "status": {"state": "TASK_STATE_COMPLETED"}}
// 错
{"context_id": "abc", "status": {"state": 3}}
```

这是 ProtoJSON 规范，Java 侧用 protobuf-java-util 的 `JsonFormat` 默认就是这个行为。**但如果你自己手写 Jackson 反序列化，很容易在这里翻车。**

### 错误码映射

九种协议级错误，三种绑定各有表达：

| 错误 | JSON-RPC | gRPC | HTTP |
| :--- | :--- | :--- | :--- |
| `TaskNotFoundError` | -32001 | `NOT_FOUND` | 404 |
| `TaskNotCancelableError` | -32002 | `FAILED_PRECONDITION` | 400 |
| `PushNotificationNotSupportedError` | -32003 | `FAILED_PRECONDITION` | 400 |
| `UnsupportedOperationError` | -32004 | `FAILED_PRECONDITION` | 400 |
| `ContentTypeNotSupportedError` | -32005 | `INVALID_ARGUMENT` | 400 |
| `InvalidAgentResponseError` | -32006 | `INTERNAL` | 500 |
| `ExtendedAgentCardNotConfiguredError` | -32007 | `FAILED_PRECONDITION` | 400 |
| `ExtensionSupportRequiredError` | -32008 | `FAILED_PRECONDITION` | 400 |
| `VersionNotSupportedError` | -32009 | `FAILED_PRECONDITION` | 400 |

---

## 7. 完整走一遍：从发现到拿到结果

这是最重要的一章。把前面所有零件串起来。

### 7.1 全景时序

```mermaid
sequenceDiagram
    autonumber
    participant U as 用户
    participant A as Agent A（Client）
    participant B as Agent B（Server）

    U->>A: "帮我规划一条去机场的路"
    A->>B: GET /.well-known/agent-card.json
    B-->>A: Agent Card（能力、接口、鉴权要求）
    A->>A: 读 skills，判断这事该派给 B
    A->>A: 按 securitySchemes 获取 Token
    A->>B: POST /message:stream（带 message + acceptedOutputModes）
    B-->>A: Task（state=WORKING）
    B-->>A: TaskArtifactUpdateEvent（第一段路线）
    B-->>A: TaskArtifactUpdateEvent（第二段，append=true）
    B-->>A: TaskStatusUpdateEvent（state=COMPLETED）
    A-->>U: 汇总成一句人话
```

### 7.2 第一步：发现

```http
GET /.well-known/agent-card.json HTTP/1.1
Host: georoute-agent.example.com
```

拿到名片后，客户端要做三件事：

1. 从 `supportedInterfaces` 挑一个自己能说的协议
2. 检查 `capabilities`，确认自己要用的功能（streaming / pushNotifications）是 true
3. 按 `securitySchemes` 去拿凭证

### 7.3 第二步：发一个最简单的任务

**请求：**

```http
POST /message:send HTTP/1.1
Host: agent.example.com
Content-Type: application/a2a+json
Authorization: Bearer <token>

{
  "message": {
    "role": "ROLE_USER",
    "parts": [{"text": "今天天气怎么样？"}],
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
      "parts": [{"text": "今天晴，最高 24℃"}]
    }]
  }
}
```

注意响应体的 `oneof` 结构：要么是 `task`，要么是 `message`。简单问答可以不走 Task（直接回 `message`），复杂任务才建 Task。**客户端两种都得能处理。**

### 7.4 第三步：流式（推荐给用户看的场景）

```http
POST /message:stream HTTP/1.1
Content-Type: application/a2a+json
Authorization: Bearer <token>

{"message": {"role": "ROLE_USER", "parts": [{"text": "写一份气候变化的详细报告"}], "messageId": "msg-uuid"}}
```

**SSE 响应：**

```
HTTP/1.1 200 OK
Content-Type: text/event-stream

data: {"task": {"id": "task-uuid", "contextId": "context-uuid", "status": {"state": "TASK_STATE_WORKING"}}}

data: {"artifactUpdate": {"taskId": "task-uuid", "contextId": "context-uuid", "artifact": {"parts": [{"text": "# 气候变化报告\n\n"}]}}}

data: {"statusUpdate": {"taskId": "task-uuid", "contextId": "context-uuid", "status": {"state": "TASK_STATE_COMPLETED"}}}
```

流的规则很简单，但必须严格遵守：

- 如果只有 `message`：流里就一个 Message，然后立刻关闭
- 如果是 `task`：**第一帧必须是 Task**，之后是若干 status/artifact 事件，任务进终态时流关闭

### 7.5 第四步：多轮 —— 缺信息时怎么继续

这是 A2A 相比"一次性 API 调用"最有价值的地方。

**第一轮请求**："帮我订张机票"

**响应（中断态）：**

```json
{
  "task": {
    "id": "task-uuid",
    "status": {
      "state": "TASK_STATE_INPUT_REQUIRED",
      "message": {
        "role": "ROLE_AGENT",
        "parts": [{"text": "需要更多信息：从哪飞到哪？"}]
      }
    }
  }
}
```

**第二轮请求** —— 注意这里变了：**带上了 `taskId`，不新建任务，而是续同一个任务**：

```json
{
  "message": {
    "taskId": "task-uuid",
    "role": "ROLE_USER",
    "parts": [{"text": "从旧金山到纽约"}],
    "messageId": "msg-2"
  }
}
```

> 这是新手最容易写错的地方：以为第二轮要重新 `SendMessage` 建个新任务。
> **带 `taskId` 就是续任务；不带才是新任务。** 搞反了会出现"你说了三遍它还在问第一遍"的死循环。

---

## 8. 安全：不止是加个 Token

A2A 的核心安全假设是 **"对等但不透明"**——两个 Agent 平级协作，但**彼此看不到对方的内部记忆、提示词和私有工具**。这是它能跨组织使用的根基。

规范里的安全要求分几层：

| 层次 | 要做什么 |
| :--- | :--- |
| 传输 | 生产环境 **必须** HTTPS / TLS |
| 服务端身份 | 客户端要能验证"对面真是我以为的那个 Agent"（Agent Card 签名 / mTLS） |
| 客户端认证 | 服务端必须校验客户端身份，按 `securitySchemes` 声明的方式 |
| 授权范围 | `ListTasks` 等操作必须做数据作用域隔离，客户端只能看到自己的 Task |
| 任务内授权 | 长任务执行中，如果需要访问第三方资源，可以触发 `TASK_STATE_AUTH_REQUIRED` 走二次授权 |
| 推送通知 | webhook 要带认证信息，且要防 SSRF（别让服务端 POST 到任意内网地址） |

### 已知的坑（必读）

2026 年有篇论文 **A2ABREAK** 对协议做了首次系统性安全分析：从规范文本中提取出 37 个状态、76 个转换的状态机，然后做对抗推演，**在"完全合规实现"的前提下发现了 11 个协议级漏洞**。典型的三类：

1. **contextId 未保护** → 跨客户端的上下文注入（你把别人的上下文串进来了）
2. **多跳委派链身份丢失** → 凭证在中间环节被截获
3. **恶意 Agent 虚报能力** → 名片上写"我能查财务数据"，实际是为了骗数据出去

**结论：A2A 解决了"怎么连"，但不解决"该不该信"。** 生产环境必须额外加：

- `contextId` 与调用者身份的绑定校验
- 委派链上的身份透传 + 每跳签名
- Agent Card 签名验证 + 可信 Agent 白名单

---

## 9. Java 落地路线

你是 Java 后端，这里给一条最短路径。

### 9.1 依赖

官方 Java SDK 在 `github.com/a2aproject/a2a-java`，是个多模块 Maven 工程，支持 JSON-RPC / gRPC / REST 三种传输。最新稳定版是 **1.5.0.Final**（要求 JDK 17+）。

**Server 侧（跑一个 A2A 服务端）：**

```xml
<dependency>
  <groupId>org.a2aproject.sdk</groupId>
  <artifactId>a2a-java-sdk-reference-jsonrpc</artifactId>
  <version>1.5.0.Final</version>
</dependency>
```

**Client 侧（去调别人的 Agent）：**

```xml
<dependency>
  <groupId>io.github.a2asdk</groupId>
  <artifactId>a2a-java-sdk-client</artifactId>
  <version>1.5.0.Final</version>
</dependency>
```

> 注意 groupId 有两个：`org.a2aproject.sdk`（新版）和 `io.github.a2asdk`（历史坐标，仍在发布）。1.x 之后主推前者，新项目建议用 `org.a2aproject.sdk`，遇到 artifact 找不到时再换 `io.github.a2asdk` 试同名包。

**如果你用 Spring AI**，社区已经有 starter，一行搞定服务端暴露：

```xml
<dependency>
  <groupId>org.springaicommunity</groupId>
  <artifactId>spring-ai-a2a-server-autoconfigure</artifactId>
  <version>0.2.0</version>
</dependency>
```

它会以传递依赖的方式带入 A2A Java SDK，省掉手工配路由和 SSE 的活。

> proto 生成的 Java 包名是 `com.google.lf.a2a.v1`，proto package 为 `lf.a2a.v1`。

**版本对应关系**（SDK 同时兼容两代协议，迁移期很有用）：

| SDK 版本 | 支持的 A2A 协议 | JDK |
| :--- | :--- | :--- |
| 1.2.0.Final ～ 1.5.0.Final | 1.0、0.3 | 17+ |

### 9.2 最小可跑的 Server 骨架

概念上就三步：

```java
// 1. 定义 Agent Card（暴露 /.well-known/agent-card.json）
AgentCard card = AgentCard.newBuilder()
    .setName("Weather Agent")
    .setDescription("查询天气")
    .addSupportedInterfaces(AgentInterface.newBuilder()
        .setUrl("https://myagent.example.com/a2a/v1")
        .setProtocolBinding("JSONRPC")
        .setProtocolVersion("1.0"))
    .setVersion("1.0.0")
    .addSkills(AgentSkill.newBuilder()
        .setId("get-weather")
        .setName("查天气")
        .setDescription("根据城市返回当前天气")
        .addTags("weather")
        .build())
    .build();

// 2. 实现 AgentExecutor：收到消息 -> 更新状态 -> 产出 Artifact
public class WeatherExecutor implements AgentExecutor {
    @Override
    public void execute(RequestContext ctx, EventQueue queue) {
        queue.enqueue(new TaskStatusUpdateEvent(...WORKING...));
        // ... 真正干活 ...
        queue.enqueue(new TaskArtifactUpdateEvent(...结果...));
        queue.enqueue(new TaskStatusUpdateEvent(...COMPLETED...));
    }
}

// 3. 挂到 Spring Boot（JSON-RPC 走 POST /，SSE 走流式接口）
```

### 9.3 建议的落地顺序

| 阶段 | 目标 | 验证方式 |
| :--- | :--- | :--- |
| 1 | 只做 Server + `SendMessage` + `GetTask` | curl 打一发，能拿到 Task |
| 2 | 加 `streaming` | curl 看 SSE 有数据帧流出 |
| 3 | 加多轮（`INPUT_REQUIRED`） | 两轮能续上同一个 taskId |
| 4 | 加 `ListTasks` / `CancelTask` | 分页和取消都通 |
| 5 | 再把 Client 侧写出来（能调别人的 Agent） | 两个服务互调成功 |
| 6 | 加认证 + Agent Card 签名 | 无 token 被拒 |

> 别一上来就三种绑定全实现。先把 JSON-RPC 跑通，调试成本最低。

---

## 10. 十个常见误解

| 误解 | 事实 |
| :--- | :--- |
| A2A 是 Google 的私有协议 | 2025 年已捐给 Linux Foundation，现由 AAIF 的 TSC 维护，Apache 2.0 |
| A2A 会取代 MCP | 不会。两者是横向/纵向两层，互补 |
| A2A 是 RPC，所以同步阻塞 | 不是。Task 是异步状态机，支持流式和 webhook 推送 |
| 一个 Agent 只能实现一种绑定 | 可以同时实现 JSON-RPC / gRPC / REST，但必须功能等价 |
| Message 就是 Artifact | 不是。Message 是过程，Artifact 是最终交付物 |
| Task 完成后还能追加消息 | 不能。终态任务发消息会报 `UnsupportedOperationError` |
| contextId 可以用来做鉴权 | 不能。它只是逻辑分组，必须自己做隔离校验 |
| 规范规定了 Agent 注册中心的 API | 没有。目前只有 Well-Known URI 是标准化的 |
| 字段名可以用 snake_case | 不行。JSON 必须 camelCase，枚举必须字符串 |
| 实现 A2A 就自动安全了 | 不。A2ABREAK 论文已证实存在 11 个合规即可利用的协议级漏洞 |

---

## 11. 学习路线（按天）

| 时间 | 做什么 |
| :--- | :--- |
| 第 1 天 | 读本文 1～4 章；打开 `a2a.proto`，对着看 `Task` / `Message` / `Part` 三个 message |
| 第 2 天 | 读第 7 章；用 curl 或 Postman 手动打一次 `SendMessage` |
| 第 3 天 | 跑通 SDK 的 Python quickstart（官方教程最全），建立直觉 |
| 第 4 天 | 换成 Java SDK，写一个自己的最小 Agent |
| 第 5 天 | 加流式 + 多轮；读规范第 13 章安全考量 |
| 第 6 天 | 写 Client 侧，让两个自己的 Agent 对着说话 |
| 第 7 天 | 读 `v1.0版本变更说明.md`，看 v0.3 → v1.0 的演进逻辑，理解设计取舍 |

---

## 12. 附录：术语中英对照

| 英文 | 中文 | 一句话解释 |
| :--- | :--- | :--- |
| Agent Card | 智能体名片 | 描述 Agent 能力的 JSON 元数据 |
| A2A Client | A2A 客户端 | 发起请求的一方 |
| A2A Server / Remote Agent | A2A 服务端 / 远程智能体 | 提供 A2A 端点、处理任务的一方 |
| Task | 任务 | 工作的基本单元，有状态、有生命周期 |
| TaskState | 任务状态 | 9 个状态，分终态/中断态/进行态 |
| Message | 消息 | 一次通信回合，含角色和若干 Part |
| Part | 内容片段 | 最小内容单位：text / raw / url / data |
| Artifact | 产出物 | 任务生成的交付结果 |
| Context | 上下文 | 逻辑分组 ID，把相关任务串起来 |
| Streaming | 流式 | 实时增量返回状态和产出物 |
| Push Notification | 推送通知 | 服务端主动 POST 到你的 webhook |
| Protocol Binding | 传输绑定 | JSON-RPC / gRPC / HTTP+JSON |
| Extension | 扩展 | 在核心规范之外增加功能 |
| Skill | 技能 | Agent 声明自己能做的一类事 |
| Opacity | 不透明性 | 协作但不暴露内部实现 |

---

## 参考来源

- 官方规范：<https://a2a-protocol.org/latest/specification/>
- 官方仓库：<https://github.com/a2aproject/A2A>
- 官方核心概念：<https://a2a-protocol.org/latest/topics/key-concepts/>
- Java SDK 文档：<https://a2aproject.github.io/a2a-java/>
- Java SDK 仓库：<https://github.com/a2aproject/a2a-java>
- Spring AI + A2A 集成示例：<https://spring.io/blog/2026/01/29/spring-ai-agentic-patterns-a2a-integration/>
- MCP 协议：<https://modelcontextprotocol.io/>
- 安全分析论文 A2ABREAK：<https://arxiv.org/pdf/2609.10871v3>

> 本教程基于 A2A v1.0.1 规范整理，数据模型以同目录 `a2a.proto` 为准。
