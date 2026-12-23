package domain;

public class User {
    private String role;
    private String userID;
    private String name;
    private String username;
    private String password;
    private String program;

    public User(String role, String userID, String name, String username, String password, String program) {
        this.role = role;
        this.userID = userID;
        setDetails(name, username, password, program);
    }

    public void setDetails(String name, String username, String password, String program) {
        this.name = name;
        this.username = username;
        this.password = password;
        this.program = role.equals("Student") ? program : "";
    }

    public String getRole() {
        return role;
    }

    public String getUserID() {
        return userID;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }
}
