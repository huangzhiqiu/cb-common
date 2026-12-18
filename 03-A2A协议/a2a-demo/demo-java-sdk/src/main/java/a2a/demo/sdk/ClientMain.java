package a2a.demo.sdk;

import org.a2aproject.sdk.A2A;
import org.a2aproject.sdk.client.Client;
import org.a2aproject.sdk.client.ClientEvent;
import org.a2aproject.sdk.client.MessageEvent;
import org.a2aproject.sdk.client.TaskEvent;
import org.a2aproject.sdk.client.TaskUpdateEvent;
import org.a2aproject.sdk.client.config.ClientConfig;
import org.a2aproject.sdk.client.transport.jsonrpc.JSONRPCTransport;
import org.a2aproject.sdk.client.transport.jsonrpc.JSONRPCTransportConfig;
import org.a2aproject.sdk.jsonrpc.common.wrappers.ListTasksResult;
import org.a2aproject.sdk.spec.AgentCard;
import org.a2aproject.sdk.spec.AgentInterface;
import org.a2aproject.sdk.spec.Artifact;
import org.a2aproject.sdk.spec.ListTasksParams;
import org.a2aproject.sdk.spec.Message;
import org.a2aproject.sdk.spec.Part;
import org.a2aproject.sdk.spec.Task;
import org.a2aproject.sdk.spec.TaskArtifactUpdateEvent;
import org.a2aproject.sdk.spec.TaskQueryParams;
import org.a2aproject.sdk.spec.TaskState;
import org.a2aproject.sdk.spec.TaskStatusUpdateEvent;
import org.a2aproject.sdk.spec.TextPart;
import org.a2aproject.sdk.spec.UpdateEvent;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

/**
 * 官方 Java SDK 客户端：发现名片 → 阻塞式单轮/多轮/查询 → 流式分片演示。
 *
 * <p>运行：{@code mvn exec:java}（默认 http://127.0.0.1:8082），
 * 或 {@code java ... a2a.demo.sdk.ClientMain http://host:port}。
 *
 * <p>为什么拆成两个 Client：
 * <ul>
 *   <li><b>阻塞客户端</b>（streaming=false）走 JSON-RPC {@code message/send}，
 *       一次请求同步拿到最终 Task，连接即关，适合多轮对话与查询，输出确定、无事件串扰；</li>
 *   <li><b>流式客户端</b>（streaming=true）走 {@code message/stream} + SSE，
 *       用于观察 {@code statusUpdate}/{@code artifactUpdate} 分片。
 *       注意：INPUT_REQUIRED 是非终态，SSE 会保持打开，因此流式客户端只跑一个会到达
 *       COMPLETED 的独立任务，避免上一条未关闭的流把后续事件广播到旧 consumer。</li>
 * </ul>
 */
public class ClientMain {

    public static void main(String[] args) throws Exception {
        String base = args.length > 0 ? args[0] : "http://127.0.0.1:8082";

        section("0. 智能体发现：GET /.well-known/agent-card.json（A2A.getAgentCard）");
        AgentCard card = A2A.getAgentCard(base);
        AgentInterface iface = card.supportedInterfaces().get(0);
        System.out.println("name      = " + card.name());
        System.out.println("binding   = " + iface.protocolBinding()
                + "  version=" + iface.protocolVersion() + "  url=" + iface.url());
        System.out.println("streaming = " + card.capabilities().streaming()
                + "  skills=" + card.skills().size());

        // ---------- 阻塞模式：message/send ----------
        Client blocking = Client.builder(card)
                .withTransport(JSONRPCTransport.class, new JSONRPCTransportConfig())
                .clientConfig(new ClientConfig.Builder().setStreaming(false).build())
                .build();

        try {
            section("1. 阻塞模式单轮：12 + 3 * 4（message/send 同步返回最终 Task）");
            TurnResult r1 = sendBlocking(blocking, "12 + 3 * 4", null, null);
            System.out.println("  => 最终状态 " + r1.state + "，artifact: " + r1.artifact);

            section("2. 多轮交互：先“帮我算一下” → INPUT_REQUIRED，再带 taskId 补全");
            TurnResult r2a = sendBlocking(blocking, "你好，帮我算一下", null, null);
            System.out.println("  => 第一次状态 " + r2a.state + "，拿到 taskId=" + r2a.taskId);
            TurnResult r2b = sendBlocking(blocking, "12*(3+4)", r2a.contextId, r2a.taskId);
            System.out.println("  => 第二次状态 " + r2b.state + "，同一 taskId=" + r2b.taskId
                    + "，artifact: " + r2b.artifact);

            section("3. 阻塞模式再算一题：256/16");
            TurnResult r3 = sendBlocking(blocking, "256/16", null, null);
            System.out.println("  => 最终状态 " + r3.state + "，artifact: " + r3.artifact);

            section("4. 查询任务：getTask / listTasks");
            Task got = blocking.getTask(new TaskQueryParams(r1.taskId), null);
            System.out.println("getTask(" + r1.taskId + ") -> " + got.status().state()
                    + "，artifact=" + taskText(got));

            ListTasksResult list = blocking.listTasks(
                    ListTasksParams.builder().includeArtifacts(true).pageSize(50).build(), null);
            System.out.println("listTasks() -> totalSize=" + list.totalSize()
                    + "，返回 " + list.tasks().size() + " 个任务：");
            for (Task t : list.tasks()) {
                System.out.println("   - " + t.id() + "  " + pad(t.status().state()) + " " + taskText(t));
            }
        } finally {
            blocking.close();
        }

        // ---------- 流式模式：message/stream + SSE（单个终态任务，观察分片） ----------
        section("5. 流式模式：100/4（message/stream，观察 artifactUpdate 分片）");
        Client streaming = Client.builder(card)
                .withTransport(JSONRPCTransport.class, new JSONRPCTransportConfig())
                .clientConfig(new ClientConfig.Builder().setStreaming(true).build())
                // 正常结束时传输层可能以 null 回调，忽略即可；真正异常才打印
                .streamingErrorHandler(err -> {
                    if (err != null) System.err.println("  [stream-error] " + err);
                })
                .build();
        try {
            TurnResult r5 = sendStreaming(streaming, "100/4", null, null);
            System.out.println("  => 最终状态 " + r5.state + "，拼接 artifact: " + r5.artifact);
        } finally {
            streaming.close();
        }

        System.out.println();
        System.out.println("Demo 完成：官方 Java SDK 服务端 + 客户端闭环正常。");
    }

    /** 阻塞式发送：consumer 同步收到一个最终 TaskEvent，方法返回时结果已就绪。 */
    private static TurnResult sendBlocking(Client client, String text, String contextId, String taskId)
            throws Exception {
        Message message = (taskId == null)
                ? A2A.toUserMessage(text)
                : A2A.createUserTextMessage(text, contextId, taskId);

        System.out.println("→ message/send: " + text
                + (taskId != null ? "  (taskId=" + taskId + ")" : ""));

        TurnResult result = new TurnResult();
        client.sendMessage(message, List.of((event, card) -> {
            if (event instanceof TaskEvent te) {
                Task t = te.getTask();
                result.taskId = t.id();
                result.contextId = t.contextId();
                result.state = t.status().state();
                result.artifact.append(taskText(t));
                System.out.println("  [event] task            id=" + t.id()
                        + " state=" + t.status().state() + " artifact=" + taskText(t));
            } else if (event instanceof MessageEvent me) {
                System.out.println("  [event] message          " + quote(textOf(me.getMessage())));
            }
        }), null, null);
        return result;
    }

    /** 流式发送：异步接收 statusUpdate/artifactUpdate，等到本轮终态（或 INPUT_REQUIRED）。 */
    private static TurnResult sendStreaming(Client client, String text, String contextId, String taskId)
            throws Exception {
        Message message = (taskId == null)
                ? A2A.toUserMessage(text)
                : A2A.createUserTextMessage(text, contextId, taskId);

        System.out.println("→ message/stream: " + text
                + (taskId != null ? "  (taskId=" + taskId + ")" : ""));

        TurnResult result = new TurnResult();
        CountDownLatch latch = new CountDownLatch(1);

        BiConsumer<ClientEvent, AgentCard> consumer = (event, card) -> {
            if (event instanceof TaskEvent te) {
                Task t = te.getTask();
                result.taskId = t.id();
                result.contextId = t.contextId();
                result.state = t.status().state();
                System.out.println("  [event] task            id=" + t.id()
                        + " state=" + t.status().state());
            } else if (event instanceof TaskUpdateEvent tue) {
                Task t = tue.getTask();
                result.taskId = t.id();
                result.contextId = t.contextId();
                result.state = t.status().state();
                UpdateEvent update = tue.getUpdateEvent();

                if (update instanceof TaskStatusUpdateEvent su) {
                    String extra = (su.status() != null && su.status().message() != null)
                            ? textOf(su.status().message()) : "";
                    System.out.println("  [event] statusUpdate    state=" + t.status().state()
                            + (extra.isEmpty() ? "" : "  " + extra));
                    if (isTurnEnd(t.status().state())) {
                        latch.countDown();
                    }
                } else if (update instanceof TaskArtifactUpdateEvent au) {
                    String chunk = textOf(au.artifact());
                    result.artifact.append(chunk);
                    System.out.println("  [event] artifactUpdate   append=" + au.append()
                            + " lastChunk=" + au.lastChunk() + " text=" + quote(chunk));
                }
            } else if (event instanceof MessageEvent me) {
                System.out.println("  [event] message          " + quote(textOf(me.getMessage())));
            }
        };

        client.sendMessage(message, List.of(consumer),
                err -> {
                    if (err != null) System.err.println("  [stream-error] " + err);
                    latch.countDown();
                }, null);

        if (!latch.await(30, TimeUnit.SECONDS)) {
            System.out.println("  [warn] 等待结束事件超时（30s）");
        }
        return result;
    }

    private static boolean isTurnEnd(TaskState state) {
        return state == TaskState.TASK_STATE_COMPLETED
                || state == TaskState.TASK_STATE_FAILED
                || state == TaskState.TASK_STATE_CANCELED
                || state == TaskState.TASK_STATE_REJECTED
                || state == TaskState.TASK_STATE_INPUT_REQUIRED
                || state == TaskState.TASK_STATE_AUTH_REQUIRED;
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("=".repeat(78));
        System.out.println(title);
        System.out.println("=".repeat(78));
    }

    private static String textOf(Message message) {
        if (message == null || message.parts() == null) return "";
        StringBuilder sb = new StringBuilder();
        for (Part<?> part : message.parts()) {
            if (part instanceof TextPart tp) sb.append(tp.text());
        }
        return sb.toString();
    }

    private static String textOf(Artifact artifact) {
        if (artifact == null || artifact.parts() == null) return "";
        StringBuilder sb = new StringBuilder();
        for (Part<?> part : artifact.parts()) {
            if (part instanceof TextPart tp) sb.append(tp.text());
        }
        return sb.toString();
    }

    private static String taskText(Task task) {
        if (task.artifacts() == null) return "";
        StringBuilder sb = new StringBuilder();
        for (Artifact a : task.artifacts()) sb.append(textOf(a));
        return sb.toString();
    }

    private static String quote(String s) {
        return "'" + s.replace("\n", "\\n") + "'";
    }

    private static String pad(Object s) {
        return String.format("%-28s", s);
    }

    /** 一轮交互的收集结果。 */
    private static final class TurnResult {
        String taskId;
        String contextId;
        TaskState state;
        final StringBuilder artifact = new StringBuilder();
    }
}
