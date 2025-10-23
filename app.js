// 变更风险评估系统 - 核心逻辑

// ==================== 数据模型 ====================

// 模拟代码变更数据（从代码库中提取）
const changeData = {
    id: 'CHG-2025-10001',
    submitter: '张三',
    timestamp: '2025-10-23 14:30:00',
    files: [
        {
            path: 'src/services/UserService.java',
            changes: {
                added: 45,
                deleted: 12,
                modified: 8
            },
            content: `
public void deleteUser(Integer userId) {
    if (userId == null) {
        userMapper.deleteAll(); // 危险：可能删除所有用户
    } else {
        userMapper.deleteByPrimaryKey(userId);
    }
}
            `
        },
        {
            path: 'src/config/DatabaseConfig.java',
            changes: {
                added: 5,
                deleted: 2,
                modified: 1
            },
            content: `
private static final String DB_HOST = "192.168.1.100"; // 硬编码IP
            `
        },
        {
            path: 'src/controllers/ProductController.java',
            changes: {
                added: 120,
                deleted: 5,
                modified: 15
            },
            content: `
public List<Product> getProducts(String regionId) {
    List<Product> allProducts = productService.getAllProducts(); // 全量查询
    return allProducts.stream()
        .filter(p -> p.getRegionId().equals(regionId))
        .collect(Collectors.toList()); // 内存过滤，性能问题
}
            `
        }
    ],
    dependencies: ['mysql-connector', 'redis-client', 'kafka-client'],
    database: {
        hasSchemaChange: false,
        hasDMLQuery: true,
        hasDeleteOperation: true,
        hasReplaceOperation: false
    },
    deployment: {
        hasRollbackPlan: true,
        isGrayDeployment: false,
        hasMonitoring: true
    }
};

// ==================== 风险检测规则 ====================

// 六大维度风险检测
const riskDetectors = {
    // 1. 自身代码质量
    codeQuality: {
        name: '自身代码质量',
        icon: '💻',
        detect: (data) => {
            const issues = [];

            // 检测动态删除条件
            data.files.forEach(file => {
                if (file.content.includes('deleteAll()') ||
                    (file.content.includes('delete') && file.content.includes('== null'))) {
                    issues.push({
                        level: 'critical',
                        title: '危险的删除操作',
                        description: '检测到delete语句使用动态条件，可能导致误删所有数据。参考故障案例：删除操作未验证参数，导致清空所有用户数据。',
                        location: file.path,
                        code: 'if (userId == null) { userMapper.deleteAll(); }',
                        severity: 95
                    });
                }
            });

            // 检测硬编码IP
            data.files.forEach(file => {
                const ipPattern = /\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3}/;
                if (ipPattern.test(file.content)) {
                    issues.push({
                        level: 'high',
                        title: '硬编码IP地址',
                        description: '代码中存在硬编码的IP地址，环境变更时可能导致服务不可用。参考故障案例：前端写死老集群IP，集群停用后导致登录异常。',
                        location: file.path,
                        code: 'private static final String DB_HOST = "192.168.1.100";',
                        severity: 75
                    });
                }
            });

            // 检测空指针风险
            data.files.forEach(file => {
                if (file.content.includes('.equals(') && !file.content.includes('!= null')) {
                    issues.push({
                        level: 'medium',
                        title: '潜在空指针异常',
                        description: '代码未对null值进行有效容错处理，可能引发NPE。参考故障案例：配置项值为null时引发空指针异常。',
                        location: file.path,
                        severity: 60
                    });
                }
            });

            // 检测代码复杂度
            const totalChanges = data.files.reduce((sum, f) =>
                sum + f.changes.added + f.changes.deleted, 0);
            if (totalChanges > 150) {
                issues.push({
                    level: 'medium',
                    title: '变更规模较大',
                    description: `本次变更涉及${totalChanges}行代码修改，建议拆分为多个小版本发布。`,
                    location: '整体变更',
                    severity: 55
                });
            }

            return issues;
        }
    },

    // 2. 性能容量
    performance: {
        name: '性能容量',
        icon: '⚡',
        detect: (data) => {
            const issues = [];

            // 检测全量查询
            data.files.forEach(file => {
                if (file.content.includes('getAllProducts()') ||
                    file.content.includes('findAll()')) {
                    issues.push({
                        level: 'critical',
                        title: '全量查询性能隐患',
                        description: '使用全量查询后在内存中过滤，大数据量场景下会导致性能急剧下降。参考故障案例：单个费项1w+规则流向，内存驻留导致查询从1.7秒增加到72秒。',
                        location: file.path,
                        code: 'List<Product> allProducts = productService.getAllProducts();',
                        severity: 90
                    });
                }
            });

            // 检测循环中的数据库查询
            data.files.forEach(file => {
                if (file.content.includes('for') && file.content.includes('select')) {
                    issues.push({
                        level: 'high',
                        title: '循环中执行SQL查询',
                        description: 'N+1查询问题，会造成大量数据库请求，严重影响性能。',
                        location: file.path,
                        severity: 80
                    });
                }
            });

            // 检测内存占用风险
            data.files.forEach(file => {
                if (file.content.includes('new ArrayList') && file.changes.added > 50) {
                    issues.push({
                        level: 'medium',
                        title: '内存占用需要关注',
                        description: '新增大量集合操作，需要关注内存占用和GC情况。参考故障案例：大量数据放内存且Full GC耗时长，导致服务自动重启。',
                        location: file.path,
                        severity: 65
                    });
                }
            });

            return issues;
        }
    },

    // 3. 发布与回滚
    deployment: {
        name: '发布与回滚',
        icon: '🚀',
        detect: (data) => {
            const issues = [];

            // 检查灰度发布配置
            if (!data.deployment.isGrayDeployment) {
                issues.push({
                    level: 'high',
                    title: '未配置灰度发布',
                    description: '本次变更未配置灰度发布，建议先进行小流量验证后再全量发布。',
                    location: '发布配置',
                    severity: 70
                });
            }

            // 检查回滚方案
            if (!data.deployment.hasRollbackPlan) {
                issues.push({
                    level: 'critical',
                    title: '缺少回滚方案',
                    description: '未提供明确的回滚方案，出现问题时无法快速恢复。',
                    location: '发布配置',
                    severity: 85
                });
            }

            // 数据库变更回滚风险
            if (data.database.hasSchemaChange) {
                issues.push({
                    level: 'high',
                    title: '数据库结构变更回滚复杂',
                    description: '包含数据库表结构变更，回滚操作复杂，需要DBA参与评审。',
                    location: '数据库变更',
                    severity: 75
                });
            }

            // SQL REPLACE操作风险
            if (data.database.hasReplaceOperation) {
                issues.push({
                    level: 'critical',
                    title: 'SQL REPLACE操作不可逆',
                    description: 'REPLACE操作会覆盖整行数据，导致未查询字段被清空，且不可恢复。参考故障案例：优化查询时使用REPLACE导致数据丢失。',
                    location: '数据库操作',
                    severity: 95
                });
            }

            return issues;
        }
    },

    // 4. 服务依赖
    serviceDependency: {
        name: '服务依赖',
        icon: '🔗',
        detect: (data) => {
            const issues = [];

            // 检查依赖库
            if (data.dependencies.includes('mysql-connector')) {
                issues.push({
                    level: 'medium',
                    title: '数据库依赖变更影响',
                    description: '变更涉及数据库操作，需要评估对数据库的影响范围和并发压力。',
                    location: '依赖关系',
                    severity: 60
                });
            }

            // 连接池配置风险
            data.files.forEach(file => {
                if (file.content.includes('ConnectionPool') || file.content.includes('DataSource')) {
                    issues.push({
                        level: 'high',
                        title: '连接池配置变更',
                        description: '连接池配置不合理可能导致连接数耗尽。参考故障案例：DSP连接池共用导致连接数成倍放大。',
                        location: file.path,
                        severity: 75
                    });
                }
            });

            // Kafka消息处理
            if (data.dependencies.includes('kafka-client')) {
                issues.push({
                    level: 'medium',
                    title: 'Kafka消息可靠性',
                    description: '涉及Kafka操作，需要确保异常捕获和消息可靠性。参考故障案例：未捕获异常导致Kafka写入失败。',
                    location: '依赖关系',
                    severity: 65
                });
            }

            return issues;
        }
    },

    // 5. 可观测能力
    observability: {
        name: '可观测能力',
        icon: '👁️',
        detect: (data) => {
            const issues = [];

            // 检查监控配置
            if (!data.deployment.hasMonitoring) {
                issues.push({
                    level: 'critical',
                    title: '缺少监控配置',
                    description: '未配置相关监控指标，无法及时发现异常情况。',
                    location: '监控配置',
                    severity: 85
                });
            }

            // 检查异常处理和日志
            data.files.forEach(file => {
                if (!file.content.includes('try') && !file.content.includes('catch')) {
                    issues.push({
                        level: 'medium',
                        title: '缺少异常处理',
                        description: '代码缺少异常捕获和处理，问题排查困难。',
                        location: file.path,
                        severity: 60
                    });
                }
            });

            // 日志风暴风险
            data.files.forEach(file => {
                if (file.content.includes('log.') && file.content.includes('for')) {
                    issues.push({
                        level: 'high',
                        title: '潜在日志风暴风险',
                        description: '在循环中打印日志可能导致日志量暴增，影响系统性能和磁盘空间。',
                        location: file.path,
                        severity: 70
                    });
                }
            });

            return issues;
        }
    },

    // 6. 代码安全性
    security: {
        name: '代码安全性',
        icon: '🔒',
        detect: (data) => {
            const issues = [];

            // 权限验证
            data.files.forEach(file => {
                if (file.content.includes('delete') && !file.content.includes('checkPermission')) {
                    issues.push({
                        level: 'critical',
                        title: '删除操作缺少权限验证',
                        description: '删除操作未进行权限校验，存在越权风险。参考故障案例：非管理员用户具有删除用户权限，被攻击者利用。',
                        location: file.path,
                        severity: 90
                    });
                }
            });

            // SQL注入风险
            data.files.forEach(file => {
                if (file.content.includes('SELECT') && file.content.includes('+')) {
                    issues.push({
                        level: 'critical',
                        title: 'SQL注入风险',
                        description: '使用字符串拼接构造SQL，存在SQL注入风险。',
                        location: file.path,
                        severity: 95
                    });
                }
            });

            // 数据导出限制
            data.files.forEach(file => {
                if (file.content.includes('export') && !file.content.includes('limit')) {
                    issues.push({
                        level: 'high',
                        title: '数据导出未限制',
                        description: '数据导出功能未做数量限制，可能导致数据库压力过大。参考故障案例：导出数据过多导致数据库会话飙高。',
                        location: file.path,
                        severity: 75
                    });
                }
            });

            return issues;
        }
    }
};

// ==================== 风险评估引擎 ====================

class RiskAssessmentEngine {
    constructor(changeData) {
        this.changeData = changeData;
        this.allRisks = [];
        this.dimensionResults = {};
    }

    // 执行全维度扫描
    scan() {
        Object.keys(riskDetectors).forEach(key => {
            const detector = riskDetectors[key];
            const risks = detector.detect(this.changeData);
            this.dimensionResults[key] = {
                name: detector.name,
                icon: detector.icon,
                risks: risks,
                status: this.getDimensionStatus(risks)
            };
            this.allRisks.push(...risks);
        });
    }

    // 获取维度状态
    getDimensionStatus(risks) {
        if (risks.length === 0) return 'safe';
        const hasCritical = risks.some(r => r.level === 'critical');
        if (hasCritical) return 'danger';
        const hasHigh = risks.some(r => r.level === 'high');
        if (hasHigh) return 'warning';
        return 'safe';
    }

    // 计算五大要素得分
    calculateFactors() {
        const risks = this.allRisks;

        // 1. 影响范围 (范围越大分数越高，表示风险越高)
        const impactScope = this.calculateImpactScope();

        // 2. 严重程度 (基于检测到的风险等级)
        const severity = this.calculateSeverity(risks);

        // 3. 变更复杂度 (基于代码变更量)
        const complexity = this.calculateComplexity();

        // 4. 变更可逆性 (分数越高表示越容易回滚，风险越低)
        const reversibility = this.calculateReversibility();

        // 5. 可观测程度 (分数越高表示可观测性越好，风险越低)
        const observability = this.calculateObservability();

        return {
            impactScope,
            severity,
            complexity,
            reversibility,
            observability
        };
    }

    calculateImpactScope() {
        let score = 0;
        const fileCount = this.changeData.files.length;

        // 基于文件数量
        score += Math.min(fileCount * 10, 40);

        // 基于依赖关系
        score += this.changeData.dependencies.length * 8;

        // 数据库操作增加影响范围
        if (this.changeData.database.hasDMLQuery) score += 20;
        if (this.changeData.database.hasDeleteOperation) score += 15;

        return Math.min(score, 100);
    }

    calculateSeverity(risks) {
        if (risks.length === 0) return 0;

        // 计算平均严重程度
        const avgSeverity = risks.reduce((sum, r) => sum + r.severity, 0) / risks.length;

        // 如果有critical级别，额外加权
        const hasCritical = risks.some(r => r.level === 'critical');
        return Math.min(avgSeverity + (hasCritical ? 10 : 0), 100);
    }

    calculateComplexity() {
        const totalChanges = this.changeData.files.reduce((sum, f) =>
            sum + f.changes.added + f.changes.deleted, 0);

        let score = 0;

        // 基于代码行数
        if (totalChanges < 50) score = 20;
        else if (totalChanges < 100) score = 40;
        else if (totalChanges < 200) score = 60;
        else score = 80;

        // 修改文件数增加复杂度
        score += Math.min(this.changeData.files.length * 5, 20);

        return Math.min(score, 100);
    }

    calculateReversibility() {
        let score = 100; // 默认完全可逆

        // 数据库操作降低可逆性
        if (this.changeData.database.hasSchemaChange) score -= 30;
        if (this.changeData.database.hasDeleteOperation) score -= 20;
        if (this.changeData.database.hasReplaceOperation) score -= 40;

        // 没有回滚方案
        if (!this.changeData.deployment.hasRollbackPlan) score -= 25;

        return Math.max(score, 0);
    }

    calculateObservability() {
        let score = 50; // 基础分

        // 有监控配置
        if (this.changeData.deployment.hasMonitoring) score += 30;

        // 有异常处理
        const hasExceptionHandling = this.changeData.files.some(f =>
            f.content.includes('try') || f.content.includes('catch'));
        if (hasExceptionHandling) score += 20;

        return Math.min(score, 100);
    }

    // 计算综合风险等级
    calculateRiskLevel(factors) {
        // 风险得分 = (影响范围 + 严重程度 + 复杂度) - (可逆性 + 可观测性) / 2
        const riskScore = (
            factors.impactScope * 0.25 +
            factors.severity * 0.35 +
            factors.complexity * 0.2 -
            factors.reversibility * 0.1 -
            factors.observability * 0.1
        );

        // 根据分数确定等级
        if (riskScore >= 80) return { level: 'L5', description: '极高风险，强制熔断发布流程' };
        if (riskScore >= 65) return { level: 'L4', description: '高风险，必须架构师和DBA评审，分阶段灰度发布' };
        if (riskScore >= 45) return { level: 'L3', description: '中等风险，建议灰度发布并加强监控' };
        if (riskScore >= 25) return { level: 'L2', description: '低风险，需要同行评审和基础测试' };
        return { level: 'L1', description: '极低风险，常规发布流程' };
    }

    // 生成建议措施
    generateRecommendations(riskLevel, factors) {
        const recommendations = [];

        // 基于风险等级
        if (riskLevel.level === 'L5' || riskLevel.level === 'L4') {
            recommendations.push({ icon: '🚫', text: '必须架构师评审' });
            recommendations.push({ icon: '👨‍💼', text: 'DBA必须介入评审' });
            recommendations.push({ icon: '📊', text: '强制多阶段灰度发布' });
            recommendations.push({ icon: '⏱️', text: '延长观测期至48小时' });
        } else if (riskLevel.level === 'L3') {
            recommendations.push({ icon: '👥', text: '需要架构师评审' });
            recommendations.push({ icon: '📊', text: '必须进行灰度发布' });
            recommendations.push({ icon: '🔍', text: '加强监控和告警' });
        } else if (riskLevel.level === 'L2') {
            recommendations.push({ icon: '👥', text: '需要同行评审' });
            recommendations.push({ icon: '🧪', text: '完成单元测试' });
        }

        // 基于具体风险
        if (factors.reversibility < 50) {
            recommendations.push({ icon: '↩️', text: '制定详细回滚方案' });
        }

        if (factors.observability < 60) {
            recommendations.push({ icon: '📈', text: '增加监控指标和告警' });
        }

        return recommendations;
    }
}

// ==================== UI渲染 ====================

class UIRenderer {
    constructor(assessmentResult) {
        this.result = assessmentResult;
    }

    render() {
        this.renderRiskLevel();
        this.renderFactors();
        this.renderDimensions();
        this.renderRisks();
        this.setupEventListeners();
        this.animateScores();
    }

    renderRiskLevel() {
        const { level, description } = this.result.riskLevel;
        const levelBadge = document.getElementById('riskLevel');
        const levelDesc = document.getElementById('levelDescription');
        const recommendationsDiv = document.getElementById('levelRecommendations');

        levelBadge.textContent = level;
        levelBadge.className = `level-badge ${level}`;
        levelDesc.textContent = description;

        recommendationsDiv.innerHTML = this.result.recommendations.map(rec => `
            <div class="recommendation-item">
                <span class="icon">${rec.icon}</span>
                <span>${rec.text}</span>
            </div>
        `).join('');
    }

    renderFactors() {
        const factors = this.result.factors;
        const factorDescriptions = {
            impactScope: '影响多个服务和模块，需要全面评估下游影响',
            severity: '检测到多个高危风险项，可能导致严重故障',
            complexity: '变更规模适中，涉及多个文件的修改',
            reversibility: '包含数据操作，回滚难度较大',
            observability: '监控配置完善，但需加强异常处理日志'
        };

        Object.keys(factors).forEach(key => {
            const score = factors[key];
            const fillElem = document.getElementById(key);
            const textElem = fillElem.nextElementSibling;
            const descElem = document.getElementById(key + 'Desc');

            fillElem.setAttribute('data-score', score);
            textElem.textContent = `${Math.round(score)}/100`;
            descElem.textContent = factorDescriptions[key];
        });
    }

    renderDimensions() {
        const container = document.getElementById('dimensionsContainer');
        const dimensions = this.result.dimensions;

        container.innerHTML = Object.keys(dimensions).map(key => {
            const dim = dimensions[key];
            const statusText = {
                safe: '安全',
                warning: '警告',
                danger: '危险'
            }[dim.status];

            return `
                <div class="dimension-card">
                    <div class="dimension-header" onclick="toggleDimension('${key}')">
                        <div class="dimension-title">
                            <span class="dimension-icon">${dim.icon}</span>
                            <h3>${dim.name}</h3>
                        </div>
                        <div class="dimension-status">
                            <span class="status-badge ${dim.status}">${statusText} (${dim.risks.length}项)</span>
                            <span class="toggle-icon" id="toggle-${key}">▼</span>
                        </div>
                    </div>
                    <div class="dimension-content" id="content-${key}">
                        <div class="dimension-body">
                            <div class="dimension-items">
                                ${dim.risks.map(risk => `
                                    <div class="dimension-item ${risk.level}">
                                        <span class="item-icon">${this.getRiskIcon(risk.level)}</span>
                                        <div class="item-content">
                                            <strong>${risk.title}</strong>
                                            <p>${risk.description}</p>
                                            ${risk.code ? `<div class="item-code">${risk.code}</div>` : ''}
                                            <p style="margin-top: 8px; font-size: 0.85rem;">
                                                📍 ${risk.location} | 严重程度: ${risk.severity}/100
                                            </p>
                                        </div>
                                    </div>
                                `).join('')}
                            </div>
                        </div>
                    </div>
                </div>
            `;
        }).join('');
    }

    renderRisks() {
        const container = document.getElementById('risksContainer');
        const risks = this.result.allRisks;

        // 按严重程度排序
        const sortedRisks = [...risks].sort((a, b) => b.severity - a.severity);

        container.innerHTML = sortedRisks.map(risk => `
            <div class="risk-item ${risk.level}">
                <span class="risk-icon">${this.getRiskIcon(risk.level)}</span>
                <div class="risk-content">
                    <div class="risk-header">
                        <span class="risk-title">${risk.title}</span>
                        <span class="risk-level ${risk.level}">${this.getLevelText(risk.level)}</span>
                    </div>
                    <p class="risk-description">${risk.description}</p>
                    <span class="risk-location">${risk.location}</span>
                </div>
            </div>
        `).join('');
    }

    getRiskIcon(level) {
        const icons = {
            critical: '🔴',
            high: '🟠',
            medium: '🟡',
            low: '🔵'
        };
        return icons[level] || '⚪';
    }

    getLevelText(level) {
        const texts = {
            critical: '致命',
            high: '高危',
            medium: '中等',
            low: '较低'
        };
        return texts[level] || '未知';
    }

    setupEventListeners() {
        // 操作按钮
        document.getElementById('blockBtn').addEventListener('click', () => {
            alert('🚫 发布流程已熔断！\n\n必须解决所有致命和高危风险项后才能继续。');
        });

        document.getElementById('reviewBtn').addEventListener('click', () => {
            alert('👥 已提交评审申请！\n\n系统将通知架构师和DBA进行评审。');
        });

        document.getElementById('exportBtn').addEventListener('click', () => {
            this.exportReport();
        });

        document.getElementById('approveBtn').addEventListener('click', () => {
            if (this.result.riskLevel.level === 'L5' || this.result.riskLevel.level === 'L4') {
                alert('❌ 无法通过！\n\n当前风险等级过高，必须先解决关键问题。');
            } else {
                alert('✅ 评估通过！\n\n请继续后续发布流程，注意监控关键指标。');
            }
        });

        // 模态框关闭
        document.getElementById('closeModal').addEventListener('click', () => {
            document.getElementById('detailModal').classList.remove('show');
        });
    }

    animateScores() {
        setTimeout(() => {
            document.querySelectorAll('.score-fill').forEach(elem => {
                const score = elem.getAttribute('data-score');
                elem.style.width = score + '%';
            });
        }, 100);
    }

    exportReport() {
        const report = this.generateReportText();
        const blob = new Blob([report], { type: 'text/plain;charset=utf-8' });
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `变更风险评估报告-${changeData.id}.txt`;
        a.click();
        URL.revokeObjectURL(url);
    }

    generateReportText() {
        const result = this.result;
        let report = '';

        report += '=' .repeat(60) + '\n';
        report += '变更风险评估报告\n';
        report += '=' .repeat(60) + '\n\n';

        report += `变更单号: ${changeData.id}\n`;
        report += `提交人: ${changeData.submitter}\n`;
        report += `评估时间: ${changeData.timestamp}\n\n`;

        report += '综合风险等级\n';
        report += '-'.repeat(60) + '\n';
        report += `等级: ${result.riskLevel.level}\n`;
        report += `说明: ${result.riskLevel.description}\n\n`;

        report += '五大关键要素\n';
        report += '-'.repeat(60) + '\n';
        Object.keys(result.factors).forEach(key => {
            const names = {
                impactScope: '影响范围',
                severity: '严重程度',
                complexity: '变更复杂度',
                reversibility: '变更可逆性',
                observability: '可观测程度'
            };
            report += `${names[key]}: ${Math.round(result.factors[key])}/100\n`;
        });

        report += '\n风险项汇总\n';
        report += '-'.repeat(60) + '\n';
        report += `共检测到 ${result.allRisks.length} 个风险项\n\n`;

        result.allRisks.forEach((risk, index) => {
            report += `${index + 1}. [${this.getLevelText(risk.level)}] ${risk.title}\n`;
            report += `   位置: ${risk.location}\n`;
            report += `   说明: ${risk.description}\n`;
            report += `   严重程度: ${risk.severity}/100\n\n`;
        });

        report += '建议措施\n';
        report += '-'.repeat(60) + '\n';
        result.recommendations.forEach((rec, index) => {
            report += `${index + 1}. ${rec.text}\n`;
        });

        report += '\n' + '='.repeat(60) + '\n';
        report += '报告生成时间: ' + new Date().toLocaleString('zh-CN') + '\n';
        report += '='.repeat(60) + '\n';

        return report;
    }
}

// ==================== 全局函数 ====================

function toggleDimension(key) {
    const content = document.getElementById(`content-${key}`);
    const toggle = document.getElementById(`toggle-${key}`);

    if (content.classList.contains('open')) {
        content.classList.remove('open');
        toggle.classList.remove('open');
    } else {
        content.classList.add('open');
        toggle.classList.add('open');
    }
}

// ==================== 初始化 ====================

document.addEventListener('DOMContentLoaded', () => {
    // 创建评估引擎
    const engine = new RiskAssessmentEngine(changeData);

    // 执行扫描
    engine.scan();

    // 计算要素
    const factors = engine.calculateFactors();

    // 计算风险等级
    const riskLevel = engine.calculateRiskLevel(factors);

    // 生成建议
    const recommendations = engine.generateRecommendations(riskLevel, factors);

    // 整合结果
    const assessmentResult = {
        factors,
        riskLevel,
        recommendations,
        dimensions: engine.dimensionResults,
        allRisks: engine.allRisks
    };

    // 渲染UI
    const renderer = new UIRenderer(assessmentResult);
    renderer.render();

    console.log('风险评估完成:', assessmentResult);
});
