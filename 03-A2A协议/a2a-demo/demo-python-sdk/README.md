# Demo 2：官方 Python SDK（a2a-sdk 1.4.1）

> 用官方 **`a2a-sdk`** 实现同一个计算器智能体，服务端基于 Starlette + uvicorn，
> 客户端用官方 `Client` 走 JSON-RPC 绑定。适合对比“手写协议”与“官方 SDK”的差异。
> 对应规范：第 9 章 JSON-RPC 绑定、第 3 章操作、第 4 章数据模型。

## 1. 与零依赖版的区别

| 维度 | Demo 1 零依赖 Java | Demo 2 官方 Python SDK |
| :--- | :--- | :--- |
| 依赖 | 仅 JDK 内置 HttpServer | `a2a-sdk[http-server]==1.4.1` + uvicorn |
| 服务端 | 手写路由/JSON/SSE | `DefaultRequestHandler` + `create_agent_card_routes` + `create_jsonrpc_routes` |
| 业务写法 | 直接拼 Map/JSON | 实现 `AgentExecutor.execute()`，用 `TaskUpdater` 发事件 |
| 客户端 | 手写 HttpClient + 解析 | `create_client()` + `client.send_message()` 异步事件流 |
| 协议绑定 | HTTP+JSON/REST（第 11 章） | JSON-RPC 2.0（第 9 章） |

## 2. 关键 SDK 用法（1.4.1 实测）

```python
# 服务端：1.x 已移除 A2AStarletteApplication，改为自己组装 Starlette
handler = DefaultRequestHandler(
    agent_executor=CalcAgentExecutor(),
    task_store=InMemoryTaskStore(),
    agent_card=card,
)
app = Starlette(routes=[
    *create_agent_card_routes(card),   # GET /.well-known/agent-card.json
    *create_jsonrpc_routes(handler, "/"),  # POST /  JSON-RPC + SSE
])
uvicorn.run(app, host="127.0.0.1", port=8081)

# Executor 内：先入队 Task，再用 TaskUpdater 发状态/产出物
task = context.current_task or new_task_from_user_message(context.message)
await event_queue.enqueue_event(task)
updater = TaskUpdater(event_queue, task.id, task.context_id)
await updater.submit()
await updater.requires_input(new_text_message("请输入表达式 ...", task_id=task.id, context_id=task.context_id))
await updater.start_work()
await updater.add_artifact([new_text_part("12 +")], artifact_id=aid, append=False, last_chunk=False)  # 首片必须 append=False
await updater.add_artifact([new_text_part(" 24")], artifact_id=aid, append=True, last_chunk=True)
await updater.complete()

# 客户端：create_client 会自动发现名片并选择 JSON-RPC 传输
client = await create_client("http://127.0.0.1:8081")
async for ev in client.send_message(SendMessageRequest(message=Message(role=Role.ROLE_USER, parts=[new_text_part("12+3*4")]))):
    ...  # ev 是 StreamResponse：task / status_update / artifact_update / message
```

> 踩坑记录（已在代码中处理）：
> 1. `DefaultRequestHandler` 在 1.4.1 是 `DefaultRequestHandlerV2` 的别名，要从 `a2a.server.request_handlers` 包导入，而不是 `...default_request_handler` 模块（那里只有 `LegacyRequestHandler`）。
> 2. 同一个 `artifact_id` 的第一片必须 `append=False` 创建，之后才能 `append=True` 追加，否则服务端报 `append=True for nonexistent artifact_id`。
> 3. protobuf 枚举字段在 Python 里是整数，展示用 `TaskState.Name(x)` 转成 `TASK_STATE_*` 字符串。

## 3. 目录结构

```text
demo-python-sdk/
├── server.py            # 官方 SDK 服务端（AgentExecutor + Starlette + uvicorn）
├── client.py            # 官方 SDK 客户端（发现/单轮/多轮/流式/查询）
├── requirements.txt     # a2a-sdk[http-server]==1.4.1, uvicorn
├── run-demo.ps1         # 一键：起服务→跑客户端→停服务
├── demo-output.txt      # 本机真实运行输出
├── server.out.log / client.out.log
```

## 4. 运行

```powershell
cd "C:\Users\Administrator\Desktop\项目基础包建设\A2A协议\a2a-demo\demo-python-sdk"
python -m pip install -r requirements.txt -i https://pypi.tuna.tsinghua.edu.cn/simple
pwsh -File .\run-demo.ps1
```

手动两步：

```powershell
python server.py                 # 终端 1
python client.py http://127.0.0.1:8081   # 终端 2
```

## 5. 真实运行结果（本机已验证，见 demo-output.txt）

- 名片 `protocolBinding=JSONRPC`、`protocolVersion=1.0`、`streaming=true`。
- 单轮 `12 + 3 * 4 = 24`：事件序列 `SUBMITTED → WORKING → 4 个 artifactUpdate 分片 → COMPLETED`。
- 多轮：第一次 `TASK_STATE_INPUT_REQUIRED`（追问表达式），带同一 `taskId` 第二次 `12*(3+4)=84`，同一任务 ID 变为 `COMPLETED`。
- 流式 `256/16 = 16`；`get_task` / `list_tasks(include_artifacts=True)` 均能取回结果。
