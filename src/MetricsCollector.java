import java.util.LinkedHashMap;
import java.util.Map;

public class MetricsCollector {
    private final Map<Integer, Long> executionTimesMs = new LinkedHashMap<>();
    private final Map<Integer, Double> throughputMap = new LinkedHashMap<>();

    public void recordRun(int threads, int totalLogs, long timeMs) {
        long safeTime = Math.max(1, timeMs);
        double throughput = (totalLogs * 1000.0) / safeTime;
        executionTimesMs.put(threads, safeTime);
        throughputMap.put(threads, throughput);
    }

    public Map<Integer, Long> getExecutionTimesMs() {
        return executionTimesMs;
    }

    public Map<Integer, Double> getThroughputMap() {
        return throughputMap;
    }
}



