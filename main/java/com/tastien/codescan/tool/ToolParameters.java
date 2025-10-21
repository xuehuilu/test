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
     * Retrieves the discriminator value that identifies the concrete ToolParameters subtype.
     *
     * @return the discriminator `type` used for polymorphic JSON deserialization (e.g., "stack_trace" or "configuration")
     */
    public String getType() {
        return type;
    }
    
    /**
     * Set the discriminator value used for polymorphic JSON (de)serialization.
     *
     * @param type the discriminator string that determines the concrete ToolParameters subtype (e.g., "stack_trace" or "configuration")
     */
    public void setType(String type) {
        this.type = type;
    }
}