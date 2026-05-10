package quiz.ui.panels;

import quiz.exception.QuizNotFoundException;
import quiz.model.Quiz;
import quiz.ui.QuizAppFrame;
import quiz.ui.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminQuizMgr extends JPanel {

    private final QuizAppFrame app;
    private DefaultTableModel model;
    private JTable table;

    public AdminQuizMgr(QuizAppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JButton back = Theme.button("← Dashboard", new Color(0x2D3748));
        back.addActionListener(e -> app.show(QuizAppFrame.SCREEN_ADMIN_DASH));
        add(new NavBar(app, "Manage Quizzes", back), BorderLayout.NORTH);

        String[] cols = {"ID", "Title", "Subject", "Questions", "Marks", "Time", "Status", "Created By"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(Theme.BG_DARK);
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));


        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        JButton toggle = Theme.button("⏸ Toggle Active", Theme.WARNING);
        JButton delete = Theme.button("🗑 Delete", Theme.DANGER);
        JButton addQ   = Theme.button("➕ Add Question", Theme.ACCENT2);
        toggle.addActionListener(e -> doToggle());
        delete.addActionListener(e -> doDelete());
        addQ.addActionListener(e -> app.show(QuizAppFrame.SCREEN_ADD_QUESTION));
        btnRow.add(toggle); btnRow.add(delete); btnRow.add(addQ);

        content.add(Theme.label("All Quizzes", Theme.FONT_HEAD, Theme.TEXT_PRI), BorderLayout.NORTH);
        content.add(btnRow, BorderLayout.SOUTH);
        content.add(Theme.scroll(table), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    public void refresh() {
        model.setRowCount(0);
        List<Quiz> quizzes = app.quizService.getAllQuizzes();
        for (Quiz q : quizzes) {
            model.addRow(new Object[]{
                q.getQuizId(), q.getTitle(), q.getSubject(),
                q.getQuestionCount(), q.getTotalMarks(),
                q.getTimeLimitMinutes() > 0 ? q.getTimeLimitMinutes()+" min" : "None",
                q.isActive() ? "✅ Active" : "❌ Inactive",
                q.getCreatedBy()
            });
        }
    }

    private int selectedQuizId() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a quiz first."); return -1; }
        return (int) model.getValueAt(row, 0);
    }

    private void doToggle() {
        int id = selectedQuizId(); if (id < 0) return;
        try { app.quizService.toggleActive(id); app.quizService.saveAll(); refresh(); }
        catch (QuizNotFoundException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void doDelete() {
        int id = selectedQuizId(); if (id < 0) return;
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete quiz ID " + id + "? This cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                app.quizService.deleteQuiz(id, app.getCurrentUser().getUsername());
                app.quizService.saveAll(); refresh();
            } catch (QuizNotFoundException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }
}
