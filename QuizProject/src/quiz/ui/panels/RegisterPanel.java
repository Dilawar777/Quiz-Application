package quiz.ui.panels;

import quiz.exception.*;
import quiz.ui.QuizAppFrame;
import quiz.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class RegisterPanel extends JPanel {

    private final QuizAppFrame app;
    private JTextField     usernameF, fullNameF, emailF, studentIdF, programmeF;
    private JPasswordField passF;
    private JSpinner       semesterS;
    private JLabel         errorLabel;

    public RegisterPanel(QuizAppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        buildUI();
    }

    private void buildUI() {
        setLayout(new GridBagLayout());

        JPanel card = Theme.card();
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        card.setPreferredSize(new Dimension(580, 580));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;


        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        card.add(Theme.label("Create Account", Theme.FONT_HEAD, Theme.TEXT_PRI), g);
        g.gridy = 1;
        card.add(Theme.label("Register as a student", Theme.FONT_SMALL, Theme.TEXT_SEC), g);

        g.gridwidth = 1; g.weightx = 0.5;

        addRow(card, g, 2, "Username", "Password");
        usernameF = Theme.field(""); passF = Theme.passField();
        addFields(card, g, 3, usernameF, passF);

        addRow(card, g, 4, "Full Name", "Email");
        fullNameF = Theme.field(""); emailF = Theme.field("");
        addFields(card, g, 5, fullNameF, emailF);

        addRow(card, g, 6, "Student ID", "Programme");
        studentIdF = Theme.field(""); programmeF = Theme.field("BS Computer Science");
        addFields(card, g, 7, studentIdF, programmeF);


        g.gridx = 0; g.gridy = 8; g.gridwidth = 1;
        card.add(Theme.label("Semester", Theme.FONT_SMALL, Theme.TEXT_SEC), g);

        g.gridy = 9;
        semesterS = new JSpinner(new SpinnerNumberModel(1, 1, 8, 1));
        semesterS.setFont(Theme.FONT_BODY);
        semesterS.setBackground(Theme.BG_INPUT);
        semesterS.setForeground(Theme.TEXT_PRI);
        semesterS.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        card.add(semesterS, g);

        g.gridx = 0; g.gridy = 10; g.gridwidth = 2;
        errorLabel = Theme.label("", Theme.FONT_SMALL, Theme.DANGER);
        card.add(errorLabel, g);

        g.gridy = 11;
        JButton reg = Theme.button("Create Account", Theme.ACCENT2);
        reg.addActionListener(e -> doRegister());
        card.add(reg, g);

        g.gridy = 12;
        JLabel back = new JLabel("<html><u>Already have an account? Sign in</u></html>");
        back.setFont(Theme.FONT_SMALL);
        back.setForeground(Theme.ACCENT);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { app.show(QuizAppFrame.SCREEN_LOGIN); }
        });
        card.add(back, g);

        add(card);
    }

    private void addRow(JPanel card, GridBagConstraints g, int row, String l1, String l2) {
        g.gridy = row; g.gridwidth = 1;
        g.gridx = 0; card.add(Theme.label(l1, Theme.FONT_SMALL, Theme.TEXT_SEC), g);
        g.gridx = 1; card.add(Theme.label(l2, Theme.FONT_SMALL, Theme.TEXT_SEC), g);
    }

    private void addFields(JPanel card, GridBagConstraints g, int row,
                           Component c1, Component c2) {
        g.gridy = row;
        g.gridx = 0; card.add(c1, g);
        g.gridx = 1; card.add(c2, g);
    }

    private void doRegister() {
        errorLabel.setText("");
        try {
            app.userService.registerStudent(
                usernameF.getText().trim(),
                new String(passF.getPassword()),
                fullNameF.getText().trim(),
                emailF.getText().trim(),
                studentIdF.getText().trim(),
                programmeF.getText().trim(),
                (int) semesterS.getValue()
            );
            JOptionPane.showMessageDialog(this,
                "Account created! You can now log in.", "Success",
                JOptionPane.INFORMATION_MESSAGE);
            app.show(QuizAppFrame.SCREEN_LOGIN);
        } catch (DuplicateUserException | InvalidInputException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }
}
