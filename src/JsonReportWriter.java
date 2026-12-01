import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

public class JsonReportWriter {
    public void writeReport(String filePath, MetricsCollector metrics, List<String> alerts) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("{");
            writer.println("  \"totalAlerts\": " + alerts.size() + ",");
            writer.println("  \"benchmarks\": [");
            int count = 0;
            Map<Integer, Long> times = metrics.getExecutionTimesMs();
            for (Map.Entry<Integer, Long> entry : times.entrySet()) {
                int threads = entry.getKey();
                long time = entry.getValue();
                double tput = metrics.getThroughputMap().get(threads);
                String comma = (++count < times.size()) ? "," : "";
                writer.printf("    {\"threads\": %d, \"timeMs\": %d, \"throughput\": %.2f}%s%n",
                        threads, time, tput, comma);
            }
            writer.println("  ]");
            writer.println("}");
        }
    }
}


