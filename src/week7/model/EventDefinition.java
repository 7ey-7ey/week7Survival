package week7.model;

import java.util.ArrayList;

/**
 * EventDefinition —— 一个“事件模板”（内容库里的一条数据）。
 *
 * 这是整个游戏最主要的“内容单位”：上课、睡觉、刷B站、崩溃、提交截止……
 * 全部都是事件，只是 triggerType 不同：
 *
 *  TASK_CLICK    点 Todo 里的任务时进入（例如“继续做 Final Project”）
 *  ACTION_CLICK  点常驻自由行动按钮时进入（睡觉、休息、吃饭、娱乐、社交）
 *  SCHEDULED     时间到了自动进入（固定课程、截止结算、可选活动）
 *  RANDOM        自由决策节点按 20% 概率随机抽到（刷B站、崩溃、免费晚餐……）
 *  CHAIN         某个事件的明确后续（本项目用“课堂结果里直接结算 Quiz”来代替，未单独使用）
 *
 * 【重要设计原则】事件是“数据”，不是“每个事件写一个 Class”。
 * 只有睡觉/截止这种确实需要特殊时间处理的，才由引擎的通用规则解决。
 *
 * 【randomWeight / weightModifier】
 * 只对 RANDOM 事件有意义：
 *  - randomWeight 是基础权重（不是百分数，是相对大小）；
 *  - weightModifier 决定要不要乘一个系数（社团活跃度、低韧性、低精力）。
 */
public class EventDefinition {

    public static final int TASK_CLICK = 0;
    public static final int ACTION_CLICK = 1;
    public static final int SCHEDULED = 2;
    public static final int RANDOM = 3;
    public static final int CHAIN = 4;

    // 权重修正器的名字（内容里写字符串，引擎按名字查系数）
    public static final String MOD_NONE = "NONE";
    public static final String MOD_CLUB_ACTIVITY = "CLUB_ACTIVITY";
    public static final String MOD_LOW_RESILIENCE = "LOW_RESILIENCE";
    public static final String MOD_LOW_ENERGY = "LOW_ENERGY";

    private String id;
    private String name;        // 事件标题
    private String description; // 玩家选择前看到的文字
    private int triggerType;

    private ArrayList<Condition> conditions = new ArrayList<Condition>();
    private int randomWeight;
    private String weightModifier;
    private boolean repeatable;
    private int cooldownMinutes;

    private ArrayList<Option> options = new ArrayList<Option>();

    public EventDefinition(String id, String name, String description, int triggerType) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.triggerType = triggerType;
        this.randomWeight = 0;
        this.weightModifier = MOD_NONE;
        this.repeatable = true;
        this.cooldownMinutes = 0;
    }

    public EventDefinition weight(int randomWeight, String weightModifier) {
        this.randomWeight = randomWeight;
        this.weightModifier = weightModifier;
        return this;
    }

    public EventDefinition once() {
        this.repeatable = false;
        return this;
    }

    public EventDefinition cooldown(int minutes) {
        this.cooldownMinutes = minutes;
        return this;
    }

    public EventDefinition require(Condition condition) {
        conditions.add(condition);
        return this;
    }

    public EventDefinition option(Option option) {
        options.add(option);
        return this;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getTriggerType() { return triggerType; }
    public ArrayList<Condition> getConditions() { return conditions; }
    public int getRandomWeight() { return randomWeight; }
    public String getWeightModifier() { return weightModifier; }
    public boolean isRepeatable() { return repeatable; }
    public int getCooldownMinutes() { return cooldownMinutes; }
    public ArrayList<Option> getOptions() { return options; }
}
