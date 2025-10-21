package com.tastien.codescan.tool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 配置查找工具
 * 用于查找Spring Boot应用的配置信息
 */
@Component
public class ConfigurationTool implements AgentTool {
    
    private static final Logger logger = LoggerFactory.getLogger(ConfigurationTool.class);
    
    private static final List<String> CONFIG_FILE_PATTERNS = Arrays.asList(
        "application.properties",
        "application.yml",
        "application.yaml",
        "application-*.properties",
        "application-*.yml", 
        "application-*.yaml",
        "bootstrap.properties",
        "bootstrap.yml",
        "bootstrap.yaml"
    );

    /**
     * Provide the tool's name.
     *
     * @return the tool name "configuration".
     */
    @Override
    public String getName() {
        return "configuration";
    }

    /**
     * Locate Spring Boot application configuration such as database, cache, and message queue settings.
     *
     * @return a short human-readable description of the tool's purpose
     */
    @Override
    public String getDescription() {
        return "查找Spring Boot应用的配置信息，包括数据库、缓存、消息队列等配置";
    }

    /**
     * Executes the configuration discovery and analysis workflow for a project.
     *
     * Parses configuration files found under the given project path (and any additional paths),
     * aggregates parsed configurations, and optionally analyzes database, cache, message queue,
     * and timeout-related settings according to the provided parameters.
     *
     * @param parameters a {@code ConfigurationParameters} instance describing the project path,
     *                   optional additional config paths and keys to extract, and boolean flags
     *                   controlling which analyses to run; if a different parameter type is
     *                   supplied the method returns a failure ToolResult.
     * @return a {@code ToolResult} containing a map with keys:
     *         - "configFiles": list of discovered configuration file paths (strings),
     *         - "configurations": map of parsed configurations per file,
     *         - "databaseConfig" (optional): database-related findings,
     *         - "cacheConfig" (optional): cache-related findings,
     *         - "messageQueueConfig" (optional): message-queue-related findings,
     *         - "timeoutConfig" (optional): timeout-related findings;
     *         on error returns a failure ToolResult with an error message.
     */
    @Override
    public ToolResult execute(ToolParameters parameters) {
        if (!(parameters instanceof ConfigurationParameters)) {
            return ToolResult.failure("参数类型错误，期望ConfigurationParameters");
        }
        
        ConfigurationParameters params = (ConfigurationParameters) parameters;
        long startTime = System.currentTimeMillis();
        
        try {
            Map<String, Object> result = new HashMap<>();
            
            // 查找配置文件
            List<Path> configFiles = findConfigurationFiles(params.getProjectPath(), params.getConfigPaths());
            result.put("configFiles", configFiles.stream()
                .map(Path::toString)
                .collect(Collectors.toList()));
            
            // 解析配置内容
            Map<String, Object> configurations = parseConfigurations(configFiles, params.getConfigKeys());
            result.put("configurations", configurations);
            
            // 分析特定类型的配置
            if (params.isAnalyzeDatabase()) {
                result.put("databaseConfig", analyzeDatabaseConfig(configurations));
            }
            
            if (params.isAnalyzeCache()) {
                result.put("cacheConfig", analyzeCacheConfig(configurations));
            }
            
            if (params.isAnalyzeMessageQueue()) {
                result.put("messageQueueConfig", analyzeMessageQueueConfig(configurations));
            }
            
            if (params.isAnalyzeTimeout()) {
                result.put("timeoutConfig", analyzeTimeoutConfig(configurations));
            }
            
            ToolResult toolResult = ToolResult.success(result);
            toolResult.setExecutionTime(System.currentTimeMillis() - startTime);
            return toolResult;
            
        } catch (Exception e) {
            logger.error("执行配置查找工具失败", e);
            return ToolResult.failure("执行失败: " + e.getMessage());
        }
    }

    /**
     * Provide the JSON Schema that describes the parameters accepted by this tool.
     *
     * <p>The schema requires "projectPath" and documents optional fields:
     * "configPaths" (additional config file paths), "configKeys" (specific keys to extract),
     * and boolean analysis flags "analyzeDatabase", "analyzeCache", "analyzeMessageQueue",
     * and "analyzeTimeout" (all default to true).
     *
     * @return a JSON string containing the parameters schema for the configuration tool
     */
    @Override
    public String getParametersSchema() {
        return """
            {
              "type": "object",
              "properties": {
                "type": {"type": "string", "const": "configuration"},
                "projectPath": {"type": "string", "description": "项目根路径"},
                "configPaths": {"type": "array", "items": {"type": "string"}, "description": "额外的配置文件路径"},
                "configKeys": {"type": "array", "items": {"type": "string"}, "description": "要查找的特定配置键"},
                "analyzeDatabase": {"type": "boolean", "description": "是否分析数据库配置", "default": true},
                "analyzeCache": {"type": "boolean", "description": "是否分析缓存配置", "default": true},
                "analyzeMessageQueue": {"type": "boolean", "description": "是否分析消息队列配置", "default": true},
                "analyzeTimeout": {"type": "boolean", "description": "是否分析超时配置", "default": true}
              },
              "required": ["projectPath"]
            }
            """;
    }

    /**
     * Locate Spring Boot configuration files under common resource directories and any additional paths.
     *
     * @param projectPath     the root path of the project to search (absolute or relative)
     * @param additionalPaths optional list of specific file paths to include; paths that are not absolute are resolved relative to {@code projectPath}
     * @return a list of filesystem Paths for configuration files that match known configuration patterns
     * @throws IOException if an I/O error occurs while accessing the filesystem during the search
     */
    private List<Path> findConfigurationFiles(String projectPath, List<String> additionalPaths) throws IOException {
        List<Path> configFiles = new ArrayList<>();
        Path projectDir = Paths.get(projectPath);
        
        // 查找标准配置文件位置
        List<String> searchPaths = Arrays.asList(
            "src/main/resources",
            "src/main/resources/config",
            "config",
            "."
        );
        
        for (String searchPath : searchPaths) {
            Path configDir = projectDir.resolve(searchPath);
            if (Files.exists(configDir) && Files.isDirectory(configDir)) {
                try {
                    Files.walk(configDir, 2)
                        .filter(Files::isRegularFile)
                        .filter(this::isConfigFile)
                        .forEach(configFiles::add);
                } catch (IOException e) {
                    logger.warn("扫描配置目录失败: {}", configDir, e);
                }
            }
        }
        
        // 查找额外指定的配置文件
        if (additionalPaths != null) {
            for (String additionalPath : additionalPaths) {
                Path path = Paths.get(additionalPath);
                if (!path.isAbsolute()) {
                    path = projectDir.resolve(path);
                }
                if (Files.exists(path) && Files.isRegularFile(path)) {
                    configFiles.add(path);
                }
            }
        }
        
        return configFiles;
    }

    /**
     * Determine whether the given file's name matches any known configuration file patterns.
     *
     * @param file the file path to check
     * @return `true` if the file name matches a configured pattern (supports `*` wildcards), `false` otherwise
     */
    private boolean isConfigFile(Path file) {
        String fileName = file.getFileName().toString();
        return CONFIG_FILE_PATTERNS.stream()
            .anyMatch(pattern -> {
                if (pattern.contains("*")) {
                    String regex = pattern.replace("*", ".*");
                    return fileName.matches(regex);
                } else {
                    return fileName.equals(pattern);
                }
            });
    }

    /**
     * Parse multiple configuration files into a map of their parsed contents and, if requested, extract specific keys.
     *
     * @param configFiles list of paths to configuration files to parse
     * @param configKeys optional list of dot-separated keys to extract from each parsed configuration; if provided,
     *                   a second entry named "<filename>_filtered" will be added for each file containing found key-value pairs
     * @return a map where each file's name maps to its parsed configuration (as a Map<String, Object>); when configKeys are
     *         provided, additional entries with the file name suffixed by "_filtered" contain only the extracted key-value pairs
     */
    private Map<String, Object> parseConfigurations(List<Path> configFiles, List<String> configKeys) {
        Map<String, Object> allConfigurations = new HashMap<>();
        
        for (Path configFile : configFiles) {
            try {
                Map<String, Object> config = parseConfigFile(configFile);
                allConfigurations.put(configFile.getFileName().toString(), config);
                
                // 如果指定了特定的配置键，则提取这些配置
                if (configKeys != null && !configKeys.isEmpty()) {
                    Map<String, Object> filteredConfig = new HashMap<>();
                    for (String key : configKeys) {
                        Object value = getNestedValue(config, key);
                        if (value != null) {
                            filteredConfig.put(key, value);
                        }
                    }
                    allConfigurations.put(configFile.getFileName().toString() + "_filtered", filteredConfig);
                }
                
            } catch (Exception e) {
                logger.warn("解析配置文件失败: {}", configFile, e);
            }
        }
        
        return allConfigurations;
    }

    /**
     * Parse a single configuration file into a map representation.
     *
     * Parses the file at the given path according to its extension: YAML (.yml/.yaml) or Java properties (.properties).
     *
     * @param configFile the path to the configuration file to parse
     * @return a map containing the file's configuration keys and values; an empty map if the file type is unsupported or no content is parsed
     * @throws IOException if an I/O error occurs while reading the file
     */
    private Map<String, Object> parseConfigFile(Path configFile) throws IOException {
        String fileName = configFile.getFileName().toString();
        
        if (fileName.endsWith(".yml") || fileName.endsWith(".yaml")) {
            return parseYamlFile(configFile);
        } else if (fileName.endsWith(".properties")) {
            return parsePropertiesFile(configFile);
        }
        
        return new HashMap<>();
    }

    /**
     * Parse a YAML file and produce a map of its top-level mapping.
     *
     * @param yamlFile the path to the YAML file to parse
     * @return a Map containing the YAML's top-level keys and values; empty if the file does not contain a mapping
     * @throws IOException if the file cannot be read
     */
    private Map<String, Object> parseYamlFile(Path yamlFile) throws IOException {
        try (InputStream inputStream = Files.newInputStream(yamlFile)) {
            Yaml yaml = new Yaml();
            Object data = yaml.load(inputStream);
            if (data instanceof Map) {
                return (Map<String, Object>) data;
            }
        }
        return new HashMap<>();
    }

    /**
     * Parse a Java properties file into a map of property keys to their values.
     *
     * @param propertiesFile the path to the .properties file to parse
     * @return a map where each key is a property name and each value is the property's string value
     * @throws IOException if an I/O error occurs while reading the file
     */
    private Map<String, Object> parsePropertiesFile(Path propertiesFile) throws IOException {
        Properties properties = new Properties();
        try (InputStream inputStream = Files.newInputStream(propertiesFile)) {
            properties.load(inputStream);
        }
        
        Map<String, Object> result = new HashMap<>();
        for (String key : properties.stringPropertyNames()) {
            result.put(key, properties.getProperty(key));
        }
        return result;
    }

    /**
     * Retrieve a nested value from a hierarchical map using a dot-separated key.
     *
     * @param config the root map containing nested maps as values
     * @param key    the dot-separated path (e.g., "spring.datasource.url") to the desired value
     * @return       the value at the specified path, or `null` if any segment is missing or an intermediate value is not a map
     */
    private Object getNestedValue(Map<String, Object> config, String key) {
        String[] keys = key.split("\\.");
        Object current = config;
        
        for (String k : keys) {
            if (current instanceof Map) {
                current = ((Map<?, ?>) current).get(k);
            } else {
                return null;
            }
        }
        
        return current;
    }

    /**
     * Extracts database-related configuration sections from aggregated configuration maps.
     *
     * @param configurations a map of parsed configuration objects keyed by filename (each value typically a nested map)
     * @return a map containing any discovered database configuration entries; possible keys include "datasource", "jpa", and "mybatis"
     */
    private Map<String, Object> analyzeDatabaseConfig(Map<String, Object> configurations) {
        Map<String, Object> dbConfig = new HashMap<>();
        
        // 查找Spring数据源配置
        Object datasource = findConfigValue(configurations, "spring.datasource");
        if (datasource != null) {
            dbConfig.put("datasource", datasource);
        }
        
        // 查找JPA配置
        Object jpa = findConfigValue(configurations, "spring.jpa");
        if (jpa != null) {
            dbConfig.put("jpa", jpa);
        }
        
        // 查找MyBatis配置
        Object mybatis = findConfigValue(configurations, "mybatis");
        if (mybatis != null) {
            dbConfig.put("mybatis", mybatis);
        }
        
        return dbConfig;
    }

    /**
     * Extracts cache-related settings from the aggregated configuration map.
     *
     * @param configurations aggregated per-file configuration data keyed by file name
     * @return a map containing any discovered cache configuration entries:
     *         "redis" for values under "spring.redis" and "cache" for values under "spring.cache"; empty if none found
     */
    private Map<String, Object> analyzeCacheConfig(Map<String, Object> configurations) {
        Map<String, Object> cacheConfig = new HashMap<>();
        
        // 查找Redis配置
        Object redis = findConfigValue(configurations, "spring.redis");
        if (redis != null) {
            cacheConfig.put("redis", redis);
        }
        
        // 查找缓存配置
        Object cache = findConfigValue(configurations, "spring.cache");
        if (cache != null) {
            cacheConfig.put("cache", cache);
        }
        
        return cacheConfig;
    }

    /**
         * Extracts message queue-related configuration entries from the aggregated parsed configurations.
         *
         * @param configurations aggregated map of parsed configuration sections (typically keyed by file name)
         * @return a map containing discovered message-queue configurations; may include the keys `"rabbitmq"` and/or `"kafka"` with their corresponding values, or be empty if none were found
         */
    private Map<String, Object> analyzeMessageQueueConfig(Map<String, Object> configurations) {
        Map<String, Object> mqConfig = new HashMap<>();
        
        // 查找RabbitMQ配置
        Object rabbitmq = findConfigValue(configurations, "spring.rabbitmq");
        if (rabbitmq != null) {
            mqConfig.put("rabbitmq", rabbitmq);
        }
        
        // 查找Kafka配置
        Object kafka = findConfigValue(configurations, "spring.kafka");
        if (kafka != null) {
            mqConfig.put("kafka", kafka);
        }
        
        return mqConfig;
    }

    /**
     * Extracts timeout-related configuration entries from the aggregated configurations.
     *
     * @param configurations a map of parsed configuration sections keyed by file name
     * @return a map containing found timeout-related entries (e.g. `"httpclient"` and/or `"server"`), empty if none found
     */
    private Map<String, Object> analyzeTimeoutConfig(Map<String, Object> configurations) {
        Map<String, Object> timeoutConfig = new HashMap<>();
        
        // 查找HTTP客户端超时配置
        Object httpClient = findConfigValue(configurations, "spring.httpclient");
        if (httpClient != null) {
            timeoutConfig.put("httpclient", httpClient);
        }
        
        // 查找服务器超时配置
        Object server = findConfigValue(configurations, "server");
        if (server != null) {
            timeoutConfig.put("server", server);
        }
        
        return timeoutConfig;
    }

    /**
     * Locate a configuration value identified by a dot-separated key across the provided configuration maps.
     *
     * @param configurations a map of parsed configuration sections (typically keyed by filename) to their value maps
     * @param key            a dot-separated path (e.g. "spring.datasource.url") to look up within each configuration map
     * @return               the first matching value found for the key, or {@code null} if none is found
     */
    private Object findConfigValue(Map<String, Object> configurations, String key) {
        for (Object config : configurations.values()) {
            if (config instanceof Map) {
                Object value = getNestedValue((Map<String, Object>) config, key);
                if (value != null) {
                    return value;
                }
            }
        }
        return null;
    }
}