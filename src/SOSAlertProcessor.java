
import java.time.LocalDateTime;

public class SOSAlertProcessor implements AlertProcessor {

    @Override
    public AlertRecord processAlert(int userId, String location)
            throws Exception {

        if (location == null || location.trim().isEmpty()) {
            throw new Exception("Location cannot be empty!");
        }

        String message = "Emergency SOS Alert";

        AlertRecord alert = new AlertRecord(
                0,
                userId,
                message,
                location,
                "PENDING",
                LocalDateTime.now()
        );

        return alert;
    }
}
