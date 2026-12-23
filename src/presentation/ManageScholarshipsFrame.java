package presentation;

import domain.Scholarship;
import domain.ScholarshipController;
import domain.ScholarshipRules;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class ManageScholarshipsFrame extends BaseFrame implements ScreenObserver {
    private ScreenEventManager eventManager;
    private ScholarshipController controller;
    private List<Scholarship> scholarships = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable scholarshipTable;
    private JTextField titleField;
    private JComboBox<String> categoryComboBox;
    private JComboBox<String> programComboBox;
    private JTextField minCgpaField;
    private JLabel maxIncomeLabel;
    private JTextField maxIncomeField;
    private JTextArea criteriaArea;
    private JTextField numberOfAwardsField;
    private JTextField closingDateField;
    private JButton saveButton;
    private JButton advertiseButton;
    private JButton closeButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JButton backButton;
    private String title;
    private String category;
    private String program;
    private double minCgpa;
    private int maxIncome;
    private int awards;
    private LocalDate closingDate;

    public ManageScholarshipsFrame(ScreenNavigator navigator, ScreenEventManager eventManager, ScholarshipController controller) {
        super("Manage Scholarships", 950, 720, navigator);
        this.eventManager = eventManager;
        this.controller = controller;

        String[] columns = {"ID", "Title", "Category", "Program", "Min CGPA", "Max Income", "Awards", "Closing Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        scholarshipTable = new JTable(tableModel);
        scholarshipTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scholarshipTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        scholarshipTable.getColumnModel().getColumn(3).setPreferredWidth(140);
        JScrollPane tablePane = new JScrollPane(scholarshipTable);
        tablePane.setPreferredSize(new Dimension(880, 150));

        titleField = new JTextField(25);
        categoryComboBox = new JComboBox<>(ScholarshipRules.CATEGORIES);
        programComboBox = new JComboBox<>();
        loadPrograms();
        minCgpaField = new JTextField(25);
        maxIncomeField = new JTextField(25);
        criteriaArea = new JTextArea(2, 25);
        criteriaArea.setEditable(false);
        criteriaArea.setLineWrap(true);
        criteriaArea.setWrapStyleWord(true);
        numberOfAwardsField = new JTextField(25);
        closingDateField = new JTextField(25);
        saveButton = new JButton("Save");
        advertiseButton = new JButton("Advertise");
        closeButton = new JButton("Close");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("Clear");
        backButton = new JButton("Back");

        addWide(tablePane, true);
        addRow("Scholarship Title:", titleField);
        addRow("Category:", categoryComboBox);
        addRow("Program:", programComboBox);
        addRow("Minimum CGPA:", minCgpaField);
        maxIncomeLabel = addRow("Max Family Income (PKR):", maxIncomeField);
        addRow("Eligibility Criteria:", new JScrollPane(criteriaArea));
        addRow("Number of Awards:", numberOfAwardsField);
        addRow("Closing Date (yyyy-mm-dd):", closingDateField);
        addButtons(saveButton, advertiseButton, closeButton, deleteButton, clearButton, backButton);

        DocumentListener criteriaListener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                showCriteria();
            }

            public void removeUpdate(DocumentEvent e) {
                showCriteria();
            }

            public void changedUpdate(DocumentEvent e) {
                showCriteria();
            }
        };
        minCgpaField.getDocument().addDocumentListener(criteriaListener);
        maxIncomeField.getDocument().addDocumentListener(criteriaListener);

        scholarshipTable.getSelectionModel().addListSelectionListener(e -> fillForm());
        categoryComboBox.addActionListener(e -> selectCategory());
        saveButton.addActionListener(e -> saveScholarship());
        advertiseButton.addActionListener(e -> changeStatus("Advertised"));
        closeButton.addActionListener(e -> changeStatus("Closed"));
        deleteButton.addActionListener(e -> deleteScholarship());
        clearButton.addActionListener(e -> clearForm());
        backButton.addActionListener(e -> dispose());

        loadScholarships();
        clearForm();
        setVisible(true);
    }

    private void loadPrograms() {
        Object selected = programComboBox.getSelectedItem();
        programComboBox.removeAllItems();
        for (String p : controller.getProgramNames()) {
            programComboBox.addItem(p);
        }
        programComboBox.addItem(ScholarshipRules.ALL_PROGRAMS);
        if (selected != null) {
            programComboBox.setSelectedItem(selected);
        }
    }

    private void loadScholarships() {
        scholarships = controller.getAllScholarships();
        tableModel.setRowCount(0);
        for (Scholarship s : scholarships) {
            String income = s.needsFamilyIncome() ? String.valueOf(s.getMaxFamilyIncome()) : "-";
            tableModel.addRow(new Object[] {s.getScholarshipID(), s.getTitle(), s.getCategory(), s.getProgram(),
                s.getMinCgpa(), income, s.getNumberOfAwards(), s.getClosingDate(), s.getStatus()});
        }
    }

    private Scholarship selectedScholarship() {
        int i = scholarshipTable.getSelectedRow();
        return i < 0 ? null : scholarships.get(i);
    }

    private void selectCategory() {
        boolean needBased = "Need based".equals(categoryComboBox.getSelectedItem());
        maxIncomeLabel.setVisible(needBased);
        maxIncomeField.setVisible(needBased);
        if (!needBased) {
            maxIncomeField.setText("");
        }
        showCriteria();
        formPanel.revalidate();
        formPanel.repaint();
    }

    private void showCriteria() {
        String cgpa = minCgpaField.getText().trim();
        String text = cgpa.isEmpty() ? "" : "CGPA " + cgpa + " or above";
        if ("Need based".equals(categoryComboBox.getSelectedItem()) && !maxIncomeField.getText().trim().isEmpty()) {
            text += (text.isEmpty() ? "" : ", ") + "Family income " + maxIncomeField.getText().trim() + " PKR or below";
        }
        criteriaArea.setText(text);
    }

    private void fillForm() {
        Scholarship s = selectedScholarship();
        if (s == null) {
            return;
        }
        titleField.setText(s.getTitle());
        categoryComboBox.setSelectedItem(s.getCategory());
        programComboBox.setSelectedItem(s.getProgram());
        minCgpaField.setText(String.valueOf(s.getMinCgpa()));
        maxIncomeField.setText(s.needsFamilyIncome() ? String.valueOf(s.getMaxFamilyIncome()) : "");
        numberOfAwardsField.setText(String.valueOf(s.getNumberOfAwards()));
        closingDateField.setText(s.getClosingDate().toString());
        selectCategory();
        showMessage("Status: " + s.getStatus() + ". " + controller.visibility(s.getStatus(), s.getProgram()));
    }

    private boolean readForm() {
        title = titleField.getText().trim();
        category = (String) categoryComboBox.getSelectedItem();
        program = (String) programComboBox.getSelectedItem();
        String cgpaText = minCgpaField.getText().trim();
        String incomeText = maxIncomeField.getText().trim();
        String awardsText = numberOfAwardsField.getText().trim();
        String dateText = closingDateField.getText().trim();

        if (title.isEmpty()) {
            showMessage("Please enter scholarship title.");
            return false;
        }
        if (!title.matches("[A-Za-z0-9 ()-]+") || !title.matches(".*[A-Za-z].*") || title.length() > 60) {
            showMessage("Title can have letters, numbers, spaces, brackets and hyphens only (60 characters or less).");
            return false;
        }
        try {
            minCgpa = Double.parseDouble(cgpaText);
        } catch (NumberFormatException ex) {
            showMessage("Minimum CGPA must be a number, for example 3.0");
            return false;
        }
        if (minCgpa < 0 || minCgpa > 4) {
            showMessage("Minimum CGPA must be between 0.00 and 4.00");
            return false;
        }
        maxIncome = 0;
        if (category.equals("Need based")) {
            try {
                maxIncome = Integer.parseInt(incomeText);
            } catch (NumberFormatException ex) {
                showMessage("Max Family Income must be a whole number, for example 50000");
                return false;
            }
            if (maxIncome <= 0) {
                showMessage("Max Family Income must be more than 0.");
                return false;
            }
        }
        try {
            awards = Integer.parseInt(awardsText);
        } catch (NumberFormatException ex) {
            showMessage("Number of Awards must be a whole number.");
            return false;
        }
        if (awards < 1 || awards > 999) {
            showMessage("Number of Awards must be between 1 and 999.");
            return false;
        }
        try {
            closingDate = LocalDate.parse(dateText);
        } catch (DateTimeParseException ex) {
            showMessage("Closing Date must be in yyyy-mm-dd format, for example 2027-03-31");
            return false;
        }
        return true;
    }

    private void saveScholarship() {
        if (!readForm()) {
            return;
        }
        Scholarship s = selectedScholarship();
        if (s == null) {
            addScholarship();
        } else {
            updateScholarship(s);
        }
    }

    private void addScholarship() {
        String status = "Not Advertised";
        String problem = controller.checkScholarship(title, program, closingDate, status, null);
        if (!problem.isEmpty()) {
            showMessage(problem);
            return;
        }
        List<Scholarship> added = controller.addScholarship(title, category, program, minCgpa, maxIncome, awards, closingDate, status,
                                                                navigator.getCurrentUser());
        String ids = "";
        for (int i = 0; i < added.size(); i++) {
            if (i > 0) {
                ids += i == added.size() - 1 ? " and " : ", ";
            }
            ids += added.get(i).getScholarshipID();
        }
        loadScholarships();
        clearForm();
        eventManager.notifyObservers("Scholarships changed");
        showMessage("Scholarship " + ids + " saved. Select it and press Advertise to show it to students.");
    }

    private void updateScholarship(Scholarship s) {
        String problem = controller.checkUpdate(s, category, program, awards);
        if (problem.isEmpty()) {
            problem = controller.checkScholarship(title, program, closingDate, s.getStatus(), s);
        }
        if (!problem.isEmpty()) {
            showMessage(problem);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
            "Save changes to scholarship " + s.getScholarshipID() + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        controller.updateScholarship(s, title, category, program, minCgpa, maxIncome, awards, closingDate, s.getStatus());
        loadScholarships();
        clearForm();
        eventManager.notifyObservers("Scholarships changed");
        showMessage("Scholarship " + s.getScholarshipID() + " updated.");
    }

    private void changeStatus(String status) {
        Scholarship s = selectedScholarship();
        if (s == null) {
            showMessage("Please select a scholarship from the table first.");
            return;
        }
        String problem = status.equals("Advertised") ? controller.checkAdvertise(s) : controller.checkClose(s);
        if (!problem.isEmpty()) {
            showMessage(problem);
            return;
        }
        String question = status.equals("Advertised")
            ? "Advertise " + s.getTitle() + " to students of " + s.getProgram() + "?"
            : "Close " + s.getTitle() + "? Students will no longer see it or apply for it.";
        int answer = JOptionPane.showConfirmDialog(this, question, "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        controller.setStatus(s, status);
        loadScholarships();
        clearForm();
        eventManager.notifyObservers("Scholarships changed");
        showMessage(s.getTitle() + " (" + s.getScholarshipID() + ") is now " + status + ". "
            + controller.visibility(status, s.getProgram()));
    }

    private void deleteScholarship() {
        Scholarship s = selectedScholarship();
        if (s == null) {
            showMessage("Please select a scholarship from the table first.");
            return;
        }
        String problem = controller.checkDelete(s);
        if (!problem.isEmpty()) {
            showMessage(problem);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
            "Delete scholarship " + s.getScholarshipID() + " (" + s.getTitle() + ")?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        controller.deleteScholarship(s);
        loadScholarships();
        clearForm();
        eventManager.notifyObservers("Scholarships changed");
        showMessage("Scholarship " + s.getScholarshipID() + " deleted.");
    }

    private void clearForm() {
        scholarshipTable.clearSelection();
        titleField.setText("");
        categoryComboBox.setSelectedIndex(0);
        programComboBox.setSelectedIndex(0);
        minCgpaField.setText("");
        maxIncomeField.setText("");
        numberOfAwardsField.setText("");
        closingDateField.setText("");
        selectCategory();
        showMessage(" ");
    }

    public void update(String event) {
        loadPrograms();
    }

    public void dispose() {
        eventManager.removeObserver(this);
        super.dispose();
    }
}
