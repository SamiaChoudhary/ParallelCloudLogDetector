import java.util.List;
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
        int processedCount = 0;
        int threatCount = 0;

        for (LogEntry entry : logChunk) {
            if (entry == null || entry.isPoisonPill || entry.ip == null) {
                continue;
            }
            processedCount++;

            IpProfile profile = ipProfiles.computeIfAbsent(entry.ip, IpProfile::new);
            boolean isFailed = "FAILED".equalsIgnoreCase(entry.status);
            synchronized (profile) {
                profile.recordAttempt(isFailed, entry.intervalMs);
            }

            String detectedRule = null;
            if (bruteForceRule.isTriggered(entry, profile)) {
                detectedRule = bruteForceRule.getRuleName();
            } else if (credentialStuffingRule.isTriggered(entry, profile)) {
                detectedRule = credentialStuffingRule.getRuleName();
            } else if (portScanRule.isTriggered(entry, profile)) {
                detectedRule = portScanRule.getRuleName();
            } else if (geoAnomalyRule.isTriggered(entry, profile)) {
                detectedRule = geoAnomalyRule.getRuleName();
            }

            double aiConfidence = computeAiAnomalyScore(entry, profile);
            if (detectedRule != null || aiConfidence >= 0.80) {
                if (detectedRule == null) {
                    detectedRule = "AI_ANOMALY_BEHAVIOR";
                }
                double riskScore = severityCalculator.calculateRiskScore(
                        profile.getFailedAttempts(), entry.intervalMs, aiConfidence);
                String severity = severityCalculator.classifySeverity(riskScore);

                synchronized (profile) {
                    profile.setRiskScore(riskScore);
                    if ("CRITICAL".equals(severity)) {
                        profile.setBlocked(true);
                    }
                }

                ThreatAlert alert = new ThreatAlert(
                        entry.ip, detectedRule, severity, riskScore, aiConfidence, System.currentTimeMillis());
                aggregator.addAlert(alert);
                threatCount++;
            }
        }

        long durationMs = (System.nanoTime() - startTime) / 1_000_000L;
        return new ScanResult(workerId, processedCount, threatCount, durationMs);
    }

    private double computeAiAnomalyScore(LogEntry entry, IpProfile profile) {
        double failureFactor = Math.min(1.0, (entry.failedAttempts + profile.getFailedAttempts()) / 25.0);
        double speedFactor = entry.intervalMs < 100 ? (100.0 - entry.intervalMs) / 100.0 : 0.0;
        double rateFactor = profile.getFailureRate() / 100.0;
        return Math.min(1.0, (0.45 * failureFactor) + (0.35 * speedFactor) + (0.20 * rateFactor));
    }
}

