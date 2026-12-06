package week7.ui;

import week7.content.Backgrounds;
import week7.content.Events;
import week7.content.Schedule;
import week7.content.Tasks;
import week7.engine.GameEngine;
import week7.model.Attributes;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;

/** 四个页面：主菜单 → 人物创建 → 游戏主界面 → 结算。 */
public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private GameEngine engine;
    private GamePanel gamePanel;
    private EndingPanel endingPanel;

    public MainFrame() {
        super("Week 7 Survival Trial");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 760);
        setLocationRelativeTo(null);
        root.setBackground(UI.BG);

        root.add(new MenuPanel(this), "menu");
        root.add(new SetupPanel(this), "setup");
        gamePanel = new GamePanel(this);
        root.add(gamePanel, "game");
        endingPanel = new EndingPanel(this);
        root.add(endingPanel, "ending");
        add(root);
        showMenu();
    }

    public GameEngine engine() {
        return engine;
    }

    public void showMenu() {
        cards.show(root, "menu");
    }

    public void showSetup() {
        cards.show(root, "setup");
    }

    public void startGame(Attributes attrs, String role) {
        engine = new GameEngine(Backgrounds.all(), Events.all(), Schedule.all(), Tasks.all());
        engine.start(attrs, role);
        gamePanel.refreshAll();
        cards.show(root, "game");
    }

    public void showEnding() {
        endingPanel.refresh();
        cards.show(root, "ending");
    }
}
