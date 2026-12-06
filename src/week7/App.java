package week7;

import week7.ui.MainFrame;

import javax.swing.SwingUtilities;

/** 程序入口：在 Swing 事件线程里打开主窗口。 */
public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new MainFrame().start();
            }
        });
    }
}
