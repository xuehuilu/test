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

    /**
 * Creates a new RiskItem with all properties set to their default values.
 */
    public RiskItem() {}

    /**
     * Creates a RiskItem with the specified category, level, file path, and line number.
     *
     * @param category   the risk category
     * @param level      the risk severity level
     * @param filePath   the path to the file containing the risk
     * @param lineNumber the line number where the risk occurs
     */
    public RiskItem(RiskCategory category, RiskLevel level, String filePath, int lineNumber) {
        this.category = category;
        this.level = level;
        this.filePath = filePath;
        this.lineNumber = lineNumber;
    }

    /**
     * Gets the risk item's identifier.
     *
     * @return the risk item identifier, or {@code null} if not set
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the risk item's identifier.
     *
     * @param id the risk item identifier
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Gets the risk item's category.
     *
     * @return the risk category of the item
     */
    public RiskCategory getCategory() {
        return category;
    }

    /**
     * Sets the risk category for this RiskItem.
     *
     * @param category the risk category to assign
     */
    public void setCategory(RiskCategory category) {
        this.category = category;
    }

    /**
     * Gets the risk level of this risk item.
     *
     * @return the risk level of this risk item
     */
    public RiskLevel getLevel() {
        return level;
    }

    /**
     * Set the risk severity level for this item.
     *
     * @param level the risk severity level to assign to this item
     */
    public void setLevel(RiskLevel level) {
        this.level = level;
    }

    /**
     * Gets the path of the file that contains the risk.
     *
     * @return the file path where the risk occurs, or null if not set
     */
    public String getFilePath() {
        return filePath;
    }

    /**
     * Sets the path of the file that contains the risk.
     *
     * @param filePath the file system path or project-relative path to the source file containing the risk
     */
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Name of the class containing the risk item.
     *
     * @return the class name containing the risk item, or null if not set
     */
    public String getClassName() {
        return className;
    }

    /**
     * Sets the name of the class that contains the risk.
     *
     * @param className the class name to associate with this risk item
     */
    public void setClassName(String className) {
        this.className = className;
    }

    /**
     * Gets the name of the method containing the risk.
     *
     * @return the method name, or null if not set
     */
    public String getMethodName() {
        return methodName;
    }

    /**
     * Sets the name of the method containing the risk.
     *
     * @param methodName the method name
     */
    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    /**
     * Gets the line number where the risk occurs.
     *
     * @return the line number in the source file where the risk occurs
     */
    public int getLineNumber() {
        return lineNumber;
    }

    /**
     * Sets the line number where the risk occurs in the source file.
     *
     * @param lineNumber the line number in the source file
     */
    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    /**
     * Gets the column number where the risk occurs.
     *
     * @return the column number within the file for the risk location
     */
    public int getColumnNumber() {
        return columnNumber;
    }

    /**
     * Set the column number where the risk occurs in the source file.
     *
     * @param columnNumber the column number in the file where the risk is located
     */
    public void setColumnNumber(int columnNumber) {
        this.columnNumber = columnNumber;
    }

    /**
     * Provides the human-readable description of the risk item.
     *
     * @return the description text, or `null` if not set
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the textual description of the risk item.
     *
     * @param description a human-readable explanation of the risk
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the code snippet related to the risk.
     *
     * @return the code snippet associated with this risk, or {@code null} if none is set
     */
    public String getCodeSnippet() {
        return codeSnippet;
    }

    /**
     * Set the code snippet associated with this risk item.
     *
     * @param codeSnippet a snippet of code related to the risk; may be {@code null} to clear the value
     */
    public void setCodeSnippet(String codeSnippet) {
        this.codeSnippet = codeSnippet;
    }

    /**
     * Gets the remediation suggestion for this risk item.
     *
     * @return the remediation suggestion text, or {@code null} if not set
     */
    public String getSuggestion() {
        return suggestion;
    }

    /**
     * Sets the remediation suggestion for this risk item.
     *
     * @param suggestion the remediation text describing how to address the risk
     */
    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }

    /**
     * Gets related code context entries associated with this risk item.
     *
     * @return the list of related CodeContext entries, or {@code null} if not set
     */
    public List<CodeContext> getRelatedContext() {
        return relatedContext;
    }

    /**
     * Sets the list of code context entries related to this risk item.
     *
     * @param relatedContext list of CodeContext objects that describe related code (e.g., caller, callee, config, dependency)
     */
    public void setRelatedContext(List<CodeContext> relatedContext) {
        this.relatedContext = relatedContext;
    }

    /**
     * Gets the confidence score for this risk item.
     *
     * @return the confidence score, between 0.0 and 1.0
     */
    public double getConfidence() {
        return confidence;
    }

    /**
     * Set the confidence score for this risk item.
     *
     * @param confidence the confidence score between 0 and 1 (inclusive)
     */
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

        /**
         * Creates a RiskLevel with the given textual description and numeric priority.
         *
         * @param description textual description of the risk level
         * @param priority numeric priority where a larger value indicates greater severity
         */
        RiskLevel(String description, int priority) {
            this.description = description;
            this.priority = priority;
        }

        /**
         * Gets the textual description of the risk.
         *
         * @return the risk description, or {@code null} if not set
         */
        public String getDescription() {
            return description;
        }

        /**
         * Gets the numeric priority of the risk level.
         *
         * @return the priority value where a larger number indicates a higher severity.
         */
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

        /**
 * Creates a new CodeContext with default (unset) field values.
 */
public CodeContext() {}

        /**
         * Constructs a CodeContext that encapsulates metadata about a related code location.
         *
         * @param contextType the type of context (e.g., "caller", "callee", "config", "dependency")
         * @param filePath    the path to the related file
         * @param className   the related class name
         * @param methodName  the related method name
         * @param lineNumber  the line number in the related file
         * @param description a brief description of the context
         */
        public CodeContext(String contextType, String filePath, String className, 
                          String methodName, int lineNumber, String description) {
            this.contextType = contextType;
            this.filePath = filePath;
            this.className = className;
            this.methodName = methodName;
            this.lineNumber = lineNumber;
            this.description = description;
        }

        /**
         * The type of the code context.
         *
         * @return the context type, for example "caller", "callee", "config", or "dependency"
         */
        public String getContextType() {
            return contextType;
        }

        /**
         * Set the type of this code context (for example "caller", "callee", "config", or "dependency").
         *
         * @param contextType the context type label to assign
         */
        public void setContextType(String contextType) {
            this.contextType = contextType;
        }

        /**
         * Gets the path of the source file that contains the risk.
         *
         * @return the file path of the source file containing the risk, or `null` if not set
         */
        public String getFilePath() {
            return filePath;
        }

        /**
         * Set the file path containing the risk.
         *
         * @param filePath the path to the file that contains the risk
         */
        public void setFilePath(String filePath) {
            this.filePath = filePath;
        }

        /**
         * Get the name of the class that contains the risk.
         *
         * @return the class name containing the risk, or {@code null} if not set
         */
        public String getClassName() {
            return className;
        }

        /**
         * Set the name of the class containing the risk.
         *
         * @param className the class name that contains the risk (may be null)
         */
        public void setClassName(String className) {
            this.className = className;
        }

        /**
         * Gets the name of the method that contains the risk.
         *
         * @return the method name, or {@code null} if not set
         */
        public String getMethodName() {
            return methodName;
        }

        /**
         * Set the name of the method that contains the risk.
         *
         * @param methodName the method name in which the risk was found
         */
        public void setMethodName(String methodName) {
            this.methodName = methodName;
        }

        /**
         * Gets the line number where the risk occurs.
         *
         * @return the line number in the file where the risk occurs
         */
        public int getLineNumber() {
            return lineNumber;
        }

        /**
         * Set the line number where the risk occurs.
         *
         * @param lineNumber the line number in the source file
         */
        public void setLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
        }

        /**
         * Gets the textual description of the risk.
         *
         * @return the risk description, or {@code null} if not set
         */
        public String getDescription() {
            return description;
        }

        /**
         * Sets the textual description of the risk item.
         *
         * @param description the descriptive text explaining the risk
         */
        public void setDescription(String description) {
            this.description = description;
        }
    }
}