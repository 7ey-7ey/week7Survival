package week7.ui;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.BorderLayout;

/**
 * StatBar —— 顶部那一小块“数值名 + 数字 + 进度条”。
 *
 * 视觉上刻意做了三件事，都是为了在六个并排时不显得散：
 *  1) 名字和数字**挨在一起**（"学业 50"），不要一个在最左一个在最右，
 *     否则六组横排时数字会离名字很远，读起来像两列数字；
 *  2) 数字用等宽字体（Consolas），位数变化时不会左右跳；
 *  3) 数字的宽度写死 46px，避免窗口变窄时被挤成一条缝。
 *
 * 【对应课程知识点】Lecture 4 inheritance：继承 JPanel，复用容器能力。
 */
public class StatBar extends JPanel {

    private JLabel valueLabel;
    private JProgressBar bar;

    public StatBar(String name, java.awt.Color color, boolean moneyMode) {
        setLayout(new BorderLayout(0, 5));
        setOpaque(false);

        // 上半行：名字 + 数字，从左往右连着排
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        top.setOpaque(false);

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(Theme.SMALL);
        nameLabel.setForeground(Theme.MUTED);

        valueLabel = new JLabel("0");
        valueLabel.setFont(new Font("Consolas", Font.BOLD, 14));
        valueLabel.setForeground(Theme.TEXT);
        valueLabel.setPreferredSize(new Dimension(moneyMode ? 58 : 34, 18));

        top.add(nameLabel);
        top.add(valueLabel);

        add(top, BorderLayout.NORTH);

        if (!moneyMode) {
            bar = new JProgressBar(0, 100);
            bar.setValue(0);
            bar.setForeground(color);
            bar.setBackground(Theme.TRACK);
            bar.setBorderPainted(false);
            bar.setStringPainted(false);
            bar.setPreferredSize(new Dimension(120, 6));
            add(bar, BorderLayout.CENTER);
        } else {
            // 金钱没有“百分比”，放一条占位保证六格高度一致
            JPanel spacer = new JPanel();
            spacer.setOpaque(false);
            spacer.setPreferredSize(new Dimension(120, 6));
            add(spacer, BorderLayout.CENTER);
        }
    }

    /** 普通数值：更新数字与进度条。 */
    public void updateValue(int value) {
        valueLabel.setText("" + value);
        if (bar != null) {
            bar.setValue(value);
        }
    }

    /** 金钱：显示成 ¥ 金额。 */
    public void updateMoney(int money) {
        valueLabel.setText("¥" + money);
        if (bar != null) {
            bar.setValue(0);
        }
    }
}
