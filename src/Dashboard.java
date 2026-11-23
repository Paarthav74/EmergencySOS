
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Dashboard extends JFrame {

    private int userId;
    private String name;

    private Color backgroundColor = new Color(15, 23, 42);
    private Color cardColor = new Color(30, 41, 59);
    private Color redColor = new Color(220, 38, 38);
    private Color whiteColor = new Color(241, 245, 249);

    public Dashboard(int userId, String name) {

        this.userId = userId;
        this.name = name;

        setTitle("Emergency SOS System");
        setSize(850, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(backgroundColor);
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        // HEADER
        JPanel header = new JPanel(new GridLayout(2, 1, 5, 5));
        header.setBackground(backgroundColor);

        JLabel title = new JLabel("EMERGENCY SOS");
        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(new Color(248, 70, 70));
        title.setHorizontalAlignment(JLabel.CENTER);

        JLabel welcome = new JLabel("Welcome, " + name);
        welcome.setFont(new Font("Arial", Font.PLAIN, 18));
        welcome.setForeground(whiteColor);
        welcome.setHorizontalAlignment(JLabel.CENTER);

        header.add(title);
        header.add(welcome);

        // CENTER PANEL
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(backgroundColor);

        JButton sosButton = new JButton(
            "<html><center> SOS <br><font size='4'>TAP FOR EMERGENCY</font></center></html>"
        );

        sosButton.setPreferredSize(new Dimension(230, 230));
        sosButton.setFont(new Font("Arial", Font.BOLD, 32));
        sosButton.setForeground(Color.WHITE);
        sosButton.setBackground(redColor);
        sosButton.setFocusPainted(false);
        sosButton.setBorder(
            BorderFactory.createLineBorder(new Color(255, 100, 100), 4)
        );
        sosButton.setOpaque(true);

        centerPanel.add(sosButton);

        // RIGHT SIDE BUTTONS
        JPanel sidePanel = new JPanel(new GridLayout(3, 1, 12, 12));
        sidePanel.setBackground(backgroundColor);
        sidePanel.setPreferredSize(new Dimension(210, 230));

        JButton contactsButton = createButton("Manage Contacts");
        JButton historyButton = createButton("Alert History");
        JButton logoutButton = createButton("Logout");

        sidePanel.add(contactsButton);
        sidePanel.add(historyButton);
        sidePanel.add(logoutButton);

        // FOOTER
        JLabel helpline = new JLabel(
            "EMERGENCY HELPLINES     112 Police     |     108 Ambulance     |     101 Fire"
        );

        helpline.setFont(new Font("Arial", Font.BOLD, 13));
        helpline.setForeground(new Color(203, 213, 225));
        helpline.setHorizontalAlignment(JLabel.CENTER);

        // MAIN LAYOUT
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(sidePanel, BorderLayout.EAST);
        mainPanel.add(helpline, BorderLayout.SOUTH);

        add(mainPanel);

        // SOS ACTION
        sosButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                SOSManager manager = new SOSManager(userId);
                manager.triggerSOS();
            }
        });

        // CONTACTS ACTION
        contactsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new ContactManager(userId);
            }
        });

        // HISTORY ACTION
        historyButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new AlertHistory(userId);
            }
        });

        // LOGOUT ACTION
        logoutButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new LoginFrame();
                dispose();
            }
        });

        setVisible(true);
    }

    // METHOD TO CREATE STYLED BUTTONS
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setForeground(whiteColor);
        button.setBackground(cardColor);
        button.setFocusPainted(false);
        button.setBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105), 1)
        );
        button.setOpaque(true);

        return button;
    }
}
