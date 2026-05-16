import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class HostelManagement extends JFrame {
    private JTabbedPane tabs;
    private Connection con;

    // 🎨 Pastel Theme Colors
    private final Color pastelBlue = new Color(230, 240, 255);
    private final Color cornflowerBlue = new Color(100, 149, 237);
    private final Color lavender = new Color(200, 162, 200);
    private final Color mintGreen = new Color(200, 230, 201);

    public HostelManagement() {
        setTitle("Hostel Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/hostel_management", "root", "mThor3#11");
            System.out.println("✅ Connected to Database");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Database Connection Failed!\n" + e.getMessage());
        }

        tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.setBackground(pastelBlue);

        tabs.add("👩‍🎓 Students", createStudentPanel());
        tabs.add("💰 Fees", createFeesPanel());
        tabs.add("🧑‍🏫 Warden", createWardenPanel());
        tabs.add("🧾 Maintenance", createMaintenancePanel());

        add(tabs, BorderLayout.CENTER);
    }

    // ---------------- STUDENT PANEL ----------------
    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(pastelBlue);

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 10));
        form.setBackground(mintGreen);
        form.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(lavender, 2), "Add Student"));

        JTextField nameField = new JTextField();
        JTextField genderField = new JTextField();
        JTextField dobField = new JTextField();
        JTextField contactField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField admissionField = new JTextField();
        JTextField roomField = new JTextField();

        form.add(new JLabel("Name:")); form.add(nameField);
        form.add(new JLabel("Gender:")); form.add(genderField);
        form.add(new JLabel("DOB (YYYY-MM-DD):")); form.add(dobField);
        form.add(new JLabel("Contact:")); form.add(contactField);
        form.add(new JLabel("Email:")); form.add(emailField);
        form.add(new JLabel("Admission Date:")); form.add(admissionField);
        form.add(new JLabel("Room ID:")); form.add(roomField);

        JButton addBtn = new JButton("Add Student");
        JButton viewBtn = new JButton("View Students");
        JButton deleteBtn = new JButton("Delete by Name");
        JButton searchBtn = new JButton("Search");
        JTextField searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(150, 25));

        styleButton(addBtn, cornflowerBlue);
        styleButton(viewBtn, lavender);
        styleButton(deleteBtn, new Color(255, 99, 99));
        styleButton(searchBtn, mintGreen.darker());

        JPanel actionPanel = new JPanel();
        actionPanel.setBackground(pastelBlue);
        actionPanel.add(addBtn);
        actionPanel.add(viewBtn);
        actionPanel.add(deleteBtn);
        actionPanel.add(searchField);
        actionPanel.add(searchBtn);

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Gender", "DOB", "Contact", "Email", "Admission Date", "Room ID"}, 0
        );
        JTable table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);

        addBtn.addActionListener(e -> {
            try {
                String q = "INSERT INTO student (name, gender, dob, contact_no, email, admission_date, room_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(q);
                ps.setString(1, nameField.getText());
                ps.setString(2, genderField.getText());
                ps.setString(3, dobField.getText());
                ps.setString(4, contactField.getText());
                ps.setString(5, emailField.getText());
                ps.setString(6, admissionField.getText());
                ps.setString(7, roomField.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "✅ Student Added Successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        viewBtn.addActionListener(e -> {
            try {
                model.setRowCount(0);
                String query = "SELECT student_id, name, gender, dob, contact_no, email, admission_date, room_id FROM student";
                PreparedStatement ps = con.prepareStatement(query);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("student_id"), rs.getString("name"), rs.getString("gender"),
                        rs.getDate("dob"), rs.getString("contact_no"),
                        rs.getString("email"), rs.getDate("admission_date"), rs.getInt("room_id")
                    });
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error loading data: " + ex.getMessage());
            }
        });

        deleteBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog("Enter Name to Delete:");
            if (name != null && !name.isEmpty()) {
                try {
                    PreparedStatement ps = con.prepareStatement("DELETE FROM student WHERE name=?");
                    ps.setString(1, name);
                    int rows = ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, rows > 0 ? "✅ Deleted successfully!" : "No record found!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error deleting student!");
                }
            }
        });

        searchBtn.addActionListener(e -> {
            String key = searchField.getText().trim();
            if (key.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a name or room ID to search!");
                return;
            }
            try {
                model.setRowCount(0);
                String query = "SELECT student_id, name, gender, dob, contact_no, email, admission_date, room_id FROM student WHERE name LIKE ? OR room_id LIKE ?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, "%" + key + "%");
                ps.setString(2, "%" + key + "%");
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("student_id"), rs.getString("name"), rs.getString("gender"),
                        rs.getDate("dob"), rs.getString("contact_no"),
                        rs.getString("email"), rs.getDate("admission_date"), rs.getInt("room_id")
                    });
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Search failed!");
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);
        return panel;
    }

    // ---------------- FEES PANEL ----------------
    private JPanel createFeesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(pastelBlue);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBackground(mintGreen);
        form.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(lavender, 2), "Add / Update Fees"));

        JTextField studentIdField = new JTextField();
        JTextField amountField = new JTextField();
        JTextField dueField = new JTextField();
        JTextField paidField = new JTextField();
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Paid", "Pending"});

        form.add(new JLabel("Student ID:")); form.add(studentIdField);
        form.add(new JLabel("Amount:")); form.add(amountField);
        form.add(new JLabel("Due Date (YYYY-MM-DD):")); form.add(dueField);
        form.add(new JLabel("Paid Date (YYYY-MM-DD):")); form.add(paidField);
        form.add(new JLabel("Status:")); form.add(statusBox);

        JButton addBtn = new JButton("Add Fee Record");
        JButton viewBtn = new JButton("View All Fees");
        JButton deleteBtn = new JButton("Delete Fee");
        JButton updateBtn = new JButton("Update Status");

        styleButton(addBtn, cornflowerBlue);
        styleButton(viewBtn, lavender);
        styleButton(deleteBtn, new Color(255, 99, 99));
        styleButton(updateBtn, mintGreen.darker());

        JPanel actionPanel = new JPanel();
        actionPanel.setBackground(pastelBlue);
        actionPanel.add(addBtn);
        actionPanel.add(viewBtn);
        actionPanel.add(updateBtn);
        actionPanel.add(deleteBtn);

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Fee ID", "Student Name", "Amount", "Due Date", "Paid Date", "Status"}, 0
        );
        JTable table = new JTable(model);
        table.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(table);

        addBtn.addActionListener(e -> {
            try {
                String query = "INSERT INTO fees (student_id, amount, due_date, paid_date, status) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, studentIdField.getText());
                ps.setString(2, amountField.getText());
                ps.setString(3, dueField.getText());
                ps.setString(4, paidField.getText());
                ps.setString(5, statusBox.getSelectedItem().toString());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "✅ Fee Record Added Successfully!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error adding fee: " + ex.getMessage());
            }
        });

        viewBtn.addActionListener(e -> {
            try {
                model.setRowCount(0);
                String query = """
                    SELECT f.fee_id, s.name AS student_name, f.amount, f.due_date, f.paid_date, f.status
                    FROM fees f
                    JOIN student s ON f.student_id = s.student_id
                """;
                PreparedStatement ps = con.prepareStatement(query);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Object[] row = {
                        rs.getInt("fee_id"),
                        rs.getString("student_name"),
                        rs.getDouble("amount"),
                        rs.getDate("due_date"),
                        rs.getDate("paid_date"),
                        rs.getString("status")
                    };
                    model.addRow(row);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error retrieving fees: " + ex.getMessage());
            }
        });

        updateBtn.addActionListener(e -> {
            String id = JOptionPane.showInputDialog("Enter Fee ID to Update:");
            if (id != null && !id.isEmpty()) {
                String newStatus = JOptionPane.showInputDialog("Enter new status (Paid/Pending):");
                String newPaidDate = JOptionPane.showInputDialog("Enter new Paid Date (YYYY-MM-DD):");
                if (newStatus != null && newPaidDate != null && !newStatus.isEmpty() && !newPaidDate.isEmpty()) {
                    try {
                        String query = "UPDATE fees SET status=?, paid_date=? WHERE fee_id=?";
                        PreparedStatement ps = con.prepareStatement(query);
                        ps.setString(1, newStatus);
                        ps.setString(2, newPaidDate);
                        ps.setString(3, id);
                        int rows = ps.executeUpdate();
                        JOptionPane.showMessageDialog(this,
                                rows > 0 ? "✅ Fee Record Updated Successfully!" : "⚠️ No matching record found!");
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "Error updating fee: " + ex.getMessage());
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Please enter both Status and Paid Date!");
                }
            }
        });

        deleteBtn.addActionListener(e -> {
            String id = JOptionPane.showInputDialog("Enter Fee ID to Delete:");
            if (id != null && !id.isEmpty()) {
                try {
                    PreparedStatement ps = con.prepareStatement("DELETE FROM fees WHERE fee_id=?");
                    ps.setString(1, id);
                    int rows = ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, rows > 0 ? "✅ Deleted Successfully!" : "No record found!");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error deleting fee: " + ex.getMessage());
                }
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = (String) table.getValueAt(row, 5);
                if ("Paid".equalsIgnoreCase(status)) {
                    c.setBackground(new Color(200, 255, 200));
                } else {
                    c.setBackground(new Color(255, 200, 200));
                }
                return c;
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);
        return panel;
    }

    // ---------------- WARDEN PANEL ----------------
    private JPanel createWardenPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(pastelBlue);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBackground(mintGreen);
        form.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(lavender, 2), "Add / Update Warden"));

        JTextField nameField = new JTextField();
        JTextField contactField = new JTextField();
        JTextField emailField = new JTextField();

        form.add(new JLabel("Name:")); form.add(nameField);
        form.add(new JLabel("Contact No:")); form.add(contactField);
        form.add(new JLabel("Email:")); form.add(emailField);

        JButton addBtn = new JButton("Add Warden");
        JButton viewBtn = new JButton("View Wardens");
        JButton updateBtn = new JButton("Update Contact");
        JButton deleteBtn = new JButton("Delete Warden");

        styleButton(addBtn, cornflowerBlue);
        styleButton(viewBtn, lavender);
        styleButton(updateBtn, mintGreen.darker());
        styleButton(deleteBtn, new Color(255, 99, 99));

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(pastelBlue);
        buttonPanel.add(addBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Contact", "Email"}, 0
        );
        JTable table = new JTable(model);
        table.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(table);

        addBtn.addActionListener(e -> {
            try {
                String query = "INSERT INTO warden (name, contact_no, email) VALUES (?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, nameField.getText());
                ps.setString(2, contactField.getText());
                ps.setString(3, emailField.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "✅ Warden Added Successfully!");
                nameField.setText(""); contactField.setText(""); emailField.setText("");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error adding warden: " + ex.getMessage());
            }
        });

        viewBtn.addActionListener(e -> {
            try {
                model.setRowCount(0);
                ResultSet rs = con.createStatement().executeQuery("SELECT * FROM warden");
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("warden_id"),
                        rs.getString("name"),
                        rs.getString("contact_no"),
                        rs.getString("email")
                    });
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error loading wardens: " + ex.getMessage());
            }
        });

        updateBtn.addActionListener(e -> {
            String id = JOptionPane.showInputDialog("Enter Warden ID to Update Contact:");
            if (id != null && !id.isEmpty()) {
                String newContact = JOptionPane.showInputDialog("Enter New Contact Number:");
                if (newContact != null && !newContact.isEmpty()) {
                    try {
                        PreparedStatement ps = con.prepareStatement("UPDATE warden SET contact_no=? WHERE warden_id=?");
                        ps.setString(1, newContact);
                        ps.setString(2, id);
                        int rows = ps.executeUpdate();
                        JOptionPane.showMessageDialog(this, rows > 0 ? "✅ Contact Updated!" : "⚠️ No record found!");
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "Error updating contact: " + ex.getMessage());
                    }
                }
            }
        });

        deleteBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog("Enter Warden Name to Delete:");
            if (name != null && !name.isEmpty()) {
                try {
                    PreparedStatement ps = con.prepareStatement("DELETE FROM warden WHERE name=?");
                    ps.setString(1, name);
                    int rows = ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, rows > 0 ? "✅ Deleted Successfully!" : "⚠️ No record found!");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error deleting warden: " + ex.getMessage());
                }
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    // ---------------- MAINTENANCE PANEL ----------------
    private JPanel createMaintenancePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(pastelBlue);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBackground(mintGreen);
        form.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(lavender, 2), "Add / Manage Maintenance Request"));

        JTextField roomField = new JTextField();
        JTextField issueField = new JTextField();
        JTextField dateField = new JTextField();
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Pending", "Resolved"});
        JTextField wardenField = new JTextField();

        form.add(new JLabel("Room ID:")); form.add(roomField);
        form.add(new JLabel("Issue:")); form.add(issueField);
        form.add(new JLabel("Request Date (YYYY-MM-DD):")); form.add(dateField);
        form.add(new JLabel("Status:")); form.add(statusBox);
        form.add(new JLabel("Warden ID:")); form.add(wardenField);

        JButton addBtn = new JButton("Add Request");
        JButton viewBtn = new JButton("View All");
        JButton updateBtn = new JButton("Update Status");
        JButton deleteBtn = new JButton("Delete Request");

        styleButton(addBtn, cornflowerBlue);
        styleButton(viewBtn, lavender);
        styleButton(updateBtn, mintGreen.darker());
        styleButton(deleteBtn, new Color(255, 99, 99));

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(pastelBlue);
        buttonPanel.add(addBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Request ID", "Room ID", "Issue", "Date", "Status", "Warden ID"}, 0
        );
        JTable table = new JTable(model);
        table.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(table);

        addBtn.addActionListener(e -> {
            try {
                String query = "INSERT INTO maintenance (room_id, issue, request_date, status, warden_id) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, roomField.getText());
                ps.setString(2, issueField.getText());
                ps.setString(3, dateField.getText());
                ps.setString(4, statusBox.getSelectedItem().toString());
                ps.setString(5, wardenField.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "✅ Maintenance Request Added Successfully!");
                roomField.setText(""); issueField.setText(""); dateField.setText(""); wardenField.setText("");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error adding record: " + ex.getMessage());
            }
        });

        viewBtn.addActionListener(e -> {
            try {
                model.setRowCount(0);
                ResultSet rs = con.createStatement().executeQuery("SELECT * FROM maintenance");
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("request_id"),
                        rs.getInt("room_id"),
                        rs.getString("issue"),
                        rs.getDate("request_date"),
                        rs.getString("status"),
                        rs.getInt("warden_id")
                    });
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error loading maintenance data: " + ex.getMessage());
            }
        });

        updateBtn.addActionListener(e -> {
            String id = JOptionPane.showInputDialog("Enter Request ID to Update:");
            if (id != null && !id.isEmpty()) {
                String newStatus = JOptionPane.showInputDialog("Enter new Status (Pending/Resolved):");
                if (newStatus != null && !newStatus.isEmpty()) {
                    try {
                        PreparedStatement ps = con.prepareStatement("UPDATE maintenance SET status=? WHERE request_id=?");
                        ps.setString(1, newStatus);
                        ps.setString(2, id);
                        int rows = ps.executeUpdate();
                        JOptionPane.showMessageDialog(this, rows > 0 ? "✅ Updated Successfully!" : "⚠️ No record found!");
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "Error updating status: " + ex.getMessage());
                    }
                }
            }
        });

        deleteBtn.addActionListener(e -> {
            String id = JOptionPane.showInputDialog("Enter Request ID to Delete:");
            if (id != null && !id.isEmpty()) {
                try {
                    PreparedStatement ps = con.prepareStatement("DELETE FROM maintenance WHERE request_id=?");
                    ps.setString(1, id);
                    int rows = ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, rows > 0 ? "✅ Deleted Successfully!" : "⚠️ No record found!");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error deleting record: " + ex.getMessage());
                }
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = (String) table.getValueAt(row, 4);
                if ("Resolved".equalsIgnoreCase(status)) {
                    c.setBackground(new Color(200, 255, 200)); // light green
                } else {
                    c.setBackground(new Color(255, 200, 200)); // light red
                }
                return c;
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    // ---------------- STYLE HELPER ----------------
    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
    }

    // ---------------- MAIN METHOD ----------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HostelManagement().setVisible(true));
    }
}
