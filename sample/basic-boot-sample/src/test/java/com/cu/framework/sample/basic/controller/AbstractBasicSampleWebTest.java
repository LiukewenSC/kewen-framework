package com.cu.framework.sample.basic.controller;

import com.cu.framework.test.mysql.MySqlTestDatabase;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * basic-boot-sample 的 web 层测试基类，集中承载上下文配置使各子类共用同一个缓存的 Spring 上下文。
 * 数据库使用本机 MySQL 上按场景创建的独立测试库并按 {@code sql/basic-support.sql} 初始化，
 * 测试 JVM 退出时自动删除测试库。
 *
 * @author kewen
 * @since 2026-10-15
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "cu.notify.fang-tang.enabled=false",
        "cu.request.message.fang-tang=false"
})
public abstract class AbstractBasicSampleWebTest {

    private static final MySqlTestDatabase DATABASE =
            MySqlTestDatabase.create("basic_web", "sql/basic-support.sql");

    @DynamicPropertySource
    static void mysqlProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", DATABASE::jdbcUrl);
        registry.add("spring.datasource.username", DATABASE::username);
        registry.add("spring.datasource.password", DATABASE::password);
        registry.add("spring.datasource.driver-class-name", () -> "com.mysql.cj.jdbc.Driver");
    }

    /** 独立于被测的框架 ObjectMapper，避免用被测对象来验证被测对象 */
    private static final ObjectMapper RESPONSE_MAPPER = new ObjectMapper();

    @Autowired
    protected MockMvc mockMvc;

    /**
     * 发出请求，断言 HTTP 状态码后返回解析后的响应体
     * @param builder 请求构造器
     * @param expectedStatus 期望的 HTTP 状态码
     * @return 响应体 JSON
     */
    protected JsonNode performJson(MockHttpServletRequestBuilder builder, int expectedStatus) throws Exception {
        MvcResult result = this.mockMvc.perform(builder)
                .andExpect(status().is(expectedStatus))
                .andReturn();
        return RESPONSE_MAPPER.readTree(result.getResponse().getContentAsByteArray());
    }
}
