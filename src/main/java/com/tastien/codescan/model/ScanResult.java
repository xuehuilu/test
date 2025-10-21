package com.tastien.codescan.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 代码扫描结果模型
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ScanResult {
    
    /**
     * 扫描任务ID
     */
    private String scanId;
    
    /**
     * 扫描的项目路径
     */
    private String projectPath;
    
    /**
     * 扫描开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 扫描结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 扫描状态
     */
    private ScanStatus status;
    
    /**
     * 扫描的文件总数
     */
    private int totalFiles;
    
    /**
     * 实际扫描的文件数
     */
    private int scannedFiles;
    
    /**
     * 发现的风险项列表
     */
    private List<RiskItem> riskItems;
    
    /**
     * 扫描统计信息
     */
    private ScanStatistics statistics;
    
    /**
     * 错误信息（如果扫描失败）
     */
    private String errorMessage;

    // 构造器
    public ScanResult() {}

    public ScanResult(String scanId, String projectPath) {
        this.scanId = scanId;
        this.projectPath = projectPath;
        this.startTime = LocalDateTime.now();
        this.status = ScanStatus.RUNNING;
    }

    // Getter和Setter方法
    public String getScanId() {
        return scanId;
    }

    public void setScanId(String scanId) {
        this.scanId = scanId;
    }

    public String getProjectPath() {
        return projectPath;
    }

    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public ScanStatus getStatus() {
        return status;
    }

    public void setStatus(ScanStatus status) {
        this.status = status;
    }

    public int getTotalFiles() {
        return totalFiles;
    }

    public void setTotalFiles(int totalFiles) {
        this.totalFiles = totalFiles;
    }

    public int getScannedFiles() {
        return scannedFiles;
    }

    public void setScannedFiles(int scannedFiles) {
        this.scannedFiles = scannedFiles;
    }

    public List<RiskItem> getRiskItems() {
        return riskItems;
    }

    public void setRiskItems(List<RiskItem> riskItems) {
        this.riskItems = riskItems;
    }

    public ScanStatistics getStatistics() {
        return statistics;
    }

    public void setStatistics(ScanStatistics statistics) {
        this.statistics = statistics;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * 扫描状态枚举
     */
    public enum ScanStatus {
        PENDING("待扫描"),
        RUNNING("扫描中"),
        COMPLETED("扫描完成"),
        FAILED("扫描失败"),
        CANCELLED("已取消");

        private final String description;

        ScanStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 扫描统计信息
     */
    public static class ScanStatistics {
        private Map<RiskCategory, Integer> riskCategoryCount;
        private int totalRiskCount;
        private int highRiskCount;
        private int mediumRiskCount;
        private int lowRiskCount;

        public Map<RiskCategory, Integer> getRiskCategoryCount() {
            return riskCategoryCount;
        }

        public void setRiskCategoryCount(Map<RiskCategory, Integer> riskCategoryCount) {
            this.riskCategoryCount = riskCategoryCount;
        }

        public int getTotalRiskCount() {
            return totalRiskCount;
        }

        public void setTotalRiskCount(int totalRiskCount) {
            this.totalRiskCount = totalRiskCount;
        }

        public int getHighRiskCount() {
            return highRiskCount;
        }

        public void setHighRiskCount(int highRiskCount) {
            this.highRiskCount = highRiskCount;
        }

        public int getMediumRiskCount() {
            return mediumRiskCount;
        }

        public void setMediumRiskCount(int mediumRiskCount) {
            this.mediumRiskCount = mediumRiskCount;
        }

        public int getLowRiskCount() {
            return lowRiskCount;
        }

        public void setLowRiskCount(int lowRiskCount) {
            this.lowRiskCount = lowRiskCount;
        }
    }
}