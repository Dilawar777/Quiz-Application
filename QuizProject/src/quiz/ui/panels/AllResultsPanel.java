package quiz.ui.panels;

import quiz.model.QuizResult;
import quiz.ui.QuizAppFrame;
import quiz.ui.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AllResultsPanel extends JPanel {

    private final QuizAppFrame app;
    private DefaultTableModel model;

    public AllResultsPanel(QuizAppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JButton back = Theme.button("← Dashboard", new Color(0x2D3748));
        back.addActionListener(e -> app.show(QuizAppFrame.SCREEN_ADMIN_DASH));
        JButton export = Theme.button("⬇ Export TXT", Theme.ACCENT);
        export.addActionListener(e -> {
            quiz.util.FileManager.exportResultsToText(
                app.quizService.getAllResults(), "results_export.txt");
            JOptionPane.showMessageDialog(this, "Exported to data/results_export.txt");
        });
        add(new NavBar(app, "All Results", back, export), BorderLayout.NORTH);

        String[] cols = {"#","Student","Quiz","Score","Marks","Percentage","Grade","Status","Date"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.BG_DARK);
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        content.add(Theme.label("All Student Results", Theme.FONT_HEAD, Theme.TEXT_PRI), BorderLayout.NORTH);
        content.add(Theme.scroll(table), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    public void refresh() {
        model.setRowCount(0);
        List<QuizResult> results = app.quizService.getAllResults();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        int i = 1;
        for (QuizResult r : results) {
            model.addRow(new Object[]{
                i++, r.getStudentUsername(), r.getQuizTitle(),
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
