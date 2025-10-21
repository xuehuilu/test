package com.tastien.codescan.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tastien.codescan.model.QwenModel.*;
import com.tastien.codescan.tool.AgentTool;
import com.tastien.codescan.tool.ToolParameters;
import com.tastien.codescan.tool.ToolResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.*;

/**
 * Qwen3-32B模型调用客户端
 */
@Service
public class QwenClientService {
    
    private static final Logger logger = LoggerFactory.getLogger(QwenClientService.class);
    
    @Value("${qwen.api.url:https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation}")
    private String apiUrl;
    
    @Value("${qwen.api.key:}")
    private String apiKey;
    
    @Value("${qwen.model:qwen-max}")
    private String modelName;
    
    @Value("${qwen.timeout:60}")
    private int timeoutSeconds;
    
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final List<AgentTool> tools;

    /**
     * Creates a QwenClientService configured with the provided tools and ObjectMapper and initializes an internal WebClient
     * that sends JSON and allows up to 10 MB in-memory payloads.
     *
     * @param tools         list of AgentTool implementations available for model-invoked tool execution
     * @param objectMapper  Jackson ObjectMapper used for JSON serialization/deserialization
     */
    public QwenClientService(List<AgentTool> tools, ObjectMapper objectMapper) {
        this.tools = tools;
        this.objectMapper = objectMapper;
        this.webClient = WebClient.builder()
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024)) // 10MB
            .build();
    }

    /**
     * Produce a reliability analysis report for the given Java code snippet.
     *
     * Builds system and user prompts, assembles a Qwen request (including tool definitions and generation settings),
     * invokes the Qwen API, and processes the model's response (including executing any requested tools and continuing
     * the conversation if tool results are returned).
     *
     * @param codeSnippet the Java source code to analyze
     * @param context optional contextual information to include with the analysis (may be null or empty)
     * @return the model-generated analysis text, or a default informative message if no valid result is produced
     */
    public Mono<String> analyzeCodeReliability(String codeSnippet, String context) {
        String systemPrompt = buildSystemPrompt();
        String userPrompt = buildUserPrompt(codeSnippet, context);
        
        List<Message> messages = Arrays.asList(
            new Message("system", systemPrompt),
            new Message("user", userPrompt)
        );
        
        QwenRequest request = new QwenRequest(modelName, messages);
        request.setTools(buildToolDefinitions());
        request.setToolChoice("auto");
        request.setTemperature(0.1);
        request.setMaxTokens(4000);
        
        return callQwenAPI(request)
            .flatMap(this::processResponse);
    }

    /**
         * Builds the system prompt that instructs the model on Java reliability analysis.
         *
         * The prompt enumerates reliability risk categories to consider and specifies the required
         * analysis output fields (identified risks, severity, locations/code snippets, fixes, and confidence).
         *
         * @return the composed system prompt string for the model
         */
    private String buildSystemPrompt() {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个专业的Java代码可靠性分析专家。请分析给定的代码片段，识别可能存在的可靠性风险。\n\n");
        prompt.append("你需要关注以下风险类别：\n");
        prompt.append("1. 运行时异常处理 - 代码对运行时异常的捕获与处理不完整\n");
        prompt.append("2. 服务降级与依赖容错 - 对关键外部依赖的确定性故障无降级方案\n");
        prompt.append("3. 超时与重试机制 - 对外部依赖的调用缺少合理的超时设置和重试策略\n");
        prompt.append("4. 隔离设计与熔断 - 无资源隔离导致局部问题耗尽全局资源\n");
        prompt.append("5. 资源生命周期管理 - 存在内存泄漏或系统资源未被正确释放\n");
        prompt.append("6. 并发与锁机制 - 共享数据缺少并发保护或不合理的锁使用\n");
        prompt.append("7. 数据存储交互性能 - 存在低效的数据访问模式\n");
        prompt.append("8. 缓存使用模式 - 存在缓存穿透、击穿、雪崩等问题\n");
        prompt.append("9. 消息队列交互模式 - 发送的消息体过大等问题\n");
        prompt.append("10. 算法与业务逻辑效率 - 核心代码路径中存在高时间复杂度算法\n");
        prompt.append("11. 数据操作原子性与事务 - 多步写操作未被包裹在事务中\n");
        prompt.append("12. 分布式一致性与幂等性 - 缺乏幂等性设计\n");
        prompt.append("13. 敏感信息处理与防护 - 敏感数据明文记录或传输\n");
        prompt.append("14. 输入校验与注入防护 - 未对用户输入进行充分校验\n\n");
        
        prompt.append("如果需要获取更多上下文信息（如调用栈或配置信息），请使用提供的工具。\n");
        prompt.append("分析结果应该包含：\n");
        prompt.append("- 识别的风险类别和具体问题\n");
        prompt.append("- 风险级别（高/中/低）\n");
        prompt.append("- 问题的具体位置和代码片段\n");
        prompt.append("- 修复建议\n");
        prompt.append("- 置信度评估\n\n");
        
        return prompt.toString();
    }

    /**
     * Builds the user prompt that asks the model to analyze a Java code snippet for reliability risks.
     *
     * @param codeSnippet the Java code to be analyzed; inserted into the prompt as a fenced code block
     * @param context optional additional context or requirements to include in the prompt; may be null or empty
     * @return the composed prompt string to send to the model
     */
    private String buildUserPrompt(String codeSnippet, String context) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请分析以下Java代码的可靠性风险：\n\n");
        prompt.append("代码片段：\n");
        prompt.append("```java\n");
        prompt.append(codeSnippet);
        prompt.append("\n```\n\n");
        
        if (context != null && !context.trim().isEmpty()) {
            prompt.append("上下文信息：\n");
            prompt.append(context);
            prompt.append("\n\n");
        }
        
        prompt.append("请详细分析这段代码可能存在的可靠性问题，并提供具体的修复建议。");
        
        return prompt.toString();
    }

    /**
     * Builds Qwen tool definitions from the configured AgentTool instances by parsing each tool's parameters schema.
     *
     * If a tool's parameters schema cannot be parsed, that tool is skipped and a warning is logged.
     *
     * @return a list of Tool definitions suitable for inclusion in a Qwen request, one per successfully parsed AgentTool
     */
    private List<Tool> buildToolDefinitions() {
        List<Tool> toolDefinitions = new ArrayList<>();
        
        for (AgentTool tool : tools) {
            try {
                Map<String, Object> parameters = objectMapper.readValue(
                    tool.getParametersSchema(), 
                    Map.class
                );
                
                Function function = new Function(
                    tool.getName(),
                    tool.getDescription(),
                    parameters
                );
                
                toolDefinitions.add(new Tool("function", function));
                
            } catch (JsonProcessingException e) {
                logger.warn("解析工具参数Schema失败: {}", tool.getName(), e);
            }
        }
        
        return toolDefinitions;
    }

    /**
     * Send the given QwenRequest to the configured Qwen API endpoint and obtain the parsed response.
     *
     * @param request the request payload to send to the Qwen API
     * @return a Mono that emits the QwenResponse from the API, or an error if the HTTP request fails
     */
    private Mono<QwenResponse> callQwenAPI(QwenRequest request) {
        return webClient.post()
            .uri(apiUrl)
            .header("Authorization", "Bearer " + apiKey)
            .bodyValue(request)
            .retrieve()
            .bodyToMono(QwenResponse.class)
            .timeout(Duration.ofSeconds(timeoutSeconds))
            .doOnError(WebClientResponseException.class, ex -> {
                logger.error("Qwen API调用失败，状态码: {}, 响应: {}", 
                    ex.getStatusCode(), ex.getResponseBodyAsString());
            })
            .doOnError(Exception.class, ex -> {
                logger.error("Qwen API调用异常", ex);
            });
    }

    /**
     * Processes a Qwen API response, executing any tool calls requested by the model and returning the resulting analysis text.
     *
     * @param response the QwenResponse received from the API
     * @return the final analysis text produced by the model (or after executing tool calls); if no content is available, a default informational message
     */
    private Mono<String> processResponse(QwenResponse response) {
        if (response.getChoices() == null || response.getChoices().isEmpty()) {
            return Mono.just("没有收到有效的分析结果");
        }
        
        Choice choice = response.getChoices().get(0);
        Message message = choice.getMessage();
        
        // 如果包含工具调用，先执行工具
        if (message.getToolCalls() != null && !message.getToolCalls().isEmpty()) {
            return processToolCalls(message.getToolCalls())
                .flatMap(toolResults -> {
                    // 将工具结果作为新的上下文继续对话
                    return continueConversationWithToolResults(response, toolResults);
                });
        }
        
        // 直接返回分析结果
        return Mono.just(message.getContent() != null ? message.getContent() : "分析完成，但没有具体结果");
    }

    /**
     * Execute the provided tool calls requested by the model and collect their results.
     *
     * For each tool call, this method locates the corresponding AgentTool, converts the
     * provided parameters into the tool's parameter type, and invokes the tool. If a tool
     * is missing or execution fails, a failure ToolResult describing the error is recorded
     * for that tool call ID.
     *
     * @param toolCalls list of tool calls to execute (each identified by its call ID)
     * @return a Mono containing a map from tool call ID to the corresponding ToolResult
     */
    private Mono<Map<String, ToolResult>> processToolCalls(List<ToolCall> toolCalls) {
        Map<String, ToolResult> results = new HashMap<>();
        
        for (ToolCall toolCall : toolCalls) {
            String toolName = toolCall.getFunction().getName();
            Map<String, Object> parameters = toolCall.getFunction().getParameters();
            
            AgentTool tool = findTool(toolName);
            if (tool != null) {
                try {
                    ToolParameters toolParams = parseToolParameters(toolName, parameters);
                    ToolResult result = tool.execute(toolParams);
                    results.put(toolCall.getId(), result);
                } catch (Exception e) {
                    logger.error("执行工具失败: {}", toolName, e);
                    results.put(toolCall.getId(), ToolResult.failure("工具执行失败: " + e.getMessage()));
                }
            } else {
                results.put(toolCall.getId(), ToolResult.failure("找不到工具: " + toolName));
            }
        }
        
        return Mono.just(results);
    }

    /**
     * Finds an AgentTool by its name.
     *
     * @param toolName the exact name of the tool to locate
     * @return the matching AgentTool, or `null` if no tool with that name exists
     */
    private AgentTool findTool(String toolName) {
        return tools.stream()
            .filter(tool -> tool.getName().equals(toolName))
            .findFirst()
            .orElse(null);
    }

    /**
     * Convert a generic parameter map into a typed ToolParameters instance for the specified tool.
     *
     * @param toolName   the tool identifier; supported values are "stack_trace" and "configuration"
     * @param parameters a map of parameter names to values that will be serialized and deserialized into the target parameter class
     * @return           a ToolParameters instance of the appropriate subtype for the given tool
     * @throws JsonProcessingException if serialization or deserialization of the parameters fails
     * @throws IllegalArgumentException if the provided toolName is not recognized
     */
    private ToolParameters parseToolParameters(String toolName, Map<String, Object> parameters) 
            throws JsonProcessingException {
        String json = objectMapper.writeValueAsString(parameters);
        
        switch (toolName) {
            case "stack_trace":
                return objectMapper.readValue(json, 
                    com.tastien.codescan.tool.StackTraceParameters.class);
            case "configuration":
                return objectMapper.readValue(json, 
                    com.tastien.codescan.tool.ConfigurationParameters.class);
            default:
                throw new IllegalArgumentException("未知的工具类型: " + toolName);
        }
    }

    /**
     * Continue the model conversation by supplying results from executed tools and obtain the follow-up analysis.
     *
     * @param originalResponse the original Qwen API response that triggered tool execution (may provide context)
     * @param toolResults a map of tool call IDs to their execution results to include in the follow-up prompt
     * @return the model's continued analysis text, or the default message "分析完成，但没有具体结果" if the response contains no content
     */
    private Mono<String> continueConversationWithToolResults(QwenResponse originalResponse, 
                                                             Map<String, ToolResult> toolResults) {
        // 构建包含工具结果的新消息
        StringBuilder toolResultContent = new StringBuilder();
        toolResultContent.append("工具调用结果：\n");
        
        for (Map.Entry<String, ToolResult> entry : toolResults.entrySet()) {
            ToolResult result = entry.getValue();
            toolResultContent.append("工具ID: ").append(entry.getKey()).append("\n");
            if (result.isSuccess()) {
                toolResultContent.append("结果: ").append(result.getData()).append("\n");
            } else {
                toolResultContent.append("错误: ").append(result.getErrorMessage()).append("\n");
            }
            toolResultContent.append("\n");
        }
        
        toolResultContent.append("请基于以上工具调用结果，继续完成代码可靠性分析。");
        
        List<Message> messages = Arrays.asList(
            new Message("system", buildSystemPrompt()),
            new Message("assistant", "我需要使用工具获取更多信息来完成分析。"),
            new Message("user", toolResultContent.toString())
        );
        
        QwenRequest request = new QwenRequest(modelName, messages);
        request.setTemperature(0.1);
        request.setMaxTokens(4000);
        
        return callQwenAPI(request)
            .map(response -> {
                if (response.getChoices() != null && !response.getChoices().isEmpty()) {
                    return response.getChoices().get(0).getMessage().getContent();
                }
                return "分析完成，但没有具体结果";
            });
    }
}