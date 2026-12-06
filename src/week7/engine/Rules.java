package week7.engine;

import week7.model.Attributes;
import week7.model.Condition;
import week7.model.Event;
import week7.model.GameState;
import week7.model.Outcome;
import week7.model.Task;

import java.util.ArrayList;
import java.util.Random;

/** 条件判断、修正系数、概率表——所有“规则”只有这一份。 */
public class Rules {

    public static boolean all(ArrayList<Condition> conds, GameState s) {
        for (Condition c : conds) if (!one(c, s)) return false;
        return true;
    }

    public static boolean one(Condition c, GameState s) {
        if (c.type == Condition.NUM) {
            Integer v = num(c.field, s);
            return v != null && cmp(v, c.op, c.number);
        }
        if (c.type == Condition.BOOL) {
            Boolean v = bool(c.field, s);
            if (v == null) return false;
            return c.op == Condition.NE ? v != c.bool : v == c.bool;
        }
        String v = text(c.field, s);
        if (v == null) return false;
        return c.op == Condition.NE ? !v.equals(c.text) : v.equals(c.text);
    }

    private static boolean cmp(int a, int op, int b) {
        if (op == Condition.EQ) return a == b;
        if (op == Condition.NE) return a != b;
        if (op == Condition.GT) return a > b;
        if (op == Condition.GTE) return a >= b;
        if (op == Condition.LT) return a < b;
        return a <= b;
    }

    private static Integer num(String f, GameState s) {
        if (f.startsWith("stat.")) return s.stats.get(f.substring(5));
        if (f.startsWith("attribute.")) return s.attrs.get(f.substring(10));
        if (f.equals("day")) return s.day();
        if (f.equals("minuteOfDay")) return s.minute();
        if (f.equals("time")) return s.time;
        if (f.startsWith("task.")) {
            int dot = f.lastIndexOf('.');
            Task t = s.task(f.substring(5, dot));
            if (t == null) return null;
            String p = f.substring(dot + 1);
            if (p.equals("progress")) return t.progress;
            if (p.equals("quality")) return t.quality;
            if (p.equals("status")) return t.status;
        }
        return null;
    }

    private static Boolean bool(String f, GameState s) {
        if (f.startsWith("role.")) return s.role(f.substring(5));
        if (f.startsWith("flag.")) return "true".equals(s.flag(f.substring(5)));
        if (f.startsWith("task.")) {
            int dot = f.lastIndexOf('.');
            String id = f.substring(5, dot);
            String p = f.substring(dot + 1);
            Task t = s.task(id);
            if (p.equals("exists")) return t != null;
            if (t == null) return false;
            if (p.equals("canWork")) return t.canWork();
        }
        return null;
    }

    private static String text(String f, GameState s) {
        if (f.startsWith("flag.")) return s.flag(f.substring(5));
        return null;
    }

    public static int pick(ArrayList<Integer> weights, Random r) {
        int total = 0;
        for (int w : weights) total += w;
        if (total <= 0) return 0;
        int roll = r.nextInt(total);
        int acc = 0;
        for (int i = 0; i < weights.size(); i++) {
            acc += weights.get(i);
            if (roll < acc) return i;
        }
        return weights.size() - 1;
    }

    public static double taskFactor(Outcome o, GameState s, int energyAtStart) {
        double f = 1.0;
        if (o.mods.contains("STEM")) f *= Attributes.ability(s.attrs.stem);
        if (o.mods.contains("HUMANITIES")) f *= Attributes.ability(s.attrs.humanities);
        if (o.mods.contains("ENERGY")) f *= Attributes.energyFactor(energyAtStart);
        return f;
    }

    public static double stressFactor(Outcome o, GameState s) {
        if (!o.mods.contains("RESILIENCE")) return 1.0;
        return Attributes.stressResist(s.attrs.resilience);
    }

    public static double weightFactor(String mod, GameState s) {
        if (mod.equals(Event.MOD_CLUB)) return Attributes.clubFactor(s.attrs.clubActivity);
        if (mod.equals(Event.MOD_RESILIENCE)) return Attributes.lowResilience(s.attrs.resilience);
        if (mod.equals(Event.MOD_LOW_ENERGY)) return s.stats.energy < 30 ? 6.0 : 1.0;
        return 1.0;
    }

    /** TASK_PERFORMANCE：返回 GOOD / NORMAL / POOR 的概率（百分数，和为 100）。 */
    public static int[] performance(int progress, int quality) {
        if (progress < 100) return new int[]{15, 35, 50};
        if (quality >= 80) return new int[]{85, 12, 3};
        if (quality >= 50) return new int[]{50, 35, 15};
        return new int[]{20, 35, 45};
    }
}
