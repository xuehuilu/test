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

    /**
     * Create a CodeScanController backed by the provided CodeScanAgent.
     */
    @Autowired
    public CodeScanController(CodeScanAgent codeScanAgent) {
        this.codeScanAgent = codeScanAgent;
    }

    /**
     * Starts a code scan for the provided scan request.
     *
     * @param request the scan request containing the projectPath and related scan configuration
     * @return a ResponseEntity whose body is a Map with:
     *         - "success": `true` on successful start, `false` on error
     *         - "message": a human-readable status or error message
     *         - on success: "scanId" (scan identifier) and "scanResult" (scan details)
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
     * Retrieve the scan result for the given scan identifier.
     *
     * @param scanId the identifier of the scan to retrieve
     * @return 200 OK with a map containing `"success" = true` and `"scanResult"` when found;
     *         404 Not Found with a map containing `"success" = false` and `"message"` when not found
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
     * Retrieve all stored scan results.
     *
     * @return a ResponseEntity whose body is a map with keys:
     *         - "success": `true` indicating the request succeeded,
     *         - "scanResults": a list of ScanResult objects,
     *         - "total": the number of scan results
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
     * Deletes the stored scan result identified by the given scan ID.
     *
     * @param scanId the identifier of the scan result to delete
     * @return a response entity containing a success flag and message:
     *         `success: true` and a confirmation message when the scan result was deleted (HTTP 200),
     *         `success: false` when no scan result with the given ID exists (HTTP 404)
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
     * Analyze a single code snippet and produce a structured analysis result.
     *
     * @param request request payload containing the code snippet to analyze, the optional file path, and optional contextual information
     * @return a ResponseEntity whose body is a map: on success the map contains `success` = true and `analysisResult`; on error the map contains `success` = false and `message` with the error details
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
     * Retrieve the supported risk categories.
     *
     * @return a ResponseEntity whose body contains:
     *         - `success`: `true` on successful retrieval,
     *         - `riskCategories`: a list of `RiskCategory` objects,
     *         - `total`: the number of returned risk categories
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
     * Retrieve the list of available scanning tools with basic metadata.
     *
     * @return a map containing `success` (boolean), `tools` (a list of maps each with `name` and `description`), and `total` (the number of available tools)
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
     * Perform a health check of the code scan agent and produce an HTTP response reflecting the result.
     *
     * The response body contains a `success` flag and a `healthStatus` payload when the check succeeds.
     * If the agent's overall status equals `"HEALTHY"`, the HTTP status will be 200 OK; otherwise it will be 503 Service Unavailable.
     * On error, the response body contains `success=false` and a `message`, and the HTTP status is 503 Service Unavailable.
     *
     * @return a ResponseEntity whose body is a map with health information and whose HTTP status reflects overall health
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
     * Handle IllegalArgumentException thrown by controller endpoints and translate it into a 400 Bad Request response.
     *
     * @param ex the IllegalArgumentException that occurred
     * @return a ResponseEntity with a body containing `success` set to `false` and an error `message`; HTTP status 400 Bad Request
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgumentException(IllegalArgumentException ex) {
        logger.warn("参数验证失败", ex);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "参数错误: " + ex.getMessage());
        
        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Handles uncaught exceptions and returns a standardized internal server error response.
     *
     * @param ex the uncaught exception that occurred while processing the request
     * @return a ResponseEntity with HTTP 500 and a JSON body containing `success=false` and an error message
     */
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

        /**
         * Gets the code snippet provided for analysis.
         *
         * @return the code snippet, or {@code null} if not set
         */
        public String getCodeSnippet() {
            return codeSnippet;
        }

        /**
         * Sets the source code snippet to analyze.
         *
         * @param codeSnippet the source code text to be analyzed
         */
        public void setCodeSnippet(String codeSnippet) {
            this.codeSnippet = codeSnippet;
        }

        /**
         * Gets the file path associated with this code analysis request.
         *
         * @return the file path, or {@code null} if not set
         */
        public String getFilePath() {
            return filePath;
        }

        /**
         * Sets the file path associated with the code snippet.
         *
         * @param filePath the file path to associate with the code snippet (e.g., relative or absolute path)
         */
        public void setFilePath(String filePath) {
            this.filePath = filePath;
        }

        /**
         * The analysis context associated with this request.
         *
         * @return the context string, or {@code null} if not set
         */
        public String getContext() {
            return context;
        }

        /**
         * Sets contextual information for the code snippet.
         *
         * @param context contextual information (for example, surrounding code, file/module context, or a brief description)
         */
        public void setContext(String context) {
            this.context = context;
        }
    }
}