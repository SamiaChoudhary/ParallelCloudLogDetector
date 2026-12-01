import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class WorkerPoolManager {
    private final int threadCount;

    public WorkerPoolManager(int threadCount) {
        this.threadCount = threadCount;
    }

    public long processLogsParallel(List<LogEntry> logs, Map<String, IpProfile> profiles, AlertAggregator aggregator) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<AIThreatWorker> workers = new ArrayList<>();

        for (LogEntry entry : logs) {
            IpProfile profile = profiles.get(entry.getIpAddress());
            workers.add(new AIThreatWorker(entry, profile, aggregator));
        }

        long startTime = System.currentTimeMillis();
        List<Future<String>> results = executor.invokeAll(workers);
        for (Future<String> f : results) {
            f.get();
        }
        long elapsed = System.currentTimeMillis() - startTime;
        executor.shutdown();
        return elapsed;
    }
}


