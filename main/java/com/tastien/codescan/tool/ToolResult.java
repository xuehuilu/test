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

    public ToolResult() {}

    public ToolResult(boolean success) {
        this.success = success;
    }

    public ToolResult(boolean success, Map<String, Object> data) {
        this.success = success;
        this.data = data;
    }

    public ToolResult(boolean success, String errorMessage) {
        this.success = success;
        this.errorMessage = errorMessage;
    }

    // 静态工厂方法
    public static ToolResult success(Map<String, Object> data) {
        return new ToolResult(true, data);
    }

    public static ToolResult failure(String errorMessage) {
        return new ToolResult(false, errorMessage);
    }

    // Getter和Setter方法
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public long getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(long executionTime) {
        this.executionTime = executionTime;
    }
}