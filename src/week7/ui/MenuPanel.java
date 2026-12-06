package week7.ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * MenuPanel introduces the campus simulation over the illustrated campus map.
 *
 * The map is painted without stretching. A soft dark gradient on the left
 * keeps the cream information card readable while leaving the campus visible.
 */
public class MenuPanel extends JPanel {

    private BufferedImage campus = AssetLoader.load("map/campus.png");

    public MenuPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setOpaque(true);
        setBackground(new Color(0x24, 0x39, 0x32));
        setBorder(Theme.pad(44, 52, 44, 52));

        MenuCard card = new MenuCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(505, 570));
        card.setMaximumSize(new Dimension(505, 570));

        SealPanel seal = new SealPanel();
        seal.setPreferredSize(new Dimension(74, 74));
        seal.setMaximumSize(new Dimension(74, 74));
        seal.setAlignmentX(LEFT_ALIGNMENT);

        JLabel overline = new JLabel("A SEVEN-DAY CAMPUS SIMULATION");
        overline.setFont(new Font("Avenir Next", Font.BOLD, 11));
        overline.setForeground(new Color(0x8A, 0x70, 0x4F));
        overline.setAlignmentX(LEFT_ALIGNMENT);

        JLabel title1 = new JLabel("DKU CAMPUS LIFE");
        title1.setFont(new Font("Georgia", Font.BOLD, 34));
        title1.setForeground(Theme.TEXT);
        title1.setAlignmentX(LEFT_ALIGNMENT);

        JLabel title2 = new JLabel("WEEK 7 SURVIVAL TRIAL");
        title2.setFont(new Font("Georgia", Font.BOLD, 21));
        title2.setForeground(Theme.ACCENT);
        title2.setAlignmentX(LEFT_ALIGNMENT);

        JLabel range = new JLabel("12/04 — 12/10  ·  7 DAYS  ·  7 PLACES  ·  6 STATS");
        range.setFont(new Font("Avenir Next", Font.BOLD, 11));
        range.setForeground(new Color(0x8A, 0x84, 0x76));
        range.setAlignmentX(LEFT_ALIGNMENT);

        JPanel divider = new JPanel();
        divider.setBackground(new Color(0xD8, 0xCE, 0xBA));
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setPreferredSize(new Dimension(400, 1));
        divider.setAlignmentX(LEFT_ALIGNMENT);

        JTextArea intro = new JTextArea("You are Lin Zhixia, a second-year student living "
                + "through the most crowded week of the term. Walk between buildings, "
                + "choose what deserves your time, and keep your academic and personal "
                + "life moving together.");
        intro.setEditable(false);
        intro.setOpaque(false);
        intro.setLineWrap(true);
        intro.setWrapStyleWord(true);
        intro.setBorder(null);
        intro.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        intro.setForeground(new Color(0x4D, 0x55, 0x4E));
        intro.setAlignmentX(LEFT_ALIGNMENT);
        intro.setMaximumSize(new Dimension(430, 92));
        intro.setPreferredSize(new Dimension(430, 82));

        JLabel local = new JLabel("周五早上开始 · 每一次行动都会推进游戏时间 · 周四 24:00 结算");
        local.setFont(Theme.SMALL);
        local.setForeground(Theme.MUTED);
        local.setAlignmentX(LEFT_ALIGNMENT);

        JButton start = Theme.primaryButton("开始第七周");
        start.setAlignmentX(LEFT_ALIGNMENT);
        start.setMaximumSize(new Dimension(430, 44));
        start.setPreferredSize(new Dimension(430, 44));
        start.addActionListener(e -> frame.showSetup());

        JButton quit = Theme.button("退出游戏");
        quit.setAlignmentX(LEFT_ALIGNMENT);
        quit.setMaximumSize(new Dimension(430, 36));
        quit.setPreferredSize(new Dimension(430, 36));
        quit.addActionListener(e -> System.exit(0));

        card.add(seal);
        card.add(Box.createVerticalStrut(12));
        card.add(overline);
        card.add(Box.createVerticalStrut(5));
        card.add(title1);
        card.add(Box.createVerticalStrut(2));
        card.add(title2);
        card.add(Box.createVerticalStrut(9));
        card.add(range);
        card.add(Box.createVerticalStrut(18));
        card.add(divider);
        card.add(Box.createVerticalStrut(18));
        card.add(intro);
        card.add(Box.createVerticalStrut(10));
        card.add(local);
        card.add(Box.createVerticalGlue());
        card.add(start);
        card.add(Box.createVerticalStrut(9));
        card.add(quit);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(card, BorderLayout.WEST);
        add(wrap, BorderLayout.CENTER);
    }

    public void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (campus != null) {
            double scale = Math.max(getWidth() / (double) campus.getWidth(),
                    getHeight() / (double) campus.getHeight());
            int width = (int) Math.ceil(campus.getWidth() * scale);
            int height = (int) Math.ceil(campus.getHeight() * scale);
            g.drawImage(campus, (getWidth() - width) / 2,
                    (getHeight() - height) / 2, width, height, null);
        } else {
            g.setColor(new Color(0xA8, 0xC6, 0x9F));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
        g.setPaint(new GradientPaint(0, 0, new Color(24, 45, 37, 205),
                getWidth() * 0.68f, 0, new Color(24, 45, 37, 25)));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(new Color(24, 45, 37, 60));
        g.fillRect(0, getHeight() - 48, getWidth(), 48);
        g.setColor(new Color(0xF2, 0xE8, 0xD4));
        g.setFont(Theme.SMALL);
        g.drawString("DUKE KUNSHAN UNIVERSITY  ·  CAMPUS LIFE SIMULATOR", 52, getHeight() - 20);
        g.dispose();
    }

    private static class MenuCard extends JPanel {
        MenuCard() {
            setOpaque(false);
            setBorder(Theme.pad(30, 32, 28, 32));
        }

        public void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0xFB, 0xF7, 0xEC));
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
            g.setColor(new Color(0xC9, 0xBE, 0xA9));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class SealPanel extends JPanel {
        private BufferedImage image = AssetLoader.load("ui/campus_seal.png");

        SealPanel() {
            setOpaque(false);
        }

        public void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            if (image != null) {
                g.drawImage(image, 2, 2, 70, 70, null);
            } else {
                g.setColor(Theme.ACCENT);
                g.fillOval(2, 2, 70, 70);
                g.setColor(Color.WHITE);
                g.setFont(new Font("Avenir Next", Font.BOLD, 16));
                g.drawString("DKU", 20, 43);
            }
            g.dispose();
        }
    }
}
