> 说明：本文件为 A2A 官方英文文档的中文翻译整理版（修改内容：翻译为中文、重新排版）；原文版权归 A2A 项目贡献者所有，按 Apache License 2.0 分发，详见 [NOTICE.md](NOTICE.md)。

# 什么是 A2A？

A2A 协议是一个用于 AI 智能体之间通信的开放标准。无论智能体由哪种框架、哪个厂商构建，它都为智能体提供了一种共同语言，从而实现互操作并打破孤岛。智能体是能够在自身环境中自主行动的问题解决者。借助 A2A，来自不同开发者、框架和组织的智能体可以协同工作。

## 为什么使用 A2A 协议

A2A 解决了 AI 智能体协作中的关键挑战，为智能体之间的交互提供了一套标准化方法。本节说明 A2A 解决的问题及其带来的收益。

### A2A 解决的问题

设想用户请求一个 AI 助手规划一次国际旅行。这项任务需要编排多个专业智能体，例如：

- 机票预订智能体
- 酒店预订智能体
- 本地旅行推荐智能体
- 货币兑换智能体

如果没有 A2A，集成这些多样的智能体会面临若干挑战：

- **智能体暴露方式**：为了让智能体之间能够互相访问，开发者常常把它们包装成工具，就像模型上下文协议（MCP）暴露工具那样。但这种方式效率不高：智能体天生是为直接协商而构建的，把它们包装成工具会限制其能力。A2A 按智能体本来的样子暴露它们，无需包装。
- **定制化集成**：每一次交互都需要定制的点对点方案，产生巨大的工程开销。
- **创新缓慢**：每新增一次集成都要定制开发，拖慢创新速度。
- **可扩展性问题**：随着智能体数量和交互数量增长，系统变得难以扩展和维护。
- **互操作性受限**：这种方式限制了互操作，阻碍复杂 AI 生态系统自然形成。
- **安全缺口**：临时拼凑的通信往往缺乏一致的安全措施。

A2A 解决了这些挑战。它让 AI 智能体能够互操作，从而可靠、安全地交互。

### A2A 示例场景

本例展示 A2A（Agent2Agent）协议如何帮助 AI 智能体处理复杂交互。

#### 用户的复杂请求

用户与一个 AI 助手交互，给出类似"规划一次国际旅行"这样的复杂提示。

```mermaid
graph LR
    User --> Prompt --> AI_Assistant[AI Assistant]
```

#### 协作的必要性

AI 助手收到提示后意识到，需要调用多个专业智能体才能完成请求。这些智能体包括机票预订智能体、酒店预订智能体、货币兑换智能体和本地旅行智能体。

```mermaid
graph LR
    subgraph "Specialized Agents"
        FBA[✈️ Flight Booking Agent]
        HRA[🏨 Hotel Reservation Agent]
        CCA[💱 Currency Conversion Agent]
        LTA[🚌 Local Tours Agent]
    end

    AI_Assistant[🤖 AI Assistant] --> FBA
    AI_Assistant --> HRA
    AI_Assistant --> CCA
    AI_Assistant --> LTA
```

#### 互操作性挑战

核心问题在于：由于每个智能体都是独立定制开发和部署的，它们无法协同工作。

缺少标准协议的后果是，这些智能体无法彼此协作，更无法发现对方能做什么。各个智能体（机票、酒店、货币、旅行）彼此孤立。

#### "使用 A2A"的解决方案

A2A 协议为智能体提供了相互通信的标准方法和数据结构，无论其底层实现是什么。同样这些智能体现在组成了一个互联的系统，通过共享协议通信。

AI 助手此时扮演编排者的角色。它收集每个支持 A2A 的智能体返回的结果，针对用户提示呈现一份完整、统一的旅行计划。

![A2A 参与者：用户、A2A 客户端（客户端智能体）与 A2A 服务端（远程智能体）](assets/a2a-actors.png){ width="70%" style="margin:20px auto;display:block;" }

### A2A 的核心收益

实现 A2A 协议能在整个 AI 生态中带来显著优势：

- **安全协作**：没有标准时，智能体之间的安全通信难以保证。A2A 使用 HTTPS 并保持操作不透明，因此智能体无法看到协作方的内部工作机制。
- **互操作性**：A2A 打破了不同 AI 智能体生态之间的孤岛，来自不同厂商和框架的智能体可以协同工作。
- **智能体自主性**：借助 A2A，智能体在协作的同时保留自身能力并保持自主。
- **无需定制集成**：你不必构建定制插件或点对点代码来连接智能体。无论它们运行在何处——你的机器上、云端，还是由厂商托管——都可以通过同一套协议访问。它连接跨团队、跨项目、跨公司的智能体，让团队专注于自身智能体提供的价值。
- **支持长时运行操作（LRO）**：协议支持长时运行操作（Long-Running Operations），通过服务器发送事件（SSE）处理流式传输，并支持异步执行。

### A2A 的关键设计原则

A2A 的开发遵循一系列原则，优先考虑广泛采用、企业级能力和面向未来的可演进性。

- **简单性**：A2A 复用 HTTP、JSON-RPC 和服务器发送事件（SSE）等现有标准，避免重新发明核心技术，加快开发者采纳速度。
- **企业就绪**：A2A 满足关键的企业需求，在认证、授权、安全、隐私、链路追踪和监控方面遵循标准 Web 实践。
- **异步性**：A2A 原生支持长时间运行的任务，能够处理智能体或用户可能无法持续在线的场景，并使用流式传输和推送通知等机制。
- **模态无关**：智能体可以使用多种内容类型通信，支持超越纯文本的丰富、灵活交互。
- **不透明执行**：智能体协作时不暴露其内部逻辑、记忆或专有工具。交互依赖于已声明的能力和共享上下文，从而保护知识产权并提升安全性。

### 理解智能体技术栈：A2A、MCP、智能体框架与模型

A2A 位于一个更广阔的智能体技术栈之中，该技术栈包括：

- **A2A：** 标准化跨组织、跨框架的智能体之间通信。
- **MCP：** 将模型连接到数据和外部资源。
- **智能体框架（如 LangGraph、CrewAI、ADK）：** 提供构建智能体的工具包。
- **模型：** 智能体推理的基础，可以是任意大语言模型（LLM）。

![智能体技术栈分为四层：Agent Development Kit（ADK，用于构建、评估和部署智能体的开源工具包）；Model Context Protocol（MCP，应用向 LLM 提供上下文的开放协议）；Vertex AI Agent Engine（用于在生产环境运行智能体的托管平台）；以及 Agent2Agent（A2A）协议（智能体之间通信的开放标准）](assets/agentic-stack.png){ width="70%" style="margin:20px auto;display:block;" }

*每一层回答不同的问题：框架负责构建智能体，MCP 为它提供上下文，运行时负责托管它，而 A2A 把它与其他智能体连接起来。*

#### A2A 与 MCP

你可能已经了解一些支持智能体、模型和工具之间交互的协议。模型上下文协议（MCP）就是一个正在兴起的标准，它聚焦于将大语言模型（LLM）与数据和外部资源连接起来。

Agent2Agent（A2A）协议则是 AI 智能体（尤其是其他系统中的智能体）之间的共同语言。A2A 与 MCP 互补：它覆盖智能体交互中一个不同但相关的部分。

- **MCP 的关注点：** 降低智能体与工具、数据连接的复杂度。工具通常是无状态的，执行特定的、预定义的功能（例如计算器、数据库查询）。
- **A2A 的关注点：** 让智能体以其原生模态协作。它们以智能体（或用户）的身份通信，而不是通过类似工具调用的交互。这支持复杂的多轮交互，智能体可以在其中推理、规划和委派任务。例如，它们可以在下订单时进行协商或请求澄清。

![两个智能体分别位于组织或技术边界的两侧。每个智能体都包含自己的本地子智能体、一个模型层（左侧为搭配 Gemini API 的 Vertex AI，右侧为某个 LLM）和一个框架层（左侧为 ADK，右侧为任意智能体框架）。两个智能体通过 A2A 跨越边界相互通信，同时各自通过 MCP 向下访问 API 和企业应用](assets/a2a-mcp-readme.png){ width="70%" style="margin:20px auto;display:block;" }

*A2A 跨越智能体之间的边界；MCP 停留在单个智能体内部，将其连接到 API 和企业应用。*

把智能体简单包装成工具是有局限的：这无法涵盖智能体的全部能力。文章 [Why Agents Are Not Tools](https://discuss.google.dev/t/agents-are-not-tools/192812) 探讨了这一区别。

更深入的对比请参阅 [A2A 与 MCP 对比](a2a-and-mcp.md) 文档。

#### A2A 与智能体框架

A2A 是面向智能体的通信协议。无论每个智能体使用什么框架构建，它都能实现智能体间通信。团队会使用各种智能体开发套件和框架（如 LangGraph、CrewAI、ADK 等）构建智能体，而 A2A 让用其中任何一种框架构建的智能体都能协同工作。该协议不依赖、也不偏向任何单一框架。

### A2A 请求生命周期

一个请求在三个阶段中经历四个主要步骤：智能体发现、认证，以及消息 API（`SendMessage` 和 `SendStreamingMessage`）。下图把流程拆分为这三个阶段，并展示客户端、A2A 服务端和认证服务器如何交互。

#### 1. 智能体发现

客户端获取服务端的 Agent Card，以了解其能力和端点。

```mermaid
sequenceDiagram
    participant Client
    participant A2A Server

    rect rgb(240, 240, 240)
    Note over Client, A2A Server: 1. Agent Discovery
    Client->>A2A Server: GET agent card eg: (/.well-known/agent-card.json)
    A2A Server-->>Client: Returns Agent Card
    end
```

#### 2. 认证

客户端读取 Agent Card 中的安全方案，并在需要时获取 token。

```mermaid
sequenceDiagram
    participant Client
    participant Auth Server

    rect rgb(240, 240, 240)
    Note over Client, Auth Server: 2. Authentication
    Client->>Client: Parse Agent Card for securitySchemes
    alt securityScheme is "openIdConnect"
        Client->>Auth Server: Request token based on "authorizationUrl" and "tokenUrl".
        Auth Server-->>Client: Returns JWT
    end
    end
```

#### 3. SendMessage 与 SendStreamingMessage API

客户端向服务端端点发送消息——可以是使用 `SendMessage` 的单次请求/响应，也可以是使用 `SendStreamingMessage` 的任务更新流。

```mermaid
sequenceDiagram
    participant Client
    participant A2A Server

    rect rgb(240, 240, 240)
    Note over Client, A2A Server: 3. SendMessage API
    Client->>Client: Select an interface from supportedInterfaces.
    Client->>A2A Server: POST /message:send (with JWT)
    A2A Server->>A2A Server: Process message and create task
    A2A Server-->>Client: Returns Task Response
    end

    rect rgb(240, 240, 240)
    Note over Client, A2A Server: 4. SendStreamingMessage API
    Client->>A2A Server: POST /message:stream (with JWT)
    A2A Server-->>Client: Stream: Task (Submitted)
    A2A Server-->>Client: Stream: TaskStatusUpdateEvent (Working)
    A2A Server-->>Client: Stream: TaskArtifactUpdateEvent (artifact A)
    A2A Server-->>Client: Stream: TaskArtifactUpdateEvent (artifact B)
    A2A Server-->>Client: Stream: TaskStatusUpdateEvent (Completed)
    end
```

## 接下来读什么

选择适合你的路径：

- **偏好动手实践？** 通过 [Python 教程](../tutorials/python/1-introduction.md)构建你的第一个智能体。
- **想打牢基础？** 阅读支撑 A2A 协议的[核心概念](./key-concepts.md)。
- **想深入钻研 A2A 协议？** [A2A 规范](../specification.md)是所有能力、方法和数据结构的权威来源。
