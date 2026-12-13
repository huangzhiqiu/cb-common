package com.github.mrbox.logtracing.core.util;

import com.github.mrbox.logtracing.core.consts.TraceConst;
import com.github.mrbox.logtracing.core.generator.TraceIdGeneratorHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.Optional;

/**
 *
 * @author Zwk
 */
public class TraceUtils {

    private static final Logger logger = LoggerFactory.getLogger(TraceUtils.class);

    /**
     * 设置MDC中的追踪ID，如果当前线程中不存在，则设置当前线程的MDC上下文
     * 否则直接返回原有的traceId
     *
     * @param traceId 期望设置的traceId
     * @return 如果原来存在，则返回原来的traceId，否则返回期望设置的traceId
     */
    public static String setMDCTraceIdIfNotExist(String traceId) {
        String originalTraceId = getMDCTraceId().orElse(null);
        if (!StringUtils.hasText(originalTraceId)) {
            setMDCTraceId(traceId);
            originalTraceId = traceId;
        }
        return originalTraceId;
    }

    /**
     * 将traceId设置到MDC中
     *
     * @param traceId 需要设置的traceId
     */
    public static void setMDCTraceId(String traceId) {
        try {
            MDC.put(TraceConst.getMdcTraceId(), traceId);
            logger.debug("MDC TraceId 已设置: {}", traceId);
        } catch (Throwable e) {
            logger.error("保存 MDC 异常: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取当前MDC中的traceId
     *
     * @return
     */
    public static Optional<String> getMDCTraceId() {
        try {
            return Optional.ofNullable(MDC.get(TraceConst.getMdcTraceId()));
        } catch (Throwable e) {
            logger.error("获取 MDC 异常: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    /**
     * 获取当前MDC上下文的副本
     *
     * @return MDC上下文Map，如果不存在或发生异常则返回 null
     */
    @Nullable
    public static Map<String, String> getMDCContextMap() {
        try {
            return MDC.getCopyOfContextMap();
        } catch (Exception e) {
            logger.error("获取 MDC context 异常", e);
            return null;
        }
    }

    /**
     * 设置MDC上下文
     *
     * @param contextMap MDC上下文Map，如果为null则忽略
     */
    public static void setMDCContextMap(@NonNull Map<String, String> contextMap) {
        try {
            MDC.setContextMap(contextMap);
        } catch (Exception e) {
            logger.error("设置 MDC context 异常", e);
        }
    }

    /**
     * 获取当前MDC中的追踪ID
     * <pre>
     * 获取顺序：
     * 1. 优先从当前线程的MDC上下文中获取
     * 2. 如果MDC中不存在，则通过 {@link TraceIdGeneratorHolder} 生成一个新的追踪ID
     *    （默认生成器会尝试从 SkyWalking 获取，如果不可用则生成 UUID）
     * </pre>
     * @return 当前上下文的追踪ID字符串
     */
    public static String getOrGenerateMDCTraceId() {
        return getMDCTraceId()
                .orElseGet(() -> {
                    String traceId = TraceIdGeneratorHolder.generate();
                    logger.debug("MDC 中无 TraceId，已生成新的: {}", traceId);
                    return traceId;
                });
    }


    /**
     * 根据预期的追踪ID删除MDC中的追踪ID
     *
     * @param expectedTraceId 预期的追踪ID，如果为null，则直接remove
     */
    public static void removeMDCTraceId(@Nullable String expectedTraceId) {
        getMDCTraceId().ifPresent(traceId -> {
            // 检查预期的追踪ID是否与当前的追踪ID匹配
            if (expectedTraceId != null && !expectedTraceId.equals(traceId)) {
                return;
            }

            try {
                MDC.remove(TraceConst.getMdcTraceId());
                logger.debug("MDC TraceId 已清理");
            } catch (Throwable e) {
                logger.error("清理 MDC 异常: {}", e.getMessage(), e);
            }

        });
    }


    /**
     * @see #removeMDCTraceId(String)
     */
    public static void removeMDCTraceId() {
        removeMDCTraceId(null);
    }

}
