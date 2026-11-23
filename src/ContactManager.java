
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;

public class ContactManager extends JFrame {

    private int userId;
    private JTextField nameField, phoneField, relationField;
    private DefaultListModel<String> listModel;
    private JList<String> contactList;

    private ArrayList<Contact> contacts = new ArrayList<>();
    private HashMap<Integer, Contact> contactMap = new HashMap<>();

    public ContactManager(int userId) {

        this.userId = userId;

        setTitle("Emergency Contact Manager");
        setSize(550, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Manage Emergency Contacts");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setHorizontalAlignment(JLabel.CENTER);

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        nameField = new JTextField();
        phoneField = new JTextField();
        relationField = new JTextField();

        JButton addButton = new JButton("Add Contact");
        JButton deleteButton = new JButton("Delete Selected");

        inputPanel.add(new JLabel("Contact Name:"));
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Phone Number:"));
        inputPanel.add(phoneField);

        inputPanel.add(new JLabel("Relationship:"));
        inputPanel.add(relationField);

        inputPanel.add(addButton);
        inputPanel.add(deleteButton);

        listModel = new DefaultListModel<>();
        contactList = new JList<>(listModel);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        mainPanel.add(new JScrollPane(contactList), BorderLayout.SOUTH);

        add(mainPanel);

        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addContact();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteContact();
            }
        });

        loadContacts();

        setVisible(true);
    }

    private void addContact() {

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String relation = relationField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter name and phone number!");
            return;
        }

        if (!phone.matches("[0-9]{10}")) {
            JOptionPane.showMessageDialog(this, "Enter a valid 10-digit phone number!");
            return;
        }

        String sql = "INSERT INTO emergency_contacts " +
                "(user_id, contact_name, phone_number, relationship) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, userId);
            pst.setString(2, name);
            pst.setString(3, phone);
            pst.setString(4, relation);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Contact Added Successfully!");

            nameField.setText("");
            phoneField.setText("");
            relationField.setText("");

            loadContacts();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadContacts() {

        contacts.clear();
        contactMap.clear();
        listModel.clear();

        String sql = "SELECT * FROM emergency_contacts WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, userId);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {

                int id = rs.getInt("contact_id");

                Contact contact = new Contact(
                    id,
                    rs.getString("contact_name"),
                    rs.getString("phone_number"),
                    rs.getString("relationship")
                );

                contacts.add(contact);
                contactMap.put(id, contact);

                listModel.addElement(
                    id + " | " + contact.getName() + " | " +
                    contact.getPhone() + " | " + contact.getRelationship()
                );
            }

            rs.close();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deleteContact() {

        int selectedIndex = contactList.getSelectedIndex();

        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Select a contact first!");
            return;
        }

        Contact contact = contacts.get(selectedIndex);

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Delete " + contact.getName() + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM emergency_contacts WHERE contact_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, contact.getContactId());
            pst.setInt(2, userId);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Contact Deleted!");

            loadContacts();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
