package week7.model;

import java.util.ArrayList;

/** 固定日程：课程、截止、可选活动。按绝对分钟排序。 */
public class ScheduleEntry implements Comparable<ScheduleEntry> {
    public static final int APPOINTMENT = 0, DEADLINE = 1, OPTIONAL = 2;

    public final String id;
    public final String name;
    public final int type;
    public final int day;
    public final int start;
    public final int end;
    public final String eventId;
    public final ArrayList<Condition> conds = new ArrayList<Condition>();
    public boolean done = false;
    public boolean hidden = false;

    public ScheduleEntry(String id, String name, int type, int day, int start, int end, String eventId) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.day = day;
        this.start = start;
        this.end = end;
        this.eventId = eventId;
    }

    public ScheduleEntry req(Condition c) {
        conds.add(c);
        return this;
    }

    /** 隐藏日程：照常触发，但不出现在“接下来的安排”里（例如随堂 Quiz）。 */
    public ScheduleEntry hide() {
        hidden = true;
        return this;
    }

    public int absStart() {
        return (day - 1) * GameState.DAY + start;
    }

    public int compareTo(ScheduleEntry o) {
        int d = absStart() - o.absStart();
        if (d != 0) return d;
        int p = priority(type) - priority(o.type);
        return p != 0 ? p : id.compareTo(o.id);
    }

    private static int priority(int type) {
        if (type == DEADLINE) return 0;
        if (type == APPOINTMENT) return 1;
        return 2;
    }
}
