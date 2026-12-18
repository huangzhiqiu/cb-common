# Demo 1：零依赖 JDK 手写 A2A 协议（HTTP+JSON 绑定）

> 只用 **JDK 21 内置 `com.sun.net.httpserver`**，不依赖 Maven、不联网下载任何 jar。
> 目的：把 A2A 协议的**真实报文和状态机**摊开给你看，适合从零理解。
> 对应规范：《A2A协议完整规范-cn.md》第 8 章（Agent Card）、第 3 章（操作）、第 11 章（HTTP+JSON/REST 绑定）。

## 1. 这个 Demo 做了什么

一个“计算器智能体” `CalcAgent`，实现了完整的最小闭环：

| 能力 | 对应 A2A 操作 | 本 Demo 端点 |
| :--- | :--- | :--- |
| 智能体发现 | Agent Card（第 8 章） | `GET /.well-known/agent-card.json` |
| 同步发消息 | `SendMessage`（3.1.1） | `POST /message:send` |
| 流式发消息 | `SendStreamingMessage`（3.1.2） | `POST /message:stream`（SSE） |
| 查询任务 | `GetTask`（3.1.3） | `GET /tasks/{id}` |
| 列出任务 | `ListTasks`（3.1.4） | `GET /tasks` |
| 取消任务 | `CancelTask`（3.1.5） | `POST /tasks/{id}:cancel` |

业务上演示了三个最关键的协议概念：

1. **单轮完成**：直接发 `12 + 3 * 4` → 任务 `COMPLETED`，结果放在 `artifacts` 里。
2. **多轮补全（中断态）**：只说“帮我算一下”没有表达式 → 任务进入 `TASK_STATE_INPUT_REQUIRED`，服务端在 `status.message` 里追问；客户端带上同一个 `taskId` 再发 `12*(3+4)` → 同一任务变为 `COMPLETED`。
3. **流式输出**：`/message:stream` 返回 `text/event-stream`，依次推 `statusUpdate(WORKING)` → 多个 `artifactUpdate`（`append=true` 分片）→ `statusUpdate(COMPLETED)`。

## 2. 架构与交互

```mermaid
flowchart LR
    C[A2aClient<br/>java.net.http] -->|GET AgentCard| S[A2aServer<br/>HttpServer:8080]
    C -->|POST /message:send| S
    C -->|POST /message:stream SSE| S
    C -->|GET /tasks, /tasks/id| S
    S --> T[(ConcurrentHashMap<br/>TaskRec 内存存储)]
    S --> E[ExpressionParser<br/>四则运算递归下降]
    S -->|AgentCard JSON| C
    S -->|Task JSON / SSE 事件| C
```

多轮交互时序：

```mermaid
sequenceDiagram
    participant U as 客户端
    participant A as CalcAgent 服务端
    U->>A: POST /message:send "帮我算一下"（无 taskId）
    A-->>U: Task{state: INPUT_REQUIRED, status.message: 请输入表达式}
    Note over U: 拿到 taskId，保留同一 contextId
    U->>A: POST /message:send "12*(3+4)"（带 taskId）
    A-->>U: Task{state: COMPLETED, artifacts:[84]}
```

## 3. 目录结构

```text
demo-java-raw/
├── run-demo.ps1            # 一键：编译→起服务→跑客户端→停服务
├── demo-output.txt         # 本机真实运行输出（已验证）
├── server.out.log          # 服务端日志（运行后生成）
├── client.out.log         # 客户端完整报文日志（运行后生成）
└── src/a2a/demo/
    ├── Json.java           # 极简 JSON 解析/序列化（无第三方依赖）
    ├── A2aServer.java      # HTTP 服务端 + 路由 + 计算器业务 + SSE
    └── A2aClient.java      # 客户端：发现/单轮/多轮/流式/查询
```

## 4. 怎么运行

前置：JDK 17+（本机为 Amazon Corretto 21.0.12）。

```powershell
cd "C:\Users\Administrator\Desktop\项目基础包建设\A2A协议\a2a-demo\demo-java-raw"
pwsh -File .\run-demo.ps1
```

脚本会自动编译到 `out/`、后台启动 8080 端口服务、运行客户端并把完整请求/响应打印到控制台和 `client.out.log`，最后自动停止服务。

也可以手动分两步（适合自己调试）：

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out a2a.demo.A2aServer 8080          # 终端 1：服务端
java -cp out a2a.demo.A2aClient http://127.0.0.1:8080   # 终端 2：客户端
```

或用 curl 直接打：

```powershell
curl.exe http://127.0.0.1:8080/.well-known/agent-card.json
curl.exe -X POST http://127.0.0.1:8080/message:send `
  -H "Content-Type: application/a2a+json" `
  -d '{\"message\":{\"role\":\"ROLE_USER\",\"parts\":[{\"text\":\"12+3*4\"}]}}'
```

## 5. 真实运行结果（本机已验证）

`demo-output.txt` 中记录了完整报文，关键结果：

- 名片：`protocolVersion=1.0`，`supportedInterfaces[0].protocolBinding=HTTP+JSON`，声明 `streaming=true` 与两个技能。
- 单轮：`12 + 3 * 4 = 24`，状态 `TASK_STATE_COMPLETED`。
- 多轮：第一次 `TASK_STATE_INPUT_REQUIRED`（追问表达式），带 `taskId` 第二次 `12*(3+4) = 84`，同一任务 ID、同一 `contextId` 变为 `COMPLETED`。
- 流式：`256/16 = 16`，收到 1 个 `WORKING`、3 个 `artifactUpdate` 分片（`append=true`，最后一片 `lastChunk=true`）、1 个 `COMPLETED`。
- `GET /tasks` 返回 3 个任务，`GET /tasks/{id}` 返回单个任务。

## 6. 报文要点（对照规范）

- **字段命名**：JSON 一律 camelCase（`taskId`、`contextId`、`artifactId`、`lastChunk`），枚举值用 SCREAMING_SNAKE_CASE 字符串（`TASK_STATE_COMPLETED`、`ROLE_USER`）。
- **Task 状态机**：`SUBMITTED → WORKING → COMPLETED/FAILED/CANCELED`；中断态 `INPUT_REQUIRED`（本 Demo）与 `AUTH_REQUIRED`（规范 7.6）。
- **多轮关联**：后续消息在 `message.taskId` 带回任务 ID，`contextId` 保持同一会话；服务端据此找到原任务。
- **流式事件**：SSE 每行 `data: {JSON}`，事件体是 `statusUpdate` / `artifactUpdate` 等联合对象（规范 11.7）。
- **错误**：本 Demo 对“任务不存在”返回 HTTP 404 + `application/problem+json` 风格错误体；规范 5.4 定义了 A2A 错误码到 HTTP/gRPC/JSON-RPC 的映射。

## 7. 这是教学实现，不是生产 SDK

为了零依赖、报文透明，本 Demo 省略了：JSON-RPC/gRPC 绑定、推送通知、认证授权、持久化、完整错误码、签名 Agent Card 等。
工程化落地请直接看同目录的 **`demo-java-sdk`（官方 Java SDK + Maven）** 与 **`demo-python-sdk`（官方 Python SDK）**，它们用官方库实现同样的业务。
