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

    // 构造器
    public ScanRequest() {}

    public ScanRequest(String projectPath) {
        this.projectPath = projectPath;
    }

    // Getter和Setter方法
    public String getProjectPath() {
        return projectPath;
    }

    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }

    public List<String> getIncludedFiles() {
        return includedFiles;
    }

    public void setIncludedFiles(List<String> includedFiles) {
        this.includedFiles = includedFiles;
    }

    public List<String> getExcludedFiles() {
        return excludedFiles;
    }

    public void setExcludedFiles(List<String> excludedFiles) {
        this.excludedFiles = excludedFiles;
    }

    public List<RiskCategory> getRiskCategories() {
        return riskCategories;
    }

    public void setRiskCategories(List<RiskCategory> riskCategories) {
        this.riskCategories = riskCategories;
    }

    public ScanDepthConfig getDepthConfig() {
        return depthConfig;
    }

    public void setDepthConfig(ScanDepthConfig depthConfig) {
        this.depthConfig = depthConfig;
    }

    public boolean isVerboseMode() {
        return verboseMode;
    }

    public void setVerboseMode(boolean verboseMode) {
        this.verboseMode = verboseMode;
    }

    public int getTimeoutMinutes() {
        return timeoutMinutes;
    }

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

        public int getMaxCallerDepth() {
            return maxCallerDepth;
        }

        public void setMaxCallerDepth(int maxCallerDepth) {
            this.maxCallerDepth = maxCallerDepth;
        }

        public int getMaxCalleeDepth() {
            return maxCalleeDepth;
        }

        public void setMaxCalleeDepth(int maxCalleeDepth) {
            this.maxCalleeDepth = maxCalleeDepth;
        }

        public boolean isEnableConfigScan() {
            return enableConfigScan;
        }

        public void setEnableConfigScan(boolean enableConfigScan) {
            this.enableConfigScan = enableConfigScan;
        }

        public List<String> getConfigPaths() {
            return configPaths;
        }

        public void setConfigPaths(List<String> configPaths) {
            this.configPaths = configPaths;
        }
    }
}