package week7.engine;

import week7.model.Condition;
import week7.model.GameState;
import week7.model.Task;

import java.util.ArrayList;

/**
 * ConditionChecker —— 把 Condition 数据翻译成一次真正的判断。
 *
 * 这个类只有一件事：给定“一条条件”和“当前游戏状态”，回答 true / false。
 * 所有字段路径的解析都集中在这里，内容库那边只写字符串，不写 Java。
 *
 * 【求值规则】（规则文档 02 §4.3）
 *  - 多条条件之间是 AND（全部满足才算满足）；
 *  - 引用的任务不存在时，exists / canWork 返回 false，其他任务字段判定为失败；
 *  - 没设置过的 flag 按默认 "false" 处理，不猜测含义。
 */
public class ConditionChecker {

    /** 一组条件是否全部满足（AND）。空列表表示“无条件”，直接通过。 */
    public static boolean matchesAll(ArrayList<Condition> conditions, GameState state) {
        if (conditions == null) {
            return true;
        }
        for (int i = 0; i < conditions.size(); i++) {
            if (!matches(conditions.get(i), state)) {
                return false;
            }
        }
        return true;
    }

    /** 单条条件判断。 */
    public static boolean matches(Condition c, GameState state) {
        if (c.getValueType() == Condition.NUM) {
            Integer value = numberValue(c.getField(), state);
            if (value == null) {
                return false; // 字段解析不出来 → 条件不成立，而不是抛异常
            }
            return compareNumber(value.intValue(), c.getOperator(), c.getNumberValue());
        }
        if (c.getValueType() == Condition.BOOL) {
            Boolean value = boolValue(c.getField(), state);
            if (value == null) {
                return false;
            }
            if (c.getOperator() == Condition.NE) {
                return value.booleanValue() != c.getBoolValue();
            }
            return value.booleanValue() == c.getBoolValue();
        }
        // TEXT
        String value = textValue(c.getField(), state);
        if (value == null) {
            return false;
        }
        if (c.getOperator() == Condition.NE) {
            return !value.equals(c.getTextValue());
        }
        return value.equals(c.getTextValue());
    }

    /** 数字比较。 */
    private static boolean compareNumber(int left, int operator, int right) {
        if (operator == Condition.EQ) return left == right;
        if (operator == Condition.NE) return left != right;
        if (operator == Condition.GT) return left > right;
        if (operator == Condition.GTE) return left >= right;
        if (operator == Condition.LT) return left < right;
        return left <= right;
    }

    /**
     * 把数字类字段名解析成具体的数：
     *  stat.xxx / attribute.xxx / day / minuteOfDay / time / task.ID.progress|quality|status
     */
    private static Integer numberValue(String field, GameState state) {
        if (field.startsWith("stat.")) {
            return Integer.valueOf(state.stats.get(field.substring(5)));
        }
        if (field.startsWith("attribute.")) {
            return Integer.valueOf(state.attributes.get(field.substring(10)));
        }
        if (field.equals("day")) {
            return Integer.valueOf(state.day());
        }
        if (field.equals("minuteOfDay")) {
            return Integer.valueOf(state.minuteOfDay());
        }
        if (field.equals("time")) {
            return Integer.valueOf(state.time);
        }
        if (field.startsWith("task.")) {
            int lastDot = field.lastIndexOf('.');
            if (lastDot < 0) {
                return null;
            }
            String property = field.substring(lastDot + 1);
            String taskId = field.substring(5, lastDot); // "task." 是 5 个字符
            Task task = state.getTask(taskId);
            if (task == null) {
                return null;
            }
            if (property.equals("progress")) return Integer.valueOf(task.getProgress());
            if (property.equals("quality")) return Integer.valueOf(task.getQuality());
            if (property.equals("status")) return Integer.valueOf(task.getStatus());
            return null;
        }
        return null;
    }

    /**
     * 把真假类字段名解析成 true / false：
     *  role.ta / task.ID.exists / task.ID.canWork / flag.xxx
     */
    private static Boolean boolValue(String field, GameState state) {
        if (field.startsWith("role.")) {
            return Boolean.valueOf(state.hasRole(field.substring(5)));
        }
        if (field.startsWith("flag.")) {
            return Boolean.valueOf("true".equals(state.flag(field.substring(5))));
        }
        if (field.startsWith("task.")) {
            int lastDot = field.lastIndexOf('.');
            if (lastDot < 0) {
                return null;
            }
            String property = field.substring(lastDot + 1);
            String taskId = field.substring(5, lastDot);
            Task task = state.getTask(taskId);
            if (property.equals("exists")) {
                return Boolean.valueOf(task != null);
            }
            if (task == null) {
                return Boolean.valueOf(false); // canWork：任务不存在 = 不能做
            }
            if (property.equals("canWork")) {
                return Boolean.valueOf(task.canWork());
            }
            return null;
        }
        return null;
    }

    /** 文本类字段：目前只有 flag.xxx（例如 flag.gchDay1Result == "POOR"）。 */
    private static String textValue(String field, GameState state) {
        if (field.startsWith("flag.")) {
            return state.flag(field.substring(5));
        }
        return null;
    }
}
