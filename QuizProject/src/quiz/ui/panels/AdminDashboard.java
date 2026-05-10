package quiz.ui.panels;

import quiz.model.QuizResult;
import quiz.ui.QuizAppFrame;
import quiz.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JPanel {

    private final QuizAppFrame app;

    public AdminDashboard(QuizAppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());
    }

    public void refresh() {
        removeAll();


        JButton quizMgr = Theme.button("📋 Quizzes", new Color(0x2D3748));
        quizMgr.addActionListener(e -> app.show(QuizAppFrame.SCREEN_ADMIN_QUIZ_MGR));
        JButton results = Theme.button("📊 All Results", new Color(0x2D3748));
        results.addActionListener(e -> app.show(QuizAppFrame.SCREEN_ALL_RESULTS));
        JButton users = Theme.button("👥 Users", new Color(0x2D3748));
        users.addActionListener(e -> app.show(QuizAppFrame.SCREEN_USER_MGR));
        add(new NavBar(app, "Admin Dashboard", quizMgr, results, users), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(Theme.BG_DARK);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        int totalQuizzes   = app.quizService.getAllQuizzes().size();
        int activeQuizzes  = app.quizService.getActiveQuizzes().size();
        List<QuizResult> allRes = app.quizService.getAllResults();
        int totalStudents  = app.userService.getAllStudents().size();
        double avgScore    = allRes.stream().mapToDouble(QuizResult::getPercentage).average().orElse(0);
        long passed        = allRes.stream().filter(QuizResult::isPassed).count();

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        statsRow.add(statCard("📋","Total Quizzes",   String.valueOf(totalQuizzes),  Theme.ACCENT));
        statsRow.add(statCard("✅","Active Quizzes",  String.valueOf(activeQuizzes), Theme.ACCENT2));
        statsRow.add(statCard("👥","Students",         String.valueOf(totalStudents), Theme.WARNING));
        statsRow.add(statCard("📈","Avg Score",
            String.format("%.1f%%", avgScore), Theme.DANGER));

        content.add(statsRow);
        content.add(Box.createVerticalStrut(32));

        JLabel actionHeader = Theme.label("Quick Actions", Theme.FONT_HEAD, Theme.TEXT_PRI);
        actionHeader.setAlignmentX(LEFT_ALIGNMENT);
        content.add(actionHeader);
        content.add(Box.createVerticalStrut(16));

        JPanel actions = new JPanel(new GridLayout(2, 3, 16, 16));
        actions.setOpaque(false);
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        actions.add(actionCard("➕", "Create Quiz",
            "Add a new quiz for students", Theme.ACCENT,
            e -> showCreateQuizDialog()));
        actions.add(actionCard("❓", "Add Question",
            "Add questions to a quiz", Theme.ACCENT2,
            e -> app.show(QuizAppFrame.SCREEN_ADD_QUESTION)));
        actions.add(actionCard("📊", "View Results",
            "See all student attempts", Theme.WARNING,
            e -> app.show(QuizAppFrame.SCREEN_ALL_RESULTS)));
        actions.add(actionCard("📋", "Manage Quizzes",
            "Edit or delete quizzes", new Color(0x8957E5),
            e -> app.show(QuizAppFrame.SCREEN_ADMIN_QUIZ_MGR)));
        actions.add(actionCard("👥", "Manage Users",
            "View and remove users", Theme.DANGER,
            e -> app.show(QuizAppFrame.SCREEN_USER_MGR)));
        actions.add(actionCard("🏆", "Leaderboard",
            "See top performers", new Color(0x2D3748),
            e -> app.show(QuizAppFrame.SCREEN_LEADERBOARD)));

        content.add(actions);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG_DARK);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        revalidate(); repaint();
    }

    private JPanel statCard(String icon, String label, String value, Color accent) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        JLabel ic  = new JLabel(icon); ic.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        JLabel lbl = Theme.label(label, Theme.FONT_SMALL, Theme.TEXT_SEC);
        JLabel val = Theme.label(value, Theme.FONT_TITLE, accent);
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
        top.add(ic, BorderLayout.WEST);
        JPanel bot = new JPanel(new GridLayout(2,1,2,2)); bot.setOpaque(false);
        bot.add(lbl); bot.add(val);
        card.add(top, BorderLayout.NORTH); card.add(bot, BorderLayout.CENTER);
        return card;
    }

    private JPanel actionCard(String icon, String title, String desc, Color accent,
                              java.awt.event.ActionListener action) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel ic  = new JLabel(icon + "  " + title);
        ic.setFont(new Font("Segoe UI Emoji", Font.BOLD, 15));
        ic.setForeground(Theme.TEXT_PRI);
        JLabel d = Theme.label(desc, Theme.FONT_SMALL, Theme.TEXT_SEC);
        JButton btn = Theme.button("Open →", accent);
        btn.addActionListener(action);

        card.add(ic, BorderLayout.NORTH);
        card.add(d, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);
        return card;
    }

    private void showCreateQuizDialog() {
        JTextField titleF   = Theme.field("");
        JTextField subjectF = Theme.field("");
        JSpinner   timeS    = new JSpinner(new SpinnerNumberModel(0, 0, 180, 5));

        JPanel form = new JPanel(new GridLayout(6, 1, 6, 6));
        form.setBackground(Theme.BG_CARD);
        form.add(Theme.label("Quiz Title:", Theme.FONT_SMALL, Theme.TEXT_PRI));
        form.add(titleF);
        form.add(Theme.label("Subject:", Theme.FONT_SMALL, Theme.TEXT_PRI));
        form.add(subjectF);
        form.add(Theme.label("Time Limit (minutes, 0=none):", Theme.FONT_SMALL, Theme.TEXT_PRI));
        form.add(timeS);

        int ok = JOptionPane.showConfirmDialog(this, form, "Create New Quiz",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok == JOptionPane.OK_OPTION) {
            String title   = titleF.getText().trim();
            String subject = subjectF.getText().trim();
            if (title.isEmpty() || subject.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title and subject are required.");
                return;
            }
            app.quizService.createQuiz(title, subject,
                app.getCurrentUser().getUsername(), (int) timeS.getValue());
            app.quizService.saveAll();
            JOptionPane.showMessageDialog(this, "Quiz \"" + title + "\" created!");
        }
    }
}
