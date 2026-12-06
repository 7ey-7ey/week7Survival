package week7.test;

import week7.model.Attributes;
import week7.ui.MainFrame;
import week7.ui.Theme;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;

/**
 * RealShot —— 用 Robot 截“真实屏幕”，验证玩家实际看到的画面。
 *
 * 和 ShotTool 的区别：ShotTool 是让组件把自己画到图片上，
 * RealShot 是窗口真的显示出来再从屏幕抓像素。
 * 后者能暴露前者掩盖的问题（例如某块区域实际没被绘制）。
 *
 * 四个页面各抓一张，存到 out/real-*.png。
 */
public class RealShot {

    public static void main(String[] args) throws Exception {
        final MainFrame[] holder = new MainFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            try {
                Theme.applyGlobalLook();
                MainFrame frame = new MainFrame();
                frame.setAlwaysOnTop(true);   // 抓屏时别被别的窗口挡住
                frame.setVisible(true);
                frame.toFront();
                holder[0] = frame;
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        Thread.sleep(1500);

        shoot(holder[0], "out/real-menu.png");

        SwingUtilities.invokeAndWait(() -> holder[0].showSetup());
        Thread.sleep(600);
        shoot(holder[0], "out/real-setup.png");

        SwingUtilities.invokeAndWait(() -> {
            Attributes a = new Attributes();
            a.set("wealth", 4); a.set("clubActivity", 4); a.set("humanities", 3);
            a.set("stem", 4); a.set("resilience", 3);
            holder[0].startGame(a, "club");
            holder[0].getEngine().getState().random = new Random(2026);
            toFree(holder[0]);
            holder[0].refreshGame();
        });
        Thread.sleep(800);
        shoot(holder[0], "out/real-game.png");

        SwingUtilities.invokeAndWait(() -> {
            holder[0].getEngine().selectTask("T_GCH_DAY1");
            holder[0].refreshGame();
        });
        Thread.sleep(600);
        shoot(holder[0], "out/real-event.png");

        SwingUtilities.invokeAndWait(() -> {
            holder[0].getEngine().selectOption(0);
            holder[0].refreshGame();
        });
        Thread.sleep(600);
        shoot(holder[0], "out/real-result.png");

        SwingUtilities.invokeAndWait(() -> {
            int guard = 0;
            while (holder[0].getEngine().getPhase() != week7.engine.GameEngine.PHASE_ENDED
                    && guard < 5000) {
                guard++;
                int phase = holder[0].getEngine().getPhase();
                if (phase == week7.engine.GameEngine.PHASE_OPTION) {
                    holder[0].getEngine().selectOption(0);
                } else if (phase == week7.engine.GameEngine.PHASE_RESULT) {
                    holder[0].getEngine().continueAfterResult();
                } else {
                    holder[0].getEngine().selectAction("E_ACTION_REST");
                }
            }
            holder[0].showEnding();
        });
        Thread.sleep(900);
        shoot(holder[0], "out/real-ending.png");

        SwingUtilities.invokeAndWait(() -> holder[0].dispose());
        System.exit(0);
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

    private static void shoot(MainFrame frame, String path) throws Exception {
        new File("out").mkdirs();
        java.awt.Point p = frame.getLocationOnScreen();
        Rectangle rect = new Rectangle(p.x, p.y, frame.getWidth(), frame.getHeight());
        BufferedImage image = new Robot().createScreenCapture(rect);
        ImageIO.write(image, "png", new File(path));
        System.out.println("已抓屏 " + path);
    }
}
