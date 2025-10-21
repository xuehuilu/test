package com.tastien.codescan.tool;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Agent工具基础接口
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = StackTraceTool.class, name = "stack_trace"),
    @JsonSubTypes.Type(value = ConfigurationTool.class, name = "configuration")
})
public interface AgentTool {
    
    /**
     * 工具名称
     */
    String getName();
    
    /**
     * 工具描述
     */
    String getDescription();
    
    /**
     * 执行工具功能
     * @param parameters 工具参数
     * @return 执行结果
     */
    ToolResult execute(ToolParameters parameters);
    
    /**
     * 获取工具的JSON Schema定义
     */
    String getParametersSchema();
}