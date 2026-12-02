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
    }
}