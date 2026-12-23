package domain;

import java.time.LocalDate;
import java.util.List;
import technicalservices.DBFacade;

public class ApplicationController {
    private DBFacade db;

    public ApplicationController(DBFacade db) {
        this.db = db;
    }

    public List<String> getProgramNames() {
        return db.getProgramNames();
    }

    public List<Scholarship> getScholarships(String program) {
        if (program.equals(ScholarshipRules.ALL_PROGRAMS)) {
            return db.getAdvertisedScholarships(null);
        }
        return db.getAdvertisedScholarships(program);
    }

    public int awardsLeft(Scholarship s) {
        return s.getNumberOfAwards() - db.countApproved(s.getScholarshipID());
    }

    public String availability(Scholarship s) {
        if (!s.isWithinDeadline(LocalDate.now())) {
            return "Deadline passed";
        }
        if (awardsLeft(s) <= 0) {
            return "No awards left";
        }
        return "Open";
    }

    public String checkCanApply(UserAccount student, Scholarship s) {
        if (!s.getProgram().equals(student.getProgram())) {
            return "Your program is " + student.getProgram() + ". You can only apply for scholarships of your own program.";
        }
        if (!s.isWithinDeadline(LocalDate.now())) {
            return "Applications for this scholarship closed on " + s.getClosingDate() + ".";
        }
        if (awardsLeft(s) <= 0) {
            return "All awards for this scholarship are already given.";
        }
        if (db.hasApprovedScholarship(student.getUsername())) {
            return "You already have an approved scholarship.";
        }
        if (db.hasApplied(student.getUsername(), s.getScholarshipID())) {
            return "You have already applied for this scholarship. See Application Status.";
        }
        return "";
    }

    public String checkApplication(UserAccount student, Scholarship s, Integer familyIncome) {
        String problem = checkCanApply(student, s);
        if (!problem.isEmpty()) {
            return problem;
        }
        if (s.needsFamilyIncome() && familyIncome > s.getMaxFamilyIncome()) {
            return "Not eligible: Family Income must be " + s.getMaxFamilyIncome() + " PKR or below for this scholarship.";
        }
        return "";
    }

    public Application submitApplication(UserAccount student, Scholarship s, double cgpa, Integer familyIncome) {
        return db.addApplication(student, s, cgpa, familyIncome);
    }

    public List<Application> getApplicationsOf(UserAccount student) {
        return db.getApplicationsOf(student.getUsername());
    }
}
