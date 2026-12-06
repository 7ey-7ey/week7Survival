package week7.ui;

import week7.content.LocationLibrary;
import week7.engine.GameEngine;
import week7.model.EventDefinition;
import week7.model.GameState;
import week7.model.Location;
import week7.model.LocationActivity;
import week7.model.Option;
import week7.model.Task;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

/**
 * GamePanel is the main campus-life simulation screen.
 *
 * Layout:
 *   top     date, weather, and six compact status meters
 *   left    student portrait, identity, weekly focus, and Todo list
 *   center  illustrated campus map; events open as an overlaid story card
 *   right   selected location illustration, description, and activities
 *   bottom  inventory, schedule, notifications, and turn information
 *
 * The panel only reads state from GameEngine and calls engine methods. It never
 * edits academic performance, stress, energy, money, or task progress itself.
 */
public class GamePanel extends JPanel {

    private MainFrame frame;
    private GameState displayedState;

    private GameHUD hud;
    private CampusMapPanel mapPanel;
    private LocationPanel locationPanel;

    private JPanel profileCard;
    private JLabel roleLabel;
    private JLabel statusLabel;
    private JPanel todoPanel;
    private JTextArea goalArea;

    private JPanel centerArea;
    private JPanel eventCard;
    private JTextArea eventTitle;
    private JLabel eventSubtitle;
    private JTextArea eventBody;
    private EventArtStrip eventArt;
    private JPanel optionPanel;

    private JLabel notificationLabel;
    private JLabel scheduleLabel;
    private final ArrayList<JButton> taskButtons = new ArrayList<JButton>();
    private final ArrayList<JButton> optionButtons = new ArrayList<JButton>();
    private final ArrayList<JButton> actionButtons = new ArrayList<JButton>();

    public GamePanel(MainFrame frame) {
        this.frame = frame;
        setBackground(new Color(0xE7, 0xE1, 0xD3));
        setLayout(new BorderLayout(0, 10));
        setBorder(Theme.pad(12, 14, 12, 14));

        hud = new GameHUD();
        hud.setPreferredSize(new Dimension(100, 88));

        mapPanel = new CampusMapPanel(frame);
        locationPanel = new LocationPanel(frame, this);
        locationPanel.setPreferredSize(new Dimension(300, 100));

        add(hud, BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(10, 0));
        center.setOpaque(false);
        center.add(buildLeftRail(), BorderLayout.WEST);

        centerArea = new JPanel(new BorderLayout(0, 8));
        centerArea.setOpaque(false);
        centerArea.add(mapPanel, BorderLayout.CENTER);
        eventCard = buildEventCard();
        eventCard.setVisible(false);
        centerArea.add(eventCard, BorderLayout.SOUTH);
        center.add(centerArea, BorderLayout.CENTER);
        center.add(locationPanel, BorderLayout.EAST);
        return center;
    }

    private JPanel buildLeftRail() {
        JPanel rail = new JPanel(new BorderLayout(0, 9));
        rail.setOpaque(false);
        rail.setPreferredSize(new Dimension(208, 100));

        profileCard = new JPanel(new BorderLayout(0, 5));
        profileCard.setBackground(new Color(0xF8, 0xF2, 0xE5));
        profileCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xC9, 0xC1, 0xAE)),
                Theme.pad(8, 8, 8, 8)));

        PortraitPanel portrait = new PortraitPanel();
        portrait.setPreferredSize(new Dimension(188, 105));
        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("LIN ZHIXIA");
        name.setFont(new Font("Georgia", Font.BOLD, 17));
        name.setForeground(Theme.TEXT);
        roleLabel = new JLabel("Second-year student");
        roleLabel.setFont(Theme.TINY);
        roleLabel.setForeground(new Color(0x8D, 0x76, 0x58));
        statusLabel = new JLabel("Finding a rhythm");
        statusLabel.setFont(Theme.TINY);
        statusLabel.setForeground(Theme.MUTED);
        identity.add(name);
        identity.add(roleLabel);
        identity.add(Box.createVerticalStrut(3));
        identity.add(statusLabel);

        profileCard.add(portrait, BorderLayout.NORTH);
        profileCard.add(identity, BorderLayout.CENTER);

        todoPanel = new JPanel();
        todoPanel.setOpaque(false);
        todoPanel.setLayout(new BoxLayout(todoPanel, BoxLayout.Y_AXIS));
        JScrollPane todoScroll = new JScrollPane(todoPanel);
        todoScroll.setBorder(BorderFactory.createEmptyBorder());
        todoScroll.getViewport().setBackground(new Color(0xE7, 0xE1, 0xD3));
        todoScroll.getVerticalScrollBar().setUnitIncrement(14);

        JPanel tasks = new JPanel(new BorderLayout(0, 7));
        tasks.setOpaque(false);
        JLabel focusLabel = new JLabel("WEEKLY FOCUS");
        focusLabel.setFont(new Font("Avenir Next", Font.BOLD, 11));
        focusLabel.setForeground(new Color(0x8B, 0x72, 0x50));
        tasks.add(focusLabel, BorderLayout.NORTH);
        tasks.add(todoScroll, BorderLayout.CENTER);

        JPanel goals = new JPanel(new BorderLayout(0, 5));
        goals.setBackground(new Color(0xF8, 0xF2, 0xE5));
        goals.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xC9, 0xC1, 0xAE)),
                Theme.pad(8, 9, 8, 9)));
        JLabel goalsTitle = new JLabel("CURRENT GOALS");
        goalsTitle.setFont(new Font("Avenir Next", Font.BOLD, 11));
        goalsTitle.setForeground(new Color(0x8B, 0x72, 0x50));
        goalArea = Theme.paragraph("", Theme.MUTED, Theme.TINY, 3);
        goals.add(goalsTitle, BorderLayout.NORTH);
        goals.add(goalArea, BorderLayout.CENTER);
        goals.setPreferredSize(new Dimension(200, 96));

        rail.add(profileCard, BorderLayout.NORTH);
        rail.add(tasks, BorderLayout.CENTER);
        rail.add(goals, BorderLayout.SOUTH);
        return rail;
    }

    private JPanel buildEventCard() {
        JPanel card = new JPanel(new BorderLayout(10, 8));
        card.setBackground(new Color(0xFA, 0xF5, 0xE9));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x92, 0x72, 0x53), 1),
                Theme.pad(10, 12, 10, 12)));
        card.setPreferredSize(new Dimension(100, 235));

        eventArt = new EventArtStrip();
        eventArt.setPreferredSize(new Dimension(130, 92));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        eventTitle = new JTextArea("自由时间");
        eventTitle.setEditable(false);
        eventTitle.setOpaque(false);
        eventTitle.setLineWrap(true);
        eventTitle.setWrapStyleWord(true);
        eventTitle.setFont(new Font("Georgia", Font.BOLD, 18));
        eventTitle.setForeground(new Color(0x2B, 0x3F, 0x37));
        eventTitle.setAlignmentX(LEFT_ALIGNMENT);
        eventTitle.setBorder(BorderFactory.createEmptyBorder());
        eventTitle.setRows(2);
        eventTitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        eventTitle.setPreferredSize(new Dimension(280, 40));
        eventSubtitle = new JLabel(" ");
        eventSubtitle.setFont(Theme.TINY);
        eventSubtitle.setForeground(new Color(0x8E, 0x76, 0x58));
        eventSubtitle.setAlignmentX(LEFT_ALIGNMENT);
        heading.add(eventTitle);
        heading.add(Box.createVerticalStrut(2));
        heading.add(eventSubtitle);

        JPanel artAndHeading = new JPanel(new BorderLayout(10, 0));
        artAndHeading.setOpaque(false);
        artAndHeading.add(eventArt, BorderLayout.WEST);
        artAndHeading.add(heading, BorderLayout.CENTER);

        eventBody = new JTextArea();
        eventBody.setEditable(false);
        eventBody.setLineWrap(true);
        eventBody.setWrapStyleWord(true);
        eventBody.setFont(Theme.SMALL);
        eventBody.setForeground(Theme.TEXT);
        eventBody.setBackground(new Color(0xF4, 0xEE, 0xE0));
        eventBody.setBorder(Theme.pad(7, 9, 7, 9));
        JScrollPane bodyScroll = new JScrollPane(eventBody);
        bodyScroll.setBorder(BorderFactory.createEmptyBorder());
        bodyScroll.getViewport().setBackground(new Color(0xF4, 0xEE, 0xE0));
        bodyScroll.setPreferredSize(new Dimension(100, 78));

        optionPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        optionPanel.setOpaque(false);

        JPanel main = new JPanel(new BorderLayout(0, 7));
        main.setOpaque(false);
        main.add(artAndHeading, BorderLayout.NORTH);
        main.add(bodyScroll, BorderLayout.CENTER);
        main.add(optionPanel, BorderLayout.SOUTH);

        card.add(main, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setBackground(new Color(0xF8, 0xF2, 0xE5));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xC9, 0xC1, 0xAE)),
                Theme.pad(6, 10, 6, 10)));
        bar.setPreferredSize(new Dimension(100, 46));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        left.setOpaque(false);
        JButton inventory = chipButton("INVENTORY");
        inventory.addActionListener(e -> showInventory());
        JButton character = chipButton("CHARACTER");
        character.addActionListener(e -> showCharacter());
        JButton schedule = chipButton("SCHEDULE");
        schedule.addActionListener(e -> showSchedule());
        left.add(inventory);
        left.add(character);
        left.add(schedule);

        notificationLabel = new JLabel("No new notifications");
        notificationLabel.setFont(Theme.TINY);
        notificationLabel.setForeground(new Color(0x7B, 0x6F, 0x5C));
        scheduleLabel = new JLabel("TURN-BASED · actions advance time");
        scheduleLabel.setFont(Theme.TINY);
        scheduleLabel.setForeground(new Color(0x7B, 0x6F, 0x5C));
        scheduleLabel.setHorizontalAlignment(JLabel.RIGHT);

        bar.add(left, BorderLayout.WEST);
        bar.add(notificationLabel, BorderLayout.CENTER);
        bar.add(scheduleLabel, BorderLayout.EAST);
        return bar;
    }

    private JButton chipButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Avenir Next", Font.BOLD, 11));
        b.setForeground(new Color(0x4D, 0x69, 0x5D));
        b.setBackground(new Color(0xE5, 0xEB, 0xDF));
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xC7, 0xD1, 0xC2)),
                Theme.pad(4, 8, 4, 8)));
        b.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return b;
    }

    /**
     * Start a task from the left panel.
     *
     * If the task belongs somewhere else, the student first walks there. The
     * work event opens only after travel time has been applied by the engine.
     */
    private void startTask(Task task) {
        GameEngine engine = frame.getEngine();
        if (engine.getPhase() != GameEngine.PHASE_FREE
                || mapPanel.isBusy() || !task.canWork()) {
            return;
        }
        Location location = LocationLibrary.locationForTask(task.getId());
        if (mapPanel.getCurrentLocation().getId().equals(location.getId())) {
            engine.selectTask(task.getId());
            refreshAll();
            return;
        }
        mapPanel.walkTo(location, new Runnable() {
            public void run() {
                frame.getEngine().selectTask(task.getId());
                refreshAll();
            }
        });
        refreshAll();
    }

    /** Called by LocationPanel when the player chooses a visible activity. */
    public void startLocationActivity(LocationActivity activity) {
        GameEngine engine = frame.getEngine();
        if (engine.getPhase() != GameEngine.PHASE_FREE || mapPanel.isBusy()) {
            return;
        }
        if (activity.usesTask()) {
            Task task = engine.getState().getTask(activity.getTaskId());
            if (task != null && task.canWork()) {
                engine.selectTask(activity.getTaskId());
            }
        } else if (engine.canStartAction(activity.getEventId())) {
            engine.selectAction(activity.getEventId());
        }
        refreshAll();
    }

    /**
     * Refresh every component from the engine.
     *
     * A new GameState means MainFrame started a new week, so the map also
     * returns to the dormitory at that point.
     */
    public void refreshAll() {
        GameEngine engine = frame.getEngine();
        if (engine.getPhase() == GameEngine.PHASE_ENDED) {
            frame.showEnding();
            return;
        }

        if (displayedState != engine.getState()) {
            displayedState = engine.getState();
            mapPanel.resetToStart();
        }
        GameState state = engine.getState();
        hud.setEngine(engine);
        refreshProfile(state);
        refreshTodo(engine);
        Location location = mapPanel.isBusy()
                ? mapPanel.getSelectedLocation() : mapPanel.getCurrentLocation();
        locationPanel.refresh(location);
        refreshEvent(engine);
        refreshBottom(state);
        mapPanel.repaint();
        revalidate();
        repaint();
    }

    private void refreshProfile(GameState state) {
        roleLabel.setText(roleText(state));
        String status;
        if (state.stats.getStress() >= 75) {
            status = "Running on adrenaline";
        } else if (state.stats.getEnergy() <= 25) {
            status = "Running on very little sleep";
        } else if (state.stats.getLife() >= 70) {
            status = "Life is feeling balanced";
        } else {
            status = "Finding a rhythm";
        }
        statusLabel.setText(status);

        StringBuilder goals = new StringBuilder();
        int shown = 0;
        ArrayList<Task> tasks = frame.getEngine().visibleTasks();
        for (int i = 0; i < tasks.size() && shown < 3; i++) {
            Task task = tasks.get(i);
            if (task.canWork()) {
                goals.append("• ").append(shorten(task.getName(), 25)).append('\n');
                shown++;
            }
        }
        if (goals.length() == 0) {
            goals.append("• Take care of yourself\n• Check the next schedule");
        }
        goalArea.setText(goals.toString());
    }

    private void refreshTodo(GameEngine engine) {
        todoPanel.removeAll();
        taskButtons.clear();
        ArrayList<Task> tasks = engine.visibleTasks();
        for (int i = 0; i < tasks.size(); i++) {
            todoPanel.add(buildTaskCard(tasks.get(i), engine));
            todoPanel.add(Box.createVerticalStrut(6));
        }
        if (tasks.isEmpty()) {
            JLabel empty = new JLabel("No active tasks");
            empty.setFont(Theme.SMALL);
            empty.setForeground(Theme.MUTED);
            empty.setBorder(Theme.pad(8, 6, 8, 6));
            todoPanel.add(empty);
        }
        todoPanel.revalidate();
        todoPanel.repaint();
    }

    private JPanel buildTaskCard(Task task, GameEngine engine) {
        boolean free = engine.getPhase() == GameEngine.PHASE_FREE
                && !mapPanel.isBusy();
        boolean canClick = free && task.canWork();
        Location where = LocationLibrary.locationForTask(task.getId());

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(0xF8, 0xF2, 0xE5));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD2, 0xC8, 0xB4)),
                Theme.pad(7, 8, 7, 8)));
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));

        JButton button = new JButton(shorten(task.getName(), 20));
        button.setFont(new Font("Microsoft YaHei", Font.BOLD, 12));
        button.setForeground(canClick ? Theme.TEXT : Theme.MUTED);
        button.setBackground(new Color(0xF8, 0xF2, 0xE5));
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(JButton.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        button.setEnabled(canClick);
        button.setToolTipText(task.getName() + " · " + task.statusText()
                + " · " + where.getName());
        if (canClick) {
            button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        }
        button.addActionListener(e -> startTask(task));
        taskButtons.add(button);

        JLabel meta = new JLabel(where.getShortName() + "  ·  P "
                + task.getProgress() + "  ·  Q " + task.getQuality());
        meta.setFont(new Font("Avenir Next", Font.PLAIN, 11));
        meta.setForeground(canClick ? new Color(0x4F, 0x72, 0x63) : Theme.MUTED);
        meta.setAlignmentX(LEFT_ALIGNMENT);

        JProgressBar progress = thinBar(task.getProgress(), new Color(0x5F, 0x8B, 0x73));
        JProgressBar quality = thinBar(task.getQuality(), new Color(0xC3, 0x91, 0x65));

        card.add(button);
        card.add(Box.createVerticalStrut(3));
        card.add(meta);
        card.add(Box.createVerticalStrut(4));
        card.add(progress);
        card.add(Box.createVerticalStrut(2));
        card.add(quality);
        return card;
    }

    private JProgressBar thinBar(int value, Color color) {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(value);
        bar.setForeground(color);
        bar.setBackground(new Color(0xDE, 0xD8, 0xCA));
        bar.setBorderPainted(false);
        bar.setStringPainted(false);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 4));
        bar.setPreferredSize(new Dimension(100, 4));
        bar.setAlignmentX(LEFT_ALIGNMENT);
        return bar;
    }

    private void refreshEvent(GameEngine engine) {
        boolean show = engine.getPhase() == GameEngine.PHASE_OPTION
                || engine.getPhase() == GameEngine.PHASE_RESULT;
        eventCard.setVisible(show);
        optionPanel.removeAll();
        optionButtons.clear();
        if (!show) {
            eventCard.revalidate();
            return;
        }

        eventTitle.setText(engine.getEventTitle() == null ? "Campus moment" : engine.getEventTitle());
        eventBody.setText(engine.getEventBody() == null ? "" : engine.getEventBody());
        eventBody.setCaretPosition(0);
        if (engine.getPhase() == GameEngine.PHASE_OPTION) {
            eventSubtitle.setText("MAKE A CHOICE · results are not fully predictable");
        } else {
            eventSubtitle.setText("WHAT HAPPENED · continue when you are ready");
        }
        eventArt.setImage(eventImage(engine), engine.getEventTitle());

        if (engine.getPhase() == GameEngine.PHASE_OPTION) {
            ArrayList<Option> options = engine.visibleOptions();
            for (int i = 0; i < options.size(); i++) {
                final int index = i;
                JButton b = new JButton(options.get(i).getText());
                styleEventButton(b);
                b.addActionListener(e -> {
                    frame.getEngine().selectOption(index);
                    refreshAll();
                });
                optionButtons.add(b);
                optionPanel.add(b);
            }
        } else {
            JButton cont = new JButton("CONTINUE  →");
            styleEventButton(cont);
            cont.addActionListener(e -> {
                frame.getEngine().continueAfterResult();
                refreshAll();
            });
            optionButtons.add(cont);
            optionPanel.add(cont);
        }
        optionPanel.revalidate();
        optionPanel.repaint();
    }

    private void styleEventButton(JButton button) {
        button.setFont(new Font("Microsoft YaHei", Font.BOLD, 12));
        button.setForeground(new Color(0x2D, 0x43, 0x39));
        button.setBackground(new Color(0xFF, 0xFC, 0xF4));
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(JButton.LEFT);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCF, 0xC2, 0xAB)),
                Theme.pad(5, 10, 5, 10)));
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
    }

    private BufferedImage eventImage(GameEngine engine) {
        String title = engine.getEventTitle() == null ? "" : engine.getEventTitle();
        String lower = title.toLowerCase();
        if (lower.contains("sleep") || lower.contains("bed") || lower.contains("睡")) {
            return AssetLoader.load("events/night.png");
        }
        if (lower.contains("lecture") || lower.contains("simulation")
                || lower.contains("presentation") || lower.contains("课堂")
                || lower.contains("展示")) {
            return AssetLoader.load("events/lecture.png");
        }
        if (lower.contains("friend") || lower.contains("dinner")
                || lower.contains("club") || lower.contains("social")
                || lower.contains("朋友") || lower.contains("社团")) {
            return AssetLoader.load("events/social.png");
        }
        if (engine.getCurrentEvent() != null
                && (engine.getCurrentEvent().getTriggerType() == EventDefinition.TASK_CLICK
                || engine.getCurrentEvent().getTriggerType() == EventDefinition.ACTION_CLICK)) {
            return AssetLoader.load("events/study.png");
        }
        return AssetLoader.load("events/lecture.png");
    }

    private void refreshBottom(GameState state) {
        if (!state.history.isEmpty()) {
            notificationLabel.setText(shorten(state.history.peek(), 48));
        }
        scheduleLabel.setText("NEXT · " + frame.getEngine().getNextScheduleText());
    }

    private void showInventory() {
        String message = "Notebook and laptop\nStudent card\nHalf a bag of coffee beans\n"
                + "A slightly overdue library book";
        showInfo("Week 7 carry-on", message);
    }

    private void showCharacter() {
        GameState state = frame.getEngine().getState();
        String message = "Lin Zhixia · " + roleText(state)
                + "\n\nAcademic " + state.stats.getAcademic()
                + "\nStress " + state.stats.getStress()
                + "\nEnergy " + state.stats.getEnergy()
                + "\nLife " + state.stats.getLife()
                + "\nHealth " + state.stats.getHealth()
                + "\nMoney ¥" + state.stats.getMoney();
        showInfo("Character", message);
    }

    private void showSchedule() {
        ArrayList<String> items = frame.getEngine().getUpcomingSchedule(8);
        StringBuilder message = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            message.append("• ").append(items.get(i)).append('\n');
        }
        if (items.isEmpty()) {
            message.append("No more fixed events this week.");
        }
        showInfo("Week schedule", message.toString());
    }

    private void showInfo(String title, String message) {
        javax.swing.JOptionPane.showMessageDialog(this, message, title,
                javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    private String roleText(GameState state) {
        if (state.hasRole("ta")) return "STATS102 Teaching Assistant";
        if (state.hasRole("research")) return "Student researcher";
        if (state.hasRole("club")) return "Student club organizer";
        if (state.hasRole("competition")) return "Case competition member";
        return "Second-year student";
    }

    private String shorten(String text, int limit) {
        if (text == null) {
            return "";
        }
        if (text.length() <= limit) {
            return text;
        }
        return text.substring(0, limit - 1) + "…";
    }

    public CampusMapPanel getMapPanel() { return mapPanel; }
    public LocationPanel getLocationPanel() { return locationPanel; }
    public ArrayList<JButton> getTaskButtons() { return taskButtons; }
    public ArrayList<JButton> getActionButtons() {
        actionButtons.clear();
        actionButtons.addAll(locationPanel.getActivityButtons());
        return actionButtons;
    }
    public ArrayList<JButton> getOptionButtons() { return optionButtons; }

    /** Small student portrait illustrated with Java2D. */
    private static class PortraitPanel extends JPanel {
        private BufferedImage image = AssetLoader.load("characters/student_portrait.png");

        PortraitPanel() {
            setOpaque(true);
            setBackground(new Color(0xD9, 0xE4, 0xD5));
        }

        public void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.clip(new java.awt.geom.RoundRectangle2D.Float(
                    0, 0, getWidth(), getHeight(), 14, 14));
            if (image == null) {
                AssetLoader.drawFallback(g, 0, 0, getWidth(), getHeight(), "LIN");
            } else {
                double scale = Math.max(getWidth() / (double) image.getWidth(),
                        getHeight() / (double) image.getHeight());
                int w = (int) Math.ceil(image.getWidth() * scale);
                int h = (int) Math.ceil(image.getHeight() * scale);
                g.drawImage(image, (getWidth() - w) / 2,
                        (getHeight() - h) / 2, w, h, null);
            }
            g.dispose();
        }
    }

    /** Image strip in the event card, with a decorative fallback. */
    private static class EventArtStrip extends JPanel {
        private BufferedImage image;
        private String caption = "CAMPUS";

        EventArtStrip() {
            setOpaque(true);
            setBackground(new Color(0xD4, 0xE0, 0xD4));
        }

        void setImage(BufferedImage image, String title) {
            this.image = image;
            this.caption = title == null ? "CAMPUS" : title;
            repaint();
        }

        public void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.clip(new java.awt.geom.RoundRectangle2D.Float(
                    0, 0, getWidth(), getHeight(), 14, 14));
            if (image == null) {
                AssetLoader.drawFallback(g, 0, 0, getWidth(), getHeight(), "DKU");
            } else {
                double scale = Math.max(getWidth() / (double) image.getWidth(),
                        getHeight() / (double) image.getHeight());
                int w = (int) Math.ceil(image.getWidth() * scale);
                int h = (int) Math.ceil(image.getHeight() * scale);
                g.drawImage(image, (getWidth() - w) / 2,
                        (getHeight() - h) / 2, w, h, null);
            }
            g.dispose();
        }
    }
}
