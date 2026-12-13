package com.cb.common.core.trace;

import java.util.UUID;

/**
 * 默认 traceId 生成器：32 位无横线 UUID。
 */
public class UuidTraceIdGenerator implements TraceIdGenerator {

    @Override
    public String generate() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
