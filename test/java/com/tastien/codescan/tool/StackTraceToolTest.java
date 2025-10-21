package com.tastien.codescan.tool;

import com.tastien.codescan.tool.StackTraceParameters;
import com.tastien.codescan.tool.StackTraceTool;
import com.tastien.codescan.tool.ToolResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 堆栈追踪工具测试
 */
class StackTraceToolTest {

    private StackTraceTool stackTraceTool;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        stackTraceTool = new StackTraceTool();
    }

    @Test
    void testGetName() {
        assertEquals("stack_trace", stackTraceTool.getName());
    }

    @Test
    void testGetDescription() {
        assertNotNull(stackTraceTool.getDescription());
        assertTrue(stackTraceTool.getDescription().contains("堆栈"));
    }

    @Test
    void testGetParametersSchema() {
        String schema = stackTraceTool.getParametersSchema();
        assertNotNull(schema);
        assertTrue(schema.contains("projectPath"));
        assertTrue(schema.contains("className"));
        assertTrue(schema.contains("methodName"));
    }

    @Test
    void testExecuteWithValidParameters() throws IOException {
        // 创建测试Java文件
        Path javaFile = tempDir.resolve("TestClass.java");
        String javaCode = """
            package com.test;
            
            public class TestClass {
                public void testMethod() {
                    System.out.println("Hello World");
                }
                
                public void callerMethod() {
                    testMethod();
                }
            }
            """;
        Files.writeString(javaFile, javaCode);

        // 创建参数
        StackTraceParameters parameters = new StackTraceParameters();
        parameters.setProjectPath(tempDir.toString());
        parameters.setClassName("TestClass");
        parameters.setMethodName("testMethod");
        parameters.setFindCallers(true);
        parameters.setFindCallees(false);
        parameters.setMaxDepth(2);

        // 执行测试
        ToolResult result = stackTraceTool.execute(parameters);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
    }

    @Test
    void testExecuteWithInvalidParameters() {
        // 使用错误的参数类型
        ToolParameters invalidParams = new ToolParameters() {};

        ToolResult result = stackTraceTool.execute(invalidParams);

        assertNotNull(result);
        assertFalse(result.isSuccess());
        assertTrue(result.getErrorMessage().contains("参数类型错误"));
    }

    @Test
    void testExecuteWithNonexistentProject() {
        StackTraceParameters parameters = new StackTraceParameters();
        parameters.setProjectPath("/nonexistent/path");
        parameters.setClassName("TestClass");
        parameters.setMethodName("testMethod");

        ToolResult result = stackTraceTool.execute(parameters);

        // 应该返回成功但没有结果
        assertNotNull(result);
        assertTrue(result.isSuccess());
    }
}