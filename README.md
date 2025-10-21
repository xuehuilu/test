# Tastien 代码扫描Agent

## 项目简介

Tastien 代码扫描Agent是一个基于Spring Boot的代码可靠性分析工具，集成了Qwen3-32B大语言模型，专门用于分析Java代码中的可靠性风险。该工具支持工具调用，可以查找代码运行期堆栈和Spring Boot应用配置，帮助开发者识别和修复代码中的潜在问题。

## 主要功能

- **代码可靠性扫描**：分析Java代码中的14种风险类别
- **智能工具调用**：支持堆栈追踪和配置查找工具
- **RESTful API**：提供完整的HTTP API接口
- **实时分析**：支持单个代码片段的实时分析
- **详细报告**：生成详细的风险分析报告和修复建议

## 支持的风险类别

| 风险ID | 风险类别名称 | 描述 |
|--------|-------------|------|
| 63 | 运行时异常处理 | 代码对运行时异常的捕获与处理不完整 |
| 64 | 服务降级与依赖容错 | 对关键外部依赖的确定性故障无降级方案 |
| 65 | 超时与重试机制 | 对外部依赖的调用缺少合理的超时设置 |
| 66 | 隔离设计与熔断 | 无资源隔离导致局部问题耗尽全局资源 |
| 67 | 资源生命周期管理 | 存在内存泄漏或系统资源未被正确释放 |
| 68 | 并发与锁机制 | 共享数据缺少并发保护或不合理的锁使用 |
| 69 | 数据存储交互性能 | 存在低效的数据访问模式 |
| 70 | 缓存使用模式 | 存在缓存穿透、击穿、雪崩等问题 |
| 71 | 消息队列交互模式 | 发送的消息体过大等问题 |
| 72 | 算法与业务逻辑效率 | 核心代码路径中存在高时间复杂度算法 |
| 73 | 数据操作原子性与事务 | 多步写操作未被包裹在事务中 |
| 74 | 分布式一致性与幂等性 | 缺乏幂等性设计 |
| 75 | 敏感信息处理与防护 | 敏感数据明文记录或传输 |
| 76 | 输入校验与注入防护 | 未对用户输入进行充分校验 |

## 技术栈

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring WebFlux**（响应式编程）
- **JavaParser**（Java代码解析）
- **Qwen3-32B API**（AI模型调用）
- **Maven**（项目管理）
- **JUnit 5**（单元测试）

## 快速开始

### 环境要求

- Java 17或更高版本
- Maven 3.6+
- Qwen API密钥

### 安装和运行

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd Tastien
   ```

2. **配置API密钥**
   
   设置环境变量：
   ```bash
   export QWEN_API_KEY=your-qwen-api-key
   ```
   
   或者在`application-dev.yml`中配置：
   ```yaml
   qwen:
     api:
       key: your-qwen-api-key
   ```

3. **编译项目**
   ```bash
   mvn clean compile
   ```

4. **运行测试**
   ```bash
   mvn test
   ```

5. **启动应用**
   ```bash
   mvn spring-boot:run
   ```

   或者：
   ```bash
   mvn clean package
   java -jar target/code-scan-agent-1.0.0-SNAPSHOT.jar
   ```

6. **访问应用**
   
   应用启动后，访问：http://localhost:8080

## API接口

### 1. 健康检查
```http
GET /api/v1/code-scan/health
```

### 2. 启动代码扫描
```http
POST /api/v1/code-scan/scan
Content-Type: application/json

{
  "projectPath": "/path/to/your/java/project",
  "depthConfig": {
    "maxCallerDepth": 3,
    "maxCalleeDepth": 3,
    "enableConfigScan": true
  },
  "timeoutMinutes": 30
}
```

### 3. 获取扫描结果
```http
GET /api/v1/code-scan/scan/{scanId}
```

### 4. 分析代码片段
```http
POST /api/v1/code-scan/analyze
Content-Type: application/json

{
  "codeSnippet": "public void test() { ... }",
  "filePath": "/path/to/file.java",
  "context": "additional context"
}
```

### 5. 获取支持的风险类别
```http
GET /api/v1/code-scan/risk-categories
```

### 6. 获取可用工具
```http
GET /api/v1/code-scan/tools
```

## 工具功能

### 1. 堆栈追踪工具 (stack_trace)
- 向上查找调用者
- 向下查找被调用者
- 支持设置搜索深度

### 2. 配置查找工具 (configuration)
- 查找Spring Boot配置文件
- 分析数据库配置
- 分析缓存配置
- 分析消息队列配置
- 分析超时配置

## 配置说明

### 应用配置
主要配置文件位于`src/main/resources/application.yml`

### 环境配置
- `application-dev.yml`：开发环境配置
- `application-prod.yml`：生产环境配置
- `application-test.yml`：测试环境配置

### 重要配置项

```yaml
# Qwen API配置
qwen:
  api:
    url: https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation
    key: ${QWEN_API_KEY}
  model: qwen-max
  timeout: 120

# 代码扫描配置
code-scan:
  default:
    max-caller-depth: 3
    max-callee-depth: 3
    enable-config-scan: true
    timeout-minutes: 30
  concurrency:
    file-scan-parallel: 5
    code-analysis-parallel: 3
```

## 开发指南

### 项目结构
```
src/main/java/com/tastien/codescan/
├── agent/          # Agent核心服务
├── config/         # 配置类
├── controller/     # REST控制器
├── model/          # 数据模型
├── service/        # 业务服务
├── tool/           # 工具实现
└── util/           # 工具类
```

### 添加新的风险检测规则
1. 在`RiskCategory`枚举中添加新的风险类别
2. 在Qwen客户端的系统提示词中添加相应的检测规则
3. 更新风险类别识别逻辑

### 添加新的工具
1. 实现`AgentTool`接口
2. 创建对应的参数类继承`ToolParameters`
3. 在Spring容器中注册工具Bean

## 监控和日志

### 日志配置
- 日志文件：`logs/tastien-code-scan-agent.log`
- 错误日志：`logs/tastien-code-scan-agent-error.log`
- 日志级别可通过配置文件调整

### 监控端点
- `/actuator/health`：健康检查
- `/actuator/metrics`：应用指标
- `/actuator/prometheus`：Prometheus指标

## 故障排除

### 常见问题

1. **Qwen API调用失败**
   - 检查API密钥是否正确
   - 检查网络连接
   - 查看错误日志获取详细信息

2. **扫描超时**
   - 调整`timeoutMinutes`参数
   - 减少扫描深度
   - 排除不必要的文件

3. **内存不足**
   - 增加JVM堆内存
   - 减少并发度配置
   - 优化扫描范围

## 贡献指南

1. Fork项目
2. 创建特性分支
3. 提交更改
4. 推送到分支
5. 创建Pull Request

## 许可证

[添加许可证信息]

## 联系方式

如有问题或建议，请联系：
- 邮箱：[添加邮箱]
- Issues：[添加Issues链接]