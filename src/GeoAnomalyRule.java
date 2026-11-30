public class GeoAnomalyRule {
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
    }
}