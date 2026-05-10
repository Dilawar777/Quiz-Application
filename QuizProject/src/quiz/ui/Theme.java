package quiz.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;


public final class Theme {

    private Theme() {}

    public static final Color BG_DARK    = new Color(0x0D1117);
    public static final Color BG_CARD    = new Color(0x161B22);
    public static final Color BG_INPUT   = new Color(0x21262D);
    public static final Color ACCENT     = new Color(0x58A6FF);
    public static final Color ACCENT2    = new Color(0x3FB950);   // green
    public static final Color DANGER     = new Color(0xF85149);
    public static final Color WARNING    = new Color(0xD29922);
    public static final Color TEXT_PRI   = new Color(0xE6EDF3);
    public static final Color TEXT_SEC   = new Color(0x8B949E);
    public static final Color BORDER     = new Color(0x30363D);
    public static final Color HOVER      = new Color(0x1F6FEB);

    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_HEAD   = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_MONO   = new Font("Consolas",  Font.PLAIN, 13);


    public static final int ARC = 12;


    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker() :
                            getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(FONT_BODY);
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        return b;
    }

    public static JTextField field(String placeholder) {
        JTextField f = new JTextField(20);
        f.setFont(FONT_BODY);
        f.setForeground(TEXT_PRI);
        f.setBackground(BG_INPUT);
        f.setCaretColor(ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return f;
    }

    public static JPasswordField passField() {
        JPasswordField f = new JPasswordField(20);
        f.setFont(FONT_BODY);
        f.setForeground(TEXT_PRI);
        f.setBackground(BG_INPUT);
        f.setCaretColor(ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return f;
    }

    public static JPanel card() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC * 2, ARC * 2);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, ARC * 2, ARC * 2);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        return p;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JSeparator sep() {
        JSeparator s = new JSeparator();
        s.setForeground(BORDER);
        s.setBackground(BORDER);
        return s;
    }

    public static JLabel badge(String text, Color bg) {
        JLabel l = new JLabel(" " + text + " ") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(FONT_SMALL);
        l.setForeground(Color.WHITE);
        l.setOpaque(false);
        return l;
    }

    public static void styleTable(JTable t) {
        t.setBackground(BG_CARD);
        t.setForeground(TEXT_PRI);
        t.setFont(FONT_BODY);
        t.setRowHeight(36);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(ACCENT.darker());
        t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(BG_DARK);
        t.getTableHeader().setForeground(TEXT_SEC);
        t.getTableHeader().setFont(FONT_SMALL);
        t.getTableHeader().setBorder(new LineBorder(BORDER));
        t.setBorder(BorderFactory.createEmptyBorder());
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBackground(BG_CARD);
        sp.setBorder(new LineBorder(BORDER, 1, true));
        sp.getViewport().setBackground(BG_CARD);
        sp.getVerticalScrollBar().setBackground(BG_INPUT);
        return sp;
    }
}
