import java.util.Map;

public class ConsoleDashboard {
    public void displaySummary(MetricsCollector metrics, AlertAggregator aggregator) {
        System.out.println("==================================================");
        System.out.println("   PARALLEL CLOUD LOG ANOMALY DETECTOR REPORT     ");
        System.out.println("==================================================");
        System.out.println("Total Threats Detected: " + aggregator.getTotalAlertCount());
        System.out.println("\n--- Thread Scaling Benchmark ---");
        for (Map.Entry<Integer, Long> entry : metrics.getExecutionTimesMs().entrySet()) {
            int threads = entry.getKey();
            long ms = entry.getValue();
            double tput = metrics.getThroughputMap().get(threads);
            System.out.printf("Threads: %-3d | Time: %-6d ms | Throughput: %.2f logs/sec%n",
                    threads, ms, tput);
        }
        System.out.println("==================================================");
    }
    
    
    
    
}