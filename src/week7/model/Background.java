package week7.model;

import java.util.ArrayList;
import java.util.HashMap;

/** 前六周的随机经历：改初始数值、给任务进度、加标记、决定起床时间。 */
public class Background {
    public final String id;
    public final String category;
    public final String desc;
    public final int weight;
    public final ArrayList<Condition> conds = new ArrayList<Condition>();
    public final HashMap<String, Integer> stats = new HashMap<String, Integer>();
    public final ArrayList<String[]> addTasks = new ArrayList<String[]>();
    public final HashMap<String, Integer> progress = new HashMap<String, Integer>();
    public final HashMap<String, Integer> quality = new HashMap<String, Integer>();
    public final HashMap<String, String> flags = new HashMap<String, String>();
    public int wakeAt = -1;

    public Background(String id, String category, String desc, int weight) {
        this.id = id;
        this.category = category;
        this.desc = desc;
        this.weight = weight;
    }

    public Background ch(String field, int delta) { stats.put(field, delta); return this; }
    public Background task(String taskId, int p, int q) { addTasks.add(new String[]{taskId, "" + p, "" + q}); return this; }
    public Background pg(String taskId, int d) { progress.put(taskId, d); return this; }
    public Background ql(String taskId, int d) { quality.put(taskId, d); return this; }
    public Background fl(String key, String value) { flags.put(key, value); return this; }
    public Background wake(int minute) { wakeAt = minute; return this; }
    public Background req(Condition c) { conds.add(c); return this; }
}
