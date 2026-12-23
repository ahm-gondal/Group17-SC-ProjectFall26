package domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import technicalservices.DBFacade;

public class ScholarshipController {
    private DBFacade db;

    public ScholarshipController(DBFacade db) {
        this.db = db;
    }

    public List<String> getProgramNames() {
        return db.getProgramNames();
    }

    public List<Scholarship> getAllScholarships() {
        return db.getAllScholarships();
    }

    private List<String> programsOf(String program) {
        if (program.equals(ScholarshipRules.ALL_PROGRAMS)) {
            return db.getProgramNames();
        }
        List<String> one = new ArrayList<>();
        one.add(program);
        return one;
    }

    public String checkScholarship(String title, String program, LocalDate closingDate, String status, Scholarship ignore) {
        if (closingDate.isBefore(LocalDate.now()) && !status.equals("Closed")) {
            return "Closing Date cannot be in the past.";
        }
        int ignoreID = ignore == null ? 0 : ignore.getScholarshipID();
        for (String p : programsOf(program)) {
            if (db.scholarshipTitleExists(title, p, ignoreID)) {
                return "This scholarship already exists for " + p + ".";
            }
        }
        return "";
    }

    public String checkUpdate(Scholarship s, String category, String program, int numberOfAwards) {
        if (program.equals(ScholarshipRules.ALL_PROGRAMS)) {
            return "All Programs is only for adding. Choose one program when updating.";
        }
        if (db.countApplications(s.getScholarshipID()) > 0 && (!program.equals(s.getProgram()) || !category.equals(s.getCategory()))) {
            return "Cannot change program or category: students have already applied.";
        }
        int approved = db.countApproved(s.getScholarshipID());
        if (numberOfAwards < approved) {
            return "Number of Awards cannot be less than already approved (" + approved + ").";
        }
        return "";
    }

    public String checkDelete(Scholarship s) {
        if (db.countApplications(s.getScholarshipID()) > 0) {
            return "Cannot delete: students have already applied. Set Status to Closed instead.";
        }
        return "";
    }

    public List<Scholarship> addScholarship(String title, String category, String program, double minCgpa,
                                            int maxFamilyIncome, int numberOfAwards, LocalDate closingDate,
                                            String status, UserAccount admin) {
        List<Scholarship> added = new ArrayList<>();
        for (String p : programsOf(program)) {
            added.add(db.addScholarship(title, category, p, minCgpa, maxFamilyIncome, numberOfAwards,
                                        closingDate, status, admin.getUsername()));
        }
        return added;
    }

    public void updateScholarship(Scholarship s, String title, String category, String program, double minCgpa,
                                  int maxFamilyIncome, int numberOfAwards, LocalDate closingDate, String status) {
        db.updateScholarship(s.getScholarshipID(), title, category, program, minCgpa, maxFamilyIncome,
                             numberOfAwards, closingDate, status);
        s.setDetails(title, category, program, minCgpa, maxFamilyIncome, numberOfAwards, closingDate, status);
    }

    public void deleteScholarship(Scholarship s) {
        db.deleteScholarship(s.getScholarshipID());
    }

    public int countApplications(Scholarship s) {
        return db.countApplications(s.getScholarshipID());
    }

    public String checkAdvertise(Scholarship s) {
        if (s.getStatus().equals("Advertised")) {
            return "This scholarship is already advertised.";
        }
        if (s.getClosingDate().isBefore(LocalDate.now())) {
            return "Cannot advertise: the closing date " + s.getClosingDate() + " has passed. Change the closing date first.";
        }
        return "";
    }

    public String checkClose(Scholarship s) {
        if (s.getStatus().equals("Closed")) {
            return "This scholarship is already closed.";
        }
        return "";
    }

    public void setStatus(Scholarship s, String status) {
        db.setScholarshipStatus(s.getScholarshipID(), status);
        s.setDetails(s.getTitle(), s.getCategory(), s.getProgram(), s.getMinCgpa(), s.getMaxFamilyIncome(),
                     s.getNumberOfAwards(), s.getClosingDate(), status);
    }

    public String visibility(String status, String program) {
        if (status.equals("Advertised")) {
            return "Students of " + (program.equals(ScholarshipRules.ALL_PROGRAMS) ? "all programs" : program) + " can see it now.";
        }
        return "Students will not see it until Status is Advertised.";
    }
}
