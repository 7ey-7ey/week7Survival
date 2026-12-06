package week7.model;

/** 一项需要反复投入时间的任务，有进度和质量两个百分比。到截止时会被提交（冻结）。 */
public class Task {
    public final String id;
    public final String name;
    public final String eventId;    // 点击任务时打开的事件
    public final String locationId; // 在哪个地点做
    public final String ability;    // 吃哪项属性加成（stem / humanities）

    private int progress;
    private int quality;
    private boolean submitted;

    public Task(String id, String name, String eventId, String locationId, String ability) {
        this.id = id;
        this.name = name;
        this.eventId = eventId;
        this.locationId = locationId;
        this.ability = ability;
    }

    public void add(int progressDelta, int qualityDelta) {
        if (submitted) return;
        progress = Stats.clamp(progress + progressDelta);
        quality = Stats.clamp(quality + qualityDelta);
    }

    public boolean canWork() {
        return !submitted && (progress < 100 || quality < 100);
    }

    /** 综合完成度：进度和质量的平均值。 */
    public int score() {
        return (progress + quality) / 2;
    }

    public void submit() { submitted = true; }
    public boolean isSubmitted() { return submitted; }
    public int getProgress() { return progress; }
    public int getQuality() { return quality; }
}
