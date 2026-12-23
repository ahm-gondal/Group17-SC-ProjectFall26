package presentation;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

public class BaseFrame extends JFrame {
    protected ScreenNavigator navigator;
    protected JPanel formPanel;
    protected GridBagConstraints gbc;
    protected JLabel messageLabel;
    private int row = 0;
    protected boolean returnHome = true;

    public BaseFrame(String title, int width, int height, ScreenNavigator navigator) {
        this.navigator = navigator;

        setTitle(title);
        setSize(width, height);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        formPanel = new JPanel(new GridBagLayout());
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        messageLabel = new JLabel(" ", SwingConstants.CENTER);
        messageLabel.setForeground(Color.RED);
        messageLabel.setPreferredSize(new Dimension(0, 40));

        add(formPanel, BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);

        createMenu();

        addWindowListener(new WindowAdapter() {
            public void windowClosed(WindowEvent e) {
                if (returnHome) {
                    navigator.showMainScreen();
                }
            }
        });
    }

    private void createMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem homeOption = new JMenuItem("Home");
        JMenuItem logoutOption = new JMenuItem("Logout");
        JMenuItem exitOption = new JMenuItem("Exit");
        fileMenu.add(homeOption);
        fileMenu.add(logoutOption);
        fileMenu.addSeparator();
        fileMenu.add(exitOption);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutOption = new JMenuItem("About");
        helpMenu.add(aboutOption);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        homeOption.addActionListener(e -> dispose());
        logoutOption.addActionListener(e -> {
            navigator.logout();
            dispose();
        });
        exitOption.addActionListener(e -> System.exit(0));
        aboutOption.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "University Scholarship Management System\nCS 322 Software Construction, Group 17"));
    }

    protected JLabel addRow(String label, JComponent field) {
        JLabel rowLabel = new JLabel(label);
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(rowLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(field, gbc);
        row++;
        return rowLabel;
    }

    protected void addWide(JComponent component, boolean grow) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        if (grow) {
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weightx = 1;
            gbc.weighty = 1;
        }
        formPanel.add(component, gbc);
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0;
        gbc.weighty = 0;
        row++;
    }

    protected void addButtons(JButton... buttons) {
        JPanel buttonPanel = new JPanel(new FlowLayout());
        for (JButton button : buttons) {
            buttonPanel.add(button);
        }
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);
        gbc.gridwidth = 1;
        row++;
    }

    protected void showMessage(String text) {
        messageLabel.setText(text);
    }
}
