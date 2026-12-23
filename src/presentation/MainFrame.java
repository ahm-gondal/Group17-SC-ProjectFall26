package presentation;

import domain.UserAccount;
import java.awt.*;
import javax.swing.*;

public class MainFrame extends JFrame {
    private ScreenNavigator navigator;
    private JLabel welcomeLabel;
    private JPanel buttonPanel;
    private JButton viewButton;
    private JButton statusButton;
    private JButton reviewButton;
    private JButton manageButton;
    private JButton usersButton;
    private JButton programsButton;
    private JButton logoutButton;
    private JMenu studentMenu;
    private JMenu adminMenu;

    public MainFrame(ScreenNavigator navigator) {
        this.navigator = navigator;

        setTitle("Scholarship Management System");
        setSize(820, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.setPreferredSize(new Dimension(0, 160));
        JLabel titleLabel = new JLabel("University Scholarship Management System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        welcomeLabel = new JLabel(" ", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        topPanel.add(titleLabel);
        topPanel.add(welcomeLabel);
        add(topPanel, BorderLayout.NORTH);

        viewButton = new JButton("View Scholarships");
        statusButton = new JButton("Application Status");
        reviewButton = new JButton("Review Application");
        manageButton = new JButton("Manage Scholarships");
        usersButton = new JButton("Manage Users");
        programsButton = new JButton("Manage Programs");
        logoutButton = new JButton("Logout");

        buttonPanel = new JPanel(new GridLayout(0, 3, 15, 15));
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerPanel.add(buttonPanel);
        add(centerPanel, BorderLayout.CENTER);

        createMenu();

        viewButton.addActionListener(e -> navigator.openScholarshipListScreen());
        statusButton.addActionListener(e -> navigator.openStatusScreen());
        reviewButton.addActionListener(e -> navigator.openReviewScreen());
        manageButton.addActionListener(e -> navigator.openManageScholarshipsScreen());
        usersButton.addActionListener(e -> navigator.openManageUsersScreen());
        programsButton.addActionListener(e -> navigator.openManageProgramsScreen());
        logoutButton.addActionListener(e -> navigator.logout());
    }

    private JMenuItem menuItem(JMenu menu, String text, Runnable action) {
        JMenuItem item = new JMenuItem(text);
        item.addActionListener(e -> action.run());
        menu.add(item);
        return item;
    }

    private void createMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        menuItem(fileMenu, "Logout", () -> navigator.logout());
        menuItem(fileMenu, "Exit", () -> System.exit(0));

        studentMenu = new JMenu("Student");
        menuItem(studentMenu, "View Scholarships", () -> navigator.openScholarshipListScreen());
        menuItem(studentMenu, "Application Status", () -> navigator.openStatusScreen());

        adminMenu = new JMenu("Admin");
        menuItem(adminMenu, "Review Application", () -> navigator.openReviewScreen());
        menuItem(adminMenu, "Manage Scholarships", () -> navigator.openManageScholarshipsScreen());
        menuItem(adminMenu, "Manage Users", () -> navigator.openManageUsersScreen());
        menuItem(adminMenu, "Manage Programs", () -> navigator.openManageProgramsScreen());

        JMenu helpMenu = new JMenu("Help");
        menuItem(helpMenu, "About", () -> JOptionPane.showMessageDialog(this,
            "University Scholarship Management System\nCS 322 Software Construction, Group 17"));

        menuBar.add(fileMenu);
        menuBar.add(studentMenu);
        menuBar.add(adminMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    public void setUser(UserAccount user) {
        boolean student = user.getRole().equals("Student");
        if (student) {
            welcomeLabel.setText("Welcome, " + user.getName() + " (Student, " + user.getProgram() + ")");
        } else {
            welcomeLabel.setText("Welcome, " + user.getName() + " (Admin)");
        }
        studentMenu.setVisible(student);
        adminMenu.setVisible(!student);
        buttonPanel.removeAll();
        if (student) {
            buttonPanel.add(viewButton);
            buttonPanel.add(statusButton);
        } else {
            buttonPanel.add(reviewButton);
            buttonPanel.add(manageButton);
            buttonPanel.add(usersButton);
            buttonPanel.add(programsButton);
        }
        buttonPanel.add(logoutButton);
        buttonPanel.revalidate();
        buttonPanel.repaint();
    }
}
