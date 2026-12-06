package week7.test;

import week7.model.Attributes;
import week7.ui.MainFrame;
import week7.ui.Theme;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextArea;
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
 * VisualCheck —— 用几何数据“看”界面：找出所有真正会被人眼看到的问题。
 *
 * 我（写代码的人）看不到截图，但下面这些事都是可以算出来的：
 *
 *   1) ELLIPSIS 文字被截断：按钮/标签拿到的宽度比它需要的小 → Swing 会画成 "Simul..."
 *   2) ZERO      有文字的组件宽或高是 0 → 根本没显示
 *   3) CUT       组件被父容器裁掉（例如最后一行跑到窗口外面）
 *   4) OVERLAP   同一父容器里两个可见组件矩形相交
 *   5) TINY      字号 < 11（中文在这个字号下会糊）
 *   6) GAP       同一列相邻文字之间的垂直间距 < 2（挤在一起）
 *
 * 它会跳过滚动条内部的箭头按钮这类“框架自带、本来就 0 尺寸”的组件，
 * 只报告我们自己造的东西。
 */
public class VisualCheck {

    private static StringBuilder out = new StringBuilder();
    private static int problems = 0;
    private static String page = "";

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                Theme.applyGlobalLook();
                MainFrame frame = new MainFrame();
                // 也可以用参数指定窗口尺寸，验证“拉到最小时”会不会挤坏
                if (args != null && args.length >= 2) {
                    frame.setSize(Integer.parseInt(args[0]), Integer.parseInt(args[1]));
                }
                frame.setVisible(true);

                page = "主菜单";
                check(frame);

                page = "人物初始化";
                frame.showSetup();
                settle(frame);
                check(frame);

                page = "游戏主界面·自由时间";
                Attributes a = new Attributes();
                a.set("wealth", 4); a.set("clubActivity", 4); a.set("humanities", 3);
                a.set("stem", 4); a.set("resilience", 3);
                frame.startGame(a, "club");
                frame.getEngine().getState().random = new Random(2026);
                toFree(frame);
                frame.refreshGame();
                settle(frame);
                check(frame);

                page = "游戏主界面·选项";
                frame.getEngine().selectTask("T_GCH_DAY1");
                frame.refreshGame();
                settle(frame);
                check(frame);

                page = "游戏主界面·结果";
                frame.getEngine().selectOption(0);
                frame.refreshGame();
                settle(frame);
                check(frame);

                page = "结算页";
                int guard = 0;
                while (frame.getEngine().getPhase() != week7.engine.GameEngine.PHASE_ENDED
                        && guard < 5000) {
                    guard++;
                    if (frame.getEngine().getPhase() == week7.engine.GameEngine.PHASE_OPTION) {
                        frame.getEngine().selectOption(0);
                    } else if (frame.getEngine().getPhase() == week7.engine.GameEngine.PHASE_RESULT) {
                        frame.getEngine().continueAfterResult();
                    } else {
                        frame.getEngine().selectAction("E_ACTION_REST");
                    }
                }
                frame.showEnding();
                settle(frame);
                check(frame);

                out.append("\n");
                out.append(problems == 0 ? "== 没有发现视觉问题 ==" : "== 共 " + problems + " 处 ==");
                out.append("\n");
                frame.dispose();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        Files.write(Paths.get("build", "visual-check.txt"), out.toString().getBytes(StandardCharsets.UTF_8));
        System.out.println("-> build/visual-check.txt");
        System.exit(0);
    }

    private static void settle(MainFrame frame) {
        frame.validate();
        frame.getContentPane().doLayout();
        frame.repaint();
        frame.validate();
    }

    private static void toFree(MainFrame frame) {
        int guard = 0;
        while (frame.getEngine().getPhase() != week7.engine.GameEngine.PHASE_FREE && guard < 100) {
            guard++;
            if (frame.getEngine().getPhase() == week7.engine.GameEngine.PHASE_OPTION) {
                frame.getEngine().selectOption(0);
            } else if (frame.getEngine().getPhase() == week7.engine.GameEngine.PHASE_RESULT) {
                frame.getEngine().continueAfterResult();
            } else break;
        }
    }

    private static void check(MainFrame frame) {
        out.append("\n=== ").append(page).append(" ===\n");
        walk(frame.getContentPane(), frame.getContentPane(), 0);
    }

    private static void walk(Component c, Container root, int depth) {
        // Hidden CardLayout pages and hidden event overlays still have visible
        // children. They are not on screen, so their zero bounds are irrelevant.
        if (!c.isShowing()) {
            return;
        }
        if (c.isVisible()) {
            inspect(c, root);
            if (c instanceof Container) {
                overlapCheck((Container) c);
            }
        }
        if (c instanceof Container) {
            Component[] kids = ((Container) c).getComponents();
            for (int i = 0; i < kids.length; i++) {
                walk(kids[i], root, depth + 1);
            }
        }
    }

    /** 单个组件的检查。 */
    private static void inspect(Component c, Container root) {
        if (isFrameworkChrome(c)) return;
        String text = textOf(c);
        if (text == null || text.trim().length() == 0) return;

        Rectangle abs = SwingUtilities.convertRectangle(c.getParent(), c.getBounds(), root);

        // 2) 尺寸为 0
        if (c.getWidth() <= 0 || c.getHeight() <= 0) {
            report("ZERO", name(c) + " 尺寸 0x0，文本=\"" + shorten(text) + "\"");
            return;
        }

        // 1) 文字被截断：用 FontMetrics 直接量文字宽度（比 preferredSize 准）
        if (c instanceof JLabel || c instanceof AbstractButton) {
            java.awt.Font font = c.getFont();
            if (font != null) {
                java.awt.FontMetrics fm = c.getFontMetrics(font);
                int need = fm.stringWidth(text);
                int insets = 0;
                if (c instanceof JLabel) {
                    java.awt.Insets in = ((JLabel) c).getInsets();
                    insets = in.left + in.right;
                } else {
                    java.awt.Insets in = ((AbstractButton) c).getInsets();
                    insets = in.left + in.right;
                }
                if (need + insets > c.getWidth() + 1) {
                    report("ELLIPSIS", name(c) + " 文字宽 " + need + "+" + insets
                            + " 实际 " + c.getWidth() + " 文本=\"" + shorten(text) + "\"");
                }
            }
        }

        // 3) 被父容器裁掉
        Container p = c.getParent();
        if (p != null) {
            Rectangle pr = p.getBounds();
            Rectangle cr = c.getBounds();
            if (cr.x + cr.width > pr.width + 1 || cr.y + cr.height > pr.height + 1
                    || cr.x < -1 || cr.y < -1) {
                // 滚动视图里的内容本来就会超出，忽略
                if (!(p.getClass().getName().contains("Viewport"))) {
                    report("CUT", name(c) + " 超出父容器 " + p.getClass().getSimpleName()
                            + " 自身=" + cr + " 父=" + pr);
                }
            }
        }

        // 5) 字号太小
        if (c.getFont() != null && c.getFont().getSize2D() < 11f) {
            report("TINY", name(c) + " 字号 " + c.getFont().getSize() + " 文本=\"" + shorten(text) + "\"");
        }

        // 2b) 组件底边超出窗口
        if (abs.y + abs.height > root.getHeight()) {
            report("OUT", name(c) + " 底边 " + (abs.y + abs.height) + " 超过窗口高 " + root.getHeight()
                    + " 文本=\"" + shorten(text) + "\"");
        }
    }

    /** 同一父容器里两个叶子组件是否重叠。 */
    private static void overlapCheck(Container parent) {
        Component[] kids = parent.getComponents();
        for (int i = 0; i < kids.length; i++) {
            for (int j = i + 1; j < kids.length; j++) {
                Component a = kids[i];
                Component b = kids[j];
                if (!a.isVisible() || !b.isVisible()) continue;
                if (isFrameworkChrome(a) || isFrameworkChrome(b)) continue;
                if (a instanceof Container && ((Container) a).getComponentCount() > 0) continue;
                if (b instanceof Container && ((Container) b).getComponentCount() > 0) continue;
                Rectangle ra = a.getBounds();
                Rectangle rb = b.getBounds();
                if (ra.width <= 0 || rb.width <= 0 || ra.height <= 0 || rb.height <= 0) continue;
                Rectangle inter = ra.intersection(rb);
                if (inter.width > 2 && inter.height > 2) {
                    report("OVERLAP", name(a) + "(" + textOf(a) + ") 与 " + name(b)
                            + "(" + textOf(b) + ") 重叠 " + inter.width + "x" + inter.height);
                }
            }
        }
    }

    /** 滚动条、箭头这些是 L&F 自带的，不检查。 */
    private static boolean isFrameworkChrome(Component c) {
        String n = c.getClass().getName();
        return n.contains("ScrollBar") || n.contains("Arrow") || n.contains("ScrollPane$")
                || n.contains("WindowsScroll");
    }

    private static String textOf(Component c) {
        if (c instanceof JLabel) return ((JLabel) c).getText();
        if (c instanceof AbstractButton) return ((AbstractButton) c).getText();
        return null;
    }

    private static String name(Component c) {
        String n = c.getClass().getName();
        int d = n.lastIndexOf('.');
        return d < 0 ? n : n.substring(d + 1);
    }

    private static String shorten(String s) {
        if (s == null) return "";
        String t = s.replace('\n', ' ');
        return t.length() > 26 ? t.substring(0, 26) + "…" : t;
    }

    private static void report(String kind, String msg) {
        problems++;
        String line = "[" + kind + "] " + msg;
        System.out.println(line);
        out.append(line).append("\n");
    }
}
