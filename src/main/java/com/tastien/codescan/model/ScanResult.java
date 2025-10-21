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
 * Creates an empty ScanResult instance.
 *
 * <p>All fields are left unset (null for reference types, zero for primitives) and must be populated
 * by callers as needed.</p>
 */
    public ScanResult() {}

    /**
     * Create a ScanResult initialized with the given scan identifier and project path.
     *
     * The constructor sets the start time to the current time and marks the scan status as RUNNING.
     *
     * @param scanId      identifier for the scan task
     * @param projectPath filesystem path of the scanned project
     */
    public ScanResult(String scanId, String projectPath) {
        this.scanId = scanId;
        this.projectPath = projectPath;
        this.startTime = LocalDateTime.now();
        this.status = ScanStatus.RUNNING;
    }

    /**
     * Gets the scan task identifier.
     *
     * @return the scan task identifier, or {@code null} if not set
     */
    public String getScanId() {
        return scanId;
    }

    /**
     * Sets the identifier for this scan result.
     *
     * @param scanId the unique identifier for the scan task
     */
    public void setScanId(String scanId) {
        this.scanId = scanId;
    }

    /**
     * Gets the path of the scanned project.
     *
     * @return the project path, or null if it has not been set
     */
    public String getProjectPath() {
        return projectPath;
    }

    /**
     * Sets the path of the scanned project.
     *
     * @param projectPath the filesystem path to the scanned project
     */
    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }

    /**
     * The time when the scan started.
     *
     * @return the scan start time, or null if not set
     */
    public LocalDateTime getStartTime() {
        return startTime;
    }

    /**
     * Sets the time when the scan started.
     *
     * @param startTime the start time to set, or null to clear the recorded start time
     */
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    /**
     * The time when the scan ended.
     *
     * @return the end time of the scan, or {@code null} if the scan has not finished
     */
    public LocalDateTime getEndTime() {
        return endTime;
    }

    /**
     * Sets the scan end time.
     *
     * @param endTime the time when the scan finished; may be {@code null} if the end time is not yet known
     */
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    /**
     * Gets the current status of the scan.
     *
     * @return the current {@link ScanStatus} of the scan.
     */
    public ScanStatus getStatus() {
        return status;
    }

    /**
     * Set the scan's current status.
     *
     * @param status the new scan status
     */
    public void setStatus(ScanStatus status) {
        this.status = status;
    }

    /**
     * Get the total number of files to be scanned.
     *
     * @return the total number of files to be scanned
     */
    public int getTotalFiles() {
        return totalFiles;
    }

    /**
     * Sets the total number of files to be scanned.
     *
     * @param totalFiles the total number of files to scan
     */
    public void setTotalFiles(int totalFiles) {
        this.totalFiles = totalFiles;
    }

    /**
     * Gets the number of files that have been scanned.
     *
     * @return the number of files that have been scanned
     */
    public int getScannedFiles() {
        return scannedFiles;
    }

    /**
     * Set the number of files that have been scanned for this scan result.
     *
     * @param scannedFiles the number of files scanned (expected to be greater than or equal to 0)
     */
    public void setScannedFiles(int scannedFiles) {
        this.scannedFiles = scannedFiles;
    }

    /**
     * Get the collection of detected risk items for this scan.
     *
     * @return the list of detected {@code RiskItem} objects, or {@code null} if no risk items have been set
     */
    public List<RiskItem> getRiskItems() {
        return riskItems;
    }

    /**
     * Sets the collection of detected risk items associated with this scan.
     *
     * @param riskItems list of RiskItem objects representing detected risks; may be null to clear existing items
     */
    public void setRiskItems(List<RiskItem> riskItems) {
        this.riskItems = riskItems;
    }

    /**
     * Accesses the aggregated scan statistics for this scan.
     *
     * @return the ScanStatistics for this scan, or {@code null} if not set
     */
    public ScanStatistics getStatistics() {
        return statistics;
    }

    /**
     * Sets the aggregated scan statistics for this scan result.
     *
     * @param statistics the ScanStatistics instance containing aggregated risk counts and per-category counts
     */
    public void setStatistics(ScanStatistics statistics) {
        this.statistics = statistics;
    }

    /**
     * Retrieves the error message recorded for the scan, if any.
     *
     * @return the error message when a scan failed, or null if no error was recorded
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error message describing why the scan failed.
     *
     * @param errorMessage the error detail to associate with this scan; may be null to clear the message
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
         * Associates a human-readable description with this scan status.
         *
         * @param description the description text for the status
         */
        ScanStatus(String description) {
            this.description = description;
        }

        /**
         * Gets the human-readable description associated with this scan status.
         *
         * @return the description string for this scan status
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
         * Gets the mapping of risk categories to their detected counts.
         *
         * @return a {@code Map<RiskCategory, Integer>} where each key is a risk category and each value is the count for that category, or {@code null} if not set
         */
        public Map<RiskCategory, Integer> getRiskCategoryCount() {
            return riskCategoryCount;
        }

        /**
         * Set the counts of detected risks grouped by risk category.
         *
         * @param riskCategoryCount a map from RiskCategory to the number of detected items for that category; may be null to clear the stored counts
         */
        public void setRiskCategoryCount(Map<RiskCategory, Integer> riskCategoryCount) {
            this.riskCategoryCount = riskCategoryCount;
        }

        /**
         * Total number of detected risk items in the scan.
         *
         * @return the total number of detected risk items
         */
        public int getTotalRiskCount() {
            return totalRiskCount;
        }

        /**
         * Set the total number of detected risk items.
         *
         * @param totalRiskCount the total number of detected risk items
         */
        public void setTotalRiskCount(int totalRiskCount) {
            this.totalRiskCount = totalRiskCount;
        }

        /**
         * Gets the count of high-risk items detected in the scan.
         *
         * @return the number of high-risk items
         */
        public int getHighRiskCount() {
            return highRiskCount;
        }

        /**
         * Set the number of high-risk items detected in the scan.
         *
         * @param highRiskCount the count of high-risk items
         */
        public void setHighRiskCount(int highRiskCount) {
            this.highRiskCount = highRiskCount;
        }

        /**
         * Gets the number of medium-risk items detected in the scan.
         *
         * @return the number of medium-risk items
         */
        public int getMediumRiskCount() {
            return mediumRiskCount;
        }

        /**
         * Sets the number of medium-risk items in the scan statistics.
         *
         * @param mediumRiskCount the count of medium-risk items (must be greater than or equal to 0)
         */
        public void setMediumRiskCount(int mediumRiskCount) {
            this.mediumRiskCount = mediumRiskCount;
        }

        /**
         * Gets the number of low-risk items detected in the scan.
         *
         * @return the number of low-risk items
         */
        public int getLowRiskCount() {
            return lowRiskCount;
        }

        /**
         * Sets the number of low-severity risk items detected by the scan.
         *
         * @param lowRiskCount the count of low-severity risk items
         */
        public void setLowRiskCount(int lowRiskCount) {
            this.lowRiskCount = lowRiskCount;
        }
    }
}