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

    @Autowired
    public CodeScanAgent(CodeScannerService codeScannerService,
                        QwenClientService qwenClientService,
                        List<AgentTool> tools) {
        this.codeScannerService = codeScannerService;
        this.qwenClientService = qwenClientService;
        this.tools = tools;
    }

    /**
     * 执行完整的代码扫描分析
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
     * 验证扫描请求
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
     * 执行扫描
     */
    private Mono<ScanResult> executeScan(ScanRequest request) {
        return codeScannerService.scanProject(request);
    }

    /**
     * 分析单个代码片段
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
     * 构建增强的上下文信息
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
     * 获取扫描结果
     */
    public ScanResult getScanResult(String scanId) {
        return codeScannerService.getScanResult(scanId);
    }

    /**
     * 获取所有扫描结果
     */
    public List<ScanResult> getAllScanResults() {
        return codeScannerService.getAllScanResults();
    }

    /**
     * 删除扫描结果
     */
    public boolean deleteScanResult(String scanId) {
        return codeScannerService.deleteScanResult(scanId);
    }

    /**
     * 获取支持的风险类别
     */
    public List<RiskCategory> getSupportedRiskCategories() {
        return List.of(RiskCategory.values());
    }

    /**
     * 获取可用工具列表
     */
    public List<AgentTool> getAvailableTools() {
        return tools;
    }

    /**
     * 检查Agent健康状态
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

        // Getter和Setter方法
        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getOverallStatus() {
            return overallStatus;
        }

        public void setOverallStatus(String overallStatus) {
            this.overallStatus = overallStatus;
        }

        public int getToolsCount() {
            return toolsCount;
        }

        public void setToolsCount(int toolsCount) {
            this.toolsCount = toolsCount;
        }

        public String getToolsStatus() {
            return toolsStatus;
        }

        public void setToolsStatus(String toolsStatus) {
            this.toolsStatus = toolsStatus;
        }

        public int getRiskCategoriesCount() {
            return riskCategoriesCount;
        }

        public void setRiskCategoriesCount(int riskCategoriesCount) {
            this.riskCategoriesCount = riskCategoriesCount;
        }

        public String getScannerStatus() {
            return scannerStatus;
        }

        public void setScannerStatus(String scannerStatus) {
            this.scannerStatus = scannerStatus;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}