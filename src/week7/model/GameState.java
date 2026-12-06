package week7.model;

import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/** 一局游戏里所有会变的东西。每局都新建一个，不会残留上一局的数据。 */
public class GameState {
    public static final int DAY_MINUTES = 1440;

    public final Attributes attributes;
    public final Stats stats = new Stats();
    public final Map<String, Task> tasks = new LinkedHashMap<String, Task>();
    public final Map<String, String> results = new LinkedHashMap<String, String>();
    public final ArrayDeque<String> log = new ArrayDeque<String>();
    public final Random random;
    public int time;
    public String location = "dorm";

    public GameState(Attributes attributes, Random random) {
        this.attributes = attributes;
        this.random = random;
    }

    public int day() {
        return time / DAY_MINUTES + 1;
    }

    public void log(String line) {
        log.addFirst(line);
        if (log.size() > 30) log.removeLast();
    }
}
