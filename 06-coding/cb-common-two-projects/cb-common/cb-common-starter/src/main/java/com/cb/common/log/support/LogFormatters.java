package com.cb.common.log.support;

import java.util.Arrays;

/**
 * 日志参数格式化：统一截断，避免大对象 / 超长字符串刷爆日志。
 */
public final class LogFormatters {

    private LogFormatters() {
    }

    public static String args(Object[] args, int max) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        return truncate(Arrays.toString(args), max);
    }

    public static String result(Object result, int max) {
        if (result == null) {
            return "null";
        }
        return truncate(String.valueOf(result), max);
    }

    public static String truncate(String value, int max) {
        if (value == null) {
            return "null";
        }
        if (value.length() <= max) {
            return value;
        }
        return value.substring(0, max) + "...(truncated,total=" + value.length() + ")";
    }
}
