
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class AlertExecutor {

    public AlertRecord executeSOS(int userId, String location)
            throws Exception {

        ExecutorService executor = Executors.newSingleThreadExecutor();

        try {
            AlertTask task = new AlertTask(userId, location);

            Future<AlertRecord> future = executor.submit(task);

            return future.get();

        } finally {
            executor.shutdown();
        }
    }
}
