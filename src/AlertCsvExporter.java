
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class AlertCsvExporter {

    public void exportAlerts(List<AlertRecord> alerts, String fileName)
            throws IOException {

        try (BufferedWriter writer = Files.newBufferedWriter(
                Path.of(fileName), StandardCharsets.UTF_8)) {

            writer.write("Alert ID,User ID,Message,Location,Status,Alert Time");
            writer.newLine();

            for (AlertRecord alert : alerts) {
                writer.write(
                        alert.getAlertId() + "," +
                        alert.getUserId() + "," +
                        escape(alert.getMessage()) + "," +
                        escape(alert.getLocation()) + "," +
                        escape(alert.getStatus()) + "," +
                        escape(alert.getAlertTime().toString())
                );

                writer.newLine();
            }
        }
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
