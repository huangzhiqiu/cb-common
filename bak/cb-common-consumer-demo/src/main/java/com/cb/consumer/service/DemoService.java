package com.cb.consumer.service;

import org.springframework.stereotype.Service;

/**
 * 消费者业务 Service：被 Controller 调用，验证 Service 切面复用同一 traceId。
 */
@Service
public class DemoService {

    public String hello(String name) {
        sleep(40);
        return "Hello, " + name + "! 我是独立消费者 cb-common-consumer-demo，已从本地仓库引用 cb-common-starter。";
    }

    public String echo(String message) {
        sleep(20);
        return "consumer-echo:" + message;
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
