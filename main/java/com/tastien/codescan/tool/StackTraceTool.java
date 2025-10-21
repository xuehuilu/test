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

    /**
     * Identifies this tool as "stack_trace".
     *
     * @return the tool name "stack_trace"
     */
    @Override
    public String getName() {
        return "stack_trace";
    }

    /**
     * Describes the tool's purpose: locate caller and callee relationships in source code.
     *
     * @return a brief human-readable description of the tool
     */
    @Override
    public String getDescription() {
        return "查找代码运行期堆栈，向上和向下寻找调用关系";
    }

    /**
     * Execute the stack trace analysis using the supplied parameters.
     *
     * Performs upward (callers) and/or downward (callees) searches according to the flags
     * in the provided parameters and returns a structured result with discovered call sites.
     *
     * @param parameters the parameters controlling the analysis; expected to be an instance of {@code StackTraceParameters}
     *                   containing projectPath, className, methodName, boolean flags for findCallers/findCallees, and maxDepth.
     * @return a {@code ToolResult} that on success contains a Map with optional keys:
     *         "callers" — a List of caller records and
     *         "callees" — a List of callee records; the returned ToolResult also includes the execution time.
     *         On failure returns a ToolResult with an error message (e.g., parameter type mismatch or execution error).
     */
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

    /**
     * JSON Schema describing the parameters accepted by the stack_trace tool.
     *
     * @return A JSON Schema string defining required parameters `projectPath`, `className`, and `methodName`,
     *         and optional parameters `findCallers`, `findCallees`, and `maxDepth`.
     */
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
     * Finds callers of the specified method within a Java project, searching up to the given depth.
     *
     * Returns a list of caller records discovered by traversing project source files. Each record is a
     * Map with the following keys: "filePath" (String), "className" (String), "methodName" (String),
     * "lineNumber" (Integer), and "depth" (Integer).
     *
     * @param projectPath  root path of the Java project to search
     * @param targetClass  name of the class that declares the target method
     * @param targetMethod name of the target method to find callers for
     * @param maxDepth     maximum search depth (0 finds only direct callers)
     * @return             list of caller records as described above
     * @throws IOException if an I/O error occurs while reading project files
     */
    private List<Map<String, Object>> findCallers(String projectPath, String targetClass, 
                                                  String targetMethod, int maxDepth) throws IOException {
        List<Map<String, Object>> callers = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        
        findCallersRecursive(projectPath, targetClass, targetMethod, maxDepth, 0, callers, visited);
        
        return callers;
    }

    /**
         * Recursively searches for caller methods of a specified target method within a project and appends found caller records to the provided results list up to a depth limit.
         *
         * The method performs a depth-limited, visited-guarded traversal: it scans Java source files under projectPath, parses each file, uses an AST visitor to locate call sites that invoke targetMethod on targetClass, and for each discovered caller appends a map containing keys "filePath", "className", "methodName", "lineNumber", and "depth". For each discovered caller the method recurses with that caller as the new target, increasing currentDepth until maxDepth is reached or nodes are revisited.
         *
         * @param projectPath the root directory of the Java project to scan
         * @param targetClass the name of the class (as declared in source) whose method is being searched for callers
         * @param targetMethod the name of the method being searched for callers
         * @param maxDepth the maximum recursion depth (search halts when currentDepth >= maxDepth)
         * @param currentDepth the current recursion depth (root call typically 0)
         * @param callers a mutable list that will be appended with caller result maps; each map contains "filePath", "className", "methodName", "lineNumber", and "depth"
         * @param visited a set used to record visited targetClass/targetMethod/depth combinations to avoid cycles and repeated work
         * @throws IOException if scanning the project files (e.g., listing Java files) fails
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
         * Collects downstream callees of a target method across a Java project up to a specified depth.
         *
         * @param projectPath the root directory of the Java project to search
         * @param targetClass the fully or partially qualified name of the class that declares the target method
         * @param targetMethod the name of the target method to start the downward search from
         * @param maxDepth the maximum recursion depth to traverse when discovering nested callees (0 means only the initial method)
         * @return a list of maps describing each discovered callee; each map contains keys such as `filePath`, `className`, `methodName`, `lineNumber`, and `depth`
         * @throws IOException if an I/O error occurs while reading project files
         */
    private List<Map<String, Object>> findCallees(String projectPath, String targetClass, 
                                                  String targetMethod, int maxDepth) throws IOException {
        List<Map<String, Object>> callees = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        
        findCalleesRecursive(projectPath, targetClass, targetMethod, maxDepth, 0, callees, visited);
        
        return callees;
    }

    /**
     * Recursively discovers downstream method calls (callees) starting from a given target method.
     *
     * <p>Searches the project for calls made by the target method and appends each discovered callee
     * to the provided {@code callees} list. The method respects {@code maxDepth} and records visited
     * nodes to avoid cycles.</p>
     *
     * @param projectPath   root path of the Java project to search
     * @param targetClass   fully qualified or simple name of the class that contains the current target method
     * @param targetMethod  name of the method to analyze for outgoing calls
     * @param maxDepth      maximum recursion depth (exclusive)
     * @param currentDepth  current recursion depth (zero-based)
     * @param callees       mutable list that will be populated with maps containing callee information;
     *                      each map contains keys: "filePath", "className", "methodName", "lineNumber", and "depth"
     * @param visited       set used to record visited targets (format: "ClassName.methodName:depth") to prevent revisiting
     * @throws IOException if reading a target source file fails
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
     * Collects all `.java` source files under the given project directory while excluding build output directories.
     *
     * @param projectPath the root directory of the project to search
     * @return a list of Paths to `.java` files found under {@code projectPath}, excluding any paths that contain "/target/" or "/build/"
     * @throws IOException if an I/O error occurs while walking the file tree
     */
    private List<Path> findJavaFiles(String projectPath) throws IOException {
        return Files.walk(Paths.get(projectPath))
                .filter(path -> path.toString().endsWith(".java"))
                .filter(path -> !path.toString().contains("/target/"))
                .filter(path -> !path.toString().contains("/build/"))
                .collect(Collectors.toList());
    }

    /**
     * Locate the Java source file that declares the specified class or interface within the project.
     *
     * @param projectPath the root path of the project to search
     * @param className the simple name of the class or interface to find
     * @return the Path to the Java file containing the class or interface declaration, or {@code null} if not found
     * @throws IOException if an I/O error occurs while enumerating or reading files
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
        
        /**
         * Create a CallerInfo describing a call site: the containing class, method, and source line.
         *
         * @param className  the fully or partially qualified name of the class containing the caller
         * @param methodName the name of the method containing the caller
         * @param lineNumber the line number in the source file where the call occurs
         */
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
        
        /**
         * Creates a CalleeInfo holding the callee's declaring class, method name, and source line number.
         *
         * @param targetClass the name of the callee's class
         * @param methodName  the name of the callee method
         * @param lineNumber  the line number in the source file where the call occurs
         */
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

        /**
         * Constructs a CallerVisitor configured to locate call sites of a specific method.
         *
         * @param targetClass  the class or interface name whose method calls should be matched
         * @param targetMethod the method name to search for within parsed source files
         */
        CallerVisitor(String targetClass, String targetMethod) {
            this.targetClass = targetClass;
            this.targetMethod = targetMethod;
        }

        /**
         * Tracks the current class or interface name for subsequent visits and then continues traversal.
         *
         * @param n   the ClassOrInterfaceDeclaration node being visited
         * @param arg the visitor argument (unused)
         */
        @Override
        public void visit(ClassOrInterfaceDeclaration n, Void arg) {
            currentClass = n.getNameAsString();
            super.visit(n, arg);
        }

        /**
         * Updates the current method context to the visited method's name and continues AST traversal.
         *
         * @param n   the MethodDeclaration node being visited
         * @param arg the visitor argument passed through the traversal
         */
        @Override
        public void visit(MethodDeclaration n, Void arg) {
            currentMethod = n.getNameAsString();
            super.visit(n, arg);
        }

        /**
         * Records a caller occurrence when visiting a method call that matches the configured target method.
         *
         * If the visited MethodCallExpr's name equals the target method name, a CallerInfo entry is added
         * containing the current class, current method, and the call site's line number (or 0 if unavailable).
         *
         * @param n   the method call expression being visited
         * @param arg unused visitor argument (may be null)
         */
        @Override
        public void visit(MethodCallExpr n, Void arg) {
            if (targetMethod.equals(n.getNameAsString())) {
                // 简化的类名匹配逻辑
                callers.add(new CallerInfo(currentClass, currentMethod, 
                          n.getBegin().map(pos -> pos.line).orElse(0)));
            }
            super.visit(n, arg);
        }

        /**
         * Get the collected caller information discovered during AST traversal.
         *
         * @return the list of CallerInfo objects collected; empty if no callers were found
         */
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

        /**
         * Creates a visitor configured to collect method call sites that occur inside the specified target method.
         *
         * @param targetMethod the name of the method whose body will be inspected for callees
         */
        CalleeVisitor(String targetMethod) {
            this.targetMethod = targetMethod;
        }

        /**
         * Tracks whether traversal is currently inside the configured target method and restores prior state after visiting its subtree.
         *
         * <p>If the visited method matches the target method name, this temporarily sets the {@code inTargetMethod}
         * flag for the duration of visiting that method's AST, then restores the previous flag value.</p>
         *
         * @param n   the MethodDeclaration node being visited
         * @param arg an optional visitor argument (unused)
         */
        @Override
        public void visit(MethodDeclaration n, Void arg) {
            boolean wasInTargetMethod = inTargetMethod;
            if (targetMethod.equals(n.getNameAsString())) {
                inTargetMethod = true;
            }
            super.visit(n, arg);
            inTargetMethod = wasInTargetMethod;
        }

        /**
         * Records a callee when visiting a method call inside the target method.
         *
         * <p>If traversal is currently inside the target method, adds a {@code CalleeInfo}
         * containing an empty target class, the called method's name, and the call site line
         * number. Continues regular traversal after recording.
         *
         * @param n   the method call expression node being visited
         * @param arg visitor argument (unused)
         */
        @Override
        public void visit(MethodCallExpr n, Void arg) {
            if (inTargetMethod) {
                callees.add(new CalleeInfo("", n.getNameAsString(), 
                          n.getBegin().map(pos -> pos.line).orElse(0)));
            }
            super.visit(n, arg);
        }

        /**
         * Retrieves the list of callee occurrences discovered by the CalleeVisitor.
         *
         * @return the list of {@code CalleeInfo} objects representing callees found in the analyzed method
         */
        List<CalleeInfo> getCallees() {
            return callees;
        }
    }
}