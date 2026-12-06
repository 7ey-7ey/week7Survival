package week7.model;

import java.util.ArrayList;
import java.util.HashMap;

/** 一个选项执行后的结果：数值变化、任务变化、时长、后续任务。 */
public class Outcome {
    public static final int COMPLETE = 0, PRORATE = 1, PER_HOUR = 2;

    public final String id;
    public final int prob;
    public final String text;
    public final int minutes;
    public int mode = COMPLETE;

    public final HashMap<String, Integer> stats = new HashMap<String, Integer>();
    public final HashMap<String, Integer> progress = new HashMap<String, Integer>();
    public final HashMap<String, Integer> quality = new HashMap<String, Integer>();
    public final ArrayList<String> mods = new ArrayList<String>();
    public final ArrayList<String[]> addTasks = new ArrayList<String[]>();
    public final ArrayList<String> freeze = new ArrayList<String>();
    public final ArrayList<String> close = new ArrayList<String>();
    public final HashMap<String, String> flags = new HashMap<String, String>();

    public Outcome(String id, int prob, String text, int minutes) {
        this.id = id;
        this.prob = prob;
        this.text = text;
        this.minutes = minutes;
    }

    public Outcome ch(String field, int delta) { stats.put(field, delta); return this; }
    public Outcome pg(String taskId, int delta) { progress.put(taskId, delta); return this; }
    public Outcome ql(String taskId, int delta) { quality.put(taskId, delta); return this; }
    public Outcome mod(String name) { mods.add(name); return this; }
    public Outcome mode(int m) { mode = m; return this; }
    public Outcome add(String taskId, int p, int q) { addTasks.add(new String[]{taskId, "" + p, "" + q}); return this; }
    public Outcome frz(String taskId) { freeze.add(taskId); return this; }
    public Outcome cls(String taskId) { close.add(taskId); return this; }
    public Outcome fl(String key, String value) { flags.put(key, value); return this; }
}
