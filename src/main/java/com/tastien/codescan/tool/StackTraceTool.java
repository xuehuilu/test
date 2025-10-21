package com.tastien.codescan.tool;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 堆栈追踪工具
 * 用于查找代码运行期堆栈，向上和向下寻找调用关系
 */
@Component
public class StackTraceTool implements AgentTool {
    
    private static final Logger logger = LoggerFactory.getLogger(StackTraceTool.class);
    private final JavaParser javaParser = new JavaParser();

    @Override
    public String getName() {
        return "stack_trace";
    }

    @Override
    public String getDescription() {
        return "查找代码运行期堆栈，向上和向下寻找调用关系";
    }

    @Override
    public ToolResult execute(ToolParameters parameters) {
        if (!(parameters instanceof StackTraceParameters)) {
            return ToolResult.failure("参数类型错误，期望StackTraceParameters");
        }
        
        StackTraceParameters params = (StackTraceParameters) parameters;
        long startTime = System.currentTimeMillis();
        
        try {
            Map<String, Object> result = new HashMap<>();
            
            // 查找调用者（向上查找）
            if (params.isFindCallers()) {
                List<Map<String, Object>> callers = findCallers(
                    params.getProjectPath(), 
                    params.getClassName(), 
                    params.getMethodName(),
                    params.getMaxDepth()
                );
                result.put("callers", callers);
            }
            
            // 查找被调用者（向下查找）
            if (params.isFindCallees()) {
                List<Map<String, Object>> callees = findCallees(
                    params.getProjectPath(),
                    params.getClassName(),
                    params.getMethodName(),
                    params.getMaxDepth()
                );
                result.put("callees", callees);
            }
            
            ToolResult toolResult = ToolResult.success(result);
            toolResult.setExecutionTime(System.currentTimeMillis() - startTime);
            return toolResult;
            
        } catch (Exception e) {
            logger.error("执行堆栈追踪工具失败", e);
            return ToolResult.failure("执行失败: " + e.getMessage());
        }
    }

    @Override
    public String getParametersSchema() {
        return """
            {
              "type": "object",
              "properties": {
                "type": {"type": "string", "const": "stack_trace"},
                "projectPath": {"type": "string", "description": "项目根路径"},
                "className": {"type": "string", "description": "目标类名"},
                "methodName": {"type": "string", "description": "目标方法名"},
                "findCallers": {"type": "boolean", "description": "是否查找调用者", "default": true},
                "findCallees": {"type": "boolean", "description": "是否查找被调用者", "default": true},
                "maxDepth": {"type": "integer", "description": "最大搜索深度", "default": 3}
              },
              "required": ["projectPath", "className", "methodName"]
            }
            """;
    }

    /**
     * 查找调用者（向上查找）
     */
    private List<Map<String, Object>> findCallers(String projectPath, String targetClass, 
                                                  String targetMethod, int maxDepth) throws IOException {
        List<Map<String, Object>> callers = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        
        findCallersRecursive(projectPath, targetClass, targetMethod, maxDepth, 0, callers, visited);
        
        return callers;
    }

    /**
     * 递归查找调用者
     */
    private void findCallersRecursive(String projectPath, String targetClass, String targetMethod,
                                     int maxDepth, int currentDepth, List<Map<String, Object>> callers,
                                     Set<String> visited) throws IOException {
        if (currentDepth >= maxDepth) {
            return;
        }

        String searchKey = targetClass + "." + targetMethod + ":" + currentDepth;
        if (visited.contains(searchKey)) {
            return;
        }
        visited.add(searchKey);

        List<Path> javaFiles = findJavaFiles(projectPath);
        
        for (Path javaFile : javaFiles) {
            try {
                String content = Files.readString(javaFile);
                ParseResult<CompilationUnit> parseResult = javaParser.parse(content);
                
                if (parseResult.isSuccessful() && parseResult.getResult().isPresent()) {
                    CompilationUnit cu = parseResult.getResult().get();
                    
                    CallerVisitor visitor = new CallerVisitor(targetClass, targetMethod);
                    visitor.visit(cu, null);
                    
                    for (CallerInfo caller : visitor.getCallers()) {
                        Map<String, Object> callerInfo = new HashMap<>();
                        callerInfo.put("filePath", javaFile.toString());
                        callerInfo.put("className", caller.className);
                        callerInfo.put("methodName", caller.methodName);
                        callerInfo.put("lineNumber", caller.lineNumber);
                        callerInfo.put("depth", currentDepth + 1);
                        callers.add(callerInfo);
                        
                        // 递归查找
                        findCallersRecursive(projectPath, caller.className, caller.methodName, 
                                           maxDepth, currentDepth + 1, callers, visited);
                    }
                }
            } catch (Exception e) {
                logger.warn("解析文件失败: {}", javaFile, e);
            }
        }
    }

    /**
     * 查找被调用者（向下查找）
     */
    private List<Map<String, Object>> findCallees(String projectPath, String targetClass, 
                                                  String targetMethod, int maxDepth) throws IOException {
        List<Map<String, Object>> callees = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        
        findCalleesRecursive(projectPath, targetClass, targetMethod, maxDepth, 0, callees, visited);
        
        return callees;
    }

    /**
     * 递归查找被调用者
     */
    private void findCalleesRecursive(String projectPath, String targetClass, String targetMethod,
                                     int maxDepth, int currentDepth, List<Map<String, Object>> callees,
                                     Set<String> visited) throws IOException {
        if (currentDepth >= maxDepth) {
            return;
        }

        String searchKey = targetClass + "." + targetMethod + ":" + currentDepth;
        if (visited.contains(searchKey)) {
            return;
        }
        visited.add(searchKey);

        // 找到目标方法所在的文件
        Path targetFile = findClassFile(projectPath, targetClass);
        if (targetFile == null) {
            return;
        }

        try {
            String content = Files.readString(targetFile);
            ParseResult<CompilationUnit> parseResult = javaParser.parse(content);
            
            if (parseResult.isSuccessful() && parseResult.getResult().isPresent()) {
                CompilationUnit cu = parseResult.getResult().get();
                
                CalleeVisitor visitor = new CalleeVisitor(targetMethod);
                visitor.visit(cu, null);
                
                for (CalleeInfo callee : visitor.getCallees()) {
                    Map<String, Object> calleeInfo = new HashMap<>();
                    calleeInfo.put("filePath", targetFile.toString());
                    calleeInfo.put("className", targetClass);
                    calleeInfo.put("methodName", callee.methodName);
                    calleeInfo.put("lineNumber", callee.lineNumber);
                    calleeInfo.put("depth", currentDepth + 1);
                    callees.add(calleeInfo);
                    
                    // 递归查找
                    findCalleesRecursive(projectPath, callee.targetClass, callee.methodName, 
                                       maxDepth, currentDepth + 1, callees, visited);
                }
            }
        } catch (Exception e) {
            logger.warn("解析文件失败: {}", targetFile, e);
        }
    }

    /**
     * 查找所有Java文件
     */
    private List<Path> findJavaFiles(String projectPath) throws IOException {
        return Files.walk(Paths.get(projectPath))
                .filter(path -> path.toString().endsWith(".java"))
                .filter(path -> !path.toString().contains("/target/"))
                .filter(path -> !path.toString().contains("/build/"))
                .collect(Collectors.toList());
    }

    /**
     * 查找类文件
     */
    private Path findClassFile(String projectPath, String className) throws IOException {
        List<Path> javaFiles = findJavaFiles(projectPath);
        
        for (Path javaFile : javaFiles) {
            try {
                String content = Files.readString(javaFile);
                if (content.contains("class " + className) || content.contains("interface " + className)) {
                    return javaFile;
                }
            } catch (Exception e) {
                logger.warn("读取文件失败: {}", javaFile, e);
            }
        }
        
        return null;
    }

    /**
     * 调用者信息
     */
    private static class CallerInfo {
        String className;
        String methodName;
        int lineNumber;
        
        CallerInfo(String className, String methodName, int lineNumber) {
            this.className = className;
            this.methodName = methodName;
            this.lineNumber = lineNumber;
        }
    }

    /**
     * 被调用者信息
     */
    private static class CalleeInfo {
        String targetClass;
        String methodName;
        int lineNumber;
        
        CalleeInfo(String targetClass, String methodName, int lineNumber) {
            this.targetClass = targetClass;
            this.methodName = methodName;
            this.lineNumber = lineNumber;
        }
    }

    /**
     * 调用者访问器
     */
    private static class CallerVisitor extends VoidVisitorAdapter<Void> {
        private final String targetClass;
        private final String targetMethod;
        private final List<CallerInfo> callers = new ArrayList<>();
        private String currentClass;
        private String currentMethod;

        CallerVisitor(String targetClass, String targetMethod) {
            this.targetClass = targetClass;
            this.targetMethod = targetMethod;
        }

        @Override
        public void visit(ClassOrInterfaceDeclaration n, Void arg) {
            currentClass = n.getNameAsString();
            super.visit(n, arg);
        }

        @Override
        public void visit(MethodDeclaration n, Void arg) {
            currentMethod = n.getNameAsString();
            super.visit(n, arg);
        }

        @Override
        public void visit(MethodCallExpr n, Void arg) {
            if (targetMethod.equals(n.getNameAsString())) {
                // 简化的类名匹配逻辑
                callers.add(new CallerInfo(currentClass, currentMethod, 
                          n.getBegin().map(pos -> pos.line).orElse(0)));
            }
            super.visit(n, arg);
        }

        List<CallerInfo> getCallers() {
            return callers;
        }
    }

    /**
     * 被调用者访问器
     */
    private static class CalleeVisitor extends VoidVisitorAdapter<Void> {
        private final String targetMethod;
        private final List<CalleeInfo> callees = new ArrayList<>();
        private boolean inTargetMethod = false;

        CalleeVisitor(String targetMethod) {
            this.targetMethod = targetMethod;
        }

        @Override
        public void visit(MethodDeclaration n, Void arg) {
            boolean wasInTargetMethod = inTargetMethod;
            if (targetMethod.equals(n.getNameAsString())) {
                inTargetMethod = true;
            }
            super.visit(n, arg);
            inTargetMethod = wasInTargetMethod;
        }

        @Override
        public void visit(MethodCallExpr n, Void arg) {
            if (inTargetMethod) {
                callees.add(new CalleeInfo("", n.getNameAsString(), 
                          n.getBegin().map(pos -> pos.line).orElse(0)));
            }
            super.visit(n, arg);
        }

        List<CalleeInfo> getCallees() {
            return callees;
        }
    }
}