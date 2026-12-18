package a2a.demo.sdk;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

import org.a2aproject.sdk.server.PublicAgentCard;
import org.a2aproject.sdk.spec.AgentCapabilities;
import org.a2aproject.sdk.spec.AgentCard;
import org.a2aproject.sdk.spec.AgentInterface;
import org.a2aproject.sdk.spec.AgentSkill;

import java.util.List;

/**
 * 智能体名片（Agent Card）生产者。
 *
 * <p>官方 Java SDK 的参考服务端（a2a-java-sdk-reference-jsonrpc）是 Quarkus/CDI 应用：
 * 容器启动时会收集带 {@link PublicAgentCard} 限定符的 {@link AgentCard} Bean，
 * 自动暴露 {@code GET /.well-known/agent-card.json}，并校验名片声明的传输与 classpath 一致。
 */
@ApplicationScoped
public class AgentCardProducer {

    /** 与 application.properties 中 quarkus.http.port 保持一致。 */
    private static final String SERVER_URL = "http://127.0.0.1:8082";

    @Produces
    @PublicAgentCard
    public AgentCard agentCard() {
        return AgentCard.builder()
                .name("CalcAgent 计算器智能体（Java SDK Demo）")
                .description("使用官方 a2a-java-sdk 1.5.1.Final（Quarkus + JSON-RPC 绑定）实现的计算器智能体。")
                // 2 参构造默认 protocolVersion=1.0、tenant=null
                .supportedInterfaces(List.of(new AgentInterface("JSONRPC", SERVER_URL)))
                .version("1.0.0")
                .capabilities(AgentCapabilities.builder()
                        .streaming(true)
                        .pushNotifications(false)
                        .build())
                .defaultInputModes(List.of("text/plain"))
                .defaultOutputModes(List.of("text/plain"))
                .skills(List.of(
                        AgentSkill.builder()
                                .id("calculator")
                                .name("计算器")
                                .description("计算四则运算表达式，支持括号、小数与取模。")
                                .tags(List.of("math", "calculator", "arithmetic"))
                                .examples(List.of("12 + 3 * 4", "(1+2)*3", "100/4"))
                                .build(),
                        AgentSkill.builder()
                                .id("multi-turn")
                                .name("多轮补全")
                                .description("信息不足时返回 INPUT_REQUIRED，客户端携带 taskId 补充后继续。")
                                .tags(List.of("multi-turn", "input-required"))
                                .examples(List.of("帮我算一下"))
                                .build()))
                .build();
    }
}
