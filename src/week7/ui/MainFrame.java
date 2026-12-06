package week7.ui;

import week7.engine.GameEngine;
import week7.model.Attributes;
import week7.model.EventDefinition;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.ArrayList;

/**
 * MainFrame —— 主窗口，也是四个页面之间的切换器。
 *
 * 四张卡片（CardLayout 一次只显示一张）：
 *   menu     主菜单
 *   setup    人物初始化
 *   game     游戏主界面
 *   ending   结算
 *
 * 【为什么用 CardLayout】
 * 四页共用同一块窗口区域，只是显示哪一张不同。CardLayout 就是干这个的：
 * add(panel, "名字") 之后 show(名字) 就能切过去，
 * 不用开新窗口、也不用手动管理一堆 setVisible。
 */
public class MainFrame extends JFrame {

    private static final String CARD_MENU = "menu";
    private static final String CARD_SETUP = "setup";
    private static final String CARD_GAME = "game";
    private static final String CARD_ENDING = "ending";

    private CardLayout cardLayout;
    private JPanel cards;

    private GameEngine engine;
    private GamePanel gamePanel;
    private EndingPanel endingPanel;

    public MainFrame() {
        setTitle("Week 7 Survival Trial — Can you survive Week 7 at DKU?");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(new Dimension(1180, 760));
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);

        // 内容库只在启动时读一次：同一个事件列表既用来建 HashMap，也保留原始顺序
        ArrayList<EventDefinition> events = week7.content.EventLibrary.all();
        engine = new GameEngine(
                week7.content.BackgroundLibrary.all(),
                week7.content.ContentLibrary.toEventMap(events),
                events,
                week7.content.ScheduleLibrary.all(),
                week7.content.ContentLibrary.toTaskMap(week7.content.TaskLibrary.all()));

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);
        cards.setBackground(Theme.BG);

        gamePanel = new GamePanel(this);
        endingPanel = new EndingPanel(this);

        cards.add(new MenuPanel(this), CARD_MENU);
        cards.add(new SetupPanel(this), CARD_SETUP);
        cards.add(gamePanel, CARD_GAME);
        cards.add(endingPanel, CARD_ENDING);

        add(cards);
        showCard(CARD_MENU);
    }

    /** 切换页面。 */
    public void showCard(String name) {
        cardLayout.show(cards, name);
        cards.revalidate();
        cards.repaint();
    }

    public void showMenu() { showCard(CARD_MENU); }
    public void showSetup() { showCard(CARD_SETUP); }

    /** 人物初始化完成：真正开始一局新游戏，然后切到游戏主界面。 */
    public void startGame(Attributes attributes, String roleId) {
        engine.startNewGame(attributes, roleId);
        gamePanel.refreshAll();
        showCard(CARD_GAME);
    }

    /**
     * 让界面重新读一遍引擎状态。
     * 正常游戏时由按钮监听器自动调用；
     * 自动测试/截图工具直接操作引擎之后，也用它把界面同步过来。
     */
    public void refreshGame() {
        gamePanel.refreshAll();
    }

    /** 游戏结束时切到结算页。 */
    public void showEnding() {
        endingPanel.refresh();
        showCard(CARD_ENDING);
    }

    public GameEngine getEngine() {
        return engine;
    }

    /** 自动冒烟测试要拿真实的面板去点按钮。 */
    public GamePanel getGamePanel() {
        return gamePanel;
    }
}
