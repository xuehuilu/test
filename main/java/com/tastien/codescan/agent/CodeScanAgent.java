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
     * Creates a CodeScanAgent using the provided scanner and AI client services and the list of available tools.
     *
     * @param tools the list of available AgentTool instances to be exposed by the agent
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
     * Performs a full code scan for the given scan request by validating the request and executing the scan.
     *
     * @param request the scan request containing the project path and optional scan configuration; defaults are applied for missing depth or timeout values
     * @return the ScanResult containing the scan identifier, discovered risk items, and related metadata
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
     * Validate and enrich a ScanRequest by ensuring required fields and applying default settings.
     *
     * Performs the following validations and enrichments:
     * - Verifies that `projectPath` is present and not empty.
     * - If `depthConfig` is null, sets a default ScanDepthConfig with maxCallerDepth=3, maxCalleeDepth=3, and enableConfigScan=true.
     * - If `timeoutMinutes` is less than or equal to 0, sets it to 30.
     *
     * @param request the scan request to validate and enrich
     * @return the validated and possibly modified ScanRequest
     * @throws IllegalArgumentException if `projectPath` is null or empty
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
     * Performs a code scan for the provided scan request.
     *
     * @param request the scan request containing the project path and scan configuration
     * @return the scan result containing findings and metadata
     */
    private Mono<ScanResult> executeScan(ScanRequest request) {
        return codeScannerService.scanProject(request);
    }

    /**
     * Analyze a code snippet for reliability using the Qwen analysis service.
     *
     * @param codeSnippet the source code to analyze
     * @param filePath    optional file path to include in the analysis context
     * @param context     additional contextual information to include in the analysis
     * @return            the analysis result as a string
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
     * Build a textual context that includes the file path, provided contextual information, and a list of available tools.
     *
     * @param filePath the file system path of the code file to include; may be null
     * @param context  additional context or notes to include; may be null or empty
     * @return a single string containing the assembled context. When present, the file path is prefixed with "文件路径: ",
     *         the context is prefixed with "上下文信息:\n", and the available tools are listed as "可用工具: name(description), " followed by a newline.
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
     * Retrieve the scan result for a given scan identifier.
     *
     * @param scanId the identifier of the scan to retrieve
     * @return the ScanResult corresponding to the provided scanId, or null if no result is found
     */
    public ScanResult getScanResult(String scanId) {
        return codeScannerService.getScanResult(scanId);
    }

    /**
     * Retrieves all stored scan results.
     *
     * @return a list containing every ScanResult recorded by the scanner
     */
    public List<ScanResult> getAllScanResults() {
        return codeScannerService.getAllScanResults();
    }

    /**
     * Delete a scan result by its identifier.
     *
     * @param scanId the identifier of the scan result to delete
     * @return `true` if the scan result was deleted successfully, `false` otherwise
     */
    public boolean deleteScanResult(String scanId) {
        return codeScannerService.deleteScanResult(scanId);
    }

    /**
     * Provide the list of supported risk categories.
     *
     * @return a list containing all `RiskCategory` enum values
     */
    public List<RiskCategory> getSupportedRiskCategories() {
        return List.of(RiskCategory.values());
    }

    /**
     * Provides the list of available agent tools.
     *
     * @return the list of available {@link AgentTool} instances
     */
    public List<AgentTool> getAvailableTools() {
        return tools;
    }

    /**
     * Perform a lightweight health check of the agent and its components.
     *
     * Populates an AgentHealthStatus with a timestamp, component counts and statuses (tools, risk categories, scanner),
     * an overall status, and an error message if a failure occurred during the check.
     *
     * @return an AgentHealthStatus containing the health snapshot and any error message when unhealthy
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
         * Timestamp when the health snapshot was created.
         *
         * @return the health snapshot timestamp
         */
        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        /**
         * Sets the timestamp of the health status snapshot.
         *
         * @param timestamp the time to record for when the health snapshot was taken
         */
        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }

        /**
         * Gets the current health status.
         *
         * @return the health status string, for example "HEALTHY" or "UNHEALTHY"
         */
        public String getStatus() {
            return status;
        }

        /**
         * Sets the health status label for this AgentHealthStatus.
         *
         * @param status the new status label (for example, "HEALTHY" or "UNHEALTHY")
         */
        public void setStatus(String status) {
            this.status = status;
        }

        /**
         * Overall health status of the agent.
         *
         * @return the overall status, e.g. "HEALTHY" or "UNHEALTHY"
         */
        public String getOverallStatus() {
            return overallStatus;
        }

        /**
         * Sets the overall health status of the agent.
         *
         * @param overallStatus a human-readable status such as "HEALTHY" or "UNHEALTHY"
         */
        public void setOverallStatus(String overallStatus) {
            this.overallStatus = overallStatus;
        }

        /**
         * Number of configured agent tools.
         *
         * @return the number of configured agent tools
         */
        public int getToolsCount() {
            return toolsCount;
        }

        public void setToolsCount(int toolsCount) {
            this.toolsCount = toolsCount;
        }

        /**
         * Gets the current availability status of the agent's tools.
         *
         * @return the availability status string for tools (for example "AVAILABLE" or "UNHEALTHY")
         */
        public String getToolsStatus() {
            return toolsStatus;
        }

        /**
         * Sets a human-readable status describing the availability of the agent's tools.
         *
         * @param toolsStatus a short status string (e.g. "AVAILABLE", "UNHEALTHY"); may be null
         */
        public void setToolsStatus(String toolsStatus) {
            this.toolsStatus = toolsStatus;
        }

        /**
         * Number of supported risk categories known to the agent.
         *
         * @return the count of risk categories
         */
        public int getRiskCategoriesCount() {
            return riskCategoriesCount;
        }

        /**
         * Sets the number of supported risk categories reported in the health status.
         *
         * @param riskCategoriesCount the count of supported risk categories
         */
        public void setRiskCategoriesCount(int riskCategoriesCount) {
            this.riskCategoriesCount = riskCategoriesCount;
        }

        /**
         * Gets the scanner's current status.
         *
         * @return the current scanner status
         */
        public String getScannerStatus() {
            return scannerStatus;
        }

        /**
         * Sets the human-readable status of the scanner.
         *
         * @param scannerStatus a brief status label for the scanner (for example "READY" or "UNHEALTHY")
         */
        public void setScannerStatus(String scannerStatus) {
            this.scannerStatus = scannerStatus;
        }

        /**
         * The detailed error message recorded when the health check encountered an error.
         *
         * @return the error message, or {@code null} if no error was recorded
         */
        public String getErrorMessage() {
            return errorMessage;
        }

        /**
         * Sets the error message describing a failure observed during the health check.
         *
         * @param errorMessage the error message to record, or {@code null} to clear it
         */
        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}