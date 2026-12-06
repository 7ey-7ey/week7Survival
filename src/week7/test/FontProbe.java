package week7.test;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Font;
import java.awt.FontMetrics;

/**
 * FontProbe —— 量一量“这段文字在这种字体下到底要多宽”。
 *
 * 做界面的时候最容易犯的错是“以为放得下”：中文比英文宽得多，
 * 一个 15 个中文字的标题在 18pt 下可能要 300px 以上。
 * 这个工具把要用的字号和实际文字宽度都打出来，方便核对布局留的宽度够不够。
 */
public class FontProbe {

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JLabel probe = new JLabel("x");
            String[] samples = {
                    "Simulation Day 1：研究展示准备",
                    "CS201 Final Project 准备",
                    "CS201 复习（Map / Hash Table / 期末）",
                    "STATS102 Recitation 备课",
                    "先决定你是一个什么样的人，再开始第七周。属性点总数不能超过 17 点。"
            };
            int[] sizes = {12, 13, 14, 15, 18, 22};
            for (int s = 0; s < sizes.length; s++) {
                Font f = new Font("Microsoft YaHei", Font.BOLD, sizes[s]);
                probe.setFont(f);
                FontMetrics fm = probe.getFontMetrics(f);
                System.out.println("--- " + sizes[s] + "pt bold");
                for (int i = 0; i < samples.length; i++) {
                    System.out.println("    " + fm.stringWidth(samples[i]) + "px  " + samples[i]);
                }
            }
        });
        System.exit(0);
    }
}
