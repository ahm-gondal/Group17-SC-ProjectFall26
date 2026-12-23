package presentation;

import domain.ApplicationController;
import domain.Scholarship;
import domain.ScholarshipRules;
import domain.UserAccount;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ScholarshipListFrame extends BaseFrame implements ScreenObserver {
    private ScreenEventManager eventManager;
    private ApplicationController controller;
    private List<Scholarship> scholarships = new ArrayList<>();
    private JComboBox<String> programComboBox;
    private DefaultTableModel tableModel;
    private JTable scholarshipTable;
    private JButton viewDetailsButton;
    private JButton applyButton;
    private JButton backButton;

    public ScholarshipListFrame(ScreenNavigator navigator, ScreenEventManager eventManager, ApplicationController controller) {
        super("Scholarship List", navigator.getScreenWidth(), navigator.getScreenHeight(), navigator);
        this.eventManager = eventManager;
        this.controller = controller;

        UserAccount user = navigator.getCurrentUser();
        programComboBox = new JComboBox<>();
        for (String p : controller.getProgramNames()) {
            programComboBox.addItem(p);
        }
        programComboBox.addItem(ScholarshipRules.ALL_PROGRAMS);
        programComboBox.setSelectedItem(user.getProgram());

        String[] columns = {"ID", "Scholarship", "Category", "Program", "Closing Date", "Awards Left", "Availability"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        scholarshipTable = new JTable(tableModel);
        scholarshipTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scholarshipTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        scholarshipTable.getColumnModel().getColumn(3).setPreferredWidth(140);
        JScrollPane tablePane = new JScrollPane(scholarshipTable);
        tablePane.setPreferredSize(new Dimension(820, 250));

        viewDetailsButton = new JButton("View Details");
        applyButton = new JButton("Apply");
        backButton = new JButton("Back");

        addRow("Your Program:", new JLabel(user.getProgram()));
        addRow("Show Scholarships of:", programComboBox);
        addWide(tablePane, true);
        addButtons(viewDetailsButton, applyButton, backButton);

        programComboBox.addActionListener(e -> loadScholarships());
        viewDetailsButton.addActionListener(e -> viewDetails());
        applyButton.addActionListener(e -> applySelected());
        backButton.addActionListener(e -> dispose());

        loadScholarships();
        setVisible(true);
    }

    private void loadScholarships() {
        String program = (String) programComboBox.getSelectedItem();
        scholarships = controller.getScholarships(program);
        tableModel.setRowCount(0);
        for (Scholarship s : scholarships) {
            tableModel.addRow(new Object[] {s.getScholarshipID(), s.getTitle(), s.getCategory(), s.getProgram(),
                s.getClosingDate(), controller.awardsLeft(s), controller.availability(s)});
        }
        if (scholarships.isEmpty()) {
            showMessage("No scholarships are advertised for " + program + " yet.");
        } else {
            scholarshipTable.setRowSelectionInterval(0, 0);
            showMessage(" ");
        }
    }

    private Scholarship selectedScholarship() {
        int i = scholarshipTable.getSelectedRow();
        return i < 0 ? null : scholarships.get(i);
    }

    private void viewDetails() {
        Scholarship s = selectedScholarship();
        if (s == null) {
            showMessage("Please select a scholarship first.");
            return;
        }
        String reason = controller.checkCanApply(navigator.getCurrentUser(), s);
        String canApply = reason.isEmpty() ? "Yes" : "No, " + reason;
        JOptionPane.showMessageDialog(this,
            "Title: " + s.getTitle()
            + "\nCategory: " + s.getCategory()
            + "\nProgram: " + s.getProgram()
            + "\nEligibility Criteria: " + s.getCriteria()
            + "\nNumber of Awards: " + s.getNumberOfAwards() + ", Awards Left: " + controller.awardsLeft(s)
            + "\nClosing Date: " + s.getClosingDate() + " (" + controller.availability(s) + ")"
            + "\n\nYou can apply: " + canApply,
            "Scholarship Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void applySelected() {
        Scholarship s = selectedScholarship();
        if (s == null) {
            showMessage("Please select a scholarship first.");
            return;
        }
        String reason = controller.checkCanApply(navigator.getCurrentUser(), s);
        if (!reason.isEmpty()) {
            showMessage(reason);
            return;
        }
        returnHome = false;
        dispose();
        navigator.openApplyScreen(s);
    }

    public void update(String event) {
        loadScholarships();
    }

    public void dispose() {
        eventManager.removeObserver(this);
        super.dispose();
    }
}
