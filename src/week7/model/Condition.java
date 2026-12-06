package week7.model;

/** 条件：引擎里所有“满不满足”的判断都用它，避免给每种事件写 if。 */
public class Condition {
    public static final int NUM = 0, BOOL = 1, TEXT = 2;
    public static final int EQ = 0, NE = 1, GT = 2, GTE = 3, LT = 4, LTE = 5;

    public final int type, op;
    public final String field;
    public final int number;
    public final boolean bool;
    public final String text;

    private Condition(int type, String field, int op, int number, boolean bool, String text) {
        this.type = type;
        this.field = field;
        this.op = op;
        this.number = number;
        this.bool = bool;
        this.text = text;
    }

    public static Condition num(String field, int op, int value) {
        return new Condition(NUM, field, op, value, false, null);
    }

    public static Condition bool(String field, int op, boolean value) {
        return new Condition(BOOL, field, op, 0, value, null);
    }

    public static Condition text(String field, int op, String value) {
        return new Condition(TEXT, field, op, 0, false, value);
    }
}
