package week7.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Theme —— 整个游戏的外观：颜色、字体、间距和“标准按钮/卡片”的造法。
 *
 * 【为什么单独一个类】
 * 五个页面长得要一致：同样的边距、同样的按钮高度、同样的标题字号。
 * 如果每个页面自己写颜色和 pt 值，改一次配色要改五个文件，而且很容易两页不一样。
 * 全部集中在这里，页面里只写 Theme.BODY 这种名字，读代码时也能看出层级关系。
 *
 * 【视觉规范】（做界面的时候按这张表来，不要临时发挥）
 *   窗口     1180 x 760，最小 1000 x 700
 *   页面边距 左右 24 / 上下 18
 *   卡片圆角 10，内边距 14~18
 *   标题     22 bold    小标题 15 bold    正文 14    小字 12
 *   按钮高   主按钮 42，次按钮 34，小按钮 30
 *   正文行距 1.55（中文行距太挤会很难读）
 */
public class Theme {

    // ---------- 颜色 ----------
    public static final Color BG = new Color(0xE7, 0xE1, 0xD3);        // 页面底色（暖灰）
    public static final Color CARD = new Color(0xFB, 0xF7, 0xEC);       // 卡片底色
    public static final Color CARD_ALT = new Color(0xF3, 0xED, 0xDF);   // 次级卡片（侧栏）
    public static final Color BORDER = new Color(0xD1, 0xC7, 0xB4);     // 细边框
    public static final Color TEXT = new Color(0x26, 0x37, 0x2F);       // 正文
    public static final Color MUTED = new Color(0x70, 0x6F, 0x67);      // 次要文字
    public static final Color ACCENT = new Color(0x3E, 0x6B, 0x5C);     // 森林绿主色
    public static final Color ACCENT_HOVER = new Color(0x31, 0x55, 0x48);
    public static final Color ACCENT_SOFT = new Color(0xE1, 0xEA, 0xE1); // 主色淡底
    public static final Color OK = new Color(0x55, 0x8B, 0x70);
    public static final Color WARN = new Color(0xB5, 0x7D, 0x3C);
    public static final Color BAD = new Color(0xB8, 0x5F, 0x4D);
    public static final Color TRACK = new Color(0xDE, 0xD8, 0xCA);      // 进度条底槽

    // ---------- 字体 ----------
    public static final Font TITLE = new Font("Microsoft YaHei", Font.BOLD, 22);
    public static final Font HEAD = new Font("Microsoft YaHei", Font.BOLD, 15);
    public static final Font BODY = new Font("Microsoft YaHei", Font.PLAIN, 14);
    public static final Font SMALL = new Font("Microsoft YaHei", Font.PLAIN, 12);
    public static final Font TINY = new Font("Microsoft YaHei", Font.PLAIN, 11);
    public static final Font NUMBER = new Font("Consolas", Font.BOLD, 13);

    /** 把 Swing 的默认外观换成系统外观，并统一几个默认字体。 */
    public static void applyGlobalLook() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // 拿不到系统外观就用默认的，不影响功能
        }
        UIManager.put("Label.font", BODY);
        UIManager.put("Button.font", BODY);
        UIManager.put("RadioButton.font", BODY);
        UIManager.put("Panel.background", BG);
        UIManager.put("TextArea.font", BODY);
        UIManager.put("ToolTip.font", SMALL);
    }

    // ---------- 常用边框 ----------
    /** 带内边距的空白边框（比到处 new EmptyBorder 干净）。 */
    public static Border pad(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    /** 卡片边：一圈细线 + 内边距。 */
    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16));
    }

    /**
     * 一段会自动换行的说明文字。
     *
     * 为什么不用 JLabel + HTML：HTML 标签在窄容器里偶尔会把最后一行切掉，
     * 而且不同 L&F 下的行高算得不一样。JTextArea 关掉编辑和背景之后，
     * 就是一个“会自己折行、高度随内容变”的纯文本块，最省事也最稳。
     */
    public static JTextArea paragraph(String text, java.awt.Color color, Font font, int rows) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(font);
        area.setForeground(color);
        area.setBorder(null);
        area.setRows(rows);
        area.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        // 让它在 BoxLayout 里占满宽度
        area.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, area.getPreferredSize().height + 8));
        return area;
    }

    /** 把任意面板变成“卡片”（白底 + 边框 + 内边距）。 */
    public static void card(JComponent c) {
        c.setBackground(CARD);
        c.setBorder(cardBorder());
        c.setOpaque(true);
    }

    /** 侧栏卡片（颜色略深一点，和右侧内容区分开）。 */
    public static void sideCard(JComponent c) {
        c.setBackground(CARD_ALT);
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        c.setOpaque(true);
    }

    // ---------- 组件工厂 ----------

    /** 小标题（卡片里的第一行）。 */
    public static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(HEAD);
        l.setForeground(TEXT);
        l.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return l;
    }

    /** 说明文字（灰色小字）。 */
    public static JLabel hint(String text) {
        JLabel l = new JLabel(text);
        l.setFont(SMALL);
        l.setForeground(MUTED);
        l.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return l;
    }

    /**
     * 主按钮：实心主色，白字，高 42。
     * 用 MouseListener 做 hover 效果 —— 这比默认按钮的立体边框干净得多。
     */
    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        b.setForeground(Color.WHITE);
        b.setBackground(ACCENT);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(200, 42));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        addHover(b, ACCENT, ACCENT_HOVER, Color.WHITE);
        return b;
    }

    /** 次按钮：白底描边，深色字，高 34。 */
    public static JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(BODY);
        b.setForeground(TEXT);
        b.setBackground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        addHover(b, Color.WHITE, ACCENT_SOFT, TEXT);
        return b;
    }

    /** 选项按钮：整行宽、左对齐文字，高 40（事件面板里的 A/B/C 选择）。 */
    public static JButton optionButton(String text) {
        JButton b = new JButton(text);
        b.setFont(BODY);
        b.setForeground(TEXT);
        b.setBackground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(JButton.LEFT);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(9, 14, 9, 14)));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        addHover(b, Color.WHITE, ACCENT_SOFT, TEXT);
        return b;
    }

    /** 小按钮（属性 +/-）。 */
    public static JButton miniButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        b.setForeground(ACCENT);
        b.setBackground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setPreferredSize(new Dimension(30, 28));
        b.setMaximumSize(new Dimension(30, 28));
        b.setBorder(BorderFactory.createLineBorder(BORDER));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addHover(b, Color.WHITE, ACCENT_SOFT, ACCENT);
        return b;
    }

    /** hover 换色：鼠标进去变一个颜色，出来变回来。 */
    private static void addHover(final JButton b, final Color normal, final Color hover, final Color text) {
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (b.isEnabled()) {
                    b.setBackground(hover);
                    b.setForeground(text);
                }
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(normal);
                b.setForeground(text);
            }
        });
    }

    /** 让一个面板“贴左上角填满”，BoxLayout 里必须这样设置，否则组件会被拉伸。 */
    public static void fillWidth(JComponent c, int height) {
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        c.setAlignmentX(JComponent.LEFT_ALIGNMENT);
    }

    /** 页面最外层统一的边距。 */
    public static void pagePadding(JComponent c) {
        c.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        c.setBackground(BG);
        c.setOpaque(true);
    }
}
