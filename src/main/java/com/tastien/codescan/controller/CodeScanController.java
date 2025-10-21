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
     * Create a CodeScanController with the provided CodeScanAgent.
     *
     * @param codeScanAgent the agent used to perform code analysis operations and retrieve scan results
     */
    @Autowired
    public CodeScanController(CodeScanAgent codeScanAgent) {
        this.codeScanAgent = codeScanAgent;
    }

    /**
     * Start a code scan for the provided project request.
     *
     * @param request the scan request containing the target project path and scan configuration
     * @return a response entity body map containing operation results:
     *         - on success: `success` = true, `message`, `scanId`, and `scanResult`;
     *         - on failure: `success` = false and `message` describing the error.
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
     * If a result exists, the response contains `success=true` and the `scanResult` and is returned with HTTP 200.
     * If no result is found, the response indicates `success=false` with an error message and HTTP 404 is returned.
     *
     * @param scanId the identifier of the scan to retrieve
     * @return a ResponseEntity containing a map with a `success` flag and either `scanResult` (when found) or `message` (when not found)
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
     * Retrieves all code scan results.
     *
     * @return a ResponseEntity whose body is a map with keys:
     *         - "success": `true`
     *         - "scanResults": the list of ScanResult objects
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
     * Deletes a previously stored scan result by its identifier.
     *
     * If a scan result with the given `scanId` exists it is removed and the response contains
     * a success flag and a confirmation message; if not found the response indicates failure.
     *
     * @param scanId the identifier of the scan result to delete
     * @return a ResponseEntity whose body (when present) is a map containing:
     *         - `"success"`: `true` if the result was deleted, `false` otherwise;
     *         - `"message"`: a human-readable status message; when the scan result is not found the response has no body and a 404 status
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
     * Analyzes a single code snippet and returns the analysis outcome.
     *
     * @param request the request containing the code snippet to analyze, an optional filePath, and optional context
     * @return a ResponseEntity whose body is a map containing `success` and `analysisResult` on success, or `success` and `message` on failure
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
     * Retrieve the list of supported risk categories.
     *
     * @return a ResponseEntity whose body is a map with keys:
     *         "success" (boolean), "riskCategories" (List&lt;RiskCategory&gt;), and "total" (int)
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
     * Retrieve the list of available scanning tools.
     *
     * The response body contains a `success` flag, a `tools` array where each entry is an object
     * with `name` and `description`, and a `total` field with the number of tools.
     *
     * @return a map with keys `success` (boolean), `tools` (List of `{name, description}` objects), and `total` (integer)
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
     * Performs a health check of the scanning service and returns a HTTP response reflecting overall status.
     *
     * On success the response body contains "success" = true and "healthStatus" = the health details;
     * HTTP status is 200 OK when the healthStatus overallStatus equals "HEALTHY", otherwise 503 Service Unavailable.
     *
     * On failure the response body contains "success" = false and "message" describing the error, and the HTTP status is 503 Service Unavailable.
     *
     * @return a ResponseEntity whose body is a map with health information or an error message; HTTP status is 200 when overall status is "HEALTHY", otherwise 503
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
     * Handle IllegalArgumentException by returning a 400 Bad Request response with error details.
     *
     * @param ex the IllegalArgumentException that occurred
     * @return a ResponseEntity whose body is a map containing "success" set to `false` and "message"
     *         with the exception message; the HTTP status is 400 Bad Request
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
     * Handles uncaught exceptions during request processing and produces a 500 Internal Server Error response.
     *
     * @param ex the exception that was thrown
     * @return a ResponseEntity with {"success": false, "message": "内部服务器错误"} and HTTP status 500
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
         * The code snippet provided for analysis.
         *
         * @return the code snippet, or {@code null} if not set
         */
        public String getCodeSnippet() {
            return codeSnippet;
        }

        /**
         * Sets the source code snippet to be analyzed.
         *
         * @param codeSnippet the code snippet text to analyze; may be null or empty
         */
        public void setCodeSnippet(String codeSnippet) {
            this.codeSnippet = codeSnippet;
        }

        /**
         * The file path associated with the code snippet.
         *
         * @return the file path, or null if not set
         */
        public String getFilePath() {
            return filePath;
        }

        /**
         * Sets the file path associated with the code snippet.
         *
         * @param filePath the file path to associate with the code snippet, may be null or empty if unknown
         */
        public void setFilePath(String filePath) {
            this.filePath = filePath;
        }

        /**
         * The analysis context provided alongside the code snippet.
         *
         * @return the context string, or {@code null} if not provided
         */
        public String getContext() {
            return context;
        }

        /**
         * Sets the contextual information associated with the analysis request.
         *
         * @param context additional information about the code snippet or scan (e.g., environment, intent, or notes)
         */
        public void setContext(String context) {
            this.context = context;
        }
    }
}