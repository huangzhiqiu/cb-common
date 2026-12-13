package com.github.mrbox.logtracing.core.generator;

import com.github.mrbox.logtracing.core.util.SkyWalkingUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

/**
 * 基于 UUID 的 TraceId 生成器（默认实现）
 * <p>
 * 生成策略：
 * <ol>
 *     <li>优先从 SkyWalking 获取 TraceId（如果使用了 SkyWalking Agent）</li>
 *     <li>如果 SkyWalking 不可用，则使用 {@link UUID#randomUUID()} 生成</li>
 * </ol>
 * <p>
 *
 * @author Zwk
 */
public class DefaultTraceIdGenerator implements TraceIdGenerator {

    private static final Logger logger = LoggerFactory.getLogger(DefaultTraceIdGenerator.class);

    @Override
    public String generate() {
        // 优先从 SkyWalking 获取
        return SkyWalkingUtils.getTraceId()
                .orElseGet(() -> {
                    String traceId = UUID.randomUUID().toString();
                    logger.debug("SkyWalking TraceId 不可用，使用 UUID: {}", traceId);
                    return traceId;
                });
    }

    @Override
    public int getOrder() {
        return Integer.MAX_VALUE; // 最低优先级
    }
}
