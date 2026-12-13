package com.cb.consumer.controller;

import com.cb.consumer.service.DemoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 消费者业务 Controller：不写任何 trace/日志代码，
 * 完全由 cb-common-starter 的 Filter 与 Controller/Service 切面增强。
 */
@RestController
@RequestMapping("/consumer")
public class DemoController {

    private final DemoService demoService;

    public DemoController(DemoService demoService) {
        this.demoService = demoService;
    }

    @GetMapping("/hello")
    public Map<String, Object> hello(@RequestParam(defaultValue = "consumer") String name) {
        return Map.of("code", 0, "message", demoService.hello(name));
    }

    @PostMapping("/echo")
    public Map<String, Object> echo(@RequestBody(required = false) Map<String, Object> body) {
        String message = body == null ? "" : String.valueOf(body.getOrDefault("message", ""));
        return Map.of("code", 0, "data", demoService.echo(message));
    }
}
