package week7.ui;

import week7.engine.GameEngine;
import week7.model.GameState;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * GameHUD draws the compact status bar at the top of the simulation.
 *
 * All displayed values are read from GameState. The HUD never writes to the
 * model, which keeps the UI layer separate from the engine and its tests.
 */
public class GameHUD extends JPanel {

    private GameEngine engine;

    public GameHUD() {
        setOpaque(true);
        setBackground(new Color(0x25, 0x3A, 0x34));
    }

    public void setEngine(GameEngine engine) {
        this.engine = engine;
        repaint();
    }

    public void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        if (engine == null) {
            g.dispose();
            return;
        }

        GameState state = engine.getState();
        int width = getWidth();
        int height = getHeight();

        g.setColor(new Color(0xF6, 0xED, 0xDA));
        g.setFont(new Font("Avenir Next", Font.BOLD, 18));
        g.drawString("DKU / CAMPUS LIFE", 20, 28);
        g.setColor(new Color(0xA9, 0xC5, 0xB1));
        g.setFont(Theme.TINY);
        g.drawString(engine.getTimeText(), 20, 49);
        g.setColor(new Color(0xD8, 0xC8, 0xAD));
        String next = "NEXT · " + engine.getNextScheduleText();
        g.drawString(shorten(next, 44), 20, 68);

        int statsX = Math.max(450, width - 596);
        int weatherX = Math.max(310, statsX - 205);
        drawCloud(g, weatherX, 34);
        g.setColor(new Color(0xE5, 0xEE, 0xE6));
        g.setFont(Theme.SMALL);
        g.drawString("Overcast", weatherX + 32, 34);
        g.setColor(new Color(0xB9, 0xCB, 0xBF));
        g.setFont(Theme.TINY);
        g.drawString("12°C  ·  light wind", weatherX + 32, 51);

        int available = width - statsX - 16;
        int gap = 7;
        int cell = (available - gap * 5) / 6;
        drawStat(g, statsX, 17, cell, "ACADEMIC", state.stats.getAcademic(),
                new Color(0x7D, 0xAD, 0xD8), false);
        drawStat(g, statsX + (cell + gap), 17, cell, "STRESS",
                state.stats.getStress(), new Color(0xD7, 0x8A, 0x76), false);
        drawStat(g, statsX + (cell + gap) * 2, 17, cell, "ENERGY",
                state.stats.getEnergy(), new Color(0x89, 0xC0, 0x8F), false);
        drawStat(g, statsX + (cell + gap) * 3, 17, cell, "LIFE",
                state.stats.getLife(), new Color(0xC4, 0xA2, 0xDA), false);
        drawStat(g, statsX + (cell + gap) * 4, 17, cell, "HEALTH",
                state.stats.getHealth(), new Color(0x75, 0xC3, 0xB9), false);
        drawStat(g, statsX + (cell + gap) * 5, 17, cell, "MONEY",
                state.stats.getMoney(), new Color(0xE7, 0xBB, 0x72), true);

        g.setColor(new Color(255, 255, 255, 28));
        g.fillRect(0, height - 1, width, 1);
        g.dispose();
    }

    private void drawStat(Graphics2D g, int x, int y, int width, String name,
                          int value, Color color, boolean money) {
        g.setColor(new Color(43, 63, 56));
        g.fillRoundRect(x, y, width, 58, 13, 13);
        g.setFont(new Font("Avenir Next", Font.BOLD, 9));
        g.setColor(new Color(0xB2, 0xC6, 0xB8));
        g.drawString(name, x + 10, y + 16);
        g.setFont(new Font("Avenir Next", Font.BOLD, 17));
        g.setColor(new Color(0xFF, 0xFA, 0xED));
        String valueText = money ? "¥" + value : "" + value;
        g.drawString(valueText, x + 10, y + 39);

        if (!money) {
            g.setColor(new Color(255, 255, 255, 27));
            g.fillRoundRect(x + 10, y + 47, Math.max(10, width - 20), 4, 4, 4);
            g.setColor(color);
            int fill = (int) Math.round((width - 20) * value / 100.0);
            g.fillRoundRect(x + 10, y + 47, Math.max(1, fill), 4, 4, 4);
        } else {
            g.setColor(new Color(255, 255, 255, 27));
            g.fillRoundRect(x + 10, y + 47, Math.max(10, width - 20), 4, 4, 4);
        }
    }

    private void drawCloud(Graphics2D g, int x, int y) {
        g.setColor(new Color(0xC9, 0xD9, 0xD3));
        g.fillOval(x, y, 20, 16);
        g.fillOval(x + 12, y - 5, 24, 22);
        g.fillOval(x + 28, y + 2, 17, 14);
        g.setColor(new Color(0xA4, 0xBC, 0xB2));
        g.setStroke(new BasicStroke(2));
        g.drawLine(x + 12, y + 25, x + 9, y + 33);
        g.drawLine(x + 26, y + 25, x + 23, y + 33);
    }

    private String shorten(String text, int limit) {
        if (text.length() <= limit) {
            return text;
        }
        return text.substring(0, limit - 1) + "…";
    }
}
