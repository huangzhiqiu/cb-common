package a2a.demo.sdk;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

import org.a2aproject.sdk.server.agentexecution.AgentExecutor;
import org.a2aproject.sdk.server.agentexecution.RequestContext;
import org.a2aproject.sdk.server.tasks.AgentEmitter;
import org.a2aproject.sdk.spec.A2AError;
import org.a2aproject.sdk.spec.Message;
import org.a2aproject.sdk.spec.TextPart;
import org.a2aproject.sdk.spec.UnsupportedOperationError;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 计算器智能体执行器（官方 SDK 服务端业务入口）。
 *
 * <p>SDK 收到 {@code message/send} 或 {@code message/stream} 后，会调用
 * {@link AgentExecutor#execute(RequestContext, AgentEmitter)}；
 * 我们通过 {@link AgentEmitter} 发出状态更新与 artifact 分片，框架负责落库、
 * 事件队列、SSE 序列化与 JSON-RPC 封装。
 *
 * <p>业务与 Demo1/Demo2 完全一致：
 * <ul>
 *   <li>直接给表达式 → SUBMITTED/WORKING → 分片 artifact → COMPLETED；</li>
 *   <li>只说“帮我算一下”没有表达式 → INPUT_REQUIRED，客户端带同一 taskId 续聊后完成。</li>
 * </ul>
 */
@ApplicationScoped
public class CalcAgentExecutor {

    private static final Pattern EXPR_PATTERN =
            Pattern.compile("[0-9][0-9.+*/%()\\s-]*[0-9)）]");

    private static final String PROMPT =
            "我是计算器智能体。请直接输入要计算的表达式，例如：12*(3+4) 或 100/4。";

    @Produces
    public AgentExecutor agentExecutor() {
        return new AgentExecutor() {
            @Override
            public void execute(RequestContext context, AgentEmitter emitter) throws A2AError {
                String text = context.getUserInput("\n");

                // 新任务先显式 SUBMITTED；续聊任务（context.getTask()!=null）已处于
                // INPUT_REQUIRED，直接推进到 WORKING 即可。
                if (context.getTask() == null) {
                    emitter.submit();
                }

                String expr = extractExpression(text);
                if (expr == null) {
                    // 信息不足 → 中断态 INPUT_REQUIRED（非终态，等待客户端补全）
                    Message prompt = emitter.messageBuilder()
                            .parts(List.of(new TextPart(PROMPT)))
                            .build();
                    emitter.requiresInput(prompt);
                    return;
                }

                emitter.startWork();
                try {
                    double value = new ExpressionParser(expr).parse();
                    String answer = expr + " = " + formatNumber(value);
                    String artifactId = "art-" + context.getTaskId();

                    // 模拟流式输出：第一片 append=false 创建 artifact，之后 append=true 追加
                    int chunkSize = 4;
                    for (int i = 0; i < answer.length(); i += chunkSize) {
                        String piece = answer.substring(i, Math.min(i + chunkSize, answer.length()));
                        boolean lastChunk = i + chunkSize >= answer.length();
                        emitter.addArtifact(
                                List.of(new TextPart(piece)),
                                artifactId,
                                "计算结果",
                                null,
                                i != 0,        // append：首片 false，后续 true
                                lastChunk);    // lastChunk：最后一片 true
                        Thread.sleep(60);
                    }
                    emitter.complete();
                } catch (Exception e) {
                    Message err = emitter.messageBuilder()
                            .parts(List.of(new TextPart(
                                    "表达式无法计算：" + e.getMessage() + "。请检查后重新发送。")))
                            .build();
                    emitter.fail(err);
                }
            }

            @Override
            public void cancel(RequestContext context, AgentEmitter emitter) throws A2AError {
                // Demo 不实现取消，返回标准不支持错误（该异常只有无参 / 三参构造）
                throw new UnsupportedOperationError();
            }
        };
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
        if (Double.isNaN(v) || Double.isInfinite(v)) {
            throw new ArithmeticException("结果非法");
        }
        if (v == Math.rint(v) && Math.abs(v) < 1e15) {
            return Long.toString((long) v);
        }
        return String.valueOf(v);
    }
}
