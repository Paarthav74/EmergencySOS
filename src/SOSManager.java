
import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;

public class SOSManager {

    private int userId;

    public SOSManager(int userId) {
        this.userId = userId;
    }

    public void triggerSOS() {

        int choice = JOptionPane.showConfirmDialog(
            null,
            "Are you sure you want to generate an emergency SOS alert?",
            "Emergency SOS",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String location = JOptionPane.showInputDialog(
            null,
            "Enter your current location:"
        );

        if (location == null || location.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                null,
                "Please enter your location to continue."
            );
            return;
        }

        ArrayList<String> contactDetails = new ArrayList<>();

        String fetchSQL =
            "SELECT contact_name, phone_number FROM emergency_contacts WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(fetchSQL)) {

            pst.setInt(1, userId);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {

                String details = rs.getString("contact_name") +
                    " - " + rs.getString("phone_number");

                contactDetails.add(details);
            }

            rs.close();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                null,
                "Error fetching contacts: " + e.getMessage()
            );
            return;
        }

        if (contactDetails.isEmpty()) {
            JOptionPane.showMessageDialog(
                null,
                "No emergency contacts found. Please add contacts first."
            );
            return;
        }

        StringBuilder message = new StringBuilder();

        message.append("EMERGENCY SOS ALERT!\n");
        message.append("I need immediate assistance.\n");
        message.append("My Location: ").append(location).append("\n");
        message.append("Emergency Contacts:\n");

        for (String contact : contactDetails) {
            message.append(contact).append("\n");
        }

        Thread alertThread = new Thread(new Runnable() {

            public void run() {

                boolean saved = saveAlert(
                    message.toString(),
                    location
                );

                SwingUtilities.invokeLater(new Runnable() {

                    public void run() {

                        if (saved) {
                            JOptionPane.showMessageDialog(
                                null,
                                "SOS Alert Generated Successfully!\n" +
                                "Alert saved in database.\n" +
                                "Total Contacts: " + contactDetails.size()
                            );
                        } else {
                            JOptionPane.showMessageDialog(
                                null,
                                "Failed to save SOS alert!"
                            );
                        }
                    }
                });
            }
        });

        alertThread.start();
    }

    private synchronized boolean saveAlert(
        String message, String location) {

        String sql =
            "INSERT INTO sos_alerts " +
            "(user_id, alert_message, location, alert_status) " +
            "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, userId);
            pst.setString(2, message);
            pst.setString(3, location);
            pst.setString(4, "GENERATED");

            pst.executeUpdate();

            return true;

        } catch (SQLException e) {

            System.out.println("SOS Error: " + e.getMessage());
            return false;
        }
    }
}
