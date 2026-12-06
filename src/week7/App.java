package week7;

import week7.ui.MainFrame;

import javax.swing.SwingUtilities;

/** 程序入口：java -jar Week7SurvivalTrial.jar */
public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
