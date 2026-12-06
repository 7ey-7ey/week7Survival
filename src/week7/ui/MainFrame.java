package week7.ui;

import week7.content.Content;
import week7.engine.GameEngine;
import week7.model.Attributes;
import week7.model.GameState;
import week7.model.Option;
import week7.model.Stats;
import week7.model.Task;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.List;

/** 唯一的游戏窗口：上面是时间和数值，左边地图，右边事件文字和按钮，下面是日志。 */
public class MainFrame extends JFrame {
    private final GameEngine engine = new GameEngine();
    private final JLabel status = new JLabel();
    private final MapPanel map = new MapPanel(this);
    private final JTextArea eventText = area();
    private final JLabel picture = new JLabel();
    private final JPanel buttons = new JPanel();
    private final JTextArea log = area();

    public MainFrame() {
        super("Week 7 Survival Trial");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        status.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        status.setText("<html>时间<br>数值</html>"); // 先放两行字，让 pack() 留出足够高度
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));

        JPanel right = new JPanel(new BorderLayout(0, 6));
        right.setPreferredSize(new Dimension(340, 476));
        picture.setPreferredSize(new Dimension(340, 190));
        picture.setHorizontalAlignment(JLabel.CENTER);
        right.add(picture, BorderLayout.NORTH);
        right.add(new JScrollPane(eventText), BorderLayout.CENTER);
        right.add(buttons, BorderLayout.SOUTH);

        JScrollPane logPane = new JScrollPane(log);
        logPane.setPreferredSize(new Dimension(1040, 130));

        status.setIcon(Images.icon("characters/student_portrait", 44, 44));
        BufferedImage seal = Images.get("ui/campus_seal");
        if (seal != null) setIconImage(seal);
        add(status, BorderLayout.NORTH);
        add(map, BorderLayout.CENTER);
        add(right, BorderLayout.EAST);
        add(logPane, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    /** 弹出属性分配窗口，然后开始新的一局。 */
    public void start() {
        Attributes attributes = askAttributes();
        if (attributes == null) {
            dispose();
            System.exit(0);
        }
        engine.newGame(attributes, System.nanoTime());
        setVisible(true);
        refresh();
    }

    private Attributes askAttributes() {
        while (true) {
            JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
            JSpinner[] spinners = new JSpinner[Attributes.KEYS.length];
            for (int i = 0; i < spinners.length; i++) {
                spinners[i] = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
                panel.add(new JLabel(Attributes.NAMES[i] + "（1-5）"));
                panel.add(spinners[i]);
            }
            int answer = JOptionPane.showConfirmDialog(null, panel,
                    "分配属性：总计不超过 " + Attributes.BUDGET + " 点", JOptionPane.OK_CANCEL_OPTION);
            if (answer != JOptionPane.OK_OPTION) return null;
            Attributes a = new Attributes();
            for (int i = 0; i < spinners.length; i++) {
                a.set(Attributes.KEYS[i], (Integer) spinners[i].getValue());
            }
            if (a.isValid()) return a;
            JOptionPane.showMessageDialog(null, "总点数 " + a.total() + " 超过了 " + Attributes.BUDGET + " 点。");
        }
    }

    public void moveTo(String locationId) {
        engine.moveTo(locationId);
        refresh();
    }

    /** 按引擎当前状态重画整个界面。 */
    public void refresh() {
        GameState s = engine.getState();
        StringBuilder sb = new StringBuilder("<html><b>" + engine.clock() + "</b>　下一项：" + engine.nextScheduleText() + "<br>");
        for (int i = 0; i < Stats.KEYS.length; i++) {
            sb.append(Stats.NAMES[i]).append(' ').append(s.stats.get(Stats.KEYS[i])).append("　");
        }
        status.setText(sb.append("</html>").toString());

        eventText.setText("【" + engine.getTitle() + "】\n\n" + engine.getText());
        picture.setIcon(picture(s.location, engine.getPhase()));
        buttons.removeAll();
        int phase = engine.getPhase();
        if (phase == GameEngine.FREE) {
            for (final Task t : s.tasks.values()) {
                if (!t.canWork()) continue;
                String label = t.name + "（" + Content.location(t.locationId).name + "，进度 "
                        + t.getProgress() + " / 质量 " + t.getQuality() + "）";
                button(label, new Runnable() { public void run() { engine.startTask(t.id); } });
            }
            for (final String id : Content.location(s.location).actions) {
                button(Content.event(id).title, new Runnable() { public void run() { engine.startAction(id); } });
            }
        } else if (phase == GameEngine.OPTION) {
            List<Option> options = engine.availableOptions();
            for (int i = 0; i < options.size(); i++) {
                final int index = i;
                button(options.get(i).text, new Runnable() { public void run() { engine.choose(index); } });
            }
        } else if (phase == GameEngine.RESULT) {
            button("继续", new Runnable() { public void run() { engine.continueGame(); } });
        } else {
            button("再来一局", new Runnable() { public void run() { setVisible(false); start(); } });
        }

        StringBuilder lines = new StringBuilder();
        for (String line : s.log) lines.append(line).append('\n');
        log.setText(lines.toString());
        log.setCaretPosition(0);
        validate();
        repaint();
    }

    /** 自由时间显示地点照片，事件中显示该地点的事件插图（没有就用地点照片）。 */
    private static ImageIcon picture(String location, int phase) {
        ImageIcon event = phase == GameEngine.FREE ? null : Images.icon("events/" + location, 330, 185);
        return event != null ? event : Images.icon("locations/" + location, 330, 185);
    }

    public GameEngine getEngine() {
        return engine;
    }

    private void button(String text, final Runnable action) {
        JButton b = new JButton(text);
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        b.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                action.run();
                refresh();
            }
        });
        buttons.add(b);
    }

    private static JTextArea area() {
        JTextArea a = new JTextArea();
        a.setEditable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        return a;
    }
}
