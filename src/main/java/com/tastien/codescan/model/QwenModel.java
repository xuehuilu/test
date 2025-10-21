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
 * Constructs an empty QwenRequest instance.
 */
public QwenRequest() {}

        /**
         * Creates a QwenRequest with the specified model and conversation messages.
         *
         * @param model the model identifier to use for the request
         * @param messages the list of conversation messages included in the request
         */
        public QwenRequest(String model, List<Message> messages) {
            this.model = model;
            this.messages = messages;
        }

        /**
         * Get the model identifier associated with this request.
         *
         * @return the model identifier string, or null if not set
         */
        public String getModel() {
            return model;
        }

        /**
         * Set the model identifier for the request.
         *
         * @param model the model identifier to use
         */
        public void setModel(String model) {
            this.model = model;
        }

        /**
         * Gets the messages included in the request.
         *
         * @return the list of messages, or {@code null} if none are set
         */
        public List<Message> getMessages() {
            return messages;
        }

        /**
         * Set the conversation messages included in the request.
         *
         * @param messages the list of Message objects representing the conversation; may be null to omit messages
         */
        public void setMessages(List<Message> messages) {
            this.messages = messages;
        }

        /**
         * Gets the list of tools associated with this request.
         *
         * @return the list of configured tools, or {@code null} if not set
         */
        public List<Tool> getTools() {
            return tools;
        }

        /**
         * Sets the list of tools available for the request.
         *
         * @param tools the list of Tool definitions to include; may be null to clear the tools
         */
        public void setTools(List<Tool> tools) {
            this.tools = tools;
        }

        /**
         * Gets the selected tool choice identifier.
         *
         * @return the tool choice string, or null if not set
         */
        public String getToolChoice() {
            return toolChoice;
        }

        /**
         * Sets the chosen tool identifier to be included in the request payload.
         *
         * @param toolChoice the tool choice string to serialize as the JSON property "tool_choice"
         */
        public void setToolChoice(String toolChoice) {
            this.toolChoice = toolChoice;
        }

        /**
         * Gets the sampling temperature used to control randomness in generation.
         *
         * @return the temperature value, or {@code null} if not set
         */
        public Double getTemperature() {
            return temperature;
        }

        /**
         * Set the sampling temperature for the request, controlling the randomness of the model's output.
         *
         * @param temperature the sampling temperature (>= 0); higher values produce more diverse, random outputs while lower values make outputs more deterministic
         */
        public void setTemperature(Double temperature) {
            this.temperature = temperature;
        }

        /**
         * Gets the maximum number of tokens to generate for the completion.
         *
         * @return the maximum number of tokens, or `null` if not specified
         */
        public Integer getMaxTokens() {
            return maxTokens;
        }

        /**
         * Set the maximum number of tokens to generate for the response.
         *
         * @param maxTokens the maximum number of tokens for the generated completion; may be null to unset any explicit limit
         */
        public void setMaxTokens(Integer maxTokens) {
            this.maxTokens = maxTokens;
        }

        /**
         * Gets the stream flag indicating whether streaming is enabled.
         *
         * @return the stream flag (`true` if streaming is enabled, `false` if disabled), or `null` if not set
         */
        public Boolean getStream() {
            return stream;
        }

        /**
         * Configure whether the request should return streaming responses.
         *
         * @param stream `true` to enable streaming responses, `false` to disable; `null` to leave unset (use default behavior)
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
         * Gets the unique identifier of the response.
         *
         * @return the response id, or {@code null} if not set
         */
        public String getId() {
            return id;
        }

        /**
         * Sets the response identifier.
         *
         * @param id the unique identifier for the response
         */
        public void setId(String id) {
            this.id = id;
        }

        /**
         * Gets the response's object identifier (typically the object type).
         *
         * @return the object identifier from the response
         */
        public String getObject() {
            return object;
        }

        /**
         * Sets the response object's type identifier.
         *
         * @param object the type/name of the returned resource (for example, "chat.completion")
         */
        public void setObject(String object) {
            this.object = object;
        }

        /**
         * The creation timestamp of the response.
         *
         * @return the creation time as seconds since the Unix epoch, or `null` if not set
         */
        public Long getCreated() {
            return created;
        }

        /**
         * Set the response creation timestamp in seconds since the Unix epoch.
         *
         * @param created the creation time of the response (seconds since Unix epoch)
         */
        public void setCreated(Long created) {
            this.created = created;
        }

        /**
         * Get the model identifier associated with this request.
         *
         * @return the model identifier string, or null if not set
         */
        public String getModel() {
            return model;
        }

        /**
         * Set the model identifier for the request.
         *
         * @param model the model identifier to use
         */
        public void setModel(String model) {
            this.model = model;
        }

        /**
         * Gets the list of response choices.
         *
         * @return the list of choices, or {@code null} if none are present
         */
        public List<Choice> getChoices() {
            return choices;
        }

        /**
         * Set the list of response choices.
         *
         * @param choices the list of Choice objects to assign; may be null to clear existing choices
         */
        public void setChoices(List<Choice> choices) {
            this.choices = choices;
        }

        /**
         * Get usage statistics for the API response.
         *
         * @return the Usage object containing prompt, completion, and total token counts, or `null` if not present.
         */
        public Usage getUsage() {
            return usage;
        }

        /**
         * Sets the usage statistics for this response.
         *
         * @param usage the Usage object containing prompt, completion, and total token counts; may be null to clear usage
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
 *
 * <p>Intended for JSON deserialization and framework usage.</p>
 */
public Message() {}

        /**
         * Creates a Message with the specified role and content.
         *
         * @param role    the sender role for the message (e.g., "user", "assistant", or "system")
         * @param content the textual content of the message
         */
        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }

        /**
         * The role of the message sender (for example "user", "assistant", or "system").
         *
         * @return the message role string, or null if not set
         */
        public String getRole() {
            return role;
        }

        /**
         * Sets the role of the message (for example "system", "user", or "assistant").
         *
         * @param role the role label for the message
         */
        public void setRole(String role) {
            this.role = role;
        }

        /**
         * The message content.
         *
         * @return the message content text, or null if not set
         */
        public String getContent() {
            return content;
        }

        /**
         * Sets the message content.
         *
         * @param content the textual content of the message
         */
        public void setContent(String content) {
            this.content = content;
        }

        /**
         * Get the list of tool invocation events attached to this message.
         *
         * @return the list of ToolCall objects associated with the message, or {@code null} if not set
         */
        public List<ToolCall> getToolCalls() {
            return toolCalls;
        }

        /**
         * Set the tool call events associated with this message.
         *
         * @param toolCalls the list of ToolCall objects to associate with the message; may be null to clear the value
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
 * Creates an empty Tool instance.
 */
public Tool() {}

        /**
         * Creates a Tool with the specified type and function metadata.
         *
         * @param type     a string identifying the tool's type
         * @param function metadata describing the tool's callable interface
         */
        public Tool(String type, Function function) {
            this.type = type;
            this.function = function;
        }

        /**
         * Retrieves the type identifier for this object.
         *
         * @return the type identifier, or {@code null} if not set
         */
        public String getType() {
            return type;
        }

        /**
         * Sets the tool's type.
         *
         * @param type the type of the tool
         */
        public void setType(String type) {
            this.type = type;
        }

        /**
         * The Function metadata associated with this tool.
         *
         * @return the Function describing the tool, or {@code null} if not set
         */
        public Function getFunction() {
            return function;
        }

        /**
         * Set the function metadata associated with this tool.
         *
         * @param function the Function object describing the tool's name, description, and parameters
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
 * Creates an empty Function instance representing a tool's metadata.
 */
public Function() {}

        /**
         * Create a Function descriptor with a name, human-readable description, and parameter schema.
         *
         * @param name        the function's identifier
         * @param description a short human-readable description of what the function does
         * @param parameters  a map representing the function's parameter schema or metadata (e.g., parameter names to type/constraint definitions)
         */
        public Function(String name, String description, Map<String, Object> parameters) {
            this.name = name;
            this.description = description;
            this.parameters = parameters;
        }

        /**
         * Get the function's name.
         *
         * @return the function's name, or {@code null} if not set
         */
        public String getName() {
            return name;
        }

        /**
         * Sets the function's name.
         *
         * @param name the function name
         */
        public void setName(String name) {
            this.name = name;
        }

        /**
         * Gets the function's description.
         *
         * @return the description of the function, or null if not set
         */
        public String getDescription() {
            return description;
        }

        /**
         * Sets the human-readable description of the function.
         *
         * @param description the description text for the function
         */
        public void setDescription(String description) {
            this.description = description;
        }

        /**
         * Returns the function's parameters map describing each parameter's schema.
         *
         * @return the map where keys are parameter names and values are parameter schema objects
         */
        public Map<String, Object> getParameters() {
            return parameters;
        }

        /**
         * Sets the function's parameters map.
         *
         * @param parameters a map of parameter names to parameter schemas or values; may be {@code null} to clear parameters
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
         * Gets the unique identifier of the response.
         *
         * @return the response id, or {@code null} if not set
         */
        public String getId() {
            return id;
        }

        /**
         * Sets the response identifier.
         *
         * @param id the unique identifier for the response
         */
        public void setId(String id) {
            this.id = id;
        }

        /**
         * Retrieves the type identifier for this object.
         *
         * @return the type identifier, or {@code null} if not set
         */
        public String getType() {
            return type;
        }

        /**
         * Sets the tool's type.
         *
         * @param type the type of the tool
         */
        public void setType(String type) {
            this.type = type;
        }

        /**
         * The Function metadata associated with this tool.
         *
         * @return the Function describing the tool, or {@code null} if not set
         */
        public Function getFunction() {
            return function;
        }

        /**
         * Set the function metadata associated with this tool.
         *
         * @param function the Function object describing the tool's name, description, and parameters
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

        / **
         * The position of this choice within the response choices list.
         *
         * @return the choice index, or null if not set
         * /
        public Integer getIndex() {
            return index;
        }

        /**
         * Sets the position of this choice within the response's choices list.
         *
         * @param index the position of the choice in the response's choices list; may be null
         */
        public void setIndex(Integer index) {
            this.index = index;
        }

        /**
         * Gets the choice's message.
         *
         * @return the message for this choice, or null if not set
         */
        public Message getMessage() {
            return message;
        }

        /**
         * Set the message associated with this choice.
         *
         * @param message the message to associate with this choice
         */
        public void setMessage(Message message) {
            this.message = message;
        }

        /**
         * The reason the model finished generating this choice.
         *
         * @return the finish reason string, or null if not set
         */
        public String getFinishReason() {
            return finishReason;
        }

        /**
         * Set the reason why this choice finished.
         *
         * @param finishReason the finish reason for this choice (for example, "stop" or "length")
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
         * @return the prompt token count, or {@code null} if not available
         */
        public Integer getPromptTokens() {
            return promptTokens;
        }

        /**
         * Sets the number of tokens consumed by the prompt.
         *
         * @param promptTokens the number of prompt tokens, or {@code null} to unset
         */
        public void setPromptTokens(Integer promptTokens) {
            this.promptTokens = promptTokens;
        }

        /**
         * The number of tokens produced by the model for the completion portion of the response.
         *
         * @return the completion token count, or {@code null} if not set
         */
        public Integer getCompletionTokens() {
            return completionTokens;
        }

        /**
         * Set the number of tokens consumed by the completion portion of the request.
         *
         * @param completionTokens the number of completion tokens; may be null
         */
        public void setCompletionTokens(Integer completionTokens) {
            this.completionTokens = completionTokens;
        }

        /**
         * Gets the total number of tokens used by the API call.
         *
         * @return the total number of tokens (prompt + completion), or {@code null} if not set
         */
        public Integer getTotalTokens() {
            return totalTokens;
        }

        /**
         * Sets the total number of tokens consumed by the API call.
         *
         * @param totalTokens the combined count of prompt and completion tokens
         */
        public void setTotalTokens(Integer totalTokens) {
            this.totalTokens = totalTokens;
        }
    }
}