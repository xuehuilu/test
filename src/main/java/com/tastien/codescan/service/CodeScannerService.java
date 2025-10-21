package com.tastien.codescan.service;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.tastien.codescan.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 代码扫描器服务
 * 负责扫描Java文件并分析代码可靠性风险
 */
@Service
public class CodeScannerService {
    
    private static final Logger logger = LoggerFactory.getLogger(CodeScannerService.class);
    
    private final QwenClientService qwenClientService;
    private final JavaParser javaParser;
    
    // 存储扫描状态
    private final Map<String, ScanResult> scanResults = new ConcurrentHashMap<>();

    /**
     * Constructs a CodeScannerService with the provided QwenClientService and initializes the JavaParser.
     */
    @Autowired
    public CodeScannerService(QwenClientService qwenClientService) {
        this.qwenClientService = qwenClientService;
        this.javaParser = new JavaParser();
    }

    /**
     * Initiates a scan of the Java project specified by the request and aggregates the findings into a ScanResult.
     *
     * Performs Java file discovery, analyzes each file for reliability risks, and stores aggregated results under a generated scanId.
     * On success the returned ScanResult contains the collected risk items, computed statistics, scanned file counts, status set to COMPLETED, and end time.
     * On failure the ScanResult status is set to FAILED and the errorMessage and end time are populated.
     *
     * @param request scan configuration including the project path and optional include/exclude filters and depth settings
     * @return the ScanResult containing status, collected risk items, statistics, scanned file counts, and any error message
     */
    public Mono<ScanResult> scanProject(ScanRequest request) {
        String scanId = UUID.randomUUID().toString();
        ScanResult scanResult = new ScanResult(scanId, request.getProjectPath());
        scanResults.put(scanId, scanResult);
        
        logger.info("开始扫描项目: {}, 扫描ID: {}", request.getProjectPath(), scanId);
        
        return Mono.fromCallable(() -> {
            try {
                // 查找Java文件
                List<Path> javaFiles = findJavaFiles(request);
                scanResult.setTotalFiles(javaFiles.size());
                
                return javaFiles;
            } catch (Exception e) {
                scanResult.setStatus(ScanResult.ScanStatus.FAILED);
                scanResult.setErrorMessage("查找Java文件失败: " + e.getMessage());
                scanResult.setEndTime(LocalDateTime.now());
                throw new RuntimeException(e);
            }
        })
        .flatMapMany(Flux::fromIterable)
        .flatMap(javaFile -> scanJavaFile(javaFile, request, scanResult), 5) // 并发度为5
        .collectList()
        .map(riskItems -> {
            // 合并所有风险项
            List<RiskItem> allRiskItems = riskItems.stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());
            
            scanResult.setRiskItems(allRiskItems);
            scanResult.setScannedFiles(scanResult.getTotalFiles());
            scanResult.setStatus(ScanResult.ScanStatus.COMPLETED);
            scanResult.setEndTime(LocalDateTime.now());
            
            // 计算统计信息
            ScanResult.ScanStatistics statistics = calculateStatistics(allRiskItems);
            scanResult.setStatistics(statistics);
            
            logger.info("扫描完成: {}, 发现风险项: {}", scanId, allRiskItems.size());
            return scanResult;
        })
        .onErrorResume(error -> {
            logger.error("扫描失败: {}", scanId, error);
            scanResult.setStatus(ScanResult.ScanStatus.FAILED);
            scanResult.setErrorMessage(error.getMessage());
            scanResult.setEndTime(LocalDateTime.now());
            return Mono.just(scanResult);
        });
    }

    /**
     * Scan a single Java file and produce detected risk items.
     *
     * <p>If the file cannot be read or an error occurs during analysis, an empty list is returned.</p>
     *
     * @return a list of RiskItem objects found in the file, or an empty list if reading or analysis fails
     */
    private Mono<List<RiskItem>> scanJavaFile(Path javaFile, ScanRequest request, ScanResult scanResult) {
        logger.debug("扫描文件: {}", javaFile);
        
        return Mono.fromCallable(() -> {
            try {
                String content = Files.readString(javaFile);
                return content;
            } catch (IOException e) {
                logger.warn("读取文件失败: {}", javaFile, e);
                return null;
            }
        })
        .filter(Objects::nonNull)
        .flatMap(content -> analyzeJavaCode(javaFile, content, request))
        .onErrorResume(error -> {
            logger.warn("分析文件失败: {}", javaFile, error);
            return Mono.just(Collections.emptyList());
        });
    }

    /**
     * Analyze a Java source file and produce detected reliability risk items.
     *
     * @param javaFile the path to the Java file being analyzed
     * @param content the Java source content of the file
     * @param request the scan request containing analysis configuration
     * @return a list of detected {@code RiskItem} instances for the file; an empty list if no risks are found or if parsing/analysis fails
     */
    private Mono<List<RiskItem>> analyzeJavaCode(Path javaFile, String content, ScanRequest request) {
        try {
            ParseResult<CompilationUnit> parseResult = javaParser.parse(content);
            
            if (!parseResult.isSuccessful() || !parseResult.getResult().isPresent()) {
                logger.warn("解析Java文件失败: {}", javaFile);
                return Mono.just(Collections.emptyList());
            }
            
            CompilationUnit cu = parseResult.getResult().get();
            
            // 提取代码片段进行分析
            List<CodeSegment> codeSegments = extractCodeSegments(cu, javaFile);
            
            // 分析每个代码片段
            return Flux.fromIterable(codeSegments)
                .flatMap(segment -> analyzeCodeSegment(segment, request), 3) // 控制并发度
                .collectList()
                .map(riskLists -> riskLists.stream()
                    .flatMap(List::stream)
                    .collect(Collectors.toList()));
                    
        } catch (Exception e) {
            logger.error("分析Java代码失败: {}", javaFile, e);
            return Mono.just(Collections.emptyList());
        }
    }

    /**
         * Extracts code segments (methods) and their metadata from the given compilation unit.
         *
         * @param cu       the parsed Java compilation unit to traverse
         * @param javaFile the source file path used to populate each segment's file path
         * @return         a list of CodeSegment objects containing file path, class name, method name,
         *                 starting line number, and the method's code snippet
         */
    private List<CodeSegment> extractCodeSegments(CompilationUnit cu, Path javaFile) {
        List<CodeSegment> segments = new ArrayList<>();
        
        CodeSegmentVisitor visitor = new CodeSegmentVisitor(javaFile);
        visitor.visit(cu, null);
        
        return visitor.getSegments();
    }

    /**
     * Analyze a code segment and produce detected risk items.
     *
     * @param segment the code fragment (file, class, method, line, and source) to analyze
     * @param request scan configuration and context used to build the analysis prompt
     * @return a List of RiskItem describing risks found in the segment; an empty list if no risks are found or if analysis fails
     */
    private Mono<List<RiskItem>> analyzeCodeSegment(CodeSegment segment, ScanRequest request) {
        // 构建上下文信息
        String context = buildAnalysisContext(segment, request);
        
        return qwenClientService.analyzeCodeReliability(segment.getCode(), context)
            .map(analysisResult -> parseAnalysisResult(analysisResult, segment))
            .onErrorResume(error -> {
                logger.warn("分析代码片段失败: {}:{}", segment.getFilePath(), segment.getLineNumber(), error);
                return Mono.just(Collections.emptyList());
            });
    }

    /**
     * Build a textual context describing the code segment and optional depth configuration.
     *
     * @param segment the code segment containing file path, class, method, line number, and code snippet
     * @param request the scan request that may include depth configuration to include in the context
     * @return a multi-line string with file path, class name, method name, line number, and depth configuration details when available
     */
    private String buildAnalysisContext(CodeSegment segment, ScanRequest request) {
        StringBuilder context = new StringBuilder();
        
        context.append("文件路径: ").append(segment.getFilePath()).append("\n");
        context.append("类名: ").append(segment.getClassName()).append("\n");
        context.append("方法名: ").append(segment.getMethodName()).append("\n");
        context.append("行号: ").append(segment.getLineNumber()).append("\n");
        
        if (request.getDepthConfig() != null) {
            context.append("扫描配置: ").append("\n");
            context.append("- 调用栈向上深度: ").append(request.getDepthConfig().getMaxCallerDepth()).append("\n");
            context.append("- 调用栈向下深度: ").append(request.getDepthConfig().getMaxCalleeDepth()).append("\n");
            context.append("- 启用配置扫描: ").append(request.getDepthConfig().isEnableConfigScan()).append("\n");
        }
        
        return context.toString();
    }

    /**
     * Creates one or more RiskItem objects from an analysis result string for a given code segment.
     *
     * <p>If the analysis result indicates a risk or problem, a RiskItem is populated with the segment's
     * metadata (file path, class, method, line, code snippet), a description derived from the analysis
     * result, a heuristic risk level, an identified risk category, and a default confidence score.
     *
     * @param analysisResult the textual analysis result returned by the analyzer
     * @param segment the code segment that the analysis result refers to
     * @return a list of parsed RiskItem objects; returns an empty list when no risk is identified or on parse failure
     */
    private List<RiskItem> parseAnalysisResult(String analysisResult, CodeSegment segment) {
        List<RiskItem> riskItems = new ArrayList<>();
        
        try {
            // 这里应该解析LLM返回的结构化结果
            // 为了简化，这里提供一个基础的解析逻辑
            if (analysisResult.contains("风险") || analysisResult.contains("问题")) {
                RiskItem riskItem = new RiskItem();
                riskItem.setId(UUID.randomUUID().toString());
                riskItem.setFilePath(segment.getFilePath().toString());
                riskItem.setClassName(segment.getClassName());
                riskItem.setMethodName(segment.getMethodName());
                riskItem.setLineNumber(segment.getLineNumber());
                riskItem.setCodeSnippet(segment.getCode());
                riskItem.setDescription(analysisResult);
                
                // 简单的风险级别判断
                if (analysisResult.toLowerCase().contains("high") || analysisResult.contains("高风险")) {
                    riskItem.setLevel(RiskItem.RiskLevel.HIGH);
                } else if (analysisResult.toLowerCase().contains("medium") || analysisResult.contains("中风险")) {
                    riskItem.setLevel(RiskItem.RiskLevel.MEDIUM);
                } else {
                    riskItem.setLevel(RiskItem.RiskLevel.LOW);
                }
                
                // 尝试识别风险类别
                riskItem.setCategory(identifyRiskCategory(analysisResult));
                
                // 设置默认置信度
                riskItem.setConfidence(0.8);
                
                riskItems.add(riskItem);
            }
        } catch (Exception e) {
            logger.warn("解析分析结果失败: {}", analysisResult, e);
        }
        
        return riskItems;
    }

    /**
     * Maps an analysis result text to a RiskCategory based on keyword matching.
     *
     * @param analysisResult the textual analysis output to inspect for risk-related keywords
     * @return the matched RiskCategory; if no keywords match, returns {@link RiskCategory#RUNTIME_EXCEPTION_HANDLING}
     */
    private RiskCategory identifyRiskCategory(String analysisResult) {
        String lowerResult = analysisResult.toLowerCase();
        
        if (lowerResult.contains("exception") || lowerResult.contains("异常")) {
            return RiskCategory.RUNTIME_EXCEPTION_HANDLING;
        } else if (lowerResult.contains("timeout") || lowerResult.contains("超时")) {
            return RiskCategory.TIMEOUT_AND_RETRY_MECHANISM;
        } else if (lowerResult.contains("concurrent") || lowerResult.contains("并发")) {
            return RiskCategory.CONCURRENCY_AND_LOCKING_MECHANISM;
        } else if (lowerResult.contains("database") || lowerResult.contains("数据库")) {
            return RiskCategory.DATA_STORAGE_INTERACTION_PERFORMANCE;
        } else if (lowerResult.contains("cache") || lowerResult.contains("缓存")) {
            return RiskCategory.CACHE_USAGE_PATTERN;
        }
        
        // 默认返回运行时异常处理
        return RiskCategory.RUNTIME_EXCEPTION_HANDLING;
    }

    /**
     * Collects Java source file paths from the project directory, applying default exclusions (target, build, .git)
     * and optional include/exclude filters from the request.
     *
     * @param request contains the projectPath to scan and optional includedFiles/excludedFiles lists to filter results
     * @return a list of Paths for Java files that match the configured filters
     * @throws IOException if an I/O error occurs while walking the project file tree
     */
    private List<Path> findJavaFiles(ScanRequest request) throws IOException {
        Path projectPath = Paths.get(request.getProjectPath());
        
        List<Path> javaFiles = Files.walk(projectPath)
            .filter(path -> path.toString().endsWith(".java"))
            .filter(path -> !path.toString().contains("/target/"))
            .filter(path -> !path.toString().contains("/build/"))
            .filter(path -> !path.toString().contains("/.git/"))
            .collect(Collectors.toList());
        
        // 过滤包含和排除的文件
        if (request.getIncludedFiles() != null && !request.getIncludedFiles().isEmpty()) {
            Set<String> includedSet = new HashSet<>(request.getIncludedFiles());
            javaFiles = javaFiles.stream()
                .filter(path -> includedSet.contains(path.toString()))
                .collect(Collectors.toList());
        }
        
        if (request.getExcludedFiles() != null && !request.getExcludedFiles().isEmpty()) {
            Set<String> excludedSet = new HashSet<>(request.getExcludedFiles());
            javaFiles = javaFiles.stream()
                .filter(path -> !excludedSet.contains(path.toString()))
                .collect(Collectors.toList());
        }
        
        return javaFiles;
    }

    /**
     * Compute scan statistics from the provided risk items.
     *
     * Populates total risk count, a map of counts per RiskCategory, and counts for each severity level (HIGH, MEDIUM, LOW).
     *
     * @param riskItems the list of RiskItem instances to aggregate
     * @return a ScanStatistics instance with totalRiskCount, riskCategoryCount, highRiskCount, mediumRiskCount, and lowRiskCount populated
     */
    private ScanResult.ScanStatistics calculateStatistics(List<RiskItem> riskItems) {
        ScanResult.ScanStatistics statistics = new ScanResult.ScanStatistics();
        
        statistics.setTotalRiskCount(riskItems.size());
        
        Map<RiskCategory, Integer> categoryCount = new HashMap<>();
        AtomicInteger highCount = new AtomicInteger(0);
        AtomicInteger mediumCount = new AtomicInteger(0);
        AtomicInteger lowCount = new AtomicInteger(0);
        
        riskItems.forEach(riskItem -> {
            // 统计风险类别
            categoryCount.merge(riskItem.getCategory(), 1, Integer::sum);
            
            // 统计风险级别
            switch (riskItem.getLevel()) {
                case HIGH:
                    highCount.incrementAndGet();
                    break;
                case MEDIUM:
                    mediumCount.incrementAndGet();
                    break;
                case LOW:
                    lowCount.incrementAndGet();
                    break;
            }
        });
        
        statistics.setRiskCategoryCount(categoryCount);
        statistics.setHighRiskCount(highCount.get());
        statistics.setMediumRiskCount(mediumCount.get());
        statistics.setLowRiskCount(lowCount.get());
        
        return statistics;
    }

    /**
     * Retrieve the scan result associated with the given scan identifier.
     *
     * @param scanId the unique identifier of the scan
     * @return the ScanResult for the specified scanId, or `null` if no result exists
     */
    public ScanResult getScanResult(String scanId) {
        return scanResults.get(scanId);
    }

    /**
     * Retrieve all stored scan results.
     *
     * @return a snapshot list of all stored {@link ScanResult} objects; modifying the returned list does not affect the internal store
     */
    public List<ScanResult> getAllScanResults() {
        return new ArrayList<>(scanResults.values());
    }

    /**
     * Remove a stored scan result by its identifier.
     *
     * @param scanId the scan identifier to remove
     * @return `true` if a ScanResult was removed, `false` if no entry existed for the given identifier
     */
    public boolean deleteScanResult(String scanId) {
        return scanResults.remove(scanId) != null;
    }

    /**
     * 代码片段模型
     */
    private static class CodeSegment {
        private Path filePath;
        private String className;
        private String methodName;
        private int lineNumber;
        private String code;

        /**
         * Creates a CodeSegment representing a contiguous fragment of source code within a file.
         *
         * @param filePath   the path to the source file containing the segment
         * @param className  the name of the enclosing class or interface
         * @param methodName the name of the method or member that contains the segment
         * @param lineNumber the starting line number of the segment in the source file
         * @param code       the source code snippet for the segment
         */
        public CodeSegment(Path filePath, String className, String methodName, int lineNumber, String code) {
            this.filePath = filePath;
            this.className = className;
            this.methodName = methodName;
            this.lineNumber = lineNumber;
            this.code = code;
        }

        /**
 * The file system path of the source file containing this code segment.
 *
 * @return the Path to the source file for this code segment
 */
        public Path getFilePath() { return filePath; }
        /**
 * Gets the name of the class that contains this code segment.
 *
 * @return the class name for the code segment
 */
public String getClassName() { return className; }
        /**
 * Gets the method name for this code segment.
 *
 * @return the method name, or {@code null} if not set
 */
public String getMethodName() { return methodName; }
        /**
 * Gets the starting line number of the code segment.
 *
 * @return the line number where the code segment begins
 */
public int getLineNumber() { return lineNumber; }
        /**
 * Get the source code snippet represented by this segment.
 *
 * @return the code snippet for the segment
 */
public String getCode() { return code; }
    }

    /**
     * 代码片段访问器
     */
    private static class CodeSegmentVisitor extends VoidVisitorAdapter<Void> {
        private final Path filePath;
        private final List<CodeSegment> segments = new ArrayList<>();
        private String currentClassName;

        /**
         * Creates a visitor that collects code segments (classes and methods) for the given source file.
         *
         * @param filePath the path of the Java source file to be visited
         */
        CodeSegmentVisitor(Path filePath) {
            this.filePath = filePath;
        }

        /**
         * Records the current class or interface name for subsequent method visits and continues traversal.
         *
         * @param n   the visited class or interface declaration node
         * @param arg the visitor argument (unused)
         */
        @Override
        public void visit(ClassOrInterfaceDeclaration n, Void arg) {
            currentClassName = n.getNameAsString();
            super.visit(n, arg);
        }

        /**
         * Visits a method declaration node, captures its metadata and source fragment, and adds a corresponding CodeSegment to the collected segments.
         *
         * @param n   the method declaration AST node being visited
         * @param arg the visitor argument (unused)
         */
        @Override
        public void visit(MethodDeclaration n, Void arg) {
            String methodName = n.getNameAsString();
            int lineNumber = n.getBegin().map(pos -> pos.line).orElse(0);
            String code = n.toString();
            
            segments.add(new CodeSegment(filePath, currentClassName, methodName, lineNumber, code));
            super.visit(n, arg);
        }

        /**
         * Collected code segments extracted from the visited AST.
         *
         * @return the list of collected CodeSegment instances (may be empty)
         */
        List<CodeSegment> getSegments() {
            return segments;
        }
    }
}