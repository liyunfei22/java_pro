package com.javapro;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 登录全链路集成测试:Testcontainers 拉起真实 MySQL + Redis,
 * Flyway 自动建表灌种子数据,验证 认证 → 会话 → 权限 完整链路。
 * <p>本机没有 Docker 时自动跳过(disabledWithoutDocker)。</p>
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LoginIntegrationTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("java_pro")
            .withUsername("root")
            .withPassword("root123");

    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine")
            .withCommand("redis-server", "--requirepass", "redis123")
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
        registry.add("spring.data.redis.password", () -> "redis123");
        // 集成测试关闭验证码与文件服务,聚焦认证链路
        registry.add("security.captcha.enabled", () -> "false");
        registry.add("minio.enabled", () -> "false");
    }

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    @SuppressWarnings("unchecked")
    @Test
    void fullLoginFlow() {
        String base = "http://localhost:" + port;

        // 1. 正常登录
        Map<String, Object> login = rest.postForObject(base + "/auth/login",
                body(Map.of("username", "admin", "password", "admin123")), Map.class);
        assertEquals(200, login.get("code"));
        Map<String, Object> data = (Map<String, Object>) login.get("data");
        String token = (String) data.get("accessToken");
        assertNotNull(token);

        // 2. 携带 token 获取当前用户
        Map<String, Object> me = exchange(base + "/auth/me", token);
        assertEquals(200, me.get("code"));
        Map<String, Object> user = (Map<String, Object>) me.get("data");
        assertEquals("admin", user.get("username"));
        assertTrue((Boolean) user.get("admin"), "admin 账号应为超级管理员");

        // 3. 无 token 访问被拒(401)
        var unauth = rest.getForEntity(base + "/auth/me", String.class);
        assertEquals(401, unauth.getStatusCode().value());

        // 4. 错误密码返回业务错误码
        Map<String, Object> bad = rest.postForObject(base + "/auth/login",
                body(Map.of("username", "admin", "password", "wrong")), Map.class);
        assertEquals(500100, bad.get("code"));
    }

    private HttpEntity<Map<String, String>> body(Map<String, String> payload) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(payload, headers);
    }

    private Map<String, Object> exchange(String url, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class).getBody();
    }
}
