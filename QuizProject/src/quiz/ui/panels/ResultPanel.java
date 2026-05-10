package quiz.ui.panels;

import quiz.model.*;
import quiz.ui.QuizAppFrame;
import quiz.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class ResultPanel extends JPanel {

    private final QuizAppFrame app;

    public ResultPanel(QuizAppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
    }

    public void showResult(QuizResult result, List<Question> questions) {
        removeAll();
        setLayout(new BorderLayout());

        // ── Nav ─────────────────────────────────────────────────────────────
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(Theme.BG_CARD);
        nav.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER),
            BorderFactory.createEmptyBorder(12,24,12,24)));
        nav.setPreferredSize(new Dimension(0,60));
        nav.add(Theme.label("Quiz Result", Theme.FONT_HEAD, Theme.TEXT_PRI), BorderLayout.WEST);
        JButton backBtn = Theme.button("← Back to Dashboard", new Color(0x2D3748));
        backBtn.addActionListener(e -> app.show(QuizAppFrame.SCREEN_STUDENT_DASH));
        nav.add(backBtn, BorderLayout.EAST);
        add(nav, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(Theme.BG_DARK);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(28, 60, 28, 60));

        JPanel scoreCard = Theme.card();
        scoreCard.setLayout(new BorderLayout(24, 0));
        scoreCard.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        scoreCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        JPanel circlePanel = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color ring = result.isPassed() ? Theme.ACCENT2 : Theme.DANGER;
                g2.setColor(ring);
                g2.setStroke(new BasicStroke(6));
                g2.drawOval(10, 10, 80, 80);
                g2.dispose();
            }
        };
        circlePanel.setOpaque(false);
        circlePanel.setPreferredSize(new Dimension(100, 100));
        JLabel pctLabel = Theme.label(
            String.format("%.0f%%", result.getPercentage()), Theme.FONT_TITLE,
            result.isPassed() ? Theme.ACCENT2 : Theme.DANGER);
        circlePanel.add(pctLabel);

        JPanel info = new JPanel(new GridLayout(3, 2, 12, 8));
        info.setOpaque(false);
        String grade = result.getGrade();
        infoRow(info, "Score",    result.getMarksObtained() + " / " + result.getTotalMarks());
        infoRow(info, "Grade",    grade);
        infoRow(info, "Correct",  result.getCorrectCount() + " / " + questions.size() + " questions");
        infoRow(info, "Status",   result.isPassed() ? "✅ PASSED" : "❌ FAILED");
        infoRow(info, "Time",     (result.getTimeTakenSeconds()/60) + "m "
            + (result.getTimeTakenSeconds()%60) + "s");
        infoRow(info, "Quiz",     result.getQuizTitle());

        scoreCard.add(circlePanel, BorderLayout.WEST);
        scoreCard.add(info, BorderLayout.CENTER);

        content.add(scoreCard);
        content.add(Box.createVerticalStrut(24));

        JLabel bHeader = Theme.label("Question Breakdown", Theme.FONT_HEAD, Theme.TEXT_PRI);
        bHeader.setAlignmentX(LEFT_ALIGNMENT);
        content.add(bHeader);
        content.add(Box.createVerticalStrut(12));

        Map<Integer, String>  answers = result.getStudentAnswers();
        Map<Integer, Boolean> correct = result.getCorrect();

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            boolean  ok = Boolean.TRUE.equals(correct.get(q.getId()));
            String   given = answers.getOrDefault(q.getId(), "(no answer)");

            JPanel row = Theme.card();
            row.setLayout(new BorderLayout(12, 4));
            row.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

            JLabel num    = Theme.badge(String.valueOf(i+1), ok ? Theme.ACCENT2 : Theme.DANGER);
            JLabel qText  = new JLabel("<html><b>" + q.getQuestionText() + "</b></html>");
            qText.setFont(Theme.FONT_BODY); qText.setForeground(Theme.TEXT_PRI);
            JLabel status = Theme.label(ok ? "✅ Correct (+"+q.getMarks()+")" : "❌ Wrong",
                Theme.FONT_SMALL, ok ? Theme.ACCENT2 : Theme.DANGER);

            JLabel givenLabel = Theme.label("Your answer: " + given,
                Theme.FONT_SMALL, Theme.TEXT_SEC);
            JLabel correct2 = ok ? null : Theme.label(
                "Correct: " + correctText(q), Theme.FONT_SMALL, Theme.ACCENT2);

            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            left.setOpaque(false);
            left.add(num); left.add(qText);

            JPanel right = new JPanel(new GridLayout(correct2 != null ? 3 : 2, 1, 0, 2));
            right.setOpaque(false);
            right.add(status); right.add(givenLabel);
            if (correct2 != null) right.add(correct2);

            row.add(left,  BorderLayout.WEST);
            row.add(right, BorderLayout.EAST);
            content.add(row);
            content.add(Box.createVerticalStrut(8));
        }

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG_DARK);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        revalidate(); repaint();
    }

    private void infoRow(JPanel p, String key, String val) {
        p.add(Theme.label(key + ":", Theme.FONT_SMALL, Theme.TEXT_SEC));
        p.add(Theme.label(val, Theme.FONT_BODY, Theme.TEXT_PRI));
    }

    private String correctText(Question q) {
        if (q instanceof MCQQuestion m) return m.getCorrectAnswer();
        if (q instanceof TrueFalseQuestion t) return t.getCorrectAnswerText();
        if (q instanceof ShortAnswerQuestion s) return s.getPrimaryAnswer();
        return "";
    }
}
