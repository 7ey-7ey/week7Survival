package week7.test;

import week7.model.Attributes;
import week7.ui.MainFrame;
import week7.ui.Theme;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Rectangle;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Random;

/**
 * DumpTree —— 把整个界面树打印成“坐标 + 尺寸 + 文字”的表格。
 *
 * 我看不见截图，但这个表格能告诉我：每个文字到底画在屏幕的哪个位置、
 * 它实际占多大、有没有超出窗口。布局问题（重叠、被切、跑出边界）
 * 在这个表里一目了然。
 */
public class DumpTree {

    private static StringBuilder out = new StringBuilder();

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                Theme.applyGlobalLook();
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
                frame.showSetup();
                frame.validate();
                dump("SETUP", frame);

                Attributes a = new Attributes();
                a.set("wealth", 4); a.set("clubActivity", 4); a.set("humanities", 3);
                a.set("stem", 4); a.set("resilience", 3);
                frame.startGame(a, "club");
                frame.getEngine().getState().random = new Random(2026);
                int guard = 0;
                while (frame.getEngine().getPhase() != week7.engine.GameEngine.PHASE_FREE && guard < 200) {
                    guard++;
                    if (frame.getEngine().getPhase() == week7.engine.GameEngine.PHASE_OPTION) {
                        frame.getEngine().selectOption(0);
                    } else if (frame.getEngine().getPhase() == week7.engine.GameEngine.PHASE_RESULT) {
                        frame.getEngine().continueAfterResult();
                    } else break;
                }
                frame.refreshGame();
                frame.validate();
                dump("GAME", frame);

                // 选项阶段单独 dump 一次：要看“正文 + 选项 + 底部两栏”的相对位置
                frame.getEngine().selectTask("T_GCH_DAY1");
                frame.refreshGame();
                frame.validate();
                dump("GAME_OPTION", frame);
                frame.dispose();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        Files.write(Paths.get("build", "tree.txt"), out.toString().getBytes(StandardCharsets.UTF_8));
        System.out.println("-> build/tree.txt");
        System.exit(0);
    }

    private static void dump(String tag, MainFrame frame) {
        out.append("\n########## ").append(tag).append("  窗口=")
           .append(frame.getContentPane().getWidth()).append("x")
           .append(frame.getContentPane().getHeight()).append("\n");
        walk(frame.getContentPane(), frame.getContentPane(), 0);
    }

    private static void walk(Component c, Container root, int depth) {
        Rectangle r = SwingUtilities.convertRectangle(c.getParent() == null ? root : c.getParent(),
                c.getBounds(), root);
        String text = "";
        if (c instanceof JLabel) text = ((JLabel) c).getText();
        if (c instanceof AbstractButton) text = ((AbstractButton) c).getText();
        if (c instanceof javax.swing.JTextArea) text = firstLine(((javax.swing.JTextArea) c).getText());
        boolean interesting = !text.isEmpty() || c.getClass().getSimpleName().equals("JScrollPane")
                || c.getClass().getSimpleName().equals("GamePanel")
                || c.getClass().getSimpleName().equals("SetupPanel");
        if (interesting) {
            StringBuilder line = new StringBuilder();
            for (int i = 0; i < depth; i++) line.append("  ");
            line.append(pad(c.getClass().getSimpleName(), 18))
                .append(" x=").append(pad("" + r.x, 5))
                .append(" y=").append(pad("" + r.y, 5))
                .append(" w=").append(pad("" + r.width, 5))
                .append(" h=").append(pad("" + r.height, 4))
                .append(" vis=").append(c.isVisible() ? "Y" : "N")
                .append("  ").append(shorten(text));
            out.append(line).append("\n");
        }
        if (c instanceof Container) {
            Component[] kids = ((Container) c).getComponents();
            for (int i = 0; i < kids.length; i++) walk(kids[i], root, depth + 1);
        }
    }

    private static String firstLine(String s) {
        if (s == null) return "";
        int i = s.indexOf('\n');
        return i < 0 ? s : s.substring(0, i);
    }

    private static String shorten(String s) {
        if (s == null) return "";
        String t = s.replace('\n', ' ');
        return t.length() > 60 ? t.substring(0, 60) + "…" : t;
    }

    private static String pad(String s, int n) {
        StringBuilder b = new StringBuilder(s);
        while (b.length() < n) b.append(' ');
        return b.toString();
    }
}
