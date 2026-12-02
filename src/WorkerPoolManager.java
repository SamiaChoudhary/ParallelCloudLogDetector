import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class WorkerPoolManager {
    private final int threadCount;

    public WorkerPoolManager(int threadCount) {
        this.threadCount = Math.max(1, threadCount);
    }

    public List<ScanResult> executeParallelScan(List<LogEntry> allLogs,
                                                ConcurrentHashMap<String, IpProfile> ipProfiles,
                                                AlertAggregator aggregator) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<ScanResult>> futures = new ArrayList<>();

        int totalLogs = allLogs.size();
        int chunkSize = (int) Math.ceil((double) totalLogs / threadCount);

        for (int i = 0; i < threadCount; i++) {
            int start = i * chunkSize;
            int end = Math.min(start + chunkSize, totalLogs);
            if (start >= totalLogs) {
                break;
            }
            List<LogEntry> chunk = allLogs.subList(start, end);
            AIThreatWorker worker = new AIThreatWorker(i + 1, chunk, ipProfiles, aggregator);
            futures.add(executor.submit(worker));
        }

        List<ScanResult> results = new ArrayList<>();
        for (Future<ScanResult> future : futures) {
            results.add(future.get());
        }

        executor.shutdown();
        return results;
    }
}