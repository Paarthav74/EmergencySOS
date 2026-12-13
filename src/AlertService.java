
public class AlertService {

    private final AlertProcessor processor;
    private final AlertDAO alertDAO;

    public AlertService() {
        this.processor = new SOSAlertProcessor();
        this.alertDAO = new AlertDAO();
    }

    public AlertRecord createSOSAlert(int userId, String location)
            throws Exception {

        // Step 1: Process and validate the alert
        AlertRecord alert = processor.processAlert(userId, location);

        // Step 2: Save the alert in MySQL
        AlertRecord savedAlert = alertDAO.saveAlert(alert);

        // Step 3: Return the saved alert
        return savedAlert;
    }
}
