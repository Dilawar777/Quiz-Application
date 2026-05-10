package quiz.ui.panels;

import quiz.model.QuizResult;
import quiz.ui.QuizAppFrame;
import quiz.ui.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MyResultsPanel extends JPanel {

    private final QuizAppFrame app;
    private JTable table;
    private DefaultTableModel model;

    public MyResultsPanel(QuizAppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JButton back = Theme.button("← Dashboard", new Color(0x2D3748));
        back.addActionListener(e -> app.show(QuizAppFrame.SCREEN_STUDENT_DASH));
        add(new NavBar(app, "My Results", back), BorderLayout.NORTH);

        String[] cols = {"#", "Quiz", "Score", "Marks", "Percentage", "Grade", "Status", "Date"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.BG_DARK);
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel header = Theme.label("Your Quiz History", Theme.FONT_HEAD, Theme.TEXT_PRI);
        content.add(header, BorderLayout.NORTH);
        content.add(Box.createVerticalStrut(14));
        content.add(Theme.scroll(table), BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
    }

    public void refresh() {
        model.setRowCount(0);
        List<QuizResult> results =
            app.quizService.getResultsByStudent(app.getCurrentUser().getUsername());
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        int i = 1;
        for (QuizResult r : results) {
            model.addRow(new Object[]{
                i++,
                r.getQuizTitle(),
                r.getMarksObtained() + "/" + r.getTotalMarks(),
                r.getTotalMarks(),
                String.format("%.1f%%", r.getPercentage()),
                r.getGrade(),
                r.isPassed() ? "✅ Passed" : "❌ Failed",
                r.getAttemptedAt().format(fmt)
            });
        }
    }
}
