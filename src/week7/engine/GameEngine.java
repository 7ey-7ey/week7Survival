package week7.engine;

import week7.model.Attributes;
import week7.model.Background;
import week7.model.Event;
import week7.model.GameState;
import week7.model.Option;
import week7.model.Outcome;
import week7.model.ScheduleEntry;
import week7.model.Task;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/** 游戏引擎：时间怎么走、事件怎么抽、结果怎么结算。界面只读它，不直接改状态。 */
public class GameEngine {
    public static final int FREE = 0, OPTION = 1, RESULT = 2, ENDED = 3, INTRO = 4;
    public static final int END_TIME = 7 * GameState.DAY;
    public static final int RANDOM_RATE = 20;

    private final ArrayList<Background> backgrounds;
    private final HashMap<String, Event> eventMap;
    private final ArrayList<Event> eventList;
    private final ArrayList<ScheduleEntry> scheduleAll;
    private final HashMap<String, Task> taskTemplates;

    private GameState state = new GameState();
    private PriorityQueue<ScheduleEntry> queue;
    private int phase = FREE;
    private boolean rolled = true;
    private int nodeTime = 0;

    private Event currentEvent;
    private Option currentOption;
    private Outcome currentOutcome;
    private String title = "自由时间";
    private String body = "";
    private String endingTitle = "第七周结束了";
    private String endingText = "";

    public GameEngine(ArrayList<Background> backgrounds, ArrayList<Event> events,
                      ArrayList<ScheduleEntry> schedule, ArrayList<Task> tasks) {
        this.backgrounds = backgrounds;
        this.eventList = events;
        this.scheduleAll = schedule;
        this.eventMap = new HashMap<String, Event>();
        for (Event e : events) eventMap.put(e.id, e);
        this.taskTemplates = new HashMap<String, Task>();
        for (Task t : tasks) taskTemplates.put(t.id, t);
    }

    // ---------------------------------------------------------------- 开局

    public void start(Attributes attrs, String role) {
        state = new GameState();
        state.attrs = attrs;
        state.stats.money = 350 + 50 * attrs.wealth;   // 400-600，平均 500
        if (role != null && !role.equals("none")) state.roles.put(role, true);

        createTask("T_CS201_PROJECT", 0, 0);
        createTask("T_GCH_DAY1", 0, 0);
        if (state.role("ta")) createTask("T_TA_RECITATION", 0, 0);
        if (state.role("club")) createTask("T_CLUB_WORK", 0, 0);
        if (state.role("research")) createTask("T_RESEARCH", 0, 0);
        if (state.role("competition")) createTask("T_COMPETITION", 0, 0);

        StringBuilder intro = new StringBuilder("前六周的你：\n");
        for (String cat : new String[]{"CS201", "PROJECT", "SIM", "BODY", "WAKEUP"}) {
            Background b = pickBackground(cat);
            if (b != null) {
                applyBackground(b);
                intro.append("· ").append(b.desc).append("\n");
            }
        }
        if (state.time == 0) state.time = 480;
        buildSchedule();
        // 周二~周四随机一天随堂 Quiz：玩家看不到这条日程
        int quizDay = 5 + state.random.nextInt(3);
        queue.add(new ScheduleEntry("S_CS201_QUIZ", "CS201 随堂 Quiz", ScheduleEntry.APPOINTMENT,
                quizDay, 870, 900, "E_CS201_QUIZ").hide());

        phase = INTRO;
        title = "前六周发生了什么";
        body = intro.toString();
        rolled = true;
    }

    private Background pickBackground(String category) {
        ArrayList<Background> pool = new ArrayList<Background>();
        ArrayList<Integer> weights = new ArrayList<Integer>();
        for (Background b : backgrounds) {
            if (!b.category.equals(category) || !Rules.all(b.conds, state)) continue;
            pool.add(b);
            weights.add(b.weight);
        }
        return pool.isEmpty() ? null : pool.get(Rules.pick(weights, state.random));
    }

    private void applyBackground(Background b) {
        for (Map.Entry<String, Integer> e : b.stats.entrySet()) state.stats.add(e.getKey(), e.getValue());
        for (String[] t : b.addTasks) createTask(t[0], Integer.parseInt(t[1]), Integer.parseInt(t[2]));
        for (Map.Entry<String, Integer> e : b.progress.entrySet()) {
            Task t = state.task(e.getKey());
            if (t != null) t.addProgress(e.getValue());
        }
        for (Map.Entry<String, Integer> e : b.quality.entrySet()) {
            Task t = state.task(e.getKey());
            if (t != null) t.addQuality(e.getValue());
        }
        state.flags.putAll(b.flags);
        if (b.wakeAt >= 0) state.time = b.wakeAt;
        state.log("【开局】" + b.desc);
    }

    private void buildSchedule() {
        queue = new PriorityQueue<ScheduleEntry>();
        for (ScheduleEntry s : scheduleAll) {
            if (Rules.all(s.conds, state)) queue.add(s);
        }
    }

    // ---------------------------------------------------------------- 主循环

    private void next() {
        if (state.time >= END_TIME) {
            finish();
            return;
        }
        nodeTime = state.time;
        ScheduleEntry due = takeDue();
        if (due != null) {
            rolled = true;
            load(due.eventId, due.name);
            return;
        }
        if (!rolled) {
            rolled = true;
            Event e = rollRandom();
            if (e != null) {
                load(e.id, e.name);
                return;
            }
        }
        phase = FREE;
        currentEvent = null;
        currentOption = null;
        currentOutcome = null;
        title = "自由时间";
        body = "现在没有必须马上处理的事情。点左边的任务继续准备，或者做点别的。";
    }

    private ScheduleEntry takeDue() {
        while (!queue.isEmpty()) {
            ScheduleEntry top = queue.peek();
            if (top.done) {
                queue.poll();
                continue;
            }
            if (top.absStart() <= state.time) {
                top.done = true;
                queue.poll();
                return top;
            }
            return null;
        }
        return null;
    }

    private void load(String eventId, String eventTitle) {
        Event e = eventMap.get(eventId);
        if (e == null) {
            phase = FREE;
            return;
        }
        currentEvent = e;
        currentOption = null;
        currentOutcome = null;
        title = eventTitle == null ? e.name : eventTitle;
        body = e.desc;
        phase = OPTION;
        if (visibleOptions().isEmpty()) {
            // 条件不满足（例如钱不够、任务已结束）：不进入死局，直接回到自由时间
            phase = FREE;
            currentEvent = null;
            title = "这件事现在做不了";
            body = "条件不满足，你只好先去做别的。";
        }
    }

    private Event rollRandom() {
        if (state.random.nextInt(100) >= RANDOM_RATE) return null;
        ArrayList<Event> pool = new ArrayList<Event>();
        ArrayList<Integer> weights = new ArrayList<Integer>();
        for (Event e : eventList) {
            if (e.trigger != Event.RANDOM || !Rules.all(e.conds, state)) continue;
            if (!e.repeatable && state.occurred.contains(e.id)) continue;
            Integer last = state.lastTime.get(e.id);
            if (last != null && e.cooldown > 0 && state.time - last < e.cooldown) continue;
            int w = (int) Math.round(e.weight * Rules.weightFactor(e.weightMod, state));
            if (w <= 0) continue;
            pool.add(e);
            weights.add(w);
        }
        return pool.isEmpty() ? null : pool.get(Rules.pick(weights, state.random));
    }

    // ---------------------------------------------------------------- 玩家操作

    public ArrayList<Option> visibleOptions() {
        ArrayList<Option> list = new ArrayList<Option>();
        if (currentEvent == null) return list;
        for (Option o : currentEvent.options) if (Rules.all(o.conds, state)) list.add(o);
        return list;
    }

    public void selectOption(int index) {
        if (phase != OPTION) return;
        ArrayList<Option> options = visibleOptions();
        if (index < 0 || index >= options.size()) return;
        currentOption = options.get(index);
        currentOutcome = pickOutcome(currentOption);
        settle(currentOutcome);
        phase = RESULT;
    }

    public void continueAfterResult() {
        if (phase == INTRO) {
            phase = FREE;
            next();
            return;
        }
        if (phase != RESULT) return;
        // 零耗时（拒绝/通知）回到同一节点，不重新抽随机事件
        rolled = state.time == nodeTime;
        next();
    }

    public void selectTask(String taskId) {
        if (phase != FREE) return;
        Task t = state.task(taskId);
        if (t == null || !t.canWork() || t.workEvent == null) return;
        load(t.workEvent, t.name);
    }

    public void selectAction(String eventId) {
        if (phase != FREE) return;
        load(eventId, null);
    }

    private Outcome pickOutcome(Option op) {
        if (op.perfTask == null) {
            ArrayList<Integer> weights = new ArrayList<Integer>();
            for (Outcome o : op.outcomes) weights.add(o.prob);
            return op.outcomes.get(Rules.pick(weights, state.random));
        }
        int progress, quality;
        if (op.perfTask.equals("T_CS201_PRE")) {
            // 暂定：展示同时看提交快照与展示准备，取较小值（规则 02 §6.3）
            Task pre = state.task("T_CS201_PRE");
            Task project = state.task("T_CS201_PROJECT");
            int pp = pre == null ? 0 : pre.effectiveProgress();
            int pq = pre == null ? 0 : pre.effectiveQuality();
            int jp = project == null ? 0 : project.effectiveProgress();
            int jq = project == null ? 0 : project.effectiveQuality();
            progress = Math.min(pp, jp);
            quality = Math.min(pq, jq);
        } else {
            Task t = state.task(op.perfTask);
            progress = t == null ? 0 : t.effectiveProgress();
            quality = t == null ? 0 : t.effectiveQuality();
        }
        int[] p = Rules.performance(progress, quality);
        ArrayList<Integer> weights = new ArrayList<Integer>();
        for (int x : p) weights.add(x);
        int idx = Rules.pick(weights, state.random);
        String want = idx == 0 ? "GOOD" : (idx == 2 ? "POOR" : "NORMAL");
        for (Outcome o : op.outcomes) if (o.id.equals(want)) return o;
        return op.outcomes.get(0);
    }

    // ---------------------------------------------------------------- 结算

    private void settle(Outcome o) {
        int planned = o.minutes;
        int stop = Math.min(state.time + planned, boundary());
        int actual = stop - state.time;
        boolean cut = actual < planned;
        double ratio = planned > 0 ? (double) actual / planned : 1.0;
        int energyAtStart = state.stats.energy;

        for (Map.Entry<String, Integer> e : o.stats.entrySet()) {
            String f = e.getKey();
            int d = e.getValue();
            if (d == 0) continue;
            if (f.equals("money")) {
                if (!cut) state.stats.add(f, d);
                continue;
            }
            int v = d;
            if (o.mode == Outcome.PER_HOUR) v = (int) Math.round(d * actual / 60.0);
            else if (o.mode == Outcome.PRORATE && cut) v = (int) Math.round(d * ratio);
            if (f.equals("stress") && v > 0) v = (int) Math.round(v * Rules.stressFactor(o, state));
            state.stats.add(f, v);
        }

        double factor = Rules.taskFactor(o, state, energyAtStart);
        for (Map.Entry<String, Integer> e : o.progress.entrySet()) {
            applyTask(e.getKey(), e.getValue(), true, factor, ratio, cut, o.mode);
        }
        for (Map.Entry<String, Integer> e : o.quality.entrySet()) {
            applyTask(e.getKey(), e.getValue(), false, factor, ratio, cut, o.mode);
        }

        if (!cut) {
            for (String[] t : o.addTasks) createTask(t[0], Integer.parseInt(t[1]), Integer.parseInt(t[2]));
            for (String id : o.freeze) {
                Task t = state.task(id);
                if (t != null) t.freeze();
            }
            for (String id : o.close) {
                Task t = state.task(id);
                if (t != null) t.close();
            }
            state.flags.putAll(o.flags);
        }

        state.time = stop;
        if (currentEvent != null) {
            state.occurred.add(currentEvent.id);
            state.lastTime.put(currentEvent.id, state.time);
        }
        state.log("【" + weekOf(state.day()) + " " + dayName(state.day()) + " " + clock(state.minute()) + "】"
                + title + "：" + firstLine(o.text));

        body = o.text;
        if (cut) body += "\n\n（时间到了，你不得不先去做别的事，实际只做了 " + actual + " 分钟。）";
    }

    private void applyTask(String id, int delta, boolean progress, double factor,
                           double ratio, boolean cut, int mode) {
        if (delta == 0) return;
        Task t = state.task(id);
        if (t == null) return;
        int v = delta;
        if (v > 0) v = (int) Math.round(v * factor);
        if (mode == Outcome.PER_HOUR) v = (int) Math.round(v * ratio);
        else if (mode == Outcome.PRORATE && cut) v = (int) Math.round(v * ratio);
        if (progress) t.addProgress(v);
        else t.addQuality(v);
    }

    private int boundary() {
        int best = END_TIME;
        for (ScheduleEntry s : queue) {
            if (s.done) continue;
            int t = s.absStart();
            if (t > state.time && t < best) best = t;
        }
        return best;
    }

    private void createTask(String id, int progress, int quality) {
        Task tpl = taskTemplates.get(id);
        if (tpl == null || state.task(id) != null) return;
        Task t = tpl.copy();
        t.setProgress(progress);
        t.setQuality(quality);
        state.addTask(t);
    }

    private void finish() {
        phase = ENDED;
        currentEvent = null;
        endingTitle = "第七周结束了";
        endingText = "你活到了周四晚上。最终状态与重要任务见右侧。";
        state.log("【结束】第七周结束");
    }

    // ---------------------------------------------------------------- 给界面用

    public GameState state() { return state; }
    public int phase() { return phase; }
    public String title() { return title; }
    public String body() { return body; }
    public String endingTitle() { return endingTitle; }
    public String endingText() { return endingText; }

    public ArrayList<Task> tasks() {
        ArrayList<Task> list = new ArrayList<Task>();
        for (Task t : state.tasks.values()) if (t.status != Task.CLOSED) list.add(t);
        return list;
    }

    public ArrayList<Event> actions() {
        ArrayList<Event> list = new ArrayList<Event>();
        for (Event e : eventList) {
            if (e.trigger != Event.ACTION || !Rules.all(e.conds, state)) continue;
            boolean usable = false;
            for (Option o : e.options) if (Rules.all(o.conds, state)) usable = true;
            if (usable) list.add(e);
        }
        return list;
    }

    public ArrayList<String> upcoming(int limit) {
        ArrayList<ScheduleEntry> list = new ArrayList<ScheduleEntry>();
        for (ScheduleEntry s : queue) {
            if (!s.done && !s.hidden && s.absStart() >= state.time) list.add(s);
        }
        list.sort(null);
        ArrayList<String> out = new ArrayList<String>();
        for (int i = 0; i < list.size() && i < limit; i++) {
            ScheduleEntry s = list.get(i);
            String tag = s.type == ScheduleEntry.DEADLINE ? "（截止）"
                    : (s.type == ScheduleEntry.OPTIONAL ? "（可选）" : "");
            out.add(weekOf(s.day) + " " + dayName(s.day) + " " + clock(s.start) + "　" + s.name + tag);
        }
        return out;
    }

    public String nextText() {
        ArrayList<String> u = upcoming(1);
        return u.isEmpty() ? "本周没有更多固定安排" : u.get(0);
    }

    public String timeText() {
        if (state.time >= END_TIME) return "Week 7 周四 24:00（结束）";
        return weekOf(state.day()) + " " + dayName(state.day()) + " " + clock(state.minute());
    }

    public static String clock(int minuteOfDay) {
        int h = minuteOfDay / 60, m = minuteOfDay % 60;
        return (h < 10 ? "0" + h : "" + h) + ":" + (m < 10 ? "0" + m : "" + m);
    }

    public static String dayName(int day) {
        String[] names = {"周五", "周六", "周日", "周一", "周二", "周三", "周四"};
        return day >= 1 && day <= 7 ? names[day - 1] : "周四";
    }

    /** 第 1-3 天是 Week 6，第 4-7 天是 Week 7。 */
    public static String weekOf(int day) {
        return day <= 3 ? "Week 6" : "Week 7";
    }

    private String firstLine(String text) {
        int i = text == null ? -1 : text.indexOf('\n');
        return i < 0 ? (text == null ? "" : text) : text.substring(0, i);
    }
}
