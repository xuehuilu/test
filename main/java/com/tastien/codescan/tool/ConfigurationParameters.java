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

    /**
     * Constructs a ConfigurationParameters instance and sets its tool type to "configuration".
     */
    public ConfigurationParameters() {
        setType("configuration");
    }

    /**
     * Gets the configured project path for the configuration scan.
     *
     * @return the project path as a string, or `null` if not set
     */
    public String getProjectPath() {
        return projectPath;
    }

    /**
     * Sets the filesystem path to the project root used by the configuration scanner.
     *
     * @param projectPath the project root path to analyze
     */
    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }

    /**
     * Gets the list of configuration file paths to scan.
     *
     * @return the list of configuration file paths, or {@code null} if none are configured
     */
    public List<String> getConfigPaths() {
        return configPaths;
    }

    /**
     * Sets the list of configuration file paths to scan.
     *
     * @param configPaths list of configuration file paths for the project
     */
    public void setConfigPaths(List<String> configPaths) {
        this.configPaths = configPaths;
    }

    /**
     * Retrieves the configuration keys to extract or analyze.
     *
     * @return the list of configuration keys
     */
    public List<String> getConfigKeys() {
        return configKeys;
    }

    /**
     * Set the configuration keys to extract or analyze from configuration files.
     *
     * @param configKeys the list of configuration keys to use
     */
    public void setConfigKeys(List<String> configKeys) {
        this.configKeys = configKeys;
    }

    /**
     * Whether database analysis is enabled.
     *
     * @return `true` if database analysis is enabled, `false` otherwise.
     */
    public boolean isAnalyzeDatabase() {
        return analyzeDatabase;
    }

    /**
     * Set whether database analysis is enabled.
     *
     * @param analyzeDatabase `true` to enable database analysis, `false` to disable it
     */
    public void setAnalyzeDatabase(boolean analyzeDatabase) {
        this.analyzeDatabase = analyzeDatabase;
    }

    /**
     * Indicates whether cache analysis is enabled for the configuration scan.
     *
     * @return {@code true} if cache analysis is enabled, {@code false} otherwise.
     */
    public boolean isAnalyzeCache() {
        return analyzeCache;
    }

    /**
     * Enable or disable analysis of cache configuration.
     *
     * @param analyzeCache `true` to enable cache analysis, `false` to disable it
     */
    public void setAnalyzeCache(boolean analyzeCache) {
        this.analyzeCache = analyzeCache;
    }

    /**
     * Indicates whether message queue analysis is enabled.
     *
     * @return `true` if message queue analysis is enabled, `false` otherwise.
     */
    public boolean isAnalyzeMessageQueue() {
        return analyzeMessageQueue;
    }

    /**
     * Enable or disable analysis of message queue configuration during scanning.
     *
     * @param analyzeMessageQueue true to enable message queue analysis, false to disable it
     */
    public void setAnalyzeMessageQueue(boolean analyzeMessageQueue) {
        this.analyzeMessageQueue = analyzeMessageQueue;
    }

    /**
     * Indicates whether timeout analysis is enabled.
     *
     * @return `true` if timeout analysis is enabled, `false` otherwise.
     */
    public boolean isAnalyzeTimeout() {
        return analyzeTimeout;
    }

    /**
     * Enable or disable timeout analysis.
     *
     * @param analyzeTimeout true to enable analysis of timeouts, false to disable it
     */
    public void setAnalyzeTimeout(boolean analyzeTimeout) {
        this.analyzeTimeout = analyzeTimeout;
    }
}