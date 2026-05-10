package quiz.ui.panels;

import quiz.model.Quiz;
import quiz.model.QuizResult;
import quiz.ui.QuizAppFrame;
import quiz.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class StudentDashboard extends JPanel {

    private final QuizAppFrame app;
    private JPanel quizGrid;
    private JLabel statsLabel;

    public StudentDashboard(QuizAppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());
    }

    public void refresh() {
        removeAll();

        JButton lb = Theme.button("🏆 Leaderboard", new Color(0x2D3748));
        lb.addActionListener(e -> app.show(QuizAppFrame.SCREEN_LEADERBOARD));
        JButton myRes = Theme.button("📊 My Results", new Color(0x2D3748));
        myRes.addActionListener(e -> app.show(QuizAppFrame.SCREEN_MY_RESULTS));
        add(new NavBar(app, "Student Dashboard", lb, myRes), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(Theme.BG_DARK);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        List<QuizResult> myResults =
            app.quizService.getResultsByStudent(app.getCurrentUser().getUsername());
        double avg = myResults.stream().mapToDouble(QuizResult::getPercentage).average().orElse(0);
        long passed = myResults.stream().filter(QuizResult::isPassed).count();

        JPanel statsRow = new JPanel(new GridLayout(1, 3, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        statsRow.add(statCard("📋", "Quizzes Taken",
            String.valueOf(myResults.size()), Theme.ACCENT));
        statsRow.add(statCard("✅", "Passed",
            passed + " / " + myResults.size(), Theme.ACCENT2));
        statsRow.add(statCard("📈", "Average Score",
            String.format("%.1f%%", avg), Theme.WARNING));

        content.add(statsRow);
        content.add(Box.createVerticalStrut(32));

        JLabel header = Theme.label("Available Quizzes", Theme.FONT_HEAD, Theme.TEXT_PRI);
        header.setAlignmentX(LEFT_ALIGNMENT);
        content.add(header);
        content.add(Box.createVerticalStrut(14));

        List<Quiz> activeQuizzes = app.quizService.getActiveQuizzes();
        if (activeQuizzes.isEmpty()) {
            JLabel none = Theme.label("No quizzes available right now.",
                Theme.FONT_BODY, Theme.TEXT_SEC);
            none.setAlignmentX(LEFT_ALIGNMENT);
            content.add(none);
        } else {
            JPanel grid = new JPanel(new GridLayout(0, 3, 16, 16));
            grid.setOpaque(false);
            for (Quiz q : activeQuizzes) grid.add(quizCard(q));
            JPanel gridWrap = new JPanel(new BorderLayout());
            gridWrap.setOpaque(false);
            gridWrap.add(grid, BorderLayout.NORTH);
            content.add(gridWrap);
        }

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setBackground(Theme.BG_DARK);
        scroll.getViewport().setBackground(Theme.BG_DARK);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        revalidate(); repaint();
    }

    private JPanel statCard(String icon, String label, String value, Color accent) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel ic  = new JLabel(icon, SwingConstants.LEFT);
        ic.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JLabel lbl = Theme.label(label, Theme.FONT_SMALL, Theme.TEXT_SEC);
        JLabel val = Theme.label(value, Theme.FONT_TITLE, accent);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(ic, BorderLayout.WEST);

        JPanel mid = new JPanel(new GridLayout(2, 1, 2, 2));
        mid.setOpaque(false);
        mid.add(lbl);
        mid.add(val);

        card.add(top, BorderLayout.NORTH);
        card.add(mid, BorderLayout.CENTER);
        return card;
    }

    private JPanel quizCard(Quiz quiz) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel subject = Theme.badge(quiz.getSubject(), Theme.ACCENT.darker());
        JLabel timeLabel = quiz.getTimeLimitMinutes() > 0
            ? Theme.label("⏱ " + quiz.getTimeLimitMinutes() + " min", Theme.FONT_SMALL, Theme.TEXT_SEC)
            : Theme.label("⏱ No limit", Theme.FONT_SMALL, Theme.TEXT_SEC);
        header.add(subject, BorderLayout.WEST);
        header.add(timeLabel, BorderLayout.EAST);

        JLabel title = Theme.label(quiz.getTitle(), Theme.FONT_HEAD, Theme.TEXT_PRI);
        title.setPreferredSize(new Dimension(0, 40));

        JPanel info = new JPanel(new GridLayout(1, 2, 8, 0));
        info.setOpaque(false);
        info.add(statPill("❓", quiz.getQuestionCount() + " Questions"));
        info.add(statPill("⭐", quiz.getTotalMarks() + " Marks"));

        JButton start = Theme.button("Start Quiz →", Theme.ACCENT);
        start.addActionListener(e -> {
            app.getQuizTaking().loadQuiz(quiz);
            app.show(QuizAppFrame.SCREEN_TAKE_QUIZ);
        });

        card.add(header, BorderLayout.NORTH);
        card.add(title,  BorderLayout.CENTER);
        card.add(info,   BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.CENTER);
        wrapper.add(start, BorderLayout.SOUTH);
        return wrapper;
    }

    private JLabel statPill(String icon, String text) {
        JLabel l = new JLabel(icon + " " + text);
        l.setFont(Theme.FONT_SMALL);
        l.setForeground(Theme.TEXT_SEC);
        return l;
    }
}
