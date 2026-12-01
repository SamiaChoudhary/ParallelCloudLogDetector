import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class AlertAggregator {
    private final List<String> allAlerts = Collections.synchronizedList(new ArrayList<>());
    private final Map<String, Integer> alertsByIp = new ConcurrentHashMap<>();

    public void addAlert(String ip, String severity, List<String> rules) {
        String formatted = String.format("[%s] IP=%s | Rules=%s", severity, ip, rules);
        allAlerts.add(formatted);
        alertsByIp.merge(ip, 1, Integer::sum);
    }

    public List<String> getAllAlerts() {
        return new ArrayList<>(allAlerts);
    }

    public Map<String, Integer> getAlertsByIp() {
        return alertsByIp;
    }

    public int getTotalAlertCount() {
        return allAlerts.size();
    }
}