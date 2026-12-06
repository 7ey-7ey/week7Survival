package week7.ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;

/**
 * MenuPanel —— 主菜单页。
 *
 * 布局思路：一张固定宽度的“卡片”居中摆放，所有内容沿垂直方向排一列。
 * 用 GridBagLayout 做居中最省事（它会把唯一的孩子放在正中间），
 * 卡片内部用 BoxLayout.Y_AXIS 一列到底，间距用 Box.createVerticalStrut 控制。
 *
 * 为什么按钮要 setMaximumSize：BoxLayout 会把组件沿交叉轴拉满，
 * 主按钮如果不限制高度就会被拉成一整条，看起来很怪。
 */
public class MenuPanel extends JPanel {

    public MenuPanel(MainFrame frame) {
        setLayout(new GridBagLayout());     // 让卡片居中
        Theme.pagePadding(this);

        // ---------- 卡片本体 ----------
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.CARD);
        card.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(Theme.BORDER),
                Theme.pad(40, 48, 40, 48)));
        card.setPreferredSize(new Dimension(600, 460));

        // 标题
        JLabel title = new JLabel("Week 7 Survival Trial");
        title.setFont(new Font("Microsoft YaHei", Font.BOLD, 32));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Can you survive Week 7 at DKU?");
        sub.setFont(new Font("Microsoft YaHei", Font.PLAIN, 16));
        sub.setForeground(Theme.ACCENT);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        JLabel range = new JLabel("12/04 周五 — 12/10 周四 · 七天 · 六项数值 · 一个学期里最难熬的一周");
        range.setFont(Theme.SMALL);
        range.setForeground(Theme.MUTED);
        range.setAlignmentX(LEFT_ALIGNMENT);

        javax.swing.JTextArea rules = Theme.paragraph(
                "你会从周五早上开始，安排学习、休息和社交。\n\n"
                + "每一次点击都会消耗时间，结果也不一定如你所愿——代码可能比想象中难写，"
                + "组员可能不来，也可能意外顺利。\n\n"
                + "周四 24:00 结算，看看这一周你是怎么活下来的。",
                Theme.TEXT, Theme.BODY, 7);

        // 按钮
        javax.swing.JButton start = Theme.primaryButton("开始第七周");
        start.setAlignmentX(LEFT_ALIGNMENT);
        start.setMaximumSize(new Dimension(260, 44));
        start.setPreferredSize(new Dimension(260, 44));
        start.addActionListener(e -> frame.showSetup());

        javax.swing.JButton quit = Theme.button("退出游戏");
        quit.setAlignmentX(LEFT_ALIGNMENT);
        quit.setMaximumSize(new Dimension(260, 36));
        quit.setPreferredSize(new Dimension(260, 36));
        quit.addActionListener(e -> System.exit(0));

        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(sub);
        card.add(Box.createVerticalStrut(10));
        card.add(range);
        card.add(Box.createVerticalStrut(24));
        card.add(rules);
        card.add(Box.createVerticalGlue());
        card.add(start);
        card.add(Box.createVerticalStrut(10));
        card.add(quit);
        card.add(Box.createVerticalGlue());

        add(card);
    }
}
