package domain;

import java.util.List;
import technicalservices.DBFacade;

public class ReviewController {
    private DBFacade db;

    public ReviewController(DBFacade db) {
        this.db = db;
    }

    public List<Application> getPendingApplications() {
        return db.getPendingApplications();
    }

    public int awardsLeft(Scholarship s) {
        return s.getNumberOfAwards() - db.countApproved(s.getScholarshipID());
    }

    public boolean isOnTime(Application a) {
        return a.getScholarship().isWithinDeadline(a.getApplicationDate());
    }

    public String reasonNotEligible(Application a) {
        return a.getScholarship().reasonNotEligible(a.getCgpa(), a.getFamilyIncome());
    }

    public String checkDecision(Application a, String decision) {
        boolean eligible = reasonNotEligible(a).isEmpty();
        boolean onTime = isOnTime(a);
        boolean awardsLeft = awardsLeft(a.getScholarship()) > 0;
        boolean alreadyApproved = db.hasApprovedScholarship(a.getRollNo());

        if (decision.equals("Approved")) {
            if (!onTime) {
                return "Cannot approve: application was submitted after the closing date.";
            }
            if (!eligible) {
                return "Cannot approve: " + reasonNotEligible(a) + ".";
            }
            if (alreadyApproved) {
                return "Cannot approve: this student already has an approved scholarship.";
            }
            if (!awardsLeft) {
                return "Cannot approve: all awards for this scholarship are already given.";
            }
        } else if (eligible && onTime && awardsLeft && !alreadyApproved) {
            return "Cannot reject: CGPA and income meet the criteria and the application is within the deadline.";
        }
        return "";
    }

    public void saveDecision(Application a, String decision, String remarks, UserAccount admin) {
        db.updateDecision(a.getApplicationID(), decision, remarks, admin.getUsername());
        a.setDecision(decision, remarks);
    }
}
