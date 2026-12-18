"""
A2A 官方 Python SDK 版 Demo —— 服务端（a2a-sdk 1.4.1）。

业务与零依赖 Java 版一致：计算器智能体，支持
  1) 单轮计算 12 + 3 * 4；
  2) 信息不足时进入 INPUT_REQUIRED，客户端带 taskId 补全；
  3) 流式产出 artifact 分片。

运行：python server.py   （监听 127.0.0.1:8081，JSON-RPC 绑定）
"""

from __future__ import annotations

import asyncio
import re
import uuid

import uvicorn
from starlette.applications import Starlette

from a2a.server.agent_execution.agent_executor import AgentExecutor
from a2a.server.agent_execution.context import RequestContext
from a2a.server.events.event_queue_v2 import EventQueue
from a2a.server.request_handlers import DefaultRequestHandler
from a2a.server.routes import create_agent_card_routes, create_jsonrpc_routes
from a2a.server.tasks.inmemory_task_store import InMemoryTaskStore
from a2a.server.tasks.task_updater import TaskUpdater
from a2a.types import (
    AgentCapabilities,
    AgentCard,
    AgentInterface,
    AgentSkill,
    Role,
    TaskState,
)
from a2a.helpers.proto_helpers import (
    get_message_text,
    new_task_from_user_message,
    new_text_message,
    new_text_part,
)

HOST = "127.0.0.1"
PORT = 8081

EXPR_RE = re.compile(r"^[0-9+\-*/().%\s]+$")


def calculate(expr: str) -> float:
    """仅允许数字与四则运算符，用空 builtins 的 eval 做本地演示计算。"""
    expr = expr.strip()
    if not expr or not EXPR_RE.match(expr) or not re.search(r"\d", expr):
        raise ValueError("表达式包含非法字符或为空")
    if not re.search(r"[-+*/%]", expr):
        raise ValueError("缺少运算符")
    value = eval(expr, {"__builtins__": {}}, {})  # noqa: S307 本地受控演示
    if not isinstance(value, (int, float)):
        raise ValueError("计算结果非法")
    return float(value)


def format_number(v: float) -> str:
    if v == int(v):
        return str(int(v))
    return str(v)


def extract_expression(text: str) -> str | None:
    """从自然语言里抽出最长的一段合法算式。"""
    best = None
    for candidate in re.findall(r"[0-9][0-9.+\-*/%()\s]*[0-9)]", text or ""):
        c = candidate.strip()
        if len(c) >= 3 and re.search(r"\d", c) and re.search(r"[-+*/%]", c):
            best = c
    return best


class CalcAgentExecutor(AgentExecutor):
    """官方 SDK 的 AgentExecutor：核心业务逻辑都在这里。"""

    async def execute(self, context: RequestContext, event_queue: EventQueue) -> None:
        user_text = get_message_text(context.message) if context.message else ""

        # 续聊时框架会从任务存储里取出 current_task；首轮则由用户消息新建任务。
        task = context.current_task or new_task_from_user_message(context.message)
        await event_queue.enqueue_event(task)

        updater = TaskUpdater(event_queue, task.id, task.context_id)
        await updater.submit()

        expr = extract_expression(user_text)

        # 场景 2：缺少表达式 → 中断态 INPUT_REQUIRED，等待客户端补全
        if expr is None:
            await updater.requires_input(
                new_text_message(
                    "我是计算器智能体。请直接输入要计算的表达式，例如：12*(3+4) 或 100/4。",
                    task_id=task.id,
                    context_id=task.context_id,
                )
            )
            return

        # 场景 1/3：计算并流式产出 artifact
        try:
            result = calculate(expr)
            answer = f"{expr} = {format_number(result)}"
        except Exception as exc:  # 计算失败 → FAILED 终态
            await updater.failed(
                new_text_message(
                    f"表达式无法计算：{exc}。请检查后重新发送。",
                    task_id=task.id,
                    context_id=task.context_id,
                )
            )
            return

        await updater.start_work()
        artifact_id = f"art-{task.id}"
        chunks = [answer[i : i + 4] for i in range(0, len(answer), 4)]
        for idx, chunk in enumerate(chunks):
            await updater.add_artifact(
                [new_text_part(chunk)],
                artifact_id=artifact_id,
                name="计算结果",
                # 第一片用 append=False 创建 artifact，之后才能 append=True 追加
                append=(idx != 0),
                last_chunk=(idx == len(chunks) - 1),
            )
            await asyncio.sleep(0.05)  # 模拟流式输出节奏
        await updater.complete()

    async def cancel(self, context: RequestContext, event_queue: EventQueue) -> None:
        task_id = context.task_id or (context.current_task.id if context.current_task else None)
        if not task_id:
            return
        updater = TaskUpdater(event_queue, task_id, context.context_id or "")
        await updater.cancel(
            new_text_message("任务已被客户端取消。", task_id=task_id, context_id=context.context_id)
        )


def build_agent_card() -> AgentCard:
    return AgentCard(
        name="CalcAgent 计算器智能体（Python SDK Demo）",
        description="使用官方 a2a-sdk 1.4.1 实现的计算器智能体，演示单轮/多轮/流式。",
        version="1.0.0",
        supported_interfaces=[
            AgentInterface(
                url=f"http://{HOST}:{PORT}",
                protocol_binding="JSONRPC",
                protocol_version="1.0",
            )
        ],
        capabilities=AgentCapabilities(streaming=True, push_notifications=False),
        default_input_modes=["text/plain"],
        default_output_modes=["text/plain"],
        skills=[
            AgentSkill(
                id="calculator",
                name="计算器",
                description="计算四则运算表达式，支持括号、小数与取模。",
                tags=["math", "calculator", "arithmetic"],
                examples=["12 + 3 * 4", "(1+2)*3", "100/4"],
            ),
            AgentSkill(
                id="multi-turn",
                name="多轮补全",
                description="信息不足时返回 INPUT_REQUIRED，客户端携带 taskId 补充后继续。",
                tags=["multi-turn", "input-required"],
                examples=["帮我算一下"],
            ),
        ],
    )


def create_app() -> Starlette:
    card = build_agent_card()
    handler = DefaultRequestHandler(
        agent_executor=CalcAgentExecutor(),
        task_store=InMemoryTaskStore(),
        agent_card=card,
    )
    return Starlette(
        routes=[
            *create_agent_card_routes(card),
            *create_jsonrpc_routes(handler, "/"),
        ]
    )


if __name__ == "__main__":
    print(f"[A2A-Py-Server] 启动: http://{HOST}:{PORT}")
    print(f"[A2A-Py-Server] 名片: http://{HOST}:{PORT}/.well-known/agent-card.json")
    uvicorn.run(create_app(), host=HOST, port=PORT, log_level="warning")
