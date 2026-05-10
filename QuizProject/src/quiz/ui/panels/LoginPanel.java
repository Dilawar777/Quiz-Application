package quiz.ui.panels;

import quiz.exception.UserNotFoundException;
import quiz.model.*;
import quiz.ui.QuizAppFrame;
import quiz.ui.Theme;
import quiz.util.FileManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginPanel extends JPanel {

    private final QuizAppFrame app;
    private JTextField     userField;
    private JPasswordField passField;
    private JLabel         errorLabel;

    public LoginPanel(QuizAppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(new Color(0x0F1923));
        left.setPreferredSize(new Dimension(380, 0));

        JPanel heroContent = new JPanel();
        heroContent.setOpaque(false);
        heroContent.setLayout(new BoxLayout(heroContent, BoxLayout.Y_AXIS));

        JLabel icon = new JLabel("📝", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));
        icon.setAlignmentX(CENTER_ALIGNMENT);

        JLabel appName = Theme.label("QuizMaster", Theme.FONT_TITLE, Theme.TEXT_PRI);
        appName.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub = Theme.label("OOP Semester Project", Theme.FONT_SMALL, Theme.TEXT_SEC);
        sub.setAlignmentX(CENTER_ALIGNMENT);

        heroContent.add(icon);
        heroContent.add(Box.createVerticalStrut(12));
        heroContent.add(appName);
        heroContent.add(Box.createVerticalStrut(6));
        heroContent.add(sub);
        left.add(heroContent);


        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(48, 48, 48, 48));
        card.setPreferredSize(new Dimension(380, 480));

        JLabel title = Theme.label("Welcome back", Theme.FONT_HEAD, Theme.TEXT_PRI);
        JLabel subtitle = Theme.label("Sign in to your account", Theme.FONT_SMALL, Theme.TEXT_SEC);

        userField = Theme.field("");
        passField = Theme.passField();
        userField.putClientProperty("JTextField.placeholderText", "Username");
        passField.putClientProperty("JTextField.placeholderText", "Password");

        JButton loginBtn = Theme.button("Sign In", Theme.ACCENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.addActionListener(e -> doLogin());

        errorLabel = Theme.label("", Theme.FONT_SMALL, Theme.DANGER);
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel registerLink = new JLabel("<html><u>Don't have an account? Register here</u></html>");
        registerLink.setFont(Theme.FONT_SMALL);
        registerLink.setForeground(Theme.ACCENT);
        registerLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerLink.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { app.show(QuizAppFrame.SCREEN_REGISTER); }
        });

        JLabel defaultHint = new JLabel(
            "<html><font color='#8B949E'>Demo — Admin: <b>admin/admin123</b> &nbsp; Student: <b>student1/pass123</b></font></html>");
        defaultHint.setFont(Theme.FONT_SMALL);

        // Enter key triggers login
        ActionListener loginAction = e -> doLogin();
        userField.addActionListener(loginAction);
        passField.addActionListener(loginAction);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(32));
        card.add(labelLeft("Username"));
        card.add(Box.createVerticalStrut(6));
        card.add(userField);
        card.add(Box.createVerticalStrut(16));
        card.add(labelLeft("Password"));
        card.add(Box.createVerticalStrut(6));
        card.add(passField);
        card.add(Box.createVerticalStrut(8));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(24));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(20));
        card.add(registerLink);
        card.add(Box.createVerticalStrut(16));
        card.add(defaultHint);

        setLayout(new BorderLayout());
        add(left, BorderLayout.WEST);

        JPanel rightWrapper = new JPanel(new GridBagLayout());
        rightWrapper.setBackground(Theme.BG_DARK);
        rightWrapper.add(card);
        add(rightWrapper, BorderLayout.CENTER);
    }

    private JLabel labelLeft(String text) {
        JLabel l = Theme.label(text, Theme.FONT_SMALL, Theme.TEXT_SEC);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private void doLogin() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());
        errorLabel.setText("");

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please fill in all fields.");
            return;
        }
        try {
            User user = app.userService.login(username, password);
            app.setCurrentUser(user);
            FileManager.log(username, "LOGIN SUCCESS");
            userField.setText("");
            passField.setText("");
            if (user instanceof Admin) app.show(QuizAppFrame.SCREEN_ADMIN_DASH);
            else                       app.show(QuizAppFrame.SCREEN_STUDENT_DASH);
        } catch (UserNotFoundException e) {
            errorLabel.setText("Invalid username or password.");
            FileManager.log(username, "LOGIN FAILED");
        }
    }
}
