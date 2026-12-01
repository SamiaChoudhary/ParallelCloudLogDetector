import java.util.LinkedHashMap;
import java.util.Map;

public class MetricsCollector {
    private final Map<Integer, Long> executionTimesMs = new LinkedHashMap<>();