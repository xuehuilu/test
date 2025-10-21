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
     * Provides the name of this tool.
     *
     * @return the tool name "configuration"
     */
    @Override
    public String getName() {
        return "configuration";
    }

    /**
     * Describes the tool's purpose: locating Spring Boot application configuration details such as database, cache, and message-queue settings.
     *
     * @return the human-readable description of this tool
     */
    @Override
    public String getDescription() {
        return "查找Spring Boot应用的配置信息，包括数据库、缓存、消息队列等配置";
    }

    /**
     * Execute the configuration discovery and analysis workflow for the given parameters.
     *
     * <p>Validates that {@code parameters} is a {@code ConfigurationParameters}, locates configuration
     * files in the target project, parses their contents, and optionally analyzes database, cache,
     * message-queue, and timeout-related settings depending on the parameter flags. The returned
     * result contains the discovered file list, parsed configurations, any requested analyses, and
     * the execution time.
     *
     * @param parameters tool parameters; must be an instance of {@code ConfigurationParameters}
     *                   containing the target project path, optional additional config paths,
     *                   config keys to extract, and analysis flags
     * @return a {@code ToolResult} containing aggregated data on success, or a failure result with
     *         an error message on error; the result's execution time is populated when successful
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
     * Provides the JSON Schema describing the expected parameters for this tool.
     *
     * The schema requires "projectPath" and allows optional "configPaths" and "configKeys",
     * and boolean flags "analyzeDatabase", "analyzeCache", "analyzeMessageQueue", and "analyzeTimeout"
     * (each defaulting to true). The top-level "type" is fixed to "configuration".
     *
     * @return the JSON Schema as a string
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
     * Locate Spring Boot configuration files under common resource directories and any additional specified paths.
     *
     * @param projectPath     path to the project root (absolute or relative) used as the base for standard search locations
     * @param additionalPaths optional list of file paths to include; each path is resolved relative to the project root if not absolute
     * @return a list of filesystem paths for configuration files that match known configuration filename patterns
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
     * Checks whether the given path's filename matches any of the configured configuration filename patterns.
     *
     * Patterns may include the '*' wildcard to match any sequence of characters.
     *
     * @param file the file path whose filename will be tested
     * @return `true` if the filename matches one of the configured patterns, `false` otherwise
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
     * Parse each configuration file into a map and optionally extract specified nested keys.
     *
     * @param configFiles list of file paths to configuration files to parse
     * @param configKeys optional list of dot-separated keys to extract from each parsed configuration; ignored if null or empty
     * @return a map where each file's name maps to its parsed configuration (Map<String, Object>); when {@code configKeys} are provided, an additional entry
     *         with key "{filename}_filtered" maps to a map of the extracted keys and their values for that file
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
     * Parse a single configuration file into a map of keys and values.
     *
     * Supports YAML (.yml, .yaml) and Java properties (.properties) formats; other file extensions produce an empty map.
     *
     * @param configFile the path to the configuration file to parse
     * @return a map representing the parsed configuration; an empty map for unsupported file types
     * @throws IOException if an I/O error occurs while reading or parsing the file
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
     * Load a YAML file and return its root mapping as a Map.
     *
     * @param yamlFile the filesystem path of the YAML file to parse
     * @return the root mapping as a Map<String, Object>, or an empty map if the YAML root is not a mapping
     * @throws IOException if an I/O error occurs while reading the file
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
     * Parses a Java properties file into a map of property names to their string values.
     *
     * @param propertiesFile the path to the `.properties` file to parse
     * @return a map where each property name maps to its corresponding string value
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
     * Retrieve a value from a nested configuration map using a dot-separated key path.
     *
     * @param config the top-level configuration map to search
     * @param key dot-separated path (for example, "spring.datasource.url") identifying the nested value
     * @return the value at the specified path, or `null` if any segment is missing or an intermediate value is not a map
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
     * Extracts database-related configuration fragments from aggregated configurations.
     *
     * @param configurations a map of configuration sources (typically filename -> parsed config map)
     * @return a map containing any found database configuration entries; possible keys include
     *         "datasource", "jpa", and "mybatis" with their corresponding configuration objects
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
     * Extracts cache-related settings from the provided parsed configurations.
     *
     * @param configurations a map of configuration identifiers to their parsed configuration data to search for cache settings
     * @return a map containing found cache entries: key "redis" for Redis settings and key "cache" for Spring cache settings; empty if none found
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
     * Collects message-queue related configuration entries from parsed configurations.
     *
     * @param configurations a map of parsed configuration sources keyed by file name or section
     * @return a map containing any discovered message-queue settings; may include keys `"rabbitmq"` and `"kafka"` with their corresponding configuration objects, or be empty if none found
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
     * Extracts timeout-related configuration entries (HTTP client and server) from aggregated configurations.
     *
     * @param configurations map of parsed configuration sources keyed by filename or identifier
     * @return a map containing any found timeout-related settings under the keys "httpclient" and/or "server"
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
     * Searches the provided parsed configurations for the first occurrence of a nested value identified by a dot-separated key.
     *
     * @param configurations a map of parsed configuration sources (typically filename -> configuration map)
     * @param key a dot-separated path (e.g., "spring.datasource.url") to locate within each configuration map
     * @return the first matching value found for the given key, or {@code null} if none is found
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