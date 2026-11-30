import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

public class AIThreatWorker implements Callable<String> {
    private final LogEntry entry;
    private final IpProfile profile;
    private final BruteForceRule bruteForceRule = new BruteForceRule();
    private final CredentialStuffingRule stuffingRule = new CredentialStuffingRule();
    private final PortScanRule portScanRule = new PortScanRule();
    private final GeoAnomalyRule geoRule = new GeoAnomalyRule();
    private final SeverityCalculator severityCalculator = new SeverityCalculator();
    private final AlertAggregator aggregator;

    public AIThreatWorker(LogEntry entry, IpProfile profile, AlertAggregator aggregator) {
        this.entry = entry;
        this.profile = profile;
        this.aggregator = aggregator;
    }

    @Override
    public String call() {
        List<String> triggered = new ArrayList<>();
        if (bruteForceRule.evaluate(entry, profile)) triggered.add(bruteForceRule.getRuleName());
        if (stuffingRule.evaluate(entry, profile)) triggered.add(stuffingRule.getRuleName());
        if (portScanRule.evaluate(entry, profile)) triggered.add(portScanRule.getRuleName());
        if (geoRule.evaluate(entry, profile)) triggered.add(geoRule.getRuleName());

        double aiConfidence = computeAnomalyConfidence();
        if (!triggered.isEmpty() || aiConfidence >= 0.75) {
            int score = severityCalculator.calculateScore(triggered, aiConfidence);
            String level = severityCalculator.getSeverityLevel(score);
            aggregator.addAlert(entry.getIpAddress(), level, triggered);
            return level;
        }
        return "CLEAN";
    }

    private double computeAnomalyConfidence() {
        int total = Math.max(1, profile.getTotalRequests());
        double failRatio = (double) profile.getFailedAttempts() / total;
        return Math.min(1.0, failRatio * 1.2);
    }
}
