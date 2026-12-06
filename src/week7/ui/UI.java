package week7.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Font;

/** 界面共用的小工具：颜色、字体、按钮、卡片边框。 */
public class UI {
    public static final Color BG = new Color(0xF7, 0xF6, 0xF2);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(0x23, 0x23, 0x23);
    public static final Color MUTED = new Color(0x6B, 0x6B, 0x6B);
    public static final Color ACCENT = new Color(0x2F, 0x6F, 0x8F);
    public static final Color BAD = new Color(0xC0, 0x4B, 0x3F);
    public static final Color OK = new Color(0x3E, 0x8E, 0x5A);
    public static final Color BORDER = new Color(0xE2, 0xDF, 0xD8);

    /** 按顺序找第一个系统里真的有的中文字体；Mac 没有雅黑时会自动退到苹方。 */
    private static String fontName = pickFont();

    private static String pickFont() {
        String[] names = {"Microsoft YaHei", "PingFang SC", "Hiragino Sans GB", "Noto Sans CJK SC", "SansSerif"};
        for (String n : names) {
            if (new Font(n, Font.PLAIN, 12).getFamily().equals(n)) return n;
        }
        return "SansSerif";
    }

    public static Font font(int style, int size) { return new Font(fontName, style, size); }
    public static Font title() { return font(Font.BOLD, 26); }
    public static Font head() { return font(Font.BOLD, 15); }
    public static Font body() { return font(Font.PLAIN, 13); }
    public static Font small() { return font(Font.PLAIN, 12); }

    public static JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(body());
        b.setFocusPainted(false);
        b.setBackground(CARD);
        b.setForeground(TEXT);
        return b;
    }

    public static JButton primary(String text) {
        JButton b = button(text);
        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);
        return b;
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), pad(12, 14, 12, 14)));
        return p;
    }

    public static Border pad(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    public static void fill(JComponent c, int height) {
        c.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, height));
    }
}
