package week7.model;

import java.util.LinkedHashMap;
import java.util.Map;

/** 选项的一种结果：花多少分钟、数值怎么变、推进哪个任务。被打断时所有效果按比例结算。 */
public class Outcome {
    public final int chance;  // 抽中权重（表现类选项不用）
    public final String text;
    public final int minutes;
    public final Map<String, Integer> stats = new LinkedHashMap<String, Integer>();
    public String taskId;
    public int progress;
    public int quality;
    public String submitTask;

    public Outcome(int chance, String text, int minutes) {
        this.chance = chance;
        this.text = text;
        this.minutes = minutes;
    }

    public Outcome stat(String key, int delta) {
        stats.put(key, delta);
        return this;
    }

    public Outcome task(String id, int progressDelta, int qualityDelta) {
        taskId = id;
        progress = progressDelta;
        quality = qualityDelta;
        return this;
    }

    public Outcome submit(String id) {
        submitTask = id;
        return this;
    }
}
