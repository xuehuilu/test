package com.tastien.codescan;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Tastien 代码扫描Agent应用程序主入口
 * 
 * 这是一个基于Spring Boot的代码可靠性分析Agent，集成了Qwen3-32B模型
 * 提供代码风险扫描和分析功能
 */
@SpringBootApplication
@EnableConfigurationProperties
public class TastienCodeScanAgentApplication {
    
    private static final Logger logger = LoggerFactory.getLogger(TastienCodeScanAgentApplication.class);

    /**
     * Application entry point that bootstraps the Tastien Code Scan Agent and logs startup information.
     *
     * <p>Starts the Spring Boot application, determines protocol, port, and context path from the environment,
     * attempts to resolve the host address, and logs local/external access URLs, active profiles, API documentation URL,
     * and a list of available API endpoints. On any startup failure the process exits with status 1.</p>
     *
     * @param args command-line arguments forwarded to SpringApplication.run
     */
    public static void main(String[] args) {
        try {
            // 启动Spring Boot应用
            ConfigurableApplicationContext context = SpringApplication.run(TastienCodeScanAgentApplication.class, args);
            
            // 获取环境信息
            Environment env = context.getEnvironment();
            String protocol = "http";
            if (env.getProperty("server.ssl.key-store") != null) {
                protocol = "https";
            }
            
            String serverPort = env.getProperty("server.port", "8080");
            String contextPath = env.getProperty("server.servlet.context-path", "");
            String hostAddress = "localhost";
            
            try {
                hostAddress = InetAddress.getLocalHost().getHostAddress();
            } catch (UnknownHostException e) {
                logger.warn("无法获取主机地址，使用localhost", e);
            }
            
            // 打印启动信息
            logger.info("\n----------------------------------------------------------\n\t" +
                    "Tastien Code Scan Agent 启动成功! 访问地址:\n\t" +
                    "本地访问: \t{}://localhost:{}{}\n\t" +
                    "外部访问: \t{}://{}:{}{}\n\t" +
                    "Profile(s): \t{}\n\t" +
                    "API文档: \t{}://{}:{}{}/swagger-ui.html\n" +
                    "----------------------------------------------------------",
                protocol,
                serverPort,
                contextPath,
                protocol,
                hostAddress,
                serverPort,
                contextPath,
                env.getActiveProfiles().length == 0 ? env.getDefaultProfiles() : env.getActiveProfiles(),
                protocol,
                hostAddress,
                serverPort,
                contextPath
            );
            
            // 输出可用的API端点
            logger.info("\n可用的API端点:\n" +
                    "\t健康检查: \tGET  {}/api/v1/code-scan/health\n" +
                    "\t启动扫描: \tPOST {}/api/v1/code-scan/scan\n" +
                    "\t获取结果: \tGET  {}/api/v1/code-scan/scan/{{scanId}}\n" +
                    "\t风险类别: \tGET  {}/api/v1/code-scan/risk-categories\n" +
                    "\t可用工具: \tGET  {}/api/v1/code-scan/tools",
                contextPath, contextPath, contextPath, contextPath, contextPath
            );
            
        } catch (Exception e) {
            logger.error("应用程序启动失败", e);
            System.exit(1);
        }
    }
}