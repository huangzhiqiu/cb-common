package com.example.acmedemo.web;

import com.acme.service.AcmeService;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 消费方业务 Controller。
 *
 * <p>这里直接构造注入 starter 自动装配好的 {@link AcmeService}，
 * 业务代码不写任何装配 / 条件 / 配置绑定逻辑，体现 starter 的“开箱即用”。</p>
 */
@RestController
@RequestMapping("/api/acme")
public class AcmeInfoController {

    private final AcmeService acmeService;

    public AcmeInfoController(AcmeService acmeService) {
        this.acmeService = acmeService;
    }

    /**
     * 返回当前自动装配的 AcmeService 状态与配置值，便于浏览器 / curl 直观验证 starter 已生效。
     */
    @GetMapping("/info")
    public Map<String, Object> info() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("starter", "com.example:acme-spring-boot-starter:1.0.0-SNAPSHOT");
        body.put("serviceDescribe", acmeService.describe());
        body.put("checkLocation", acmeService.isCheckLocation());
        body.put("loginTimeoutSeconds", acmeService.getLoginTimeout().getSeconds());
        body.put("message", "AcmeService 由 acme-spring-boot-starter 自动装配；业务工程未做任何 @Import / @ComponentScan");
        return body;
    }
}
