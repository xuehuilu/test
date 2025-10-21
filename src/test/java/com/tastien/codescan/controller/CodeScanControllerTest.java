package com.tastien.codescan.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tastien.codescan.agent.CodeScanAgent;
import com.tastien.codescan.model.RiskCategory;
import com.tastien.codescan.model.ScanRequest;
import com.tastien.codescan.model.ScanResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 控制器集成测试
 */
@WebFluxTest(CodeScanController.class)
class CodeScanControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private CodeScanAgent codeScanAgent;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testStartScan() throws Exception {
        // 准备测试数据
        ScanRequest request = new ScanRequest("/test/project");
        
        ScanResult expectedResult = new ScanResult("scan-123", "/test/project");
        expectedResult.setStatus(ScanResult.ScanStatus.COMPLETED);
        expectedResult.setEndTime(LocalDateTime.now());

        // Mock服务调用
        when(codeScanAgent.performCodeAnalysis(any(ScanRequest.class)))
            .thenReturn(Mono.just(expectedResult));

        // 执行测试
        webTestClient.post()
            .uri("/api/v1/code-scan/scan")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.success").isEqualTo(true)
            .jsonPath("$.scanId").isEqualTo("scan-123")
            .jsonPath("$.scanResult.status").isEqualTo("COMPLETED");
    }

    @Test
    void testStartScanWithInvalidRequest() {
        // 发送空的项目路径
        ScanRequest request = new ScanRequest();
        request.setProjectPath("");

        webTestClient.post()
            .uri("/api/v1/code-scan/scan")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isBadRequest()
            .expectBody()
            .jsonPath("$.success").isEqualTo(false);
    }

    @Test
    void testGetScanResult() {
        // 准备测试数据
        String scanId = "scan-123";
        ScanResult expectedResult = new ScanResult(scanId, "/test/project");
        expectedResult.setStatus(ScanResult.ScanStatus.COMPLETED);

        // Mock服务调用
        when(codeScanAgent.getScanResult(scanId)).thenReturn(expectedResult);

        // 执行测试
        webTestClient.get()
            .uri("/api/v1/code-scan/scan/{scanId}", scanId)
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.success").isEqualTo(true)
            .jsonPath("$.scanResult.scanId").isEqualTo(scanId);
    }

    @Test
    void testGetScanResultNotFound() {
        String scanId = "nonexistent-scan";

        // Mock服务调用返回null
        when(codeScanAgent.getScanResult(scanId)).thenReturn(null);

        // 执行测试
        webTestClient.get()
            .uri("/api/v1/code-scan/scan/{scanId}", scanId)
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    void testGetAllScanResults() {
        // 准备测试数据
        List<ScanResult> expectedResults = List.of(
            new ScanResult("scan-1", "/project1"),
            new ScanResult("scan-2", "/project2")
        );

        // Mock服务调用
        when(codeScanAgent.getAllScanResults()).thenReturn(expectedResults);

        // 执行测试
        webTestClient.get()
            .uri("/api/v1/code-scan/scan")
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.success").isEqualTo(true)
            .jsonPath("$.total").isEqualTo(2)
            .jsonPath("$.scanResults").isArray();
    }

    @Test
    void testDeleteScanResult() {
        String scanId = "scan-123";

        // Mock服务调用
        when(codeScanAgent.deleteScanResult(scanId)).thenReturn(true);

        // 执行测试
        webTestClient.delete()
            .uri("/api/v1/code-scan/scan/{scanId}", scanId)
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.success").isEqualTo(true);
    }

    @Test
    void testDeleteScanResultNotFound() {
        String scanId = "nonexistent-scan";

        // Mock服务调用
        when(codeScanAgent.deleteScanResult(scanId)).thenReturn(false);

        // 执行测试
        webTestClient.delete()
            .uri("/api/v1/code-scan/scan/{scanId}", scanId)
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    void testAnalyzeCodeSnippet() {
        // 准备测试数据
        CodeScanController.CodeAnalysisRequest request = new CodeScanController.CodeAnalysisRequest();
        request.setCodeSnippet("public void test() { System.out.println(\"test\"); }");
        request.setFilePath("/test/TestClass.java");
        request.setContext("测试上下文");

        String expectedAnalysis = "代码分析结果：没有发现明显的风险";

        // Mock服务调用
        when(codeScanAgent.analyzeCodeSnippet(any(), any(), any()))
            .thenReturn(Mono.just(expectedAnalysis));

        // 执行测试
        webTestClient.post()
            .uri("/api/v1/code-scan/analyze")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.success").isEqualTo(true)
            .jsonPath("$.analysisResult").isEqualTo(expectedAnalysis);
    }

    @Test
    void testGetRiskCategories() {
        // Mock服务调用
        when(codeScanAgent.getSupportedRiskCategories())
            .thenReturn(List.of(RiskCategory.values()));

        // 执行测试
        webTestClient.get()
            .uri("/api/v1/code-scan/risk-categories")
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.success").isEqualTo(true)
            .jsonPath("$.total").isEqualTo(RiskCategory.values().length)
            .jsonPath("$.riskCategories").isArray();
    }

    @Test
    void testGetAvailableTools() {
        // Mock服务调用
        when(codeScanAgent.getAvailableTools()).thenReturn(List.of());

        // 执行测试
        webTestClient.get()
            .uri("/api/v1/code-scan/tools")
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.success").isEqualTo(true)
            .jsonPath("$.tools").isArray();
    }

    @Test
    void testHealthCheck() {
        // 准备测试数据
        CodeScanAgent.AgentHealthStatus healthStatus = new CodeScanAgent.AgentHealthStatus();
        healthStatus.setTimestamp(LocalDateTime.now());
        healthStatus.setOverallStatus("HEALTHY");
        healthStatus.setToolsCount(2);

        // Mock服务调用
        when(codeScanAgent.checkHealth()).thenReturn(Mono.just(healthStatus));

        // 执行测试
        webTestClient.get()
            .uri("/api/v1/code-scan/health")
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.success").isEqualTo(true)
            .jsonPath("$.healthStatus.overallStatus").isEqualTo("HEALTHY");
    }
}