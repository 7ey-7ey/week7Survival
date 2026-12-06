package week7.ui;

import week7.engine.GameEngine;
import week7.model.Location;
import week7.model.LocationActivity;
import week7.model.Task;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

/**
 * LocationPanel shows the selected place, its illustration, and its activities.
 *
 * It never changes Stats directly. A click passes the activity's existing task
 * or event ID to GamePanel, which then calls GameEngine.
 */
public class LocationPanel extends JPanel {

    private MainFrame frame;
    private GamePanel gamePanel;
    private Location currentLocation;
    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private JTextArea descriptionLabel;
    private JPanel activityList;
    private LocationArtPanel artPanel;
    private final ArrayList<JButton> activityButtons = new ArrayList<JButton>();

    public LocationPanel(MainFrame frame, GamePanel gamePanel) {
        this.frame = frame;
        this.gamePanel = gamePanel;
        setLayout(new BorderLayout(0, 10));
        setBackground(Theme.CARD);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xC8, 0xC1, 0xAF)),
                Theme.pad(12, 12, 12, 12)));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("YOUR NEXT STOP");
        eyebrow.setFont(new Font("Avenir Next", Font.BOLD, 11));
        eyebrow.setForeground(new Color(0x91, 0x78, 0x57));
        eyebrow.setAlignmentX(LEFT_ALIGNMENT);
        titleLabel = new JLabel("Dormitory");
        titleLabel.setFont(new Font("Georgia", Font.BOLD, 22));
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        subtitleLabel = new JLabel("A place to pause");
        subtitleLabel.setFont(Theme.TINY);
        subtitleLabel.setForeground(Theme.MUTED);
        subtitleLabel.setAlignmentX(LEFT_ALIGNMENT);
        head.add(eyebrow);
        head.add(Box.createVerticalStrut(2));
        head.add(titleLabel);
        head.add(subtitleLabel);

        artPanel = new LocationArtPanel();
        artPanel.setPreferredSize(new Dimension(280, 128));

        descriptionLabel = new JTextArea();
        descriptionLabel.setEditable(false);
        descriptionLabel.setOpaque(false);
        descriptionLabel.setLineWrap(true);
        descriptionLabel.setWrapStyleWord(true);
        descriptionLabel.setFont(Theme.SMALL);
        descriptionLabel.setForeground(Theme.MUTED);
        descriptionLabel.setBorder(BorderFactory.createEmptyBorder());
        descriptionLabel.setPreferredSize(new Dimension(270, 56));

        activityList = new JPanel();
        activityList.setLayout(new BoxLayout(activityList, BoxLayout.Y_AXIS));
        activityList.setOpaque(false);
        JScrollPane activityScroll = new JScrollPane(activityList);
        activityScroll.setBorder(BorderFactory.createEmptyBorder());
        activityScroll.getViewport().setBackground(Theme.CARD);
        activityScroll.getVerticalScrollBar().setUnitIncrement(14);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(head, BorderLayout.NORTH);
        top.add(artPanel, BorderLayout.CENTER);
        top.add(descriptionLabel, BorderLayout.SOUTH);

        JPanel activities = new JPanel(new BorderLayout(0, 6));
        activities.setOpaque(false);
        JLabel actionTitle = new JLabel("THINGS TO DO");
        actionTitle.setFont(new Font("Avenir Next", Font.BOLD, 11));
        actionTitle.setForeground(new Color(0x90, 0x76, 0x54));
        activities.add(actionTitle, BorderLayout.NORTH);
        activities.add(activityScroll, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(activities, BorderLayout.CENTER);
    }

    /** Rebuild the card after a destination, time, or game phase change. */
    public void refresh(Location location) {
        currentLocation = location;
        if (location == null) {
            return;
        }
        titleLabel.setText(location.getName());
        subtitleLabel.setText(gamePanel.getMapPanel().isBusy()
                ? "Walking there now…" : "Campus life · selected location");
        descriptionLabel.setText(location.getDescription());
        artPanel.setImage(AssetLoader.load("locations/" + location.getImageName()),
                location.getName());

        activityList.removeAll();
        activityButtons.clear();
        GameEngine engine = frame.getEngine();
        boolean free = engine.getPhase() == GameEngine.PHASE_FREE
                && !gamePanel.getMapPanel().isBusy();

        for (int i = 0; i < location.getActivities().size(); i++) {
            final LocationActivity activity = location.getActivities().get(i);
            boolean available = isAvailable(activity, engine);
            JPanel row = new JPanel();
            row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
            row.setOpaque(false);
            row.setAlignmentX(LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));

            JButton button = new JButton(activity.getLabel());
            button.setFont(new Font("Microsoft YaHei", Font.BOLD, 13));
            button.setForeground(available && free ? Theme.TEXT : Theme.MUTED);
            button.setBackground(new Color(0xF6, 0xF2, 0xE8));
            button.setOpaque(true);
            button.setFocusPainted(false);
            button.setHorizontalAlignment(JButton.LEFT);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0xDB, 0xD3, 0xC1)),
                    Theme.pad(6, 10, 6, 10)));
            button.setAlignmentX(LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            button.setPreferredSize(new Dimension(250, 32));
            button.setEnabled(available && free);
            if (free && available) {
                button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            }
            button.addActionListener(e -> gamePanel.startLocationActivity(activity));
            activityButtons.add(button);

            String meta;
            if (!available) {
                meta = "Not available now";
            } else {
                meta = activity.getTimeText() + "  ·  " + activity.getEffectText();
            }
            JLabel detail = new JLabel(meta);
            detail.setFont(Theme.TINY);
            detail.setForeground(new Color(0x79, 0x83, 0x73));
            detail.setAlignmentX(LEFT_ALIGNMENT);

            row.add(button);
            row.add(Box.createVerticalStrut(3));
            row.add(detail);
            row.add(Box.createVerticalStrut(7));
            activityList.add(row);
        }
        if (location.getActivities().isEmpty()) {
            JLabel empty = new JLabel("Nothing scheduled here right now.");
            empty.setFont(Theme.SMALL);
            empty.setForeground(Theme.MUTED);
            activityList.add(empty);
        }
        activityList.revalidate();
        activityList.repaint();
        revalidate();
        repaint();
    }

    private boolean isAvailable(LocationActivity activity, GameEngine engine) {
        if (activity.usesTask()) {
            Task task = engine.getState().getTask(activity.getTaskId());
            return task != null && task.canWork();
        }
        return activity.getEventId() != null
                && engine.canStartAction(activity.getEventId());
    }

    public ArrayList<JButton> getActivityButtons() {
        return activityButtons;
    }

    /** Small image viewport that crops without changing the image proportions. */
    private static class LocationArtPanel extends JPanel {
        private BufferedImage image;
        private String fallbackTitle = "DKU";

        LocationArtPanel() {
            setOpaque(true);
            setBackground(new Color(0xD9, 0xE5, 0xD4));
        }

        void setImage(BufferedImage image, String title) {
            this.image = image;
            this.fallbackTitle = title;
            repaint();
        }

        public void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            java.awt.Shape clip = new java.awt.geom.RoundRectangle2D.Float(
                    0, 0, getWidth(), getHeight(), 16, 16);
            g.clip(clip);
            if (image == null) {
                AssetLoader.drawFallback(g, 0, 0, getWidth(), getHeight(), fallbackTitle);
            } else {
                double scale = Math.max(getWidth() / (double) image.getWidth(),
                        getHeight() / (double) image.getHeight());
                int w = (int) Math.ceil(image.getWidth() * scale);
                int h = (int) Math.ceil(image.getHeight() * scale);
                g.drawImage(image, (getWidth() - w) / 2, (getHeight() - h) / 2,
                        w, h, null);
            }
            g.setColor(new Color(24, 51, 42, 58));
            g.fillRect(0, getHeight() - 30, getWidth(), 30);
            g.setColor(new Color(255, 249, 236));
            g.setFont(Theme.SMALL);
            g.drawString(fallbackTitle, 12, getHeight() - 10);
            g.dispose();
        }
    }
}
