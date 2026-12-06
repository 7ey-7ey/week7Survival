package week7.model;

import java.util.ArrayList;
import java.util.List;

/**
 * 事件里的一个按钮。普通选项按 Outcome.chance 抽结果；
 * 设置了 performanceTask 的选项按任务完成度决定好/中/差（outcomes 依次为 GOOD、NORMAL、POOR）。
 */
public class Option {
    public final String text;
    public final List<Outcome> outcomes = new ArrayList<Outcome>();
    public int minMoney;
    public String performanceTask;

    public Option(String text) {
        this.text = text;
    }

    public Option add(Outcome outcome) {
        outcomes.add(outcome);
        return this;
    }

    public Option needMoney(int amount) {
        minMoney = amount;
        return this;
    }

    public Option performance(String taskId) {
        performanceTask = taskId;
        return this;
    }
}
