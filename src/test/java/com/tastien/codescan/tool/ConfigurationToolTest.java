package com.tastien.codescan.tool;

import com.tastien.codescan.tool.ConfigurationParameters;
import com.tastien.codescan.tool.ConfigurationTool;
import com.tastien.codescan.tool.ToolResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 配置工具测试
 */
class ConfigurationToolTest {

    private ConfigurationTool configurationTool;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        configurationTool = new ConfigurationTool();
    }

    @Test
    void testGetName() {
        assertEquals("configuration", configurationTool.getName());
    }

    @Test
    void testGetDescription() {
        assertNotNull(configurationTool.getDescription());
        assertTrue(configurationTool.getDescription().contains("配置"));
    }

    @Test
    void testExecuteWithYamlConfig() throws IOException {
        // 创建测试配置文件
        Path configDir = tempDir.resolve("src/main/resources");
        Files.createDirectories(configDir);
        
        Path yamlFile = configDir.resolve("application.yml");
        String yamlContent = """
            spring:
              datasource:
                url: jdbc:mysql://localhost:3306/testdb
                username: root
                password: password
              redis:
                host: localhost
                port: 6379
            """;
        Files.writeString(yamlFile, yamlContent);

        // 创建参数
        ConfigurationParameters parameters = new ConfigurationParameters();
        parameters.setProjectPath(tempDir.toString());
        parameters.setAnalyzeDatabase(true);
        parameters.setAnalyzeCache(true);

        // 执行测试
        ToolResult result = configurationTool.execute(parameters);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
        
        Map<String, Object> data = result.getData();
        assertTrue(data.containsKey("configFiles"));
        assertTrue(data.containsKey("configurations"));
        assertTrue(data.containsKey("databaseConfig"));
        assertTrue(data.containsKey("cacheConfig"));
    }

    @Test
    void testExecuteWithPropertiesConfig() throws IOException {
        // 创建测试配置文件
        Path configDir = tempDir.resolve("src/main/resources");
        Files.createDirectories(configDir);
        
        Path propertiesFile = configDir.resolve("application.properties");
        String propertiesContent = """
            spring.datasource.url=jdbc:mysql://localhost:3306/testdb
            spring.datasource.username=root
            spring.datasource.password=password
            spring.redis.host=localhost
            spring.redis.port=6379
            """;
        Files.writeString(propertiesFile, propertiesContent);

        // 创建参数
        ConfigurationParameters parameters = new ConfigurationParameters();
        parameters.setProjectPath(tempDir.toString());
        parameters.setConfigKeys(List.of("spring.datasource.url", "spring.redis.host"));

        // 执行测试
        ToolResult result = configurationTool.execute(parameters);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
    }

    @Test
    void testExecuteWithInvalidParameters() {
        // 使用错误的参数类型
        ToolParameters invalidParams = new ToolParameters() {};

        ToolResult result = configurationTool.execute(invalidParams);

        assertNotNull(result);
        assertFalse(result.isSuccess());
        assertTrue(result.getErrorMessage().contains("参数类型错误"));
    }

    @Test
    void testExecuteWithNonexistentProject() {
        ConfigurationParameters parameters = new ConfigurationParameters();
        parameters.setProjectPath("/nonexistent/path");

        ToolResult result = configurationTool.execute(parameters);

        // 应该返回成功但没有配置文件
        assertNotNull(result);
        assertTrue(result.isSuccess());
        
        Map<String, Object> data = result.getData();
        List<String> configFiles = (List<String>) data.get("configFiles");
        assertTrue(configFiles.isEmpty());
    }
}