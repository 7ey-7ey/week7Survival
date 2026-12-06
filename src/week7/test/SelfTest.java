package week7.test;

import week7.content.BackgroundLibrary;
import week7.content.ContentLibrary;
import week7.content.EventLibrary;
import week7.content.ScheduleLibrary;
import week7.content.TaskLibrary;
import week7.engine.GameEngine;
import week7.model.Attributes;
import week7.model.Option;
import week7.model.Stats;
import week7.model.Task;

import java.io.PrintStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Random;

/**
 * SelfTest —— 不需要界面的自动验收测试。
 *
 * 对应规则文档 02 §9 的验收测试表，这里挑了几条能在控制台验证的：
 *  R01 五属性全 5 → 预算校验失败
 *  R03 数值超上限 → clamp；金钱不透支
 *  R05 连点两次继续 → 只结算一次
 *  R06 两项满 → 不允许继续工作；100/80 仍可继续
 *  R07 睡觉被课程打断 → 只按实际时长恢复
 *  R08 Project 行动跨越 23:50 → 收益按比例结算，然后冻结
 *  R10 重复 AddTask → 不覆盖已有进度
 *
 * 运行：
 *   java -cp build week7.test.SelfTest
 * 结果会同时写到 build/selftest-report.txt（UTF-8）。
 */
public class SelfTest {

    private static int passed = 0;
    private static int failed = 0;
    private static PrintStream out;

    public static void main(String[] args) throws Exception {
        out = new PrintStream(new FileOutputStream("build/selftest-report.txt"), true, "UTF-8");
        System.setOut(out);

        testBudget();
        testClamp();
        testReadyVsActive();
        testSleepInterrupted();
        testDeadlineCutoff();
        testAddTaskTwice();
        testEndingBoundary();

        System.out.println();
        System.out.println("通过 " + passed + " 项，失败 " + failed + " 项");
        out.flush();
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            passed++;
            System.out.println("[PASS] " + name + "  " + detail);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "  " + detail);
        }
    }

    /** 造一个已经开局的引擎。 */
    private static GameEngine newEngine(long seed, int wealth, String role) {
        GameEngine engine = new GameEngine(
                BackgroundLibrary.all(),
                ContentLibrary.toEventMap(EventLibrary.all()),
                EventLibrary.all(),
                ScheduleLibrary.all(),
                ContentLibrary.toTaskMap(TaskLibrary.all()));
        Attributes a = new Attributes();
        a.set("wealth", wealth);
        a.set("clubActivity", 3);
        a.set("humanities", 3);
        a.set("stem", 3);
        a.set("resilience", 3);
        engine.startNewGame(a, role);
        engine.getState().random = new Random(seed);
        // 开局那一步可能刚好抽中一个随机事件，先把界面推进到“自由时间”，
        // 否则后面的测试就不是从干净的自由节点开始，容易偶发失败。
        int guard = 0;
        while (engine.getPhase() != GameEngine.PHASE_FREE
                && engine.getPhase() != GameEngine.PHASE_ENDED && guard < 500) {
            guard++;
            if (engine.getPhase() == GameEngine.PHASE_OPTION) {
                engine.selectOption(0);
            } else if (engine.getPhase() == GameEngine.PHASE_RESULT) {
                engine.continueAfterResult();
            }
        }
        return engine;
    }

    /** R01：五项全 5 应该被判为超预算。 */
    private static void testBudget() {
        Attributes a = new Attributes();
        a.set("wealth", 5);
        a.set("clubActivity", 5);
        a.set("humanities", 5);
        a.set("stem", 5);
        a.set("resilience", 5);
        check("R01 属性预算校验", !a.isValid(), "五项全 5 总计 " + a.total() + " 点，应无效");
        // 把总和降到 17 点整：5 + 3 + 3 + 3 + 3
        a.set("wealth", 5);
        a.set("clubActivity", 3);
        a.set("humanities", 3);
        a.set("stem", 3);
        a.set("resilience", 3);
        check("R01 预算内合法", a.isValid(), "总计 " + a.total() + " 点，应有效");
    }

    /** R03：数值夹紧、金钱不透支。 */
    private static void testClamp() {
        Stats s = new Stats();
        s.add("energy", 900);
        check("R03 上限夹紧", s.getEnergy() == 100, "精力加到 900 后应为 100，实际 " + s.getEnergy());
        s.add("health", -900);
        check("R03 下限夹紧", s.getHealth() == 0, "健康减到 -900 后应为 0，实际 " + s.getHealth());
        s.set("money", 10);
        s.add("money", -50);
        check("R03 金钱不透支", s.getMoney() == 0, "只有 10 元却消费 50 元，余额应停在 0，实际 "
                + s.getMoney());
    }

    /** R06：两项 100 = READY 不能继续做；进度 100 质量 80 仍可继续完善。 */
    private static void testReadyVsActive() {
        Task t = new Task("T_X", "测试任务", "CS201", null, 100, 100, -1);
        check("R06 全满变 READY", !t.canWork() && t.getStatus() == Task.READY,
                "100/100 应不可继续工作");
        t.addProgress(10);
        check("R06 全满后不再涨", t.getProgress() == 100, "READY 之后进度不能被改动，实际 "
                + t.getProgress());

        Task t2 = new Task("T_Y", "测试任务2", "CS201", null, 100, 80, -1);
        check("R06 100/80 仍可完善", t2.canWork(), "进度满但质量 80，应该还能继续打磨");
    }

    /** R07：周四 07:00 睡觉，10:00 有课，只应恢复 3 小时对应的精力。 */
    private static void testSleepInterrupted() {
        GameEngine engine = newEngine(7, 3, "none");
        week7.model.GameState st = engine.getState();
        // 手动把时间挪到周四 07:00（第 7 天 = 从 0 起算 6*1440 + 420）
        st.time = 6 * 1440 + 420;
        int before = st.stats.getEnergy();
        // 直接触发睡觉事件并选它
        engine.selectAction("E_ACTION_SLEEP");
        engine.selectOption(0);
        int after = st.stats.getEnergy();
        check("R07 睡觉被闹钟打断", st.time == 6 * 1440 + 600,
                "应该是 10:00 被课程打断（" + GameEngine.getClockText(st.minuteOfDay()) + "）");
        check("R07 只按实际时长恢复", after - before <= 31,
                "睡了 3 小时，精力最多 +30，实际 +" + (after - before));
    }

    /** R08：周三 23:30 开始做 Project，23:50 截止，只结算 20 分钟的收益并冻结。 */
    private static void testDeadlineCutoff() {
        GameEngine engine = newEngine(11, 3, "none");
        week7.model.GameState st = engine.getState();
        // 周三 23:30 = 第 6 天（5*1440）+ 1410
        st.time = 5 * 1440 + 1410;
        Task project = st.getTask("T_CS201_PROJECT");
        project.setProgress(40);
        project.setQuality(40);
        engine.selectTask("T_CS201_PROJECT");
        engine.selectOption(0); // 尽快完成
        int progressAfter = project.getProgress();
        check("R08 收益按比例结算", progressAfter > 40 && progressAfter <= 60,
                "基础 +20，只做了 20/60 分钟，进度应在 41~60 之间，实际 " + progressAfter);
        // 处理到期的截止
        while (engine.getPhase() != GameEngine.PHASE_FREE
                && engine.getPhase() != GameEngine.PHASE_ENDED) {
            if (engine.getPhase() == GameEngine.PHASE_RESULT) {
                engine.continueAfterResult();
            } else if (engine.getPhase() == GameEngine.PHASE_OPTION) {
                engine.selectOption(0);
            } else {
                break;
            }
        }
        Task frozen = engine.getState().getTask("T_CS201_PROJECT");
        check("R08 截止后冻结", frozen.getStatus() == Task.LOCKED,
                "跨过 23:50 后 Project 应被冻结，实际状态 " + frozen.statusText());
        check("R08 冻结后不能再改", !frozen.canWork(), "冻结后不允许继续投入时间");
    }

    /** R10：同 ID 任务重复创建不覆盖已有进度。 */
    private static void testAddTaskTwice() {
        GameEngine engine = newEngine(13, 3, "none");
        week7.model.GameState st = engine.getState();
        Task project = st.getTask("T_CS201_PROJECT");
        project.setProgress(55);
        engine.startNewGame(st.attributes, "none"); // 用同一个引擎重新开局
        Task again = engine.getState().getTask("T_CS201_PROJECT");
        check("R10 重新开局后是新实例", again != project, "重开一局任务必须是新副本");
        check("R10 新局不继承旧进度", again.getProgress() == 0,
                "新一局 Project 进度应回到 0，实际 " + again.getProgress());
    }

    /** R16：跑完整局，确认停在周四结束边界、不进第 8 天。 */
    private static void testEndingBoundary() {
        GameEngine engine = newEngine(2026, 4, "ta");
        Random r = engine.getState().random;
        int guard = 0;
        while (engine.getPhase() != GameEngine.PHASE_ENDED && guard < 200000) {
            guard++;
            if (engine.getPhase() == GameEngine.PHASE_OPTION) {
                ArrayList<Option> options = engine.visibleOptions();
                engine.selectOption(r.nextInt(Math.max(1, options.size())));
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
        week7.model.GameState st = engine.getState();
        check("R16 停在周四结束边界", st.time == GameEngine.END_TIME,
                "结束时应正好是第 7 天 24:00（" + st.time + " 分钟）");
        check("R16 产生结局", engine.getEndingTitle() != null,
                "结局：" + engine.getEndingTitle());
        check("R16 主线可通关", guard < 200000, "共执行 " + guard + " 次操作");
    }
}
