package week7.ui;

import week7.content.LocationLibrary;
import week7.engine.GameEngine;
import week7.model.Location;
import week7.model.TravelResult;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

/**
 * CampusMapPanel draws the illustrated campus, the player, and destinations.
 *
 * A click selects a building, the player walks through the central plaza, and
 * the panel asks GameEngine to consume the trip time only after the movement
 * animation finishes. Every click follows the same route system, so no complex
 * pathfinding library is needed.
 */
public class CampusMapPanel extends JPanel {

    private MainFrame frame;
    private ArrayList<Location> locations;
    private BufferedImage mapImage;
    private PlayerSprite player;
    private Location currentLocation;
    private Location selectedLocation;
    private Runnable arrivalAction;
    private Timer movementTimer;
    private int animationTick;

    // These values convert mouse coordinates to the 1000 x 680 artwork.
    private double drawScale = 1.0;
    private int drawOffsetX;
    private int drawOffsetY;
    private boolean busy;

    public CampusMapPanel(MainFrame frame) {
        this.frame = frame;
        this.locations = LocationLibrary.all();
        this.mapImage = AssetLoader.load("map/campus.png");
        this.currentLocation = LocationLibrary.startingLocation();
        this.selectedLocation = currentLocation;
        this.player = new PlayerSprite(currentLocation.getWalkX(),
                currentLocation.getWalkY());
        setOpaque(true);
        setBackground(new Color(0x1E, 0x34, 0x2D));
        setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        setPreferredSize(new Dimension(560, 470));
        setToolTipText("Choose a building to walk there");

        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                handleMapClick(e.getX(), e.getY());
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            public void mouseMoved(MouseEvent e) {
                Location hit = locationAt(e.getX(), e.getY());
                setCursor(new Cursor(hit != null && !busy
                        ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });
    }

    /** Return the map to the dormitory when a new week starts. */
    public void resetToStart() {
        if (movementTimer != null) {
            movementTimer.stop();
        }
        busy = false;
        arrivalAction = null;
        currentLocation = LocationLibrary.startingLocation();
        selectedLocation = currentLocation;
        player.moveTo(currentLocation.getWalkX(), currentLocation.getWalkY());
        repaint();
    }

    public Location getCurrentLocation() {
        return currentLocation;
    }

    public Location getSelectedLocation() {
        return selectedLocation;
    }

    public boolean isBusy() {
        return busy;
    }

    /**
     * Start walking to a location.
     *
     * The optional action runs after the travel time has been consumed. A Todo
     * click uses it to open the task only after the character reaches the place
     * where that task belongs.
     */
    public void walkTo(Location destination, Runnable afterArrival) {
        if (destination == null || busy || frame.getEngine().getPhase()
                != GameEngine.PHASE_FREE) {
            return;
        }
        selectedLocation = destination;
        if (currentLocation.getId().equals(destination.getId())) {
            arrivalAction = afterArrival;
            runArrivalAction();
            repaint();
            return;
        }

        busy = true;
        arrivalAction = afterArrival;
        animationTick = 0;
        player.startRoute(buildRoute(destination));
        if (movementTimer == null) {
            movementTimer = new Timer(24, new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    tickMovement();
                }
            });
        }
        movementTimer.start();
        repaint();
    }

    /**
     * Complete the current walk immediately. This is used only by automated
     * UI tests, which otherwise keep the Swing event thread busy and prevent a
     * real Timer from firing.
     */
    public void finishMovementForTest() {
        if (busy) {
            if (movementTimer != null) {
                movementTimer.stop();
            }
            player.moveTo(selectedLocation.getWalkX(), selectedLocation.getWalkY());
            finishTravel();
        }
    }

    private ArrayList<Point> buildRoute(Location destination) {
        ArrayList<Point> route = new ArrayList<Point>();
        // Every route uses the central plaza. This fixed waypoint keeps the
        // player on paths and is much simpler than A* or graph search.
        route.add(new Point(LocationLibrary.HUB_X, LocationLibrary.HUB_Y));
        route.add(new Point(destination.getWalkX(), destination.getWalkY()));
        return route;
    }

    private void tickMovement() {
        boolean finished = player.update(7.2);
        animationTick++;
        repaint();
        if (finished) {
            movementTimer.stop();
            finishTravel();
        }
    }

    private void finishTravel() {
        Location from = currentLocation;
        int requested = travelMinutes(from, selectedLocation);
        TravelResult result = frame.getEngine().travel(requested);
        currentLocation = selectedLocation;
        busy = false;
        player.moveTo(currentLocation.getWalkX(), currentLocation.getWalkY());

        if (result.wasInterrupted()) {
            setToolTipText("Your walk was interrupted after "
                    + result.getUsedMinutes() + " minutes.");
        } else {
            setToolTipText("Arrived at " + currentLocation.getName());
        }
        runArrivalAction();
        repaint();
    }

    private void runArrivalAction() {
        Runnable action = arrivalAction;
        arrivalAction = null;
        if (action != null) {
            action.run();
        } else {
            frame.refreshGame();
        }
    }

    /**
     * Walking is calculated from route distance, not from animation frames.
     * The two-leg hub route gives short but meaningful campus trips.
     */
    private int travelMinutes(Location from, Location destination) {
        if (from == null || from.getId().equals(destination.getId())) {
            return 0;
        }
        double first = distance(from.getWalkX(), from.getWalkY(),
                LocationLibrary.HUB_X, LocationLibrary.HUB_Y);
        double second = distance(LocationLibrary.HUB_X, LocationLibrary.HUB_Y,
                destination.getWalkX(), destination.getWalkY());
        return Math.max(3, 2 + (int) Math.round((first + second) / 90.0));
    }

    private double distance(int x1, int y1, int x2, int y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        return Math.sqrt(dx * dx + dy * dy);
    }

    private void handleMapClick(int screenX, int screenY) {
        Location hit = locationAt(screenX, screenY);
        if (hit != null && !busy) {
            walkTo(hit, null);
        }
    }

    private Location locationAt(int screenX, int screenY) {
        int x = (int) Math.round((screenX - drawOffsetX) / drawScale);
        int y = (int) Math.round((screenY - drawOffsetY) / drawScale);
        for (int i = locations.size() - 1; i >= 0; i--) {
            if (locations.get(i).contains(x, y)) {
                return locations.get(i);
            }
        }
        return null;
    }

    public void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int margin = 14;
        int headerHeight = 48;
        int mapWidth = Math.max(1, getWidth() - margin * 2);
        int mapHeight = Math.max(1, getHeight() - headerHeight - margin * 2);
        drawScale = Math.min(mapWidth / (double) LocationLibrary.MAP_WIDTH,
                mapHeight / (double) LocationLibrary.MAP_HEIGHT);
        int scaledWidth = (int) Math.round(LocationLibrary.MAP_WIDTH * drawScale);
        int scaledHeight = (int) Math.round(LocationLibrary.MAP_HEIGHT * drawScale);
        drawOffsetX = margin + (mapWidth - scaledWidth) / 2;
        drawOffsetY = headerHeight + (mapHeight - scaledHeight) / 2;

        drawPanelHeader(g);
        if (mapImage != null) {
            g.drawImage(mapImage, drawOffsetX, drawOffsetY, scaledWidth, scaledHeight, null);
        } else {
            drawFallbackMap(g, drawOffsetX, drawOffsetY, scaledWidth, scaledHeight);
        }

        Graphics2D world = (Graphics2D) g.create();
        world.translate(drawOffsetX, drawOffsetY);
        world.scale(drawScale, drawScale);
        drawLocationOverlay(world);
        drawRoute(world);
        drawPlayer(world);
        world.dispose();

        drawCanvasFrame(g);
        drawMapStatus(g);
        g.dispose();
    }

    private void drawPanelHeader(Graphics2D g) {
        g.setColor(new Color(0xF7, 0xF0, 0xDF));
        g.setFont(new Font("Avenir Next", Font.BOLD, 17));
        g.drawString("WEEK 7 · CAMPUS", 20, 27);
        g.setColor(new Color(0xBF, 0xD3, 0xC2));
        g.setFont(Theme.TINY);
        String hint = busy ? "Walking to " + selectedLocation.getName()
                : "Click a building to move";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(hint, Math.max(20, getWidth() - fm.stringWidth(hint) - 20), 27);
    }

    private void drawLocationOverlay(Graphics2D g) {
        for (int i = 0; i < locations.size(); i++) {
            Location location = locations.get(i);
            java.awt.Rectangle bounds = location.getBounds();
            if (location == selectedLocation) {
                int pulse = 5 + (int) (Math.sin(animationTick * 0.18) * 2);
                g.setColor(new Color(0xFC, 0xE3, 0x9D, 130));
                g.setStroke(new BasicStroke(4));
                g.drawRoundRect(bounds.x - pulse, bounds.y - pulse,
                        bounds.width + pulse * 2, bounds.height + pulse * 2, 24, 24);
            }

            String label = location.getShortName();
            Font labelFont = new Font("Avenir Next", Font.BOLD, 13);
            g.setFont(labelFont);
            FontMetrics fm = g.getFontMetrics();
            int labelWidth = fm.stringWidth(label) + 18;
            int labelHeight = 24;
            int labelX = bounds.x + (bounds.width - labelWidth) / 2;
            int labelY = bounds.y + bounds.height + 6;
            g.setColor(new Color(0x1F, 0x37, 0x30, 218));
            g.fillRoundRect(labelX, labelY, labelWidth, labelHeight, 12, 12);
            g.setColor(new Color(0xFF, 0xFA, 0xEF));
            g.drawString(label, labelX + 9, labelY + 17);
        }
    }

    private void drawRoute(Graphics2D g) {
        if (!player.isWalking()) {
            return;
        }
        g.setColor(new Color(0xFF, 0xF6, 0xDF, 160));
        g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                1.0f, new float[]{3f, 13f}, animationTick * 0.3f));
        Path2D path = new Path2D.Double();
        path.moveTo(player.getX(), player.getY());
        path.lineTo(LocationLibrary.HUB_X, LocationLibrary.HUB_Y);
        path.lineTo(selectedLocation.getWalkX(), selectedLocation.getWalkY());
        g.draw(path);
    }

    private void drawPlayer(Graphics2D g) {
        int x = player.getX();
        int y = player.getY();
        int bob = player.isWalking() ? (player.getWalkFrame() / 4) % 2 : 0;
        g.setColor(new Color(18, 36, 30, 85));
        g.fillOval(x - 14, y + 9, 30, 11);

        g.setColor(new Color(0x1F, 0x2D, 0x2F));
        if ((player.getWalkFrame() / 3) % 2 == 0) {
            g.fillRoundRect(x - 8, y + 3, 6, 15, 5, 5);
            g.fillRoundRect(x + 3, y + 2, 6, 16, 5, 5);
        } else {
            g.fillRoundRect(x - 4, y + 2, 6, 16, 5, 5);
            g.fillRoundRect(x - 1, y + 3, 6, 15, 5, 5);
        }
        g.setColor(new Color(0xC5, 0x6F, 0x5F));
        g.fillRoundRect(x - 11, y - 19 - bob, 22, 26, 10, 10);
        g.setColor(new Color(0x51, 0x78, 0x69));
        g.fillRoundRect(x + 8, y - 14 - bob, 9, 19, 6, 6);
        g.setColor(new Color(0xDE, 0xA0, 0x7D));
        g.fillOval(x - 9, y - 40 - bob, 19, 20);
        g.setColor(new Color(0x35, 0x29, 0x27));
        g.fillOval(x - 10, y - 44 - bob, 21, 15);
        g.setColor(new Color(0xFF, 0xF8, 0xE8));
        g.fillOval(x - 7, y - 28 - bob, 4, 4);
    }

    private void drawMapStatus(Graphics2D g) {
        int width = Math.min(280, getWidth() - 32);
        int x = 16;
        int y = getHeight() - 39;
        g.setColor(new Color(0x1D, 0x35, 0x2E, 220));
        g.fillRoundRect(x, y, width, 26, 14, 14);
        g.setColor(new Color(0xF3, 0xE8, 0xD5));
        g.setFont(Theme.TINY);
        String status = "You are at " + currentLocation.getName();
        g.drawString(status, x + 12, y + 17);
    }

    private void drawCanvasFrame(Graphics2D g) {
        g.setColor(new Color(0xF3, 0xE9, 0xD5, 150));
        g.setStroke(new BasicStroke(1));
        g.drawRoundRect(drawOffsetX, drawOffsetY,
                (int) Math.round(LocationLibrary.MAP_WIDTH * drawScale),
                (int) Math.round(LocationLibrary.MAP_HEIGHT * drawScale), 22, 22);
    }

    /** Draw the campus with shapes if the optional PNG map cannot be found. */
    private void drawFallbackMap(Graphics2D g, int x, int y, int width, int height) {
        g.setColor(new Color(0xA9, 0xC8, 0x9F));
        g.fillRoundRect(x, y, width, height, 22, 22);
        g.setColor(new Color(0xDE, 0xD2, 0xB8));
        g.fillOval(x + width / 2 - 45, y + height / 2 - 45, 90, 90);
        for (int i = 0; i < locations.size(); i++) {
            java.awt.Rectangle b = locations.get(i).getBounds();
            int bx = x + (int) (b.x * drawScale);
            int by = y + (int) (b.y * drawScale);
            g.setColor(new Color(0xF0, 0xE2, 0xC8));
            g.fillRoundRect(bx, by, (int) (b.width * drawScale),
                    (int) (b.height * drawScale), 18, 18);
        }
    }
}
