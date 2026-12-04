public class CsvSanitizer {
    public String sanitizeField(String raw) {
        if (raw == null) return "";
        return raw.replace("\"", "").replace("'", "").trim();
    }
    public String normalizeStatus(String status) {
        String clean = sanitizeField(status).toUpperCase();
        if (clean.isEmpty()) return "UNKNOWN";
        return clean;
    }
    public int parseSafeInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(sanitizeField(value));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    public boolean isHeaderLine(String line) {
        if (line == null) return false;
        String lower = line.trim().toLowerCase();
        return lower.startsWith("ip_address") || lower.startsWith("ip,");
    }
    public String[] splitAndCleanRow(String csvLine) {
        if (csvLine == null || csvLine.trim().isEmpty()) return new String[0];
        String[] rawTokens = csvLine.split(",");
        String[] cleaned = new String[rawTokens.length];
        for (int i = 0; i < rawTokens.length; i++) {
            cleaned[i] = sanitizeField(rawTokens[i]);
        }
        return cleaned;
    }
  }
