import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class RateLimiter {
    private final int maxRequestsPerWindow;
    private final long windowMs;
    private final Map<String, Integer> requestCounts = new ConcurrentHashMap<>();
    private final Map<String, Long> windowStarts = new ConcurrentHashMap<>();

    public RateLimiter(int maxRequestsPerWindow, long windowMs) {
        this.maxRequestsPerWindow = maxRequestsPerWindow;
        this.windowMs = windowMs;
    }

    public synchronized boolean isRateExceeded(String ip, long currentTimestamp) {
        long start = windowStarts.getOrDefault(ip, currentTimestamp);
        if (currentTimestamp - start > windowMs) {
            windowStarts.put(ip, currentTimestamp);
            requestCounts.put(ip, 1);
            return false;
        }
        int count = requestCounts.getOrDefault(ip, 0) + 1;
        requestCounts.put(ip, count);
        return count > maxRequestsPerWindow;
    }
}