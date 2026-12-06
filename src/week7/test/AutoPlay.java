package week7.test;

import week7.content.BackgroundLibrary;
import week7.content.ContentLibrary;
import week7.content.EventLibrary;
import week7.content.ScheduleLibrary;
import week7.content.TaskLibrary;
import week7.engine.GameEngine;
import week7.model.Attributes;
import week7.model.Option;
import week7.model.Task;

import java.util.ArrayList;
import java.util.Random;

/**
 * AutoPlay —— 控制台自动试玩（不打开窗口），用来验证游戏本体能不能从周五跑到周四。
 *
 * 为什么要有这个类：
 * GUI 点一遍七天要几十次点击，改一行规则就要重来一次，太慢。
 * 这个类直接用同一个 GameEngine 跑完整流程，几毫秒出结果，
 * 还能固定随机种子，复现“某一次具体是怎么输的”。
 *
 * 它同时也充当项目报告里“测试方法”的证据：
 * 我们先用自动试玩跑通主线，再去界面里人工试玩。
 *
 * 运行方式（在项目根目录）：
 *   javac -encoding UTF-8 -d build (src 下的 java 文件)
 *   java -cp build week7.test.AutoPlay 3
 *   最后的数字是随机种子；不给参数就每次随机。
 */
public class AutoPlay {

    public static void main(String[] args) {
        long seed = System.currentTimeMillis();
        if (args.length > 0) {
            seed = Long.parseLong(args[0]);
        }
        System.out.println("随机种子 = " + seed);

        GameEngine engine = new GameEngine(
                BackgroundLibrary.all(),
                ContentLibrary.toEventMap(EventLibrary.all()),
                EventLibrary.all(),
                ScheduleLibrary.all(),
                ContentLibrary.toTaskMap(TaskLibrary.all()));

        // 用同一个种子让整局可复现
        Random random = new Random(seed);

        Attributes attributes = new Attributes();
        attributes.set("wealth", 3);
        attributes.set("clubActivity", 4);
        attributes.set("humanities", 4);
        attributes.set("stem", 4);
        attributes.set("resilience", 3);

        engine.startNewGame(attributes, "ta");
        engine.getState().random = random; // 换成固定种子的生成器

        int guard = 0;
        while (engine.getPhase() != GameEngine.PHASE_ENDED && guard < 100000) {
            guard++;
            if (engine.getPhase() == GameEngine.PHASE_OPTION) {
                ArrayList<Option> options = engine.visibleOptions();
                engine.selectOption(pickBestOption(options, engine, random));
            } else if (engine.getPhase() == GameEngine.PHASE_RESULT) {
                engine.continueAfterResult();
            } else {
                // 自由时间：先保证有收入/有进度，再睡觉
                if (!doFreeAction(engine, random)) {
                    break;
                }
            }
            if (guard % 2000 == 0) {
                System.out.println("…第 " + engine.getState().day() + " 天 "
                        + GameEngine.getClockText(engine.getState().minuteOfDay()));
            }
        }

        System.out.println();
        System.out.println("=== 结算 ===");
        System.out.println("结束时间 " + engine.getTimeText());
        System.out.println("学业 " + engine.getState().stats.getAcademic()
                + " 压力 " + engine.getState().stats.getStress()
                + " 精力 " + engine.getState().stats.getEnergy()
                + " 生活 " + engine.getState().stats.getLife()
                + " 健康 " + engine.getState().stats.getHealth()
                + " 金钱 " + engine.getState().stats.getMoney());
        System.out.println("结局 " + engine.getEndingTitle());
        System.out.println("说明 " + engine.getEndingText());

        ArrayList<Task> tasks = engine.visibleTasks();
        for (int i = 0; i < tasks.size(); i++) {
            Task t = tasks.get(i);
            System.out.println("任务 " + t.getName() + " [" + t.statusText() + "] 进度 "
                    + t.getProgress() + " 质量 " + t.getQuality());
        }
        System.out.println("quiz=" + engine.getState().flag("quizResult")
                + " day1=" + engine.getState().flag("gchDay1Result")
                + " day2=" + engine.getState().flag("gchDay2Result")
                + " day3=" + engine.getState().flag("gchDay3Result")
                + " present=" + engine.getState().flag("presentResult"));
        System.out.println("循环次数 " + guard);
    }

    /** 自动试玩时的“选择策略”：简单粗暴，优先能挣钱的，再优先任务，最后休息。 */
    private static int pickBestOption(ArrayList<Option> options, GameEngine engine, Random random) {
        if (options.isEmpty()) {
            return 0;
        }
        // 有“继续/开始/上场”这类强制按钮就点它
        for (int i = 0; i < options.size(); i++) {
            String text = options.get(i).getText();
            if (text.equals("继续") || text.equals("开始展示") || text.equals("开始论证")
                    || text.equals("进入论坛") || text.equals("上场展示") || text.equals("开始讲")
                    || text.equals("提交") || text.equals("睡觉") || text.equals("认真游完")) {
                return i;
            }
        }
        // 否则随机选一个，模拟真实玩家的不可预测行为
        return random.nextInt(options.size());
    }

    /** 自由时间该做什么：精力太低就睡，任务还能做就做任务，否则随便歇一下。 */
    private static boolean doFreeAction(GameEngine engine, Random random) {
        if (engine.getState().stats.getEnergy() < 35) {
            engine.selectAction("E_ACTION_SLEEP");
            return true;
        }
        ArrayList<Task> tasks = engine.visibleTasks();
        for (int i = 0; i < tasks.size(); i++) {
            Task t = tasks.get(i);
            if (t.canWork()) {
                engine.selectTask(t.getId());
                return true;
            }
        }
        engine.selectAction("E_ACTION_REST");
        return true;
    }
}
