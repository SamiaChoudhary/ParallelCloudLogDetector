import java.util.List;
import java.util.Map;

public class MainApp {
    public static void main(String[] args) {
        try {
            // Member 1 components se logs aur profiles load karein
            LogGenerator generator = new LogGenerator();
            List<LogEntry> logs = generator.generateLogs(10000);
            LogParser parser = new LogParser();
            Map<String, IpProfile> profiles = parser.buildProfiles(logs);

            MetricsCollector metrics = new MetricsCollector();
            AlertAggregator finalAggregator = null;

            int[] threadConfigs = {1, 2, 4, 8};
            for (int threads : threadConfigs) {
                AlertAggregator aggregator = new AlertAggregator();
                WorkerPoolManager poolManager = new WorkerPoolManager(threads);
                long elapsed = poolManager.processLogsParallel(logs, profiles, aggregator);
                metrics.recordRun(threads, logs.size(), elapsed);
                finalAggregator = aggregator;
            }

            ConsoleDashboard dashboard = new ConsoleDashboard();
            dashboard.displaySummary(metrics, finalAggregator);

            CsvAlertExporter csvExporter = new CsvAlertExporter();
            csvExporter.exportToCsv("alerts_output.csv", finalAggregator.getAllAlerts());

            JsonReportWriter jsonWriter = new JsonReportWriter();
            jsonWriter.writeReport("benchmark_report.json", metrics, finalAggregator.getAllAlerts());

            System.out.println("Reports exported successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}