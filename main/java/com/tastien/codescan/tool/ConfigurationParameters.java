package com.tastien.codescan.tool;

import java.util.List;

/**
 * 配置查找工具参数
 */
public class ConfigurationParameters extends ToolParameters {
    
    private String projectPath;
    private List<String> configPaths;
    private List<String> configKeys;
    private boolean analyzeDatabase = true;
    private boolean analyzeCache = true;
    private boolean analyzeMessageQueue = true;
    private boolean analyzeTimeout = true;

    public ConfigurationParameters() {
        setType("configuration");
    }

    public String getProjectPath() {
        return projectPath;
    }

    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }

    public List<String> getConfigPaths() {
        return configPaths;
    }

    public void setConfigPaths(List<String> configPaths) {
        this.configPaths = configPaths;
    }

    public List<String> getConfigKeys() {
        return configKeys;
    }

    public void setConfigKeys(List<String> configKeys) {
        this.configKeys = configKeys;
    }

    public boolean isAnalyzeDatabase() {
        return analyzeDatabase;
    }

    public void setAnalyzeDatabase(boolean analyzeDatabase) {
        this.analyzeDatabase = analyzeDatabase;
    }

    public boolean isAnalyzeCache() {
        return analyzeCache;
    }

    public void setAnalyzeCache(boolean analyzeCache) {
        this.analyzeCache = analyzeCache;
    }

    public boolean isAnalyzeMessageQueue() {
        return analyzeMessageQueue;
    }

    public void setAnalyzeMessageQueue(boolean analyzeMessageQueue) {
        this.analyzeMessageQueue = analyzeMessageQueue;
    }

    public boolean isAnalyzeTimeout() {
        return analyzeTimeout;
    }

    public void setAnalyzeTimeout(boolean analyzeTimeout) {
        this.analyzeTimeout = analyzeTimeout;
    }
}