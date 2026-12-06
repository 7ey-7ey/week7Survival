package week7.model;

/**
 * Condition —— 一条“条件判断”，例如 “stat.stress >= 80” 或 “role.ta == true”。
 *
 * 为什么要有它：内容库里大量事件都要求“在什么情况下才出现”，
 * 如果每种情况都写一段 Java 代码，内容就变成程序，改一次要重新编译。
 * 所以把条件抽象成“字段 + 比较符 + 值”三件事的数据，由 ConditionChecker 统一求值。
 *
 * 支持的字段路径（规则文档 02 §4.3）：
 *   stat.stress / stat.energy …  六项数值
 *   attribute.stem …             五项属性
 *   role.ta / role.club …        是否拥有某个身份
 *   day / minuteOfDay / time     时间
 *   flag.某个标记                 布尔或文本状态标记
 *   task.任务ID.exists           任务是否已生成
 *   task.任务ID.canWork          现在能不能做
 *   task.任务ID.progress/.quality/.status  任务的进度、质量、状态
 */
public class Condition {

    // 值类型
    public static final int NUM = 0;   // 数字比较
    public static final int BOOL = 1;  // 真假比较
    public static final int TEXT = 2;  // 文本相等比较

    // 比较运算符
    public static final int EQ = 0;
    public static final int NE = 1;
    public static final int GT = 2;
    public static final int GTE = 3;
    public static final int LT = 4;
    public static final int LTE = 5;

    private String field;
    private int operator;
    private int valueType;
    private int numberValue;
    private boolean boolValue;
    private String textValue;

    private Condition(String field, int operator, int valueType) {
        this.field = field;
        this.operator = operator;
        this.valueType = valueType;
    }

    /** 构造一条数字条件，例如 num("stat.stress", GTE, 80)。 */
    public static Condition num(String field, int operator, int value) {
        Condition c = new Condition(field, operator, NUM);
        c.numberValue = value;
        return c;
    }

    /** 构造一条真假条件，例如 bool("role.ta", EQ, true)。 */
    public static Condition bool(String field, int operator, boolean value) {
        Condition c = new Condition(field, operator, BOOL);
        c.boolValue = value;
        return c;
    }

    /** 构造一条文本条件，例如 text("flag.gchDay1Result", EQ, "POOR")。 */
    public static Condition text(String field, int operator, String value) {
        Condition c = new Condition(field, operator, TEXT);
        c.textValue = value;
        return c;
    }

    public String getField() { return field; }
    public int getOperator() { return operator; }
    public int getValueType() { return valueType; }
    public int getNumberValue() { return numberValue; }
    public boolean getBoolValue() { return boolValue; }
    public String getTextValue() { return textValue; }

    /** 把运算符翻译成文字，调试和界面提示时用得上。 */
    public String operatorText() {
        if (operator == EQ) return "==";
        if (operator == NE) return "!=";
        if (operator == GT) return ">";
        if (operator == GTE) return ">=";
        if (operator == LT) return "<";
        return "<=";
    }
}
