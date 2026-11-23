
public class SOSAlert {

    private int alertId;
    private int userId;
    private String message;
    private String location;
    private String status;

    public SOSAlert(int alertId, int userId, String message,
                    String location, String status) {

        this.alertId = alertId;
        this.userId = userId;
        this.message = message;
        this.location = location;
        this.status = status;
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
}
