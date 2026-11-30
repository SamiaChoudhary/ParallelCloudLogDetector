import java.util.HashSet;
import java.util.Set;
public class SubnetWhitelist {
    private final Set<String> whitelistedPrefixes;
    private final Set<String> exactWhitelistedIps;
    public SubnetWhitelist() {
        this.whitelistedPrefixes = new HashSet<>();
        this.exactWhitelistedIps = new HashSet<>();
        loadDefaultTrustedSubnets();
    }
    private void loadDefaultTrustedSubnets() {
        whitelistedPrefixes.add("127.0.0.");
        whitelistedPrefixes.add("10.10.0.");
        exactWhitelistedIps.add("192.168.0.1");
    }
    public void addSubnetPrefix(String prefix) {
        if (prefix != null && !prefix.trim().isEmpty()) {
            whitelistedPrefixes.add(prefix.trim());
        }
    }
    public void addExactIp(String ip) {
        if (ip != null && !ip.trim().isEmpty()) {
            exactWhitelistedIps.add(ip.trim());
        }
    }
    public void removeExactIp(String ip) {
        exactWhitelistedIps.remove(ip);
    }
    public boolean isWhitelisted(String ip) {
        if (ip == null) return false;
        if (exactWhitelistedIps.contains(ip)) return true;
        for (String prefix : whitelistedPrefixes) {
            if (ip.startsWith(prefix)) return true;
        }
        return false;
    }

    public int getTotalWhitelistedRules() {
        return whitelistedPrefixes.size() + exactWhitelistedIps.size();
    }
}