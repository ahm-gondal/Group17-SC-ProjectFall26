package presentation;

import domain.Application;
import domain.ApplicationController;
import domain.Scholarship;
import domain.UserAccount;
import javax.swing.*;

public class ApplyScholarshipFrame extends BaseFrame {
    private ScreenEventManager eventManager;
    private ApplicationController controller;
    private UserAccount student;
    private Scholarship scholarship;
    private JLabel scholarshipTitleLabel;
    private JLabel criteriaLabel;
    private JLabel closingDateLabel;
    private JTextField cgpaField;
    private JLabel familyIncomeLabel;
    private JTextField familyIncomeField;
    private JButton submitButton;
    private JButton clearButton;
    private JButton backButton;

    public ApplyScholarshipFrame(ScreenNavigator navigator, ScreenEventManager eventManager,
                                 ApplicationController controller, Scholarship scholarship) {
        super("Apply for Scholarship", 650, navigator.getScreenHeight(), navigator);
        this.eventManager = eventManager;
        this.controller = controller;
        this.scholarship = scholarship;
        this.student = navigator.getCurrentUser();

        JTextField nameField = new JTextField(student.getName(), 20);
        JTextField rollNoField = new JTextField(student.getUsername(), 20);
        JTextField programField = new JTextField(student.getProgram(), 20);
        nameField.setEditable(false);
        rollNoField.setEditable(false);
        programField.setEditable(false);
        scholarshipTitleLabel = new JLabel(scholarship.getTitle());
        criteriaLabel = new JLabel(scholarship.getCriteria());
        closingDateLabel = new JLabel(scholarship.getClosingDate().toString());
        cgpaField = new JTextField(20);
        familyIncomeField = new JTextField(20);
        submitButton = new JButton("Submit");
        clearButton = new JButton("Clear");
        backButton = new JButton("Back");

        addRow("Student Name:", nameField);
        addRow("Roll No:", rollNoField);
        addRow("Program:", programField);
        addRow("Scholarship:", scholarshipTitleLabel);
        addRow("Eligibility Criteria:", criteriaLabel);
        addRow("Closing Date:", closingDateLabel);
        addRow("CGPA:", cgpaField);
        familyIncomeLabel = addRow("Family Income (PKR per month):", familyIncomeField);
        addButtons(submitButton, clearButton, backButton);

        familyIncomeLabel.setVisible(scholarship.needsFamilyIncome());
        familyIncomeField.setVisible(scholarship.needsFamilyIncome());

        submitButton.addActionListener(e -> submitApplication());
        clearButton.addActionListener(e -> clearForm());
        backButton.addActionListener(e -> backToList());

        setVisible(true);
    }

    private void submitApplication() {
        String cgpaText = cgpaField.getText().trim();
        String incomeText = familyIncomeField.getText().trim();

        if (cgpaText.isEmpty()) {
            showMessage("Please enter your CGPA.");
            return;
        }

        double cgpa;
        try {
            cgpa = Double.parseDouble(cgpaText);
        } catch (NumberFormatException ex) {
            showMessage("CGPA must be a number, for example 3.45");
            return;
        }
        if (cgpa < 0 || cgpa > 4) {
            showMessage("CGPA must be between 0.00 and 4.00");
            return;
        }

        Integer familyIncome = null;
        if (scholarship.needsFamilyIncome()) {
            if (incomeText.isEmpty()) {
                showMessage("Please enter Family Income.");
                return;
            }
            try {
                familyIncome = Integer.parseInt(incomeText);
            } catch (NumberFormatException ex) {
                showMessage("Family Income must be a whole number, for example 45000");
                return;
            }
            if (familyIncome < 0) {
                showMessage("Family Income cannot be negative.");
                return;
            }
        }

        String problem = controller.checkApplication(student, scholarship, familyIncome);
        if (!problem.isEmpty()) {
            showMessage(problem);
            return;
        }

        showMessage(" ");
        int answer = JOptionPane.showConfirmDialog(this,
            "Submit application for " + scholarship.getTitle() + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        Application application = controller.submitApplication(student, scholarship, cgpa, familyIncome);
        eventManager.notifyObservers("New application " + application.getApplicationID());
        JOptionPane.showMessageDialog(this,
            "Application submitted successfully.\nApplication ID: " + application.getApplicationID()
            + "\nStatus: " + application.getStatus()
            + "\nYou can track it on the Application Status screen.");
        backToList();
    }

    private void backToList() {
        returnHome = false;
        dispose();
        navigator.openScholarshipListScreen();
    }

    private void clearForm() {
        cgpaField.setText("");
        familyIncomeField.setText("");
        showMessage(" ");
    }
}
