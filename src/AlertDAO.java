
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class AlertDAO {

    public AlertRecord saveAlert(AlertRecord alert)
            throws SQLException {

        String sql = "INSERT INTO sos_alerts " +
                "(user_id, alert_message, location, alert_status, alert_time) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, alert.getUserId());
            ps.setString(2, alert.getMessage());
            ps.setString(3, alert.getLocation());
            ps.setString(4, alert.getStatus());
            ps.setTimestamp(5, Timestamp.valueOf(alert.getAlertTime()));

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Saving SOS alert failed.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    int generatedId = rs.getInt(1);

                    return new AlertRecord(
                            generatedId,
                            alert.getUserId(),
                            alert.getMessage(),
                            alert.getLocation(),
                            alert.getStatus(),
                            alert.getAlertTime()
                    );
                }
            }

            throw new SQLException("Alert saved, but ID was not generated.");
        }
    }
}

