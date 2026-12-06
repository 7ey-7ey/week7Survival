package week7.model;

/** 五项人物属性：1-5 点，总计不超过 17。 */
public class Attributes {
    public static final int MIN = 1, MAX = 5, BUDGET = 17;

    public int wealth = 3;
    public int clubActivity = 3;
    public int humanities = 3;
    public int stem = 3;
    public int resilience = 3;

    public int get(String f) {
        if (f.equals("wealth")) return wealth;
        if (f.equals("clubActivity")) return clubActivity;
        if (f.equals("humanities")) return humanities;
        if (f.equals("stem")) return stem;
        if (f.equals("resilience")) return resilience;
        return 0;
    }

    public void set(String f, int v) {
        v = Math.max(MIN, Math.min(MAX, v));
        if (f.equals("wealth")) wealth = v;
        else if (f.equals("clubActivity")) clubActivity = v;
        else if (f.equals("humanities")) humanities = v;
        else if (f.equals("stem")) stem = v;
        else if (f.equals("resilience")) resilience = v;
    }

    public int total() {
        return wealth + clubActivity + humanities + stem + resilience;
    }

    public boolean valid() {
        return total() <= BUDGET;
    }

    public static double ability(int level) {
        return 0.7 + 0.1 * level;
    }

    public static double stressResist(int level) {
        return 1.3 - 0.1 * level;
    }

    public static double clubFactor(int level) {
        return 0.25 + 0.25 * level;
    }

    public static double energyFactor(int energy) {
        if (energy >= 60) return 1.0;
        if (energy >= 40) return 0.8;
        if (energy >= 20) return 0.6;
        return 0.4;
    }

    public static double lowResilience(int level) {
        return 1.6 - 0.2 * level;
    }
}
