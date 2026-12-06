package week7.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Random;
import java.util.Stack;

/**
 * GameState —— 一局游戏里“所有会变的东西”。
 *
 * 【为什么要把状态单独放一个类】
 * 内容库（Task/Event/Schedule/Background）是“不可变的定义”，所有人共用；
 * GameState 是“这一局发生的变化”。把两者分开，才能做到：
 * 重开一局只要 new 一个 GameState，内容库不用重建、也不会被上一局的数值污染。
 *
 * 【里面放了什么】（规则文档 02 §1.1）
 *  time        时间：从 12/4 00:00 起算的整数分钟（Day 6 23:50 = 8630）
 *  attributes  五项固定属性
 *  stats       六项动态数值
 *  roles       身份集合（ta / research / club / competition）
 *  tasks       任务实例，用 HashMap 按 ID 查（O(1)）
 *  taskOrder   任务的显示顺序（ArrayList，保证 Todo 列表顺序稳定）
 *  flags       状态标记（例如 gchDay1Result = "POOR"）
 *  occurredEvents / lastEventTime  一次性事件与冷却记录
 *  history     最近发生的事件（Stack，后进先出，界面上“最近发生”用它）
 *  random      随机数生成器（可以固定种子，方便复现 bug）
 */
public class GameState {

    /** 一天有多少分钟。用常量而不是到处写 1440，避免魔法数字。 */
    public static final int DAY_MINUTES = 1440;

    public int time;                       // 绝对分钟
    public Attributes attributes;
    public Stats stats;

    public HashMap<String, Boolean> roles = new HashMap<String, Boolean>();
    public HashMap<String, Task> tasks = new HashMap<String, Task>();
    public ArrayList<String> taskOrder = new ArrayList<String>();
    public HashMap<String, String> flags = new HashMap<String, String>();
    public HashSet<String> occurredEvents = new HashSet<String>();
    public HashMap<String, Integer> lastEventTime = new HashMap<String, Integer>();

    public Stack<String> history = new Stack<String>();
    public Random random;

    public GameState() {
        attributes = new Attributes();
        stats = new Stats();
        time = 0;
        random = new Random();
    }

    /** 按 ID 取任务，没有就返回 null（调用方必须自己判断）。 */
    public Task getTask(String taskId) {
        return tasks.get(taskId);
    }

    /** 判断是否拥有某个身份。 */
    public boolean hasRole(String roleId) {
        Boolean value = roles.get(roleId);
        if (value == null) {
            return false;
        }
        return value.booleanValue();
    }

    /** 当前是第几天（1 = 12/4 周五）。 */
    public int day() {
        return time / DAY_MINUTES + 1;
    }

    /** 当前是当天第几分钟（0~1439）。 */
    public int minuteOfDay() {
        return time % DAY_MINUTES;
    }

    /** 读一个标记；没设置过就返回 "false"，符合“未设置按默认值”的规则。 */
    public String flag(String key) {
        String value = flags.get(key);
        if (value == null) {
            return "false";
        }
        return value;
    }

    /**
     * 新建任务。规则：同一个 ID 再创建一次是“什么都不做”，
     * 绝不能覆盖掉已经做出来的进度（验收测试 R10）。
     */
    public void addTask(Task task) {
        if (tasks.containsKey(task.getId())) {
            return;
        }
        tasks.put(task.getId(), task);
        taskOrder.add(task.getId());
    }
}
