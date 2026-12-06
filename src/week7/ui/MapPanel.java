package week7.ui;

import week7.content.Content;
import week7.model.Location;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** 用矩形画出的校园地图：点击地点就走过去，红点是玩家所在位置。 */
public class MapPanel extends JPanel {
    private final MainFrame frame;

    public MapPanel(MainFrame frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(620, 350));
        setBackground(new Color(225, 238, 220));
        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                for (Location l : Content.locations()) {
                    if (l.bounds.contains(e.getPoint())) frame.moveTo(l.id);
                }
            }
        });
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        String here = frame.getEngine().getState().location;
        for (Location l : Content.locations()) {
            Rectangle r = l.bounds;
            g.setColor(l.id.equals(here) ? new Color(255, 230, 160) : Color.WHITE);
            g.fillRect(r.x, r.y, r.width, r.height);
            g.setColor(Color.DARK_GRAY);
            g.drawRect(r.x, r.y, r.width, r.height);
            g.drawString(l.name, r.x + 10, r.y + 20);
            if (l.id.equals(here)) {
                g.setColor(Color.RED);
                g.fillOval(r.x + r.width / 2 - 8, r.y + r.height / 2 - 8, 16, 16);
            }
        }
    }
}
