import java.util.Map;

public class ConsoleDashboard {
    public void displaySummary(MetricsCollector metrics, AlertAggregator aggregator) {
        System.out.println("==================================================");
        System.out.println("   PARALLEL CLOUD LOG ANOMALY DETECTOR REPORT     ");
        System.out.println("==================================================");
        System.out.println("Total Threats Detected: " + aggregator.getTotalAlertCount());
        System.out.println("\n--- Thread Scaling Benchmark ---");