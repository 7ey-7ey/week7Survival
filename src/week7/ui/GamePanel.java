package week7.ui;

import week7.engine.GameEngine;
import week7.model.EventDefinition;
import week7.model.Option;
import week7.model.Task;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Stack;

/**
 * GamePanel —— 游戏主界面，也是唯一“一直显示”的页面。
 *
 * ================== 视觉分区（和设计文档 01 §8 的草图对应） ==================
 *
 *  ┌────────────────────────────────────────────────────────────────┐
 *  │ 第 4 天 · 周一 12/07 · 13:10      下一安排：13:15 CS201 Lecture │
 *  │ 学业 68 ▓▓▓▓▓░░  压力 35 ▓▓░░░  精力 65 …（六项横排）           │
 *  ├──────────────────────┬─────────────────────────────────────────┤
 *  │ Todo List            │ CS201 Lecture                           │
 *  │ ┌──────────────────┐ │ 13:15，讲座开始了……                      │
 *  │ │ Final Project 60%│ │                                         │
 *  │ └──────────────────┘ │ [ 认真听课 ]                             │
 *  │ 自由行动              │ [ 低头刷手机 ]                          │
 *  │ [睡觉][吃饭]          ├─────────────────────────────────────────┤
 *  │                      │ 最近发生                                 │
 *  └──────────────────────┴─────────────────────────────────────────┘
 *
 * ================== 这一层最重要的一条纪律 ==================
 * 界面只“读”引擎、只“叫”引擎做事，绝不自己改数值。
 * 每次点击后统一调用 refreshAll() 重新读一遍状态，
 * 就不会出现“界面显示 60、实际 80”这种最难查的 bug。
 */
public class GamePanel extends JPanel {

    // 左右两栏的比例：左栏固定宽度，右栏自适应（窗口拉大时只有右栏变宽）
    private static final int LEFT_WIDTH = 340;

    private MainFrame frame;

    // 顶部
    private JLabel timeLabel;
    private JLabel nextLabel;
    private StatBar academicBar;
    private StatBar stressBar;
    private StatBar energyBar;
    private StatBar lifeBar;
    private StatBar healthBar;
    private StatBar moneyBar;

    // 左栏
    private JPanel todoPanel;
    private JPanel actionPanel;
    private final ArrayList<JButton> taskButtons = new ArrayList<JButton>();
    private final ArrayList<JButton> actionButtons = new ArrayList<JButton>();

    // 右栏
    private JLabel eventTitle;
    private JLabel eventSubtitle;
    private JTextArea eventBody;
    private JPanel optionPanel;
    private final ArrayList<JButton> optionButtons = new ArrayList<JButton>();
    private JTextArea historyArea;
    private JTextArea upcomingArea;

    public GamePanel(MainFrame frame) {
        this.frame = frame;
        Theme.pagePadding(this);
        setLayout(new BorderLayout(0, 14));

        add(buildTop(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
    }

    // =====================================================================
    //  顶部：时间 + 下一安排 + 六项数值
    // =====================================================================
    private JPanel buildTop() {
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        // 第一行：左边时间，右边下一安排
        JPanel line1 = new JPanel(new BorderLayout());
        line1.setOpaque(false);
        Theme.fillWidth(line1, 26);

        timeLabel = new JLabel("第 1 天");
        timeLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 17));
        timeLabel.setForeground(Theme.TEXT);

        nextLabel = new JLabel("下一安排：—");
        nextLabel.setFont(Theme.SMALL);
        nextLabel.setForeground(Theme.MUTED);
        nextLabel.setHorizontalAlignment(JLabel.RIGHT);

        line1.add(timeLabel, BorderLayout.WEST);
        line1.add(nextLabel, BorderLayout.EAST);

        // 第二行：六项数值，等宽六格
        JPanel stats = new JPanel(new GridLayout(1, 6, 22, 0));
        stats.setOpaque(false);
        Theme.fillWidth(stats, 34);
        academicBar = new StatBar("学业", Theme.ACCENT, false);
        stressBar = new StatBar("压力", Theme.BAD, false);
        energyBar = new StatBar("精力", Theme.OK, false);
        lifeBar = new StatBar("生活", new Color(0x8E, 0x6C, 0xB8), false);
        healthBar = new StatBar("健康", new Color(0x39, 0x8E, 0x92), false);
        moneyBar = new StatBar("金钱", Theme.WARN, true);
        stats.add(academicBar);
        stats.add(stressBar);
        stats.add(energyBar);
        stats.add(lifeBar);
        stats.add(healthBar);
        stats.add(moneyBar);

        top.add(line1);
        top.add(Box.createVerticalStrut(6));
        top.add(stats);
        return top;
    }

    // =====================================================================
    //  中间：左栏（Todo + 自由行动） / 右栏（事件 + 最近发生）
    // =====================================================================
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(14, 0));
        center.setOpaque(false);
        center.add(buildLeftColumn(), BorderLayout.WEST);
        center.add(buildRightColumn(), BorderLayout.CENTER);
        return center;
    }

    private JPanel buildLeftColumn() {
        // 上面：Todo List（会滚动）；下面：自由行动（固定在卡片底部）。
        // 任务少的时候，空白落在中间的滚动区里，行动按钮不会被顶到半空中。
        /*
         * 左栏底色用浅一点的颜色（CARD_ALT），任务卡本身是白的。
         * 这样“卡片”和“列表区域”在一眼上就能分开；
         * 任务少的时候，多出来的空白也像是“列表还有位置”，不会显得界面空掉了。
         */
        todoPanel = new JPanel();
        todoPanel.setLayout(new BoxLayout(todoPanel, BoxLayout.Y_AXIS));
        todoPanel.setBackground(Theme.CARD_ALT);
        todoPanel.setBorder(Theme.pad(4, 4, 4, 4));

        JScrollPane scroll = new JScrollPane(todoPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setBackground(Theme.CARD_ALT);
        scroll.getViewport().setBackground(Theme.CARD_ALT);

        actionPanel = new JPanel(new GridLayout(0, 2, 6, 6));
        actionPanel.setOpaque(false);
        actionPanel.setBorder(Theme.pad(10, 4, 4, 4));

        JLabel actionTitle = new JLabel("自由行动");
        actionTitle.setFont(new Font("Microsoft YaHei", Font.BOLD, 12));
        actionTitle.setForeground(Theme.MUTED);
        actionTitle.setBorder(Theme.pad(0, 4, 2, 4));

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(actionTitle, BorderLayout.NORTH);
        south.add(actionPanel, BorderLayout.CENTER);

        JPanel column = new JPanel(new BorderLayout(0, 6));
        column.setBackground(Theme.CARD);
        column.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                Theme.pad(8, 8, 8, 8)));
        column.setPreferredSize(new Dimension(LEFT_WIDTH, 100));
        column.add(scroll, BorderLayout.CENTER);
        column.add(south, BorderLayout.SOUTH);
        return column;
    }

    private JPanel buildRightColumn() {
        JPanel right = new JPanel(new BorderLayout(0, 12));
        right.setOpaque(false);

        /*
         * 版面分配（参考设计文档里“像 Galgame 的文字界面”这个要求）：
         *  - 上方：事件卡占满剩余高度，文字从顶部开始排，选项固定在卡片底部；
         *  - 下方：130px 的两栏（接下来的安排 / 最近发生）。
         *
         * 选项放底部是刻意的：文字多时正文向下长，选项始终在同一个位置，
         * 玩家不会因为“这次描述长一点”就找不到按钮。
         */
        right.add(buildEventCard(), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 12, 0));
        bottom.setOpaque(false);
        // 150px 大约能放 4 行“接下来的安排”和 5 行历史，正好是常用的信息量
        bottom.setPreferredSize(new Dimension(100, 150));
        bottom.add(buildUpcomingCard());
        bottom.add(buildHistoryCard());
        right.add(bottom, BorderLayout.SOUTH);
        return right;
    }

    /** “接下来”：最近几条固定安排，让玩家随时知道后面被什么占住。 */
    private JPanel buildUpcomingCard() {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                Theme.pad(8, 12, 8, 12)));

        JLabel title = new JLabel("接下来的安排");
        title.setFont(new Font("Microsoft YaHei", Font.BOLD, 12));
        title.setForeground(Theme.MUTED);

        upcomingArea = new JTextArea();
        upcomingArea.setEditable(false);
        upcomingArea.setFont(Theme.SMALL);
        upcomingArea.setForeground(Theme.TEXT);
        upcomingArea.setBackground(Theme.CARD);
        upcomingArea.setLineWrap(true);
        upcomingArea.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(upcomingArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.CARD);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        card.add(title, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    /** 事件卡片：标题 / 正文（可滚动）/ 选项按钮。 */
    private JPanel buildEventCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        Theme.card(card);

        // 标题区
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        eventTitle = new JLabel("自由时间");
        eventTitle.setFont(new Font("Microsoft YaHei", Font.BOLD, 18));
        eventTitle.setForeground(Theme.TEXT);
        eventTitle.setAlignmentX(LEFT_ALIGNMENT);
        // 允许横向撑满：否则 JLabel 会保持第一段短标题（“自由时间”）算出来的宽度，
        // 换成“Simulation Day 1：研究展示准备”这种长标题时就被截成 “Simul...”
        eventTitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        eventTitle.setPreferredSize(new Dimension(400, 28));
        eventSubtitle = new JLabel(" ");
        eventSubtitle.setFont(Theme.SMALL);
        eventSubtitle.setForeground(Theme.MUTED);
        eventSubtitle.setAlignmentX(LEFT_ALIGNMENT);
        eventSubtitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        head.add(eventTitle);
        head.add(Box.createVerticalStrut(4));
        head.add(eventSubtitle);

        // 正文
        eventBody = new JTextArea();
        eventBody.setEditable(false);
        eventBody.setLineWrap(true);
        eventBody.setWrapStyleWord(true);
        eventBody.setFont(Theme.BODY);
        eventBody.setForeground(Theme.TEXT);
        /*
         * 正文区给一点浅灰底：文字短的时候留白落在“文本框”里，
         * 一眼就知道那是等着被填满的叙述区，而不是界面漏画了什么。
         */
        eventBody.setBackground(Theme.CARD_ALT);
        eventBody.setBorder(Theme.pad(10, 12, 10, 12));
        eventBody.setRows(6);

        JScrollPane bodyScroll = new JScrollPane(eventBody);
        bodyScroll.setBorder(BorderFactory.createEmptyBorder());
        bodyScroll.setBackground(Theme.CARD_ALT);
        bodyScroll.getViewport().setBackground(Theme.CARD_ALT);
        bodyScroll.getVerticalScrollBar().setUnitIncrement(16);

        // 选项
        optionPanel = new JPanel();
        optionPanel.setOpaque(false);
        optionPanel.setLayout(new BoxLayout(optionPanel, BoxLayout.Y_AXIS));
        optionPanel.setBorder(Theme.pad(6, 0, 0, 0));

        /*
         * 正文与选项要“挨着”：如果把选项放在卡片最底部的 SOUTH，
         * 卡片一旦被窗口拉高，按钮就会飘到很远的下方，和上面的文字脱节。
         * 所以用一个纵向 BoxLayout 的中间面板，先放正文（给一个高度上限），
         * 紧接着放选项，剩下的空白沉到卡片底部。
         */
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        bodyScroll.setAlignmentX(LEFT_ALIGNMENT);
        bodyScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        bodyScroll.setPreferredSize(new Dimension(100, 220));
        optionPanel.setAlignmentX(LEFT_ALIGNMENT);
        body.add(bodyScroll);

        // 选项区：上面加一条浅色分隔线，让“文字”和“按钮”看起来是两个区
        optionPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                Theme.pad(10, 0, 0, 0)));

        card.add(head, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(optionPanel, BorderLayout.SOUTH);
        return card;
    }

    /** 右下角“最近发生”。 */
    private JPanel buildHistoryCard() {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                Theme.pad(8, 12, 8, 12)));
        JLabel title = new JLabel("最近发生");
        title.setFont(new Font("Microsoft YaHei", Font.BOLD, 12));
        title.setForeground(Theme.MUTED);

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(Theme.SMALL);
        historyArea.setForeground(Theme.MUTED);
        historyArea.setBackground(Theme.CARD);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);
        historyArea.setRows(4);

        JScrollPane scroll = new JScrollPane(historyArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.CARD);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        card.add(title, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // =====================================================================
    //  刷新（每次玩家操作后调用一次）
    // =====================================================================
    public void refreshAll() {
        GameEngine engine = frame.getEngine();
        if (engine.getPhase() == GameEngine.PHASE_ENDED) {
            frame.showEnding();
            return;
        }
        week7.model.GameState state = engine.getState();

        timeLabel.setText(engine.getTimeText());
        nextLabel.setText("下一安排：" + engine.getNextScheduleText());

        academicBar.updateValue(state.stats.getAcademic());
        stressBar.updateValue(state.stats.getStress());
        energyBar.updateValue(state.stats.getEnergy());
        lifeBar.updateValue(state.stats.getLife());
        healthBar.updateValue(state.stats.getHealth());
        moneyBar.updateMoney(state.stats.getMoney());

        refreshTodo(engine);
        refreshEvent(engine);
        refreshHistory(state);

        // “接下来”：最多列 4 条，超出的靠滚动
        StringBuilder up = new StringBuilder();
        ArrayList<String> items = engine.getUpcomingSchedule(4);
        if (items.isEmpty()) {
            up.append("本周没有更多固定安排了");
        } else {
            for (int i = 0; i < items.size(); i++) {
                up.append(items.get(i)).append('\n');
            }
        }
        upcomingArea.setText(up.toString());
        upcomingArea.setCaretPosition(0);

        /*
         * 文字变化不会自动触发重新布局：
         * 标题从“自由时间”变成“Simulation Day 1：研究展示准备”之后，
         * 如果不再排一次版，JLabel 还用旧宽度，长标题就被截断成 “Simul...”。
         * 每次刷新最后统一 revalidate + repaint，界面才是“所见即所得”。
         */
        revalidate();
        repaint();
    }

    /** 重建左栏。 */
    private void refreshTodo(GameEngine engine) {
        taskButtons.clear();
        actionButtons.clear();
        todoPanel.removeAll();

        JLabel todoTitle = new JLabel("Todo List");
        todoTitle.setFont(new Font("Microsoft YaHei", Font.BOLD, 12));
        todoTitle.setForeground(Theme.MUTED);
        todoTitle.setAlignmentX(LEFT_ALIGNMENT);
        todoTitle.setBorder(Theme.pad(6, 6, 6, 6));
        todoPanel.add(todoTitle);

        ArrayList<Task> tasks = engine.visibleTasks();
        for (int i = 0; i < tasks.size(); i++) {
            todoPanel.add(buildTaskCard(tasks.get(i), engine));
            todoPanel.add(Box.createVerticalStrut(6));
        }
        if (tasks.isEmpty()) {
            JLabel empty = new JLabel("（现在没有待办任务）");
            empty.setFont(Theme.SMALL);
            empty.setForeground(Theme.MUTED);
            empty.setAlignmentX(LEFT_ALIGNMENT);
            empty.setBorder(Theme.pad(2, 8, 8, 8));
            todoPanel.add(empty);
        } else if (tasks.size() < 4) {
            // 任务少的时候左栏会空一块，用一句说明把它填上，
            // 顺便告诉玩家“任务不是一开始就全给你”的规则
            JLabel tip = new JLabel("任务会随着上课、事件和身份逐渐出现");
            tip.setFont(Theme.TINY);
            // 用 Theme.MUTED 而不是更浅的灰：对比度算下来要 ≥ 4.5:1 才看得清
            tip.setForeground(Theme.MUTED);
            tip.setAlignmentX(LEFT_ALIGNMENT);
            tip.setBorder(Theme.pad(10, 10, 0, 8));
            todoPanel.add(tip);
        }

        // 自由行动区单独一块（固定在左栏底部），每次刷新按当前状态重建
        actionPanel.removeAll();
        actionButtons.clear();
        ArrayList<EventDefinition> actions = engine.freeActions();
        for (int i = 0; i < actions.size(); i++) {
            final EventDefinition action = actions.get(i);
            JButton b = Theme.button(action.getName());
            b.setFont(Theme.SMALL);
            b.setPreferredSize(new Dimension(120, 30));
            // 只有自由时间才能做别的事；事件处理中把按钮禁掉，防止“同时做两件事”
            b.setEnabled(engine.getPhase() == GameEngine.PHASE_FREE);
            b.addActionListener(e -> {
                frame.getEngine().selectAction(action.getId());
                refreshAll();
            });
            actionButtons.add(b);
            actionPanel.add(b);
        }
        actionPanel.revalidate();
        actionPanel.repaint();

        todoPanel.revalidate();
        todoPanel.repaint();
    }

    /** 一张任务卡片：任务名 + 状态行 + 进度条 + 质量条。 */
    private JPanel buildTaskCard(Task task, GameEngine engine) {
        boolean canClick = engine.getPhase() == GameEngine.PHASE_FREE && task.canWork();

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(canClick ? Theme.BORDER : new Color(0xEE, 0xEC, 0xE6)),
                Theme.pad(8, 10, 8, 10)));
        card.setAlignmentX(LEFT_ALIGNMENT);
        // 高度按内容算：上下内边距 16 + 任务名 24 + 2 + 状态行 15 + 5 + 条 5 + 3 + 条 5 = 75，
        // 留 5px 余量防止字体替换后按钮被压扁（压到 19px 就不好点了）
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        card.setPreferredSize(new Dimension(280, 84));

        JButton name = new JButton(task.getName());
        name.setFont(Theme.BODY);
        name.setForeground(canClick ? Theme.TEXT : Theme.MUTED);
        name.setBackground(canClick ? Theme.CARD : Theme.CARD_ALT);
        name.setOpaque(true);
        name.setFocusPainted(false);
        name.setHorizontalAlignment(JButton.LEFT);
        name.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        name.setAlignmentX(LEFT_ALIGNMENT);
        name.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        name.setPreferredSize(new Dimension(200, 24));
        name.setEnabled(canClick);
        if (canClick) {
            name.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        }
        name.addActionListener(e -> {
            engine.selectTask(task.getId());
            refreshAll();
        });
        taskButtons.add(name);

        JLabel status = new JLabel("进度 " + task.getProgress() + "%　质量 "
                + task.getQuality() + "%　·　" + task.statusText());
        status.setFont(Theme.TINY);
        status.setForeground(canClick ? Theme.ACCENT : Theme.MUTED);
        status.setAlignmentX(LEFT_ALIGNMENT);

        JProgressBar progress = thinBar(task.getProgress(), Theme.ACCENT);
        JProgressBar quality = thinBar(task.getQuality(), Theme.OK);

        card.add(name);
        card.add(Box.createVerticalStrut(2));
        card.add(status);
        card.add(Box.createVerticalStrut(5));
        card.add(progress);
        card.add(Box.createVerticalStrut(3));
        card.add(quality);
        return card;
    }

    private JProgressBar thinBar(int value, Color color) {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(value);
        bar.setForeground(color);
        bar.setBackground(Theme.TRACK);
        bar.setBorderPainted(false);
        bar.setStringPainted(false);
        bar.setPreferredSize(new Dimension(100, 5));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 5));
        bar.setAlignmentX(LEFT_ALIGNMENT);
        return bar;
    }

    /** 右栏：事件标题、正文与按钮。 */
    private void refreshEvent(GameEngine engine) {
        eventTitle.setText(engine.getEventTitle() == null ? "自由时间" : engine.getEventTitle());
        eventBody.setText(engine.getEventBody() == null ? "" : engine.getEventBody());
        eventBody.setCaretPosition(0);

        if (engine.getPhase() == GameEngine.PHASE_OPTION) {
            eventSubtitle.setText("请选择一个做法（结果不完全可控）");
        } else if (engine.getPhase() == GameEngine.PHASE_RESULT) {
            eventSubtitle.setText("这是刚才发生的事情");
        } else {
            eventSubtitle.setText("自由时间：点左边的任务继续准备，或做点别的事");
        }

        optionPanel.removeAll();
        optionButtons.clear();

        if (engine.getPhase() == GameEngine.PHASE_OPTION) {
            ArrayList<Option> options = engine.visibleOptions();
            for (int i = 0; i < options.size(); i++) {
                final int index = i;
                JButton b = Theme.optionButton(options.get(i).getText());
                b.addActionListener(e -> {
                    engine.selectOption(index);
                    refreshAll();
                });
                optionButtons.add(b);
                optionPanel.add(b);
                optionPanel.add(Box.createVerticalStrut(8));
            }
        } else if (engine.getPhase() == GameEngine.PHASE_RESULT) {
            JButton cont = Theme.primaryButton("继续");
            cont.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            cont.setPreferredSize(new Dimension(160, 40));
            cont.addActionListener(e -> {
                engine.continueAfterResult();
                refreshAll();
            });
            optionButtons.add(cont);
            optionPanel.add(cont);
        }
        optionPanel.revalidate();
        optionPanel.repaint();
    }

    /** 右下角历史。 */
    private void refreshHistory(week7.model.GameState state) {
        StringBuilder sb = new StringBuilder();
        Stack<String> history = state.history;
        int shown = 0;
        for (int i = history.size() - 1; i >= 0 && shown < 6; i--) {
            sb.append(history.get(i)).append('\n');
            shown++;
        }
        historyArea.setText(sb.toString());
        historyArea.setCaretPosition(0);
    }

    // ---------- 给自动冒烟测试用（返回界面上真实的按钮，不是另造一套） ----------
    public ArrayList<JButton> getTaskButtons() { return taskButtons; }
    public ArrayList<JButton> getActionButtons() { return actionButtons; }
    public ArrayList<JButton> getOptionButtons() { return optionButtons; }
}
