package com.cb.common.core.trace;

/**
 * traceId 生成器 SPI，业务方可提供自己的实现（雪花 / 序列 / 网关 ID 等）。
 */
@FunctionalInterface
public interface TraceIdGenerator {

    /**
     * 生成一个新的 traceId。
     */
    String generate();
}
