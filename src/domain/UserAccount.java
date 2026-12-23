package domain;

public class UserAccount {
    private String username;
    private String role;
    private String name;
    private String program;

    public UserAccount(String username, String role, String name, String program) {
        this.username = username;
        this.role = role;
        this.name = name;
        this.program = program;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public String getName() {
        return name;
    }

    public String getProgram() {
        return program;
    }
}
