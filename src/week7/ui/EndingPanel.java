package week7.ui;

import week7.engine.GameEngine;
import week7.model.GameState;
import week7.model.Task;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

/** 结算页：显示最终数值、任务状态和关键结果；Ending 文案留待后续填写。 */
public class EndingPanel extends JPanel {
    private final MainFrame frame;
    private final JLabel title = new JLabel("第七周结束了");
    private final JLabel sub = new JLabel(" ");
    private final JPanel stats = new JPanel();
    private final JPanel tasks = new JPanel();

    public EndingPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 12));
        setBackground(UI.BG);
        setBorder(UI.pad(28, 32, 24, 32));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        title.setFont(UI.title());
        title.setForeground(UI.TEXT);
        sub.setFont(UI.body());
        sub.setForeground(UI.MUTED);
        head.add(title);
        head.add(Box.createVerticalStrut(6));
        head.add(sub);
        add(head, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));
        body.setOpaque(false);
        stats.setLayout(new BoxLayout(stats, BoxLayout.Y_AXIS));
        stats.setBackground(UI.CARD);
        tasks.setLayout(new BoxLayout(tasks, BoxLayout.Y_AXIS));
        tasks.setBackground(UI.CARD);
        body.add(card("最终状态", stats));
        body.add(card("重要任务", tasks));
        add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel tip = new JLabel("数值是设计文档里的初版测试参数，不是真实评分或生理模型。");
        tip.setFont(UI.small());
        tip.setForeground(UI.MUTED);
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        JButton menu = UI.button("回到主菜单");
        menu.addActionListener(e -> frame.showMenu());
        JButton again = UI.primary("再来一局");
        again.addActionListener(e -> frame.showSetup());
        buttons.add(menu);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(again);
        footer.add(tip, BorderLayout.WEST);
        footer.add(buttons, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel card(String name, JPanel content) {
        JPanel card = UI.card();
        card.setLayout(new BorderLayout(0, 6));
        JLabel t = new JLabel(name);
        t.setFont(UI.head());
        t.setForeground(UI.TEXT);
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        card.add(t, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    public void refresh() {
        GameEngine engine = frame.engine();
        GameState s = engine.state();
        title.setText(engine.endingTitle());
        sub.setText(engine.endingText());

        stats.removeAll();
        stats.add(row("结束时间", engine.timeText()));
        stats.add(row("身份", role(s)));
        stats.add(Box.createVerticalStrut(8));
        stats.add(row("学业", s.stats.academic + " / 100"));
        stats.add(row("压力", s.stats.stress + " / 100"));
        stats.add(row("精力", s.stats.energy + " / 100"));
        stats.add(row("生活", s.stats.life + " / 100"));
        stats.add(row("健康", s.stats.health + " / 100"));
        stats.add(row("金钱", "¥" + s.stats.money));
        stats.add(Box.createVerticalStrut(8));
        stats.add(row("文科 / 理科", s.attrs.humanities + " / " + s.attrs.stem));
        stats.add(row("韧性 / 社团", s.attrs.resilience + " / " + s.attrs.clubActivity));

        tasks.removeAll();
        for (Task t : s.tasks.values()) {
            String text;
            if (t.status == Task.LOCKED) text = "已提交　进度 " + t.snapProgress + "%　质量 " + t.snapQuality + "%";
            else text = t.statusText() + "　进度 " + t.progress + "%　质量 " + t.quality + "%";
            tasks.add(row(t.name, text));
        }
        tasks.add(Box.createVerticalStrut(8));
        tasks.add(row("课堂 Quiz", flag(s.flag("quizResult"))));
        tasks.add(row("Simulation Day 1", flag(s.flag("gchDay1Result"))));
        tasks.add(row("Simulation Day 2", flag(s.flag("gchDay2Result"))));
        tasks.add(row("Simulation Day 3", flag(s.flag("gchDay3Result"))));
        tasks.add(row("Final Presentation", flag(s.flag("presentResult"))));
        stats.revalidate();
        tasks.revalidate();
        revalidate();
        repaint();
    }

    private JPanel row(String name, String value) {
        JPanel r = new JPanel(new BorderLayout(10, 0));
        r.setOpaque(false);
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        JLabel l = new JLabel(name);
        l.setFont(UI.small());
        l.setForeground(UI.MUTED);
        l.setPreferredSize(new Dimension(130, 20));
        JLabel v = new JLabel(value);
        v.setFont(UI.body());
        v.setForeground(UI.TEXT);
        r.add(l, BorderLayout.WEST);
        r.add(v, BorderLayout.CENTER);
        return r;
    }

    private String role(GameState s) {
        StringBuilder sb = new StringBuilder();
        if (s.role("ta")) sb.append("TA ");
        if (s.role("research")) sb.append("科研 ");
        if (s.role("club")) sb.append("社团 ");
        if (s.role("competition")) sb.append("竞赛 ");
        return sb.length() == 0 ? "普通学生" : sb.toString().trim();
    }

    private String flag(String v) {
        if (v == null || v.equals("false")) return "未发生";
        if (v.equals("GOOD")) return "表现良好";
        if (v.equals("NORMAL")) return "表现一般";
        if (v.equals("POOR")) return "表现较差";
        return v;
    }
}
