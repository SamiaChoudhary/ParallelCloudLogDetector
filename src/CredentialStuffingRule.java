<<<<<<< HEAD
public class CredentialStuffingRule {
    private static final int MIN_ATTEMPTS_FOR_STUFFING = 8;
    private static final int MAX_BURST_INTERVAL_MS = 120;

    public boolean isTriggered(LogEntry entry, IpProfile profile) {
        if (entry == null || entry.isPoisonPill || profile == null) {
            return false;
        }
        boolean rapidBurst = entry.intervalMs > 0 && entry.intervalMs <= MAX_BURST_INTERVAL_MS;
        boolean repeatedFailures = profile.getFailedAttempts() >= MIN_ATTEMPTS_FOR_STUFFING;
        return rapidBurst && repeatedFailures && "FAILED".equalsIgnoreCase(entry.status);
    }

    public String getRuleName() {
        return "CREDENTIAL_STUFFING";
=======
/**
 * Detects credential stuffing attacks based on unique username and failed attempt thresholds.
 */
public class CredentialStuffingRule {
    private static final String RULE_NAME = "CREDENTIAL_STUFFING";
    private static final int UNIQUE_USER_THRESHOLD = 15;

    /**
     * Evaluates whether the given log entry and IP profile indicate credential stuffing.
     */
    public boolean evaluate(LogEntry entry, IpProfile profile) {
        if (entry == null || profile == null) {
            return false;
        }
        return hasEnoughUniqueUsers(profile) && hasEnoughFailedAttempts(profile);
    }

    private boolean hasEnoughUniqueUsers(IpProfile profile) {
        return profile.getUniqueUsernamesAttempted() >= UNIQUE_USER_THRESHOLD;
    }

    private boolean hasEnoughFailedAttempts(IpProfile profile) {
        return profile.getFailedAttempts() >= UNIQUE_USER_THRESHOLD;
    }

    public String getRuleName() {
        return RULE_NAME;
>>>>>>> origin/main
    }
}