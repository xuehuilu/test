package com.tastien.codescan.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * 风险项模型
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RiskItem {
    
    /**
     * 风险项ID
     */
    private String id;
    
    /**
     * 风险类别
     */
    private RiskCategory category;
    
    /**
     * 风险级别
     */
    private RiskLevel level;
    
    /**
     * 文件路径
     */
    private String filePath;
    
    /**
     * 类名
     */
    private String className;
    
    /**
     * 方法名
     */
    private String methodName;
    
    /**
     * 行号
     */
    private int lineNumber;
    
    /**
     * 列号
     */
    private int columnNumber;
    
    /**
     * 风险描述
     */
    private String description;
    
    /**
     * 问题代码片段
     */
    private String codeSnippet;
    
    /**
     * 修复建议
     */
    private String suggestion;
    
    /**
     * 相关的代码上下文（堆栈信息等）
     */
    private List<CodeContext> relatedContext;
    
    /**
     * 置信度（0-1）
     */
    private double confidence;

    // 构造器
    public RiskItem() {}

    public RiskItem(RiskCategory category, RiskLevel level, String filePath, int lineNumber) {
        this.category = category;
        this.level = level;
        this.filePath = filePath;
        this.lineNumber = lineNumber;
    }

    // Getter和Setter方法
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public RiskCategory getCategory() {
        return category;
    }

    public void setCategory(RiskCategory category) {
        this.category = category;
    }

    public RiskLevel getLevel() {
        return level;
    }

    public void setLevel(RiskLevel level) {
        this.level = level;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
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

    public int getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public int getColumnNumber() {
        return columnNumber;
    }

    public void setColumnNumber(int columnNumber) {
        this.columnNumber = columnNumber;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCodeSnippet() {
        return codeSnippet;
    }

    public void setCodeSnippet(String codeSnippet) {
        this.codeSnippet = codeSnippet;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }

    public List<CodeContext> getRelatedContext() {
        return relatedContext;
    }

    public void setRelatedContext(List<CodeContext> relatedContext) {
        this.relatedContext = relatedContext;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    /**
     * 风险级别枚举
     */
    public enum RiskLevel {
        HIGH("高风险", 3),
        MEDIUM("中风险", 2),
        LOW("低风险", 1);

        private final String description;
        private final int priority;

        RiskLevel(String description, int priority) {
            this.description = description;
            this.priority = priority;
        }

        public String getDescription() {
            return description;
        }

        public int getPriority() {
            return priority;
        }
    }

    /**
     * 代码上下文信息
     */
    public static class CodeContext {
        private String contextType; // "caller", "callee", "config", "dependency"
        private String filePath;
        private String className;
        private String methodName;
        private int lineNumber;
        private String description;

        public CodeContext() {}

        public CodeContext(String contextType, String filePath, String className, 
                          String methodName, int lineNumber, String description) {
            this.contextType = contextType;
            this.filePath = filePath;
            this.className = className;
            this.methodName = methodName;
            this.lineNumber = lineNumber;
            this.description = description;
        }

        // Getter和Setter方法
        public String getContextType() {
            return contextType;
        }

        public void setContextType(String contextType) {
            this.contextType = contextType;
        }

        public String getFilePath() {
            return filePath;
        }

        public void setFilePath(String filePath) {
            this.filePath = filePath;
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

        public int getLineNumber() {
            return lineNumber;
        }

        public void setLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}