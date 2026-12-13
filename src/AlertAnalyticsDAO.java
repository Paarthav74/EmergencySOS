
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AlertAnalyticsDAO {

    public List<AlertRecord> getAlertsByUser(int userId)
            throws Exception {

        List<AlertRecord> alerts = new ArrayList<>();

        String sql = "SELECT alert_id, user_id, alert_message, " +
                "location, alert_status, alert_time " +
                "FROM sos_alerts WHERE user_id=? " +
                "ORDER BY alert_time DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Timestamp timestamp = rs.getTimestamp("alert_time");

                    LocalDateTime alertTime = timestamp == null
                            ? null
                            : timestamp.toLocalDateTime();

                    AlertRecord alert = new AlertRecord(
                            rs.getInt("alert_id"),
                            rs.getInt("user_id"),
                            rs.getString("alert_message"),
                            rs.getString("location"),
                            rs.getString("alert_status"),
                            alertTime
                    );

                    alerts.add(alert);
                }
            }
        }

        return alerts;
    }
}
