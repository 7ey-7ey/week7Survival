package week7.model;

import java.util.ArrayList;

/** 一个事件：点任务、点常驻行动、固定日程、随机事件，四类共用这一个结构。 */
public class Event {
    public static final int TASK = 0, ACTION = 1, SCHEDULED = 2, RANDOM = 3;
    public static final String MOD_NONE = "NONE", MOD_CLUB = "CLUB", MOD_RESILIENCE = "RESILIENCE", MOD_LOW_ENERGY = "LOW_ENERGY";

    public final String id;
    public final String name;
    public final String desc;
    public final int trigger;
    public final ArrayList<Condition> conds = new ArrayList<Condition>();
    public final ArrayList<Option> options = new ArrayList<Option>();

    public int weight = 0;
    public String weightMod = MOD_NONE;
    public boolean repeatable = true;
    public int cooldown = 0;

    public Event(String id, String name, String desc, int trigger) {
        this.id = id;
        this.name = name;
        this.desc = desc;
        this.trigger = trigger;
    }

    public Event req(Condition c) { conds.add(c); return this; }
    public Event opt(Option o) { options.add(o); return this; }
    public Event w(int weight, String mod) { this.weight = weight; this.weightMod = mod; return this; }
    public Event once() { repeatable = false; return this; }
    public Event cd(int minutes) { cooldown = minutes; return this; }
}
