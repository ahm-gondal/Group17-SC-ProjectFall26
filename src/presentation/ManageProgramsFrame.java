package presentation;

import domain.Program;
import domain.ProgramController;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ManageProgramsFrame extends BaseFrame {
    private ScreenEventManager eventManager;
    private ProgramController controller;
    private List<Program> programs = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable programTable;
    private JTextField programNameField;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JButton backButton;

    public ManageProgramsFrame(ScreenNavigator navigator, ScreenEventManager eventManager, ProgramController controller) {
        super("Manage Programs", 750, 520, navigator);
        this.eventManager = eventManager;
        this.controller = controller;

        String[] columns = {"Program ID", "Program Name", "Scholarships", "Students"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        programTable = new JTable(tableModel);
        programTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        programTable.getColumnModel().getColumn(1).setPreferredWidth(250);
        JScrollPane tablePane = new JScrollPane(programTable);
        tablePane.setPreferredSize(new Dimension(670, 170));

        programNameField = new JTextField(25);
        addButton = new JButton("Add");
        editButton = new JButton("Edit");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("Clear");
        backButton = new JButton("Back");

        addWide(tablePane, true);
        addRow("Program Name:", programNameField);
        addButtons(addButton, editButton, deleteButton, clearButton, backButton);

        programTable.getSelectionModel().addListSelectionListener(e -> fillForm());
        addButton.addActionListener(e -> addProgram());
        editButton.addActionListener(e -> renameProgram());
        deleteButton.addActionListener(e -> deleteProgram());
        clearButton.addActionListener(e -> clearForm());
        backButton.addActionListener(e -> dispose());

        loadPrograms();
        setVisible(true);
    }

    private void loadPrograms() {
        programs = controller.getAllPrograms();
        tableModel.setRowCount(0);
        for (Program p : programs) {
            tableModel.addRow(new Object[] {p.getProgramID(), p.getProgramName(),
                controller.countScholarships(p), controller.countStudents(p)});
        }
    }

    private Program selectedProgram() {
        int i = programTable.getSelectedRow();
        return i < 0 ? null : programs.get(i);
    }

    private void fillForm() {
        Program p = selectedProgram();
        if (p != null) {
            programNameField.setText(p.getProgramName());
            showMessage(" ");
        }
    }

    private String checkName() {
        String name = programNameField.getText().trim();
        if (name.isEmpty()) {
            return "Please enter the program name.";
        }
        if (!name.matches("[A-Za-z ()-]+") || name.length() > 30) {
            return "Program name can have letters, spaces, brackets and hyphens only (30 characters or less).";
        }
        return "";
    }

    private void addProgram() {
        String name = programNameField.getText().trim();
        String problem = checkName();
        if (problem.isEmpty()) {
            problem = controller.checkProgram(name, null);
        }
        if (!problem.isEmpty()) {
            showMessage(problem);
            return;
        }
        Program p = controller.addProgram(name);
        loadPrograms();
        clearForm();
        eventManager.notifyObservers("Programs changed");
        showMessage("Program " + p.getProgramID() + " (" + p.getProgramName() + ") added.");
    }

    private void renameProgram() {
        Program p = selectedProgram();
        if (p == null) {
            showMessage("Please select a program from the table first.");
            return;
        }
        String name = programNameField.getText().trim();
        String problem = checkName();
        if (problem.isEmpty() && name.equals(p.getProgramName())) {
            problem = "The new name is the same as the old name.";
        }
        if (problem.isEmpty()) {
            problem = controller.checkProgram(name, p);
        }
        if (!problem.isEmpty()) {
            showMessage(problem);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
            "Rename " + p.getProgramName() + " to " + name + "?\nIts scholarships and students will show the new name.",
            "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        controller.renameProgram(p, name);
        loadPrograms();
        clearForm();
        eventManager.notifyObservers("Programs changed");
        showMessage("Program " + p.getProgramID() + " renamed to " + name + ".");
    }

    private void deleteProgram() {
        Program p = selectedProgram();
        if (p == null) {
            showMessage("Please select a program from the table first.");
            return;
        }
        String problem = controller.checkDelete(p);
        if (!problem.isEmpty()) {
            showMessage(problem);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
            "Delete program " + p.getProgramName() + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        controller.deleteProgram(p);
        loadPrograms();
        clearForm();
        eventManager.notifyObservers("Programs changed");
        showMessage("Program " + p.getProgramName() + " deleted.");
    }

    private void clearForm() {
        programTable.clearSelection();
        programNameField.setText("");
        showMessage(" ");
    }
}
