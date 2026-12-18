package a2a.demo;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 零依赖 A2A 服务端（HTTP+JSON/REST 绑定，对应规范第 11 章）。
 *
 * 实现的端点：
 *   GET  /.well-known/agent-card.json   智能体名片（规范第 8 章）
 *   POST /message:send                   同步发送消息（规范 3.1.1 / 11.4）
 *   POST /message:stream                 SSE 流式发送（规范 3.1.2 / 11.7）
 *   GET  /tasks                          列出任务（规范 3.1.4）
 *   GET  /tasks/{id}                     查询任务（规范 3.1.3）
 *   POST /tasks/{id}:cancel              取消任务（规范 3.1.5）
 *
 * 业务场景：一个“计算器智能体”。
 *   - 直接给表达式（如 12 + 3 * 4）→ COMPLETED，返回 artifact；
 *   - 只说“帮我算一下”没有表达式 → INPUT_REQUIRED，客户端带 taskId 补全后完成；
 *   - 流式接口把结果分片通过 SSE 推给客户端。
 */
public class A2aServer {

    private static final Pattern EXPR_PATTERN =
            Pattern.compile("[0-9][0-9.+*/%()\\s-]*[0-9)）]");

    private final Map<String, TaskRec> tasks = new ConcurrentHashMap<>();
    private final int port;

    public A2aServer(int port) {
        this.port = port;
    }

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        A2aServer app = new A2aServer(port);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", app::handle);
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("[A2A-Server] 零依赖 Demo 服务端已启动: http://127.0.0.1:" + port);
        System.out.println("[A2A-Server] 名片地址: http://127.0.0.1:" + port + "/.well-known/agent-card.json");
    }

    // ---------------- 路由 ----------------

    private void handle(HttpExchange ex) throws IOException {
        try {
            String method = ex.getRequestMethod();
            String path = ex.getRequestURI().getPath();
            addCors(ex);

            if ("OPTIONS".equals(method)) {
                ex.sendResponseHeaders(204, -1);
                return;
            }

            if ("GET".equals(method) && "/.well-known/agent-card.json".equals(path)) {
                sendJson(ex, 200, agentCard());
                return;
            }
            if ("GET".equals(method) && "/".equals(path)) {
                sendJson(ex, 200, Map.of(
                        "service", "A2A zero-dependency demo server",
                        "card", "/.well-known/agent-card.json",
                        "endpoints", List.of("/message:send", "/message:stream", "/tasks", "/tasks/{id}")));
                return;
            }
            if ("POST".equals(method) && "/message:send".equals(path)) {
                Map<String, Object> req = readJson(ex);
                TaskRec t = processMessage(req);
                sendJson(ex, 200, Map.of("task", taskJson(t)));
                return;
            }
            if ("POST".equals(method) && "/message:stream".equals(path)) {
                streamMessage(ex, readJson(ex));
                return;
            }
            if ("GET".equals(method) && "/tasks".equals(path)) {
                List<Object> list = new ArrayList<>();
                for (TaskRec t : tasks.values()) list.add(taskJson(t));
                sendJson(ex, 200, Map.of("tasks", list));
                return;
            }
            if ("GET".equals(method) && path.startsWith("/tasks/")) {
                String id = path.substring("/tasks/".length());
                TaskRec t = tasks.get(id);
                if (t == null) {
                    sendError(ex, 404, "TaskNotFoundError", "任务不存在: " + id);
                } else {
                    sendJson(ex, 200, taskJson(t));
                }
                return;
            }
            if ("POST".equals(method) && path.matches("/tasks/[^/]+:cancel")) {
                String id = path.substring("/tasks/".length(), path.length() - ":cancel".length());
                TaskRec t = tasks.get(id);
                if (t == null) {
                    sendError(ex, 404, "TaskNotFoundError", "任务不存在: " + id);
                    return;
                }
                if (isTerminal(t.state)) {
                    sendError(ex, 400, "TaskNotCancelableError", "任务已处于终态 " + t.state + "，无法取消");
                    return;
                }
                t.state = "TASK_STATE_CANCELED";
                t.agentText = "任务已被客户端取消。";
                sendJson(ex, 200, taskJson(t));
                return;
            }
            sendError(ex, 404, "UnsupportedOperationError", "未实现的路由: " + method + " " + path);
        } catch (IllegalArgumentException e) {
            sendError(ex, 400, "InvalidParamsError", e.getMessage());
        } catch (Exception e) {
            sendError(ex, 500, "InternalError", String.valueOf(e.getMessage()));
        }
    }

    // ---------------- 业务逻辑 ----------------

    private TaskRec processMessage(Map<String, Object> req) {
        Map<String, Object> message = Json.obj(req.get("message"));
        String text = firstText(message);
        String msgTaskId = Json.str(message, "taskId");
        String msgContextId = Json.str(message, "contextId");

        TaskRec t;
        if (msgTaskId != null && tasks.containsKey(msgTaskId)) {
            t = tasks.get(msgTaskId);
        } else {
            t = new TaskRec();
            t.id = "task-" + UUID.randomUUID();
            t.contextId = msgContextId != null ? msgContextId : "ctx-" + UUID.randomUUID();
            t.state = "TASK_STATE_SUBMITTED";
            tasks.put(t.id, t);
        }

        String expr = extractExpression(text);
        if (expr == null) {
            // 缺少参数 → 中断态 INPUT_REQUIRED，等待客户端多轮补全
            t.state = "TASK_STATE_INPUT_REQUIRED";
            t.agentText = "我是计算器智能体。请直接输入要计算的表达式，例如：12*(3+4) 或 100/4。";
            t.artifactText = null;
            return t;
        }
        try {
            double value = new ExpressionParser(expr).parse();
            t.artifactText = expr + " = " + formatNumber(value);
            t.state = "TASK_STATE_COMPLETED";
            t.agentText = null;
        } catch (Exception e) {
            t.state = "TASK_STATE_FAILED";
            t.agentText = "表达式无法计算：" + e.getMessage() + "。请检查后重新发送。";
            t.artifactText = null;
        }
        return t;
    }

    private void streamMessage(HttpExchange ex, Map<String, Object> req) throws IOException, InterruptedException {
        TaskRec t = processMessage(req);

        ex.getResponseHeaders().set("Content-Type", "text/event-stream; charset=utf-8");
        ex.getResponseHeaders().set("Cache-Control", "no-cache");
        ex.getResponseHeaders().set("Connection", "close");
        ex.sendResponseHeaders(200, 0);
        OutputStream os = ex.getResponseBody();

        // 1) 状态更新：WORKING（若直接完成）或保持 INPUT_REQUIRED / FAILED
        String workingState = "TASK_STATE_WORKING";
        writeSse(os, Map.of("statusUpdate", statusEvent(t, workingState)));
        os.flush();
        Thread.sleep(150);

        if ("TASK_STATE_COMPLETED".equals(t.state)) {
            // 2) 产出物分片：模拟逐段流式输出
            String full = t.artifactText;
            String artifactId = "art-" + t.id;
            int chunkSize = 4;
            int idx = 0;
            int seq = 0;
            while (idx < full.length()) {
                String piece = full.substring(idx, Math.min(idx + chunkSize, full.length()));
                idx += chunkSize;
                boolean last = idx >= full.length();
                Map<String, Object> artifact = new LinkedHashMap<>();
                artifact.put("artifactId", artifactId);
                artifact.put("name", "计算结果");
                artifact.put("parts", List.of(Map.of("text", piece)));
                Map<String, Object> update = new LinkedHashMap<>();
                update.put("taskId", t.id);
                update.put("contextId", t.contextId);
                update.put("artifact", artifact);
                update.put("append", true);
                update.put("lastChunk", last);
                writeSse(os, Map.of("artifactUpdate", update));
                os.flush();
                Thread.sleep(120);
                seq++;
            }
        }

        // 3) 最终状态更新
        writeSse(os, Map.of("statusUpdate", statusEvent(t, t.state)));
        os.flush();
        os.close();
    }

    private Map<String, Object> statusEvent(TaskRec t, String state) {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("state", state);
        if (t.agentText != null && ("TASK_STATE_INPUT_REQUIRED".equals(state) || "TASK_STATE_FAILED".equals(state))) {
            status.put("message", Map.of(
                    "role", "ROLE_AGENT",
                    "parts", List.of(Map.of("text", t.agentText))));
        }
        Map<String, Object> ev = new LinkedHashMap<>();
        ev.put("taskId", t.id);
        ev.put("contextId", t.contextId);
        ev.put("status", status);
        return ev;
    }

    // ---------------- 数据组装 ----------------

    private Map<String, Object> taskJson(TaskRec t) {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("state", t.state);
        if (t.agentText != null
                && ("TASK_STATE_INPUT_REQUIRED".equals(t.state) || "TASK_STATE_FAILED".equals(t.state))) {
            status.put("message", Map.of(
                    "role", "ROLE_AGENT",
                    "parts", List.of(Map.of("text", t.agentText))));
        }
        Map<String, Object> task = new LinkedHashMap<>();
        task.put("id", t.id);
        task.put("contextId", t.contextId);
        task.put("status", status);
        if (t.artifactText != null) {
            task.put("artifacts", List.of(Map.of(
                    "artifactId", "art-" + t.id,
                    "name", "计算结果",
                    "parts", List.of(Map.of("text", t.artifactText)))));
        }
        return task;
    }

    private Map<String, Object> agentCard() {
        Map<String, Object> iface = new LinkedHashMap<>();
        iface.put("url", "http://127.0.0.1:" + port);
        iface.put("protocolBinding", "HTTP+JSON");
        iface.put("protocolVersion", "1.0");

        Map<String, Object> calcSkill = new LinkedHashMap<>();
        calcSkill.put("id", "calculator");
        calcSkill.put("name", "计算器");
        calcSkill.put("description", "计算四则运算表达式，支持括号、小数与取模。");
        calcSkill.put("tags", List.of("math", "calculator", "arithmetic"));
        calcSkill.put("examples", List.of("12 + 3 * 4", "(1+2)*3", "100/4"));

        Map<String, Object> multiSkill = new LinkedHashMap<>();
        multiSkill.put("id", "multi-turn");
        multiSkill.put("name", "多轮补全");
        multiSkill.put("description", "信息不足时返回 INPUT_REQUIRED，客户端携带 taskId 补充后继续。");
        multiSkill.put("tags", List.of("multi-turn", "input-required"));
        multiSkill.put("examples", List.of("帮我算一下"));

        Map<String, Object> capabilities = new LinkedHashMap<>();
        capabilities.put("streaming", true);
        capabilities.put("pushNotifications", false);

        Map<String, Object> card = new LinkedHashMap<>();
        card.put("protocolVersion", "1.0");
        card.put("name", "CalcAgent 计算器智能体（零依赖 Demo）");
        card.put("description", "用 JDK 内置 HttpServer 手写的 A2A HTTP+JSON 绑定示例，用于学习协议。");
        card.put("supportedInterfaces", List.of(iface));
        card.put("capabilities", capabilities);
        card.put("defaultInputModes", List.of("text/plain"));
        card.put("defaultOutputModes", List.of("text/plain"));
        card.put("skills", List.of(calcSkill, multiSkill));
        return card;
    }

    // ---------------- 工具方法 ----------------

    private static String firstText(Map<String, Object> message) {
        if (message == null) return "";
        Object partsObj = message.get("parts");
        if (partsObj instanceof List<?> parts && !parts.isEmpty()) {
            Object first = parts.get(0);
            if (first instanceof Map<?, ?> p) {
                Object text = p.get("text");
                return text == null ? "" : text.toString();
            }
        }
        return "";
    }

    private static String extractExpression(String text) {
        if (text == null) return null;
        Matcher m = EXPR_PATTERN.matcher(text);
        String best = null;
        while (m.find()) {
            String candidate = m.group().trim();
            boolean hasDigit = candidate.matches(".*\\d.*");
            boolean hasOp = candidate.matches(".*[-+*/%].*");
            if (hasDigit && hasOp && candidate.length() >= 3) {
                best = candidate;
            }
        }
        return best;
    }

    private static String formatNumber(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) throw new ArithmeticException("结果非法");
        if (v == Math.rint(v) && Math.abs(v) < 1e15) {
            return Long.toString((long) v);
        }
        return String.valueOf(v);
    }

    private static boolean isTerminal(String state) {
        return "TASK_STATE_COMPLETED".equals(state)
                || "TASK_STATE_FAILED".equals(state)
                || "TASK_STATE_CANCELED".equals(state)
                || "TASK_STATE_REJECTED".equals(state);
    }

    private static void addCors(HttpExchange ex) {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type,A2A-Version,A2A-Extensions");
    }

    private static Map<String, Object> readJson(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        if (body.isBlank()) return new LinkedHashMap<>();
        Object parsed = Json.parse(body);
        return Json.obj(parsed);
    }

    private static void sendJson(HttpExchange ex, int status, Object payload) throws IOException {
        byte[] data = Json.write(payload).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/a2a+json; charset=utf-8");
        ex.sendResponseHeaders(status, data.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(data);
        }
    }

    private static void sendError(HttpExchange ex, int status, String reason, String detail) throws IOException {
        Map<String, Object> err = new LinkedHashMap<>();
        err.put("type", "https://a2a-protocol.org/errors/" + reason.toLowerCase().replace("error", ""));
        err.put("title", reason);
        err.put("status", status);
        err.put("detail", detail);
        sendJson(ex, status, err);
    }

    private static void writeSse(OutputStream os, Object event) throws IOException {
        String line = "data: " + Json.write(event) + "\n\n";
        os.write(line.getBytes(StandardCharsets.UTF_8));
    }

    /** 任务内存记录（Demo 用，生产应落库）。 */
    private static final class TaskRec {
        String id;
        String contextId;
        String state;
        String agentText;
        String artifactText;
    }

    /** 递归下降四则运算解析器，支持括号、小数、一元正负号、取模。 */
    private static final class ExpressionParser {
        private final String src;
        private int pos;

        ExpressionParser(String src) {
            this.src = src;
        }

        double parse() {
            double v = expression();
            skipWs();
            if (pos < src.length()) throw new IllegalArgumentException("无法解析的字符: " + src.substring(pos));
            return v;
        }

        private double expression() {
            double v = term();
            while (peek('+') || peek('-')) {
                char op = src.charAt(pos++);
                double r = term();
                v = op == '+' ? v + r : v - r;
            }
            return v;
        }

        private double term() {
            double v = factor();
            while (peek('*') || peek('/') || peek('%')) {
                char op = src.charAt(pos++);
                double r = factor();
                if (op == '*') v *= r;
                else if (op == '/') {
                    if (r == 0) throw new ArithmeticException("除数不能为 0");
                    v /= r;
                } else {
                    if (r == 0) throw new ArithmeticException("模数不能为 0");
                    v %= r;
                }
            }
            return v;
        }

        private double factor() {
            skipWs();
            if (peek('+')) { pos++; return factor(); }
            if (peek('-')) { pos++; return -factor(); }
            if (peek('(')) {
                pos++;
                double v = expression();
                expect(')');
                return v;
            }
            return number();
        }

        private double number() {
            skipWs();
            int start = pos;
            while (pos < src.length() && (Character.isDigit(src.charAt(pos)) || src.charAt(pos) == '.')) pos++;
            if (start == pos) throw new IllegalArgumentException("缺少数字");
            return Double.parseDouble(src.substring(start, pos));
        }

        private void skipWs() {
            while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) pos++;
        }

        private boolean peek(char c) {
            skipWs();
            return pos < src.length() && src.charAt(pos) == c;
        }

        private void expect(char c) {
            if (!peek(c)) throw new IllegalArgumentException("缺少 '" + c + "'");
            pos++;
        }
    }
}
