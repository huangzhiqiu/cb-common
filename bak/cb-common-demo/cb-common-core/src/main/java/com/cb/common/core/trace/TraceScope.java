package com.cb.common.core.trace;

import org.slf4j.MDC;

import java.util.HashMap;
import java.util.Map;

/**
 * MDC 精准作用域（AutoCloseable）。
 *
 * <p>写入每个 key 前记录旧值快照，{@link #close()} 时：旧值为 null 则 {@code MDC.remove(key)}，
 * 否则恢复旧值。配合 try-with-resources，异常路径也能精准回滚。</p>
 *
 * <p><b>关键约束：绝不能在请求结束时调用 {@code MDC.clear()}</b>，那会清掉宿主应用放入 MDC 的
 * 用户身份、租户等无关键，属于破坏性副作用。</p>
 */
public class TraceScope implements AutoCloseable {

    private final Map<String, String> previous = new HashMap<>();
    private final Map<String, String> current = new HashMap<>();
    private boolean closed = false;

    /**
     * 写入一个 MDC key，并记录其旧值（仅首次记录）。
     */
    public TraceScope put(String key, String value) {
        if (!previous.containsKey(key)) {
            previous.put(key, MDC.get(key));
        }
        current.put(key, value);
        MDC.put(key, value);
        return this;
    }

    /**
     * 读取本作用域写入的值。
     */
    public String get(String key) {
        return current.get(key);
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        for (Map.Entry<String, String> entry : previous.entrySet()) {
            String key = entry.getKey();
            String oldValue = entry.getValue();
            if (oldValue == null) {
                MDC.remove(key);
            } else {
                MDC.put(key, oldValue);
            }
        }
    }
}
