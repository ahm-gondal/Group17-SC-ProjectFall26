package domain;

public class Program {
    private int programID;
    private String programName;

    public Program(int programID, String programName) {
        this.programID = programID;
        this.programName = programName;
    }

    public int getProgramID() {
        return programID;
    }

    public String getProgramName() {
        return programName;
    }

    public void setProgramName(String programName) {
        this.programName = programName;
    }

    public String toString() {
        return programName;
    }
}
