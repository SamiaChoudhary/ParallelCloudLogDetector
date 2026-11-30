public class PortScanRule {
    private static final int PORT_SCAN_THRESHOLD = 10;

    public boolean evaluate(LogEntry entry, IpProfile profile) {
        if (entry == null || profile == null) {
            return false;
        }
        return profile.getUniquePortsAccessed() >= PORT_SCAN_THRESHOLD;
    }

    public String getRuleName() {
        return "PORT_SCAN_DETECTION";
    }
}