package com.cb.openapi.demo.book.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "图书上架状态")
public enum BookStatus {

    @Schema(description = "在售")
    ON_SHELF,

    @Schema(description = "下架")
    OFF_SHELF
}
