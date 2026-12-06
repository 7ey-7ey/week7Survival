package week7.ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;

/** 主菜单：一句话说明这是什么游戏。 */
public class MenuPanel extends JPanel {

    public MenuPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(UI.BG);
        setBorder(UI.pad(60, 60, 60, 60));

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Week 7 Survival Trial");
        title.setFont(UI.title());
        title.setForeground(UI.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("从 12/4 周五到 12/10 周四，看看你能不能活过第七周。");
        sub.setFont(UI.body());
        sub.setForeground(UI.MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        JLabel how = new JLabel("<html>点 Todo 里的任务推进进度，点自由行动调整状态；<br>"
                + "每个自由小时有 20% 概率发生意料之外的事。<br>"
                + "上课、提交、展示、游泳会按真实时间自动发生。</html>");
        how.setFont(UI.small());
        how.setForeground(UI.MUTED);
        how.setAlignmentX(LEFT_ALIGNMENT);

        JButton start = UI.primary("开始");
        start.setMaximumSize(new Dimension(160, 42));
        start.setPreferredSize(new Dimension(160, 42));
        start.setAlignmentX(LEFT_ALIGNMENT);
        start.addActionListener(e -> frame.showSetup());

        box.add(title);
        box.add(Box.createVerticalStrut(10));
        box.add(sub);
        box.add(Box.createVerticalStrut(28));
        box.add(how);
        box.add(Box.createVerticalStrut(32));
        box.add(start);
        add(box, BorderLayout.CENTER);
    }
}
