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
 * Creates a new ToolResult initialized with default values.
 *
 * The new instance has `success` set to `false`, `data` and `errorMessage` set to `null`,
 * and `executionTime` set to `0`.
 */
public ToolResult() {}

    /**
     * Create a ToolResult with the given success status.
     *
     * @param success true if the tool execution succeeded, false otherwise
     */
    public ToolResult(boolean success) {
        this.success = success;
    }

    /**
     * Create a ToolResult with the given success flag and result data.
     *
     * @param success whether the tool execution succeeded
     * @param data    result data associated with the execution; may be null
     */
    public ToolResult(boolean success, Map<String, Object> data) {
        this.success = success;
        this.data = data;
    }

    /**
     * Creates a ToolResult with the given success flag and error message.
     *
     * @param success true if the tool execution succeeded, false otherwise
     * @param errorMessage the error message describing the failure; may be null when there is no error
     */
    public ToolResult(boolean success, String errorMessage) {
        this.success = success;
        this.errorMessage = errorMessage;
    }

    /**
     * Create a successful ToolResult containing the provided result data.
     *
     * @param data result data to include in the ToolResult; may be null
     * @return a ToolResult with success set to `true` and the given data
     */
    public static ToolResult success(Map<String, Object> data) {
        return new ToolResult(true, data);
    }

    /**
     * Create a ToolResult representing a failed execution with the given error message.
     *
     * @param errorMessage the error message describing the failure
     * @return a ToolResult with success set to false and the provided error message
     */
    public static ToolResult failure(String errorMessage) {
        return new ToolResult(false, errorMessage);
    }

    /**
     * Indicates whether the tool execution completed successfully.
     *
     * @return `true` if execution succeeded, `false` otherwise.
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Set whether the tool execution succeeded.
     *
     * @param success `true` if the execution succeeded, `false` otherwise
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    /**
     * Retrieve the result data produced by the tool execution.
     *
     * @return the result data map keyed by field name, or `null` if no data is present
     */
    public Map<String, Object> getData() {
        return data;
    }

    /**
     * Set the result data map for this ToolResult.
     *
     * @param data the result data keyed by string; values are arbitrary objects. If `null`, no data will be included when the object is serialized to JSON.
     */
    public void setData(Map<String, Object> data) {
        this.data = data;
    }

    /**
     * Retrieves the error message associated with a failed execution.
     *
     * @return the error message, or {@code null} if none is set
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error message describing why the tool execution failed.
     *
     * @param errorMessage the error message to associate with this result, or {@code null} to clear it
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * Gets the execution duration of the tool run in milliseconds.
     *
     * @return the execution duration in milliseconds
     */
    public long getExecutionTime() {
        return executionTime;
    }

    /**
     * Sets the execution time for the tool run.
     *
     * @param executionTime the execution duration in milliseconds
     */
    public void setExecutionTime(long executionTime) {
        this.executionTime = executionTime;
    }
}