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
     * Constructs a ConfigurationParameters instance with default settings.
     *
     * Initializes the parameter type to "configuration" and leaves analysis toggles at their defaults (database, cache, message queue, and timeout enabled).
     */
    public ConfigurationParameters() {
        setType("configuration");
    }

    /**
     * Project path used as the root for scanning configuration files.
     *
     * @return the project's path (absolute or relative) to scan for configuration files
     */
    public String getProjectPath() {
        return projectPath;
    }

    /**
     * Set the project root path used to locate files for configuration analysis.
     *
     * @param projectPath the file system path to the project root (absolute or relative)
     */
    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }

    /**
     * Retrieve the list of configuration file paths configured for the project.
     *
     * @return the list of configuration file paths, or null if none have been set.
     */
    public List<String> getConfigPaths() {
        return configPaths;
    }

    /**
     * Set the list of configuration file paths to search.
     *
     * @param configPaths a list of configuration file paths or path patterns
     */
    public void setConfigPaths(List<String> configPaths) {
        this.configPaths = configPaths;
    }

    /**
     * Gets the list of configuration keys used to locate configuration entries in the project.
     *
     * @return the list of configuration keys, or {@code null} if none are set
     */
    public List<String> getConfigKeys() {
        return configKeys;
    }

    /**
     * Set the list of configuration keys to search for during analysis.
     *
     * @param configKeys the configuration keys to include; may be null to clear the list
     */
    public void setConfigKeys(List<String> configKeys) {
        this.configKeys = configKeys;
    }

    /**
     * Determines whether database analysis is enabled.
     *
     * @return true if database analysis is enabled, false otherwise.
     */
    public boolean isAnalyzeDatabase() {
        return analyzeDatabase;
    }

    /**
     * Sets whether database-related configuration should be analyzed.
     *
     * @param analyzeDatabase true to analyze database-related configuration, false otherwise
     */
    public void setAnalyzeDatabase(boolean analyzeDatabase) {
        this.analyzeDatabase = analyzeDatabase;
    }

    /**
     * Whether cache analysis is enabled.
     *
     * @return `true` if cache analysis is enabled, `false` otherwise.
     */
    public boolean isAnalyzeCache() {
        return analyzeCache;
    }

    /**
     * Enable or disable cache analysis for the configuration search tool.
     *
     * @param analyzeCache true to analyze cache-related configuration, false to skip cache analysis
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
     * Sets whether message-queue analysis is enabled.
     *
     * @param analyzeMessageQueue true to enable message queue analysis, false otherwise
     */
    public void setAnalyzeMessageQueue(boolean analyzeMessageQueue) {
        this.analyzeMessageQueue = analyzeMessageQueue;
    }

    /**
     * Whether timeout analysis is enabled.
     *
     * @return `true` if timeout analysis is enabled, `false` otherwise.
     */
    public boolean isAnalyzeTimeout() {
        return analyzeTimeout;
    }

    /**
     * Set whether timeout analysis is enabled.
     *
     * @param analyzeTimeout true to enable timeout analysis, false to disable it
     */
    public void setAnalyzeTimeout(boolean analyzeTimeout) {
        this.analyzeTimeout = analyzeTimeout;
    }
}