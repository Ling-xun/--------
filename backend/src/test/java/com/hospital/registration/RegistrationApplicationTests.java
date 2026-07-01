package com.hospital.registration;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Spring Boot 上下文加载测试。
 * 用 H2 内存数据库启动完整应用，确保主要 Bean 和配置能正常装配。
 */
@SpringBootTest
@ActiveProfiles("test")
class RegistrationApplicationTests {

    @Test
    void contextLoads() {
        // 方法体为空即可；只要应用上下文能启动，测试就会通过。
    }
}
