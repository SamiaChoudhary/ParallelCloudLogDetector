<<<<<<< HEAD
public class ThresholdConstants {
    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final double MIN_FAILURE_RATE = 75.0;
    public static final int MIN_ATTEMPTS_FOR_STUFFING = 8;
    public static final int MAX_BURST_INTERVAL_MS = 120;
    public static final int PROBE_INTERVAL_THRESHOLD_MS = 50;
    public static final int MIN_TOTAL_PROBES = 10;
    public static final double AI_CONFIDENCE_THRESHOLD = 0.80;
=======
public final class ThresholdConstants {
    private ThresholdConstants() {    
    public static final int BRUTE_FORCE_MIN_FAILED_ATTEMPTS = 10;
    public static final int BRUTE_FORCE_CRITICAL_ATTEMPTS = 25;
    public static final int BRUTE_FORCE_MAX_INTERVAL_MS = 100;
    public static final int BURST_ATTACK_INTERVAL_MS = 30;
    public static final int PORT_SCAN_MIN_CONNECTIONS = 15;
    public static final double HIGH_RISK_SCORE_THRESHOLD = 75.0;
    public static final double CRITICAL_RISK_SCORE_THRESHOLD = 90.0;
    public static final double BASE_FAILED_ATTEMPT_WEIGHT = 2.5;
    public static final double SPEED_ANOMALY_WEIGHT = 35.0;
    public static final int MAX_ALLOWED_INTERVAL_MS = 3600000;
    public static final int MIN_VALID_FAILED_ATTEMPTS = 0;
    public static boolean isBruteForceAttempts(int failedAttempts) {
        return failedAttempts >= BRUTE_FORCE_MIN_FAILED_ATTEMPTS;
    }
    public static boolean isRapidInterval(int intervalMs) {
        return intervalMs >= 0 && intervalMs <= BRUTE_FORCE_MAX_INTERVAL_MS;
    }
    public static boolean isBurstSpeed(int intervalMs) {
        return intervalMs >= 0 && intervalMs <= BURST_ATTACK_INTERVAL_MS;
    }
>>>>>>> origin/main
}