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
    }
}