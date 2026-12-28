package com.cb.openapi.demo.book.dto;

import com.cb.openapi.demo.book.model.BookStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "创建图书请求")
public record CreateBookRequest(

        @Schema(description = "书名", example = "深入理解 Java 虚拟机", maxLength = 128)
        @NotBlank(message = "书名不能为空")
        @Size(max = 128, message = "书名最长 128 个字符")
        String title,

        @Schema(description = "作者", example = "周志明", maxLength = 64)
        @NotBlank(message = "作者不能为空")
        @Size(max = 64, message = "作者最长 64 个字符")
        String author,

        @Schema(description = "价格（元），必须大于 0", example = "89.00")
        @NotNull(message = "价格不能为空")
        @DecimalMin(value = "0.0", inclusive = false, message = "价格必须大于 0")
        BigDecimal price,

        @Schema(description = "上架状态，默认 ON_SHELF")
        BookStatus status
) {
}
