package domain;

import java.util.List;
import technicalservices.DBFacade;

public class UserController {
    private DBFacade db;

    public UserController(DBFacade db) {
        this.db = db;
    }

    public List<User> getStudents() {
        return db.getStudents();
    }

    public List<String> getProgramNames() {
        return db.getProgramNames();
    }

    public String checkNewStudent(String rollNo, String username) {
        if (db.studentExists(rollNo)) {
            return "A student with Roll No " + rollNo + " already exists.";
        }
        if (db.usernameExists(username, null)) {
            return "Username already taken.";
        }
        return "";
    }

    public String checkEdit(User u, String username) {
        if (db.usernameExists(username, u.getUserID())) {
            return "Username already taken.";
        }
        return "";
    }

    public String checkDelete(User u) {
        if (db.hasApplicationsOf(u.getUserID())) {
            return "Cannot delete: this student has applications in the system.";
        }
        return "";
    }

    public User addStudent(String rollNo, String name, String username, String password, String program) {
        return db.addStudent(rollNo, name, username, password, program);
    }

    public void editStudent(User u, String name, String username, String password, String program) {
        db.updateStudent(u.getUserID(), name, username, password.isEmpty() ? null : password, program);
        u.setDetails(name, username, u.getPassword(), program);
    }

    public void deleteStudent(User u) {
        db.deleteStudent(u.getUserID());
    }
}
