import java.io.File;

public class HealthCheckRunner {
    public boolean isInputFileReadable(String filePath) {
        if (filePath == null) return false;
        File file = new File(filePath);
        return file.exists() && file.isFile() && file.canRead();
    }

    public long getAvailableMemoryMb() {
        Runtime runtime = Runtime.getRuntime();
        long freeMem = runtime.maxMemory() - (runtime.totalMemory() - runtime.freeMemory());
        return freeMem / (1024 * 1024);
    }

    public int getRecommendedThreadCount() {
        int cores = Runtime.getRuntime().availableProcessors();
        return Math.max(2, cores);
    }

    public boolean runPreflightChecks(SystemConfig config) {
        if (!isInputFileReadable(config.getInputFilePath())) {
            System.err.println("[HealthCheck] Input file missing: " + config.getInputFilePath());
            return false;
        }
        if (getAvailableMemoryMb() < 64) {
            System.err.println("[HealthCheck] Insufficient JVM heap memory.");
            return false;
        }
        return true;
    }
}