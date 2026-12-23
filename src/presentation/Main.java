package presentation;

import domain.ApplicationController;
import domain.LoginController;
import domain.ProgramController;
import domain.ReviewController;
import domain.ScholarshipController;
import domain.UserController;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import technicalservices.DBFacade;
import technicalservices.DatabaseException;

public class Main {
    public static void main(String[] args) {
        DBFacade db = new DBFacade();

        LoginController loginController = new LoginController(db);
        ApplicationController applicationController = new ApplicationController(db);
        ReviewController reviewController = new ReviewController(db);
        ScholarshipController scholarshipController = new ScholarshipController(db);
        UserController userController = new UserController(db);
        ProgramController programController = new ProgramController(db);

        ScreenNavigator navigator = new ScreenNavigator(loginController, applicationController, reviewController,
                                                        scholarshipController, userController, programController);

        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            Throwable cause = error;
            while (cause != null && !(cause instanceof DatabaseException)) {
                cause = cause.getCause();
            }
            String message = cause != null ? cause.getMessage() : "Something went wrong: " + error.getMessage();
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, message, "Database Error",
                                                                           JOptionPane.ERROR_MESSAGE));
        });

        navigator.showLoginScreen();
    }
}
