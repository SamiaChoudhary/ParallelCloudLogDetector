import java.util.ArrayList;
import java.util.List;
public class ScanResult {
    private long totalLogsProcessed;
    private long validLogsCount;
    private long malformedLogsCount;
    private long threatsDetectedCount;
    private long executionTimeMs;
    private final List<ThreatAlert> alerts;
    public ScanResult() {
        this.totalLogsProcessed = 0;
        this.validLogsCount = 0;
        this.malformedLogsCount = 0;
        this.threatsDetectedCount = 0;
        this.executionTimeMs = 0;
        this.alerts = new ArrayList<>();
    }
    public void incrementTotalLogs() {
        this.totalLogsProcessed++;
    }
    public void incrementValidLogs() {
        this.validLogsCount++;
    }
    public void incrementMalformedLogs() {
        this.malformedLogsCount++;
    }
    public synchronized void addAlert(ThreatAlert alert) {
        this.alerts.add(alert);
        this.threatsDetectedCount++;
    }
    public void setExecutionTimeMs(long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }
    public long getTotalLogsProcessed() {
        return totalLogsProcessed;
    }
    public long getValidLogsCount() {
        return validLogsCount;
    }
    public long getMalformedLogsCount() {
        return malformedLogsCount;
    }
    public long getThreatsDetectedCount() {
        return threatsDetectedCount;
    }
    public long getExecutionTimeMs() {
        return executionTimeMs;
    }
    public List<ThreatAlert> getAlerts() {
        return new ArrayList<>(alerts);
    }
    public double getThroughputLogsPerSec() {
        if (executionTimeMs <= 0) return 0.0;
        return (totalLogsProcessed * 1000.0) / executionTimeMs;
    }
    @Override
    public String toString() {
        return "ScanResult{processed=" + totalLogsProcessed + ", threats=" + threatsDetectedCount + ", timeMs=" + executionTimeMs + "}";
    }
}