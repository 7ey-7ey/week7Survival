package week7.model;

import java.util.ArrayList;

/** 事件里的一个选项；结果按概率抽，或按任务表现抽。 */
public class Option {
    public final String id;
    public final String text;
    public final ArrayList<Condition> conds = new ArrayList<Condition>();
    public final ArrayList<Outcome> outcomes = new ArrayList<Outcome>();
    public String perfTask = null;

    public Option(String id, String text) {
        this.id = id;
        this.text = text;
    }

    public Option req(Condition c) { conds.add(c); return this; }
    public Option perf(String taskId) { perfTask = taskId; return this; }
    public Option out(Outcome o) { outcomes.add(o); return this; }
}
