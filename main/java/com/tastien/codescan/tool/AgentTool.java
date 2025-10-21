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
 * The tool's canonical name.
 *
 * @return the tool's name used to identify it
 */
    String getName();
    
    /**
 * Provides a short human-readable description of the tool.
 *
 * @return the tool's description text
 */
    String getDescription();
    
    /**
 * Execute the tool using the provided parameters and produce an execution result.
 *
 * @param parameters the inputs required by the tool to perform its operation
 * @return the result of execution, including any outputs and status information
 */
    ToolResult execute(ToolParameters parameters);
    
    /**
 * Provides the JSON Schema that defines this tool's expected parameters.
 *
 * @return the JSON Schema for the tool's parameters as a JSON-formatted string
 */
    String getParametersSchema();
}