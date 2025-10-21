package com.tastien.codescan.tool;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/**
 * 工具执行结果
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ToolResult {
    
    /**
     * 执行是否成功
     */
    private boolean success;
    
    /**
     * 结果数据
     */
    private Map<String, Object> data;
    
    /**
     * 错误信息
     */
    private String errorMessage;
    
    /**
     * 执行耗时（毫秒）
     */
    private long executionTime;

    /**
 * Creates an empty ToolResult with default field values.
 *
 * <p>Initial values: {@code success} is {@code false}, {@code data} and {@code errorMessage} are
 * {@code null}, and {@code executionTime} is {@code 0}.</p>
 */
public ToolResult() {}

    /**
     * Create a ToolResult with the specified success flag.
     *
     * @param success `true` if execution succeeded, `false` otherwise.
     */
    public ToolResult(boolean success) {
        this.success = success;
    }

    /**
     * Creates a ToolResult with the given success flag and result data.
     *
     * @param success whether the tool execution succeeded
     * @param data    a map of result values (may be null)
     */
    public ToolResult(boolean success, Map<String, Object> data) {
        this.success = success;
        this.data = data;
    }

    /**
     * Create a ToolResult representing either a successful execution or a failed one with an error message.
     *
     * @param success      true if execution succeeded, false otherwise
     * @param errorMessage a human-readable error description relevant when {@code success} is false; may be {@code null}
     */
    public ToolResult(boolean success, String errorMessage) {
        this.success = success;
        this.errorMessage = errorMessage;
    }

    /**
     * Create a successful ToolResult containing the provided result data.
     *
     * @param data map of result values to include in the ToolResult; may be null
     * @return a ToolResult with success set to true and the given data
     */
    public static ToolResult success(Map<String, Object> data) {
        return new ToolResult(true, data);
    }

    /**
     * Create a ToolResult representing a failed execution with the provided error message.
     *
     * @param errorMessage the error description for the failure
     * @return a ToolResult with {@code success} set to false and {@code errorMessage} set to the provided message
     */
    public static ToolResult failure(String errorMessage) {
        return new ToolResult(false, errorMessage);
    }

    /**
     * Indicates whether the tool execution succeeded.
     *
     * @return `true` if execution succeeded, `false` otherwise
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Sets whether the tool execution succeeded.
     *
     * @param success true if execution succeeded, false otherwise
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    /**
     * Gets the result data map for this tool execution.
     *
     * @return the map of result data, or {@code null} if no data is present
     */
    public Map<String, Object> getData() {
        return data;
    }

    /**
     * Set the result data map for this ToolResult.
     *
     * @param data a map of result data keyed by name; may be null (null fields are omitted during JSON serialization)
     */
    public void setData(Map<String, Object> data) {
        this.data = data;
    }

    /**
     * Retrieve the error message associated with the tool execution.
     *
     * @return the error message, or null if no error message is set
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error message describing a failed execution.
     *
     * @param errorMessage the error message to store, or `null` to clear it
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * The execution duration of the tool run in milliseconds.
     *
     * @return the execution time in milliseconds
     */
    public long getExecutionTime() {
        return executionTime;
    }

    /**
     * Sets the execution duration of the tool in milliseconds.
     *
     * @param executionTime the execution duration in milliseconds
     */
    public void setExecutionTime(long executionTime) {
        this.executionTime = executionTime;
    }
}