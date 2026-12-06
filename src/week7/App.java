package week7;

import week7.content.BackgroundLibrary;
import week7.content.ContentLibrary;
import week7.content.EventLibrary;
import week7.content.LocationLibrary;
import week7.content.ScheduleLibrary;
import week7.content.TaskLibrary;
import week7.ui.MainFrame;
import week7.ui.Theme;

import javax.swing.SwingUtilities;

/**
 * App —— 程序入口（main 方法在这里）。
 *
 * 【为什么开局前先做一次内容自检】
 * 内容库是“数据”，很容易出现引用了不存在的任务/事件的问题。
 * 与其玩到第 6 天点提交的时候才崩，不如启动时先 validate 一遍，
 * 有问题直接抛异常并在控制台说清楚是哪个 ID。
 *
 * 【为什么用 SwingUtilities.invokeLater】
 * Swing 的所有界面操作都必须在“事件派发线程（EDT）”里做。
 * main 方法本身不在 EDT 上，所以用它把创建窗口这件事丢到 EDT 去执行。
 * 这是 Java Swing 的标准写法，不是本项目的特殊处理。
 */
public class App {

    public static void main(String[] args) {
        // 1) 内容自检（只在启动时做一次，很便宜）
        ContentLibrary.validate(EventLibrary.all(), TaskLibrary.all(), ScheduleLibrary.all());
        ContentLibrary.validateLocations(LocationLibrary.all(),
                EventLibrary.all(), TaskLibrary.all());
        // 2) 载入背景库（顺手确认它构造得没问题）
        BackgroundLibrary.all();

        // 3) 打开窗口
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Theme.applyGlobalLook();
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
            }
        });
    }
}
