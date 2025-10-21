package com.tastien.codescan.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.web.reactive.config.CorsRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;

/**
 * 应用程序配置类
 */
@Configuration
public class ApplicationConfig implements WebFluxConfigurer {

    /**
     * Configure CORS for endpoints under /api/**: allow all origins and headers, permit GET, POST, PUT, DELETE, and OPTIONS,
     * enable credentials, and set preflight max age to 3600 seconds.
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
         * Create the primary Jackson ObjectMapper used for application JSON processing.
         *
         * <p>Configures support for Java 8 date/time types and a snake_case property naming strategy.</p>
         *
         * @return an ObjectMapper that supports Java 8 date/time types and uses snake_case property names
         */
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        return Jackson2ObjectMapperBuilder.json()
                .modules(new JavaTimeModule())
                .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                .build();
    }

    /**
     * Create and bind a CodeScanProperties instance to configuration properties under the "code-scan" prefix.
     *
     * @return a CodeScanProperties instance populated from properties with prefix "code-scan"
     */
    @Bean
    @ConfigurationProperties(prefix = "code-scan")
    public CodeScanProperties codeScanProperties() {
        return new CodeScanProperties();
    }

    /**
     * Configuration properties for the Qwen API.
     *
     * Binds external configuration properties with the prefix "qwen" to a QwenProperties instance.
     *
     * @return the QwenProperties populated from properties with prefix "qwen"
     */
    @Bean
    @ConfigurationProperties(prefix = "qwen")
    public QwenProperties qwenProperties() {
        return new QwenProperties();
    }

    /**
     * 代码扫描配置属性类
     */
    public static class CodeScanProperties {
        private DefaultConfig defaultConfig = new DefaultConfig();
        private ConcurrencyConfig concurrency = new ConcurrencyConfig();
        private CacheConfig cache = new CacheConfig();

        /**
         * Gets the default code-scan configuration.
         *
         * @return the DefaultConfig instance containing default scan settings
         */
        public DefaultConfig getDefaultConfig() {
            return defaultConfig;
        }

        /**
         * Sets the default scanning configuration.
         *
         * @param defaultConfig the DefaultConfig instance containing default scan settings
         */
        public void setDefaultConfig(DefaultConfig defaultConfig) {
            this.defaultConfig = defaultConfig;
        }

        /**
         * Provides the concurrency configuration used for code scanning.
         *
         * @return the ConcurrencyConfig containing parallelism and task limits (fileScanParallel, codeAnalysisParallel, maxScanTasks)
         */
        public ConcurrencyConfig getConcurrency() {
            return concurrency;
        }

        /**
         * Sets the concurrency configuration for code scanning.
         *
         * @param concurrency the concurrency settings to apply
         */
        public void setConcurrency(ConcurrencyConfig concurrency) {
            this.concurrency = concurrency;
        }

        /**
         * Provides the cache configuration for code scanning.
         *
         * @return the CacheConfig containing cache settings such as scanResultTtl (seconds) and maxCacheSize
         */
        public CacheConfig getCache() {
            return cache;
        }

        /**
         * Sets the cache configuration used by the code scan settings.
         *
         * @param cache the cache configuration containing TTL (seconds) and maximum cache size
         */
        public void setCache(CacheConfig cache) {
            this.cache = cache;
        }

        public static class DefaultConfig {
            private int maxCallerDepth = 3;
            private int maxCalleeDepth = 3;
            private boolean enableConfigScan = true;
            private int timeoutMinutes = 30;
            private boolean verboseMode = false;

            /**
             * The configured maximum depth to traverse callers when analyzing call relationships.
             *
             * @return the maximum caller depth
             */
            public int getMaxCallerDepth() {
                return maxCallerDepth;
            }

            /**
             * Set the maximum caller depth used when traversing call chains.
             *
             * @param maxCallerDepth the maximum number of caller levels to traverse (must be >= 0)
             */
            public void setMaxCallerDepth(int maxCallerDepth) {
                this.maxCallerDepth = maxCallerDepth;
            }

            /**
             * Gets the maximum callee depth used during code scanning.
             *
             * @return the maximum number of nested callee levels to traverse
             */
            public int getMaxCalleeDepth() {
                return maxCalleeDepth;
            }

            /**
             * Set the maximum depth for traversing callee relationships during code scanning.
             *
             * @param maxCalleeDepth the maximum callee traversal depth used by the scanner
             */
            public void setMaxCalleeDepth(int maxCalleeDepth) {
                this.maxCalleeDepth = maxCalleeDepth;
            }

            /**
             * Indicates whether configuration scanning is enabled.
             *
             * @return `true` if configuration scanning is enabled, `false` otherwise.
             */
            public boolean isEnableConfigScan() {
                return enableConfigScan;
            }

            /**
             * Sets whether configuration scanning is enabled.
             *
             * @param enableConfigScan true to enable configuration scanning, false to disable it
             */
            public void setEnableConfigScan(boolean enableConfigScan) {
                this.enableConfigScan = enableConfigScan;
            }

            /**
             * Timeout for scans, in minutes.
             *
             * @return the timeout value in minutes
             */
            public int getTimeoutMinutes() {
                return timeoutMinutes;
            }

            /**
             * Sets the scan timeout duration in minutes.
             *
             * @param timeoutMinutes the maximum allowed time for a scan, in minutes
             */
            public void setTimeoutMinutes(int timeoutMinutes) {
                this.timeoutMinutes = timeoutMinutes;
            }

            /**
             * Indicates whether verbose mode is enabled for default scanning configuration.
             *
             * @return `true` if verbose mode is enabled, `false` otherwise.
             */
            public boolean isVerboseMode() {
                return verboseMode;
            }

            /**
             * Enable or disable verbose mode for code scanning.
             *
             * @param verboseMode true to enable verbose mode, false to disable
             */
            public void setVerboseMode(boolean verboseMode) {
                this.verboseMode = verboseMode;
            }
        }

        public static class ConcurrencyConfig {
            private int fileScanParallel = 5;
            private int codeAnalysisParallel = 3;
            private int maxScanTasks = 10;

            /**
             * Maximum number of files to scan in parallel.
             *
             * @return the number of parallel file scan tasks configured
             */
            public int getFileScanParallel() {
                return fileScanParallel;
            }

            /**
             * Set the number of files to scan in parallel.
             *
             * @param fileScanParallel the maximum number of concurrent file scan tasks
             */
            public void setFileScanParallel(int fileScanParallel) {
                this.fileScanParallel = fileScanParallel;
            }

            /**
             * Gets the configured maximum number of concurrent code analysis tasks.
             *
             * @return the number of parallel code analysis threads allowed
             */
            public int getCodeAnalysisParallel() {
                return codeAnalysisParallel;
            }

            /**
             * Set the maximum number of concurrent code analysis tasks.
             *
             * @param codeAnalysisParallel the number of parallel code analysis threads to allow
             */
            public void setCodeAnalysisParallel(int codeAnalysisParallel) {
                this.codeAnalysisParallel = codeAnalysisParallel;
            }

            /**
             * Maximum number of concurrent scan tasks allowed.
             *
             * @return the maximum number of concurrent scan tasks
             */
            public int getMaxScanTasks() {
                return maxScanTasks;
            }

            /**
             * Set the maximum number of concurrent scan tasks allowed.
             *
             * @param maxScanTasks the maximum number of scan tasks that may run concurrently
             */
            public void setMaxScanTasks(int maxScanTasks) {
                this.maxScanTasks = maxScanTasks;
            }
        }

        public static class CacheConfig {
            private long scanResultTtl = 3600;
            private int maxCacheSize = 1000;

            /**
             * Time-to-live for cached scan results, in seconds.
             *
             * @return the time-to-live for cached scan results in seconds
             */
            public long getScanResultTtl() {
                return scanResultTtl;
            }

            /**
             * Sets the time-to-live for cached scan results in seconds.
             *
             * @param scanResultTtl the TTL value, in seconds
             */
            public void setScanResultTtl(long scanResultTtl) {
                this.scanResultTtl = scanResultTtl;
            }

            /**
             * Retrieves the configured maximum cache size.
             *
             * @return the maximum number of entries the cache may hold.
             */
            public int getMaxCacheSize() {
                return maxCacheSize;
            }

            /**
             * Sets the maximum number of entries the cache may hold.
             *
             * @param maxCacheSize the maximum cache size (number of entries)
             */
            public void setMaxCacheSize(int maxCacheSize) {
                this.maxCacheSize = maxCacheSize;
            }
        }
    }

    /**
     * Qwen API配置属性类
     */
    public static class QwenProperties {
        private ApiConfig api = new ApiConfig();
        private String model = "qwen-max";
        private int timeout = 60;

        /**
         * Accesses the API configuration for Qwen integration.
         *
         * @return the ApiConfig containing the service URL and API key
         */
        public ApiConfig getApi() {
            return api;
        }

        /**
         * Set the API configuration used for Qwen integration.
         *
         * @param api the API configuration containing the service URL and API key
         */
        public void setApi(ApiConfig api) {
            this.api = api;
        }

        /**
         * Gets the configured Qwen model identifier used for API requests.
         *
         * @return the Qwen model identifier (for example, "qwen-max")
         */
        public String getModel() {
            return model;
        }

        /**
         * Set the model identifier used for Qwen API requests.
         *
         * @param model the model name or identifier (for example, "qwen-max")
         */
        public void setModel(String model) {
            this.model = model;
        }

        /**
         * Timeout for Qwen API requests in seconds.
         *
         * @return the timeout value in seconds
         */
        public int getTimeout() {
            return timeout;
        }

        /**
         * Set the request timeout used for Qwen API calls.
         *
         * @param timeout the timeout value in seconds
         */
        public void setTimeout(int timeout) {
            this.timeout = timeout;
        }

        public static class ApiConfig {
            private String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";
            private String key;

            /**
             * Gets the API endpoint URL used for Qwen requests.
             *
             * @return the configured API URL, or {@code null} if not set
             */
            public String getUrl() {
                return url;
            }

            /**
             * Set the API endpoint URL used to call the Qwen text-generation service.
             *
             * @param url the endpoint URL for the Qwen API
             */
            public void setUrl(String url) {
                this.url = url;
            }

            /**
             * Get the API key used to authenticate requests.
             *
             * @return the API key, or {@code null} if not configured
             */
            public String getKey() {
                return key;
            }

            /**
             * Set the API key used to authenticate requests to the Qwen service.
             *
             * @param key the API key for the Qwen service
             */
            public void setKey(String key) {
                this.key = key;
            }
        }
    }
}