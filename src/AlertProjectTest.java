
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AlertProjectTest {

    public static void main(String[] args) throws Exception {

        List<AlertRecord> alerts = new ArrayList<>();

        alerts.add(new AlertRecord(
                1, 101, "Emergency SOS Alert",
                "Solan", "PENDING", LocalDateTime.now()
        ));

        alerts.add(new AlertRecord(
                2, 102, "Emergency SOS Alert",
                "Shimla", "RESOLVED", LocalDateTime.now()
        ));

        alerts.add(new AlertRecord(
                3, 101, "Emergency SOS Alert",
                "Solan", "PENDING", LocalDateTime.now()
        ));

        AlertAnalytics analytics = new AlertAnalytics();

        System.out.println("Total Alerts: "
                + analytics.getTotalAlerts(alerts));

        System.out.println("Pending Alerts: "
                + analytics.countByStatus(alerts, "PENDING"));

        System.out.println("User 101 Alerts: "
                + analytics.getUserAlerts(alerts, 101).size());

        System.out.println("Unique Locations: "
                + analytics.getUniqueLocations(alerts));

        System.out.println("Status Summary: "
                + analytics.getStatusSummary(alerts));

        GenericRepository<AlertRecord> repository =
                new GenericRepository<>();

        for (AlertRecord alert : alerts) {
            repository.add(alert);
        }

        System.out.println("Repository Size: " + repository.size());

        AlertProcessor processor = new SOSAlertProcessor();

        AlertRecord newAlert =
                processor.processAlert(103, "Chandigarh");

        System.out.println("New Alert: " + newAlert);

        AlertCsvExporter exporter = new AlertCsvExporter();

        exporter.exportAlerts(alerts, "alerts.csv");

        System.out.println("CSV Export Successful!");
    }
}
