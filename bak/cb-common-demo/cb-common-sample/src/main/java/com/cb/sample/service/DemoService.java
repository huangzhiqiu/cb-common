package com.cb.sample.service;

import org.springframework.stereotype.Service;

/**
 * 演示 Service：被 Controller 调用，验证 Service 切面复用同一 traceId。
 */
@Service
public class DemoService {

    public String hello(String name) {
        sleep(50);
        return "Hello, " + name + "! 请查看响应头 X-Trace-Id 与控制台 MDC 日志。";
    }

    public String echo(String message) {
        sleep(30);
        return "echo:" + message;
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
