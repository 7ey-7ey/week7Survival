package week7.model;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Outcome —— “一个选项的一种结果”。
 *
 * 整个游戏的事件系统就是三层结构（规则文档 02 §4）：
 *
 *   Event （发生了什么事，玩家看到描述）
 *     └─ Option  （玩家可以选什么，例如“尽快完成”/“仔细打磨”）
 *          └─ Outcome（选完之后，运气导致的哪一种结果）
 *
 * 为什么要单独拆出 Outcome：
 * 玩家做了同一个选择，结果也可能不同（代码写得顺 / 卡在 bug 上）。
 * 每种结果都有自己独立的概率、时长、数值变化，程序按概率抽一个来执行。
 * 这样内容作者只要往数据里加 Outcome，引擎代码一行都不用改。
 *
 * 【effectMode：效果怎么换算成时间】
 *  ON_COMPLETE：普通事件，整段做完才结算（默认）。
 *  PRORATE    ：按实际完成的比例结算（学习、工作类用它，被打断就拿部分收益）。
 *  PER_HOUR   ：数值是“每小时”的量，按实际经过的小时数结算（睡觉类用它）。
 *
 * 【modifiers：属性怎么影响这次收益】
 *  内容里只写名字，真正的系数由 Modifier 类按 Attributes 的表去查，避免每个事件自造公式。
 */
public class Outcome {

    public static final int ON_COMPLETE = 0;
    public static final int PRORATE = 1;
    public static final int PER_HOUR = 2;

    private String id;            // 结果 ID（FIXED 随意，动态评价必须是 GOOD/NORMAL/POOR）
    private int probability;      // 概率，百分数 0~100（同一选项加起来必须 100）
    private String resultText;    // 玩家看到的结果文字
    private int durationMinutes;  // 这次结果消耗多少分钟
    private int effectMode;

    // 六项数值的变化。键是字段名（"stress"、"energy"……），值是增量。
    private HashMap<String, Integer> statChanges = new HashMap<String, Integer>();

    // 任务变化：键是任务 ID，值是百分点增量。
    private HashMap<String, Integer> taskProgressChanges = new HashMap<String, Integer>();
    private HashMap<String, Integer> taskQualityChanges = new HashMap<String, Integer>();

    // 这次收益吃哪些属性/状态修正（见 Modifier）
    private ArrayList<String> modifiers = new ArrayList<String>();

    // 离散效果：创建任务 / 冻结任务 / 关闭任务 / 设置标记
    private ArrayList<TaskInit> addTasks = new ArrayList<TaskInit>();
    private ArrayList<String> freezeTasks = new ArrayList<String>();
    private ArrayList<String> closeTasks = new ArrayList<String>();
    private HashMap<String, String> setFlags = new HashMap<String, String>();

    public Outcome(String id, int probability, String resultText, int durationMinutes) {
        this.id = id;
        this.probability = probability;
        this.resultText = resultText;
        this.durationMinutes = durationMinutes;
        this.effectMode = ON_COMPLETE;
    }

    // ---------- 下面这些方法只是让“写内容”的代码短一点，都是返回 this 方便链式书写 ----------

    /** 设置某一项数值变化，例如 change("stress", 5)。 */
    public Outcome change(String statField, int delta) {
        statChanges.put(statField, delta);
        return this;
    }

    /** 设置某个任务的进度变化。 */
    public Outcome progress(String taskId, int delta) {
        taskProgressChanges.put(taskId, delta);
        return this;
    }

    /** 设置某个任务的质量变化。 */
    public Outcome quality(String taskId, int delta) {
        taskQualityChanges.put(taskId, delta);
        return this;
    }

    public Outcome mode(int effectMode) {
        this.effectMode = effectMode;
        return this;
    }

    public Outcome modifier(String modifierName) {
        modifiers.add(modifierName);
        return this;
    }

    public Outcome addTask(String taskId, int progress, int quality) {
        addTasks.add(new TaskInit(taskId, progress, quality));
        return this;
    }

    public Outcome freeze(String taskId) {
        freezeTasks.add(taskId);
        return this;
    }

    public Outcome close(String taskId) {
        closeTasks.add(taskId);
        return this;
    }

    public Outcome flag(String key, String value) {
        setFlags.put(key, value);
        return this;
    }

    // ---------- getter ----------
    public String getId() { return id; }
    public int getProbability() { return probability; }
    public String getResultText() { return resultText; }
    public int getDurationMinutes() { return durationMinutes; }
    public int getEffectMode() { return effectMode; }
    public HashMap<String, Integer> getStatChanges() { return statChanges; }
    public HashMap<String, Integer> getTaskProgressChanges() { return taskProgressChanges; }
    public HashMap<String, Integer> getTaskQualityChanges() { return taskQualityChanges; }
    public ArrayList<String> getModifiers() { return modifiers; }
    public ArrayList<TaskInit> getAddTasks() { return addTasks; }
    public ArrayList<String> getFreezeTasks() { return freezeTasks; }
    public ArrayList<String> getCloseTasks() { return closeTasks; }
    public HashMap<String, String> getSetFlags() { return setFlags; }
}
