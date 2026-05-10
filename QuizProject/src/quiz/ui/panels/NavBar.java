package quiz.ui.panels;

import quiz.model.User;
import quiz.ui.QuizAppFrame;
import quiz.ui.Theme;

import javax.swing.*;
import java.awt.*;


public class NavBar extends JPanel {

    public NavBar(QuizAppFrame app, String pageTitle, JComponent... extraButtons) {
        setBackground(Theme.BG_CARD);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
            BorderFactory.createEmptyBorder(0, 24, 0, 24)));
        setPreferredSize(new Dimension(0, 60));


        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        JLabel icon = new JLabel("📝");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JLabel title = Theme.label(pageTitle, Theme.FONT_HEAD, Theme.TEXT_PRI);
        left.add(icon);
        left.add(title);
        add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        for (JComponent c : extraButtons) right.add(c);

        User u = app.getCurrentUser();
        if (u != null) {
            JLabel nameLabel = Theme.label(u.getFullName(), Theme.FONT_SMALL, Theme.TEXT_SEC);
            Color badgeCol = u.getRole().equals("Admin") ? Theme.WARNING : Theme.ACCENT;
            JLabel badge = Theme.badge(u.getRole(), badgeCol);
            right.add(nameLabel);
            right.add(badge);
        }

        JButton logout = Theme.button("Logout", Theme.DANGER);
        logout.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        logout.addActionListener(e -> app.logout());
        right.add(logout);
        add(right, BorderLayout.EAST);
    }
}
