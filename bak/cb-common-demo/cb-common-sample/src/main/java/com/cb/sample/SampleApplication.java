package com.cb.sample;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * cb-common-starter 演示应用启动类。
 *
 * <p>启动后访问：</p>
 * <ul>
 *   <li>GET  http://localhost:8080/demo/hello?name=Benson （观察响应头 X-Trace-Id 与日志）</li>
 *   <li>POST http://localhost:8080/demo/echo （JSON 回显，观察 Controller/Service 切面）</li>
 *   <li>WS   ws://localhost:8080/ws/demo （消息级 traceId，可用 wscat / 浏览器控制台）</li>
 * </ul>
 */
@SpringBootApplication
public class SampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(SampleApplication.class, args);
    }
}
