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
 * Creates a new RiskItem with fields left unset (default values).
 */
    public RiskItem() {}

    /**
     * Create a RiskItem initialized with its category, severity level, source file path, and line number.
     *
     * @param category   the risk category
     * @param level      the severity level of the risk
     * @param filePath   the source file path where the risk was detected
     * @param lineNumber the line number in the source file associated with the risk
     */
    public RiskItem(RiskCategory category, RiskLevel level, String filePath, int lineNumber) {
        this.category = category;
        this.level = level;
        this.filePath = filePath;
        this.lineNumber = lineNumber;
    }

    /**
     * Gets the unique identifier of the risk item.
     *
     * @return the risk item's identifier, or {@code null} if not set
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the unique identifier of the risk item.
     *
     * @param id the identifier to assign to this risk item, or {@code null} to unset it
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Gets the risk category of this item.
     *
     * @return the risk category, or null if not set
     */
    public RiskCategory getCategory() {
        return category;
    }

    /**
     * Set the risk category of this item.
     *
     * @param category the category that classifies the type or source of the risk; may be null
     */
    public void setCategory(RiskCategory category) {
        this.category = category;
    }

    /**
     * Gets the risk severity level of this RiskItem.
     *
     * @return the {@link RiskLevel} of this item
     */
    public RiskLevel getLevel() {
        return level;
    }

    /**
     * Set the risk level of this RiskItem.
     *
     * @param level the risk severity to assign
     */
    public void setLevel(RiskLevel level) {
        this.level = level;
    }

    /**
     * Gets the path of the file where the risk was detected.
     *
     * @return the file path associated with this risk, or {@code null} if not set
     */
    public String getFilePath() {
        return filePath;
    }

    /**
     * Set the file path associated with this risk item.
     *
     * @param filePath the path to the source file containing the risk
     */
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Gets the name of the class where the risk was detected.
     *
     * @return the class name, or {@code null} if not set
     */
    public String getClassName() {
        return className;
    }

    /**
     * Sets the class name associated with this risk item.
     *
     * @param className the class name to associate with the risk item
     */
    public void setClassName(String className) {
        this.className = className;
    }

    /**
     * The method name where the risk was detected.
     *
     * @return the method name, or {@code null} if not set
     */
    public String getMethodName() {
        return methodName;
    }

    /**
     * Sets the name of the method associated with this risk item.
     *
     * @param methodName the method name to set
     */
    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    /**
     * Gets the source line number where the risk was detected.
     *
     * @return the line number in the source file where the risk occurs (0 if unspecified)
     */
    public int getLineNumber() {
        return lineNumber;
    }

    /**
     * Set the source line number where the risk occurs.
     *
     * @param lineNumber the line number in the source file
     */
    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    /**
     * Gets the column number within the source file where the risk was detected.
     *
     * @return the column number within the source file
     */
    public int getColumnNumber() {
        return columnNumber;
    }

    /**
     * Sets the column number in the source file where the risk item was identified.
     *
     * @param columnNumber the column number in the file corresponding to the risk location
     */
    public void setColumnNumber(int columnNumber) {
        this.columnNumber = columnNumber;
    }

    /**
     * Get the human-readable description of the risk item.
     *
     * @return the description of the risk, or {@code null} if not set
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets a human-readable explanation of the risk item.
     *
     * @param description the description text; if {@code null}, the field will be omitted from JSON serialization
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the code snippet associated with this risk item.
     *
     * @return the code snippet for the risk, or {@code null} if not set
     */
    public String getCodeSnippet() {
        return codeSnippet;
    }

    /**
     * Sets the source code excerpt that illustrates the risk or relevant code context.
     *
     * @param codeSnippet the code snippet to associate with this risk item, or {@code null} to clear it
     */
    public void setCodeSnippet(String codeSnippet) {
        this.codeSnippet = codeSnippet;
    }

    /**
     * Gets the remediation suggestion for this risk item.
     *
     * @return the remediation suggestion text, or null if not set
     */
    public String getSuggestion() {
        return suggestion;
    }

    /**
     * Sets a suggested remediation or mitigation for this risk item.
     *
     * @param suggestion a human-readable suggestion describing how to address or mitigate the risk
     */
    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }

    /**
     * List of contextual code entries related to this risk (e.g., "caller", "callee", "config", or "dependency").
     *
     * @return the list of related {@link CodeContext} entries, or `null` if none
     */
    public List<CodeContext> getRelatedContext() {
        return relatedContext;
    }

    /**
     * Set the list of contextual code entries associated with this risk item.
     *
     * @param relatedContext a list of CodeContext objects describing related callers, callees,
     *                       configuration or dependency locations; may be null to clear contexts
     */
    public void setRelatedContext(List<CodeContext> relatedContext) {
        this.relatedContext = relatedContext;
    }

    /**
     * Gets the confidence score for this risk.
     *
     * @return the confidence score for the risk; higher values indicate greater confidence.
     */
    public double getConfidence() {
        return confidence;
    }

    /**
     * Sets the confidence score for this risk item.
     *
     * @param confidence the confidence score for the detected risk, typically a value between 0.0 and 1.0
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
         * Creates a RiskLevel with the given human-readable description and numeric priority.
         *
         * @param description human-readable description of the risk level (e.g., "高风险")
         * @param priority numeric priority where a larger value indicates greater severity
         */
        RiskLevel(String description, int priority) {
            this.description = description;
            this.priority = priority;
        }

        /**
         * Gets the human-readable description of the risk item.
         *
         * @return the description text of the risk item, or null if not set
         */
        public String getDescription() {
            return description;
        }

        /**
         * Get the numeric priority of the risk level.
         *
         * @return the priority value where a higher number indicates a more severe risk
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
 * Creates a new, empty CodeContext instance.
 *
 * Fields are initialized to their default values and can be populated via setters.
 */
public CodeContext() {}

        /**
         * Constructs a CodeContext with the specified context type, location, and description.
         *
         * @param contextType a label for the context (e.g., "caller", "callee", "config", "dependency")
         * @param filePath    the path to the source file containing the context
         * @param className   the name of the class containing the context
         * @param methodName  the name of the method containing the context
         * @param lineNumber  the line number within the file where the context occurs
         * @param description a human-readable description of the context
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
         * The type of code context (for example "caller", "callee", "config", or "dependency").
         *
         * @return the context type string
         */
        public String getContextType() {
            return contextType;
        }

        /**
         * Set the type of the code context.
         *
         * @param contextType a label describing the context type (e.g., "caller", "callee", "config", "dependency")
         */
        public void setContextType(String contextType) {
            this.contextType = contextType;
        }

        /**
         * Retrieve the path of the source file that contains this risk item.
         *
         * @return the file path where the risk was detected, or null if not set
         */
        public String getFilePath() {
            return filePath;
        }

        /**
         * Sets the file path of the code element associated with this risk item.
         *
         * @param filePath the file system or repository-relative path to the file; may be {@code null} to unset
         */
        public void setFilePath(String filePath) {
            this.filePath = filePath;
        }

        /**
         * Obtain the name of the class where the risk was detected.
         *
         * @return the class name, or {@code null} if not set
         */
        public String getClassName() {
            return className;
        }

        /**
         * Set the name of the class associated with this risk item.
         *
         * @param className the class name (typically fully-qualified) associated with the risk item; may be null
         */
        public void setClassName(String className) {
            this.className = className;
        }

        /**
         * Gets the name of the method associated with this risk item.
         *
         * @return the method name, or {@code null} if not set
         */
        public String getMethodName() {
            return methodName;
        }

        /**
         * Sets the name of the method associated with this risk item.
         *
         * @param methodName the method name where the risk was identified
         */
        public void setMethodName(String methodName) {
            this.methodName = methodName;
        }

        /**
         * Line number of the source location associated with this risk.
         *
         * @return the line number where the risk was found
         */
        public int getLineNumber() {
            return lineNumber;
        }

        /**
         * Sets the line number where the risk was detected in the source file.
         *
         * @param lineNumber the line number in the file
         */
        public void setLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
        }

        /**
         * Gets the human-readable description of the risk item.
         *
         * @return the description text of the risk item, or null if not set
         */
        public String getDescription() {
            return description;
        }

        /**
         * Set the human-readable explanation of the risk item.
         *
         * @param description a textual description explaining the risk; may be null to clear the description
         */
        public void setDescription(String description) {
            this.description = description;
        }
    }
}