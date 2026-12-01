public class GeoAnomalyRule {
<<<<<<< HEAD
    private static final double MIN_AVG_INTERVAL_MS = 1000.0;
    private static final int SUDDEN_SPIKE_INTERVAL_MS = 40;

    public boolean isTriggered(LogEntry entry, IpProfile profile) {
        if (entry == null || entry.isPoisonPill || profile == null) {
            return false;
        }
        if (profile.getTotalAttempts() < 3) {
            return false;
        }
        boolean suddenLocationJump = profile.getAverageIntervalMs() >= MIN_AVG_INTERVAL_MS
                && entry.intervalMs <= SUDDEN_SPIKE_INTERVAL_MS;
        return suddenLocationJump && "FAILED".equalsIgnoreCase(entry.status);
    }

    public String getRuleName() {
        return "GEO_ANOMALY_IMPOSSIBLE_TRAVEL";
=======
    private static final long IMPOSSIBLE_TRAVEL_MS = 300000; // 5 minutes

    public boolean evaluate(LogEntry entry, IpProfile profile) {
        if (entry == null || profile == null) {
            return false;
        }
        String lastCountry = profile.getLastKnownCountry();
        String currentCountry = entry.getCountry();
        if (lastCountry == null || currentCountry == null) {
            return false;
        }
        long elapsed = entry.getTimestamp() - profile.getLastSeenTimestamp();
        return !lastCountry.equalsIgnoreCase(currentCountry) && elapsed < IMPOSSIBLE_TRAVEL_MS;
    }

    public String getRuleName() {
        return "GEO_IMPOSSIBLE_TRAVEL";
>>>>>>> origin/main
    }
}