import javax.swing.*;
import java.awt.*;

public class LoginPage extends JFrame {
    private final Color pastelBlue = new Color(230, 240, 255);
    private final Color cornflowerBlue = new Color(100, 149, 237);
    private final Color lavender = new Color(200, 162, 200);

    public LoginPage() {
        setTitle("Admin Login - Hostel Management System");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(pastelBlue);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel title = new JLabel("🏠 Admin Login");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(cornflowerBlue);

        JLabel userLabel = new JLabel("Username:");
        JLabel passLabel = new JLabel("Password:");

        JTextField userField = new JTextField(15);
        JPasswordField passField = new JPasswordField(15);

        JButton loginBtn = new JButton("Login");
        JButton resetBtn = new JButton("Reset");

        loginBtn.setBackground(cornflowerBlue);
        loginBtn.setForeground(Color.WHITE);

        resetBtn.setBackground(lavender);
        resetBtn.setForeground(Color.WHITE);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(userLabel, gbc);

        gbc.gridx = 1;
        panel.add(userField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(passLabel, gbc);

        gbc.gridx = 1;
        panel.add(passField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(loginBtn, gbc);

        gbc.gridx = 1;
        panel.add(resetBtn, gbc);
}
