import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.concurrent.BlockingQueue;
public class LogProducer implements Runnable {
    private final BlockingQueue<LogEntry> queue;
    private final String filePath;
    private final int numWorkers;
    public LogProducer(BlockingQueue<LogEntry> queue, String filePath, int numWorkers) {
        this.queue = queue;
        this.filePath = filePath;
        this.numWorkers = numWorkers;
    }
    @Override
    public void run() {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine(); 
            int count = 0;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    String ip = parts[0].trim();
                    int failedAttempts = Integer.parseInt(parts[1].trim());
                    int intervalMs = Integer.parseInt(parts[2].trim());
                    String status = parts[3].trim();
                    queue.put(new LogEntry(ip, failedAttempts, intervalMs, status));
                    count++;
                }
                if (count % 100000 == 0 && count > 0) {
                    System.out.println("[Producer] Streamed " + count + " logs into buffer...");
                }
            }
            System.out.println("[Producer] Finished reading " + count + " total logs.");
            for (int i = 0; i < numWorkers; i++) {
                queue.put(new LogEntry(true));
            }
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("LogProducer interrupted or file error: " + e.getMessage());
}}}
