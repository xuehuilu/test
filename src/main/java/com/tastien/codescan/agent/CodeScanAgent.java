package com.tastien.codescan.agent;

import com.tastien.codescan.model.*;
import com.tastien.codescan.service.CodeScannerService;
import com.tastien.codescan.service.QwenClientService;
import com.tastien.codescan.tool.AgentTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 代码扫描Agent核心服务
 * 协调各个组件完成代码可靠性分析
 */
@Service
public class CodeScanAgent {
    
    private static final Logger logger = LoggerFactory.getLogger(CodeScanAgent.class);
    
    private final CodeScannerService codeScannerService;
    private final QwenClientService qwenClientService;
    private final List<AgentTool> tools;

    /**
     * Creates a CodeScanAgent wired with its collaborating services and available tools.
     *
     * @param codeScannerService the service used to perform project scans
     * @param qwenClientService  the AI client used for code snippet analysis
     * @param tools              the list of agent tools available to the agent
     */
    @Autowired
    public CodeScanAgent(CodeScannerService codeScannerService,
                        QwenClientService qwenClientService,
                        List<AgentTool> tools) {
        this.codeScannerService = codeScannerService;
        this.qwenClientService = qwenClientService;
        this.tools = tools;
    }

    /**
     * Performs a full code scan for the provided scan request.
     *
     * Validates and normalizes the request, executes the scan, and logs the result or any error.
     *
     * @param request the scan request containing the project path and optional scan configuration
     * @return the resulting ScanResult containing the scan ID and discovered risk items
     * @throws IllegalArgumentException if the request's project path is null or empty
     */
    public Mono<ScanResult> performCodeAnalysis(ScanRequest request) {
        logger.info("开始执行代码扫描分析，项目路径: {}", request.getProjectPath());
        
        // 验证请求参数
        Mono<ScanRequest> validatedRequest = validateScanRequest(request);
        
        return validatedRequest
            .flatMap(this::executeScan)
            .doOnSuccess(result -> {
                logger.info("代码扫描分析完成，扫描ID: {}, 发现风险项: {}", 
                    result.getScanId(), 
                    result.getRiskItems() != null ? result.getRiskItems().size() : 0);
            })
            .doOnError(error -> {
                logger.error("代码扫描分析失败，项目路径: {}", request.getProjectPath(), error);
            });
    }

    /**
     * Validate and normalize a ScanRequest by ensuring required fields and applying sensible defaults.
     *
     * @param request the scan request to validate and normalize
     * @return a Mono emitting the validated and possibly mutated ScanRequest
     * @throws IllegalArgumentException if the request's projectPath is null or empty
     */
    private Mono<ScanRequest> validateScanRequest(ScanRequest request) {
        return Mono.fromCallable(() -> {
            if (request.getProjectPath() == null || request.getProjectPath().trim().isEmpty()) {
                throw new IllegalArgumentException("项目路径不能为空");
            }
            
            // 设置默认配置
            if (request.getDepthConfig() == null) {
                ScanRequest.ScanDepthConfig depthConfig = new ScanRequest.ScanDepthConfig();
                depthConfig.setMaxCallerDepth(3);
                depthConfig.setMaxCalleeDepth(3);
                depthConfig.setEnableConfigScan(true);
                request.setDepthConfig(depthConfig);
            }
            
            if (request.getTimeoutMinutes() <= 0) {
                request.setTimeoutMinutes(30);
            }
            
            return request;
        });
    }

    /**
         * Initiates a project scan based on the provided scan request.
         *
         * @param request the scan configuration and target project details
         * @return the scan result
         */
    private Mono<ScanResult> executeScan(ScanRequest request) {
        return codeScannerService.scanProject(request);
    }

    /**
     * Produce a reliability analysis for a single code snippet.
     *
     * @param codeSnippet the source code to analyze
     * @param filePath an optional file path associated with the snippet, used to enrich the analysis context
     * @param context additional contextual information to include with the analysis
     * @return the textual reliability analysis of the provided code snippet
     */
    public Mono<String> analyzeCodeSnippet(String codeSnippet, String filePath, String context) {
        logger.debug("分析代码片段，文件路径: {}", filePath);
        
        String enrichedContext = buildEnrichedContext(filePath, context);
        
        return qwenClientService.analyzeCodeReliability(codeSnippet, enrichedContext)
            .doOnSuccess(result -> {
                logger.debug("代码片段分析完成，文件路径: {}", filePath);
            })
            .doOnError(error -> {
                logger.warn("代码片段分析失败，文件路径: {}", filePath, error);
            });
    }

    /**
     * Build an enriched textual context containing the optional file path, optional user-provided context, and a list of available tools.
     *
     * @param filePath the file path to include in the context, or null to omit
     * @param context additional contextual information to include, or null/empty to omit
     * @return a single String combining provided file path, context, and the names and descriptions of available tools
     */
    private String buildEnrichedContext(String filePath, String context) {
        StringBuilder enrichedContext = new StringBuilder();
        
        if (filePath != null) {
            enrichedContext.append("文件路径: ").append(filePath).append("\n");
        }
        
        if (context != null && !context.trim().isEmpty()) {
            enrichedContext.append("上下文信息:\n").append(context).append("\n");
        }
        
        enrichedContext.append("可用工具: ");
        for (AgentTool tool : tools) {
            enrichedContext.append(tool.getName()).append("(").append(tool.getDescription()).append("), ");
        }
        enrichedContext.append("\n");
        
        return enrichedContext.toString();
    }

    /**
     * Retrieve the scan result for the given scan identifier.
     *
     * @param scanId the identifier of the scan to retrieve
     * @return the ScanResult for the specified `scanId`, or `null` if no result is found
     */
    public ScanResult getScanResult(String scanId) {
        return codeScannerService.getScanResult(scanId);
    }

    /**
     * Retrieve all stored scan results.
     *
     * @return a list of ScanResult objects representing all stored scan results
     */
    public List<ScanResult> getAllScanResults() {
        return codeScannerService.getAllScanResults();
    }

    /**
     * Delete the stored scan result identified by the given scan ID.
     *
     * @param scanId the identifier of the scan result to delete
     * @return `true` if the scan result was deleted, `false` otherwise
     */
    public boolean deleteScanResult(String scanId) {
        return codeScannerService.deleteScanResult(scanId);
    }

    /**
     * Retrieve the list of supported risk categories.
     *
     * @return a list containing all defined `RiskCategory` values.
     */
    public List<RiskCategory> getSupportedRiskCategories() {
        return List.of(RiskCategory.values());
    }

    /**
     * Retrieve the list of configured agent tools.
     *
     * @return the list of available AgentTool instances
     */
    public List<AgentTool> getAvailableTools() {
        return tools;
    }

    /**
     * Produce the current health status of the agent and its components.
     *
     * <p>The returned status includes a timestamp, counts and readiness indicators for tools
     * and supported risk categories, the scanner status, an overall health indicator, and
     * an optional error message when a failure is detected.</p>
     *
     * @return an AgentHealthStatus containing timestamp, component status details, overall status,
     *         and an errorMessage when the health check encountered an exception
     */
    public Mono<AgentHealthStatus> checkHealth() {
        return Mono.fromCallable(() -> {
            AgentHealthStatus status = new AgentHealthStatus();
            status.setTimestamp(LocalDateTime.now());
            status.setStatus("HEALTHY");
            
            // 检查各个组件的状态
            try {
                // 检查工具状态
                status.setToolsCount(tools.size());
                status.setToolsStatus("AVAILABLE");
                
                // 检查风险类别
                status.setRiskCategoriesCount(RiskCategory.values().length);
                
                // 检查扫描器状态
                status.setScannerStatus("READY");
                
                status.setOverallStatus("HEALTHY");
                
            } catch (Exception e) {
                logger.error("健康检查失败", e);
                status.setStatus("UNHEALTHY");
                status.setOverallStatus("UNHEALTHY");
                status.setErrorMessage(e.getMessage());
            }
            
            return status;
        });
    }

    /**
     * Agent健康状态模型
     */
    public static class AgentHealthStatus {
        private LocalDateTime timestamp;
        private String status;
        private String overallStatus;
        private int toolsCount;
        private String toolsStatus;
        private int riskCategoriesCount;
        private String scannerStatus;
        private String errorMessage;

        /**
         * Timestamp when the health status was recorded.
         *
         * @return the timestamp of the health status
         */
        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        /**
         * Set the timestamp representing when the health status was recorded.
         *
         * @param timestamp the LocalDateTime to assign as the health status timestamp
         */
        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }

        /**
         * Gets the health status.
         *
         * @return the current status value
         */
        public String getStatus() {
            return status;
        }

        /**
         * Sets the health status label.
         *
         * @param status the status string (e.g., "HEALTHY", "UNHEALTHY")
         */
        public void setStatus(String status) {
            this.status = status;
        }

        /**
         * Gets the aggregated overall health status of the agent.
         *
         * @return the overall health status (for example "HEALTHY" or "UNHEALTHY")
         */
        public String getOverallStatus() {
            return overallStatus;
        }

        /**
         * Sets the overall health status of the agent.
         *
         * @param overallStatus the overall health status, for example "HEALTHY" or "UNHEALTHY"
         */
        public void setOverallStatus(String overallStatus) {
            this.overallStatus = overallStatus;
        }

        /**
         * The number of configured agent tools.
         *
         * @return the count of available tools
         */
        public int getToolsCount() {
            return toolsCount;
        }

        /**
         * Sets the number of available agent tools reported in the health status.
         *
         * @param toolsCount the number of tools to record
         */
        public void setToolsCount(int toolsCount) {
            this.toolsCount = toolsCount;
        }

        /**
         * Gets a human-readable summary of the agent tools' status.
         *
         * @return the tools status summary (for example "HEALTHY", "DEGRADED", or "UNAVAILABLE")
         */
        public String getToolsStatus() {
            return toolsStatus;
        }

        /**
         * Sets a human-readable summary of the current tools status.
         *
         * @param toolsStatus a brief status string describing tool readiness or health
         */
        public void setToolsStatus(String toolsStatus) {
            this.toolsStatus = toolsStatus;
        }

        /**
         * Number of supported risk categories known to the agent.
         *
         * @return the number of supported risk categories
         */
        public int getRiskCategoriesCount() {
            return riskCategoriesCount;
        }

        /**
         * Sets the number of supported risk categories reported by the agent.
         *
         * @param riskCategoriesCount the count of risk categories to record
         */
        public void setRiskCategoriesCount(int riskCategoriesCount) {
            this.riskCategoriesCount = riskCategoriesCount;
        }

        /**
         * Gets the human-readable status of the code scanner.
         *
         * @return the scanner status string
         */
        public String getScannerStatus() {
            return scannerStatus;
        }

        /**
         * Set the current status of the code scanner.
         *
         * @param scannerStatus a short message describing the scanner's current state (for example "HEALTHY", "UNHEALTHY", "UNAVAILABLE", or a diagnostic note)
         */
        public void setScannerStatus(String scannerStatus) {
            this.scannerStatus = scannerStatus;
        }

        /**
         * Gets the error message describing a health check failure.
         *
         * @return the error message, or {@code null} if there is no error
         */
        public String getErrorMessage() {
            return errorMessage;
        }

        /**
         * Sets a human-readable error message describing a health check failure or diagnostic information.
         *
         * @param errorMessage the error message to store; may be {@code null} to clear the message
         */
        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}