import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
public class BatchReader {
    private final int batchSize;
    private final CsvSanitizer sanitizer;
    private final LogValidator validator;
    public BatchReader(int batchSize) {
        this.batchSize = batchSize;
        this.sanitizer = new CsvSanitizer();
        this.validator = new LogValidator();
}
public List<LogEntry> readNextBatch(BufferedReader reader, ScanResult scanResult) throws IOException {
    List<LogEntry> batch = new ArrayList<>(batchSize);
    String line;
    while (batch.size() < batchSize && (line = reader.readLine()) != null) {
        if (sanitizer.isHeaderLine(line)) continue;
        scanResult.incrementTotalLogs();
        String[] tokens = sanitizer.splitAndCleanRow(line);
        if (tokens.length == 4) {
            int failed = sanitizer.parseSafeInt(tokens[1], -1);
            int interval = sanitizer.parseSafeInt(tokens[2], -1);
            String status = sanitizer.normalizeStatus(tokens[3]);
            LogEntry entry = new LogEntry(tokens[0], failed, interval, status);
            if (validator.isValidEntry(entry)) {
                scanResult.incrementValidLogs();
                batch.add(entry);
            } else {
                    scanResult.incrementMalformedLogs();
                }
            } else {
                scanResult.incrementMalformedLogs();
            }
        }
        return batch;
    }
    public BufferedReader openReader(String filePath) throws IOException {
        return new BufferedReader(new FileReader(filePath));
    }
    }