import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;


public class CsvAlertExporter {
    public void exportToCsv(String filePath, List<String> alerts) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("AlertID,Details");
            int id = 1;
            for (String alert : alerts) {
                writer.println(id++ + ",\"" + alert.replace("\"", "'") + "\"");
            }
        }
    }
}