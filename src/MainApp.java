import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class MainApp {
    public static void main(String[] args) {
        try {
            String logFile = "cloud_logs.csv";
            File file = new File(logFile);
            if (!file.exists()) {
                System.out.println("Generating dataset via LogGenerator...");
                LogGenerator.main(new String[]{});
            }

            List<LogEntry> logs = loadLogsFromCsv(logFile);
            System.out.println("Loaded " + logs.size() + " cloud log entries.");

            int[] threadConfigs = {1, 2, 4, 8};
            MetricsCollector metricsCollector = new MetricsCollector();
            AlertAggregator finalAggregator = new AlertAggregator();

            for (int threads : threadConfigs) {
                ConcurrentHashMap<String, IpProfile> profiles = new ConcurrentHashMap<>();
                AlertAggregator runAggregator = new AlertAggregator();
                WorkerPoolManager poolManager = new WorkerPoolManager(threads);

                long startTime = System.nanoTime();
                poolManager.executeParallelScan(logs, profiles, runAggregator);
                long elapsedMs = Math.max(1L, (System.nanoTime() - startTime) / 1_000_000L);

                metricsCollector.recordRun(threads, logs.size(), elapsedMs, runAggregator.getTotalAlerts());
                if (threads == 8) {
                    finalAggregator = runAggregator;
                }
            }

            ConsoleDashboard dashboard = new ConsoleDashboard();
            dashboard.displaySummary(logs.size(), finalAggregator, metricsCollector);

            CsvAlertExporter csvExporter = new CsvAlertExporter();
            csvExporter.exportAlerts("alerts_output.csv", finalAggregator.getAlerts());

            JsonReportWriter jsonWriter = new JsonReportWriter();
            jsonWriter.writeBenchmarkReport("benchmark_report.json", metricsCollector);

            System.out.println("Execution completed! Reports saved: alerts_output.csv & benchmark_report.json");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static List<LogEntry> loadLogsFromCsv(String filePath) throws Exception {
        List<LogEntry> entries = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    String ip = parts[0].trim();
                    int failed = Integer.parseInt(parts[1].trim());
                    int interval = Integer.parseInt(parts[2].trim());
                    String status = parts[3].trim();
                    entries.add(new LogEntry(ip, failed, interval, status));
                }
            }
        }
        return entries;
    }
}
