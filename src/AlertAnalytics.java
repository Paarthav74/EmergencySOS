
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class AlertAnalytics {

    public long getTotalAlerts(List<AlertRecord> alerts) {
        return alerts.stream().count();
    }

    public long countByStatus(List<AlertRecord> alerts, String status) {
        return alerts.stream()
                .filter(alert -> alert.getStatus().equalsIgnoreCase(status))
                .count();
    }

    public List<AlertRecord> getUserAlerts(
            List<AlertRecord> alerts, int userId) {

        return alerts.stream()
                .filter(alert -> alert.getUserId() == userId)
                .collect(Collectors.toList());
    }

    public Set<String> getUniqueLocations(List<AlertRecord> alerts) {
        return alerts.stream()
                .map(AlertRecord::getLocation)
                .collect(Collectors.toSet());
    }

    public Map<String, Long> getStatusSummary(
            List<AlertRecord> alerts) {

        return alerts.stream()
                .collect(Collectors.groupingBy(
                        AlertRecord::getStatus,
                        Collectors.counting()
                ));
    }
}
