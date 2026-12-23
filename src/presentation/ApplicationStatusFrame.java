package presentation;

import domain.Application;
import domain.ApplicationController;
import domain.UserAccount;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ApplicationStatusFrame extends BaseFrame implements ScreenObserver {
    private ScreenEventManager eventManager;
    private ApplicationController controller;
    private List<Application> applications = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable applicationTable;
    private JLabel statusLabel;
    private JTextArea remarksArea;
    private JButton viewScholarshipsButton;
    private JButton backButton;

    public ApplicationStatusFrame(ScreenNavigator navigator, ScreenEventManager eventManager, ApplicationController controller) {
        super("Application Status", navigator.getScreenWidth(), navigator.getScreenHeight(), navigator);
        this.eventManager = eventManager;
        this.controller = controller;

        String[] columns = {"Application ID", "Scholarship", "Applied On", "Status", "Decision Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        applicationTable = new JTable(tableModel);
        applicationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        applicationTable.getColumnModel().getColumn(1).setPreferredWidth(230);
        JScrollPane tablePane = new JScrollPane(applicationTable);
        tablePane.setPreferredSize(new Dimension(820, 180));

        statusLabel = new JLabel(" ");
        remarksArea = new JTextArea(4, 50);
        remarksArea.setEditable(false);
        remarksArea.setLineWrap(true);
        remarksArea.setWrapStyleWord(true);

        viewScholarshipsButton = new JButton("View Scholarships");
        backButton = new JButton("Back");

        UserAccount user = navigator.getCurrentUser();
        addRow("Student:", new JLabel(user.getName() + " (" + user.getUsername() + ")"));
        addRow("Summary:", statusLabel);
        addWide(tablePane, true);
        addRow("Admin Remarks:", new JScrollPane(remarksArea));
        addButtons(viewScholarshipsButton, backButton);

        applicationTable.getSelectionModel().addListSelectionListener(e -> showRemarks());
        viewScholarshipsButton.addActionListener(e -> openViewScholarships());
        backButton.addActionListener(e -> dispose());

        loadApplications();
        setVisible(true);
    }

    private void loadApplications() {
        applications = controller.getApplicationsOf(navigator.getCurrentUser());
        tableModel.setRowCount(0);
        int pending = 0;
        int approved = 0;
        int rejected = 0;
        for (Application a : applications) {
            String decisionDate = a.getDecisionDate() == null ? "-" : a.getDecisionDate().toString();
            tableModel.addRow(new Object[] {a.getApplicationID(), a.getScholarship().getTitle(),
                a.getApplicationDate(), a.getStatus(), decisionDate});
            if (a.getStatus().equals("Pending")) {
                pending++;
            } else if (a.getStatus().equals("Approved")) {
                approved++;
            } else {
                rejected++;
            }
        }
        statusLabel.setText("Total: " + applications.size() + ", Pending: " + pending
            + ", Approved: " + approved + ", Rejected: " + rejected);
        if (applications.isEmpty()) {
            remarksArea.setText("");
            showMessage("You have not applied for any scholarship yet.");
        } else {
            applicationTable.setRowSelectionInterval(0, 0);
            showMessage(" ");
        }
    }

    private void showRemarks() {
        int i = applicationTable.getSelectedRow();
        if (i < 0) {
            remarksArea.setText("");
            return;
        }
        Application a = applications.get(i);
        if (a.getStatus().equals("Pending")) {
            remarksArea.setText("Your application is waiting for admin review.");
        } else {
            remarksArea.setText(a.getRemarks());
        }
        remarksArea.setCaretPosition(0);
    }

    private void openViewScholarships() {
        returnHome = false;
        dispose();
        navigator.openScholarshipListScreen();
    }

    public void update(String event) {
        loadApplications();
    }

    public void dispose() {
        eventManager.removeObserver(this);
        super.dispose();
    }
}
