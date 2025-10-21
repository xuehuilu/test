package com.tastien.codescan.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

/**
 * Qwen API调用相关的模型类
 */
public class QwenModel {

    /**
     * Qwen API请求模型
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class QwenRequest {
        private String model;
        private List<Message> messages;
        private List<Tool> tools;
        @JsonProperty("tool_choice")
        private String toolChoice;
        private Double temperature;
        @JsonProperty("max_tokens")
        private Integer maxTokens;
        private Boolean stream;

        /**
 * Creates a new, empty QwenRequest instance.
 */
public QwenRequest() {}

        /**
         * Creates a QwenRequest initialized with the specified model identifier and messages.
         *
         * @param model    the model identifier for the request
         * @param messages the list of Message objects that form the request's conversation payload
         */
        public QwenRequest(String model, List<Message> messages) {
            this.model = model;
            this.messages = messages;
        }

        /**
         * Model identifier for the request.
         *
         * @return the model identifier, or {@code null} if not set
         */
        public String getModel() {
            return model;
        }

        /**
         * Sets the model identifier for the request.
         *
         * @param model the model name or identifier to use (e.g., "qwen-model-1")
         */
        public void setModel(String model) {
            this.model = model;
        }

        /**
         * Get the messages included in this request.
         *
         * @return the list of messages for the request, or null if not set
         */
        public List<Message> getMessages() {
            return messages;
        }

        /**
         * Sets the list of messages included in the request.
         *
         * @param messages the messages to set; may be null to omit messages from the request
         */
        public void setMessages(List<Message> messages) {
            this.messages = messages;
        }

        /**
         * Gets the list of tool definitions included in the request.
         *
         * @return the list of tools configured for the request, or {@code null} if none
         */
        public List<Tool> getTools() {
            return tools;
        }

        /**
         * Sets the list of tools that may be invoked by the request.
         *
         * @param tools the tools to attach to the request, or {@code null} to clear them
         */
        public void setTools(List<Tool> tools) {
            this.tools = tools;
        }

        /**
         * Retrieve the identifier of the chosen tool.
         *
         * @return the chosen tool choice identifier, or `null` if not set
         */
        public String getToolChoice() {
            return toolChoice;
        }

        /**
         * Sets the chosen tool identifier for the request, which is serialized as "tool_choice".
         *
         * @param toolChoice the identifier of the preferred tool to invoke; may be null to unset the choice
         */
        public void setToolChoice(String toolChoice) {
            this.toolChoice = toolChoice;
        }

        /**
         * Retrieves the sampling temperature used by the model.
         *
         * @return the configured sampling temperature, or {@code null} if not set
         */
        public Double getTemperature() {
            return temperature;
        }

        /**
         * Sets the sampling temperature used to control randomness in generated responses.
         *
         * A higher temperature produces more random outputs while a lower temperature makes outputs more deterministic.
         *
         * @param temperature the temperature to use, or {@code null} to unset
         */
        public void setTemperature(Double temperature) {
            this.temperature = temperature;
        }

        /**
         * Maximum number of tokens the model is allowed to generate.
         *
         * @return the maximum allowed tokens for the generated text, or {@code null} if not set
         */
        public Integer getMaxTokens() {
            return maxTokens;
        }

        /**
         * Sets the maximum number of tokens the model may generate in its response.
         *
         * @param maxTokens maximum number of tokens to generate for the model's response; {@code null} to leave unspecified
         */
        public void setMaxTokens(Integer maxTokens) {
            this.maxTokens = maxTokens;
        }

        /**
         * Gets whether streaming is enabled.
         *
         * @return `true` if streaming is enabled, `false` otherwise; may be `null` when unset.
         */
        public Boolean getStream() {
            return stream;
        }

        /**
         * Set whether the request should enable streaming responses.
         *
         * @param stream `true` to enable streaming responses, `false` to disable streaming, or `null` to leave unspecified
         */
        public void setStream(Boolean stream) {
            this.stream = stream;
        }
    }

    /**
     * Qwen API响应模型
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class QwenResponse {
        private String id;
        private String object;
        private Long created;
        private String model;
        private List<Choice> choices;
        private Usage usage;

        /**
         * Gets the response identifier.
         *
         * @return the response identifier
         */
        public String getId() {
            return id;
        }

        /**
         * Set the tool call identifier.
         *
         * @param id the identifier for this tool call
         */
        public void setId(String id) {
            this.id = id;
        }

        /**
         * Retrieves the response object's type identifier.
         *
         * @return the object type string from the response
         */
        public String getObject() {
            return object;
        }

        /**
         * Sets the response's object type.
         *
         * @param object the object type or name returned by the API
         */
        public void setObject(String object) {
            this.object = object;
        }

        /**
         * Gets the creation timestamp of the response.
         *
         * @return the creation timestamp value, or {@code null} if not set.
         */
        public Long getCreated() {
            return created;
        }

        /**
         * Sets the creation timestamp of the response, in seconds since the Unix epoch.
         *
         * @param created the creation time as seconds since 1970-01-01T00:00:00Z
         */
        public void setCreated(Long created) {
            this.created = created;
        }

        /**
         * Model identifier for the request.
         *
         * @return the model identifier, or {@code null} if not set
         */
        public String getModel() {
            return model;
        }

        /**
         * Sets the model identifier for the request.
         *
         * @param model the model name or identifier to use (e.g., "qwen-model-1")
         */
        public void setModel(String model) {
            this.model = model;
        }

        /**
         * Gets the list of response choices returned by the API.
         *
         * @return the list of `Choice` objects from the response, or `null` if no choices are present
         */
        public List<Choice> getChoices() {
            return choices;
        }

        /**
         * Sets the list of choices on this response.
         *
         * @param choices the list of Choice objects to assign to this response
         */
        public void setChoices(List<Choice> choices) {
            this.choices = choices;
        }

        /**
         * Retrieves the token usage metrics for the response.
         *
         * @return the {@code Usage} containing prompt, completion, and total token counts, or {@code null} if unavailable
         */
        public Usage getUsage() {
            return usage;
        }

        /**
         * Sets the token usage metrics associated with this response.
         *
         * @param usage the Usage object containing prompt, completion, and total token counts
         */
        public void setUsage(Usage usage) {
            this.usage = usage;
        }
    }

    /**
     * 消息模型
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Message {
        private String role;
        private String content;
        @JsonProperty("tool_calls")
        private List<ToolCall> toolCalls;

        /**
 * Creates an empty Message instance.
 */
public Message() {}

        /**
         * Creates a Message with the specified role and content.
         *
         * @param role    the role that produced the message (for example "user", "assistant", or "system")
         * @param content the textual content of the message
         */
        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }

        /**
         * Gets the role of this message.
         *
         * @return the message role, or {@code null} if not set
         */
        public String getRole() {
            return role;
        }

        /**
         * Sets the role of this message in the Qwen protocol.
         *
         * @param role the role name (for example "user", "assistant", or "system")
         */
        public void setRole(String role) {
            this.role = role;
        }

        /**
         * Gets the message content.
         *
         * @return the message content, or null if not set.
         */
        public String getContent() {
            return content;
        }

        /**
         * Set the message content.
         *
         * @param content the body text of the message, or null to clear it
         */
        public void setContent(String content) {
            this.content = content;
        }

        /**
         * Gets the list of tool call instances associated with this message.
         *
         * @return the message's tool calls, or {@code null} if none are set
         */
        public List<ToolCall> getToolCalls() {
            return toolCalls;
        }

        /**
         * Sets the list of tool calls associated with this message.
         *
         * @param toolCalls the list of ToolCall instances to assign to the message, or null to clear them
         */
        public void setToolCalls(List<ToolCall> toolCalls) {
            this.toolCalls = toolCalls;
        }
    }

    /**
     * 工具定义模型
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Tool {
        private String type;
        private Function function;

        /**
 * Constructs an empty Tool with no type or function set.
 */
public Tool() {}

        /**
         * Constructs a Tool with the specified type and function specification.
         *
         * @param type     the tool's type identifier
         * @param function the function specification associated with the tool
         */
        public Tool(String type, Function function) {
            this.type = type;
            this.function = function;
        }

        /**
         * Gets the tool's type identifier.
         *
         * @return the tool type
         */
        public String getType() {
            return type;
        }

        /**
         * Sets the tool's type.
         *
         * @param type the type identifier for the tool
         */
        public void setType(String type) {
            this.type = type;
        }

        /**
         * Gets the function specification associated with this tool.
         *
         * @return the {@link Function} describing the tool's function, or `null` if not set
         */
        public Function getFunction() {
            return function;
        }

        /**
         * Set the function specification associated with this tool.
         *
         * @param function the function specification to assign to this tool, or {@code null} to clear it
         */
        public void setFunction(Function function) {
            this.function = function;
        }
    }

    /**
     * 函数定义模型
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Function {
        private String name;
        private String description;
        private Map<String, Object> parameters;

        /**
 * Constructs a new, empty Function instance.
 *
 * All fields start unset and may be populated via setters.
 */
public Function() {}

        /**
         * Constructs a Function specification with the given name, description, and parameters.
         *
         * @param name        the function's identifier
         * @param description a human-readable description of the function's purpose
         * @param parameters  a map of parameter names to their definitions or values
         */
        public Function(String name, String description, Map<String, Object> parameters) {
            this.name = name;
            this.description = description;
            this.parameters = parameters;
        }

        /**
         * Gets the function's name.
         *
         * @return the function's name, or {@code null} if not set
         */
        public String getName() {
            return name;
        }

        /**
         * Sets the function's name.
         *
         * @param name the name to assign to the function
         */
        public void setName(String name) {
            this.name = name;
        }

        /**
         * Gets the function's description.
         *
         * @return the function description, or null if not set
         */
        public String getDescription() {
            return description;
        }

        /**
         * Sets the human-readable description of the function.
         *
         * @param description a human-readable description of the function's purpose
         */
        public void setDescription(String description) {
            this.description = description;
        }

        /**
         * Retrieves the function's parameter map.
         *
         * @return the parameters map mapping parameter names to their values, or `null` if no parameters are defined
         */
        public Map<String, Object> getParameters() {
            return parameters;
        }

        /**
         * Set the function's parameters map.
         *
         * @param parameters a map of parameter names to their definitions or values (structure depends on the function's schema)
         */
        public void setParameters(Map<String, Object> parameters) {
            this.parameters = parameters;
        }
    }

    /**
     * 工具调用模型
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ToolCall {
        private String id;
        private String type;
        private Function function;

        /**
         * Gets the response identifier.
         *
         * @return the response identifier
         */
        public String getId() {
            return id;
        }

        /**
         * Set the tool call identifier.
         *
         * @param id the identifier for this tool call
         */
        public void setId(String id) {
            this.id = id;
        }

        /**
         * Gets the tool's type identifier.
         *
         * @return the tool type
         */
        public String getType() {
            return type;
        }

        /**
         * Sets the tool's type.
         *
         * @param type the type identifier for the tool
         */
        public void setType(String type) {
            this.type = type;
        }

        /**
         * Gets the function specification associated with this tool.
         *
         * @return the {@link Function} describing the tool's function, or `null` if not set
         */
        public Function getFunction() {
            return function;
        }

        /**
         * Set the function specification associated with this tool.
         *
         * @param function the function specification to assign to this tool, or {@code null} to clear it
         */
        public void setFunction(Function function) {
            this.function = function;
        }
    }

    /**
     * 选择模型
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Choice {
        private Integer index;
        private Message message;
        @JsonProperty("finish_reason")
        private String finishReason;

        /**
         * The choice's index within the response choices.
         *
         * @return the index of this choice, or null if not set
         */
        public Integer getIndex() {
            return index;
        }

        /**
         * Set the index of this choice within the response's choices list.
         *
         * @param index the position of this choice within the response's choices list, or {@code null} if unspecified
         */
        public void setIndex(Integer index) {
            this.index = index;
        }

        /**
         * Gets the message associated with this choice.
         *
         * @return the message for this choice, or null if not set
         */
        public Message getMessage() {
            return message;
        }

        /**
         * Sets the message for this choice.
         *
         * @param message the Message to associate with the choice
         */
        public void setMessage(Message message) {
            this.message = message;
        }

        /**
         * Gets the finish reason for this choice.
         *
         * @return the finish reason string describing why generation finished, or {@code null} if unspecified
         */
        public String getFinishReason() {
            return finishReason;
        }

        /**
         * Sets the reason why the choice finished.
         *
         * @param finishReason the finish reason
         */
        public void setFinishReason(String finishReason) {
            this.finishReason = finishReason;
        }
    }

    /**
     * 使用量模型
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Usage {
        @JsonProperty("prompt_tokens")
        private Integer promptTokens;
        @JsonProperty("completion_tokens")
        private Integer completionTokens;
        @JsonProperty("total_tokens")
        private Integer totalTokens;

        /**
         * Gets the number of tokens consumed by the prompt.
         *
         * @return the prompt token count, or {@code null} if not set
         */
        public Integer getPromptTokens() {
            return promptTokens;
        }

        /**
         * Set the number of tokens consumed by the prompt.
         *
         * @param promptTokens the count of prompt tokens, or {@code null} if unknown
         */
        public void setPromptTokens(Integer promptTokens) {
            this.promptTokens = promptTokens;
        }

        /**
         * Gets the number of tokens consumed by the response completion.
         *
         * @return the completion token count, or {@code null} if not available.
         */
        public Integer getCompletionTokens() {
            return completionTokens;
        }

        /**
         * Sets the number of tokens used by the completion portion of the response.
         *
         * @param completionTokens the count of completion tokens, or `null` if unspecified
         */
        public void setCompletionTokens(Integer completionTokens) {
            this.completionTokens = completionTokens;
        }

        /**
         * Provides the total number of tokens consumed by the prompt and completion.
         *
         * @return the total number of tokens consumed by the prompt and completion, or null if not set
         */
        public Integer getTotalTokens() {
            return totalTokens;
        }

        /**
         * Sets the total number of tokens consumed (prompt + completion) according to usage metrics.
         *
         * @param totalTokens the total token count
         */
        public void setTotalTokens(Integer totalTokens) {
            this.totalTokens = totalTokens;
        }
    }
}