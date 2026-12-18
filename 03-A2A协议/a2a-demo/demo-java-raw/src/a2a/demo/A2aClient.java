package a2a.demo;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 零依赖 A2A 客户端：演示“发现名片 → 单轮 → 多轮补全 → 流式 → 查询”完整链路。
 * 运行：java a2a.demo.A2aClient [baseUrl]
 */
public class A2aClient {

    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static String base = "http://127.0.0.1:8080";

    public static void main(String[] args) throws Exception {
        if (args.length > 0) base = args[0];

        section("0. 智能体发现：GET /.well-known/agent-card.json（规范第 8 章）");
        String card = get("/.well-known/agent-card.json");
        System.out.println(pretty(card));

        section("1. 单轮任务：POST /message:send，直接计算 12 + 3 * 4");
        String r1 = send("12 + 3 * 4", null, null);
        System.out.println("【响应】");
        System.out.println(pretty(r1));
        String id1 = extractTaskId(r1);

        section("2. 多轮交互：先只说“帮我算一下”，预期 INPUT_REQUIRED");
        String r2a = send("你好，帮我算一下", null, null);
        System.out.println("【第一次响应】");
        System.out.println(pretty(r2a));
        String id2 = extractTaskId(r2a);

        System.out.println("【第二次请求】携带 taskId=" + id2 + "，补充表达式 12*(3+4)");
        String r2b = send("12*(3+4)", id2, null);
        System.out.println("【第二次响应】");
        System.out.println(pretty(r2b));

        section("3. 流式任务：POST /message:stream 计算 256/16（SSE 实时事件）");
        stream("256/16");

        section("4. 列出任务：GET /tasks");
        System.out.println(pretty(get("/tasks")));

        section("5. 查询单个任务：GET /tasks/" + id1);
        System.out.println(pretty(get("/tasks/" + id1)));

        section("Demo 完成：以上就是一个最小但完整的 A2A 交互闭环。");
    }

    // ---------------- HTTP 封装 ----------------

    private static String get(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(base + path))
                .header("Accept", "application/a2a+json")
                .GET()
                .build();
        HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        System.out.println("→ GET " + path + "  HTTP " + resp.statusCode());
        return resp.body();
    }

    private static String send(String text, String taskId, String contextId) throws Exception {
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("role", "ROLE_USER");
        message.put("messageId", "msg-" + UUID.randomUUID());
        if (taskId != null) message.put("taskId", taskId);
        if (contextId != null) message.put("contextId", contextId);
        message.put("parts", List.of(Map.of("text", text)));

        Map<String, Object> body = Map.of("message", message);
        String json = Json.write(body);

        System.out.println("→ POST /message:send");
        System.out.println("【请求】");
        System.out.println(pretty(json));

        HttpRequest req = HttpRequest.newBuilder(URI.create(base + "/message:send"))
                .header("Content-Type", "application/a2a+json; charset=utf-8")
                .header("Accept", "application/a2a+json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        System.out.println("← HTTP " + resp.statusCode());
        return resp.body();
    }

    private static void stream(String text) throws Exception {
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("role", "ROLE_USER");
        message.put("messageId", "msg-" + UUID.randomUUID());
        message.put("parts", List.of(Map.of("text", text)));
        String json = Json.write(Map.of("message", message));

        System.out.println("→ POST /message:stream  body=" + json);
        HttpRequest req = HttpRequest.newBuilder(URI.create(base + "/message:stream"))
                .header("Content-Type", "application/a2a+json; charset=utf-8")
                .header("Accept", "text/event-stream")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        HttpResponse<java.io.InputStream> resp =
                HTTP.send(req, HttpResponse.BodyHandlers.ofInputStream());
        System.out.println("← HTTP " + resp.statusCode() + " Content-Type=" + resp.headers().firstValue("content-type").orElse(""));

        try (java.io.BufferedReader br = new java.io.BufferedReader(
                new java.io.InputStreamReader(resp.body(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("data:")) {
                    String payload = line.substring(5).trim();
                    System.out.println("  [SSE] " + pretty(payload));
                }
            }
        }
    }

    // ---------------- 工具 ----------------

    private static String extractTaskId(String responseJson) {
        try {
            Map<String, Object> root = Json.obj(Json.parse(responseJson));
            Map<String, Object> task = Json.obj(root.get("task"));
            return Json.str(task, "id");
        } catch (Exception e) {
            return null;
        }
    }

    /** 简单美化：在逗号/大括号后换行缩进，方便阅读报文。 */
    private static String pretty(String json) {
        StringBuilder out = new StringBuilder();
        int indent = 0;
        boolean inStr = false;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) inStr = !inStr;
            if (inStr) {
                out.append(c);
                continue;
            }
            switch (c) {
                case '{', '[' -> {
                    indent++;
                    out.append(c).append('\n').append("  ".repeat(indent));
                }
                case '}', ']' -> {
                    indent--;
                    out.append('\n').append("  ".repeat(indent)).append(c);
                }
                case ',' -> out.append(c).append('\n').append("  ".repeat(indent));
                case ':' -> out.append(": ");
                default -> out.append(c);
            }
        }
        return out.toString();
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("=".repeat(78));
        System.out.println(title);
        System.out.println("=".repeat(78));
    }
}
