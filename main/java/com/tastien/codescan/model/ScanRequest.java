package com.tastien.codescan.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 代码扫描请求模型
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ScanRequest {
    
    /**
     * 项目路径
     */
    @NotBlank(message = "项目路径不能为空")
    private String projectPath;
    
    /**
     * 要扫描的特定文件路径列表（可选，为空则扫描整个项目）
     */
    private List<String> includedFiles;
    
    /**
     * 要排除的文件路径列表
     */
    private List<String> excludedFiles;
    
    /**
     * 要扫描的风险类别列表（为空则扫描所有类别）
     */
    private List<RiskCategory> riskCategories;
    
    /**
     * 扫描深度配置
     */
    private ScanDepthConfig depthConfig;
    
    /**
     * 是否启用详细模式
     */
    private boolean verboseMode = false;
    
    /**
     * 扫描超时时间（分钟）
     */
    private int timeoutMinutes = 30;

    /**
 * Creates a new ScanRequest with default configuration.
 *
 * <p>The instance is initialized with default options (verboseMode = false, timeoutMinutes = 30).
 * Other fields are unset and should be populated as needed before validation or use.
 */
    public ScanRequest() {}

    /**
     * Create a ScanRequest initialized with the given project path.
     *
     * @param projectPath the project path to scan; must not be blank
     */
    public ScanRequest(String projectPath) {
        this.projectPath = projectPath;
    }

    /**
     * Project path for the code scan request.
     *
     * @return the project path specified for the scan
     */
    public String getProjectPath() {
        return projectPath;
    }

    /**
     * Set the project path for this scan request.
     *
     * @param projectPath the project's filesystem path; must not be blank
     */
    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }

    /**
     * Gets the list of file paths to include in the scan.
     *
     * @return the list of included file paths; `null` or empty indicates the entire project should be scanned
     */
    public List<String> getIncludedFiles() {
        return includedFiles;
    }

    /**
     * Set the specific file paths to include in the scan; when null or empty, the entire project is scanned.
     *
     * @param includedFiles list of file paths to include in scanning, or null/empty to scan the whole project
     */
    public void setIncludedFiles(List<String> includedFiles) {
        this.includedFiles = includedFiles;
    }

    /**
     * Gets the list of file paths to exclude from the scan.
     *
     * @return the list of excluded file paths, or {@code null} if none was specified
     */
    public List<String> getExcludedFiles() {
        return excludedFiles;
    }

    /**
     * Sets the list of file paths to exclude from the scan.
     *
     * @param excludedFiles list of file paths to exclude; if null or empty, no files will be excluded
     */
    public void setExcludedFiles(List<String> excludedFiles) {
        this.excludedFiles = excludedFiles;
    }

    /**
     * Gets the configured risk categories for the scan.
     *
     * If this list is null or empty, all risk categories are considered for scanning.
     *
     * @return the list of risk categories to scan, or null/empty if not specified
     */
    public List<RiskCategory> getRiskCategories() {
        return riskCategories;
    }

    /**
     * Configure which risk categories should be included in the scan.
     *
     * @param riskCategories list of risk categories to scan, or `null`/empty to scan all categories
     */
    public void setRiskCategories(List<RiskCategory> riskCategories) {
        this.riskCategories = riskCategories;
    }

    /**
     * Retrieves the scan depth configuration for this request.
     *
     * @return the ScanDepthConfig instance defining caller/callee depths and config-scan options, or `null` if not configured.
     */
    public ScanDepthConfig getDepthConfig() {
        return depthConfig;
    }

    /**
     * Set the scan depth configuration for this request.
     *
     * @param depthConfig the ScanDepthConfig to use, or {@code null} to clear the configuration
     */
    public void setDepthConfig(ScanDepthConfig depthConfig) {
        this.depthConfig = depthConfig;
    }

    /**
     * Indicates whether detailed (verbose) scan output is enabled.
     *
     * @return `true` if verbose mode is enabled, `false` otherwise.
     */
    public boolean isVerboseMode() {
        return verboseMode;
    }

    /**
     * Set whether the scan should run in verbose mode.
     *
     * @param verboseMode true to enable verbose mode, false to disable it
     */
    public void setVerboseMode(boolean verboseMode) {
        this.verboseMode = verboseMode;
    }

    /**
     * Gets the configured scan timeout period expressed in minutes.
     *
     * @return the scan timeout in minutes
     */
    public int getTimeoutMinutes() {
        return timeoutMinutes;
    }

    /**
     * Set the scan timeout duration in minutes.
     *
     * @param timeoutMinutes the timeout for the scan in minutes (default is 30)
     */
    public void setTimeoutMinutes(int timeoutMinutes) {
        this.timeoutMinutes = timeoutMinutes;
    }

    /**
     * 扫描深度配置
     */
    public static class ScanDepthConfig {
        /**
         * 调用栈向上查找的最大深度
         */
        private int maxCallerDepth = 3;
        
        /**
         * 调用栈向下查找的最大深度
         */
        private int maxCalleeDepth = 3;
        
        /**
         * 是否启用配置文件扫描
         */
        private boolean enableConfigScan = true;
        
        /**
         * 配置文件扫描路径
         */
        private List<String> configPaths;

        /**
         * Gets the maximum depth for upward caller search.
         *
         * @return the maximum caller search depth (number of caller levels)
         */
        public int getMaxCallerDepth() {
            return maxCallerDepth;
        }

        /**
         * Set the maximum depth to search upwards through callers during a scan.
         *
         * @param maxCallerDepth the maximum caller search depth (number of levels to traverse)
         */
        public void setMaxCallerDepth(int maxCallerDepth) {
            this.maxCallerDepth = maxCallerDepth;
        }

        /**
         * Gets the maximum depth for downward callee search.
         *
         * @return the maximum depth to traverse callee calls
         */
        public int getMaxCalleeDepth() {
            return maxCalleeDepth;
        }

        /**
         * Set the maximum depth for downward callee search.
         *
         * @param maxCalleeDepth the maximum number of levels to traverse when searching callees
         */
        public void setMaxCalleeDepth(int maxCalleeDepth) {
            this.maxCalleeDepth = maxCalleeDepth;
        }

        /**
         * Indicates whether scanning of configuration files is enabled.
         *
         * @return `true` if configuration file scanning is enabled, `false` otherwise.
         */
        public boolean isEnableConfigScan() {
            return enableConfigScan;
        }

        /**
         * Sets whether configuration files should be scanned.
         *
         * @param enableConfigScan `true` to enable scanning of configuration files, `false` to disable it
         */
        public void setEnableConfigScan(boolean enableConfigScan) {
            this.enableConfigScan = enableConfigScan;
        }

        /**
         * List of configuration file paths to include when scanning configuration files.
         *
         * @return the list of configuration file paths, or {@code null} if none were specified
         */
        public List<String> getConfigPaths() {
            return configPaths;
        }

        /**
         * Sets the list of configuration file paths to consider when scanning configuration files.
         *
         * @param configPaths list of configuration file paths; may be {@code null} to clear the current setting
         */
        public void setConfigPaths(List<String> configPaths) {
            this.configPaths = configPaths;
        }
    }
}