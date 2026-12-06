package week7.test;

import week7.content.BackgroundLibrary;
import week7.content.ContentLibrary;
import week7.content.EventLibrary;
import week7.content.ScheduleLibrary;
import week7.content.TaskLibrary;
import week7.engine.GameEngine;
import week7.model.Attributes;
import week7.ui.MainFrame;
import week7.ui.Theme;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;

/**
 * ShotTool —— 把四个页面各截一张图，用来检查界面排版（也方便写报告和录视频）。
 *
 * 做法不是截“整个屏幕”，而是让窗口把自己画到一张图片上（paint），
 * 所以不需要真的有人坐在电脑前，也不会被别的窗口挡住。
 *
 * 运行： java -cp build week7.test.ShotTool
 * 输出： out/shot-*.png
 */
public class ShotTool {

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                Theme.applyGlobalLook();
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
                new File("out").mkdirs();

                // 1) 主菜单
                frame.showMenu();
                snap(frame, "out/shot-menu.png");

                // 2) 人物初始化（先把属性点加点，让截图里的数字不是默认值）
                frame.showSetup();
                snap(frame, "out/shot-setup.png");

                // 3) 游戏主界面：真的有状态，不是空壳
                Attributes a = new Attributes();
                a.set("wealth", 4);
                a.set("clubActivity", 4);
                a.set("humanities", 3);
                a.set("stem", 4);
                a.set("resilience", 3);
                frame.startGame(a, "club");
                GameEngine engine = frame.getEngine();
                engine.getState().random = new Random(2026);
                settleToFree(engine);
                frame.refreshGame();
                snap(frame, "out/shot-game.png");
                System.out.println("自由节点：" + engine.getTimeText()
                        + " 阶段=" + engine.getPhase() + " 事件=" + engine.getEventTitle());

                // 4) 事件面板：点开 Day 1 的准备事件，看选项长什么样
                engine.selectTask("T_GCH_DAY1");
                frame.refreshGame();
                snap(frame, "out/shot-event.png");
                System.out.println("事件页：" + engine.getEventTitle()
                        + " 阶段=" + engine.getPhase()
                        + " 选项数=" + engine.visibleOptions().size());

                // 5) 休息一下，看清楚“结果 + 继续”长什么样
                engine.selectOption(0);
                frame.refreshGame();
                snap(frame, "out/shot-result.png");

                // 6) 结算页：把三个选项的随机事件都点掉，直接跑到周四结束
                int guard = 0;
                while (engine.getPhase() != GameEngine.PHASE_ENDED && guard < 100000) {
                    guard++;
                    if (engine.getPhase() == GameEngine.PHASE_OPTION) {
                        engine.selectOption(0);
                    } else if (engine.getPhase() == GameEngine.PHASE_RESULT) {
                        engine.continueAfterResult();
                    } else {
                        // 尽量把任务做满，让结算页好看一点
                        java.util.ArrayList<week7.model.Task> tasks = engine.visibleTasks();
                        boolean worked = false;
                        for (int i = 0; i < tasks.size(); i++) {
                            if (tasks.get(i).canWork()) {
                                engine.selectTask(tasks.get(i).getId());
                                worked = true;
                                break;
                            }
                        }
                        if (!worked) {
                            engine.selectAction("E_ACTION_REST");
                        }
                    }
                }
                frame.showEnding();
                frame.validate();
                frame.repaint();
                snap(frame, "out/shot-ending.png");
                System.out.println("结算：" + engine.getEndingTitle() + " / " + engine.getTimeText());

                System.out.println("截图完成：out/shot-*.png");
                frame.dispose();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        System.exit(0);
    }

    /** 一直推进到“自由时间”（开局可能正好抽到一个随机事件）。 */
    private static void settleToFree(GameEngine engine) {
        int guard = 0;
        while (engine.getPhase() != GameEngine.PHASE_FREE
                && engine.getPhase() != GameEngine.PHASE_ENDED && guard < 500) {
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

    /**
     * 把窗口的“内容区”画进 PNG。
     *
     * 注意画的是 getContentPane() 而不是 JFrame 本身：
     * 直接 paint 整个 JFrame 时，标题栏是操作系统画的，Java 这边画不出来，
     * 结果截图顶部会出现一条黑带，看起来像界面坏了。截内容区就干净了。
     */
    private static void snap(JFrame frame, String path) throws Exception {
        /*
         * 关键的一步：先 validate() 再画。
         * 界面刚改完内容时，revalidate() 只是“排进队列”，真正的重新布局要等事件线程下一轮。
         * 如果这时候直接 paint()，会画到一份还没排版完的界面 —— 左栏所有卡片都还没定位，
         * 截出来就是一片空白（我就被这个坑过：截图里左栏全白，其实是没 validate）。
         * 真人玩游戏时不会出问题，因为 EDT 很快会自己排版；但截图工具必须手动催一下。
         */
        frame.validate();
        frame.getContentPane().doLayout();
        frame.getContentPane().validate();

        java.awt.Component root = frame.getContentPane();
        BufferedImage image = new BufferedImage(root.getWidth(), root.getHeight(),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        root.paint(g);
        g.dispose();
        ImageIO.write(image, "png", new File(path));
        System.out.println("已保存 " + path);
    }
}
