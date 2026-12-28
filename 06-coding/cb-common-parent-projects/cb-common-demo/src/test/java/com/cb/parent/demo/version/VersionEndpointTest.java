package com.cb.parent.demo.version;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 接口测试：通过真实 HTTP 请求验证 GET /api/version 返回的声明版本与解析版本一致。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class VersionEndpointTest {

    @LocalServerPort
    private int port;

    @Test
    void versionEndpointShouldExposeConsistentVersions() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/version"))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode(), "GET /api/version 应返回 200，实际响应=" + response.body());

        JSONObject body = JSON.parseObject(response.body());
        assertNotNull(body, "响应体应为 JSON");
        JSONObject declared = body.getJSONObject("declared");
        JSONObject resolved = body.getJSONObject("resolved");
        assertNotNull(declared, "响应中应包含 declared");
        assertNotNull(resolved, "响应中应包含 resolved");
        assertEquals(declared.keySet(), resolved.keySet(), "declared 与 resolved 的键集合应一致");
        for (String key : declared.keySet()) {
            assertEquals(declared.getString(key), resolved.getString(key), key + " 声明版本与运行时解析版本不一致");
        }
        assertEquals(resolved.getString("spring-boot"), body.getString("springBoot"));
    }
}