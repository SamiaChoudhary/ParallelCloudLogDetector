public class SystemConfig {
    private String inputFilePath;
    private String alertOutputPath;
    private String jsonReportPath;
    private int workerThreadCount;
    private int queueCapacity;
    private int batchSize;
    private boolean enableConsoleDashboard;
    private boolean enableAutoBlock;
    public SystemConfig() {
        this.inputFilePath = "cloud_logs.csv";
        this.alertOutputPath = "detected_threats.csv";
        this.jsonReportPath = "threat_summary.json";
        this.workerThreadCount = Runtime.getRuntime().availableProcessors();
        this.queueCapacity = 10000;
        this.batchSize = 1000;
        this.enableConsoleDashboard = true;
        this.enableAutoBlock = false;
    }
    public String getInputFilePath() {
        return inputFilePath;
    }
    public void setInputFilePath(String inputFilePath) {
        this.inputFilePath = inputFilePath;
    }
    public String getAlertOutputPath() {
        return alertOutputPath;
    }
    public void setAlertOutputPath(String alertOutputPath) {
        this.alertOutputPath = alertOutputPath;
    }
    public String getJsonReportPath() {
        return jsonReportPath;
    }
    public void setJsonReportPath(String jsonReportPath) {
        this.jsonReportPath = jsonReportPath;
    }
    public int getWorkerThreadCount() {
        return workerThreadCount;
    }
    public void setWorkerThreadCount(int workerThreadCount) {
        if (workerThreadCount > 0) {
            this.workerThreadCount = workerThreadCount;
        }
    }
    public int getQueueCapacity() {
        return queueCapacity;
    }
    public void setQueueCapacity(int queueCapacity) {
        if (queueCapacity >= 100) {
            this.queueCapacity = queueCapacity;
        }
    }
    public int getBatchSize() {
        return batchSize;
    }
    public void setBatchSize(int batchSize) {
        if (batchSize > 0) {
            this.batchSize = batchSize;
        }
    }
    public boolean isEnableConsoleDashboard() {
        return enableConsoleDashboard;
    }
    public void setEnableConsoleDashboard(boolean enableConsoleDashboard) {
        this.enableConsoleDashboard = enableConsoleDashboard;
    }
    public boolean isEnableAutoBlock() {
        return enableAutoBlock;
    }
    public void setEnableAutoBlock(boolean enableAutoBlock) {
        this.enableAutoBlock = enableAutoBlock;
    }
}