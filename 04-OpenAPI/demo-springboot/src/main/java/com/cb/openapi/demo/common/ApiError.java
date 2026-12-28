package com.cb.openapi.demo.common;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 统一错误响应体。
 *
 * <p>结构稳定、错误码 {@code code} 可被客户端程序化处理；{@code details} 承载字段级明细。
 * 标准化方向可参考 RFC 9457（application/problem+json），见最佳实践文档。</p>
 */
@Schema(description = "统一错误响应")
public record ApiError(

        @Schema(description = "HTTP 状态码", example = "400")
        int status,

        @Schema(description = "稳定的机器可读错误码", example = "VALIDATION_FAILED")
        String code,

        @Schema(description = "面向人的错误说明", example = "参数校验失败")
        String message,

        @Schema(description = "字段级错误明细")
        List<FieldError> details,

        @Schema(description = "请求路径", example = "/api/v1/books")
        String path,

        @Schema(description = "发生时间")
        LocalDateTime timestamp
) {

    @Schema(description = "字段级错误")
    public record FieldError(

            @Schema(description = "出错字段", example = "title")
            String field,

            @Schema(description = "错误信息", example = "书名不能为空")
            String message
    ) {
    }
}
