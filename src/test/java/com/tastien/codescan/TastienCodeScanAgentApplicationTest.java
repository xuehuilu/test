package com.tastien.codescan;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 应用程序集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
class TastienCodeScanAgentApplicationTest {

    @Test
    void contextLoads() {
        // 这个测试验证Spring应用程序上下文能够成功加载
        // 如果上下文加载失败，测试会自动失败
    }
}