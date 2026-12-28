package com.cb.openapi.demo.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "登录请求")
public record LoginRequest(

        @Schema(description = "用户名", example = "admin")
        @NotBlank(message = "用户名不能为空")
        @Size(max = 64)
        String username,

        @Schema(description = "密码", example = "123456")
        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 64, message = "密码长度至少 6 位")
        String password
) {
}
