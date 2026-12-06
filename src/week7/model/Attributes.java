package week7.model;

/** 开局分配的四项属性：每项 1~5 点，总计不超过 BUDGET。 */
public class Attributes {
    public static final String[] KEYS = {"stem", "humanities", "resilience", "wealth"};
    public static final String[] NAMES = {"理科能力", "文科能力", "心理韧性", "家庭经济"};
    public static final int BUDGET = 14;

    private final int[] values = {3, 3, 3, 3};

    public int get(String key) {
        return values[index(key)];
    }

    public void set(String key, int value) {
        values[index(key)] = Math.max(1, Math.min(5, value));
    }

    public int total() {
        int sum = 0;
        for (int v : values) sum += v;
        return sum;
    }

    public boolean isValid() {
        return total() <= BUDGET;
    }

    /** 能力系数：1 级 0.8，3 级 1.0，5 级 1.2。 */
    public static double abilityFactor(int level) {
        return 0.7 + 0.1 * level;
    }

    /** 压力系数：韧性越高，压力涨得越慢（1 级 1.2，5 级 0.8）。 */
    public static double stressFactor(int level) {
        return 1.3 - 0.1 * level;
    }

    private static int index(String key) {
        for (int i = 0; i < KEYS.length; i++) {
            if (KEYS[i].equals(key)) return i;
        }
        throw new IllegalArgumentException("未知属性: " + key);
    }
}
