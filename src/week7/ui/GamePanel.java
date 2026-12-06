package week7.ui;

import week7.engine.GameEngine;
import week7.model.Event;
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
import java.awt.GridLayout;
import java.util.ArrayList;

/** 游戏主界面：顶部数值，左边 Todo，中间事件，右边安排与最近发生。 */
public class GamePanel extends JPanel {
    private final MainFrame frame;

    private final JLabel timeLabel = new JLabel();
    private final JLabel nextLabel = new JLabel();
    private final JLabel[] statLabels = new JLabel[6];
    private final JProgressBar[] statBars = new JProgressBar[6];
    private static final String[] STAT_NAMES = {"学业", "压力", "精力", "生活", "健康", "金钱"};
    private static final Color[] STAT_COLORS = {UI.ACCENT, UI.BAD, UI.OK,
            new Color(0x8E, 0x6C, 0xB8), new Color(0x39, 0x8E, 0x92), new Color(0xC9, 0x8A, 0x3B)};

    private final JPanel todoPanel = new JPanel();
    private final JPanel actionPanel = new JPanel(new GridLayout(0, 2, 6, 6));
    private final JLabel eventTitle = new JLabel("自由时间");
    private final JLabel eventSub = new JLabel(" ");
    private final JTextArea eventBody = new JTextArea();
    private final JPanel optionPanel = new JPanel();
    private final JTextArea upcomingArea = new JTextArea();
    private final JTextArea historyArea = new JTextArea();

    public GamePanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 12));
        setBackground(UI.BG);
        setBorder(UI.pad(16, 20, 16, 20));
        add(top(), BorderLayout.NORTH);
        add(left(), BorderLayout.WEST);
        add(center(), BorderLayout.CENTER);
        add(right(), BorderLayout.EAST);
    }

    // ---------------------------------------------------------------- 布局

    private JPanel top() {
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel line = new JPanel(new BorderLayout());
        line.setOpaque(false);
        timeLabel.setFont(UI.head());
        timeLabel.setForeground(UI.TEXT);
        nextLabel.setFont(UI.small());
        nextLabel.setForeground(UI.MUTED);
        line.add(timeLabel, BorderLayout.WEST);
        line.add(nextLabel, BorderLayout.EAST);

        JPanel stats = new JPanel(new GridLayout(1, 6, 16, 0));
        stats.setOpaque(false);
        for (int i = 0; i < 6; i++) {
            JPanel cell = new JPanel();
            cell.setOpaque(false);
            cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
            statLabels[i] = new JLabel(STAT_NAMES[i] + " 0");
            statLabels[i].setFont(UI.small());
            statLabels[i].setForeground(UI.MUTED);
            statBars[i] = new JProgressBar(0, 100);
            statBars[i].setForeground(STAT_COLORS[i]);
            statBars[i].setBackground(new Color(0xE9, 0xE6, 0xDF));
            statBars[i].setBorderPainted(false);
            statBars[i].setPreferredSize(new Dimension(100, 6));
            statBars[i].setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
            cell.add(statLabels[i]);
            cell.add(Box.createVerticalStrut(2));
            cell.add(statBars[i]);
            stats.add(cell);
        }
        top.add(line);
        top.add(Box.createVerticalStrut(8));
        top.add(stats);
        return top;
    }

    private JPanel left() {
        JPanel column = new JPanel(new BorderLayout(0, 6));
        column.setOpaque(false);
        column.setPreferredSize(new Dimension(320, 100));

        todoPanel.setLayout(new BoxLayout(todoPanel, BoxLayout.Y_AXIS));
        todoPanel.setBackground(UI.CARD);
        JScrollPane scroll = new JScrollPane(todoPanel);
        scroll.setBorder(BorderFactory.createLineBorder(UI.BORDER));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        JLabel t = new JLabel("自由行动");
        t.setFont(UI.small());
        t.setForeground(UI.MUTED);
        actionPanel.setOpaque(false);
        actions.add(t, BorderLayout.NORTH);
        actions.add(actionPanel, BorderLayout.CENTER);

        column.add(scroll, BorderLayout.CENTER);
        column.add(actions, BorderLayout.SOUTH);
        return column;
    }

    private JPanel center() {
        JPanel card = UI.card();
        card.setLayout(new BorderLayout(0, 8));
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        eventTitle.setFont(UI.font(java.awt.Font.BOLD, 18));
        eventTitle.setForeground(UI.TEXT);
        eventSub.setFont(UI.small());
        eventSub.setForeground(UI.MUTED);
        head.add(eventTitle);
        head.add(Box.createVerticalStrut(2));
        head.add(eventSub);

        eventBody.setEditable(false);
        eventBody.setLineWrap(true);
        eventBody.setWrapStyleWord(true);
        eventBody.setFont(UI.body());
        eventBody.setForeground(UI.TEXT);
        eventBody.setBackground(UI.CARD);
        eventBody.setBorder(UI.pad(8, 4, 8, 4));
        JScrollPane bodyScroll = new JScrollPane(eventBody);
        bodyScroll.setBorder(BorderFactory.createEmptyBorder());
        bodyScroll.getVerticalScrollBar().setUnitIncrement(16);

        optionPanel.setOpaque(false);
        optionPanel.setLayout(new BoxLayout(optionPanel, BoxLayout.Y_AXIS));

        card.add(head, BorderLayout.NORTH);
        card.add(bodyScroll, BorderLayout.CENTER);
        card.add(optionPanel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel right() {
        JPanel column = new JPanel(new GridLayout(2, 1, 0, 8));
        column.setOpaque(false);
        column.setPreferredSize(new Dimension(260, 100));
        column.add(textCard("接下来的安排", upcomingArea, false));
        column.add(textCard("最近发生", historyArea, true));
        return column;
    }

    private JPanel textCard(String title, JTextArea area, boolean muted) {
        JPanel card = UI.card();
        card.setLayout(new BorderLayout(0, 4));
        JLabel t = new JLabel(title);
        t.setFont(UI.small());
        t.setForeground(UI.MUTED);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(UI.small());
        area.setForeground(muted ? UI.MUTED : UI.TEXT);
        area.setBackground(UI.CARD);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        card.add(t, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // ---------------------------------------------------------------- 刷新

    public void refreshAll() {
        GameEngine engine = frame.engine();
        if (engine.phase() == GameEngine.ENDED) {
            frame.showEnding();
            return;
        }
        timeLabel.setText(engine.timeText());
        nextLabel.setText("下一安排：" + engine.nextText());

        int[] values = {engine.state().stats.academic, engine.state().stats.stress, engine.state().stats.energy,
                engine.state().stats.life, engine.state().stats.health, engine.state().stats.money};
        for (int i = 0; i < 6; i++) {
            if (i == 5) {
                statLabels[i].setText("金钱 ¥" + values[i]);
                statBars[i].setValue(Math.min(100, values[i] / 5));
            } else {
                statLabels[i].setText(STAT_NAMES[i] + " " + values[i]);
                statBars[i].setValue(values[i]);
            }
        }

        refreshTodo(engine);
        refreshEvent(engine);
        refreshSide(engine);
        revalidate();
        repaint();
    }

    private void refreshTodo(GameEngine engine) {
        todoPanel.removeAll();
        JLabel t = new JLabel("Todo List");
        t.setFont(UI.small());
        t.setForeground(UI.MUTED);
        t.setBorder(UI.pad(6, 8, 4, 8));
        todoPanel.add(t);
        for (Task task : engine.tasks()) todoPanel.add(taskCard(engine, task));
        if (engine.tasks().isEmpty()) {
            JLabel empty = new JLabel("（现在没有待办任务）");
            empty.setFont(UI.small());
            empty.setForeground(UI.MUTED);
            empty.setBorder(UI.pad(4, 8, 8, 8));
            todoPanel.add(empty);
        }
        todoPanel.revalidate();
        todoPanel.repaint();

        actionPanel.removeAll();
        for (Event action : engine.actions()) {
            JButton b = UI.button(action.name);
            b.setFont(UI.small());
            b.setEnabled(engine.phase() == GameEngine.FREE);
            b.addActionListener(e -> {
                engine.selectAction(action.id);
                refreshAll();
            });
            actionPanel.add(b);
        }
        actionPanel.revalidate();
        actionPanel.repaint();
    }

    private JPanel taskCard(GameEngine engine, Task task) {
        boolean clickable = engine.phase() == GameEngine.FREE && task.canWork();
        JPanel card = new JPanel();
        card.setOpaque(true);
        card.setBackground(UI.CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UI.BORDER), UI.pad(6, 8, 6, 8)));

        JButton name = new JButton(task.name);
        name.setFont(UI.body());
        name.setHorizontalAlignment(JButton.LEFT);
        name.setBorder(BorderFactory.createEmptyBorder());
        name.setBackground(UI.CARD);
        name.setForeground(clickable ? UI.TEXT : UI.MUTED);
        name.setEnabled(clickable);
        name.addActionListener(e -> {
            engine.selectTask(task.id);
            refreshAll();
        });
        JLabel info = new JLabel("进度 " + task.progress + "%　质量 " + task.quality + "%　·　" + task.statusText());
        info.setFont(UI.small());
        info.setForeground(clickable ? UI.ACCENT : UI.MUTED);

        card.add(name);
        card.add(info);
        card.add(bar(task.progress, UI.ACCENT));
        card.add(bar(task.quality, UI.OK));
        return card;
    }

    private JProgressBar bar(int value, Color color) {
        JProgressBar b = new JProgressBar(0, 100);
        b.setValue(value);
        b.setForeground(color);
        b.setBackground(new Color(0xEC, 0xE9, 0xE2));
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(100, 4));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 4));
        return b;
    }

    private void refreshEvent(GameEngine engine) {
        eventTitle.setText(engine.title());
        eventBody.setText(engine.body());
        eventBody.setCaretPosition(0);
        if (engine.phase() == GameEngine.OPTION) eventSub.setText("请选择一个做法（结果不完全可控）");
        else if (engine.phase() == GameEngine.RESULT) eventSub.setText("这是刚才发生的事情");
        else if (engine.phase() == GameEngine.INTRO) eventSub.setText("这是你开局时的状态，看完点下面的按钮开始");
        else eventSub.setText("自由时间：点左边的任务，或者做点别的");

        optionPanel.removeAll();
        if (engine.phase() == GameEngine.OPTION) {
            ArrayList<Option> options = engine.visibleOptions();
            for (int i = 0; i < options.size(); i++) {
                final int index = i;
                JButton b = UI.button(options.get(i).text);
                b.setAlignmentX(LEFT_ALIGNMENT);
                b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
                b.addActionListener(e -> {
                    engine.selectOption(index);
                    refreshAll();
                });
                optionPanel.add(b);
                optionPanel.add(Box.createVerticalStrut(6));
            }
        } else if (engine.phase() == GameEngine.RESULT || engine.phase() == GameEngine.INTRO) {
            JButton cont = UI.primary(engine.phase() == GameEngine.INTRO ? "开始" : "继续");
            cont.setAlignmentX(LEFT_ALIGNMENT);
            cont.setMaximumSize(new Dimension(160, 38));
            cont.addActionListener(e -> {
                engine.continueAfterResult();
                refreshAll();
            });
            optionPanel.add(cont);
        }
        optionPanel.revalidate();
        optionPanel.repaint();
    }

    private void refreshSide(GameEngine engine) {
        StringBuilder up = new StringBuilder();
        for (String s : engine.upcoming(5)) up.append(s).append('\n');
        upcomingArea.setText(up.length() == 0 ? "本周没有更多固定安排" : up.toString());
        upcomingArea.setCaretPosition(0);

        StringBuilder hist = new StringBuilder();
        ArrayList<String> h = engine.state().history;
        for (int i = h.size() - 1; i >= 0 && hist.length() < 600; i--) hist.append(h.get(i)).append('\n');
        historyArea.setText(hist.toString());
        historyArea.setCaretPosition(0);
    }
}
