# A2A 协议学习资料包

> Agent2Agent (A2A) Protocol — 让不同厂商、不同框架构建的 AI 智能体互相发现、委派任务、交换结果的开放标准。
> 由 Google 于 2025 年提出，现由 Linux Foundation 旗下 Agentic AI Foundation (AAIF) 维护，Apache 2.0 许可。
> 当前版本：**v1.0**（规范以 `a2a.proto` 为规范性来源）。

---

## 从哪开始

**第一次接触，直接打开 `A2A协议入门教程.md`，从头读到尾。** 其余文件都是查阅用的。

## 文件说明

| 文件 | 内容 | 用途 |
| :--- | :--- | :--- |
| `A2A协议入门教程.md` | 中文入门教程，14 章，含 3 张 Mermaid 图 | **主读物**，从零讲清原理 |
| `A2A协议完整规范.md` | 官方规范全文（3616 行 Markdown） | 写代码时按章节查阅 |
| `a2a.proto` | 协议数据模型的形式化定义（Protobuf） | 查字段名、类型、必填性 |
| `官方-什么是A2A.md` | 官方 Introduction | 需要英文原文表述时看 |
| `官方-核心概念.md` | 官方 Key Concepts | 概念速查 |
| `v1.0版本变更说明.md` | v0.3 → v1.0 变更清单 | 排查旧资料对不上的地方 |
| `a2a-demo/` | **三个可真实运行的 Demo**（零依赖 Java / 官方 Python SDK / 官方 Java SDK+Maven），均已本机跑通 | 动手实战，见 `a2a-demo/README.md` |

## 完整规范的结构导读

`A2A协议完整规范.md` 共 14 章 + 2 个附录，不必顺序读。按需求跳：

| 章节 | 标题 | 什么时候看 |
| :--- | :--- | :--- |
| 1 | Introduction | 想理解设计目标和指导原则 |
| 2 | Terminology | 概念速查，第 2.2 节就是核心概念表 |
| 3 | A2A Protocol Operations | **11 个核心操作的完整定义**，最常翻 |
| 4 | Protocol Data Model | 数据结构总览（实际字段看 `a2a.proto`） |
| 5 | Binding Requirements | **三种绑定的方法映射表和错误码映射表**，实现必看 |
| 6 | Common Workflows & Examples | **真实 HTTP 请求/响应示例**，照着抄最快 |
| 7 | Authentication and Authorization | 认证授权要求 |
| 8 | Agent Discovery: The Agent Card | **名片规范 + 完整示例 + JWS 签名** |
| 9 | JSON-RPC Binding | JSON-RPC 绑定细节 |
| 10 | gRPC Binding | gRPC 绑定细节 |
| 11 | HTTP+JSON/REST Binding | REST 绑定细节 |
| 12 | Custom Binding Guidelines | 想自定义传输时看 |
| 13 | Security Considerations | **安全必读**，含数据作用域和推送安全 |
| 14 | IANA Considerations | Media Type、Header、Well-Known URI 注册 |
| A | Migration & Legacy Compatibility | 从 v0.3 迁移 |
| B | Relationship to MCP | 与 MCP 的边界 |

## 动手实战：三个可运行 Demo（已全部本机验证）

进入 `a2a-demo/`，同一个“计算器智能体”给出三种实现，每个目录都有 `run-demo.ps1` 一键运行和 `demo-output.txt` 真实输出：

| Demo | 技术栈 | 绑定 | 端口 | 适合 |
| :-- | :-- | :-- | :-- | :-- |
| `demo-java-raw/` | 仅 JDK 21 内置 HttpServer，零依赖 | HTTP+JSON/REST | 8080 | 看清每个报文和 SSE 事件 |
| `demo-python-sdk/` | 官方 `a2a-sdk==1.4.1` + Starlette | JSON-RPC | 8081 | 快速理解官方 SDK 模型 |
| `demo-java-sdk/` | 官方 `a2a-java-sdk==1.5.1.Final` + Quarkus + Maven | JSON-RPC | 8082 | Java 后端/企业落地 |

统一演示：`12+3*4=24`、`INPUT_REQUIRED` 多轮补全 `12*(3+4)=84`（同一 taskId）、流式 artifact 分片、`getTask/listTasks`。
总览与三版本对比见 **`a2a-demo/README.md`**；完整源码打包见 `A2A-demo三版本源码.zip`。

## 速记要点

- **和 MCP 的关系**：MCP 管"向下伸手"（Agent ↔ 工具），A2A 管"横向握手"（Agent ↔ Agent）
- **三大比喻**：Agent Card = 名片/菜单，Task = 工单，Artifact = 交付物
- **9 个任务状态**：终态（COMPLETED/FAILED/CANCELED/REJECTED）、中断态（INPUT_REQUIRED/AUTH_REQUIRED）、进行态（SUBMITTED/WORKING）
- **11 个操作**：SendMessage / SendStreamingMessage / GetTask / ListTasks / CancelTask / SubscribeToTask / Create·Get·List·DeleteTaskPushNotificationConfig / GetExtendedAgentCard
- **3 种绑定**：JSON-RPC（最好调试）、gRPC（最高性能）、HTTP+JSON（最通用）
- **多轮的关键**：第二轮带 `taskId` 是续任务，不带就是新建任务
- **序列化硬规矩**：字段 camelCase，枚举 SCREAMING_SNAKE_CASE 字符串

## 官方链接

- 官网 / 文档：<https://a2a-protocol.org/>
- 完整规范：<https://a2a-protocol.org/latest/specification/>
- 代码仓库：<https://github.com/a2aproject/A2A>
- SDK：`a2a-python` / `a2a-js` / `a2a-java` / `a2a-dotnet` / `a2a-go`（均在 `github.com/a2aproject` 下）
- Java SDK 文档：<https://a2aproject.github.io/a2a-java/>（Maven Central 当前正式线 `org.a2aproject.sdk:a2a-java-sdk-*:1.5.1.Final`，JDK 17+；旧的 `io.github.a2asdk` 为 Alpha 线，勿用）

## 安全提醒

A2A 规范本身只解决"怎么连"，不解决"该不该信"。2026 年的 A2ABREAK 论文在完全合规的实现上发现了 11 个协议级漏洞（contextId 注入、委派链身份丢失、能力虚报）。生产落地必须额外做：上下文身份绑定、委派链签名透传、Agent Card 签名验证与白名单。

---

*资料整理于 2026-12-17，基于 A2A v1.0.1 规范。*
