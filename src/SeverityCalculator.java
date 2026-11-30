import java.util.List;

public class SeverityCalculator {
    public int calculateScore(List<String> triggeredRules, double aiConfidence) {
        int baseScore = 0;
        for (String rule : triggeredRules) {
            switch (rule) {
                case "BRUTE_FORCE_DETECTION":
                    baseScore += 35;
                    break;
                case "CREDENTIAL_STUFFING":
                    baseScore += 40;
                    break;
                case "PORT_SCAN_DETECTION":
                    baseScore += 25;
                    break;
                case "GEO_IMPOSSIBLE_TRAVEL":
                    baseScore += 30;
                    break;
                default:
                    baseScore += 15;
            }
        }
        int aiBonus = (int) (aiConfidence * 30);
        return Math.min(100, baseScore + aiBonus);
    }

    public String getSeverityLevel(int score) {
        if (score >= 80) return "CRITICAL";
        if (score >= 55) return "HIGH";
        if (score >= 30) return "MEDIUM";
        return "LOW";
    }
}