import java.util.regex.Pattern;
public class LogValidator {
	private static final Pattern IPV4_PATTERN = Pattern.compile(
	        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
	    );
	    public boolean isValidIp(String ip) {
	        if (ip == null || ip.trim().isEmpty()) return false;
	        return IPV4_PATTERN.matcher(ip.trim()).matches();
	    }
	    public boolean isValidFailedAttempts(int attempts) {
	        return attempts >= ThresholdConstants.MIN_VALID_FAILED_ATTEMPTS && attempts <= 100000;
	    }
	    public boolean isValidInterval(int intervalMs) {
	        return intervalMs >= 0 && intervalMs <= ThresholdConstants.MAX_ALLOWED_INTERVAL_MS;
	    }
	    public boolean isValidStatus(String status) {
	        if (status == null) return false;
	        String clean = status.trim().toUpperCase();
	        return "SUCCESS".equals(clean) || "FAILED".equals(clean) || "BLOCKED".equals(clean);
	    }
	    public boolean isValidEntry(LogEntry entry) {
	        if (entry == null) return false;
	        if (entry.isPoisonPill) return true;
	        return isValidIp(entry.ip)
	            && isValidFailedAttempts(entry.failedAttempts)
	            && isValidInterval(entry.intervalMs)
	            && isValidStatus(entry.status);
	    }
	}
