public class PortScanRule {
    private static final int PROBE_INTERVAL_THRESHOLD_MS = 50;
    private static final int MIN_TOTAL_PROBES = 10;

    public boolean isTriggered(LogEntry entry, IpProfile profile) {
        if (entry == null || entry.isPoisonPill || profile == null) {
            return false;
        }
        boolean ultraFastProbe = entry.intervalMs > 0 && entry.intervalMs <= PROBE_INTERVAL_THRESHOLD_MS;
        boolean highVolume = profile.getTotalAttempts() >= MIN_TOTAL_PROBES
                || entry.failedAttempts >= MIN_TOTAL_PROBES;
        return ultraFastProbe && highVolume;
    }

    public String getRuleName() {
        return "PORT_SCAN_PROBE";
    }
}