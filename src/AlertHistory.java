
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AlertHistory extends JFrame {

    private int userId;
    private JTable alertTable;
    private DefaultTableModel tableModel;

    public AlertHistory(int userId) {

        this.userId = userId;

        setTitle("Emergency SOS - Alert History");
        setSize(850, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel title = new JLabel("SOS Alert History");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setHorizontalAlignment(JLabel.CENTER);

        String[] columns = {
            "Alert ID",
            "Message",
            "Location",
            "Status",
            "Date & Time"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        alertTable = new JTable(tableModel);
        alertTable.setRowHeight(35);
        alertTable.setFont(new Font("Arial", Font.PLAIN, 12));

        alertTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane scrollPane = new JScrollPane(alertTable);

        JButton refreshButton = new JButton("Refresh History");
        JButton closeButton = new JButton("Close");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshButton.addActionListener(e -> loadHistory());

        closeButton.addActionListener(e -> dispose());

        loadHistory();

        setVisible(true);
    }

    private void loadHistory() {

        tableModel.setRowCount(0);

        String sql =
            "SELECT alert_id, alert_message, location, " +
            "alert_status, alert_time " +
            "FROM sos_alerts WHERE user_id = ? " +
            "ORDER BY alert_time DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, userId);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {

                Object[] row = {
                    rs.getInt("alert_id"),
                    rs.getString("alert_message"),
                    rs.getString("location"),
                    rs.getString("alert_status"),
                    rs.getTimestamp("alert_time")
                };

                tableModel.addRow(row);
            }

            rs.close();

            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "No SOS alerts found!"
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Error Loading Alert History: " + e.getMessage()
            );
        }
    }
}
