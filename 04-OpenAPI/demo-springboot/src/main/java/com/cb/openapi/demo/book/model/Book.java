package com.cb.openapi.demo.book.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 图书响应模型（出参）。
 */
@Schema(description = "图书")
public record Book(

        @Schema(description = "图书 ID", example = "1")
        Long id,

        @Schema(description = "书名", example = "深入理解 Java 虚拟机")
        String title,

        @Schema(description = "作者", example = "周志明")
        String author,

        @Schema(description = "价格（元）", example = "89.00")
        BigDecimal price,

        @Schema(description = "上架状态")
        BookStatus status,

        @Schema(description = "创建时间（ISO-8601）", example = "2026-12-28T13:00:00")
        LocalDateTime createdAt
) {
}
