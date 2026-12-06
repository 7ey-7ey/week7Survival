package week7.model;

/** 固定日程：到点自动打开对应事件。按时间排序，供 PriorityQueue 使用。 */
public class ScheduleEntry implements Comparable<ScheduleEntry> {
    public final String name;
    public final int time; // 从 12/04 00:00 起的绝对分钟
    public final String eventId;

    public ScheduleEntry(int day, int hour, int minute, String name, String eventId) {
        this.time = (day - 1) * GameState.DAY_MINUTES + hour * 60 + minute;
        this.name = name;
        this.eventId = eventId;
    }

    public int compareTo(ScheduleEntry other) {
        return Integer.compare(time, other.time);
    }
}
