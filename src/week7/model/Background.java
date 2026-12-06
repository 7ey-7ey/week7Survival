package week7.model;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Background —— “前六周的经历”这一类开局随机背景。
 *
 * 它解决的是“每一局开局处境都不一样”：
 * 同一个类别里随机抽一条（例如 CS201 学习情况：基础扎实 / 一般 / 完全没学），
 * 抽到之后不仅显示一段文字，还会改初始数值、改任务初始进度、给标记，甚至决定几点起床。
 *
 * 类别（CATEGORY）一共五类，每类各抽一条：
 *   CS201      前六周 CS201 学得怎么样
 *   PROJECT    Final Project 做到哪一步
 *   SIM        Simulation 的准备情况
 *   BODY       最近的身体与作息
 *   WAKEUP     周五早上几点醒来（决定游戏从几点开始）
 */
public class Background {

    private String id;
    private String category;
    private String description;
    private int weight;

    private ArrayList<Condition> conditions = new ArrayList<Condition>();

    private HashMap<String, Integer> statChanges = new HashMap<String, Integer>();
    private ArrayList<TaskInit> addTasks = new ArrayList<TaskInit>();
    private HashMap<String, Integer> taskProgressChanges = new HashMap<String, Integer>();
    private HashMap<String, Integer> taskQualityChanges = new HashMap<String, Integer>();
    private HashMap<String, String> setFlags = new HashMap<String, String>();

    private int startMinute; // 只有 WAKEUP 类用：起床时刻（当天第几分钟），-1 表示不使用

    public Background(String id, String category, String description, int weight) {
        this.id = id;
        this.category = category;
        this.description = description;
        this.weight = weight;
        this.startMinute = -1;
    }

    public Background change(String statField, int delta) {
        statChanges.put(statField, delta);
        return this;
    }

    public Background addTask(String taskId, int progress, int quality) {
        addTasks.add(new TaskInit(taskId, progress, quality));
        return this;
    }

    public Background progress(String taskId, int delta) {
        taskProgressChanges.put(taskId, delta);
        return this;
    }

    public Background quality(String taskId, int delta) {
        taskQualityChanges.put(taskId, delta);
        return this;
    }

    public Background flag(String key, String value) {
        setFlags.put(key, value);
        return this;
    }

    public Background wakeAt(int minuteOfDay) {
        this.startMinute = minuteOfDay;
        return this;
    }

    public String getId() { return id; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public int getWeight() { return weight; }
    public ArrayList<Condition> getConditions() { return conditions; }
    public HashMap<String, Integer> getStatChanges() { return statChanges; }
    public ArrayList<TaskInit> getAddTasks() { return addTasks; }
    public HashMap<String, Integer> getTaskProgressChanges() { return taskProgressChanges; }
    public HashMap<String, Integer> getTaskQualityChanges() { return taskQualityChanges; }
    public HashMap<String, String> getSetFlags() { return setFlags; }
    public int getStartMinute() { return startMinute; }
}
