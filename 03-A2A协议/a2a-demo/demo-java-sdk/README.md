# Demo 3：官方 Java SDK（a2a-java-sdk 1.5.1.Final + Quarkus + Maven）

> 用官方 **`org.a2aproject.sdk:a2a-java-sdk`** 实现同一个计算器智能体。
> 服务端是官方参考实现 **Quarkus/CDI + Vert.x**（JSON-RPC 绑定），客户端用官方 `Client`。
> 这是最贴近 Java 后端/企业落地的一版：Maven 多依赖、CDI Bean、JSON-RPC 2.0、SSE。
> 对应规范：第 9 章 JSON-RPC 绑定、第 3 章操作、第 4 章数据模型、第 10 章流式。

## 1. 技术栈与精确坐标（本机已验证可解析）

| 项 | 版本 / 坐标 |
| :-- | :-- |
| JDK | 21（Corretto 21.0.12.1，`maven.compiler.release=21`） |
| Maven | 3.9.9（本机原本没有，已解压到 `../tools/apache-maven-3.9.9`） |
| Quarkus | `io.quarkus:quarkus-bom:3.40.1.1`（官方 SDK 1.5.1.Final 同款） |
| 服务端 | `org.a2aproject.sdk:a2a-java-sdk-reference-jsonrpc:1.5.1.Final` |
| 客户端 | `org.a2aproject.sdk:a2a-java-sdk-client:1.5.1.Final` |
| 客户端传输 | `org.a2aproject.sdk:a2a-java-sdk-client-transport-jsonrpc:1.5.1.Final` |
| 运行时 | `io.quarkus:quarkus-resteasy`（带来 CDI Arc + Vert.x HTTP + JAX-RS API） |
| 镜像 | `../tools/settings.xml` 已配阿里云 Maven 镜像 |

> 注意：Maven Central 上还有一个旧的 `io.github.a2asdk:a2a-java-sdk-client:1.0.0.Alpha3`
> （Alpha 早期线），**不要用错**；当前正式线统一在 `org.a2aproject.sdk` 下，版本 `1.5.1.Final`。

## 2. 工程结构

```text
demo-java-sdk/
├── pom.xml                         # Maven 工程（Quarkus BOM + A2A SDK + exec 插件）
├── run-demo.ps1                    # 一键：打包→起 Quarkus(8082)→跑客户端→停服务
├── demo-output.txt                 # 本机真实运行输出（55 行）
├── client.out.log / server.out.log / server.err.log
└── src/main/
    ├── resources/application.properties   # 端口 8082、鉴权关闭
    └── java/a2a/demo/sdk/
        ├── AgentCardProducer.java   # @Produces @PublicAgentCard AgentCard（名片）
        ├── CalcAgentExecutor.java   # @Produces AgentExecutor（业务：计算器/多轮/分片）
        ├── ExpressionParser.java    # 递归下降四则运算解析器
        └── ClientMain.java          # 官方客户端：阻塞 + 流式两种模式
```

## 3. 服务端是怎么跑起来的（关键理解）

官方 `a2a-java-sdk-reference-jsonrpc` 是一个 **Quarkus/CDI 库**，它内部已经提供：

- `A2AServerRoutes`：一个 CDI `@Singleton`，`@Observes Router` 时向 Vert.x 注册
  `GET /.well-known/agent-card.json` 与 `POST /`（JSON-RPC，含 `message/send`、`message/stream`、
  `tasks/get`、`tasks/list`、`tasks/cancel` 等方法）；
- `DefaultRequestHandler`、`InMemoryTaskStore`、`JSONRPCHandler` 等 CDI Bean，负责任务状态机、
  事件队列、SSE 序列化与 JSON-RPC 封装。

**我们只需要提供两个 Bean**（见官方 examples-server 的同款写法）：

```java
@ApplicationScoped
public class AgentCardProducer {
    @Produces @PublicAgentCard
    public AgentCard agentCard() {
        return AgentCard.builder()
            .name("CalcAgent ...")
            .supportedInterfaces(List.of(new AgentInterface("JSONRPC", "http://127.0.0.1:8082")))
            .capabilities(AgentCapabilities.builder().streaming(true).pushNotifications(false).build())
            .skills(List.of(...)).build();
    }
}

@ApplicationScoped
public class CalcAgentExecutor {
    @Produces
    public AgentExecutor agentExecutor() {
        return new AgentExecutor() {
            public void execute(RequestContext ctx, AgentEmitter emitter) {
                if (ctx.getTask() == null) emitter.submit();      // 新任务先 SUBMITTED
                String expr = extractExpression(ctx.getUserInput("\n"));
                if (expr == null) {                                  // 信息不足 → 多轮
                    emitter.requiresInput(emitter.messageBuilder()
                        .parts(List.of(new TextPart(PROMPT))).build());
                    return;
                }
                emitter.startWork();
                String answer = expr + " = " + calc(expr);
                String aid = "art-" + ctx.getTaskId();
                for (int i = 0; i < answer.length(); i += 4) {       // 分片 artifact
                    emitter.addArtifact(List.of(new TextPart(piece)), aid, "计算结果",
                            null, i != 0, i + 4 >= answer.length()); // 首片 append=false
                }
                emitter.complete();
            }
            public void cancel(RequestContext c, AgentEmitter e) { throw new UnsupportedOperationError(); }
        };
    }
}
```

> 服务端**没有写任何 HTTP 路由 / JSON 解析 / SSE 代码**——这些全部由 SDK + Quarkus 完成，
> 这正是“用官方 SDK”与 Demo1“零依赖手写协议”的本质区别。

## 4. 客户端两种模式（重要）

`ClientConfig.setStreaming(...)` 与名片 `capabilities.streaming` 共同决定走哪条通道：

| 模式 | 配置 | JSON-RPC 方法 | 行为 |
| :-- | :-- | :-- | :-- |
| 阻塞 | `setStreaming(false)` | `message/send` | 一次请求同步返回最终 `TaskEvent`，连接即关 |
| 流式 | `setStreaming(true)` | `message/stream` | SSE 持续推送 `statusUpdate` / `artifactUpdate` |

```java
Client client = Client.builder(card)
    .withTransport(JSONRPCTransport.class, new JSONRPCTransportConfig()) // 默认 JDK HttpClient
    .clientConfig(new ClientConfig.Builder().setStreaming(true).build())
    .build();

client.sendMessage(message, List.of(consumer), errorHandler, null); // 4 参重载可传本次 consumer
```

**踩坑（已在代码中处理）**：

1. **多轮对话不要复用同一个流式 Client 连续发**。`INPUT_REQUIRED` 是非终态，SSE 会保持打开；
   第二次 `message/stream` 会让服务端把后续事件同时广播给旧连接，导致 consumer 收到重复事件。
   因此本 Demo 用**阻塞客户端**跑单轮/多轮/查询（连接即关，结果确定），另起一个**流式客户端**
   只跑一个会到达 `COMPLETED` 的独立任务来演示分片。
2. 同一 `artifactId` 的**第一片必须 `append=false`** 创建 artifact，之后才能 `append=true` 追加。
3. 枚举是 `TaskState.TASK_STATE_COMPLETED / TASK_STATE_INPUT_REQUIRED ...`（带 `TASK_STATE_` 前缀）。
4. `UnsupportedOperationError` 只有无参和 `(Integer, String, Map)` 构造，没有 `(String)`。
5. 正常结束时传输层可能以 `null` 回调 streamingErrorHandler，忽略 `null` 即可，不是错误。

## 5. 运行

一键（首次会自动用 `../tools` 里的 Maven 打包并下载依赖，约 1–2 分钟）：

```powershell
cd "C:\Users\Administrator\Desktop\项目基础包建设\A2A协议\a2a-demo\demo-java-sdk"
pwsh -File .\run-demo.ps1
```

手动两步：

```powershell
# 1) 打包（生成 target/quarkus-app/quarkus-run.jar）
..\tools\apache-maven-3.9.9\bin\mvn.cmd -s ..\tools\settings.xml -DskipTests package

# 2) 起服务
java -jar target\quarkus-app\quarkus-run.jar

# 3) 另开终端跑客户端
..\tools\apache-maven-3.9.9\bin\mvn.cmd -s ..\tools\settings.xml exec:java `
  "-Dexec.mainClass=a2a.demo.sdk.ClientMain" `
  "-Dexec.args=http://127.0.0.1:8082"
```

## 6. 真实运行结果（本机已验证，完整见 demo-output.txt）

- 名片：`binding=JSONRPC version=1.0 url=http://127.0.0.1:8082 streaming=true skills=2`。
- 阻塞单轮 `12 + 3 * 4`：`TASK_STATE_COMPLETED`，artifact `12 + 3 * 4 = 24`。
- 多轮：第一次 `TASK_STATE_INPUT_REQUIRED`（追问表达式，拿到 taskId）；
  带同一 taskId 发 `12*(3+4)` → `TASK_STATE_COMPLETED`，**同一 taskId**，artifact `84`。
- 阻塞 `256/16 = 16`；`getTask` / `listTasks(includeArtifacts=true)` 取回 3 个任务。
- 流式 `100/4`：`SUBMITTED → WORKING → 3 个 artifactUpdate 分片（首片 append=false，
  末片 lastChunk=true）→ COMPLETED`，拼接 `100/4 = 25`。

## 7. 生产落地提示

- 这是官方**参考实现**（Quarkus）。若你的技术栈是 Spring，可关注社区 starter
  `org.springaicommunity:spring-ai-a2a-server-autoconfigure`，协议层与本 Demo 完全一致。
- 生产还需补齐：鉴权（`a2a.authorization.required` + 安全方案）、持久化 TaskStore、
  推送通知（push notifications）、限流/超时、可观测性，以及把内存任务存储换成数据库实现。
