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
 * Creates a/**
 * Creates a new ScanRequest initialized with default configuration.
 *
 * The instance has no projectPath assigned; optional settings use their defaults
 * (verboseMode = false, timeoutMinutes = 30, and ScanDepthConfig default values).
    public ScanRequest() {}

    /**
     * Creates a ScanRequest initialized with the given project path.
     *
     * @param projectPath the filesystem path or repository identifier of the project to scan; must not be blank
     */
    public ScanRequest(String projectPath) {
        this.projectPath = projectPath;
    }

    /**
     * Get the project path for this scan request.
     *
     * @return the project path; must not be blank when validated
     */
    public String getProjectPath() {
        return projectPath;
    }

    /**
     * Set the project path for the scan request.
     *
     * @param projectPath the project path to scan; must not be blank
     */
    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }

    /**
     * Gets the list of file paths explicitly included in the scan.
     *
     * @return the list of included file paths, or `null` if not set; an empty list indicates no specific inclusions (the entire project will be scanned)
     */
    public List<String> getIncludedFiles() {
        return includedFiles;
    }

    /**
     * Set the list of file paths to include in the scan.
     *
     * If the provided list is null or empty, the scanner will target the entire project.
     *
     * @param includedFiles list of file paths to include; null or empty means include all project files
     */
    public void setIncludedFiles(List<String> includedFiles) {
        this.includedFiles = includedFiles;
    }

    /**
     * Retrieve the list of file paths to exclude from the scan.
     *
     * @return the excluded file paths, or `null` if none were specified
     */
    public List<String> getExcludedFiles() {
        return excludedFiles;
    }

    /**
     * Sets the list of file paths to exclude from the scan.
     *
     * @param excludedFiles list of file paths to exclude, or {@code null} to clear exclusions
     */
    public void setExcludedFiles(List<String> excludedFiles) {
        this.excludedFiles = excludedFiles;
    }

    /**
     * Gets the list of risk categories to scan.
     *
     * @return the list of risk categories to scan, or `null` if not specified (in which case all categories are scanned)
     */
    public List<RiskCategory> getRiskCategories() {
        return riskCategories;
    }

    /**
     * Set the risk categories to include in the scan.
     *
     * @param riskCategories list of risk categories to scan; if `null` or empty, all categories will be scanned
     */
    public void setRiskCategories(List<RiskCategory> riskCategories) {
        this.riskCategories = riskCategories;
    }

    /**
     * Gets the scan depth configuration for this request.
     *
     * @return the ScanDepthConfig instance configured for scanning, or `null` if none is set
     */
    public ScanDepthConfig getDepthConfig() {
        return depthConfig;
    }

    /**
     * Configure scanning depth for this request.
     *
     * @param depthConfig the ScanDepthConfig to apply; may be {@code null} to unset and rely on default depth settings
     */
    public void setDepthConfig(ScanDepthConfig depthConfig) {
        this.depthConfig = depthConfig;
    }

    /**
     * Indicates whether verbose mode is enabled.
     *
     * @return `true` if verbose mode is enabled, `false` otherwise.
     */
    public boolean isVerboseMode() {
        return verboseMode;
    }

    /**
     * Set whether the scan should run in verbose mode.
     *
     * @param verboseMode true to enable detailed scan output and diagnostics, false to disable
     */
    public void setVerboseMode(boolean verboseMode) {
        this.verboseMode = verboseMode;
    }

    /**
     * Gets the timeout for the scan request in minutes.
     *
     * @return the timeout in minutes (defaults to 30 if not explicitly set)
     */
    public int getTimeoutMinutes() {
        return timeoutMinutes;
    }

    /**
     * Sets the maximum allowed scan timeout in minutes.
     *
     * @param timeoutMinutes the timeout duration in minutes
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
         * Maximum number of caller levels to traverse when analyzing call chains.
         *
         * @return the maximum caller depth (number of levels to search upward in the call stack)
         */
        public int getMaxCallerDepth() {
            return maxCallerDepth;
        }

        /**
         * Sets the maximum depth to search upward in the call graph when scanning.
         *
         * @param maxCallerDepth maximum number of caller levels to traverse (0 means only the current method)
         */
        public void setMaxCallerDepth(int maxCallerDepth) {
            this.maxCallerDepth = maxCallerDepth;
        }

        /**
         * Maximum depth to search downward in the call graph.
         *
         * @return the maximum callee depth (number of levels to traverse downward)
         */
        public int getMaxCalleeDepth() {
            return maxCalleeDepth;
        }

        /**
         * Sets the maximum depth to search downward in the call graph.
         *
         * @param maxCalleeDepth the maximum number of callee levels to traverse
         */
        public void setMaxCalleeDepth(int maxCalleeDepth) {
            this.maxCalleeDepth = maxCalleeDepth;
        }

        /**
         * Indicates whether configuration-file scanning is enabled.
         *
         * @return `true` if configuration-file scanning is enabled, `false` otherwise.
         */
        public boolean isEnableConfigScan() {
            return enableConfigScan;
        }

        /**
         * Enable or disable scanning of configuration files.
         *
         * @param enableConfigScan `true` to include config-file scanning, `false` to exclude it
         */
        public void setEnableConfigScan(boolean enableConfigScan) {
            this.enableConfigScan = enableConfigScan;
        }

        /**
         * Gets the list of configuration file paths used during scanning.
         *
         * @return the list of configuration file paths, or {@code null} if none are set
         */
        public List<String> getConfigPaths() {
            return configPaths;
        }

        /**
         * Sets the list of configuration file paths to include in the scan.
         *
         * @param configPaths the configuration file paths, or {@code null} to clear the configured paths
         */
        public void setConfigPaths(List<String> configPaths) {
            this.configPaths = configPaths;
        }
    }
}