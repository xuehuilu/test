package com.tastien.codescan.controller;

import com.tastien.codescan.agent.CodeScanAgent;
import com.tastien.codescan.model.*;
import com.tastien.codescan.tool.AgentTool;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 代码扫描REST API控制器
 */
@RestController
@RequestMapping("/api/v1/code-scan")
@CrossOrigin(origins = "*")
public class CodeScanController {
    
    private static final Logger logger = LoggerFactory.getLogger(CodeScanController.class);
    
    private final CodeScanAgent codeScanAgent;

    @Autowired
    public CodeScanController(CodeScanAgent codeScanAgent) {
        this.codeScanAgent = codeScanAgent;
    }

    /**
     * 启动代码扫描
     */
    @PostMapping("/scan")
    public Mono<ResponseEntity<Map<String, Object>>> startScan(@Valid @RequestBody ScanRequest request) {
        logger.info("接收到扫描请求，项目路径: {}", request.getProjectPath());
        
        return codeScanAgent.performCodeAnalysis(request)
            .map(scanResult -> {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "扫描启动成功");
                response.put("scanId", scanResult.getScanId());
                response.put("scanResult", scanResult);
                
                return ResponseEntity.ok(response);
            })
            .onErrorResume(error -> {
                logger.error("启动扫描失败", error);
                
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "扫描启动失败: " + error.getMessage());
                
                return Mono.just(ResponseEntity.badRequest().body(errorResponse));
            });
    }

    /**
     * 获取扫描结果
     */
    @GetMapping("/scan/{scanId}")
    public ResponseEntity<Map<String, Object>> getScanResult(@PathVariable String scanId) {
        logger.debug("获取扫描结果，扫描ID: {}", scanId);
        
        ScanResult scanResult = codeScanAgent.getScanResult(scanId);
        Map<String, Object> response = new HashMap<>();
        
        if (scanResult != null) {
            response.put("success", true);
            response.put("scanResult", scanResult);
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "找不到指定的扫描结果");
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 获取所有扫描结果
     */
    @GetMapping("/scan")
    public ResponseEntity<Map<String, Object>> getAllScanResults() {
        logger.debug("获取所有扫描结果");
        
        List<ScanResult> scanResults = codeScanAgent.getAllScanResults();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("scanResults", scanResults);
        response.put("total", scanResults.size());
        
        return ResponseEntity.ok(response);
    }

    /**
     * 删除扫描结果
     */
    @DeleteMapping("/scan/{scanId}")
    public ResponseEntity<Map<String, Object>> deleteScanResult(@PathVariable String scanId) {
        logger.info("删除扫描结果，扫描ID: {}", scanId);
        
        boolean deleted = codeScanAgent.deleteScanResult(scanId);
        Map<String, Object> response = new HashMap<>();
        
        if (deleted) {
            response.put("success", true);
            response.put("message", "扫描结果删除成功");
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "找不到指定的扫描结果");
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 分析单个代码片段
     */
    @PostMapping("/analyze")
    public Mono<ResponseEntity<Map<String, Object>>> analyzeCodeSnippet(
            @RequestBody CodeAnalysisRequest request) {
        logger.info("接收到代码片段分析请求");
        
        return codeScanAgent.analyzeCodeSnippet(
                request.getCodeSnippet(), 
                request.getFilePath(), 
                request.getContext())
            .map(analysisResult -> {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("analysisResult", analysisResult);
                
                return ResponseEntity.ok(response);
            })
            .onErrorResume(error -> {
                logger.error("分析代码片段失败", error);
                
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "分析失败: " + error.getMessage());
                
                return Mono.just(ResponseEntity.badRequest().body(errorResponse));
            });
    }

    /**
     * 获取支持的风险类别
     */
    @GetMapping("/risk-categories")
    public ResponseEntity<Map<String, Object>> getRiskCategories() {
        logger.debug("获取支持的风险类别");
        
        List<RiskCategory> riskCategories = codeScanAgent.getSupportedRiskCategories();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("riskCategories", riskCategories);
        response.put("total", riskCategories.size());
        
        return ResponseEntity.ok(response);
    }

    /**
     * 获取可用工具
     */
    @GetMapping("/tools")
    public ResponseEntity<Map<String, Object>> getAvailableTools() {
        logger.debug("获取可用工具");
        
        List<AgentTool> tools = codeScanAgent.getAvailableTools();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("tools", tools.stream().map(tool -> {
            Map<String, Object> toolInfo = new HashMap<>();
            toolInfo.put("name", tool.getName());
            toolInfo.put("description", tool.getDescription());
            return toolInfo;
        }).toList());
        response.put("total", tools.size());
        
        return ResponseEntity.ok(response);
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public Mono<ResponseEntity<Map<String, Object>>> healthCheck() {
        logger.debug("执行健康检查");
        
        return codeScanAgent.checkHealth()
            .map(healthStatus -> {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("healthStatus", healthStatus);
                
                HttpStatus status = "HEALTHY".equals(healthStatus.getOverallStatus()) 
                    ? HttpStatus.OK 
                    : HttpStatus.SERVICE_UNAVAILABLE;
                
                return ResponseEntity.status(status).body(response);
            })
            .onErrorResume(error -> {
                logger.error("健康检查失败", error);
                
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "健康检查失败: " + error.getMessage());
                
                return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(errorResponse));
            });
    }

    /**
     * 全局异常处理
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgumentException(IllegalArgumentException ex) {
        logger.warn("参数验证失败", ex);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "参数错误: " + ex.getMessage());
        
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        logger.error("处理请求时发生未知错误", ex);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "内部服务器错误");
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * 代码分析请求模型
     */
    public static class CodeAnalysisRequest {
        private String codeSnippet;
        private String filePath;
        private String context;

        public String getCodeSnippet() {
            return codeSnippet;
        }

        public void setCodeSnippet(String codeSnippet) {
            this.codeSnippet = codeSnippet;
        }

        public String getFilePath() {
            return filePath;
        }

        public void setFilePath(String filePath) {
            this.filePath = filePath;
        }

        public String getContext() {
            return context;
        }

        public void setContext(String context) {
            this.context = context;
        }
    }
}