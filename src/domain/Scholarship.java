package domain;

import java.time.LocalDate;

public class Scholarship {
    private int scholarshipID;
    private String title;
    private String category;
    private String program;
    private double minCgpa;
    private int maxFamilyIncome;
    private int numberOfAwards;
    private LocalDate closingDate;
    private String status;

    public Scholarship(int scholarshipID, String title, String category, String program, double minCgpa,
                       int maxFamilyIncome, int numberOfAwards, LocalDate closingDate, String status) {
        this.scholarshipID = scholarshipID;
        setDetails(title, category, program, minCgpa, maxFamilyIncome, numberOfAwards, closingDate, status);
    }

    public void setDetails(String title, String category, String program, double minCgpa,
                           int maxFamilyIncome, int numberOfAwards, LocalDate closingDate, String status) {
        this.title = title;
        this.category = category;
        this.program = program;
        this.minCgpa = minCgpa;
        this.maxFamilyIncome = category.equals("Need based") ? maxFamilyIncome : 0;
        this.numberOfAwards = numberOfAwards;
        this.closingDate = closingDate;
        this.status = status;
    }

    public int getScholarshipID() {
        return scholarshipID;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public double getMinCgpa() {
        return minCgpa;
    }

    public int getMaxFamilyIncome() {
        return maxFamilyIncome;
    }

    public int getNumberOfAwards() {
        return numberOfAwards;
    }

    public LocalDate getClosingDate() {
        return closingDate;
    }

    public String getStatus() {
        return status;
    }

    public boolean needsFamilyIncome() {
        return category.equals("Need based");
    }

    public String getCriteria() {
        String criteria = "CGPA " + minCgpa + " or above";
        if (needsFamilyIncome()) {
            criteria += ", Family income " + maxFamilyIncome + " PKR or below";
        }
        return criteria;
    }

    public String reasonNotEligible(double cgpa, Integer familyIncome) {
        if (cgpa < minCgpa) {
            return "CGPA " + cgpa + " is below " + minCgpa;
        }
        if (needsFamilyIncome() && (familyIncome == null || familyIncome > maxFamilyIncome)) {
            return "Family income " + familyIncome + " PKR is above " + maxFamilyIncome + " PKR";
        }
        return "";
    }

    public boolean meetsCriteria(double cgpa, Integer familyIncome) {
        return reasonNotEligible(cgpa, familyIncome).isEmpty();
    }

    public boolean isWithinDeadline(LocalDate date) {
        return !date.isAfter(closingDate);
    }

    public String toString() {
        return title;
    }
}
