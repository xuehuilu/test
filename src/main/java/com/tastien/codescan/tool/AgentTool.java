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
 * Gets the tool's name.
 *
 * @return the tool's name
 */
    String getName();
    
    /**
 * Provides a human-readable description of the tool.
 *
 * @return a short description of the tool's purpose and behavior
 */
    String getDescription();
    
    /**
 * Execute the tool using the provided parameters.
 *
 * @param parameters the parameters required to run the tool
 * @return the result of the tool execution
 */
    ToolResult execute(ToolParameters parameters);
    
    /**
 * Provides the JSON Schema that describes this tool's parameters.
 *
 * @return the JSON Schema as a String defining valid parameters for the tool
 */
    String getParametersSchema();
}