package quiz.ui.panels;

import quiz.ui.QuizAppFrame;
import quiz.ui.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class LeaderboardPanel extends JPanel {

    private final QuizAppFrame app;
    private DefaultTableModel model;

    public LeaderboardPanel(QuizAppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JButton back = Theme.button("← Dashboard", new Color(0x2D3748));
        back.addActionListener(e -> app.show(QuizAppFrame.SCREEN_STUDENT_DASH));
        add(new NavBar(app, "🏆 Leaderboard", back), BorderLayout.NORTH);

        String[] cols = {"Rank", "Student", "Avg Score"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);
        table.setRowHeight(48);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.BG_DARK);
        content.setBorder(BorderFactory.createEmptyBorder(28, 60, 28, 60));
        content.add(Theme.label("Top Students", Theme.FONT_HEAD, Theme.TEXT_PRI), BorderLayout.NORTH);
        content.add(Theme.scroll(table), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    public void refresh() {
        model.setRowCount(0);
        List<Map.Entry<String,Double>> board = app.quizService.getLeaderboard(20);
        String[] medals = {"🥇","🥈","🥉"};
        for (int i = 0; i < board.size(); i++) {
            String rank = i < 3 ? medals[i] : String.valueOf(i+1);
            model.addRow(new Object[]{
                rank,
                board.get(i).getKey(),
                String.format("%.1f%%", board.get(i).getValue())
            });
        }
    }
}
