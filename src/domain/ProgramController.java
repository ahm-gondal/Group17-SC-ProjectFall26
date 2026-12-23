package domain;

import java.util.List;
import technicalservices.DBFacade;

public class ProgramController {
    private DBFacade db;

    public ProgramController(DBFacade db) {
        this.db = db;
    }

    public List<Program> getAllPrograms() {
        return db.getPrograms();
    }

    public int countScholarships(Program p) {
        return db.countScholarshipsInProgram(p.getProgramID());
    }

    public int countStudents(Program p) {
        return db.countStudentsInProgram(p.getProgramID());
    }

    public String checkProgram(String programName, Program ignore) {
        if (db.programNameExists(programName, ignore == null ? 0 : ignore.getProgramID())) {
            return "A program named " + programName + " already exists.";
        }
        return "";
    }

    public String checkDelete(Program p) {
        int s = countScholarships(p);
        int st = countStudents(p);
        if (s > 0 || st > 0) {
            return "Cannot delete: " + s + " scholarship(s) and " + st + " student(s) belong to this program.";
        }
        return "";
    }

    public Program addProgram(String programName) {
        return db.addProgram(programName);
    }

    public void renameProgram(Program p, String programName) {
        db.renameProgram(p.getProgramID(), programName);
        p.setProgramName(programName);
    }

    public void deleteProgram(Program p) {
        db.deleteProgram(p.getProgramID());
    }
}
