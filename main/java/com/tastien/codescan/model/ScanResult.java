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

    /**
 * Creates an empty ScanResult with default field values.
 */
    public ScanResult() {}

    /**
     * Create a ScanResult for the given scan identifier and project path.
     *
     * Initializes startTime to the current time and sets status to RUNNING.
     *
     * @param scanId      the identifier of the scan task
     * @param projectPath the filesystem path of the scanned project
     */
    public ScanResult(String scanId, String projectPath) {
        this.scanId = scanId;
        this.projectPath = projectPath;
        this.startTime = LocalDateTime.now();
        this.status = ScanStatus.RUNNING;
    }

    /**
     * Gets the unique identifier for the scan task.
     *
     * @return the scan task identifier
     */
    public String getScanId() {
        return scanId;
    }

    /**
     * Sets the identifier for the scan task.
     *
     * @param scanId the unique identifier of the scan
     */
    public void setScanId(String scanId) {
        this.scanId = scanId;
    }

    /**
     * Gets the path of the scanned project.
     *
     * @return the project path, or null if not set
     */
    public String getProjectPath() {
        return projectPath;
    }

    /**
     * Sets the path of the scanned project.
     *
     * @param projectPath the project path to associate with this scan
     */
    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }

    /**
     * Gets the time when the scan started.
     *
     * @return the scan start time, or `null` if it has not been set
     */
    public LocalDateTime getStartTime() {
        return startTime;
    }

    /**
     * Sets the timestamp when the scan started.
     *
     * @param startTime the start time of the scan
     */
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    /**
     * Gets the scan end time.
     *
     * @return the end time of the scan, or null if the scan has not finished.
     */
    public LocalDateTime getEndTime() {
        return endTime;
    }

    /**
     * Sets the timestamp when the scan finished.
     *
     * @param endTime the end time of the scan, or {@code null} to clear the value
     */
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    /**
     * Gets the current status of the scan.
     *
     * @return the current {@link ScanStatus} of the scan
     */
    public ScanStatus getStatus() {
        return status;
    }

    /**
     * Sets the current status of the scan.
     *
     * @param status the new scan status
     */
    public void setStatus(ScanStatus status) {
        this.status = status;
    }

    /**
     * Gets the total number of files included in the scan scope.
     *
     * @return the total number of files included in the scan scope
     */
    public int getTotalFiles() {
        return totalFiles;
    }

    /**
     * Sets the total number of files in the scan scope.
     *
     * @param totalFiles the total number of files to be considered for the scan
     */
    public void setTotalFiles(int totalFiles) {
        this.totalFiles = totalFiles;
    }

    /**
     * Number of files that have been scanned so far.
     *
     * @return the number of files that have been scanned
     */
    public int getScannedFiles() {
        return scannedFiles;
    }

    /**
     * Sets the number of files that have been scanned.
     *
     * @param scannedFiles the count of scanned files
     */
    public void setScannedFiles(int scannedFiles) {
        this.scannedFiles = scannedFiles;
    }

    /**
     * Retrieves the list of discovered risk items for this scan.
     *
     * @return the list of {@code RiskItem} objects, or {@code null} if no risk items are present.
     */
    public List<RiskItem> getRiskItems() {
        return riskItems;
    }

    /**
     * Set the list of risk items discovered during the scan.
     *
     * @param riskItems the list of RiskItem objects representing discovered risks; may be null to clear the list
     */
    public void setRiskItems(List<RiskItem> riskItems) {
        this.riskItems = riskItems;
    }

    /**
     * Retrieve aggregated statistics for the scan.
     *
     * @return the ScanStatistics containing counts per risk category and totals, or `null` if statistics are not available
     */
    public ScanStatistics getStatistics() {
        return statistics;
    }

    /**
     * Set the aggregated statistics for this scan.
     *
     * @param statistics the ScanStatistics containing total and per-category risk counts; may be null to clear existing statistics
     */
    public void setStatistics(ScanStatistics statistics) {
        this.statistics = statistics;
    }

    /**
     * Gets the error message describing why the scan failed, if one was recorded.
     *
     * @return the error message for the scan, or `null` if no error was recorded
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Set a human-readable message describing an error or failure that occurred during the scan.
     *
     * @param errorMessage the error details to store, or {@code null} to clear any existing message
     */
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

        /**
         * Creates a ScanStatus with the provided human-readable description.
         *
         * @param description the localized description for this status
         */
        ScanStatus(String description) {
            this.description = description;
        }

        /**
         * Provides the human-readable description associated with this status.
         *
         * @return the human-readable description of the status
         */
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

        /**
         * Gets the map of detected risks grouped by category.
         *
         * @return a map whose keys are RiskCategory and whose values are the corresponding occurrence counts, or null if not set
         */
        public Map<RiskCategory, Integer> getRiskCategoryCount() {
            return riskCategoryCount;
        }

        /**
         * Set the mapping of risk categories to their observed counts.
         *
         * @param riskCategoryCount a map whose keys are RiskCategory values and whose values are the count of occurrences for each category, or {@code null} to clear the counts
         */
        public void setRiskCategoryCount(Map<RiskCategory, Integer> riskCategoryCount) {
            this.riskCategoryCount = riskCategoryCount;
        }

        /**
         * Total number of risk items recorded in the scan statistics.
         *
         * @return the total number of risk items detected by the scan
         */
        public int getTotalRiskCount() {
            return totalRiskCount;
        }

        /**
         * Set the total number of risk items discovered by the scan.
         *
         * @param totalRiskCount the total number of risks across all categories
         */
        public void setTotalRiskCount(int totalRiskCount) {
            this.totalRiskCount = totalRiskCount;
        }

        /**
         * Number of high-risk items detected in the scan.
         *
         * @return the count of high-risk items
         */
        public int getHighRiskCount() {
            return highRiskCount;
        }

        /**
         * Sets the count of high-risk items detected in the scan.
         *
         * @param highRiskCount the number of high-risk items
         */
        public void setHighRiskCount(int highRiskCount) {
            this.highRiskCount = highRiskCount;
        }

        /**
         * Gets the count of medium-risk items identified in the scan.
         *
         * @return the number of medium-risk items
         */
        public int getMediumRiskCount() {
            return mediumRiskCount;
        }

        /**
         * Sets the count of medium-risk items discovered in the scan.
         *
         * @param mediumRiskCount the number of medium-risk items
         */
        public void setMediumRiskCount(int mediumRiskCount) {
            this.mediumRiskCount = mediumRiskCount;
        }

        /**
         * Gets the count of low-risk items in the scan statistics.
         *
         * @return the number of low-risk items
         */
        public int getLowRiskCount() {
            return lowRiskCount;
        }

        /**
         * Sets the count of low-risk items discovered during the scan.
         *
         * @param lowRiskCount the number of low-risk items
         */
        public void setLowRiskCount(int lowRiskCount) {
            this.lowRiskCount = lowRiskCount;
        }
    }
}