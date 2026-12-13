
public interface AlertProcessor {

    AlertRecord processAlert(int userId, String location)
            throws Exception;

}
