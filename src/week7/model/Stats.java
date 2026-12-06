package week7.model;

/** 六项动态数值：学业 / 压力 / 精力 / 生活 / 健康 / 金钱。 */
public class Stats {
    public int academic = 60;
    public int stress = 30;
    public int energy = 80;
    public int life = 50;
    public int health = 80;
    public int money = 100;

    public int get(String f) {
        if (f.equals("academic")) return academic;
        if (f.equals("stress")) return stress;
        if (f.equals("energy")) return energy;
        if (f.equals("life")) return life;
        if (f.equals("health")) return health;
        if (f.equals("money")) return money;
        return 0;
    }

    public void set(String f, int v) {
        if (f.equals("money")) {
            money = Math.max(0, v);
            return;
        }
        v = Math.max(0, Math.min(100, v));
        if (f.equals("academic")) academic = v;
        else if (f.equals("stress")) stress = v;
        else if (f.equals("energy")) energy = v;
        else if (f.equals("life")) life = v;
        else if (f.equals("health")) health = v;
    }

    public void add(String f, int d) {
        set(f, get(f) + d);
    }
}
