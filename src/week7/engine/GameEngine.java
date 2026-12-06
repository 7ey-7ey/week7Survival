package week7.engine;

import week7.model.Attributes;
import week7.model.Background;
import week7.model.Condition;
import week7.model.EventDefinition;
import week7.model.GameState;
import week7.model.Option;
import week7.model.Outcome;
import week7.model.ScheduleEntry;
import week7.model.Stats;
import week7.model.Task;
import week7.model.TaskInit;
import week7.model.TravelResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * GameEngine —— 整个游戏的“引擎”：时间怎么走、怎么抽事件、怎么结算。
 *
 * ================== 软件架构里它站在哪里 ==================
 *
 *   content 层（数据）         TaskLibrary / EventLibrary / ScheduleLibrary / BackgroundLibrary
 *                              —— 只放“内容”，自己不做事
 *            ↓ 交给
 *   engine 层（规则）          GameEngine（本类）+ ConditionChecker + Modifier
 *                              —— 完全不认识界面，也不知道界面上画的是按钮还是文字
 *            ↑ 被调用
 *   ui 层（界面）              MainFrame / GamePanel / EndingPanel ……
 *                              —— 只负责显示和响应点击，从不直接改数值
 *
 * 这样做的好处：改内容（加一个随机事件）只要动 content 层；
 * 改界面只要动 ui 层；规则只有一份，不会两边打架。
 *
 * ================== 核心循环（规则文档 02 §3） ==================
 *
 *   进入一个“决策节点” →
 *     ① 时间到了结束点？→ 结算结束
 *     ② 有到期的固定日程/截止？→ 进入对应事件（不参与 20% 随机门控）
 *     ③ 本节点还没抽过随机事件？→ 按 20% 判定，抽中则进入随机事件
 *     ④ 否则 → 交给玩家自由行动（点 Todo 或点常驻行动）
 *
 *   ——“决策节点”就是指：玩家又获得了一次“接下来做什么”的选择权。
 *   每个节点只抽一次随机事件，防止玩家反复点按钮刷事件（验收测试 R04）。
 */
public class GameEngine {

    // ------- 阶段：界面要根据阶段决定显示“选项按钮”还是“继续按钮” -------
    public static final int PHASE_FREE = 0;    // 自由时间，可以点 Todo / 常驻行动
    public static final int PHASE_OPTION = 1;  // 事件已加载，等玩家选选项
    public static final int PHASE_RESULT = 2;  // 结果已出，等玩家点“继续”
    public static final int PHASE_ENDED = 3;   // 游戏结束

    /** 游戏结束边界：第 7 天 24:00（从第 1 天 00:00 起算共 7*1440 分钟）。 */
    public static final int END_TIME = 7 * GameState.DAY_MINUTES;

    /** 自由决策节点触发随机事件的总概率（百分比）。这是全局参数，不是每个事件自己的概率。 */
    public static final int RANDOM_EVENT_RATE = 20;

    // ------- 内容库（不可变的“定义”，由 content 层构造后传进来） -------
    private ArrayList<Background> backgrounds;
    private HashMap<String, EventDefinition> eventMap;
    private ArrayList<EventDefinition> eventList;   // 保留录入顺序，保证同种子下抽取顺序稳定
    private ArrayList<ScheduleEntry> scheduleAll;
    private HashMap<String, Task> taskTemplates;

    // ------- 一局游戏的可变状态 -------
    private GameState state;
    private PriorityQueue<ScheduleEntry> scheduleQueue; // 按时间排序的待办日程（小顶堆）

    // ------- 当前节点 / 当前事件 -------
    private int phase;
    private boolean randomRolled;          // 本节点是否已经抽过随机事件
    private EventDefinition currentEvent;
    private Option currentOption;
    private Outcome currentOutcome;
    private String eventTitle;
    private String eventBody;

    // ------- 结局 -------
    private String endingTitle;
    private String endingText;
    private String endingReason;

    public GameEngine(ArrayList<Background> backgrounds,
                      HashMap<String, EventDefinition> eventMap,
                      ArrayList<EventDefinition> eventList,
                      ArrayList<ScheduleEntry> scheduleAll,
                      HashMap<String, Task> taskTemplates) {
        this.backgrounds = backgrounds;
        this.eventMap = eventMap;
        this.eventList = eventList;
        this.scheduleAll = scheduleAll;
        this.taskTemplates = taskTemplates;
        this.phase = PHASE_FREE;
        this.randomRolled = true;
        this.state = new GameState();
    }

    // =====================================================================
    //  开局
    // =====================================================================

    /**
     * 开始新的一局。
     *
     * @param attributes 玩家在人物初始化页面分配好的五项属性
     * @param roleId     玩家选择的身份（"ta"/"research"/"club"/"competition"），可为 null
     *
     * 顺序（规则文档 02 §1.3）：
     *  1) 建基准状态（六项数值，金钱 = 100 + 50 × wealth）
     *  2) 创建开局就有的任务（Project、Simulation Day 1 …）
     *  3) 五个类别各抽一条背景，并应用它的效果
     *  4) 用背景给出的起床时间作为游戏起点
     *  5) 建立日程表，然后进入第一个决策节点
     */
    public void startNewGame(Attributes attributes, String roleId) {
        state = new GameState();
        state.attributes = attributes;
        state.stats = new Stats();
        // 金钱公式：家庭经济条件越好，开局越宽裕
        state.stats.set("money", 100 + 50 * attributes.getWealth());

        if (roleId != null) {
            state.roles.put(roleId, Boolean.TRUE);
        }

        // 1) 开局无条件任务
        createTask("T_CS201_PROJECT", 0, 0);
        createTask("T_GCH_DAY1", 0, 0);

        // 2) 身份决定的任务
        if (state.hasRole("ta")) {
            createTask("T_TA_RECITATION", 0, 0);
        }
        if (state.hasRole("club")) {
            createTask("T_CLUB_WORK", 0, 0);
        }
        if (state.hasRole("research")) {
            createTask("T_RESEARCH", 0, 0);
        }
        if (state.hasRole("competition")) {
            createTask("T_COMPETITION", 0, 0);
        }

        // 3) 抽背景
        applyBackgrounds();

        // 4) 起床时间：默认 08:00（480 分钟），如果抽到了 WAKEUP 类背景就用它的
        if (state.time == 0) {
            state.time = 480;
        }

        // 5) 建立日程表
        buildSchedule();

        // 开局第一个节点：先看看有没有已经到期的日程，没有就抽随机事件
        randomRolled = false;
        phase = PHASE_FREE;
        nextNode();
    }

    /** 五个类别依次抽一条背景并应用。 */
    private void applyBackgrounds() {
        String[] categories = {"CS201", "PROJECT", "SIM", "BODY", "WAKEUP"};
        for (int i = 0; i < categories.length; i++) {
            Background picked = pickBackground(categories[i]);
            if (picked == null) {
                continue; // 该类没有候选（例如被条件全过滤掉）就跳过，不让游戏崩
            }
            applyBackground(picked);
        }
    }

    /** 在某个类别里，按权重随机抽一条满足条件的背景。 */
    private Background pickBackground(String category) {
        ArrayList<Background> pool = new ArrayList<Background>();
        ArrayList<Integer> weights = new ArrayList<Integer>();
        for (int i = 0; i < backgrounds.size(); i++) {
            Background b = backgrounds.get(i);
            if (!b.getCategory().equals(category)) {
                continue;
            }
            if (!ConditionChecker.matchesAll(b.getConditions(), state)) {
                continue;
            }
            pool.add(b);
            weights.add(Integer.valueOf(b.getWeight()));
        }
        if (pool.isEmpty()) {
            return null;
        }
        return pool.get(pickWeighted(weights));
    }

    /** 把一条背景的效果真正写进状态。 */
    private void applyBackground(Background b) {
        // 数值变化
        for (Map.Entry<String, Integer> e : b.getStatChanges().entrySet()) {
            state.stats.add(e.getKey(), e.getValue().intValue());
        }
        // 背景要求的任务（先创建，才能接受后面的进度修正）
        for (int i = 0; i < b.getAddTasks().size(); i++) {
            TaskInit init = b.getAddTasks().get(i);
            createTask(init.taskId, init.progress, init.quality);
        }
        // 对已存在任务的初始进度/质量修正
        for (Map.Entry<String, Integer> e : b.getTaskProgressChanges().entrySet()) {
            Task t = state.getTask(e.getKey());
            if (t != null) {
                t.setProgress(t.getProgress() + e.getValue().intValue());
            }
        }
        for (Map.Entry<String, Integer> e : b.getTaskQualityChanges().entrySet()) {
            Task t = state.getTask(e.getKey());
            if (t != null) {
                t.setQuality(t.getQuality() + e.getValue().intValue());
            }
        }
        // 状态标记
        for (Map.Entry<String, String> e : b.getSetFlags().entrySet()) {
            state.flags.put(e.getKey(), e.getValue());
        }
        // 起床时间（只有 WAKEUP 类会有）
        if (b.getStartMinute() >= 0) {
            state.time = b.getStartMinute();
        }
        // 开局叙事文字压进历史里，界面上“最近发生”能看到
        state.history.push("【开局】" + b.getDescription());
    }

    /** 建立日程表：把满足条件的日程放进优先队列。 */
    private void buildSchedule() {
        scheduleQueue = new PriorityQueue<ScheduleEntry>();
        for (int i = 0; i < scheduleAll.size(); i++) {
            ScheduleEntry e = scheduleAll.get(i);
            if (!ConditionChecker.matchesAll(e.getConditions(), state)) {
                continue;
            }
            scheduleQueue.add(e);
        }
    }

    // =====================================================================
    //  核心循环：进入下一个决策节点
    // =====================================================================

    private void nextNode() {
        // ① 硬结束边界
        if (state.time >= END_TIME) {
            finishGame();
            return;
        }

        // ② 有到期的固定日程/截止？固定事件不受 20% 随机门控影响
        ScheduleEntry due = takeDueSchedule();
        if (due != null) {
            randomRolled = true; // 处理完固定事件后，这个节点不再额外抽随机事件
            loadEvent(due.getEventId(), due.getName());
            return;
        }

        // ③ 本节点还没抽随机事件 → 抽一次
        if (!randomRolled) {
            randomRolled = true;
            EventDefinition randomEvent = rollRandomEvent();
            if (randomEvent != null) {
                loadEvent(randomEvent.getId(), randomEvent.getName());
                return;
            }
        }

        // ④ 自由时间
        phase = PHASE_FREE;
        currentEvent = null;
        currentOption = null;
        currentOutcome = null;
        eventTitle = "自由时间";
        eventBody = "现在没有必须马上处理的事情。你可以点左边的任务继续准备，"
                + "也可以选择休息、吃饭、娱乐或睡觉。";
    }

    /** 取出“已经到时间”的最早一条日程；没到期就返回 null。 */
    private ScheduleEntry takeDueSchedule() {
        while (!scheduleQueue.isEmpty()) {
            ScheduleEntry top = scheduleQueue.peek();
            if (top.isDone()) {
                scheduleQueue.poll();
                continue;
            }
            if (top.getAbsoluteStart() <= state.time) {
                top.setDone(true);
                scheduleQueue.poll();
                return top;
            }
            return null;
        }
        return null;
    }

    /** 载入一个事件，进入“等玩家选选项”阶段。 */
    private void loadEvent(String eventId, String title) {
        EventDefinition e = eventMap.get(eventId);
        if (e == null) {
            phase = PHASE_FREE;
            return;
        }
        currentEvent = e;
        currentOption = null;
        currentOutcome = null;
        eventTitle = title;
        eventBody = e.getDescription();
        phase = PHASE_OPTION;
    }

    // =====================================================================
    //  随机事件抽取（两层随机性里的第一层）
    // =====================================================================

    /**
     * 先按 20% 判定“有没有随机事件”，再从满足条件的候选池里按权重抽一个。
     *
     * 注意这是两层，不要混：
     *  第一层 RANDOM_EVENT_RATE —— 有没有额外的事情发生（全局 20%）
     *  第二层 randomWeight      —— 抽到哪一件（相对权重）
     * 这样即使内容库加了很多事件，总触发率也不会超过 20%。
     */
    private EventDefinition rollRandomEvent() {
        if (state.random.nextInt(100) >= RANDOM_EVENT_RATE) {
            return null;
        }
        ArrayList<EventDefinition> pool = new ArrayList<EventDefinition>();
        ArrayList<Integer> weights = new ArrayList<Integer>();
        for (int i = 0; i < eventList.size(); i++) {
            EventDefinition e = eventList.get(i);
            if (e.getTriggerType() != EventDefinition.RANDOM) {
                continue;
            }
            if (!ConditionChecker.matchesAll(e.getConditions(), state)) {
                continue;
            }
            // 一次性事件：发生过就不再出现
            if (!e.isRepeatable() && state.occurredEvents.contains(e.getId())) {
                continue;
            }
            // 冷却：距离上次发生太近就不再出现
            Integer lastTime = state.lastEventTime.get(e.getId());
            if (lastTime != null && e.getCooldownMinutes() > 0
                    && state.time - lastTime.intValue() < e.getCooldownMinutes()) {
                continue;
            }
            double factor = Modifier.eventWeightFactor(e.getWeightModifier(), state);
            int weight = (int) Math.round(e.getRandomWeight() * factor);
            if (weight <= 0) {
                continue;
            }
            pool.add(e);
            weights.add(Integer.valueOf(weight));
        }
        if (pool.isEmpty()) {
            return null;
        }
        return pool.get(pickWeighted(weights));
    }

    /** 按权重数组抽一个下标（权重是相对大小，不需要加起来等于 100）。 */
    private int pickWeighted(ArrayList<Integer> weights) {
        int total = 0;
        for (int i = 0; i < weights.size(); i++) {
            total = total + weights.get(i).intValue();
        }
        int roll = state.random.nextInt(total);
        int acc = 0;
        for (int i = 0; i < weights.size(); i++) {
            acc = acc + weights.get(i).intValue();
            if (roll < acc) {
                return i;
            }
        }
        return weights.size() - 1;
    }

    // =====================================================================
    //  玩家操作：选选项 / 点任务 / 点常驻行动
    // =====================================================================

    /** 当前事件里“玩家可以点的选项”（条件不满足的会被过滤掉）。 */
    public ArrayList<Option> visibleOptions() {
        ArrayList<Option> result = new ArrayList<Option>();
        if (currentEvent == null) {
            return result;
        }
        for (int i = 0; i < currentEvent.getOptions().size(); i++) {
            Option op = currentEvent.getOptions().get(i);
            if (ConditionChecker.matchesAll(op.getConditions(), state)) {
                result.add(op);
            }
        }
        return result;
    }

    /** 玩家点了第 index 个选项（index 对应 visibleOptions() 的下标）。 */
    public void selectOption(int index) {
        if (phase != PHASE_OPTION) {
            return; // 防止连点两次造成重复结算（验收测试 R05）
        }
        ArrayList<Option> options = visibleOptions();
        if (index < 0 || index >= options.size()) {
            return;
        }
        Option op = options.get(index);
        currentOption = op;
        currentOutcome = pickOutcome(op);
        settle(currentOption, currentOutcome);
        phase = PHASE_RESULT;
    }

    /** 玩家点了“继续”：进入下一个决策节点。 */
    public void continueAfterResult() {
        if (phase != PHASE_RESULT) {
            return;
        }
        randomRolled = false; // 新的节点可以再抽一次随机事件
        nextNode();
    }

    /** 玩家点了 Todo List 里的任务。 */
    public void selectTask(String taskId) {
        if (phase != PHASE_FREE) {
            return;
        }
        Task task = state.getTask(taskId);
        if (task == null || !task.canWork()) {
            return;
        }
        if (task.getWorkEventId() == null) {
            return;
        }
        loadEvent(task.getWorkEventId(), task.getName());
    }

    /** 玩家点了常驻行动（睡觉、休息、吃饭……）。 */
    public void selectAction(String eventId) {
        if (phase != PHASE_FREE) {
            return;
        }
        EventDefinition event = eventMap.get(eventId);
        if (event == null || !eventHasAvailableOption(event)) {
            return;
        }
        loadEvent(eventId, null);
    }

    /**
     * Consume the in-game time for walking between campus locations.
     *
     * The map animation calls this once, at the end of the walk. It never
     * advances time once per animation frame. A class, deadline, or ending
     * boundary can shorten the walk, and nextNode() then immediately applies
     * the scheduled rule so moving around campus cannot bypass the timetable.
     */
    public TravelResult travel(int requestedMinutes) {
        int planned = Math.max(1, requestedMinutes);
        if (phase != PHASE_FREE) {
            return new TravelResult(planned, 0, false, true);
        }

        int start = state.time;
        int boundary = earliestBoundaryAfter(start);
        int available = Math.max(0, boundary - start);
        int used = Math.min(planned, available);
        state.time = state.time + used;

        boolean arrived = used == planned;
        boolean interrupted = !arrived;
        state.history.push("【" + getDayName(state.day()) + " "
                + getClockText(state.minuteOfDay()) + "】步行 "
                + used + " 分钟" + (arrived ? "，抵达校园目的地。" : "，被下一项安排打断。"));
        while (state.history.size() > 40) {
            state.history.remove(0);
        }

        randomRolled = false;
        nextNode();
        return new TravelResult(planned, used, arrived, interrupted);
    }

    /**
     * Check whether an action is currently valid.
     * The location panel uses this to disable activities whose money or role
     * requirement is not met. The engine remains the source of truth.
     */
    public boolean canStartAction(String eventId) {
        EventDefinition event = eventMap.get(eventId);
        if (event == null || event.getTriggerType() != EventDefinition.ACTION_CLICK) {
            return false;
        }
        return ConditionChecker.matchesAll(event.getConditions(), state)
                && eventHasAvailableOption(event);
    }

    /** A choice must exist before an event is opened; otherwise the player could get stuck. */
    private boolean eventHasAvailableOption(EventDefinition event) {
        for (int i = 0; i < event.getOptions().size(); i++) {
            if (ConditionChecker.matchesAll(event.getOptions().get(i).getConditions(), state)) {
                return true;
            }
        }
        return false;
    }

    // =====================================================================
    //  结算：一次 Outcome 真正执行
    // =====================================================================

    /**
     * 按概率规则抽出一个结果。
     *
     * 这里就是多态的用处：引擎只知道“规则”这个接口会给我一个结果，
     * 完全不知道背后是固定概率还是按任务表现算概率，也没有 if 分支。
     * 想加第三种规则，只要再写一个实现类并在 ruleFor 里注册。
     */
    private Outcome pickOutcome(Option op) {
        ProbabilityRule rule = ruleFor(op);
        return rule.pick(op.getOutcomes(), state, state.random);
    }

    /** 根据选项里记录的标记，选出对应的规则实现。 */
    private ProbabilityRule ruleFor(Option op) {
        if (op.getProbabilityRule() == Option.TASK_PERFORMANCE) {
            return new PerformanceRule(op.getPerformanceTaskId());
        }
        return new FixedRule();
    }

    /**
     * 方便别的类（界面、测试）问“这个进度质量大概会是什么表现”，
     * 真正实现放在 PerformanceRule 里，只有一份表。
     */
    public static int[] performanceProbabilities(int progress, int quality) {
        return PerformanceRule.table(progress, quality);
    }

    /**
     * 真正执行一个 Outcome：
     *  1) 算出“本来要多长时间”，再被最早的固定日程/截止/结束边界截断；
     *  2) 按实际做了多少，用 effectMode 换算数值变化；
     *  3) 任务收益先乘属性/精力系数，再乘时间比例；
     *  4) 创建/冻结/关闭任务和标记这类“离散效果”只在完整做完时才提交；
     *  5) 推进时间，记录历史。
     */
    private void settle(Option option, Outcome outcome) {
        int planned = outcome.getDurationMinutes();
        int target = state.time + planned;
        int limit = earliestBoundaryAfter(state.time);
        int stop = target;
        if (stop > limit) {
            stop = limit;          // 被固定日程/截止/结束边界截断
        }
        int actual = stop - state.time;
        boolean interrupted = actual < planned;
        double ratio = 1.0;
        if (planned > 0) {
            ratio = (double) actual / (double) planned;
        }

        // 行动开始时的精力快照：收益系数用它，不能拿结算后掉下来的精力回算
        int energyAtStart = state.stats.getEnergy();

        // ---------- 1) 六项数值 ----------
        for (Map.Entry<String, Integer> e : outcome.getStatChanges().entrySet()) {
            String field = e.getKey();
            int delta = e.getValue().intValue();
            if (delta == 0) {
                continue;
            }
            if (field.equals("money")) {
                // 金钱按“一次性支付”处理：被打断就不收/不退，避免重复收费
                if (!interrupted) {
                    state.stats.add(field, delta);
                }
                continue;
            }
            int applied = delta;
            if (outcome.getEffectMode() == Outcome.PER_HOUR) {
                applied = (int) Math.round(delta * actual / 60.0); // 每小时效果 × 实际小时数
            } else if (outcome.getEffectMode() == Outcome.PRORATE && interrupted) {
                applied = (int) Math.round(delta * ratio);         // 按完成比例打折
            }
            // 压力增加才乘心理韧性系数；减压不乘
            if (field.equals("stress") && applied > 0) {
                applied = (int) Math.round(applied * Modifier.stressFactor(outcome.getModifiers(), state));
            }
            state.stats.add(field, applied);
        }

        // ---------- 2) 任务进度与质量 ----------
        double taskFactor = Modifier.taskFactor(outcome.getModifiers(), state, energyAtStart);
        for (Map.Entry<String, Integer> e : outcome.getTaskProgressChanges().entrySet()) {
            applyTaskChange(e.getKey(), e.getValue().intValue(), true,
                    taskFactor, ratio, interrupted, outcome.getEffectMode());
        }
        for (Map.Entry<String, Integer> e : outcome.getTaskQualityChanges().entrySet()) {
            applyTaskChange(e.getKey(), e.getValue().intValue(), false,
                    taskFactor, ratio, interrupted, outcome.getEffectMode());
        }

        // ---------- 3) 离散效果（只在完整执行时提交） ----------
        if (!interrupted) {
            for (int i = 0; i < outcome.getAddTasks().size(); i++) {
                TaskInit init = outcome.getAddTasks().get(i);
                createTask(init.taskId, init.progress, init.quality);
            }
            for (int i = 0; i < outcome.getFreezeTasks().size(); i++) {
                Task t = state.getTask(outcome.getFreezeTasks().get(i));
                if (t != null) {
                    t.freeze();
                }
            }
            for (int i = 0; i < outcome.getCloseTasks().size(); i++) {
                Task t = state.getTask(outcome.getCloseTasks().get(i));
                if (t != null) {
                    t.close();
                }
            }
            for (Map.Entry<String, String> e : outcome.getSetFlags().entrySet()) {
                state.flags.put(e.getKey(), e.getValue());
            }
        }

        // ---------- 4) 推进时间 ----------
        state.time = stop;

        // ---------- 5) 记录历史与冷却 ----------
        if (currentEvent != null) {
            state.occurredEvents.add(currentEvent.getId());
            state.lastEventTime.put(currentEvent.getId(), Integer.valueOf(state.time));
        }
        String log = eventTitle == null ? "" : eventTitle;
        state.history.push("【" + getDayName(state.day()) + " " + getClockText(state.minuteOfDay())
                + "】" + log + "：" + stripLine(outcome.getResultText()));
        if (state.history.size() > 40) {
            state.history.remove(0); // 只留最近 40 条，避免越玩越占内存
        }

        // ---------- 6) 结果文字（被打断时追加提示） ----------
        String text = outcome.getResultText();
        if (interrupted) {
            text = text + "\n\n（时间到了，你不得不先去做别的事情，实际只做了 "
                    + actual + " 分钟。）";
        }
        currentOutcome = outcome;
        eventBody = text;
    }

    /** 应用一次任务变化：先乘属性系数，再按时间比例打折，最后写进任务。 */
    private void applyTaskChange(String taskId, int delta, boolean isProgress,
                                 double factor, double ratio, boolean interrupted, int effectMode) {
        if (delta == 0) {
            return;
        }
        Task task = state.getTask(taskId);
        if (task == null) {
            return; // 任务不存在就安静跳过（内容校验阶段会把这种引用查出来）
        }
        int applied = delta;
        if (delta > 0) {
            applied = (int) Math.round(delta * factor); // 只有正向收益吃能力/精力修正
        }
        if (effectMode == Outcome.PER_HOUR) {
            applied = (int) Math.round(applied * ratio);
        } else if (effectMode == Outcome.PRORATE && interrupted) {
            applied = (int) Math.round(applied * ratio);
        }
        if (isProgress) {
            task.addProgress(applied);
        } else {
            task.addQuality(applied);
        }
    }

    /**
     * 当前时刻之后，最早的“边界”是哪一分钟？
     * 边界包括：下一件固定日程/截止、游戏结束时间。
     * 多小时的行动会被它截断（例如周四早上 07:00 睡觉，10:00 有课就只睡 3 小时）。
     */
    private int earliestBoundaryAfter(int fromTime) {
        int best = END_TIME;
        Object[] entries = scheduleQueue.toArray();
        for (int i = 0; i < entries.length; i++) {
            ScheduleEntry e = (ScheduleEntry) entries[i];
            if (e.isDone()) {
                continue;
            }
            int start = e.getAbsoluteStart();
            if (start > fromTime && start < best) {
                best = start;
            }
        }
        return best;
    }

    /** 按模板创建一个任务（同 ID 已存在则什么都不做）。 */
    private void createTask(String taskId, int progress, int quality) {
        Task template = taskTemplates.get(taskId);
        if (template == null) {
            return;
        }
        if (state.getTask(taskId) != null) {
            return; // 规则 R10：已存在就不覆盖
        }
        Task task = template.copyTemplate();
        task.setProgress(progress);
        task.setQuality(quality);
        state.addTask(task);
    }

    // =====================================================================
    //  结束与结局
    // =====================================================================

    /** 到达第 7 天 24:00：结算数值、算出一个结局。 */
    private void finishGame() {
        phase = PHASE_ENDED;
        currentEvent = null;

        // 综合分：学业最重要，其次是压力/生活/健康，再看 Project 的完成情况
        int projectBonus = 0;
        Task project = state.getTask("T_CS201_PROJECT");
        if (project != null) {
            if (project.getStatus() == Task.READY) {
                projectBonus = 10;
            } else if (project.getStatus() == Task.LOCKED || project.getStatus() == Task.CLOSED) {
                projectBonus = 6;
            }
        }

        int score = (int) Math.round(
                state.stats.getAcademic() * 0.40
                + (100 - state.stats.getStress()) * 0.15
                + state.stats.getLife() * 0.15
                + state.stats.getHealth() * 0.20
                + projectBonus);

        if (score >= 82) {
            endingTitle = "一、传说中的第七周幸存者";
            endingReason = "你不仅活下来了，还活得不错。";
        } else if (score >= 65) {
            endingTitle = "二、有惊无险";
            endingReason = "该交的都交了，该睡的觉少睡了几个晚上。";
        } else if (score >= 48) {
            endingTitle = "三、勉强活着";
            endingReason = "第七周结束了，你只想躺一整天。";
        } else {
            endingTitle = "四、这一周把你打败了";
            endingReason = "事情太多，你终于明白有些周只能熬过去。";
        }
        endingText = "Week 7 结束了。综合分 " + score + " / 100。\n\n" + endingReason;
        state.history.push("【结束】" + endingTitle);
    }

    // =====================================================================
    //  给界面用的查询方法（界面只读这些，不直接改状态）
    // =====================================================================

    public GameState getState() { return state; }
    public int getPhase() { return phase; }
    public EventDefinition getCurrentEvent() { return currentEvent; }
    public Option getCurrentOption() { return currentOption; }
    public Outcome getCurrentOutcome() { return currentOutcome; }
    public String getEventTitle() { return eventTitle; }
    public String getEventBody() { return eventBody; }
    public String getEndingTitle() { return endingTitle; }
    public String getEndingText() { return endingText; }

    /** Todo 列表：只把还没结束的任务拿出来（已关闭的不显示）。 */
    public ArrayList<Task> visibleTasks() {
        ArrayList<Task> list = new ArrayList<Task>();
        for (int i = 0; i < state.taskOrder.size(); i++) {
            Task t = state.getTask(state.taskOrder.get(i));
            if (t == null) {
                continue;
            }
            if (t.getStatus() == Task.CLOSED) {
                continue;
            }
            list.add(t);
        }
        return list;
    }

    /** 常驻自由行动（睡觉、休息、吃饭……）：从事件库里按触发类型筛出来。 */
    public ArrayList<EventDefinition> freeActions() {
        ArrayList<EventDefinition> list = new ArrayList<EventDefinition>();
        for (int i = 0; i < eventList.size(); i++) {
            EventDefinition e = eventList.get(i);
            if (e.getTriggerType() != EventDefinition.ACTION_CLICK) {
                continue;
            }
            if (!ConditionChecker.matchesAll(e.getConditions(), state)) {
                continue;
            }
            list.add(e);
        }
        return list;
    }

    /** 右上角显示的“下一安排：18:00 游泳”。 */
    public String getNextScheduleText() {
        ScheduleEntry best = null;
        Object[] entries = scheduleQueue.toArray();
        for (int i = 0; i < entries.length; i++) {
            ScheduleEntry e = (ScheduleEntry) entries[i];
            if (e.isDone()) {
                continue;
            }
            if (e.getAbsoluteStart() < state.time) {
                continue;
            }
            if (best == null || e.getAbsoluteStart() < best.getAbsoluteStart()) {
                best = e;
            }
        }
        if (best == null) {
            return "本周没有更多固定安排了";
        }
        return getClockText(best.getStartMinuteOfDay()) + " " + best.getName();
    }

    /**
     * 接下来还有哪些固定安排（按时间排序，最多 limit 条）。
     * 界面右侧的“接下来”面板用它，让玩家随时知道后面被什么占住了。
     */
    public ArrayList<String> getUpcomingSchedule(int limit) {
        ArrayList<ScheduleEntry> list = new ArrayList<ScheduleEntry>();
        Object[] entries = scheduleQueue.toArray();
        for (int i = 0; i < entries.length; i++) {
            ScheduleEntry e = (ScheduleEntry) entries[i];
            if (e.isDone()) {
                continue;
            }
            if (e.getAbsoluteStart() < state.time) {
                continue;
            }
            list.add(e);
        }
        // 按时间排序（数量很小，直接选择排序即可，不必再引入 Collections.sort）
        for (int i = 0; i < list.size(); i++) {
            for (int j = i + 1; j < list.size(); j++) {
                if (list.get(j).compareTo(list.get(i)) < 0) {
                    ScheduleEntry temp = list.get(i);
                    list.set(i, list.get(j));
                    list.set(j, temp);
                }
            }
        }
        ArrayList<String> result = new ArrayList<String>();
        for (int i = 0; i < list.size() && i < limit; i++) {
            ScheduleEntry e = list.get(i);
            String type = "";
            if (e.getType() == ScheduleEntry.DEADLINE) {
                type = "截止";
            } else if (e.getType() == ScheduleEntry.OPTIONAL) {
                type = "可选";
            }
            result.add(getDayName(e.getDay()) + " " + getClockText(e.getStartMinuteOfDay())
                    + "　" + e.getName() + (type.length() > 0 ? "（" + type + "）" : ""));
        }
        return result;
    }

    /** 顶部时间文字，例如 “第 4 天 · 周一 12/07 · 14:00”。 */
    public String getTimeText() {
        // 到达结束边界时 state.time 正好是 10080，day() 会算出第 8 天，
        // 但游戏里没有第 8 天，这里特判成“第 7 天 24:00”。
        if (state.time >= END_TIME) {
            return "第 7 天 · 周四 12/10 · 24:00（结束）";
        }
        return "第 " + state.day() + " 天 · " + getDayName(state.day())
                + " · " + getClockText(state.minuteOfDay());
    }

    /** 把分钟数变成 “14:05” 这种钟表文字。 */
    public static String getClockText(int minuteOfDay) {
        int hour = minuteOfDay / 60;
        int minute = minuteOfDay % 60;
        String h = hour < 10 ? "0" + hour : "" + hour;
        String m = minute < 10 ? "0" + minute : "" + minute;
        return h + ":" + m;
    }

    /** 第几天对应的星期（第 1 天是 12/4 周五）。 */
    public static String getDayName(int day) {
        if (day == 1) return "周五 12/04";
        if (day == 2) return "周六 12/05";
        if (day == 3) return "周日 12/06";
        if (day == 4) return "周一 12/07";
        if (day == 5) return "周二 12/08";
        if (day == 6) return "周三 12/09";
        return "周四 12/10";
    }

    /** 结果文字在历史里只留第一行，避免侧栏被撑爆。 */
    private String stripLine(String text) {
        if (text == null) {
            return "";
        }
        int index = text.indexOf('\n');
        if (index < 0) {
            return text;
        }
        return text.substring(0, index);
    }
}
