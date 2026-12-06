package week7.model;

import java.util.ArrayList;

/**
 * Option —— 事件里的一个“按钮”（玩家可以做的选择）。
 *
 * 一个选项下面挂着若干个 Outcome（结果），选项自己只负责两件事：
 *  1) 按钮上写什么字（text）；
 *  2) 用哪种概率规则挑结果（probabilityRule）。
 *
 * probabilityRule 有两种：
 *  FIXED            —— 每个 Outcome 自己写着概率，加起来 100。
 *  TASK_PERFORMANCE —— 概率不写死，而是根据某个任务的“进度 + 质量”现算
 *                      （表现好/一般/差）。用于 Quiz、Presentation、Simulation 展示
 *                      这种“准备得多好就考得多好”的场合。
 *                      这时 Outcome 的 ID 必须是 GOOD / NORMAL / POOR。
 *
 * 注意 Option 只“记下用哪种规则”，真正执行规则的代码在 engine 包：
 * FixedRule 和 PerformanceRule 都实现 ProbabilityRule 接口，
 * 由 GameEngine 根据这里的标记去挑对应的实现。
 * 这样 model 层不依赖 engine 层，依赖方向是单向的（engine → model）。
 */
public class Option {

    public static final int FIXED = 0;
    public static final int TASK_PERFORMANCE = 1;

    private String id;
    private String text;
    private int probabilityRule;
    private String performanceTaskId; // 动态评价时要读哪个任务
    private ArrayList<Outcome> outcomes = new ArrayList<Outcome>();
    private ArrayList<Condition> conditions = new ArrayList<Condition>();

    public Option(String id, String text) {
        this.id = id;
        this.text = text;
        this.probabilityRule = FIXED;
        this.performanceTaskId = null;
    }

    /** 把概率规则设成“按任务表现计算”。 */
    public Option performance(String taskId) {
        this.probabilityRule = TASK_PERFORMANCE;
        this.performanceTaskId = taskId;
        return this;
    }

    /** 加一个结果。 */
    public Option outcome(Outcome outcome) {
        outcomes.add(outcome);
        return this;
    }

    /** 给选项加一个额外条件（例如钱要够才显示）。 */
    public Option require(Condition condition) {
        conditions.add(condition);
        return this;
    }

    public String getId() { return id; }
    public String getText() { return text; }
    public int getProbabilityRule() { return probabilityRule; }
    public String getPerformanceTaskId() { return performanceTaskId; }
    public ArrayList<Outcome> getOutcomes() { return outcomes; }
    public ArrayList<Condition> getConditions() { return conditions; }
}
