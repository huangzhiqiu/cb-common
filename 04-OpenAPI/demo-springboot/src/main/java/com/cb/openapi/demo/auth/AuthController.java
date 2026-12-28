package com.cb.openapi.demo.auth;

import com.cb.openapi.demo.auth.dto.LoginRequest;
import com.cb.openapi.demo.auth.dto.TokenResponse;
import com.cb.openapi.demo.common.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "认证", description = "获取访问令牌（演示实现）")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Operation(summary = "获取模拟访问令牌",
            description = "演示用接口：校验非空后返回固定形态 token。本 Controller 不标注 "
                    + "@SecurityRequirement，因此文档中为公开接口。")
    @PostMapping("/token")
    public R<TokenResponse> issueToken(@Valid @RequestBody LoginRequest request) {
        // 真实项目应校验账号密码并签发 JWT；此处仅用于 Swagger UI 的 Authorize 演示
        String token = "demo-token-" + UUID.randomUUID().toString().replace("-", "");
        return R.ok(new TokenResponse(token, "Bearer", 7200L));
    }
}
