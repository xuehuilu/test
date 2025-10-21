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
     * Creates a CodeScannerService with the given QwenClientService and initializes the Java parser.
     *
     * @param qwenClientService client used to perform external code reliability analyses
     */
    @Autowired
    public CodeScannerService(QwenClientService qwenClientService) {
        this.qwenClientService = qwenClientService;
        this.javaParser = new JavaParser();
    }

    /**
     * Scan a Java project for reliability risks and produce a consolidated scan result.
     *
     * Performs file discovery, parses and analyzes Java source segments, aggregates risk items,
     * and populates scan metadata and statistics.
     *
     * @param request details of the project scan (including projectPath and optional include/exclude filters)
     * @return the final ScanResult containing the scan ID, project path, discovered risk items, scan statistics,
     *         scanned/total file counts, status, timestamps, and an error message when the scan failed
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
         * Scan a single Java source file and produce any detected reliability risk items.
         *
         * Reads and analyzes the file identified by {@code javaFile} using the provided scan configuration,
         * returning the list of discovered {@code RiskItem} entries. If the file cannot be read or analysis
         * fails, an empty list is returned.
         *
         * @param javaFile   the path to the Java source file to scan
         * @param request    the scan request containing configuration used for analysis
         * @param scanResult the ScanResult instance for the current scan (used for contextual information and progress tracking)
         * @return a list of {@code RiskItem} objects found in the file; empty if none or on error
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
     * Analyze the given Java source content and identify reliability risks within its code segments.
     *
     * @param javaFile the path of the Java file being analyzed
     * @param content  the full source text of the Java file
     * @param request  scanning options and configuration used to influence analysis
     * @return a list of detected RiskItem entries; an empty list if no risks are found or if parsing/analysis fails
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
     * Collects method-level code segments from a parsed Java compilation unit for the given source file.
     *
     * @param cu the parsed CompilationUnit representing the Java source
     * @param javaFile the path to the Java source file from which segments are extracted
     * @return a list of CodeSegment objects representing class/method code blocks (may be empty)
     */
    private List<CodeSegment> extractCodeSegments(CompilationUnit cu, Path javaFile) {
        List<CodeSegment> segments = new ArrayList<>();
        
        CodeSegmentVisitor visitor = new CodeSegmentVisitor(javaFile);
        visitor.visit(cu, null);
        
        return visitor.getSegments();
    }

    /**
     * Analyze a single code segment for reliability issues and produce corresponding risk items.
     *
     * Sends the segment's source and contextual metadata to the external analysis service and parses
     * the returned analysis into zero or more RiskItem entries.
     *
     * @param segment the code segment to analyze (file path, class, method, line, and code snippet)
     * @param request scan parameters that may affect analysis context
     * @return a list of detected RiskItem objects; an empty list if no risks are found or if analysis fails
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
         * Builds a textual analysis context describing the code segment and optional scanning depth configuration.
         *
         * @param segment the code segment (file path, class, method, line and code) to describe
         * @param request the scan request whose depth configuration, if present, will be appended
         * @return a multi-line string containing file path, class name, method name, line number, and depth configuration details when provided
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
     * Parse analysis text and extract zero or more RiskItem entries associated with the given code segment.
     *
     * Interprets the provided analysisResult (for example, textual output from an analyzer) to produce RiskItem
     * objects populated with file/class/method/line, code snippet, description, inferred risk level, category,
     * and a default confidence when the analysis indicates a potential issue.
     *
     * @param analysisResult the raw analysis text to parse for risk indications
     * @param segment        the code segment whose metadata and snippet will be attached to any discovered risks
     * @return               a list of parsed RiskItem objects; empty if no risks are found or parsing fails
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
         * Classifies an analysis text into a predefined RiskCategory.
         *
         * @param analysisResult a natural-language analysis or description (may be in English or Chinese) produced for a code segment
         * @return the detected RiskCategory: `RUNTIME_EXCEPTION_HANDLING` for texts mentioning "exception" or "异常"; `TIMEOUT_AND_RETRY_MECHANISM` for "timeout" or "超时"; `CONCURRENCY_AND_LOCKING_MECHANISM` for "concurrent" or "并发"; `DATA_STORAGE_INTERACTION_PERFORMANCE` for "database" or "数据库"; `CACHE_USAGE_PATTERN` for "cache" or "缓存". Defaults to `RUNTIME_EXCEPTION_HANDLING` if no keywords match.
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
     * Collect Java source file paths under the project path in the request, excluding build/git directories and applying include/exclude filters.
     *
     * @param request contains the projectPath, optional includedFiles, and optional excludedFiles used to filter discovered .java files
     * @return a list of Paths to .java files that match the include/exclude criteria and are not inside target, build, or .git directories
     * @throws IOException if walking the project file tree fails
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
     * Compute scan statistics from a list of risk items.
     *
     * Populates total risk count, a map of counts per RiskCategory, and counts for each risk level (HIGH, MEDIUM, LOW).
     *
     * @param riskItems the list of RiskItem objects to aggregate; may be empty
     * @return a ScanResult.ScanStatistics instance with totalRiskCount, riskCategoryCount, highRiskCount, mediumRiskCount, and lowRiskCount populated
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
     * Retrieve the stored scan result for the given scan identifier.
     *
     * @param scanId the unique identifier of the scan
     * @return the ScanResult associated with {@code scanId}, or {@code null} if none exists
     */
    public ScanResult getScanResult(String scanId) {
        return scanResults.get(scanId);
    }

    /**
     * Provides a snapshot list of all stored scan results.
     *
     * @return a list containing all ScanResult objects currently stored; modifying the returned list does not affect the internal storage
     */
    public List<ScanResult> getAllScanResults() {
        return new ArrayList<>(scanResults.values());
    }

    /**
     * Remove the stored ScanResult associated with the given scan ID.
     *
     * @param scanId the identifier of the scan to remove
     * @return `true` if a ScanResult was removed for the given scanId, `false` otherwise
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
         * Create a CodeSegment representing a specific class/method code block and its location in a source file.
         *
         * @param filePath   path to the Java source file containing the segment
         * @param className  name of the enclosing class or interface for the segment
         * @param methodName name of the method (or constructor) represented by the segment
         * @param lineNumber starting line number of the segment in the source file
         * @param code       source code snippet for the segment
         */
        public CodeSegment(Path filePath, String className, String methodName, int lineNumber, String code) {
            this.filePath = filePath;
            this.className = className;
            this.methodName = methodName;
            this.lineNumber = lineNumber;
            this.code = code;
        }

        /**
 * Path of the source file that contains this code segment.
 *
 * @return the file path of the source file containing the code segment
 */
        public Path getFilePath() { return filePath; }
        /**
 * Gets the simple name of the class that contains this code segment.
 *
 * @return the class name for the segment, or {@code null} if it is not set
 */
public String getClassName() { return className; }
        /**
 * Get the name of the method represented by this code segment.
 *
 * @return the method name
 */
public String getMethodName() { return methodName; }
        /**
 * Gets the starting line number of the code segment.
 *
 * @return the line number where the code segment starts
 */
public int getLineNumber() { return lineNumber; }
        /**
 * Get the code snippet associated with this code segment.
 *
 * @return the source code snippet for the segment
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
         * Creates a visitor bound to a specific source file path for collecting code segments.
         *
         * @param filePath the path of the Java source file whose AST will be visited
         */
        CodeSegmentVisitor(Path filePath) {
            this.filePath = filePath;
        }

        /**
         * Records the name of the visited class or interface and continues AST traversal.
         *
         * @param n   the class or interface declaration node being visited
         * @param arg the visitor argument (unused)
         */
        @Override
        public void visit(ClassOrInterfaceDeclaration n, Void arg) {
            currentClassName = n.getNameAsString();
            super.visit(n, arg);
        }

        /**
         * Collects a CodeSegment for the visited method declaration and continues AST traversal.
         *
         * Extracts the method's name, starting line number (0 if unavailable), and its source text,
         * then creates and stores a CodeSegment associated with the current class and file.
         *
         * @param n   the visited MethodDeclaration node
         * @param arg the visitor argument (ignored)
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
         * Retrieves the code segments collected by the visitor during AST traversal.
         *
         * @return the list of extracted CodeSegment objects; may be empty if no segments were found
         */
        List<CodeSegment> getSegments() {
            return segments;
        }
    }
}