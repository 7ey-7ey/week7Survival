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
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.HashMap;

/**
 * SetupPanel —— 人物初始化页：分配五项属性 + 选择一个身份。
 *
 * 页面结构：
 *   顶部    标题 + 一句说明
 *   中间    左卡片（五项属性，每行 [名称] [−][数字][+]）
 *           右卡片（五个身份，单选）
 *   底部    提示 + 两个按钮（右对齐）
 *
 * 两个刻意的视觉决定：
 *  1) 每一行属性都固定高度 36，不用 BoxLayout 默认的“拉满”，否则行间距会忽大忽小；
 *  2) 属性点和身份都用“卡片 + 细边框”分区，让人一眼看出这是两组不同的设置。
 */
public class SetupPanel extends JPanel {

    private MainFrame frame;

    // 键是属性字段名，值是当前点数，方便和 Attributes.set(field, value) 直接对接
    private HashMap<String, Integer> points = new HashMap<String, Integer>();
    private HashMap<String, JLabel> pointLabels = new HashMap<String, JLabel>();
    private HashMap<String, javax.swing.JProgressBar> pointBars = new HashMap<String, javax.swing.JProgressBar>();
    private HashMap<String, JRadioButton> roleButtons = new HashMap<String, JRadioButton>();
    private JLabel budgetLabel;
    private JLabel hintLabel;

    private static final String[] FIELDS = {"wealth", "clubActivity", "humanities", "stem", "resilience"};
    private static final String[] NAMES = {"家庭经济条件", "社团活跃度", "文科能力", "理科能力", "心理韧性"};
    private static final String[] ROLE_IDS = {"ta", "research", "club", "competition", "none"};
    private static final String[] ROLE_TEXTS = {
            "STATS102 TA　（有收入，但要备课）",
            "科研成员　（读文献、开 meeting）",
            "社团干部　（活动与临时事务）",
            "竞赛成员　（商赛准备）",
            "不担任职务　（时间更自由）"
    };

    public SetupPanel(MainFrame frame) {
        this.frame = frame;
        Theme.pagePadding(this);
        setLayout(new BorderLayout(0, 16));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        refreshBudget();
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("人物初始化");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("先决定你是一个什么样的人，再开始第七周。属性点总数不能超过 17 点。");
        sub.setFont(Theme.SMALL);
        sub.setForeground(Theme.MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        p.add(title);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        return p;
    }

    /**
     * 中间的两张卡片。
     *
     * 外面再套一层 BoxLayout，用上下两块“弹簧”把卡片挤到竖直中间：
     * 窗口高的时候不会出现“上面一堆内容、下面一大片空”的感觉。
     */
    private JPanel buildBody() {
        JPanel cards = new JPanel(new GridLayout(1, 2, 18, 0));
        cards.setOpaque(false);
        cards.add(buildAttrCard());
        cards.add(buildRoleCard());
        // 高度交给内容自己决定：GridLayout 会取两张卡片里较高的那个，
        // 写死一个数字反而会在卡片底部留出一片空白
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 520));

        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.add(Box.createVerticalGlue());
        wrapper.add(cards);
        wrapper.add(Box.createVerticalGlue());
        return wrapper;
    }

    /** 左卡片：五项属性。 */
    private JPanel buildAttrCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        Theme.card(card);

        JLabel title = Theme.sectionTitle("一、五项属性");
        card.add(title);
        card.add(Theme.hint("每项 1–5 点，五项总计不超过 17 点（可以不花完）"));
        card.add(Box.createVerticalStrut(14));

        for (int i = 0; i < FIELDS.length; i++) {
            points.put(FIELDS[i], Integer.valueOf(3));   // 默认每项 3 点
            card.add(buildAttrRow(FIELDS[i], NAMES[i]));
            card.add(Box.createVerticalStrut(8));
        }

        card.add(Box.createVerticalStrut(6));
        budgetLabel = new JLabel("已使用点数：15 / 17");
        budgetLabel.setFont(Theme.HEAD);
        budgetLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(budgetLabel);

        card.add(Box.createVerticalStrut(12));
        card.add(Theme.paragraph("属性不是越高越好：文科／理科能力影响对应任务的收益，"
                + "心理韧性影响压力增长，社团活跃度只影响你多容易遇到社团相关事件，"
                + "高活跃度并不保证结果更好。", Theme.MUTED, Theme.SMALL, 4));

        card.add(Box.createVerticalGlue());
        return card;
    }

    /** 一行属性：名称 + [−] 数字 [+] + 五个点表示等级，固定高度。 */
    private JPanel buildAttrRow(String field, String name) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        Theme.fillWidth(row, 36);

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(Theme.BODY);
        nameLabel.setForeground(Theme.TEXT);
        nameLabel.setPreferredSize(new Dimension(112, 28));

        // 中间：数字 + 一条 5 格的等级条。
        // 只看数字“3”不知道是多是少，配一条格数条一眼就能看出 3/5 大概是中等。
        JLabel valueLabel = new JLabel("3");
        valueLabel.setFont(new Font("Consolas", Font.BOLD, 15));
        valueLabel.setForeground(Theme.TEXT);
        valueLabel.setPreferredSize(new Dimension(18, 26));
        pointLabels.put(field, valueLabel);

        javax.swing.JProgressBar levelBar = new javax.swing.JProgressBar(0, 5);
        levelBar.setValue(3);
        levelBar.setForeground(Theme.ACCENT);
        levelBar.setBackground(Theme.TRACK);
        levelBar.setBorderPainted(false);
        levelBar.setStringPainted(false);
        levelBar.setPreferredSize(new Dimension(120, 6));
        pointBars.put(field, levelBar);

        JPanel middle = new JPanel(new BorderLayout(6, 0));
        middle.setOpaque(false);
        middle.add(valueLabel, BorderLayout.WEST);
        JPanel barHolder = new JPanel(new BorderLayout());
        barHolder.setOpaque(false);
        barHolder.setBorder(Theme.pad(9, 0, 9, 8));
        barHolder.add(levelBar, BorderLayout.CENTER);
        middle.add(barHolder, BorderLayout.CENTER);

        JButton minus = Theme.miniButton("−");
        JButton plus = Theme.miniButton("+");
        minus.addActionListener(e -> change(field, -1));
        plus.addActionListener(e -> change(field, 1));

        JPanel stepper = new JPanel();
        stepper.setOpaque(false);
        stepper.setLayout(new BoxLayout(stepper, BoxLayout.X_AXIS));
        stepper.add(minus);
        stepper.add(Box.createHorizontalStrut(6));
        stepper.add(plus);

        row.add(nameLabel, BorderLayout.WEST);
        row.add(middle, BorderLayout.CENTER);
        row.add(stepper, BorderLayout.EAST);
        return row;
    }

    /** 右卡片：身份选择。 */
    private JPanel buildRoleCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        Theme.card(card);

        card.add(Theme.sectionTitle("二、身份"));
        card.add(Theme.hint("身份会带来任务，也会带来责任"));
        card.add(Box.createVerticalStrut(14));

        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < ROLE_IDS.length; i++) {
            JRadioButton rb = new JRadioButton(ROLE_TEXTS[i]);
            rb.setFont(Theme.BODY);
            rb.setForeground(Theme.TEXT);
            rb.setOpaque(false);
            rb.setFocusPainted(false);
            rb.setAlignmentX(LEFT_ALIGNMENT);
            Theme.fillWidth(rb, 32);
            group.add(rb);
            roleButtons.put(ROLE_IDS[i], rb);
            card.add(rb);
            card.add(Box.createVerticalStrut(2));
        }
        roleButtons.get("none").setSelected(true);

        card.add(Box.createVerticalStrut(12));
        card.add(Theme.paragraph("TA 身份会多出 Recitation 备课任务，但周四晚上能拿到收入；"
                + "社团身份才会遇到社团活动和免费晚餐；"
                + "不担任职务，时间更自由，但也没有额外资源。", Theme.MUTED, Theme.SMALL, 4));

        card.add(Box.createVerticalGlue());
        return card;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        hintLabel = new JLabel(" ");
        hintLabel.setFont(Theme.SMALL);
        hintLabel.setForeground(Theme.BAD);

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));

        JButton back = Theme.button("返回主菜单");
        back.setMaximumSize(new Dimension(120, 36));
        back.setPreferredSize(new Dimension(120, 36));
        back.addActionListener(e -> frame.showMenu());

        JButton start = Theme.primaryButton("开始第七周");
        start.setMaximumSize(new Dimension(150, 40));
        start.setPreferredSize(new Dimension(150, 40));
        start.addActionListener(e -> tryStart());

        buttons.add(back);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(start);

        footer.add(hintLabel, BorderLayout.WEST);
        footer.add(buttons, BorderLayout.EAST);
        return footer;
    }

    /** 改一个属性点（1~5 之间）。 */
    private void change(String field, int delta) {
        int v = points.get(field).intValue() + delta;
        if (v < Attributes.MIN_POINT) {
            v = Attributes.MIN_POINT;
        }
        if (v > Attributes.MAX_POINT) {
            v = Attributes.MAX_POINT;
        }
        points.put(field, Integer.valueOf(v));
        pointLabels.get(field).setText("" + v);
        pointBars.get(field).setValue(v);
        refreshBudget();
    }

    /** 刷新“已用点数”，超预算时变红。 */
    private void refreshBudget() {
        int total = 0;
        for (int i = 0; i < FIELDS.length; i++) {
            total = total + points.get(FIELDS[i]).intValue();
        }
        budgetLabel.setText("已使用点数：" + total + " / " + Attributes.TOTAL_BUDGET);
        budgetLabel.setForeground(total > Attributes.TOTAL_BUDGET ? Theme.BAD : Theme.OK);
    }

    /** 校验预算后交给 MainFrame 开局。 */
    private void tryStart() {
        Attributes attributes = new Attributes();
        for (int i = 0; i < FIELDS.length; i++) {
            attributes.set(FIELDS[i], points.get(FIELDS[i]).intValue());
        }
        if (!attributes.isValid()) {
            hintLabel.setText("属性点超出预算：总计不能超过 " + Attributes.TOTAL_BUDGET + " 点");
            return;
        }
        String roleId = "none";
        for (int i = 0; i < ROLE_IDS.length; i++) {
            if (roleButtons.get(ROLE_IDS[i]).isSelected()) {
                roleId = ROLE_IDS[i];
            }
        }
        hintLabel.setText(" ");
        frame.startGame(attributes, roleId);
    }
}
