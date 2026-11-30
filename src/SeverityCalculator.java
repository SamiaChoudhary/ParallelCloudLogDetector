import java.util.List;

public class SeverityCalculator {
    public int calculateScore(List<String> triggeredRules, double aiConfidence) {
        int baseScore = 0;
        for (String rule : triggeredRules) {