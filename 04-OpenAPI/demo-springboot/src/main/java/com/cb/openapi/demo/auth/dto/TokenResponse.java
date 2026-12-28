package com.cb.openapi.demo.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "令牌响应")
public record TokenResponse(

        @Schema(description = "访问令牌", example = "demo-token-abc123")
        String token,

        @Schema(description = "令牌类型", example = "Bearer")
        String tokenType,

        @Schema(description = "过期时间（秒）", example = "7200")
        long expiresIn
) {
}
