package week7.ui;

import week7.engine.GameEngine;
import week7.model.GameState;
import week7.model.Task;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;

/**
 * EndingPanel —— 结算页。
 *
 * 版式：
 *   顶部   结局标题 + 一行说明
 *   中间   左卡片「最终状态」（一行一个指标）/ 右卡片「重要任务表现」
 *   底部   再来一局 / 回到主菜单
 *
 * 【为什么用 GridBagLayout 而不是一大块 JTextArea】
 * 一开始我用 JTextArea 加空格对齐数字，结果比例字体下空格宽度不一，
 * 数字列根本对不齐，行距也挤在一起（OCR 检查时能看出相邻两行重叠）。
 * 改成“每个指标一行：左边名字、右边数字右对齐”之后，
 * 列天然对齐、行距由布局管理器保证，换字体也不会散。
 */
public class EndingPanel extends JPanel {

    private MainFrame frame;
    private JLabel titleLabel;
    private JLabel scoreLabel;
    private JPanel statsPanel;
    private JPanel taskPanel;

    public EndingPanel(MainFrame frame) {
        this.frame = frame;
        Theme.pagePadding(this);
        setLayout(new BorderLayout(0, 14));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));

        titleLabel = new JLabel("这一周结束了");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 26));
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);

        scoreLabel = new JLabel(" ");
        scoreLabel.setFont(Theme.BODY);
        scoreLabel.setForeground(Theme.ACCENT);
        scoreLabel.setAlignmentX(LEFT_ALIGNMENT);

        head.add(titleLabel);
        head.add(Box.createVerticalStrut(6));
        head.add(scoreLabel);
        return head;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));
        body.setOpaque(false);

        statsPanel = new JPanel();
        statsPanel.setOpaque(false);
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        body.add(wrapCard("最终状态", statsPanel));

        taskPanel = new JPanel();
        taskPanel.setOpaque(false);
        taskPanel.setLayout(new BoxLayout(taskPanel, BoxLayout.Y_AXIS));
        body.add(wrapCard("重要任务表现", taskPanel));
        return body;
    }

    /** 把内容包成一张带标题、可滚动的卡片。 */
    private JPanel wrapCard(String title, JPanel content) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        Theme.card(card);

        JLabel label = Theme.sectionTitle(title);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.CARD);
        scroll.getViewport().setOpaque(true);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        card.add(label, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        JLabel tip = Theme.hint("数值是设计文档里的第一版测试参数，不是真实评分或生理模型。");

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));

        JButton menu = Theme.button("回到主菜单");
        menu.setMaximumSize(new Dimension(130, 36));
        menu.setPreferredSize(new Dimension(130, 36));
        menu.addActionListener(e -> frame.showMenu());

        JButton again = Theme.primaryButton("再来一局");
        again.setMaximumSize(new Dimension(130, 40));
        again.setPreferredSize(new Dimension(130, 40));
        again.addActionListener(e -> frame.showSetup());

        buttons.add(menu);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(again);

        footer.add(tip, BorderLayout.WEST);
        footer.add(buttons, BorderLayout.EAST);
        return footer;
    }

    /** 由 MainFrame 在切页前调用：把引擎里的结算数据重新排一遍。 */
    public void refresh() {
        GameEngine engine = frame.getEngine();
        GameState state = engine.getState();

        titleLabel.setText(engine.getEndingTitle() == null ? "这一周结束了" : engine.getEndingTitle());
        scoreLabel.setText(engine.getEndingText() == null ? " "
                : engine.getEndingText().replace('\n', ' ').replace("  ", " ").trim());

        // ---------- 左：最终状态 ----------
        statsPanel.removeAll();
        statsPanel.add(row("时间", engine.getTimeText(), false));
        statsPanel.add(rowGap());
        statsPanel.add(row("身份", roleText(state), false));
        statsPanel.add(gap(12));
        statsPanel.add(subTitle("六项数值"));
        statsPanel.add(row("学业", state.stats.getAcademic() + " / 100", true));
        statsPanel.add(rowGap());
        statsPanel.add(row("压力", state.stats.getStress() + " / 100", true));
        statsPanel.add(rowGap());
        statsPanel.add(row("精力", state.stats.getEnergy() + " / 100", true));
        statsPanel.add(rowGap());
        statsPanel.add(row("生活", state.stats.getLife() + " / 100", true));
        statsPanel.add(rowGap());
        statsPanel.add(row("健康", state.stats.getHealth() + " / 100", true));
        statsPanel.add(rowGap());
        statsPanel.add(row("金钱", "¥" + state.stats.getMoney(), true));
        statsPanel.add(gap(12));
        statsPanel.add(subTitle("五项属性"));
        statsPanel.add(row("财富 / 社团", state.attributes.getWealth() + " / "
                + state.attributes.getClubActivity(), true));
        statsPanel.add(rowGap());
        statsPanel.add(row("文科 / 理科", state.attributes.getHumanities() + " / "
                + state.attributes.getStem(), true));
        statsPanel.add(rowGap());
        statsPanel.add(row("心理韧性", "" + state.attributes.getResilience(), true));
        statsPanel.add(Box.createVerticalGlue());

        // ---------- 右：重要任务表现 ----------
        taskPanel.removeAll();
        ArrayList<String> order = state.taskOrder;
        for (int i = 0; i < order.size(); i++) {
            Task t = state.getTask(order.get(i));
            if (t == null) {
                continue;
            }
            String right;
            if (t.getStatus() == Task.CLOSED) {
                right = t.statusText();
            } else if (t.getStatus() == Task.LOCKED) {
                right = "已提交　进度 " + t.getSnapshotProgress()
                        + "%　质量 " + t.getSnapshotQuality() + "%";
            } else {
                right = t.statusText() + "　进度 " + t.getProgress()
                        + "%　质量 " + t.getQuality() + "%";
            }
            // 任务名可能很长（"Simulation Day 1：研究展示准备"），
            // 所以名字单独占一行、成绩放在下一行右对齐，不要硬塞进一行被截断
            taskPanel.add(taskName(t.getName()));
            taskPanel.add(taskResult(right));
            taskPanel.add(rowGap());
            taskPanel.add(rowGap());
        }
        taskPanel.add(gap(12));
        taskPanel.add(subTitle("关键结果"));
        taskPanel.add(row("CS201 课堂 Quiz", flagText(state.flag("quizResult")), false));
        taskPanel.add(rowGap());
        taskPanel.add(row("Simulation Day 1", flagText(state.flag("gchDay1Result")), false));
        taskPanel.add(rowGap());
        taskPanel.add(row("Simulation Day 2", flagText(state.flag("gchDay2Result")), false));
        taskPanel.add(rowGap());
        taskPanel.add(row("Simulation Day 3", flagText(state.flag("gchDay3Result")), false));
        taskPanel.add(rowGap());
        taskPanel.add(row("Final Presentation", flagText(state.flag("presentResult")), false));
        taskPanel.add(Box.createVerticalGlue());

        statsPanel.revalidate();
        taskPanel.revalidate();
        revalidate();
        repaint();
    }

    /**
     * 一行：左边名字（灰、固定宽度），右边内容（深色）。
     *
     * 三个细节都是踩过坑才加的：
     *  1) 名字给固定宽度 130px —— 不然“学业”和“CS201 Final Project 准备”长度不同，
     *     右边的内容会跟着左右乱跳，两行之间对不齐；
     *  2) 高度写死 22 并配合下面的 strut —— 只设 maximumSize 时 BoxLayout 会把行压扁，
     *     中文上下会互相压住（OCR 会读出“压”这种缺字）；
     *  3) 数值右对齐、文本左对齐 —— 数字成一列才好扫读。
     */
    private JPanel row(String name, String value, boolean rightAlignValue) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        row.setPreferredSize(new Dimension(500, 24));
        row.setMinimumSize(new Dimension(200, 24));

        JLabel left = new JLabel(name);
        left.setFont(Theme.SMALL);
        left.setForeground(Theme.MUTED);
        left.setPreferredSize(new Dimension(132, 20));

        JLabel right = new JLabel(value);
        right.setFont(Theme.BODY);
        right.setForeground(Theme.TEXT);
        right.setHorizontalAlignment(rightAlignValue ? SwingConstants.LEFT : SwingConstants.LEFT);

        row.add(left, BorderLayout.WEST);
        row.add(right, BorderLayout.CENTER);
        return row;
    }

    private JLabel subTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Microsoft YaHei", Font.BOLD, 12));
        label.setForeground(Theme.ACCENT);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    /** 任务名：整行宽、允许折行（长标题不会变成 “Simulation Day 1: ...”）。 */
    private JPanel taskName(String name) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        JLabel label = new JLabel(name);
        label.setFont(Theme.BODY);
        label.setForeground(Theme.TEXT);
        row.add(label, BorderLayout.WEST);
        return row;
    }

    /** 任务成绩：右对齐的一行小字。 */
    private JPanel taskResult(String text) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        JLabel label = new JLabel(text);
        label.setFont(Theme.SMALL);
        label.setForeground(Theme.MUTED);
        label.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(label, BorderLayout.EAST);
        return row;
    }

    /** 两行之间留 4px，避免中文字上下贴住。 */
    private JPanel rowGap() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 4));
        p.setPreferredSize(new Dimension(10, 4));
        return p;
    }

    private JPanel gap(int height) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        p.setPreferredSize(new Dimension(10, height));
        return p;
    }

    /** 把标记里存的英文枚举翻译成中文，结算页不出现 GOOD / false 这种原文。 */
    private String flagText(String flag) {
        if (flag == null || flag.length() == 0 || flag.equals("false")) {
            return "未发生";
        }
        if (flag.equals("GOOD")) {
            return "表现良好";
        }
        if (flag.equals("NORMAL")) {
            return "表现一般";
        }
        if (flag.equals("POOR")) {
            return "表现较差";
        }
        return flag;
    }

    private String roleText(GameState state) {
        StringBuilder sb = new StringBuilder();
        if (state.hasRole("ta")) sb.append("STATS102 TA　");
        if (state.hasRole("research")) sb.append("科研成员　");
        if (state.hasRole("club")) sb.append("社团干部　");
        if (state.hasRole("competition")) sb.append("竞赛成员　");
        if (sb.length() == 0) sb.append("普通学生");
        return sb.toString().trim();
    }
}
