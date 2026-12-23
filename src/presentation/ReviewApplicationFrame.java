package presentation;

import domain.Application;
import domain.ReviewController;
import domain.Scholarship;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ReviewApplicationFrame extends BaseFrame {
    private ScreenEventManager eventManager;
    private ReviewController controller;
    private List<Application> pendingApplications = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable pendingTable;
    private JTextArea detailsArea;
    private JTextArea remarksArea;
    private JButton approveButton;
    private JButton rejectButton;
    private JButton backButton;

    public ReviewApplicationFrame(ScreenNavigator navigator, ScreenEventManager eventManager, ReviewController controller) {
        super("Review Application", 900, 700, navigator);
        this.eventManager = eventManager;
        this.controller = controller;

        String[] columns = {"Application ID", "Student", "Roll No", "Program", "Scholarship", "Applied On"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        pendingTable = new JTable(tableModel);
        pendingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pendingTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        JScrollPane tablePane = new JScrollPane(pendingTable);
        tablePane.setPreferredSize(new Dimension(820, 160));

        detailsArea = new JTextArea(6, 50);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setEditable(false);
        remarksArea = new JTextArea(3, 50);
        remarksArea.setLineWrap(true);
        remarksArea.setWrapStyleWord(true);
        approveButton = new JButton("Approve");
        rejectButton = new JButton("Reject");
        backButton = new JButton("Back");

        addWide(tablePane, true);
        addRow("Details:", new JScrollPane(detailsArea));
        addRow("Remarks:", new JScrollPane(remarksArea));
        addButtons(approveButton, rejectButton, backButton);

        pendingTable.getSelectionModel().addListSelectionListener(e -> showDetails());
        approveButton.addActionListener(e -> saveDecision("Approved"));
        rejectButton.addActionListener(e -> saveDecision("Rejected"));
        backButton.addActionListener(e -> dispose());

        loadPendingApplications();
        setVisible(true);
    }

    private void loadPendingApplications() {
        pendingApplications = controller.getPendingApplications();
        tableModel.setRowCount(0);
        for (Application a : pendingApplications) {
            tableModel.addRow(new Object[] {a.getApplicationID(), a.getStudentName(), a.getRollNo(), a.getProgram(),
                a.getScholarship().getTitle(), a.getApplicationDate()});
        }
        boolean any = !pendingApplications.isEmpty();
        approveButton.setEnabled(any);
        rejectButton.setEnabled(any);
        if (any) {
            pendingTable.setRowSelectionInterval(0, 0);
            showMessage(" ");
        } else {
            detailsArea.setText("");
            showMessage("No pending applications.");
        }
    }

    private Application selectedApplication() {
        int i = pendingTable.getSelectedRow();
        return i < 0 ? null : pendingApplications.get(i);
    }

    private void showDetails() {
        Application a = selectedApplication();
        if (a == null) {
            detailsArea.setText("");
            return;
        }
        Scholarship s = a.getScholarship();
        String income = a.getFamilyIncome() == null ? "Not required (merit based)" : a.getFamilyIncome() + " PKR";
        String reason = controller.reasonNotEligible(a);
        String eligibility = reason.isEmpty() ? "Meets criteria" : "Does NOT meet criteria (" + reason + ")";
        String deadline = controller.isOnTime(a)
            ? "Within deadline (closing " + s.getClosingDate() + ")"
            : "After deadline (closed " + s.getClosingDate() + ")";
        detailsArea.setText("CGPA: " + a.getCgpa() + ", Family Income: " + income
            + "\nApplied on: " + a.getApplicationDate() + ", Status: " + a.getStatus()
            + "\nCriteria: " + s.getCriteria()
            + "\nEligibility: " + eligibility
            + "\nDeadline: " + deadline
            + "\nAwards left: " + controller.awardsLeft(s) + " of " + s.getNumberOfAwards());
        detailsArea.setCaretPosition(0);
        showMessage(" ");
    }

    private void saveDecision(String decision) {
        Application a = selectedApplication();
        String remarks = remarksArea.getText().trim();

        if (a == null) {
            showMessage("Please select an application from the table first.");
            return;
        }
        if (remarks.isEmpty()) {
            showMessage("Please write remarks.");
            return;
        }
        if (remarks.length() > 200) {
            showMessage("Remarks must be 200 characters or less.");
            return;
        }

        String problem = controller.checkDecision(a, decision);
        if (!problem.isEmpty()) {
            showMessage(problem);
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this,
            "Mark application " + a.getApplicationID() + " of " + a.getStudentName() + " as " + decision + "?",
            "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        controller.saveDecision(a, decision, remarks, navigator.getCurrentUser());
        eventManager.notifyObservers("Application " + a.getApplicationID() + " " + decision);
        JOptionPane.showMessageDialog(this,
            "Application " + a.getApplicationID() + " of " + a.getStudentName() + " is " + decision + ".");
        remarksArea.setText("");
        loadPendingApplications();
    }
}
