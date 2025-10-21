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

    public StackTraceParameters() {
        setType("stack_trace");
    }

    public String getProjectPath() {
        return projectPath;
    }

    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public boolean isFindCallers() {
        return findCallers;
    }

    public void setFindCallers(boolean findCallers) {
        this.findCallers = findCallers;
    }

    public boolean isFindCallees() {
        return findCallees;
    }

    public void setFindCallees(boolean findCallees) {
        this.findCallees = findCallees;
    }

    public int getMaxDepth() {
        return maxDepth;
    }

    public void setMaxDepth(int maxDepth) {
        this.maxDepth = maxDepth;
    }
}