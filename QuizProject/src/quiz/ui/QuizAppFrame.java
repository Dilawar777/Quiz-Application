package quiz.ui;

import quiz.model.User;
import quiz.model.Admin;
import quiz.model.Student;
import quiz.service.QuizService;
import quiz.service.UserService;
import quiz.ui.panels.*;

import javax.swing.*;
import java.awt.*;

/**
 * Root JFrame – owns a CardLayout stack.
 * Every panel calls nav.show("SCREEN") to switch screens.
 */
public class QuizAppFrame extends JFrame {

    public static final String SCREEN_LOGIN          = "LOGIN";
    public static final String SCREEN_REGISTER       = "REGISTER";
    public static final String SCREEN_STUDENT_DASH   = "STUDENT_DASH";
    public static final String SCREEN_ADMIN_DASH     = "ADMIN_DASH";
    public static final String SCREEN_TAKE_QUIZ      = "TAKE_QUIZ";
    public static final String SCREEN_RESULT         = "RESULT";
    public static final String SCREEN_MY_RESULTS     = "MY_RESULTS";
    public static final String SCREEN_ADMIN_QUIZ_MGR = "ADMIN_QUIZ_MGR";
    public static final String SCREEN_ADD_QUESTION   = "ADD_QUESTION";
    public static final String SCREEN_ALL_RESULTS    = "ALL_RESULTS";
    public static final String SCREEN_LEADERBOARD    = "LEADERBOARD";
    public static final String SCREEN_USER_MGR       = "USER_MGR";

    public final UserService  userService;
    public final QuizService  quizService;

    private final CardLayout  cardLayout = new CardLayout();
    private final JPanel      cards      = new JPanel(cardLayout);

    private LoginPanel       loginPanel;
    private RegisterPanel    registerPanel;
    private StudentDashboard studentDash;
    private AdminDashboard   adminDash;
    private QuizTakingPanel  quizTaking;
    private ResultPanel      resultPanel;
    private MyResultsPanel   myResults;
    private AdminQuizMgr     adminQuizMgr;
    private AddQuestionPanel addQuestion;
    private AllResultsPanel  allResults;
    private LeaderboardPanel leaderboard;
    private UserMgrPanel     userMgr;

    private User currentUser;

    public QuizAppFrame() {
        super("Quiz Management Application");
        userService = new UserService();
        quizService = new QuizService();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 700);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);

        cards.setBackground(Theme.BG_DARK);
        add(cards);

        buildPanels();
        show(SCREEN_LOGIN);
        setVisible(true);
    }

    private void buildPanels() {
        loginPanel    = new LoginPanel(this);
        registerPanel = new RegisterPanel(this);
        studentDash   = new StudentDashboard(this);
        adminDash     = new AdminDashboard(this);
        quizTaking    = new QuizTakingPanel(this);
        resultPanel   = new ResultPanel(this);
        myResults     = new MyResultsPanel(this);
        adminQuizMgr  = new AdminQuizMgr(this);
        addQuestion   = new AddQuestionPanel(this);
        allResults    = new AllResultsPanel(this);
        leaderboard   = new LeaderboardPanel(this);
        userMgr       = new UserMgrPanel(this);

        cards.add(loginPanel,    SCREEN_LOGIN);
        cards.add(registerPanel, SCREEN_REGISTER);
        cards.add(studentDash,   SCREEN_STUDENT_DASH);
        cards.add(adminDash,     SCREEN_ADMIN_DASH);
        cards.add(quizTaking,    SCREEN_TAKE_QUIZ);
        cards.add(resultPanel,   SCREEN_RESULT);
        cards.add(myResults,     SCREEN_MY_RESULTS);
        cards.add(adminQuizMgr,  SCREEN_ADMIN_QUIZ_MGR);
        cards.add(addQuestion,   SCREEN_ADD_QUESTION);
        cards.add(allResults,    SCREEN_ALL_RESULTS);
        cards.add(leaderboard,   SCREEN_LEADERBOARD);
        cards.add(userMgr,       SCREEN_USER_MGR);
    }

    public void show(String screen) {
        switch (screen) {
            case SCREEN_STUDENT_DASH   -> studentDash.refresh();
            case SCREEN_ADMIN_DASH     -> adminDash.refresh();
            case SCREEN_MY_RESULTS     -> myResults.refresh();
            case SCREEN_ADMIN_QUIZ_MGR -> adminQuizMgr.refresh();
            case SCREEN_ALL_RESULTS    -> allResults.refresh();
            case SCREEN_LEADERBOARD    -> leaderboard.refresh();
            case SCREEN_USER_MGR       -> userMgr.refresh();
        }
        cardLayout.show(cards, screen);
    }

    public User    getCurrentUser()         { return currentUser; }
    public Student getCurrentStudent()      { return (Student) currentUser; }
    public Admin   getCurrentAdmin()        { return (Admin)   currentUser; }
    public void    setCurrentUser(User u)   { currentUser = u; }

    public QuizTakingPanel  getQuizTaking() { return quizTaking; }
    public ResultPanel      getResultPanel() { return resultPanel; }
    public AddQuestionPanel getAddQuestion() { return addQuestion; }

    public void logout() {
        currentUser = null;
        show(SCREEN_LOGIN);
    }
}
