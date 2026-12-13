
import java.util.concurrent.Callable;

public class AlertTask implements Callable<AlertRecord> {

    private final int userId;
    private final String location;

    public AlertTask(int userId, String location) {
        this.userId = userId;
        this.location = location;
    }

    @Override
    public AlertRecord call() throws Exception {
        AlertService service = new AlertService();

        return service.createSOSAlert(userId, location);
    }
}
