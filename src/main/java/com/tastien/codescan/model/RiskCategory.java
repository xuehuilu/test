package com.tastien.codescan.model;

/**
 * 代码风险类别枚举
 * 定义了各种代码可靠性风险类型
 */
public enum RiskCategory {
    RUNTIME_EXCEPTION_HANDLING(63, "运行时异常处理", 
        "代码对运行时异常的捕获与处理不完整，导致服务进程意外中断或进入不确定的状态"),
    
    SERVICE_DEGRADATION_AND_FAULT_TOLERANCE(64, "服务降级与依赖容错", 
        "在服务启动或运行期间，对关键外部依赖的确定性故障（如连接失败、服务不存在）无降级方案，导致服务启动失败或核心流程中断。"),
    
    TIMEOUT_AND_RETRY_MECHANISM(65, "超时与重试机制", 
        "对外部依赖（如DB、MQ、缓存、RPC）的调用缺少合理的超时设置；对瞬时性错误的重试策略不当（如无退避、对毒丸消息无处理），加剧下游压力或导致队列阻塞。"),
    
    ISOLATION_DESIGN_AND_CIRCUIT_BREAKER(66, "隔离设计与熔断", 
        "无资源隔离（如线程池、连接池）导致局部问题耗尽全局资源；对持续失败的依赖没有熔断机制，反复进行无效调用，无法实现快速失败"),
    
    RESOURCE_LIFECYCLE_MANAGEMENT(67, "资源生命周期管理", 
        "存在内存泄漏（如无边界缓存、缓存项无过期策略）；或系统资源（如连接、文件句柄）未被正确释放或网络 IO 操作未复用连接，导致性能损失、内存或句柄等资源耗尽"),
    
    CONCURRENCY_AND_LOCKING_MECHANISM(68, "并发与锁机制", 
        "因共享数据缺少并发保护（如线程不安全的类、不当的锁策略）导致数据错乱（Race Condition）；不合理的锁使用导致性能瓶颈或死锁。"),
    
    DATA_STORAGE_INTERACTION_PERFORMANCE(69, "数据存储交互性能", 
        "存在低效的数据访问模式，如N+1查询、长事务、隐式转换、或因动态SQL逻辑不严谨、缺少分页/限制条件等导致的全表扫描或单次查询过载。包含常见的数据库和搜索等数据服务"),
    
    CACHE_USAGE_PATTERN(70, "缓存使用模式", 
        "存在缓存穿透、击穿、雪崩、热点Key、Value过大或不合理的批量操作（如KEYS、SMEMBERS）等缓存使用模式，导致缓存失效、负载不均或网络阻塞"),
    
    MESSAGE_QUEUE_INTERACTION_PATTERN(71, "消息队列交互模式", 
        "发送的消息体过大，导致队列堆积、消费者内存压力过大或消息丢失"),
    
    ALGORITHM_AND_BUSINESS_LOGIC_EFFICIENCY(72, "算法与业务逻辑效率", 
        "核心代码路径中存在高时间复杂度的算法或不合理的数据结构选择，导致CPU密集型性能瓶瓶颈。"),
    
    DATA_OPERATION_ATOMICITY_AND_TRANSACTION(73, "数据操作原子性与事务", 
        "对单数据库的多步写操作未被包裹在事务中，导致部分成功部分失败的数据不一致状态。"),
    
    DISTRIBUTED_CONSISTENCY_AND_IDEMPOTENCY(74, "分布式一致性与幂等性", 
        "由于缺乏幂等性设计，在消息重复消费或API重试等分布式场景下，导致数据被重复创建或状态被错误修改。"),
    
    SENSITIVE_INFORMATION_HANDLING_AND_PROTECTION(75, "敏感信息处理与防护", 
        "在日志、数据库或API响应中，明文记录或传输密码、密钥等敏感数据，导致信息泄露。"),
    
    INPUT_VALIDATION_AND_INJECTION_PROTECTION(76, "输入校验与注入防护", 
        "未对用户输入进行充分校验，或在构建SQL等查询时使用不安全的字符串拼接，导致注入攻击，从而绕过权限控制，窃取或篡改数据。");

    private final int id;
    private final String name;
    private final String description;

    /**
     * Creates a RiskCategory with the specified identifier, display name, and description.
     *
     * @param id          the unique numeric identifier of the risk category
     * @param name        the human-readable name of the risk category
     * @param description a detailed description of the risk category
     */
    RiskCategory(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    /**
     * Get the identifier of the risk category.
     *
     * @return the category identifier
     */
    public int getId() {
        return id;
    }

    /**
     * Provides the human-readable name of the risk category.
     *
     * @return the display name of the risk category
     */
    public String getName() {
        return name;
    }

    /**
     * The detailed human-readable description of this risk category.
     *
     * @return the description text for the risk category
     */
    public String getDescription() {
        return description;
    }

    /**
     * Lookup the risk category for the given identifier.
     *
     * @param id the category identifier to look up
     * @return the matching RiskCategory, or {@code null} if no category has the given id
     */
    public static RiskCategory getById(int id) {
        for (RiskCategory category : values()) {
            if (category.getId() == id) {
                return category;
            }
        }
        return null;
    }

    /**
     * Provide a compact string representation of the risk category.
     *
     * @return a string in the format "RiskCategory{id=<id>, name='<name>', description='<description>'}" containing the category's id, name, and description
     */
    @Override
    public String toString() {
        return String.format("RiskCategory{id=%d, name='%s', description='%s'}", id, name, description);
    }
}