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
     * Provides the unique tool identifier for this tool.
     *
     * @return the tool name "stack_trace"
     */
    @Override
    public String getName() {
        return "stack_trace";
    }

    /**
     * Human-readable description of the tool's purpose: locating callers and callees in code at runtime.
     *
     * @return A short description string stating that the tool finds upward (callers) and downward (callees) call relationships.
     */
    @Override
    public String getDescription() {
        return "查找代码运行期堆栈，向上和向下寻找调用关系";
    }

    /**
     * Executes the stack-trace analysis using the provided parameters and returns collected results.
     *
     * <p>The method performs caller (upward) and callee (downward) searches according to the flags
     * in the parameters, measures execution time, and wraps findings in a ToolResult.</p>
     *
     * @param parameters the parameters controlling the analysis; must be a {@code StackTraceParameters}
     *                   instance, otherwise the result will indicate failure
     * @return a {@code ToolResult} containing a result map and execution time on success, or a failure
     *         result with an error message on invalid parameters or internal errors. On success the
     *         result map may contain the keys:
     *         <ul>
     *           <li>{@code "callers"} — a list of maps describing found callers (filePath, className,
     *               methodName, lineNumber, depth)</li>
     *           <li>{@code "callees"} — a list of maps describing found callees (filePath, className,
     *               methodName, lineNumber, depth)</li>
     *         </ul>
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
     * Provides the JSON schema describing the tool's expected parameters for stack trace analysis.
     *
     * The schema defines required fields: `projectPath`, `className`, and `methodName`, and
     * optional options such as `findCallers`, `findCallees`, and `maxDepth`.
     *
     * @return a JSON Schema string that documents and validates the tool parameters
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
     * Finds methods that call the specified class method within the given project up to the provided depth.
     *
     * @param projectPath  root path of the Java project to scan
     * @param targetClass  simple name of the class containing the target method
     * @param targetMethod name of the method whose callers are being searched
     * @param maxDepth     maximum recursion depth for caller traversal (0 finds only direct callers)
     * @return             a list of maps where each map contains keys: "filePath", "className", "methodName", "lineNumber", and "depth"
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
     * Recursively locate callers of a specified class method and append their info to the provided list.
     *
     * Searches the Java source tree under projectPath for invocations of targetClass.targetMethod up to
     * maxDepth (relative to the initial call), records each caller as a map with keys
     * "filePath", "className", "methodName", "lineNumber", and "depth", and recurses into discovered callers
     * while avoiding repeated visits using the visited set.
     *
     * @param projectPath  root directory containing Java source files to search
     * @param targetClass  fully or partially qualified name of the class whose callers are being sought
     * @param targetMethod name of the method whose callers are being sought
     * @param maxDepth     maximum recursion depth (exclusive); recursion stops when currentDepth >= maxDepth
     * @param currentDepth current recursion depth (0 for the initial invocation)
     * @param callers      mutable list to which caller information maps will be added
     * @param visited      set used to record visited "class.method:depth" keys to prevent cycles
     * @throws IOException if an I/O error occurs while reading source files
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
     * Collects callees of a specified method within a Java project up to the given depth.
     *
     * @param projectPath  root path of the Java project to search
     * @param targetClass  name of the class that contains the starting method
     * @param targetMethod name of the starting method whose callees will be discovered
     * @param maxDepth     maximum recursion depth (0 means only the starting method)
     * @return             a list of maps, each containing keys: `filePath`, `className`, `methodName`, `lineNumber`, and `depth` describing a discovered callee
     * @throws IOException if an IO error occurs while reading project files
     */
    private List<Map<String, Object>> findCallees(String projectPath, String targetClass, 
                                                  String targetMethod, int maxDepth) throws IOException {
        List<Map<String, Object>> callees = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        
        findCalleesRecursive(projectPath, targetClass, targetMethod, maxDepth, 0, callees, visited);
        
        return callees;
    }

    /**
     * Recursively collects callees of a target method within a project.
     *
     * This method locates the source file for the given class, parses it, finds method calls made by the specified
     * target method, appends information about each callee to the provided `callees` list, and recurses into each
     * discovered callee until `maxDepth` is reached or a callee has already been visited.
     *
     * @param projectPath   root path of the Java project to search
     * @param targetClass   name of the class that contains the target method
     * @param targetMethod  name of the method whose callees should be collected
     * @param maxDepth      maximum recursion depth (exclusive)
     * @param currentDepth  current recursion depth
     * @param callees       output list that will be populated with maps for each callee; each map contains the keys
     *                      "filePath" (String), "className" (String), "methodName" (String), "lineNumber" (Integer), and "depth" (Integer)
     * @param visited       set used to track visited "class.method:depth" keys to avoid cycles and duplicate work
     * @throws IOException  if reading the target source file fails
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
     * Collect all .java source files under the given project path while excluding build output directories.
     *
     * @param projectPath the root filesystem path of the project to search
     * @return a list of Paths for all discovered `.java` files under {@code projectPath}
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
     * Locate the Java source file that declares the given class or interface within the project.
     *
     * @param projectPath path to the project root to search for Java files
     * @param className   simple name of the class or interface to find (without package)
     * @return            the Path to the first Java file containing a declaration of the specified class or interface, or `null` if none is found
     * @throws IOException if scanning project files fails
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
         * Constructs a CallerInfo representing a discovered caller location.
         *
         * @param className  the caller's class or interface name
         * @param methodName the caller's method name
         * @param lineNumber the source line number where the call occurs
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
         * Create a CalleeInfo representing a method invocation discovered inside a target method.
         *
         * @param targetClass the name of the callee's class (may be empty if the class could not be resolved)
         * @param methodName  the name of the callee method
         * @param lineNumber  the source line number where the method call occurs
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
         * Creates a CallerVisitor configured to find callers of a specific method.
         *
         * @param targetClass  the name of the class containing the target method
         * @param targetMethod the name of the method to search for
         */
        CallerVisitor(String targetClass, String targetMethod) {
            this.targetClass = targetClass;
            this.targetMethod = targetMethod;
        }

        /**
         * Records the name of the currently visited class or interface for later use by the visitor.
         *
         * @param n   the AST node representing the class or interface declaration
         * @param arg an unused visitor argument (always null for this visitor)
         */
        @Override
        public void visit(ClassOrInterfaceDeclaration n, Void arg) {
            currentClass = n.getNameAsString();
            super.visit(n, arg);
        }

        /**
         * Records the visited method's name into `currentMethod` and continues traversing its child nodes.
         *
         * @param n   the method declaration node being visited
         * @param arg the visitor argument (unused)
         */
        @Override
        public void visit(MethodDeclaration n, Void arg) {
            currentMethod = n.getNameAsString();
            super.visit(n, arg);
        }

        /**
         * Records a caller when a method call expression matches the target method name.
         *
         * If the visited MethodCallExpr's name equals `targetMethod`, a CallerInfo containing
         * the current class, current method, and the call's line number is appended to the
         * `callers` list. Continues normal AST traversal afterwards.
         *
         * @param n   the method call expression being visited
         * @param arg visitor auxiliary argument (unused)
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
         * Returns the list of caller records collected by this visitor.
         *
         * @return the list of {@link CallerInfo} instances discovered (may be empty)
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
         * Creates a CalleeVisitor configured to collect method calls that occur within the given method.
         *
         * @param targetMethod the name of the method whose body will be inspected for callee invocations
         */
        CalleeVisitor(String targetMethod) {
            this.targetMethod = targetMethod;
        }

        /**
         * Marks entry into the target method while visiting a method declaration and restores the previous
         * in-target-method state after traversing the method's subtree.
         *
         * @param n   the method declaration AST node being visited
         * @param arg the visitor argument (unused)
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
         * Records method call expressions encountered while visiting the target method into the callee list.
         *
         * When currently inside the target method, creates a CalleeInfo with an empty target class,
         * the called method's name, and the call site line number, then adds it to `callees`.
         *
         * @param n the method call expression node being visited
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
         * Retrieve the collected CalleeInfo objects discovered by this visitor.
         *
         * @return the list of CalleeInfo entries representing method calls found within the inspected target method
         */
        List<CalleeInfo> getCallees() {
            return callees;
        }
    }
}