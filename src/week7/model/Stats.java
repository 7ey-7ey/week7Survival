package week7.model;

/** 六项会随时间变化的数值。前五项在 0~100 之间，金钱不能小于 0。 */
public class Stats {
    public static final String[] KEYS = {"academic", "stress", "energy", "life", "health", "money"};
    public static final String[] NAMES = {"学业", "压力", "精力", "生活", "健康", "金钱"};

    private final int[] values = {60, 30, 80, 50, 80, 100};

    public int get(String key) {
        return values[index(key)];
    }

    public void add(String key, int delta) {
        int i = index(key);
        int v = values[i] + delta;
        values[i] = key.equals("money") ? Math.max(0, v) : clamp(v);
    }

    public void set(String key, int value) {
        values[index(key)] = 0;
        add(key, value);
    }

    public static int clamp(int v) {
        return Math.max(0, Math.min(100, v));
    }

    /** 写错数值名直接报错，避免内容里的拼写错误被悄悄忽略。 */
    private static int index(String key) {
        for (int i = 0; i < KEYS.length; i++) {
            if (KEYS[i].equals(key)) return i;
        }
        throw new IllegalArgumentException("未知数值: " + key);
    }
}
