package com.cb.openapi.demo.common;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * 统一成功响应包装：{@code {code, message, data, traceId}}。
 *
 * <p>错误响应不使用本类，而使用 {@link ApiError}，以便承载字段级校验明细。</p>
 *
 * @param code    业务码，0 表示成功
 * @param message 提示信息
 * @param data    业务数据
 * @param traceId 链路标识（Demo 用随机串模拟；接入 cb-common 后由 traceId 组件提供）
 */
@Schema(description = "统一响应包装")
public record R<T>(

        @Schema(description = "业务码，0 表示成功", example = "0")
        int code,

        @Schema(description = "提示信息", example = "success")
        String message,

        @Schema(description = "业务数据")
        T data,

        @Schema(description = "链路追踪 ID", example = "a1b2c3d4")
        String traceId
) {

    public static <T> R<T> ok(T data) {
        return new R<>(0, "success", data, shortTraceId());
    }

    public static <T> R<T> ok() {
        return ok(null);
    }

    private static String shortTraceId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }
}
