package com.github.mrbox.logtracing.core.util;

import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.util.StringUtils;

import java.util.Optional;

/**
 *
 * SkyWalking工具类
 *
 * @author Zwk
 */
public class SkyWalkingUtils {
    /**
     * 检查SkyWalking追踪是否处于活动状态
     *
     * @return 如果SkyWalking追踪处于活动状态则返回true，否则返回false
     */
    public static boolean isTracingActive() {
        try {
            return StringUtils.hasText(TraceContext.traceId()) && !"N/A".equals(TraceContext.traceId());
        } catch (Throwable e) {
            return false;
        }
    }

    /**
     * 获取SkyWalking的追踪ID
     *
     * @return 包含SkyWalking追踪ID的Optional对象，如果追踪未激活则为空
     */
    public static Optional<String> getTraceId() {
        if (isTracingActive()) {
            return Optional.of(TraceContext.traceId());
        }
        return Optional.empty();
    }
}
