package domain;

import java.util.HashMap;
import java.util.Map;
import technicalservices.DBFacade;
import technicalservices.DatabaseException;

public class LoginController {
    private DBFacade db;
    private Map<String, Integer> failedAttempts = new HashMap<>();
    private UserAccount currentUser;

    public LoginController(DBFacade db) {
        this.db = db;
    }

    public String login(String role, String username, String password) {
        int attempts = failedAttempts.getOrDefault(username, 0);
        if (attempts >= 3) {
            return "This account is locked after 3 wrong attempts.";
        }

        UserAccount account;
        try {
            if (role.equals("Student")) {
                account = db.findStudent(username, password);
            } else {
                account = db.findAdmin(username, password);
            }
        } catch (DatabaseException ex) {
            return ex.getMessage();
        }

        if (account == null) {
            attempts++;
            failedAttempts.put(username, attempts);
            if (attempts >= 3) {
                return "Too many wrong attempts. This account is now locked.";
            }
            return "Wrong " + (role.equals("Student") ? "Roll No" : "username")
                + " or password. Attempts left: " + (3 - attempts);
        }

        failedAttempts.remove(username);
        currentUser = account;
        return "";
    }

    public void logout() {
        currentUser = null;
    }

    public UserAccount getCurrentUser() {
        return currentUser;
    }
}
