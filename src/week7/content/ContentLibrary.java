package week7.content;

import week7.model.Background;
import week7.model.EventDefinition;
import week7.model.Location;
import week7.model.LocationActivity;
import week7.model.ScheduleEntry;
import week7.model.Task;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * ContentLibrary —— 把四个内容库（Task / Event / Schedule / Background）装进引擎。
 *
 * 为什么要有这一个“装配”类：
 * 引擎只接受“已经整理好的数据结构”（HashMap 按 ID 查事件、PriorityQueue 用的日程表），
 * 但不认识 content 包里的四个库具体怎么写的。
 * 由本类负责把 List 转成 Map、检查 ID 有没有重复，
 * 于是“改内容”和“改引擎”彻底解耦：加内容只动四个库，
 * GameEngine 一行都不用改。
 */
public class ContentLibrary {

    /** 把事件列表转成按 ID 索引的 HashMap（O(1) 查找，见规则文档 §8）。 */
    public static HashMap<String, EventDefinition> toEventMap(ArrayList<EventDefinition> events) {
        HashMap<String, EventDefinition> map = new HashMap<String, EventDefinition>();
        for (int i = 0; i < events.size(); i++) {
            EventDefinition e = events.get(i);
            if (map.containsKey(e.getId())) {
                throw new IllegalStateException("事件 ID 重复：" + e.getId());
            }
            map.put(e.getId(), e);
        }
        return map;
    }

    /** 任务模板同样转成 Map。 */
    public static HashMap<String, Task> toTaskMap(ArrayList<Task> tasks) {
        HashMap<String, Task> map = new HashMap<String, Task>();
        for (int i = 0; i < tasks.size(); i++) {
            Task t = tasks.get(i);
            if (map.containsKey(t.getId())) {
                throw new IllegalStateException("任务 ID 重复：" + t.getId());
            }
            map.put(t.getId(), t);
        }
        return map;
    }

    /**
     * 内容自检：把所有引用都过一遍，避免玩到一半才发现引用了不存在的东西。
     * 这是内容团队和程序之间的“合同检查”，一旦出错在启动时就报出来。
     */
    public static void validate(ArrayList<EventDefinition> events,
                                ArrayList<Task> tasks,
                                ArrayList<ScheduleEntry> schedules) {
        HashMap<String, Task> taskMap = toTaskMap(tasks);
        HashMap<String, EventDefinition> eventMap = toEventMap(events);

        // 每个任务都必须有工作事件
        for (int i = 0; i < tasks.size(); i++) {
            Task t = tasks.get(i);
            if (t.getWorkEventId() != null && !eventMap.containsKey(t.getWorkEventId())) {
                throw new IllegalStateException("任务 " + t.getId() + " 引用了不存在的事件 "
                        + t.getWorkEventId());
            }
        }
        // 每条日程都必须有对应事件
        for (int i = 0; i < schedules.size(); i++) {
            ScheduleEntry s = schedules.get(i);
            if (!eventMap.containsKey(s.getEventId())) {
                throw new IllegalStateException("日程 " + s.getId() + " 引用了不存在的事件 "
                        + s.getEventId());
            }
        }
    }

    /**
     * Check map content that is not part of the original three libraries.
     * Every activity must point to a real task or event, so a typo in the map
     * data fails at startup instead of creating a button that cannot work.
     */
    public static void validateLocations(ArrayList<Location> locations,
                                         ArrayList<EventDefinition> events,
                                         ArrayList<Task> tasks) {
        HashMap<String, EventDefinition> eventMap = toEventMap(events);
        HashMap<String, Task> taskMap = toTaskMap(tasks);
        HashMap<String, Boolean> locationIds = new HashMap<String, Boolean>();
        for (int i = 0; i < locations.size(); i++) {
            Location location = locations.get(i);
            if (locationIds.containsKey(location.getId())) {
                throw new IllegalStateException("地点 ID 重复：" + location.getId());
            }
            locationIds.put(location.getId(), Boolean.TRUE);
            for (int j = 0; j < location.getActivities().size(); j++) {
                LocationActivity activity = location.getActivities().get(j);
                if (activity.getTaskId() != null
                        && !taskMap.containsKey(activity.getTaskId())) {
                    throw new IllegalStateException("地点 " + location.getId()
                            + " 引用了不存在的任务 " + activity.getTaskId());
                }
                if (activity.getEventId() != null
                        && !eventMap.containsKey(activity.getEventId())) {
                    throw new IllegalStateException("地点 " + location.getId()
                            + " 引用了不存在的事件 " + activity.getEventId());
                }
            }
        }
    }
}
