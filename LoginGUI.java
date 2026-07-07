import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.Map;

public class LoginGUI extends JFrame {
    private final Map<String, User> accounts = new HashMap<>();
    private JTextField loginUserField;
    private JPasswordField loginPassField;
    private JLabel messageLabel;

    public LoginGUI() {
        initLookAndFeel();
        setTitle("PUC Library Management System");
        setSize(480, 420);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        accounts.put("admin", new User("admin", "1234", "Administrator"));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
        setVisible(true);
    }

    private void initLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(34, 49, 63));
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("PUC Library Portal");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel subtitle = new JLabel("Login securely to manage library operations.");
        subtitle.setForeground(new Color(189, 195, 199));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        return header;
    }

    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(createLoginPanel(), BorderLayout.CENTER);

        messageLabel = new JLabel(" ", SwingConstants.CENTER);
        messageLabel.setForeground(new Color(192, 57, 43));
        messageLabel.setBorder(BorderFactory.createEmptyBorder(10, 6, 4, 6));
        panel.add(messageLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(createSectionLabel("Username"), gbc);
        loginUserField = new JTextField(22);
        styleField(loginUserField);
        gbc.gridx = 1;
        panel.add(loginUserField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(createSectionLabel("Password"), gbc);
        loginPassField = new JPasswordField(22);
        styleField(loginPassField);
        gbc.gridx = 1;
        panel.add(loginPassField, gbc);

        loginUserField.addActionListener(e -> loginPassField.requestFocusInWindow());
        loginPassField.addActionListener(e -> authenticate());

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 1.0;

        JButton loginBtn = new JButton("Login ➜");
        styleActionButton(loginBtn);
        loginBtn.setBackground(new Color(226, 239, 255));
        loginBtn.setForeground(new Color(20, 32, 61));
        loginBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(135, 177, 229), 2),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        loginBtn.addActionListener(e -> authenticate());
        loginBtn.setVisible(true);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(loginBtn);
        panel.add(buttonPanel, gbc);

        gbc.gridy = 3;
        JLabel tip = new JLabel("Press Enter to submit credentials quickly.");
        tip.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        tip.setForeground(new Color(127, 140, 141));
        panel.add(tip, gbc);

        return panel;
    }

    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(Color.BLACK);
        return label;
    }

    private void styleField(JComponent field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(Color.BLACK);
        field.setBackground(Color.WHITE);
        if (field instanceof JTextField || field instanceof JPasswordField) {
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(189, 195, 199)),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)));
            ((JTextField) field).setCaretColor(Color.BLACK);
        }
    }

    private void styleActionButton(JButton button) {
        button.setBackground(new Color(41, 128, 185));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(28, 98, 145), 2),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void authenticate() {
        messageLabel.setText(" ");
        String user = loginUserField.getText().trim();
        String pass = new String(loginPassField.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            messageLabel.setText("Please provide both username and password.");
            return;
        }
        User account = accounts.get(user);
        if (account != null && account.getPassword().equals(pass)) {
            new DashboardGUI();
            dispose();
            return;
        }
        messageLabel.setText("Invalid credentials. Please try again.");
    }

}
