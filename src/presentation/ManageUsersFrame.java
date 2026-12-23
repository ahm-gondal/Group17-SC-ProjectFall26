package presentation;

import domain.User;
import domain.UserController;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ManageUsersFrame extends BaseFrame implements ScreenObserver {
    private ScreenEventManager eventManager;
    private UserController controller;
    private List<User> students = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable studentTable;
    private JTextField rollNoField;
    private JTextField nameField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> programComboBox;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JButton backButton;

    public ManageUsersFrame(ScreenNavigator navigator, ScreenEventManager eventManager, UserController controller) {
        super("Manage Users", navigator.getScreenWidth(), 640, navigator);
        this.eventManager = eventManager;
        this.controller = controller;

        String[] columns = {"Roll No", "Name", "Username", "Program"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.getColumnModel().getColumn(3).setPreferredWidth(200);
        JScrollPane tablePane = new JScrollPane(studentTable);
        tablePane.setPreferredSize(new Dimension(820, 170));

        rollNoField = new JTextField(25);
        nameField = new JTextField(25);
        usernameField = new JTextField(25);
        passwordField = new JPasswordField(25);
        programComboBox = new JComboBox<>();
        loadPrograms();
        addButton = new JButton("Add Student");
        editButton = new JButton("Edit");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("Clear");
        backButton = new JButton("Back");

        addWide(tablePane, true);
        addRow("Roll No:", rollNoField);
        addRow("Name:", nameField);
        addRow("Username:", usernameField);
        addRow("Password:", passwordField);
        addRow("Program:", programComboBox);
        addButtons(addButton, editButton, deleteButton, clearButton, backButton);

        studentTable.getSelectionModel().addListSelectionListener(e -> fillForm());
        addButton.addActionListener(e -> addStudent());
        editButton.addActionListener(e -> editStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        clearButton.addActionListener(e -> clearForm());
        backButton.addActionListener(e -> dispose());

        loadStudents();
        clearForm();
        setVisible(true);
    }

    private void loadPrograms() {
        Object selected = programComboBox.getSelectedItem();
        programComboBox.removeAllItems();
        for (String p : controller.getProgramNames()) {
            programComboBox.addItem(p);
        }
        if (selected != null) {
            programComboBox.setSelectedItem(selected);
        }
    }

    private void loadStudents() {
        students = controller.getStudents();
        tableModel.setRowCount(0);
        for (User u : students) {
            tableModel.addRow(new Object[] {u.getUserID(), u.getName(), u.getUsername(), u.getProgram()});
        }
    }

    private User selectedStudent() {
        int i = studentTable.getSelectedRow();
        return i < 0 ? null : students.get(i);
    }

    private void fillForm() {
        User u = selectedStudent();
        if (u == null) {
            return;
        }
        rollNoField.setText(u.getUserID());
        rollNoField.setEditable(false);
        nameField.setText(u.getName());
        usernameField.setText(u.getUsername());
        passwordField.setText("");
        programComboBox.setSelectedItem(u.getProgram());
        showMessage("Leave Password empty to keep the old password.");
    }

    private String checkInput(boolean passwordRequired) {
        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (!rollNoField.getText().trim().matches("\\d{11}")) {
            return "Roll No must be 11 digits, for example 04072313060";
        }
        if (name.isEmpty()) {
            return "Please enter the student name.";
        }
        if (!name.matches("[A-Za-z ]+") || name.length() > 50) {
            return "Name must contain letters only (50 characters or less).";
        }
        if (!username.matches("[A-Za-z0-9._]{3,20}")) {
            return "Username must be 3 to 20 characters: letters, numbers, dot or underscore.";
        }
        if (passwordRequired && password.isEmpty()) {
            return "Please enter a password.";
        }
        if (!password.isEmpty() && password.length() < 8) {
            return "Password must be at least 8 characters.";
        }
        if (programComboBox.getSelectedItem() == null) {
            return "Please add a program first in Manage Programs.";
        }
        return "";
    }

    private void addStudent() {
        if (selectedStudent() != null) {
            showMessage("A student is selected. Press Clear first to add a new student.");
            return;
        }
        String problem = checkInput(true);
        String rollNo = rollNoField.getText().trim();
        String username = usernameField.getText().trim();
        if (problem.isEmpty()) {
            problem = controller.checkNewStudent(rollNo, username);
        }
        if (!problem.isEmpty()) {
            showMessage(problem);
            return;
        }
        User u = controller.addStudent(rollNo, nameField.getText().trim(), username,
            new String(passwordField.getPassword()), (String) programComboBox.getSelectedItem());
        loadStudents();
        clearForm();
        showMessage("Student " + u.getName() + " (" + u.getUserID() + ") added. The student can now log in.");
    }

    private void editStudent() {
        User u = selectedStudent();
        if (u == null) {
            showMessage("Please select a student from the table first.");
            return;
        }
        String problem = checkInput(false);
        String username = usernameField.getText().trim();
        if (problem.isEmpty()) {
            problem = controller.checkEdit(u, username);
        }
        if (!problem.isEmpty()) {
            showMessage(problem);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
            "Save changes to " + u.getName() + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        controller.editStudent(u, nameField.getText().trim(), username,
            new String(passwordField.getPassword()), (String) programComboBox.getSelectedItem());
        loadStudents();
        clearForm();
        showMessage(u.getName() + " updated.");
    }

    private void deleteStudent() {
        User u = selectedStudent();
        if (u == null) {
            showMessage("Please select a student from the table first.");
            return;
        }
        String problem = controller.checkDelete(u);
        if (!problem.isEmpty()) {
            showMessage(problem);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
            "Delete student " + u.getName() + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        controller.deleteStudent(u);
        loadStudents();
        clearForm();
        showMessage(u.getName() + " deleted.");
    }

    private void clearForm() {
        studentTable.clearSelection();
        rollNoField.setEditable(true);
        rollNoField.setText("");
        nameField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        if (programComboBox.getItemCount() > 0) {
            programComboBox.setSelectedIndex(0);
        }
        showMessage(" ");
    }

    public void update(String event) {
        loadPrograms();
        loadStudents();
    }

    public void dispose() {
        eventManager.removeObserver(this);
        super.dispose();
    }
}
