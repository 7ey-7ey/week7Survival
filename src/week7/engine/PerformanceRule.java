package week7.engine;

import week7.model.GameState;
import week7.model.Outcome;
import week7.model.Task;

import java.util.ArrayList;
import java.util.Random;

/**
 * PerformanceRule —— “准备得怎么样，就考得怎么样”的概率规则。
 *
 * 用在课堂抽查、Simulation 展示、Final Presentation、TA 讲 Recitation 这些地方。
 * 这些事件没有固定概率，因为同一个选项，复习充分和没复习的结果完全不同。
 *
 * 做法分两步（这就是规则文档 02 §6.3 的“统一表现概率表”）：
 *  1) 读任务的进度和质量（如果任务已冻结，读提交那一刻的快照）；
 *  2) 查表得到 GOOD / NORMAL / POOR 三档的概率，再抽属于哪一档。
 *
 * 好处是所有“考核类”事件共用同一张表，
 * 不会出现“Simulation 很宽松、Presentation 很严格”这种自相矛盾的设定。
 */
public class PerformanceRule implements ProbabilityRule {

    private String taskId;

    public PerformanceRule(String taskId) {
        this.taskId = taskId;
    }

    public String getTaskId() {
        return taskId;
    }

    public Outcome pick(ArrayList<Outcome> outcomes, GameState state, Random random) {
        Task task = state.getTask(taskId);
        int progress = 0;
        int quality = 0;
        if (task != null) {
            // 已提交的任务读快照：不能靠展示前临时刷进度把分数抬上去
            progress = task.effectiveProgress();
            quality = task.effectiveQuality();
        }
        int[] probabilities = table(progress, quality);
        ArrayList<Integer> weights = new ArrayList<Integer>();
        for (int i = 0; i < probabilities.length; i++) {
            weights.add(Integer.valueOf(probabilities[i]));
        }
        int index = Pickers.pickWeighted(weights, random);
        String wanted = "NORMAL";
        if (index == 0) {
            wanted = "GOOD";
        } else if (index == 2) {
            wanted = "POOR";
        }
        for (int i = 0; i < outcomes.size(); i++) {
            if (outcomes.get(i).getId().equals(wanted)) {
                return outcomes.get(i);
            }
        }
        return outcomes.get(0);
    }

    /**
     * 统一表现概率表。返回 {GOOD, NORMAL, POOR}。
     *
     * 四个分段的含义：
     *  进度没满        → 大概率表现差（内容都没做完）
     *  进度满 + 质量高  → 大概率表现好
     *  进度满 + 质量中  → 一半一半
     *  进度满 + 质量低  → 大概率表现差（做完了但很粗糙）
     */
    public static int[] table(int progress, int quality) {
        if (progress < 100) {
            return new int[]{15, 35, 50};
        }
        if (quality >= 80) {
            return new int[]{85, 12, 3};
        }
        if (quality >= 50) {
            return new int[]{50, 35, 15};
        }
        return new int[]{20, 35, 45};
    }
}
