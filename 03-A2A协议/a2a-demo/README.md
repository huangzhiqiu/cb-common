# A2A 协议实战 Demo 集（三版本，全部本机真实跑通）

> 配套资料：`../A2A协议完整规范-cn.md`（完整规范中文翻译）、`../A2A协议入门教程.md`、`../官方-核心概念-cn.md`。
> 本目录用**同一个“计算器智能体 CalcAgent”**、同一套业务场景，给出三种实现，帮你从“看懂协议”走到“写出能跑的智能体”。
> 三个版本均已在本机（Windows 11 + JDK 21 + Python 3.13）**实际启动并验证通过**，真实输出见各目录 `demo-output.txt`。

---

## 1. 三个版本怎么选

| 维度 | ① demo-java-raw<br>零依赖手写 | ② demo-python-sdk<br>官方 Python SDK | ③ demo-java-sdk<br>官方 Java SDK + Maven |
| :-- | :-- | :-- | :-- |
| 语言/运行时 | Java 21（仅 JDK 内置 HttpServer） | Python 3.13 + a2a-sdk 1.4.1 | Java 21 + Quarkus 3.40.1.1 + Maven 3.9.9 |
| 第三方依赖 | **无**（不联网、不下载 jar） | `a2a-sdk[http-server]==1.4.1`、uvicorn | `org.a2aproject.sdk:a2a-java-sdk-*:1.5.1.Final` |
| 协议绑定 | HTTP+JSON/REST（规范第 11 章） | JSON-RPC 2.0（规范第 9 章） | JSON-RPC 2.0（规范第 9 章） |
| 服务端写法 | 手写路由 / JSON / SSE / 状态存储 | 实现 `AgentExecutor` + `TaskUpdater` | CDI `@Produces AgentExecutor/AgentCard`，SDK+Quarkus 自动装配 |
| 客户端写法 | 手写 HttpClient + 解析报文 | `create_client()` + 异步事件流 | `Client.builder(...).withTransport(JSONRPCTransport...)` |
| 端口 | 8080 | 8081 | 8082 |
| 构建/启动 | `run-demo.ps1`（javac 编译） | `pip install -r requirements.txt` 后 `run-demo.ps1` | `run-demo.ps1`（自动用内置 Maven 打包） |
| 首次联网 | 不需要 | 需要（pip，已用清华镜像装好） | 需要（Maven 依赖，已用阿里云镜像，且已构建过） |
| 学习价值 | ⭐⭐⭐⭐⭐ 报文/状态机完全透明 | ⭐⭐⭐⭐ 快速理解官方 SDK 模型 | ⭐⭐⭐⭐ 贴近 Java 后端/企业落地 |
| 生产适用性 | 教学用，非生产 | 可作 Python 服务骨架 | 官方参考实现，可直接演进 |

**建议学习顺序**：先跑 ① 看清楚每一个 HTTP 报文和 SSE 事件 → 再跑 ② 看官方 SDK 如何封装 → 最后跑 ③ 看 Java 企业栈（Maven/CDI/Quarkus）如何落地。

---

## 2. 统一架构

三个版本对外暴露的协议形态一致：客户端先发现名片，再通过 A2A 操作与智能体交互。

```mermaid
flowchart LR
    U[调用方 / 测试脚本] --> C[A2A 客户端]
    C -->|GET /.well-known/agent-card.json| S
    C -->|POST message/send 或 message/stream| S
    subgraph S[CalcAgent 服务端]
        R[绑定/路由层<br/>①手写HttpServer ②Starlette ③Quarkus+SDK]
        H[业务执行器<br/>计算器 + 多轮补全]
        TS[(TaskStore<br/>内存任务存储)]
        Q[事件队列 / SSE]
        R --> H
        H --> TS
        H --> Q
        Q --> R
    end
    S -->|AgentCard JSON / Task / SSE 事件| C
```

多轮补全时序（三个版本行为完全一致）：

```mermaid
sequenceDiagram
    participant U as 客户端
    participant A as CalcAgent
    U->>A: 发“你好，帮我算一下”（无 taskId）
    A-->>U: Task{state: INPUT_REQUIRED, status.message: 请输入表达式}
    Note over U: 保存 taskId 与 contextId
    U->>A: 发“12*(3+4)”（message.taskId 带回同一任务）
    A-->>U: Task{state: COMPLETED, artifacts:[84]}
```

---

## 3. 统一业务场景与预期结果

| # | 输入 | 预期状态 | 预期产物 | 演示点 |
| :-: | :-- | :-- | :-- | :-- |
| 1 | `12 + 3 * 4` | `TASK_STATE_COMPLETED` | `12 + 3 * 4 = 24` | 单轮、运算符优先级 |
| 2a | `你好，帮我算一下` | `TASK_STATE_INPUT_REQUIRED` | 追问表达式 | 中断态、多轮 |
| 2b | `12*(3+4)`（带 2a 的 taskId） | `TASK_STATE_COMPLETED` | `12*(3+4) = 84` | 同一 taskId/contextId 续聊 |
| 3 | `256/16`（①②）/ `100/4`（③流式） | `TASK_STATE_COMPLETED` | `16` / `25` | 流式 artifact 分片 |
| 4 | `getTask` / `listTasks` | — | 取回全部任务 | 任务查询与列表 |

> 三个版本的 `demo-output.txt` 都是**本机真实运行的完整转录**（不是手写的理想输出），可直接对照。

---

## 4. 目录结构

```text
a2a-demo/
├── README.md                     # 本文件（总览/对比/运行/规范映射）
├── demo-java-raw/                # ① 零依赖 JDK 手写版（8080）
│   ├── src/a2a/demo/{Json,A2aServer,A2aClient}.java
│   ├── run-demo.ps1
│   ├── README.md
│   └── demo-output.txt
├── demo-python-sdk/              # ② 官方 Python SDK 版（8081）
│   ├── server.py / client.py / requirements.txt
│   ├── run-demo.ps1
│   ├── README.md
│   └── demo-output.txt
├── demo-java-sdk/                # ③ 官方 Java SDK + Maven 版（8082）
│   ├── pom.xml
│   ├── src/main/java/a2a/demo/sdk/*.java
│   ├── src/main/resources/application.properties
│   ├── run-demo.ps1
│   ├── README.md
│   └── demo-output.txt
└── tools/                        # ③ 专用：内置 Maven 3.9.9 + 阿里云镜像 settings.xml
    ├── apache-maven-3.9.9/
    └── settings.xml
```

---

## 5. 快速开始（三个脚本互不影响，端口错开）

```powershell
# ① 零依赖 Java（无需联网）
cd "C:\Users\Administrator\Desktop\项目基础包建设\A2A协议\a2a-demo\demo-java-raw"
pwsh -File .\run-demo.ps1

# ② Python 官方 SDK（依赖已安装；换机器先 pip install -r requirements.txt）
cd "..\demo-python-sdk"
pwsh -File .\run-demo.ps1

# ③ Java 官方 SDK + Maven（首次会用内置 Maven 打包，依赖已在本机仓库）
cd "..\demo-java-sdk"
pwsh -File .\run-demo.ps1
```

每个脚本都会：启动服务 → 轮询名片就绪 → 运行客户端 → 把完整输出写入 `client.out.log` / `demo-output.txt` → 自动停止服务。
想手动调试可参考各子目录 `README.md` 的“手动两步”。

---

## 6. 与《A2A协议完整规范-cn.md》的章节映射

| 协议概念 | 规范章节 | 三个 Demo 中的落点 |
| :-- | :-- | :-- |
| Agent Card 智能体名片 / 发现 | 第 8 章 | `GET /.well-known/agent-card.json`；`AgentCard` / `AgentInterface` / `AgentSkill` |
| SendMessage 同步发消息 | 3.1.1 | ① `POST /message:send`；②③ JSON-RPC `message/send`（阻塞模式） |
| SendStreamingMessage 流式 | 3.1.2 / 第 10 章 | ① `POST /message:stream`；②③ `message/stream` + SSE |
| GetTask / ListTasks / CancelTask | 3.1.3–3.1.5 | ① `GET /tasks/{id}`、`GET /tasks`、`POST /tasks/{id}:cancel`；②③ `getTask/listTasks/cancelTask` |
| Task / Message / Artifact / Part 数据模型 | 第 4 章 | 各版的任务对象、`artifacts[].parts[].text` |
| 任务状态机与 INPUT_REQUIRED | 第 7 章（7.6 中断态） | 多轮补全场景；`TASK_STATE_*` 枚举 |
| HTTP+JSON/REST 绑定 | 第 11 章（11.7 SSE） | 仅 ① |
| JSON-RPC 2.0 绑定 | 第 9 章 | ②③（`POST /`，方法名 + `params` + `id`） |
| 错误码与错误映射 | 第 5 章（5.4） | ① 404/problem+json；③ `UnsupportedOperationError` 等 SDK 异常 |

---

## 7. 关键结论（看完三个 Demo 应掌握）

1. **A2A 本质是“智能体之间的标准化 HTTP 协议”**：先发现名片（能力/绑定/技能），再用统一操作收发消息、管理任务。
2. **Task 是核心抽象**：一次对话对应一个 Task，状态机驱动；`INPUT_REQUIRED` 是“需要用户补充信息”的中断态，靠 `taskId` 续聊。
3. **Artifact 承载结果**：文本放在 `artifact.parts[].text`；流式时用 `append=true` 分片、`lastChunk=true` 收尾，**首片必须 `append=false`**。
4. **两种绑定**：HTTP+JSON/REST（直观、适合学习）与 JSON-RPC 2.0（官方 SDK 默认、适合企业集成），业务语义完全相同。
5. **SDK 帮你做的事**：名片路由、JSON-RPC/SSE 序列化、任务存储、事件队列、状态机校验、客户端传输与重连；手写版则把这些全部摊开。
6. **生产化还要补**：鉴权与安全方案、持久化任务存储、推送通知、限流超时、可观测性、签名名片与完整错误码。
