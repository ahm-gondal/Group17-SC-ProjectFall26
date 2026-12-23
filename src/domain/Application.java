package domain;

import java.time.LocalDate;

public class Application {
    private int applicationID;
    private String studentName;
    private String rollNo;
    private String program;
    private Scholarship scholarship;
    private double cgpa;
    private Integer familyIncome;
    private LocalDate applicationDate;
    private String status;
    private String remarks;
    private LocalDate decisionDate;

    public Application(int applicationID, String studentName, String rollNo, String program,
                             Scholarship scholarship, double cgpa, Integer familyIncome) {
        this.applicationID = applicationID;
        this.studentName = studentName;
        this.rollNo = rollNo;
        this.program = program;
        this.scholarship = scholarship;
        this.cgpa = cgpa;
        this.familyIncome = familyIncome;
        this.applicationDate = LocalDate.now();
        this.status = "Pending";
    }

    public Application(int applicationID, String studentName, String rollNo, String program,
                       Scholarship scholarship, double cgpa, Integer familyIncome, LocalDate applicationDate,
                       String status, String remarks, LocalDate decisionDate) {
        this(applicationID, studentName, rollNo, program, scholarship, cgpa, familyIncome);
        this.applicationDate = applicationDate;
        this.status = status;
        this.remarks = remarks;
        this.decisionDate = decisionDate;
    }

    public int getApplicationID() {
        return applicationID;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getRollNo() {
        return rollNo;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public Scholarship getScholarship() {
        return scholarship;
    }

    public double getCgpa() {
        return cgpa;
    }

    public Integer getFamilyIncome() {
        return familyIncome;
    }

    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    public String getStatus() {
        return status;
    }

    public String getRemarks() {
        return remarks;
    }

    public LocalDate getDecisionDate() {
        return decisionDate;
    }

    public void setDecision(String status, String remarks) {
        this.status = status;
        this.remarks = remarks;
        this.decisionDate = LocalDate.now();
    }
}
