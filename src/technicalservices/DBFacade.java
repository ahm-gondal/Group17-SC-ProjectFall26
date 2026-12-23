package technicalservices;

import domain.Application;
import domain.Program;
import domain.Scholarship;
import domain.User;
import domain.UserAccount;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DBFacade {
    private final String dbURL = "jdbc:mariadb://localhost:3306/scholarship_db";
    private final String dbUser = "root";
    private final String dbPassword = "";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbURL, dbUser, dbPassword);
    }

    private PreparedStatement prepare(Connection con, String sql, Object... values) throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        for (int i = 0; i < values.length; i++) {
            Object v = values[i];
            if (v == null) {
                ps.setNull(i + 1, Types.NULL);
            } else if (v instanceof LocalDate) {
                ps.setDate(i + 1, Date.valueOf((LocalDate) v));
            } else {
                ps.setObject(i + 1, v);
            }
        }
        return ps;
    }

    private int update(String sql, Object... values) {
        try (Connection con = getConnection(); PreparedStatement ps = prepare(con, sql, values)) {
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : 0;
        } catch (SQLException ex) {
            throw new DatabaseException(ex);
        }
    }

    private int count(String sql, Object... values) {
        try (Connection con = getConnection(); PreparedStatement ps = prepare(con, sql, values)) {
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        } catch (SQLException ex) {
            throw new DatabaseException(ex);
        }
    }

    public UserAccount findStudent(String studentID, String password) {
        String sql = "SELECT s.studentID, s.name, p.programName FROM STUDENT s "
                   + "JOIN PROGRAM p ON s.programID = p.programID "
                   + "WHERE s.studentID = ? AND s.password = SHA2(?, 256)";
        try (Connection con = getConnection(); PreparedStatement ps = prepare(con, sql, studentID, password)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new UserAccount(rs.getString("studentID"), "Student",
                                       rs.getString("name"), rs.getString("programName"));
            }
            return null;
        } catch (SQLException ex) {
            throw new DatabaseException(ex);
        }
    }

    public UserAccount findAdmin(String username, String password) {
        String sql = "SELECT username, name FROM ADMIN WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection con = getConnection(); PreparedStatement ps = prepare(con, sql, username, password)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new UserAccount(rs.getString("username"), "Admin", rs.getString("name"), "");
            }
            return null;
        } catch (SQLException ex) {
            throw new DatabaseException(ex);
        }
    }

    public List<Program> getPrograms() {
        List<Program> list = new ArrayList<>();
        try (Connection con = getConnection();
             PreparedStatement ps = prepare(con, "SELECT programID, programName FROM PROGRAM ORDER BY programID")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Program(rs.getInt("programID"), rs.getString("programName")));
            }
        } catch (SQLException ex) {
            throw new DatabaseException(ex);
        }
        return list;
    }

    public List<String> getProgramNames() {
        List<String> names = new ArrayList<>();
        for (Program p : getPrograms()) {
            names.add(p.getProgramName());
        }
        return names;
    }

    public Program addProgram(String programName) {
        int id = update("INSERT INTO PROGRAM (programName) VALUES (?)", programName);
        return new Program(id, programName);
    }

    public void renameProgram(int programID, String programName) {
        update("UPDATE PROGRAM SET programName = ? WHERE programID = ?", programName, programID);
    }

    public void deleteProgram(int programID) {
        update("DELETE FROM PROGRAM WHERE programID = ?", programID);
    }

    public boolean programNameExists(String programName, int ignoreID) {
        return count("SELECT COUNT(*) FROM PROGRAM WHERE LOWER(programName) = LOWER(?) AND programID <> ?",
                     programName, ignoreID) > 0;
    }

    public int countScholarshipsInProgram(int programID) {
        return count("SELECT COUNT(*) FROM SCHOLARSHIP WHERE programID = ?", programID);
    }

    public int countStudentsInProgram(int programID) {
        return count("SELECT COUNT(*) FROM STUDENT WHERE programID = ?", programID);
    }

    public List<User> getStudents() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT s.studentID, s.name, s.username, p.programName FROM STUDENT s "
                   + "JOIN PROGRAM p ON s.programID = p.programID ORDER BY s.studentID";
        try (Connection con = getConnection(); PreparedStatement ps = prepare(con, sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new User("Student", rs.getString("studentID"), rs.getString("name"),
                                  rs.getString("username"), null, rs.getString("programName")));
            }
        } catch (SQLException ex) {
            throw new DatabaseException(ex);
        }
        return list;
    }

    public User addStudent(String rollNo, String name, String username, String password, String program) {
        update("INSERT INTO STUDENT (studentID, name, username, password, programID) "
             + "VALUES (?, ?, ?, SHA2(?, 256), (SELECT programID FROM PROGRAM WHERE programName = ?))",
               rollNo, name, username, password, program);
        return new User("Student", rollNo, name, username, null, program);
    }

    public void updateStudent(String rollNo, String name, String username, String password, String program) {
        if (password == null) {
            update("UPDATE STUDENT SET name = ?, username = ?, "
                 + "programID = (SELECT programID FROM PROGRAM WHERE programName = ?) WHERE studentID = ?",
                   name, username, program, rollNo);
        } else {
            update("UPDATE STUDENT SET name = ?, username = ?, password = SHA2(?, 256), "
                 + "programID = (SELECT programID FROM PROGRAM WHERE programName = ?) WHERE studentID = ?",
                   name, username, password, program, rollNo);
        }
    }

    public void deleteStudent(String rollNo) {
        update("DELETE FROM STUDENT WHERE studentID = ?", rollNo);
    }

    public boolean studentExists(String rollNo) {
        return count("SELECT COUNT(*) FROM STUDENT WHERE studentID = ?", rollNo) > 0;
    }

    public boolean usernameExists(String username, String ignoreRollNo) {
        int students = count("SELECT COUNT(*) FROM STUDENT WHERE LOWER(username) = LOWER(?) AND studentID <> ?",
                             username, ignoreRollNo == null ? "" : ignoreRollNo);
        int admins = count("SELECT COUNT(*) FROM ADMIN WHERE LOWER(username) = LOWER(?)", username);
        return students + admins > 0;
    }

    private static final String SCHOLARSHIP_COLUMNS =
        "sc.scholarshipID, sc.scholarshipTitle, sc.category, sp.programName, sc.minCGPA, "
      + "sc.maxFamilyIncome, sc.numberOfAwards, sc.closingDate, sc.scholarshipStatus";

    private Scholarship readScholarship(ResultSet rs) throws SQLException {
        return new Scholarship(rs.getInt("scholarshipID"), rs.getString("scholarshipTitle"),
                               rs.getString("category"), rs.getString("programName"),
                               rs.getDouble("minCGPA"), rs.getInt("maxFamilyIncome"),
                               rs.getInt("numberOfAwards"), rs.getDate("closingDate").toLocalDate(),
                               rs.getString("scholarshipStatus"));
    }

    private List<Scholarship> queryScholarships(String where, Object... values) {
        List<Scholarship> list = new ArrayList<>();
        String sql = "SELECT " + SCHOLARSHIP_COLUMNS + " FROM SCHOLARSHIP sc "
                   + "JOIN PROGRAM sp ON sc.programID = sp.programID " + where + " ORDER BY sc.scholarshipID";
        try (Connection con = getConnection(); PreparedStatement ps = prepare(con, sql, values)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(readScholarship(rs));
            }
        } catch (SQLException ex) {
            throw new DatabaseException(ex);
        }
        return list;
    }

    public List<Scholarship> getAllScholarships() {
        return queryScholarships("");
    }

    public List<Scholarship> getAdvertisedScholarships(String program) {
        if (program == null) {
            return queryScholarships("WHERE sc.scholarshipStatus = 'Advertised'");
        }
        return queryScholarships("WHERE sc.scholarshipStatus = 'Advertised' AND sp.programName = ?", program);
    }

    public Scholarship addScholarship(String title, String category, String program, double minCgpa,
                                      int maxFamilyIncome, int numberOfAwards, LocalDate closingDate,
                                      String status, String adminUsername) {
        Scholarship s = new Scholarship(0, title, category, program, minCgpa, maxFamilyIncome,
                                        numberOfAwards, closingDate, status);
        int id = update("INSERT INTO SCHOLARSHIP (scholarshipTitle, category, eligibilityCriteria, minCGPA, "
                      + "maxFamilyIncome, numberOfAwards, closingDate, scholarshipStatus, programID, adminID) "
                      + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, (SELECT programID FROM PROGRAM WHERE programName = ?), "
                      + "(SELECT adminID FROM ADMIN WHERE username = ?))",
                        title, category, s.getCriteria(), minCgpa,
                        s.needsFamilyIncome() ? maxFamilyIncome : null, numberOfAwards, closingDate,
                        status, program, adminUsername);
        return new Scholarship(id, title, category, program, minCgpa, maxFamilyIncome,
                               numberOfAwards, closingDate, status);
    }

    public void updateScholarship(int scholarshipID, String title, String category, String program, double minCgpa,
                                  int maxFamilyIncome, int numberOfAwards, LocalDate closingDate, String status) {
        Scholarship s = new Scholarship(scholarshipID, title, category, program, minCgpa, maxFamilyIncome,
                                        numberOfAwards, closingDate, status);
        update("UPDATE SCHOLARSHIP SET scholarshipTitle = ?, category = ?, eligibilityCriteria = ?, minCGPA = ?, "
             + "maxFamilyIncome = ?, numberOfAwards = ?, closingDate = ?, scholarshipStatus = ?, "
             + "programID = (SELECT programID FROM PROGRAM WHERE programName = ?) WHERE scholarshipID = ?",
               title, category, s.getCriteria(), minCgpa, s.needsFamilyIncome() ? maxFamilyIncome : null,
               numberOfAwards, closingDate, status, program, scholarshipID);
    }

    public void setScholarshipStatus(int scholarshipID, String status) {
        update("UPDATE SCHOLARSHIP SET scholarshipStatus = ? WHERE scholarshipID = ?", status, scholarshipID);
    }

    public void deleteScholarship(int scholarshipID) {
        update("DELETE FROM SCHOLARSHIP WHERE scholarshipID = ?", scholarshipID);
    }

    public boolean scholarshipTitleExists(String title, String program, int ignoreID) {
        return count("SELECT COUNT(*) FROM SCHOLARSHIP sc JOIN PROGRAM sp ON sc.programID = sp.programID "
                   + "WHERE LOWER(sc.scholarshipTitle) = LOWER(?) AND sp.programName = ? AND sc.scholarshipID <> ?",
                     title, program, ignoreID) > 0;
    }

    private List<Application> queryApplications(String where, Object... values) {
        List<Application> list = new ArrayList<>();
        String sql = "SELECT a.applicationID, a.applicationDate, a.applicationStatus, a.CGPA, a.familyIncome, "
                   + "a.remarks, a.decisionDate, st.studentID, st.name AS studentName, stp.programName AS studentProgram, "
                   + SCHOLARSHIP_COLUMNS + " FROM APPLICATION a "
                   + "JOIN STUDENT st ON a.studentID = st.studentID "
                   + "JOIN PROGRAM stp ON st.programID = stp.programID "
                   + "JOIN SCHOLARSHIP sc ON a.scholarshipID = sc.scholarshipID "
                   + "JOIN PROGRAM sp ON sc.programID = sp.programID " + where + " ORDER BY a.applicationID";
        try (Connection con = getConnection(); PreparedStatement ps = prepare(con, sql, values)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int income = rs.getInt("familyIncome");
                Integer familyIncome = rs.wasNull() ? null : income;
                Date decided = rs.getDate("decisionDate");
                list.add(new Application(rs.getInt("applicationID"), rs.getString("studentName"),
                                         rs.getString("studentID"), rs.getString("studentProgram"),
                                         readScholarship(rs), rs.getDouble("CGPA"), familyIncome,
                                         rs.getDate("applicationDate").toLocalDate(),
                                         rs.getString("applicationStatus"), rs.getString("remarks"),
                                         decided == null ? null : decided.toLocalDate()));
            }
        } catch (SQLException ex) {
            throw new DatabaseException(ex);
        }
        return list;
    }

    public Application addApplication(UserAccount student, Scholarship s, double cgpa, Integer familyIncome) {
        int id = update("INSERT INTO APPLICATION (applicationDate, applicationStatus, CGPA, familyIncome, studentID, scholarshipID) "
                      + "VALUES (?, 'Pending', ?, ?, ?, ?)",
                        LocalDate.now(), cgpa, familyIncome, student.getUsername(), s.getScholarshipID());
        return new Application(id, student.getName(), student.getUsername(), student.getProgram(), s, cgpa, familyIncome);
    }

    public List<Application> getPendingApplications() {
        return queryApplications("WHERE a.applicationStatus = 'Pending'");
    }

    public List<Application> getApplicationsOf(String rollNo) {
        return queryApplications("WHERE a.studentID = ?", rollNo);
    }

    public void updateDecision(int applicationID, String status, String remarks, String adminUsername) {
        update("UPDATE APPLICATION SET applicationStatus = ?, remarks = ?, decisionDate = ?, "
             + "adminID = (SELECT adminID FROM ADMIN WHERE username = ?) WHERE applicationID = ?",
               status, remarks, LocalDate.now(), adminUsername, applicationID);
    }

    public boolean hasApplied(String rollNo, int scholarshipID) {
        return count("SELECT COUNT(*) FROM APPLICATION WHERE studentID = ? AND scholarshipID = ?", rollNo, scholarshipID) > 0;
    }

    public boolean hasApplicationsOf(String rollNo) {
        return count("SELECT COUNT(*) FROM APPLICATION WHERE studentID = ?", rollNo) > 0;
    }

    public boolean hasApprovedScholarship(String rollNo) {
        return count("SELECT COUNT(*) FROM APPLICATION WHERE studentID = ? AND applicationStatus = 'Approved'", rollNo) > 0;
    }

    public int countApplications(int scholarshipID) {
        return count("SELECT COUNT(*) FROM APPLICATION WHERE scholarshipID = ?", scholarshipID);
    }

    public int countApproved(int scholarshipID) {
        return count("SELECT COUNT(*) FROM APPLICATION WHERE scholarshipID = ? AND applicationStatus = 'Approved'", scholarshipID);
    }
}
