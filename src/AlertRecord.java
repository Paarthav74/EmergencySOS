
import java.time.LocalDateTime;

public class AlertRecord {

    private int alertId;
    private int userId;
    private String message;
    private String location;
    private String status;
    private LocalDateTime alertTime;

    public AlertRecord(int alertId, int userId, String message,
                       String location, String status,
                       LocalDateTime alertTime) {
        this.alertId = alertId;
        this.userId = userId;
        this.message = message;
        this.location = location;
        this.status = status;
        this.alertTime = alertTime;
    }

    public int getAlertId() {
        return alertId;
    }

    public int getUserId() {
        return userId;
    }

    public String getMessage() {
        return message;
    }

    public String getLocation() {
        return location;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getAlertTime() {
        return alertTime;
    }

    @Override
    public String toString() {
        return "Alert ID: " + alertId +
               ", Location: " + location +
               ", Status: " + status +
               ", Time: " + alertTime;
    }
}
