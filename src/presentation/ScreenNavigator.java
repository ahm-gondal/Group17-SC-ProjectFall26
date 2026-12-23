package presentation;

import domain.ApplicationController;
import domain.LoginController;
import domain.ProgramController;
import domain.ReviewController;
import domain.Scholarship;
import domain.ScholarshipController;
import domain.UserAccount;
import domain.UserController;

public class ScreenNavigator {
    private LoginFrame loginFrame;
    private ScholarshipListFrame scholarshipListFrame;
    private ApplyScholarshipFrame applyScholarshipFrame;
    private ApplicationStatusFrame applicationStatusFrame;
    private ManageUsersFrame manageUsersFrame;
    private ManageProgramsFrame manageProgramsFrame;
    private ManageScholarshipsFrame manageScholarshipsFrame;
    private ReviewApplicationFrame reviewApplicationFrame;
    private ScreenEventManager eventManager;
    private String loggedInUsername;
    private String loggedInRole;
    private final int screenWidth = 900;
    private final int screenHeight = 600;
    private MainFrame mainFrame;
    private LoginController loginController;
    private ApplicationController applicationController;
    private ReviewController reviewController;
    private ScholarshipController scholarshipController;
    private UserController userController;
    private ProgramController programController;

    public ScreenNavigator(LoginController loginController, ApplicationController applicationController,
                           ReviewController reviewController, ScholarshipController scholarshipController,
                           UserController userController, ProgramController programController) {
        this.eventManager = new ScreenEventManager();
        this.loginController = loginController;
        this.applicationController = applicationController;
        this.reviewController = reviewController;
        this.scholarshipController = scholarshipController;
        this.userController = userController;
        this.programController = programController;
    }

    public int getScreenWidth() {
        return screenWidth;
    }

    public int getScreenHeight() {
        return screenHeight;
    }

    public void showLoginScreen() {
        if (loginFrame == null) {
            loginFrame = new LoginFrame(this, loginController);
        }
        loginFrame.setVisible(true);
    }

    public void loginSuccessful() {
        UserAccount user = loginController.getCurrentUser();
        loggedInUsername = user.getUsername();
        loggedInRole = user.getRole();
        loginFrame.setVisible(false);
        showMainScreen();
    }

    public void logout() {
        loginController.logout();
        loggedInUsername = null;
        loggedInRole = null;
        if (mainFrame != null) {
            mainFrame.setVisible(false);
        }
        showLoginScreen();
    }

    public UserAccount getCurrentUser() {
        return loginController.getCurrentUser();
    }

    public void showMainScreen() {
        if (loggedInUsername == null) {
            showLoginScreen();
            return;
        }
        if (mainFrame == null) {
            mainFrame = new MainFrame(this);
        }
        mainFrame.setUser(getCurrentUser());
        mainFrame.setVisible(true);
    }

    public void openScholarshipListScreen() {
        mainFrame.setVisible(false);
        scholarshipListFrame = new ScholarshipListFrame(this, eventManager, applicationController);
        eventManager.addObserver(scholarshipListFrame);
    }

    public void openApplyScreen(Scholarship selected) {
        mainFrame.setVisible(false);
        applyScholarshipFrame = new ApplyScholarshipFrame(this, eventManager, applicationController, selected);
    }

    public void openStatusScreen() {
        mainFrame.setVisible(false);
        applicationStatusFrame = new ApplicationStatusFrame(this, eventManager, applicationController);
        eventManager.addObserver(applicationStatusFrame);
    }

    public void openReviewScreen() {
        mainFrame.setVisible(false);
        reviewApplicationFrame = new ReviewApplicationFrame(this, eventManager, reviewController);
    }

    public void openManageScholarshipsScreen() {
        mainFrame.setVisible(false);
        manageScholarshipsFrame = new ManageScholarshipsFrame(this, eventManager, scholarshipController);
        eventManager.addObserver(manageScholarshipsFrame);
    }

    public void openManageUsersScreen() {
        mainFrame.setVisible(false);
        manageUsersFrame = new ManageUsersFrame(this, eventManager, userController);
        eventManager.addObserver(manageUsersFrame);
    }

    public void openManageProgramsScreen() {
        mainFrame.setVisible(false);
        manageProgramsFrame = new ManageProgramsFrame(this, eventManager, programController);
    }
}
