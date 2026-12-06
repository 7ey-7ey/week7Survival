package week7.model;

/**
 * ScheduleEntry —— 一个“固定日程 / 截止 / 可选活动”条目。
 *
 * 三种类型（规则文档 02 §2.2）：
 *  APPOINTMENT 固定安排：上课、展示、游泳课……时间到了必须进入这个事件，占掉真实时长。
 *  DEADLINE    截止：0 分钟结算，把对应任务冻结并存快照（例如 12/9 23:50 提交项目）。
 *  OPTIONAL    可选邀请：到点问玩家去不去，不去不消耗时间，错过就不再来。
 *
 * 【为什么实现 Comparable】
 * 引擎里用 PriorityQueue（小顶堆）按“绝对时间”管理日程，
 * PriorityQueue 需要知道怎么比较两个元素的大小，所以让 ScheduleEntry 实现
 * Comparable 接口并重写 compareTo —— 这样堆里永远是“最早的那个”在堆顶，
 * 取“下一个要发生的安排”就是 O(log n)，不用每次遍历整个表。
 *
 * 【对应课程知识点】
 * Lecture 7 object comparing（Comparable / compareTo）
 * Lecture 16 heap & priority queue（堆的性质与用途）
 */
public class ScheduleEntry implements Comparable<ScheduleEntry> {

    public static final int APPOINTMENT = 0;
    public static final int DEADLINE = 1;
    public static final int OPTIONAL = 2;

    private String id;
    private String name;
    private int type;
    private int day;                 // 第几天：1 = 12/4 周五 ... 7 = 12/10 周四
    private int startMinuteOfDay;    // 当天第几分钟开始（13:15 = 795）
    private int endMinuteOfDay;      // 当天第几分钟结束（截止类 = 开始时间）
    private String eventId;          // 到点要触发哪个事件
    private boolean mandatory;       // 是否必须进入事件
    private boolean done;            // 引擎处理过就标 true，避免重复触发

    // 出现条件：例如 STATS102 Recitation 只在玩家是 TA 时才存在
    private java.util.ArrayList<Condition> conditions = new java.util.ArrayList<Condition>();

    public ScheduleEntry(String id, String name, int type, int day,
                         int startMinuteOfDay, int endMinuteOfDay,
                         String eventId, boolean mandatory) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.day = day;
        this.startMinuteOfDay = startMinuteOfDay;
        this.endMinuteOfDay = endMinuteOfDay;
        this.eventId = eventId;
        this.mandatory = mandatory;
        this.done = false;
    }

    /** 加一条出现条件。 */
    public ScheduleEntry require(Condition condition) {
        conditions.add(condition);
        return this;
    }

    public java.util.ArrayList<Condition> getConditions() {
        return conditions;
    }

    /** 换算成“从第 1 天 00:00 起算的绝对分钟”，方便和 GameState.time 直接比较。 */
    public int getAbsoluteStart() {
        return (day - 1) * GameState.DAY_MINUTES + startMinuteOfDay;
    }

    public int getAbsoluteEnd() {
        return (day - 1) * GameState.DAY_MINUTES + endMinuteOfDay;
    }

    /**
     * 比较规则：先比开始时间，再比 ID。
     * 第二层比较很重要：同一时刻有多个事项时，用 ID 保证顺序稳定（规则要求“稳定 ID 排序”），
     * 这样同一个随机种子重放，顺序一定一样。
     */
    public int compareTo(ScheduleEntry other) {
        int mine = getAbsoluteStart();
        int theirs = other.getAbsoluteStart();
        if (mine != theirs) {
            return mine - theirs;
        }
        return id.compareTo(other.id);
    }

    // ---------- getter / setter ----------
    public String getId() { return id; }
    public String getName() { return name; }
    public int getType() { return type; }
    public int getDay() { return day; }
    public int getStartMinuteOfDay() { return startMinuteOfDay; }
    public int getEndMinuteOfDay() { return endMinuteOfDay; }
    public String getEventId() { return eventId; }
    public boolean isMandatory() { return mandatory; }
    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }
}
