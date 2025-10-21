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
     * 配置CORS跨域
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
     * 配置Jackson ObjectMapper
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
     * 代码扫描配置属性
     */
    @Bean
    @ConfigurationProperties(prefix = "code-scan")
    public CodeScanProperties codeScanProperties() {
        return new CodeScanProperties();
    }

    /**
     * Qwen API配置属性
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

        public DefaultConfig getDefaultConfig() {
            return defaultConfig;
        }

        public void setDefaultConfig(DefaultConfig defaultConfig) {
            this.defaultConfig = defaultConfig;
        }

        public ConcurrencyConfig getConcurrency() {
            return concurrency;
        }

        public void setConcurrency(ConcurrencyConfig concurrency) {
            this.concurrency = concurrency;
        }

        public CacheConfig getCache() {
            return cache;
        }

        public void setCache(CacheConfig cache) {
            this.cache = cache;
        }

        public static class DefaultConfig {
            private int maxCallerDepth = 3;
            private int maxCalleeDepth = 3;
            private boolean enableConfigScan = true;
            private int timeoutMinutes = 30;
            private boolean verboseMode = false;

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

            public int getTimeoutMinutes() {
                return timeoutMinutes;
            }

            public void setTimeoutMinutes(int timeoutMinutes) {
                this.timeoutMinutes = timeoutMinutes;
            }

            public boolean isVerboseMode() {
                return verboseMode;
            }

            public void setVerboseMode(boolean verboseMode) {
                this.verboseMode = verboseMode;
            }
        }

        public static class ConcurrencyConfig {
            private int fileScanParallel = 5;
            private int codeAnalysisParallel = 3;
            private int maxScanTasks = 10;

            public int getFileScanParallel() {
                return fileScanParallel;
            }

            public void setFileScanParallel(int fileScanParallel) {
                this.fileScanParallel = fileScanParallel;
            }

            public int getCodeAnalysisParallel() {
                return codeAnalysisParallel;
            }

            public void setCodeAnalysisParallel(int codeAnalysisParallel) {
                this.codeAnalysisParallel = codeAnalysisParallel;
            }

            public int getMaxScanTasks() {
                return maxScanTasks;
            }

            public void setMaxScanTasks(int maxScanTasks) {
                this.maxScanTasks = maxScanTasks;
            }
        }

        public static class CacheConfig {
            private long scanResultTtl = 3600;
            private int maxCacheSize = 1000;

            public long getScanResultTtl() {
                return scanResultTtl;
            }

            public void setScanResultTtl(long scanResultTtl) {
                this.scanResultTtl = scanResultTtl;
            }

            public int getMaxCacheSize() {
                return maxCacheSize;
            }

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

        public ApiConfig getApi() {
            return api;
        }

        public void setApi(ApiConfig api) {
            this.api = api;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public int getTimeout() {
            return timeout;
        }

        public void setTimeout(int timeout) {
            this.timeout = timeout;
        }

        public static class ApiConfig {
            private String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";
            private String key;

            public String getUrl() {
                return url;
            }

            public void setUrl(String url) {
                this.url = url;
            }

            public String getKey() {
                return key;
            }

            public void setKey(String key) {
                this.key = key;
            }
        }
    }
}