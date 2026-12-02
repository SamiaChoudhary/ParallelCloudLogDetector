public class BruteForceRule {
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final double MIN_FAILURE_RATE = 75.0;

    public boolean isTriggered(LogEntry entry, IpProfile profile) {
        if (entry == null || entry.isPoisonPill || profile == null) {
            return false;
        }
        boolean highLogFailures = entry.failedAttempts >= MAX_FAILED_ATTEMPTS;
        boolean highProfileFailures = profile.getFailedAttempts() >= MAX_FAILED_ATTEMPTS
                && profile.getFailureRate() >= MIN_FAILURE_RATE;
        return highLogFailures || highProfileFailures;
    }

    public String getRuleName() {
        return "BRUTE_FORCE_ATTACK";
    }
}