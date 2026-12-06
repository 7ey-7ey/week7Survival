package week7.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Random;

/** 一局游戏里所有会变的东西；内容库是只读模板，不放在这里。 */
public class GameState {
    public static final int DAY = 1440;

    public int time = 0;
    public Attributes attrs = new Attributes();
    public Stats stats = new Stats();
    public final HashMap<String, Boolean> roles = new HashMap<String, Boolean>();
    public final LinkedHashMap<String, Task> tasks = new LinkedHashMap<String, Task>();
    public final HashMap<String, String> flags = new HashMap<String, String>();
    public final HashSet<String> occurred = new HashSet<String>();
    public final HashMap<String, Integer> lastTime = new HashMap<String, Integer>();
    public final ArrayList<String> history = new ArrayList<String>();
    public Random random = new Random();

    public Task task(String id) {
        return tasks.get(id);
    }

    public boolean role(String id) {
        return Boolean.TRUE.equals(roles.get(id));
    }

    public int day() {
        return time / DAY + 1;
    }

    public int minute() {
        return time % DAY;
    }

    public String flag(String key) {
        String v = flags.get(key);
        return v == null ? "false" : v;
    }

    public void addTask(Task t) {
        if (!tasks.containsKey(t.id)) tasks.put(t.id, t);
    }

    public void log(String line) {
        history.add(line);
        if (history.size() > 40) history.remove(0);
    }
}
