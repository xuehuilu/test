package com.tastien.codescan.tool;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * 工具参数基类
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = StackTraceParameters.class, name = "stack_trace"),
    @JsonSubTypes.Type(value = ConfigurationParameters.class, name = "configuration")
})
public abstract class ToolParameters {
    
    private String type;
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
}