package quiz.ui.panels;

import quiz.exception.UserNotFoundException;
import quiz.model.User;
import quiz.ui.QuizAppFrame;
import quiz.ui.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserMgrPanel extends JPanel {

    private final QuizAppFrame app;
    private DefaultTableModel model;
    private JTable table;

    public UserMgrPanel(QuizAppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JButton back = Theme.button("← Dashboard", new Color(0x2D3748));
        back.addActionListener(e -> app.show(QuizAppFrame.SCREEN_ADMIN_DASH));
        add(new NavBar(app, "Manage Users", back), BorderLayout.NORTH);

        String[] cols = {"Username","Full Name","Role","Email","Extra Info"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.BG_DARK);
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        JButton del = Theme.button("🗑 Delete User", Theme.DANGER);
        del.addActionListener(e -> doDelete());
        btnRow.add(del);

        content.add(Theme.label("All Users", Theme.FONT_HEAD, Theme.TEXT_PRI), BorderLayout.NORTH);
        content.add(Theme.scroll(table), BorderLayout.CENTER);
        content.add(btnRow, BorderLayout.SOUTH);
        add(content, BorderLayout.CENTER);
    }

    public void refresh() {
        model.setRowCount(0);
        List<User> users = app.userService.getAllUsers();
        for (User u : users) {
            String extra = "";
            if (u instanceof quiz.model.Student s) extra = s.getProgramme() + " Sem " + s.getSemester();
            else if (u instanceof quiz.model.Admin a) extra = "Dept: " + a.getDepartment();
            model.addRow(new Object[]{u.getUsername(), u.getFullName(), u.getRole(), u.getEmail(), extra});
        }
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user first."); return; }
        String username = (String) model.getValueAt(row, 0);
        if (username.equals(app.getCurrentUser().getUsername())) {
            JOptionPane.showMessageDialog(this, "You cannot delete yourself."); return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete user \"" + username + "\"?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try { app.userService.deleteUser(username); refresh(); }
            catch (UserNotFoundException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        }
    }
}
