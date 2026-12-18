"""
A2A 官方 Python SDK 版 Demo —— 客户端。

演示：发现名片 → 单轮 → 多轮补全 → 流式事件 → 查询任务。
运行：python client.py [base_url]
"""

from __future__ import annotations

import asyncio
import sys
import uuid

import httpx

from a2a.client import create_client
from a2a.helpers.proto_helpers import (
    get_artifact_text,
    get_stream_response_text,
    new_text_part,
)
from a2a.types import (
    GetTaskRequest,
    ListTasksRequest,
    Message,
    Role,
    SendMessageRequest,
    TaskState,
)

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8081"


def section(title: str) -> None:
    print("\n" + "=" * 78)
    print(title)
    print("=" * 78)


def sname(state: int) -> str:
    """protobuf 枚举字段在 Python 里是整数，转成 SCREAMING_SNAKE_CASE 名称。"""
    try:
        return TaskState.Name(state)
    except Exception:
        return str(state)


def task_artifact_text(task) -> str:
    """把一个 Task 里所有 artifact 的所有 text part 无分隔拼接（分片本就是连续文本）。"""
    if not task or not task.artifacts:
        return ""
    return "".join(
        part.text
        for art in task.artifacts
        for part in art.parts
        if part.text
    )


def make_request(text: str, task_id: str | None = None) -> SendMessageRequest:
    message = Message(
        role=Role.ROLE_USER,
        message_id=str(uuid.uuid4()),
        parts=[new_text_part(text)],
    )
    if task_id:
        message.task_id = task_id
    return SendMessageRequest(message=message)


async def send_and_collect(client, text: str, task_id: str | None = None):
    """发送消息并迭代所有 StreamResponse 事件，返回 (task_id, 最终状态, 最终 Task)。"""
    print(f"→ send_message: {text!r}" + (f"  (taskId={task_id})" if task_id else ""))
    final_task = None
    tid = task_id
    state = None
    chunks: list[str] = []

    async for resp in client.send_message(make_request(text, task_id)):
        if resp.HasField("task"):
            final_task = resp.task
            tid = resp.task.id
            state = resp.task.status.state
            print(f"  [event] task            id={tid} state={sname(state)}")
        elif resp.HasField("status_update"):
            su = resp.status_update
            tid = su.task_id
            state = su.status.state
            extra = get_stream_response_text(resp)
            print(f"  [event] statusUpdate    state={sname(state)}  {extra}")
        elif resp.HasField("artifact_update"):
            au = resp.artifact_update
            chunk = get_stream_response_text(resp)
            chunks.append(chunk)
            print(
                f"  [event] artifactUpdate   append={au.append} "
                f"lastChunk={au.last_chunk} text={chunk!r}"
            )
        elif resp.HasField("message"):
            print(f"  [event] message          {get_stream_response_text(resp)!r}")

    return tid, state, final_task, "".join(chunks)


async def main() -> None:
    section("0. 智能体发现：GET /.well-known/agent-card.json")
    async with httpx.AsyncClient(timeout=10) as http:
        r = await http.get(f"{BASE}/.well-known/agent-card.json")
        print(f"HTTP {r.status_code}")
        print(r.text)

    client = await create_client(BASE)

    section("1. 单轮任务：12 + 3 * 4（SDK 自动处理流式/非流式）")
    tid1, state1, _, answer1 = await send_and_collect(client, "12 + 3 * 4")
    print(f"  => 最终状态 {sname(state1)}，artifact: {answer1}")

    section("2. 多轮交互：先“帮我算一下” → INPUT_REQUIRED，再带 taskId 补全")
    tid2, state2a, _, _ = await send_and_collect(client, "你好，帮我算一下")
    print(f"  => 第一次状态 {sname(state2a)}，拿到 taskId={tid2}")
    tid2b, state2b, _, answer2 = await send_and_collect(client, "12*(3+4)", task_id=tid2)
    print(f"  => 第二次状态 {sname(state2b)}，同一 taskId={tid2b}，artifact: {answer2}")

    section("3. 流式任务：256/16（观察 artifact 分片事件）")
    await send_and_collect(client, "256/16")

    section("4. 查询任务：get_task / list_tasks")
    got = await client.get_task(GetTaskRequest(id=tid1))
    print(f"get_task({tid1}) -> state={sname(got.status.state)}, artifact={task_artifact_text(got)}")

    listed = await client.list_tasks(ListTasksRequest(include_artifacts=True))
    print(f"list_tasks() -> 共 {len(listed.tasks)} 个任务：")
    for t in listed.tasks:
        print(f"   - {t.id}  {sname(t.status.state):<28} {task_artifact_text(t)}")

    section("Demo 完成：官方 SDK 版服务端 + 客户端闭环正常。")
    await client.close()


if __name__ == "__main__":
    asyncio.run(main())
