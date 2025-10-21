package com.tastien.codescan.tool;

/**
 * 堆栈追踪工具参数
 */
public class StackTraceParameters extends ToolParameters {
    
    private String projectPath;
    private String className;
    private String methodName;
    private boolean findCallers = true;
    private boolean findCallees = true;
    private int maxDepth = 3;

    /**
     * Creates a StackTraceParameters instance with defaults appropriate for a stack-trace operation.
     *
     * The constructor sets the parameter type to "stack_trace" and initializes defaults:
     * `findCallers` and `findCallees` are `true`, and `maxDepth` is `3`.
     */
    public StackTraceParameters() {
        setType("stack_trace");
    }

    /**
     * Gets the configured project path used to resolve classes for stack tracing.
     *
     * @return the project path, or {@code null} if not set
     */
    public String getProjectPath() {
        return projectPath;
    }

    /**
     * Sets the project path used by the stack trace tool.
     *
     * @param projectPath the file system path of the project to analyze
     */
    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }

    /**
     * Gets the target class name used for the stack trace operation.
     *
     * @return the target class name, or {@code null} if not set
     */
    public String getClassName() {
        return className;
    }

    /**
     * Sets the target class name for the stack trace operation.
     *
     * @param className the target class name (typically a fully-qualified class name)
     */
    public void setClassName(String className) {
        this.className = className;
    }

    /**
     * Gets the target method name used for the stack trace.
     *
     * @return the target method name, or {@code null} if not set
     */
    public String getMethodName() {
        return methodName;
    }

    /**
     * Sets the target method name used when performing the stack trace lookup.
     *
     * @param methodName the target method name for the stack trace
     */
    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    /**
     * Whether caller methods should be included when performing the stack trace.
     *
     * @return `true` if caller methods should be found, `false` otherwise.
     */
    public boolean isFindCallers() {
        return findCallers;
    }

    /**
     * Enable or disable finding caller methods when performing the stack trace.
     *
     * @param findCallers true to find caller methods, false to exclude them
     */
    public void setFindCallers(boolean findCallers) {
        this.findCallers = findCallers;
    }

    /**
     * Indicates whether callee methods will be included in the stack trace.
     *
     * @return `true` if callee methods should be found, `false` otherwise.
     */
    public boolean isFindCallees() {
        return findCallees;
    }

    /**
     * Set whether callee methods should be included when building the stack trace.
     *
     * @param findCallees `true` to include callee methods, `false` otherwise
     */
    public void setFindCallees(boolean findCallees) {
        this.findCallees = findCallees;
    }

    /**
     * Retrieves the maximum traversal depth used when searching callers and callees.
     *
     * @return the maximum depth (number of levels) to search; zero or positive
     */
    public int getMaxDepth() {
        return maxDepth;
    }

    /**
     * Set the maximum depth to traverse when computing the stack trace.
     *
     * @param maxDepth the maximum number of call levels to include (0 or greater)
     */
    public void setMaxDepth(int maxDepth) {
        this.maxDepth = maxDepth;
    }
}