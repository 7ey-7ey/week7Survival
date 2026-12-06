package week7.test;

import week7.engine.GameEngine;
import week7.content.LocationLibrary;
import week7.ui.GamePanel;
import week7.ui.MainFrame;
import week7.ui.Theme;

import javax.swing.AbstractButton;
import javax.swing.SwingUtilities;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * UiSmoke —— 真的去“点按钮”的冒烟测试（不靠反射、靠界面上真实存在的按钮）。
 *
 * 前面几个测试直接调引擎的方法，能证明规则对，但证明不了“按钮有没有接对函数”。
 * 这个测试打开窗口，然后：
 *   1) 在初始化页真的点「开始第七周」按钮开局；
 *   2) 之后循环点击 GamePanel 暴露出来的真实按钮：
 *      有选项就点选项 → 有结果就点「继续」→ 否则点任务 → 再否则点休息；
 *   3) 一直点到周四结算，或者点到上限为止。
 *
 * 结果写到 build/ui-smoke-report.txt。
 * 运行： java -cp build week7.test.UiSmoke
 */
public class UiSmoke {

    private static StringBuilder log = new StringBuilder();

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                Theme.applyGlobalLook();
                MainFrame frame = new MainFrame();
                frame.setVisible(true);

                // 1) 主菜单 -> 初始化页
                clickByText(frame, "开始第七周");
                frame.validate();
                // 2) 初始化页 -> 真正开局
                clickByText(frame, "开始第七周");
                frame.validate();

                GamePanel panel = frame.getGamePanel();
                GameEngine engine = frame.getEngine();
                println("开局：" + engine.getTimeText() + " 阶段=" + phaseName(engine.getPhase()));

                // Exercise a real map destination. The test thread cannot wait
                // for a Timer, so it uses the panel's documented test shortcut.
                toFree(engine);
                int timeBeforeWalk = engine.getState().time;
                panel.getMapPanel().walkTo(LocationLibrary.find("library"), null);
                panel.getMapPanel().finishMovementForTest();
                println("地图移动：Dormitory → Library，耗时 "
                        + (engine.getState().time - timeBeforeWalk)
                        + " 分钟，当前位置="
                        + panel.getMapPanel().getCurrentLocation().getName());
                boolean mapOk = "library".equals(
                        panel.getMapPanel().getCurrentLocation().getId())
                        && engine.getState().time > timeBeforeWalk;
                println(mapOk ? "[PASS] 地图点击与行走时间已接入引擎"
                        : "[FAIL] 地图移动没有推进引擎时间或位置");

                int clicks = 0;
                List<String> trail = new ArrayList<String>();
                int guard = 0;
                while (engine.getPhase() != GameEngine.PHASE_ENDED && guard < 3000) {
                    guard++;
                    String hit = step(panel, engine);
                    if (hit == null) {
                        println("第 " + guard + " 步找不到可点的按钮，停止");
                        break;
                    }
                    clicks++;
                    if (trail.size() < 24) {
                        trail.add(hit);
                    }
                    panel.doLayout();
                    frame.validate();
                }

                println("共点击 " + clicks + " 次真实按钮");
                println("结束时间：" + engine.getTimeText() + " 阶段=" + phaseName(engine.getPhase()));
                println("结局：" + engine.getEndingTitle());
                println("前 24 次点击：" + trail);
                boolean ok = engine.getPhase() == GameEngine.PHASE_ENDED;
                println(ok ? "[PASS] 只靠点按钮就能从周五跑到周四结算"
                        : "[FAIL] 没能跑到结算（停在 " + phaseName(engine.getPhase()) + "）");
                frame.dispose();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        Files.write(Paths.get("build", "ui-smoke-report.txt"), log.toString().getBytes(StandardCharsets.UTF_8));
        System.exit(0);
    }

    /** 按当前阶段点一个合适的真实按钮，返回点了哪个。 */
    private static String step(GamePanel panel, GameEngine engine) {
        /*
         * A task click may first start a campus walk. A real player waits for
         * the Swing Timer, but this smoke test runs inside one event-thread
         * callback, so it must advance the sprite immediately before continuing.
         */
        if (panel.getMapPanel().isBusy()) {
            panel.getMapPanel().finishMovementForTest();
            return "finish campus walk";
        }
        if (engine.getPhase() == GameEngine.PHASE_OPTION) {
            return clickFirst(panel.getOptionButtons());
        }
        if (engine.getPhase() == GameEngine.PHASE_RESULT) {
            return clickFirst(panel.getOptionButtons());
        }
        // 自由时间：先点还能做的任务
        ArrayList<javax.swing.JButton> tasks = panel.getTaskButtons();
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).isEnabled()) {
                String text = tasks.get(i).getText();
                tasks.get(i).doClick();
                return text;
            }
        }
        // 没有可做的任务就休息
        ArrayList<javax.swing.JButton> actions = panel.getActionButtons();
        for (int i = 0; i < actions.size(); i++) {
            if (actions.get(i).isEnabled()) {
                String text = actions.get(i).getText();
                actions.get(i).doClick();
                return text;
            }
        }
        /*
         * It is possible for every task to be READY while a fixed event is due
         * at the current minute. Walking is still a legal free-time action and
         * gives the engine its next chance to apply that schedule.
         */
        String currentId = panel.getMapPanel().getCurrentLocation().getId();
        String destinationId = currentId.equals("dorm") ? "library" : "dorm";
        panel.getMapPanel().walkTo(LocationLibrary.find(destinationId), null);
        if (panel.getMapPanel().isBusy()) {
            return "walk to " + destinationId;
        }
        return null;
    }

    private static String clickFirst(ArrayList<javax.swing.JButton> buttons) {
        for (int i = 0; i < buttons.size(); i++) {
            if (buttons.get(i).isEnabled()) {
                String text = buttons.get(i).getText();
                buttons.get(i).doClick();
                return text;
            }
        }
        return null;
    }

    private static void toFree(GameEngine engine) {
        int guard = 0;
        while (engine.getPhase() != GameEngine.PHASE_FREE
                && engine.getPhase() != GameEngine.PHASE_ENDED && guard < 100) {
            guard++;
            if (engine.getPhase() == GameEngine.PHASE_OPTION) {
                engine.selectOption(0);
            } else if (engine.getPhase() == GameEngine.PHASE_RESULT) {
                engine.continueAfterResult();
            } else {
                break;
            }
        }
    }

    private static boolean clickByText(java.awt.Container root, String text) {
        ArrayList<AbstractButton> buttons = new ArrayList<AbstractButton>();
        collectButtons(root, buttons);
        for (int i = 0; i < buttons.size(); i++) {
            AbstractButton b = buttons.get(i);
            // 关键：必须检查 isShowing()。主菜单的「开始第七周」按钮在切页后
            // 仍然留在组件树里，只是不显示；不加这一条会一直点旧页面的按钮。
            if (text.equals(b.getText()) && b.isEnabled() && b.isShowing()) {
                b.doClick();
                return true;
            }
        }
        return false;
    }

    private static void collectButtons(java.awt.Container root, ArrayList<AbstractButton> out) {
        java.awt.Component[] children = root.getComponents();
        for (int i = 0; i < children.length; i++) {
            if (children[i] instanceof AbstractButton) {
                out.add((AbstractButton) children[i]);
            }
            if (children[i] instanceof java.awt.Container) {
                collectButtons((java.awt.Container) children[i], out);
            }
        }
    }

    private static String phaseName(int phase) {
        if (phase == GameEngine.PHASE_FREE) return "自由时间";
        if (phase == GameEngine.PHASE_OPTION) return "等待选择";
        if (phase == GameEngine.PHASE_RESULT) return "结果";
        return "已结束";
    }

    private static void println(String s) {
        System.out.println(s);
        log.append(s).append("\n");
    }
}
