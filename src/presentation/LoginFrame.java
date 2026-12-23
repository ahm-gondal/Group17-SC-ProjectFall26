package presentation;

import domain.LoginController;
import java.awt.*;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private ScreenNavigator navigator;
    private LoginController controller;
    private JComboBox<String> roleComboBox;
    private JLabel usernameLabel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JCheckBox showPasswordBox;
    private JButton loginButton;
    private JButton clearButton;
    private JLabel messageLabel;

    public LoginFrame(ScreenNavigator navigator, LoginController controller) {
        this.navigator = navigator;
        this.controller = controller;

        setTitle("Login - Scholarship Management System");
        setSize(550, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("Scholarship Management System Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setPreferredSize(new Dimension(0, 70));
        add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        roleComboBox = new JComboBox<>(new String[] {"Student", "Admin"});
        usernameLabel = new JLabel("Roll No:");
        usernameField = new JTextField(18);
        passwordField = new JPasswordField(18);
        showPasswordBox = new JCheckBox("Show password");
        loginButton = new JButton("Login");
        clearButton = new JButton("Clear");

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Login as:"), gbc);
        gbc.gridx = 1;
        formPanel.add(roleComboBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(usernameLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        formPanel.add(showPasswordBox, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(loginButton);
        buttonPanel.add(clearButton);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);

        messageLabel = new JLabel(" ", SwingConstants.CENTER);
        messageLabel.setForeground(Color.RED);
        messageLabel.setPreferredSize(new Dimension(0, 40));

        add(formPanel, BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);

        createMenu();

        roleComboBox.addActionListener(e -> selectRole());
        showPasswordBox.addActionListener(e -> passwordField.setEchoChar(showPasswordBox.isSelected() ? (char) 0 : '•'));
        loginButton.addActionListener(e -> login());
        clearButton.addActionListener(e -> clearForm());
        getRootPane().setDefaultButton(loginButton);
    }

    private void createMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem exitOption = new JMenuItem("Exit");
        fileMenu.add(exitOption);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutOption = new JMenuItem("About");
        helpMenu.add(aboutOption);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        exitOption.addActionListener(e -> System.exit(0));
        aboutOption.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Students log in with Roll No, admins log in with username."));
    }

    private void selectRole() {
        String role = (String) roleComboBox.getSelectedItem();
        usernameLabel.setText(role.equals("Student") ? "Roll No:" : "Username:");
        clearForm();
    }

    private void login() {
        String role = (String) roleComboBox.getSelectedItem();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty()) {
            messageLabel.setText(role.equals("Student") ? "Please enter your Roll No." : "Please enter your username.");
            return;
        }
        if (role.equals("Student") && !username.matches("\\d{11}")) {
            messageLabel.setText("Roll No must be 11 digits, for example 04072313050");
            return;
        }
        if (password.isEmpty()) {
            messageLabel.setText("Please enter your password.");
            return;
        }
        if (password.length() < 8) {
            messageLabel.setText("Password must be at least 8 characters.");
            return;
        }

        String problem = controller.login(role, username, password);
        if (!problem.isEmpty()) {
            messageLabel.setText(problem);
            return;
        }

        clearForm();
        navigator.loginSuccessful();
    }

    private void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        messageLabel.setText(" ");
    }
}
