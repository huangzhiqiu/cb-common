package com.cb.openapi.demo;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 图书接口行为测试：覆盖 CRUD、参数校验、404、409 与统一错误结构。
 * 使用内存存储，每个用例使用唯一书名避免相互干扰。
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void pageShouldReturnSeededBooks() throws Exception {
        mockMvc.perform(get("/api/v1/books").param("page", "1").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.total").isNumber())
                .andExpect(jsonPath("$.data.page").value(1));
    }

    @Test
    void pageWithInvalidPageNumberShouldReturn400() throws Exception {
        mockMvc.perform(get("/api/v1/books").param("page", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void createWithInvalidBodyShouldReturnFieldErrors() throws Exception {
        String body = """
                {"title": "", "author": "", "price": -1}
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.details[?(@.field=='title')]").exists())
                .andExpect(jsonPath("$.details[?(@.field=='price')]").exists());
    }

    @Test
    void createDuplicatedTitleShouldReturn409() throws Exception {
        String body = """
                {"title": "深入理解 Java 虚拟机", "author": "周志明", "price": 89.00}
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("BOOK_TITLE_DUPLICATED"));
    }

    @Test
    void fullCrudLifecycleShouldWork() throws Exception {
        String title = "生命周期测试图书-" + System.nanoTime();

        // 1. 创建 -> 201
        String createBody = """
                {"title": "%s", "author": "测试作者", "price": 59.90, "status": "ON_SHELF"}
                """.formatted(title);

        MvcResult created = mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.title").value(title))
                .andReturn();

        Long id = ((Number) JsonPath.read(
                created.getResponse().getContentAsString(), "$.data.id")).longValue();

        // 2. 查询详情
        mockMvc.perform(get("/api/v1/books/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value(title));

        // 3. 更新
        String updateBody = """
                {"title": "%s-修订版", "author": "测试作者2", "price": 69.00, "status": "OFF_SHELF"}
                """.formatted(title);

        mockMvc.perform(put("/api/v1/books/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value(title + "-修订版"))
                .andExpect(jsonPath("$.data.status").value("OFF_SHELF"));

        // 4. 删除 -> 204
        mockMvc.perform(delete("/api/v1/books/{id}", id))
                .andExpect(status().isNoContent());

        // 5. 再查 -> 404 统一错误体
        mockMvc.perform(get("/api/v1/books/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("BOOK_NOT_FOUND"))
                .andExpect(jsonPath("$.path").value("/api/v1/books/" + id));
    }

    @Test
    void getNonExistentBookShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/v1/books/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("BOOK_NOT_FOUND"))
                .andExpect(jsonPath("$.details").isArray());
    }
}
