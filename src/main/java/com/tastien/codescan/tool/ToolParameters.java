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
    
    /**
     * Gets the subtype discriminator used for JSON polymorphic deserialization.
     *
     * @return the discriminator value identifying the concrete parameters type (e.g., "stack_trace" or "configuration")
     */
    public String getType() {
        return type;
    }
    
    /**
     * Set the JSON type identifier used for Jackson polymorphic deserialization of tool parameters.
     *
     * @param type the discriminator value (e.g., "stack_trace" or "configuration") identifying the concrete parameters subtype
     */
    public void setType(String type) {
        this.type = type;
    }
}