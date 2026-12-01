import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;

public class AIThreatWorker implements Callable<ScanResult> {
    private final int workerId;
    private final List<LogEntry> logChunk;
    private final ConcurrentHashMap<String, IpProfile> ipProfiles;
    private final AlertAggregator aggregator;
    private final BruteForceRule bruteForceRule;
    private final CredentialStuffingRule credentialStuffingRule;
    private final PortScanRule portScanRule;
    private final GeoAnomalyRule geoAnomalyRule;
    private final SeverityCalculator severityCalculator;

    public AIThreatWorker(int workerId, List<LogEntry> logChunk,
                          ConcurrentHashMap<String, IpProfile> ipProfiles,
                          AlertAggregator aggregator) {
        this.workerId = workerId;
        this.logChunk = logChunk;
        this.ipProfiles = ipProfiles;
        this.aggregator = aggregator;
        this.bruteForceRule = new BruteForceRule();
        this.credentialStuffingRule = new CredentialStuffingRule();
        this.portScanRule = new PortScanRule();
        this.geoAnomalyRule = new GeoAnomalyRule();
        this.severityCalculator = new SeverityCalculator();
    }

    @Override
    public ScanResult call() {
        long startTime = System.nanoTime();
        ScanResult result = new ScanResult();

        for (LogEntry entry : logChunk) {
            if (entry == null || entry.isPoisonPill) {
                continue;
            }
            result.incrementTotalLogs();

            if (entry.ip == null || entry.ip.isEmpty()) {
                result.incrementMalformedLogs();
                continue;
            }
            result.incrementValidLogs();

            IpProfile profile = ipProfiles.computeIfAbsent(entry.ip, IpProfile::new);
            boolean isFailed = "FAILED".equalsIgnoreCase(entry.status);
            synchronized (profile) {
                profile.recordAttempt(isFailed, entry.intervalMs);
            }

            List<String> triggeredRules = new ArrayList<>();
            if (bruteForceRule.isTriggered(entry, profile)) {
                triggeredRules.add("BRUTE_FORCE_DETECTION");
            }
            if (credentialStuffingRule.isTriggered(entry, profile)) {
                triggeredRules.add("CREDENTIAL_STUFFING");
            }
            if (portScanRule.isTriggered(entry, profile)) {
                triggeredRules.add("PORT_SCAN_DETECTION");
            }
            if (geoAnomalyRule.isTriggered(entry, profile)) {
                triggeredRules.add("GEO_IMPOSSIBLE_TRAVEL");
            }

            double aiConfidence = computeAiAnomalyScore(entry, profile);
            if (!triggeredRules.isEmpty() || aiConfidence >= ThresholdConstants.AI_CONFIDENCE_THRESHOLD) {
                if (triggeredRules.isEmpty()) {
                    triggeredRules.add("AI_ANOMALY_BEHAVIOR");
                }

                int riskScore = severityCalculator.calculateScore(triggeredRules, aiConfidence);
                String severity = severityCalculator.getSeverityLevel(riskScore);

                synchronized (profile) {
                    profile.setRiskScore(riskScore);
                    if ("CRITICAL".equals(severity)) {
                        profile.setBlocked(true);
                    }
                }

                String alertId = "ALT-" + workerId + "-" + UUID.randomUUID().toString().substring(0, 6);
                String primaryThreat = triggeredRules.get(0);
                ThreatAlert alert = new ThreatAlert(
                        alertId, entry.ip, primaryThreat, severity, profile.getFailedAttempts(), riskScore);

                result.addAlert(alert);
                aggregator.addAlert(entry.ip, severity, triggeredRules);
            }
        }

        long durationMs = Math.max(1L, (System.nanoTime() - startTime) / 1_000_000L);
        result.setExecutionTimeMs(durationMs);
        return result;
    }

    private double computeAiAnomalyScore(LogEntry entry, IpProfile profile) {
        double failureFactor = Math.min(1.0, (entry.failedAttempts + profile.getFailedAttempts()) / 25.0);
        double speedFactor = entry.intervalMs < 100 ? (100.0 - entry.intervalMs) / 100.0 : 0.0;
        double rateFactor = profile.getFailureRate() / 100.0;
        return Math.min(1.0, (0.45 * failureFactor) + (0.35 * speedFactor) + (0.20 * rateFactor));
    }
}