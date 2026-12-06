package week7.ui;

import week7.model.Attributes;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

/** 人物创建：五项属性 + 身份。 */
public class SetupPanel extends JPanel {
    private static final String[] FIELDS = {"wealth", "clubActivity", "humanities", "stem", "resilience"};
    private static final String[] NAMES = {"家庭经济条件", "社团活跃度", "文科能力", "理科能力", "心理韧性"};
    private static final String[] ROLES = {"ta", "research", "club", "competition", "none"};
    private static final String[] ROLE_TEXT = {
            "STATS102 TA（有收入，但要备课）",
            "科研成员（读文献、开 meeting）",
            "社团干部（活动与临时事务）",
            "竞赛成员（商赛准备）",
            "不担任职务（时间更自由）"
    };

    private final int[] points = {3, 3, 3, 3, 3};
    private final JLabel[] valueLabels = new JLabel[5];
    private final JLabel budget = new JLabel();
    private final JLabel hint = new JLabel(" ");
    private final JRadioButton[] roleButtons = new JRadioButton[5];
    private final MainFrame frame;

    public SetupPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 14));
        setBackground(UI.BG);
        setBorder(UI.pad(28, 32, 24, 32));
        add(title(), BorderLayout.NORTH);
        add(body(), BorderLayout.CENTER);
        add(footer(), BorderLayout.SOUTH);
        refreshBudget();
    }

    private JPanel title() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("人物初始化");
        t.setFont(UI.title());
        t.setForeground(UI.TEXT);
        JLabel s = new JLabel("每项 1-5 点，总计不超过 17 点（可以不花完）。身份会带来任务，也会带来责任。");
        s.setFont(UI.small());
        s.setForeground(UI.MUTED);
        p.add(t);
        p.add(Box.createVerticalStrut(6));
        p.add(s);
        return p;
    }

    private JPanel body() {
        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0));
        grid.setOpaque(false);
        grid.add(attrCard());
        grid.add(roleCard());
        return grid;
    }

    private JPanel attrCard() {
        JPanel card = UI.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("一、五项属性");
        t.setFont(UI.head());
        t.setForeground(UI.TEXT);
        card.add(t);
        card.add(Box.createVerticalStrut(4));
        JLabel s = new JLabel("属性不是越高越好：文/理科只影响对应任务，韧性只影响压力。");
        s.setFont(UI.small());
        s.setForeground(UI.MUTED);
        card.add(s);
        card.add(Box.createVerticalStrut(12));
        for (int i = 0; i < FIELDS.length; i++) card.add(row(i));
        card.add(Box.createVerticalStrut(10));
        budget.setFont(UI.head());
        card.add(budget);
        card.add(Box.createVerticalGlue());
        return card;
    }

    private JPanel row(int i) {
        JPanel r = new JPanel(new BorderLayout(10, 0));
        r.setOpaque(false);
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JLabel name = new JLabel(NAMES[i]);
        name.setFont(UI.body());
        name.setPreferredSize(new Dimension(120, 26));
        valueLabels[i] = new JLabel("3");
        valueLabels[i].setFont(UI.head());
        valueLabels[i].setPreferredSize(new Dimension(20, 26));
        JButton minus = UI.button("-");
        JButton plus = UI.button("+");
        minus.setFont(UI.font(Font.BOLD, 16));
        plus.setFont(UI.font(Font.BOLD, 16));
        minus.setPreferredSize(new Dimension(38, 28));
        plus.setPreferredSize(new Dimension(38, 28));
        final int index = i;
        minus.addActionListener(e -> change(index, -1));
        plus.addActionListener(e -> change(index, 1));
        JPanel right = new JPanel();
        right.setOpaque(false);
        right.add(minus);
        right.add(plus);
        r.add(name, BorderLayout.WEST);
        r.add(valueLabels[i], BorderLayout.CENTER);
        r.add(right, BorderLayout.EAST);
        r.setBorder(UI.pad(4, 0, 4, 0));
        return r;
    }

    private JPanel roleCard() {
        JPanel card = UI.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("二、身份");
        t.setFont(UI.head());
        t.setForeground(UI.TEXT);
        card.add(t);
        card.add(Box.createVerticalStrut(4));
        JLabel s = new JLabel("身份决定你会多出哪些任务；不担任职务时间最自由。");
        s.setFont(UI.small());
        s.setForeground(UI.MUTED);
        card.add(s);
        card.add(Box.createVerticalStrut(12));
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < ROLES.length; i++) {
            roleButtons[i] = new JRadioButton(ROLE_TEXT[i]);
            roleButtons[i].setFont(UI.body());
            roleButtons[i].setOpaque(false);
            roleButtons[i].setFocusPainted(false);
            roleButtons[i].setAlignmentX(LEFT_ALIGNMENT);
            group.add(roleButtons[i]);
            card.add(roleButtons[i]);
            card.add(Box.createVerticalStrut(4));
        }
        roleButtons[4].setSelected(true);
        card.add(Box.createVerticalGlue());
        return card;
    }

    private JPanel footer() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        hint.setFont(UI.small());
        hint.setForeground(UI.BAD);
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        JButton back = UI.button("返回主菜单");
        back.addActionListener(e -> frame.showMenu());
        JButton start = UI.primary("开始第七周");
        start.setPreferredSize(new Dimension(150, 40));
        start.addActionListener(e -> start());
        buttons.add(back);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(start);
        p.add(hint, BorderLayout.WEST);
        p.add(buttons, BorderLayout.EAST);
        return p;
    }

    private void change(int i, int delta) {
        int v = Math.max(Attributes.MIN, Math.min(Attributes.MAX, points[i] + delta));
        points[i] = v;
        valueLabels[i].setText("" + v);
        refreshBudget();
    }

    private void refreshBudget() {
        int total = 0;
        for (int p : points) total += p;
        budget.setText("已使用点数：" + total + " / " + Attributes.BUDGET);
        budget.setForeground(total > Attributes.BUDGET ? UI.BAD : UI.OK);
    }

    private void start() {
        Attributes a = new Attributes();
        for (int i = 0; i < FIELDS.length; i++) a.set(FIELDS[i], points[i]);
        if (!a.valid()) {
            hint.setText("属性点超出预算：总计不能超过 " + Attributes.BUDGET + " 点");
            return;
        }
        String role = "none";
        for (int i = 0; i < ROLES.length; i++) if (roleButtons[i].isSelected()) role = ROLES[i];
        hint.setText(" ");
        frame.startGame(a, role);
    }
}
