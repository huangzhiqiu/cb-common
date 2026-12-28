package com.cb.openapi.demo.book.dto;

import com.cb.openapi.demo.book.model.BookStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "全量更新图书请求（PUT）")
public record UpdateBookRequest(

        @Schema(description = "书名", example = "深入理解 Java 虚拟机（第 3 版）")
        @NotBlank(message = "书名不能为空")
        @Size(max = 128)
        String title,

        @Schema(description = "作者", example = "周志明")
        @NotBlank(message = "作者不能为空")
        @Size(max = 64)
        String author,

        @Schema(description = "价格（元）", example = "99.00")
        @NotNull(message = "价格不能为空")
        @DecimalMin(value = "0.0", inclusive = false, message = "价格必须大于 0")
        BigDecimal price,

        @Schema(description = "上架状态")
        @NotNull(message = "状态不能为空")
        BookStatus status
) {
}
