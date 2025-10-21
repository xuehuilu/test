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
     * Configure CORS mappings for API endpoints under /api/**.
     *
     * Allows any origin, the HTTP methods GET, POST, PUT, DELETE and OPTIONS,
     * all request headers, and credentials; sets preflight max age to 3600 seconds.
     *
     * @param registry the CorsRegistry used to register the CORS configuration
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
     * Create a Jackson ObjectMapper preconfigured with Java Time support and snake_case property naming.
     *
     * @return a Jackson ObjectMapper configured with the JavaTimeModule and SNAKE_CASE property naming strategy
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
     * Bind external configuration properties with prefix "code-scan" to a CodeScanProperties instance.
     *
     * @return a CodeScanProperties populated from properties using the "code-scan" prefix
     */
    @Bean
    @ConfigurationProperties(prefix = "code-scan")
    public CodeScanProperties codeScanProperties() {
        return new CodeScanProperties();
    }

    /**
     * Binds properties with prefix "qwen" from the environment to a QwenProperties instance.
     *
     * @return a QwenProperties instance populated from configuration properties prefixed with "qwen"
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
         * Accesses the default scanning configuration.
         *
         * @return the DefaultConfig instance that holds default scanning settings; never null.
         */
        public DefaultConfig getDefaultConfig() {
            return defaultConfig;
        }

        /**
         * Sets the default configuration for code scanning.
         *
         * @param defaultConfig the DefaultConfig to apply for code-scan defaults
         */
        public void setDefaultConfig(DefaultConfig defaultConfig) {
            this.defaultConfig = defaultConfig;
        }

        /**
         * Get concurrency-related configuration for code scanning.
         *
         * @return the {@link ConcurrencyConfig} containing concurrency settings
         */
        public ConcurrencyConfig getConcurrency() {
            return concurrency;
        }

        /**
         * Set the concurrency configuration used by the code-scan features.
         *
         * @param concurrency the concurrency settings (parallel file/code analysis counts and max scan tasks)
         */
        public void setConcurrency(ConcurrencyConfig concurrency) {
            this.concurrency = concurrency;
        }

        /**
         * Retrieves the cache configuration for code scan settings.
         *
         * @return the CacheConfig instance containing cache-related settings
         */
        public CacheConfig getCache() {
            return cache;
        }

        /**
         * Sets the cache configuration used by the code scan components.
         *
         * @param cache the CacheConfig containing scan result TTL and maximum cache size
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
             * Maximum depth used when traversing caller call chains in the default configuration.
             *
             * @return the maximum caller depth
             */
            public int getMaxCallerDepth() {
                return maxCallerDepth;
            }

            /**
             * Set the maximum depth to traverse caller call chains during scanning.
             *
             * @param maxCallerDepth the maximum caller depth
             */
            public void setMaxCallerDepth(int maxCallerDepth) {
                this.maxCallerDepth = maxCallerDepth;
            }

            /**
             * Retrieve the maximum allowed callee depth for the default configuration.
             *
             * @return the maximum callee depth (number of nested callee levels)
             */
            public int getMaxCalleeDepth() {
                return maxCalleeDepth;
            }

            /**
             * Sets the maximum callee depth used during code scanning.
             *
             * @param maxCalleeDepth maximum number of callee levels to traverse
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
             * Enable or disable configuration scanning.
             *
             * @param enableConfigScan `true` to enable configuration scanning, `false` to disable it
             */
            public void setEnableConfigScan(boolean enableConfigScan) {
                this.enableConfigScan = enableConfigScan;
            }

            /**
             * Gets the configured timeout duration expressed in minutes.
             *
             * @return the timeout duration in minutes
             */
            public int getTimeoutMinutes() {
                return timeoutMinutes;
            }

            /**
             * Set the timeout duration in minutes.
             *
             * @param timeoutMinutes the timeout duration in minutes
             */
            public void setTimeoutMinutes(int timeoutMinutes) {
                this.timeoutMinutes = timeoutMinutes;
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
             * Set whether verbose mode is enabled.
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
             * Gets the configured level of parallelism for file scanning.
             *
             * @return the number of parallel file scan threads
             */
            public int getFileScanParallel() {
                return fileScanParallel;
            }

            /**
             * Sets the number of concurrent file scan tasks to use.
             *
             * @param fileScanParallel the desired number of parallel file scan workers
             */
            public void setFileScanParallel(int fileScanParallel) {
                this.fileScanParallel = fileScanParallel;
            }

            /**
             * Gets the configured parallelism level for code analysis tasks.
             *
             * @return the maximum number of code analysis tasks that may run concurrently
             */
            public int getCodeAnalysisParallel() {
                return codeAnalysisParallel;
            }

            /**
             * Set the number of parallel code analysis workers.
             *
             * @param codeAnalysisParallel the maximum number of concurrent code analysis tasks
             */
            public void setCodeAnalysisParallel(int codeAnalysisParallel) {
                this.codeAnalysisParallel = codeAnalysisParallel;
            }

            /**
             * Maximum number of concurrent scan tasks.
             *
             * @return the maximum number of concurrent scan tasks
             */
            public int getMaxScanTasks() {
                return maxScanTasks;
            }

            /**
             * Sets the maximum number of concurrent scan tasks.
             *
             * @param maxScanTasks the maximum number of concurrent scan tasks
             */
            public void setMaxScanTasks(int maxScanTasks) {
                this.maxScanTasks = maxScanTasks;
            }
        }

        public static class CacheConfig {
            private long scanResultTtl = 3600;
            private int maxCacheSize = 1000;

            /**
             * Get the time-to-live for cached scan results, in seconds.
             *
             * @return the scan result time-to-live in seconds
             */
            public long getScanResultTtl() {
                return scanResultTtl;
            }

            /**
             * Set the time-to-live for cached scan results, in seconds.
             *
             * @param scanResultTtl the time-to-live for cached scan results in seconds
             */
            public void setScanResultTtl(long scanResultTtl) {
                this.scanResultTtl = scanResultTtl;
            }

            /**
             * The configured maximum number of cached scan results.
             *
             * @return the maximum number of entries the scan result cache may hold
             */
            public int getMaxCacheSize() {
                return maxCacheSize;
            }

            /**
             * Set the maximum number of cached scan results.
             *
             * @param maxCacheSize the maximum number of cached scan results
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
         * Accesses the API configuration used by QwenProperties.
         *
         * @return the {@link ApiConfig} containing the URL and API key for the Qwen service
         */
        public ApiConfig getApi() {
            return api;
        }

        /**
         * Set the API configuration for Qwen properties.
         *
         * @param api the ApiConfig containing the service URL and API key
         */
        public void setApi(ApiConfig api) {
            this.api = api;
        }

        /**
         * Get the model identifier used for Qwen API requests.
         *
         * @return the model identifier (e.g. "qwen-max")
         */
        public String getModel() {
            return model;
        }

        /**
         * Set the model identifier used for Qwen requests.
         *
         * @param model the model name or identifier (for example, "qwen-max")
         */
        public void setModel(String model) {
            this.model = model;
        }

        /**
         * Obtain the configured timeout for Qwen requests in seconds.
         *
         * @return the timeout value in seconds
         */
        public int getTimeout() {
            return timeout;
        }

        /**
         * Set the timeout value for Qwen properties.
         *
         * @param timeout the timeout in seconds
         */
        public void setTimeout(int timeout) {
            this.timeout = timeout;
        }

        public static class ApiConfig {
            private String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";
            private String key;

            /**
             * The API endpoint URL used for text-generation requests.
             *
             * @return the configured API URL
             */
            public String getUrl() {
                return url;
            }

            /**
             * Set the API endpoint URL used by the client.
             *
             * @param url the full endpoint URL for the API
             */
            public void setUrl(String url) {
                this.url = url;
            }

            /**
             * Returns the API key used to authenticate requests to the remote service.
             *
             * @return the API key, or {@code null} if not configured
             */
            public String getKey() {
                return key;
            }

            /**
             * Set the API key used to authenticate requests to the Qwen service.
             *
             * @param key the API key string
             */
            public void setKey(String key) {
                this.key = key;
            }
        }
    }
}