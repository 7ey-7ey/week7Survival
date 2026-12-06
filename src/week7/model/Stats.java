package week7.model;

/**
 * Stats —— 人物的“六项动态数值”。
 *
 * 【这个类在游戏里是干什么的】
 * 玩家在游戏过程中会被改变的就是这六个数：学业、压力、精力、生活、健康、金钱。
 * 每一次事件结算、每一次行动结果，最终都是改这六个数里的一个或几个。
 *
 * 【为什么单独写一个类】
 * 1) 数值必须统一“夹紧”（clamp）在合法范围里：前五项是 0~100，金钱不能为负。
 *    如果每个事件自己写一遍夹紧代码，很容易漏掉，所以集中放在 add() 里。
 * 2) 事件数据里写的是字段名字符串（例如 "stress"），由 add(field, delta) 统一分发，
 *    这样内容库（EventLibrary）里存的是纯数据，不需要为每个事件写 Java 代码。
 *
 * 【对应课程知识点】
 * Lecture 3 类与对象、封装：字段私有化思路 + 统一提供 get/add 方法。
 */
public class Stats {

    // 六项数值。范围：前五项 0~100；money 为非负整数（单位：元）。
    private int academic;   // 学业
    private int stress;     // 压力
    private int energy;     // 精力
    private int life;       // 生活
    private int health;     // 健康
    private int money;      // 金钱

    /**
     * 构造方法：写入规则文档 02 §1.2 的“初始基准值”（背景修正之前）。
     * 注意 money 的完整公式是 100 + 50 * wealth，wealth（家庭经济条件）在
     * GameEngine 里拿到玩家属性后再补上，所以这里先放一个占位值。
     */
    public Stats() {
        academic = 60;
        stress = 30;
        energy = 80;
        life = 50;
        health = 80;
        money = 100;
    }

    /** 按字段名读取数值，供条件判断（Condition）和界面显示使用。 */
    public int get(String field) {
        if (field.equals("academic")) {
            return academic;
        } else if (field.equals("stress")) {
            return stress;
        } else if (field.equals("energy")) {
            return energy;
        } else if (field.equals("life")) {
            return life;
        } else if (field.equals("health")) {
            return health;
        } else if (field.equals("money")) {
            return money;
        }
        return 0; // 未知字段返回 0；内容校验会在开发阶段把这种错误查出来
    }

    /** 直接设置某个数值（初始化时用），同样会夹紧到合法范围。 */
    public void set(String field, int value) {
        if (field.equals("academic")) {
            academic = clamp100(value);
        } else if (field.equals("stress")) {
            stress = clamp100(value);
        } else if (field.equals("energy")) {
            energy = clamp100(value);
        } else if (field.equals("life")) {
            life = clamp100(value);
        } else if (field.equals("health")) {
            health = clamp100(value);
        } else if (field.equals("money")) {
            money = Math.max(0, value);
        }
    }

    /**
     * 给某个数值加上 delta（可以是负数）。
     * 这里做了两件规则文档要求的事：
     *  - 前五项 clamp 到 0~100（例如精力 +30 但原本已经 90，就变成 100）；
     *  - 金钱不允许透支：减钱减到 0 就停，不会出现负数余额。
     *    （“钱不够就不能选这个选项”是选项条件负责的，不是这里兜底。）
     */
    public void add(String field, int delta) {
        set(field, get(field) + delta);
    }

    /** 把 a 限制在 0~100。 */
    public static int clamp100(int a) {
        if (a < 0) {
            return 0;
        }
        if (a > 100) {
            return 100;
        }
        return a;
    }

    // ---------- 下面是普通 getter / setter ----------
    public int getAcademic() { return academic; }
    public int getStress() { return stress; }
    public int getEnergy() { return energy; }
    public int getLife() { return life; }
    public int getHealth() { return health; }
    public int getMoney() { return money; }
    public void setMoney(int money) { this.money = Math.max(0, money); }
}
