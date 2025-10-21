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
     * Creates a new StackTraceParameters instance and initializes its type to "stack_trace".
     *
     * By default this instance will search both callers and callees and use a max depth of 3.
     */
    public StackTraceParameters() {
        setType("stack_trace");
    }

    /**
     * Project path used to locate the target project.
     *
     * @return the project path
     */
    public String getProjectPath() {
        return projectPath;
    }

    /**
     * Set the filesystem path of the target project.
     *
     * @param projectPath the path to the project directory or root file as a string
     */
    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }

    /**
     * Gets the target class name for the stack trace search.
     *
     * @return the target class name, or {@code null} if none has been set
     */
    public String getClassName() {
        return className;
    }

    /**
     * Sets the name of the target class for the stack trace operation.
     *
     * @param className the fully qualified or simple name of the target class
     */
    public void setClassName(String className) {
        this.className = className;
    }

    /**
     * Gets the name of the target method.
     *
     * @return the target method's name, or null if not set
     */
    public String getMethodName() {
        return methodName;
    }

    /**
     * Set the name of the target method for the stack trace.
     *
     * @param methodName the target method name, or {@code null} to unset it
     */
    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    /**
     * Indicates whether the tool should include caller methods in the stack trace.
     *
     * @return {@code true} if caller methods should be included, {@code false} otherwise.
     */
    public boolean isFindCallers() {
        return findCallers;
    }

    /**
     * Configure whether the stack trace tool should include caller methods in the trace.
     *
     * @param findCallers `true` to include caller methods, `false` otherwise
     */
    public void setFindCallers(boolean findCallers) {
        this.findCallers = findCallers;
    }

    /**
     * Indicates whether callee methods should be included in the stack trace.
     *
     * @return `true` if callees should be found, `false` otherwise.
     */
    public boolean isFindCallees() {
        return findCallees;
    }

    /**
     * Set whether callee methods should be included when traversing the stack trace.
     *
     * @param findCallees true to include callee methods, false to exclude them
     */
    public void setFindCallees(boolean findCallees) {
        this.findCallees = findCallees;
    }

    /**
     * Gets the maximum depth used when traversing callers and callees in the stack trace.
     *
     * @return the maximum depth (number of levels) to traverse; defaults to 3
     */
    public int getMaxDepth() {
        return maxDepth;
    }

    /**
     * Sets the maximum traversal depth for the stack trace tool.
     *
     * @param maxDepth the maximum depth to traverse when searching callers or callees
     */
    public void setMaxDepth(int maxDepth) {
        this.maxDepth = maxDepth;
    }
}