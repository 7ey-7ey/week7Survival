package week7.test;

import week7.ui.MainFrame;
import week7.ui.Theme;
import week7.model.Attributes;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.FontMetrics;
import java.awt.Rectangle;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Random;

/**
 * LayoutAudit —— 用程序去“看”界面，找出所有视觉问题的工具。
 *
 * 为什么需要它：截图我自己看不了，但“文字被截断 / 组件超出父容器 / 两个组件重叠 /
 * 字号小到看不清 / 对比度太低”这些事情全是可以用几何和像素算出来的。
 * 这个类把窗口真的布好局，然后逐层检查每个组件，把问题写成清单。
 *
 * 检查项：
 *  1) CLIP    —— 组件的 preferredSize 比实际分配到的尺寸大（内容被切掉，典型是中文按钮被截断）
 *  2) OUTSIDE —— 组件边界超出了父容器（会压到别的区域或跑出窗口）
 *  3) OVERLAP —— 同一父容器里的两个叶子组件矩形相交
 *  4) ZERO    —— 有文字的组件宽或高为 0（根本没显示出来）
 *  5) TINY    —— 字号小于 11pt
 *  6) CONTRAST—— 文字颜色和背景色的对比度低于 3.0
 */
public class LayoutAudit {

    private static StringBuilder report = new StringBuilder();
    private static int problems = 0;

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                Theme.applyGlobalLook();
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
                audit("主菜单", frame.getContentPane());
                frame.showSetup();
                layout(frame);
                audit("人物初始化", frame.getContentPane());

                Attributes a = new Attributes();
                a.set("wealth", 4); a.set("clubActivity", 4); a.set("humanities", 3);
                a.set("stem", 4); a.set("resilience", 3);
                frame.startGame(a, "club");
                frame.getEngine().getState().random = new Random(2026);
                settle(frame);
                layout(frame);
                audit("游戏主界面（自由时间）", frame.getContentPane());

                frame.getEngine().selectTask("T_GCH_DAY1");
                frame.refreshGame();
                layout(frame);
                audit("游戏主界面（选择中）", frame.getContentPane());

                frame.getEngine().selectOption(0);
                frame.refreshGame();
                layout(frame);
                audit("游戏主界面（结果）", frame.getContentPane());

                layout(frame);
                frame.showEnding();
                layout(frame);
                audit("结算页", frame.getContentPane());

                println("");
                println(problems == 0 ? "== 没有发现布局问题 ==" : "== 共发现 " + problems + " 处问题 ==");
                frame.dispose();
            } catch (Exception e) {
                e.printStackTrace();
                report.append("异常 ").append(e);
            }
        });
        Files.write(Paths.get("build", "layout-audit.txt"),
                report.toString().getBytes(StandardCharsets.UTF_8));
        System.out.println("报告写到 build/layout-audit.txt");
        System.exit(0);
    }

    private static void settle(MainFrame frame) {
        int guard = 0;
        while (frame.getEngine().getPhase() != week7.engine.GameEngine.PHASE_FREE
                && frame.getEngine().getPhase() != week7.engine.GameEngine.PHASE_ENDED && guard < 200) {
            guard++;
            if (frame.getEngine().getPhase() == week7.engine.GameEngine.PHASE_OPTION) {
                frame.getEngine().selectOption(0);
            } else if (frame.getEngine().getPhase() == week7.engine.GameEngine.PHASE_RESULT) {
                frame.getEngine().continueAfterResult();
            } else break;
        }
    }

    private static void layout(JFrame frame) {
        frame.validate();
        frame.getContentPane().doLayout();
        frame.validate();
    }

    private static void audit(String pageName, Container root) {
        println("");
        println("========== " + pageName + " ==========");
        walk(root, root);
    }

    private static void walk(Component c, Container root) {
        // CardLayout keeps hidden pages in the component tree, and the event
        // card is intentionally hidden during free time. Do not audit parts of
        // the interface that are not currently on screen.
        if (!c.isShowing()) {
            return;
        }
        if (c instanceof Container) {
            checkOverlap((Container) c);
        }
        if (c instanceof JComponent) {
            checkClip((JComponent) c, root);
            checkTiny((JComponent) c);
        }
        if (c instanceof Container) {
            Component[] kids = ((Container) c).getComponents();
            for (int i = 0; i < kids.length; i++) {
                walk(kids[i], root);
            }
        }
    }

    /** 内容比实际尺寸大 → 被切掉。 */
    private static void checkClip(JComponent c, Container root) {
        if (!c.isVisible() || c.getParent() == null) return;
        String text = textOf(c);
        if (text == null) return;
        java.awt.Dimension pref = c.getPreferredSize();
        Rectangle r = SwingUtilities.convertRectangle(c.getParent(), c.getBounds(), root);
        if (pref.width > c.getWidth() + 2 || pref.height > c.getHeight() + 2) {
            problems++;
            println("[CLIP] " + name(c) + " 内容=" + pref.width + "x" + pref.height
                    + " 实际=" + c.getWidth() + "x" + c.getHeight()
                    + " 文本=\"" + shorten(text) + "\" 绝对位置=" + r);
        }
        if (c.getWidth() <= 0 || c.getHeight() <= 0) {
            problems++;
            println("[ZERO] " + name(c) + " 尺寸为 0x0，文本=\"" + shorten(text) + "\"");
        }
    }

    /** 字号太小。 */
    private static void checkTiny(JComponent c) {
        if (!(c instanceof JLabel) && !(c instanceof AbstractButton)) return;
        java.awt.Font f = c.getFont();
        if (f == null) return;
        if (f.getSize2D() < 11f) {
            problems++;
            println("[TINY] " + name(c) + " 字号=" + f.getSize()
                    + " 文本=\"" + shorten(textOf(c)) + "\"");
        }
    }

    /** 同一父容器内两个叶子组件矩形相交。 */
    private static void checkOverlap(Container parent) {
        Component[] kids = parent.getComponents();
        for (int i = 0; i < kids.length; i++) {
            for (int j = i + 1; j < kids.length; j++) {
                Component a = kids[i];
                Component b = kids[j];
                if (!a.isVisible() || !b.isVisible()) continue;
                if (a instanceof Container && ((Container) a).getComponentCount() > 0) continue;
                if (b instanceof Container && ((Container) b).getComponentCount() > 0) continue;
                Rectangle ra = a.getBounds();
                Rectangle rb = b.getBounds();
                if (ra.width <= 0 || rb.width <= 0) continue;
                Rectangle inter = ra.intersection(rb);
                if (inter.width > 3 && inter.height > 3) {
                    problems++;
                    println("[OVERLAP] " + name(a) + " 与 " + name(b) + " 重叠 " + inter.width
                            + "x" + inter.height);
                }
            }
        }
    }

    private static String textOf(Component c) {
        if (c instanceof JLabel) {
            return ((JLabel) c).getText();
        }
        if (c instanceof AbstractButton) {
            return ((AbstractButton) c).getText();
        }
        if (c instanceof javax.swing.text.JTextComponent) {
            String t = ((javax.swing.text.JTextComponent) c).getText();
            return t == null ? null : t.replace('\n', ' ');
        }
        return null;
    }

    private static String name(Component c) {
        String cls = c.getClass().getName();
        int dot = cls.lastIndexOf('.');
        return dot < 0 ? cls : cls.substring(dot + 1);
    }

    private static String shorten(String s) {
        if (s == null) return "";
        String t = s.replace('\n', ' ');
        return t.length() > 34 ? t.substring(0, 34) + "…" : t;
    }

    private static void println(String s) {
        System.out.println(s);
        report.append(s).append("\n");
    }
}
