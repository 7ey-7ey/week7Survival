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
 * StressTest —— 用大量随机种子把整局跑很多遍，看会不会崩、会不会卡死。
 *
 * 这是“测试方法”里最有用的一条：一次人工试玩只能发现一条路径，
 * 几百次自动试玩能覆盖到随机事件、边界截断、任务生成的各种组合。
 * 只要有一个种子抛异常或跑不完，就说明引擎里有真问题。
 */
public class StressTest {

    public static void main(String[] args) {
        int rounds = 200;
        int crashed = 0;
        int unfinished = 0;
        long minOps = Long.MAX_VALUE;
        long maxOps = 0;
        String[] roles = {"none", "ta", "research", "club", "competition"};

        for (int seed = 1; seed <= rounds; seed++) {
            try {
                Random random = new Random(seed);
                GameEngine engine = new GameEngine(
                        BackgroundLibrary.all(),
                        ContentLibrary.toEventMap(EventLibrary.all()),
                        EventLibrary.all(),
                        ScheduleLibrary.all(),
                        ContentLibrary.toTaskMap(TaskLibrary.all()));
                Attributes a = new Attributes();
                a.set("wealth", 1 + random.nextInt(5));
                a.set("clubActivity", 1 + random.nextInt(5));
                a.set("humanities", 1 + random.nextInt(5));
                a.set("stem", 1 + random.nextInt(5));
                a.set("resilience", 1 + random.nextInt(5));
                engine.startNewGame(a, roles[seed % roles.length]);
                engine.getState().random = random;

                long ops = 0;
                while (engine.getPhase() != GameEngine.PHASE_ENDED && ops < 100000) {
                    ops++;
                    if (engine.getPhase() == GameEngine.PHASE_OPTION) {
                        ArrayList<Option> options = engine.visibleOptions();
                        engine.selectOption(random.nextInt(Math.max(1, options.size())));
                    } else if (engine.getPhase() == GameEngine.PHASE_RESULT) {
                        engine.continueAfterResult();
                    } else {
                        ArrayList<Task> tasks = engine.visibleTasks();
                        boolean worked = false;
                        for (int i = 0; i < tasks.size(); i++) {
                            if (tasks.get(i).canWork()) {
                                engine.selectTask(tasks.get(i).getId());
                                worked = true;
                                break;
                            }
                        }
                        if (!worked) {
                            engine.selectAction("E_ACTION_REST");
                        }
                    }
                }
                if (engine.getPhase() != GameEngine.PHASE_ENDED) {
                    unfinished++;
                    System.out.println("种子 " + seed + " 没能跑完（" + ops + " 步）");
                }
                if (ops < minOps) minOps = ops;
                if (ops > maxOps) maxOps = ops;
            } catch (Exception e) {
                crashed++;
                System.out.println("种子 " + seed + " 抛异常：" + e.getClass().getSimpleName()
                        + " " + e.getMessage());
            }
        }
        System.out.println("共 " + rounds + " 局：抛异常 " + crashed + " 局，未跑完 " + unfinished + " 局");
        System.out.println("每局操作步数范围 " + minOps + " ~ " + maxOps);
    }
}
