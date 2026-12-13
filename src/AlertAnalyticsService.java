
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AlertAnalyticsService {

    private final AlertAnalyticsDAO dao;
    private final AlertAnalytics analytics;

    public AlertAnalyticsService() {
        this.dao = new AlertAnalyticsDAO();
        this.analytics = new AlertAnalytics();
    }

    public long getTotalAlerts(int userId) throws Exception {
        List<AlertRecord> alerts = dao.getAlertsByUser(userId);
        return analytics.getTotalAlerts(alerts);
    }

    public long getPendingAlerts(int userId) throws Exception {
        List<AlertRecord> alerts = dao.getAlertsByUser(userId);
        return analytics.countByStatus(alerts, "PENDING");
    }

    public long getResolvedAlerts(int userId) throws Exception {
        List<AlertRecord> alerts = dao.getAlertsByUser(userId);
        return analytics.countByStatus(alerts, "RESOLVED");
    }

    public Set<String> getUniqueLocations(int userId) throws Exception {
        List<AlertRecord> alerts = dao.getAlertsByUser(userId);
        return analytics.getUniqueLocations(alerts);
    }

    public Map<String, Long> getStatusSummary(int userId) throws Exception {
        List<AlertRecord> alerts = dao.getAlertsByUser(userId);
        return analytics.getStatusSummary(alerts);
    }
}
