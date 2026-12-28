package com.cb.openapi.demo.common;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * 统一分页结果。
 *
 * @param records 当前页数据
 * @param total   总条数
 * @param page    当前页码（从 1 开始）
 * @param size    每页条数
 */
@Schema(description = "分页结果")
public record PageResult<T>(

        @Schema(description = "当前页数据")
        List<T> records,

        @Schema(description = "总条数", example = "135")
        long total,

        @Schema(description = "当前页码，从 1 开始", example = "1")
        int page,

        @Schema(description = "每页条数", example = "20")
        int size
) {

    public static <T> PageResult<T> of(List<T> records, long total, int page, int size) {
        return new PageResult<>(records, total, page, size);
    }
}
