package week7.model;

/**
 * Attributes —— 人物初始化时的“五项属性”。
 *
 * 这五项和 Stats 的六项不一样：
 *  - Stats 是“会随时间变化的当前状态”（精力、压力……）；
 *  - Attributes 是“这个人的固有特点”，一局游戏里基本不变，用来当系数。
 *
 * 五项：家庭经济条件 wealth、社团活跃度 clubActivity、文科能力 humanities、
 *       理科能力 stem、心理韧性 resilience。每项 1~5 点，总预算 17 点（可以不花完）。
 *
 * 【属性是怎么起作用的】
 * 不在每个事件里写公式，而是查表得到系数（规则文档 02 §5.1）：
 *  - 文/理科能力 → 乘到任务的“正向进度、质量收益”上；
 *  - 心理韧性   → 乘到“正向压力增加”上（减压不乘）；
 *  - 社团活跃度 → 乘到随机事件的抽取权重上。
 * 这样内容库里只写“用哪一个修正”，不用写数学公式。
 */
public class Attributes {

    public static final int MIN_POINT = 1;   // 每项最少 1 点
    public static final int MAX_POINT = 5;   // 每项最多 5 点
    public static final int TOTAL_BUDGET = 17; // 总预算：五项加起来不超过 17

    private int wealth;
    private int clubActivity;
    private int humanities;
    private int stem;
    private int resilience;

    /** 默认每项 3 点（合起来 15 点，在 17 点预算之内）。 */
    public Attributes() {
        wealth = 3;
        clubActivity = 3;
        humanities = 3;
        stem = 3;
        resilience = 3;
    }

    /** 用字段名读写，方便界面用统一的方式处理五个“+ / -”按钮。 */
    public int get(String field) {
        if (field.equals("wealth")) return wealth;
        if (field.equals("clubActivity")) return clubActivity;
        if (field.equals("humanities")) return humanities;
        if (field.equals("stem")) return stem;
        if (field.equals("resilience")) return resilience;
        return 0;
    }

    public void set(String field, int value) {
        int v = value;
        if (v < MIN_POINT) v = MIN_POINT;
        if (v > MAX_POINT) v = MAX_POINT;
        if (field.equals("wealth")) wealth = v;
        else if (field.equals("clubActivity")) clubActivity = v;
        else if (field.equals("humanities")) humanities = v;
        else if (field.equals("stem")) stem = v;
        else if (field.equals("resilience")) resilience = v;
    }

    /** 五项之和，用于校验“总预算 17 点”这条规则。 */
    public int total() {
        return wealth + clubActivity + humanities + stem + resilience;
    }

    /** 是否在合法范围内：每项 1~5，且总和不超过 17。 */
    public boolean isValid() {
        return wealth >= MIN_POINT && wealth <= MAX_POINT
                && clubActivity >= MIN_POINT && clubActivity <= MAX_POINT
                && humanities >= MIN_POINT && humanities <= MAX_POINT
                && stem >= MIN_POINT && stem <= MAX_POINT
                && resilience >= MIN_POINT && resilience <= MAX_POINT
                && total() <= TOTAL_BUDGET;
    }

    /**
     * 文/理科能力的系数表：1 级 0.8、2 级 0.9、3 级 1.0、4 级 1.1、5 级 1.2。
     * 3 级是“标准水平”，系数正好是 1.0，所以默认人物不会因为属性被额外加成或削弱。
     */
    public static double abilityFactor(int level) {
        if (level <= 1) return 0.8;
        if (level == 2) return 0.9;
        if (level == 3) return 1.0;
        if (level == 4) return 1.1;
        return 1.2;
    }

    /**
     * 心理韧性的“压力增加系数”：1 级 1.2（更容易涨压力）、3 级 1.0、5 级 0.8。
     */
    public static double stressFactor(int level) {
        if (level <= 1) return 1.2;
        if (level == 2) return 1.1;
        if (level == 3) return 1.0;
        if (level == 4) return 0.9;
        return 0.8;
    }

    /**
     * 社团活跃度的“随机事件权重系数”：1 级 0.5（很少遇到社团事件）、3 级 1.0、5 级 1.5。
     */
    public static double clubFactor(int level) {
        if (level <= 1) return 0.5;
        if (level == 2) return 0.75;
        if (level == 3) return 1.0;
        if (level == 4) return 1.25;
        return 1.5;
    }

    /**
     * 精力效率：精力越差，学习收益越低。
     * energy >= 60 → 1.0；40~59 → 0.8；20~39 → 0.6；0~19 → 0.4。
     */
    public static double energyEfficiency(int energy) {
        if (energy >= 60) return 1.0;
        if (energy >= 40) return 0.8;
        if (energy >= 20) return 0.6;
        return 0.4;
    }

    /**
     * “低韧性”事件权重：崩溃类事件，韧性越低越容易抽到。
     * 公式 1.6 - 0.2 * resilience：1 级 1.4、3 级 1.0、5 级 0.6。
     */
    public static double lowResilienceFactor(int level) {
        return 1.6 - 0.2 * level;
    }

    // ---------- 单项 getter ----------
    public int getWealth() { return wealth; }
    public int getClubActivity() { return clubActivity; }
    public int getHumanities() { return humanities; }
    public int getStem() { return stem; }
    public int getResilience() { return resilience; }
}
