package week7.model;

/**
 * Task —— Todo List 里的一个“长期任务”（例如 CS201 Final Project 准备）。
 *
 * 【任务和事件的区别】
 *  - 任务有“可以累积的进度和质量”，玩家可以分很多次去做（点 Todo 去做 → 触发工作事件）；
 *  - 事件是“一次发生的事情”，做完就结束了。
 *
 * 【任务的两个指标】
 *  progress 进度：事情做完了几分（100 = 内容完成）。
 *  quality  质量：做得好不好（约 80 就算比较可靠）。
 *  两个都 100 才算“彻底完成”；进度 100 但质量 80 时仍然可以继续打磨。
 *
 * 【任务的生命周期】（规则文档 02 §6.1）
 *  ACTIVE → 可操作
 *  READY  → 进度和质量都满了，不需要也不能再继续准备
 *  LOCKED → 到了提交时间，成果被“冻结”保存快照，之后不能再改（但历史还能被评读取）
 *  CLOSED → 相关结算已完成或失效
 *  “还没生成”这个状态不在这里表示 —— 任务不存在于 GameState 里就等于还没生成。
 *
 * 【对应课程知识点】
 * Lecture 3 类与对象、封装；Lecture 6 状态与分支判断。
 */
public class Task {

    // 任务状态：用 int 常量表示（不用 enum 是刻意的，保持和课堂讲授的写法一致）
    public static final int ACTIVE = 0;
    public static final int READY = 1;
    public static final int LOCKED = 2;
    public static final int CLOSED = 3;

    private String id;          // 唯一 ID，例如 T_CS201_PROJECT
    private String name;        // Todo List 上显示的名字
    private String category;    // 类别：CS201 / GCH / TA / CLUB ...
    private String workEventId; // 点击这个任务时触发哪个事件（去做这件事）

    private int progress;       // 0~100
    private int quality;        // 0~100
    private int status;

    // 截止时间：用“从第 1 天 00:00 起算的绝对分钟”保存，-1 表示没有截止
    private int deadlineAbsolute;

    // 冻结时的快照（提交那一刻的进度/质量），供后面的展示/评分读取
    private int snapshotProgress;
    private int snapshotQuality;

    public Task(String id, String name, String category, String workEventId,
                int progress, int quality, int deadlineAbsolute) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.workEventId = workEventId;
        this.progress = Stats.clamp100(progress);
        this.quality = Stats.clamp100(quality);
        this.deadlineAbsolute = deadlineAbsolute;
        this.status = ACTIVE;
        refreshStatus(); // 如果初始就是 100/100，直接变 READY
        this.snapshotProgress = this.progress;
        this.snapshotQuality = this.quality;
    }

    /**
     * 每次进度/质量变化后调用：如果两项都满，就把状态改成 READY。
     * READY 之后玩家不能再投入时间刷数值（规则 R06）。
     */
    public void refreshStatus() {
        if (status != ACTIVE) {
            return; // LOCKED / CLOSED 的任务不会被改回 ACTIVE
        }
        if (progress >= 100 && quality >= 100) {
            status = READY;
        }
    }

    /** 投入工作后的变化：只有 ACTIVE 允许改。 */
    public void addProgress(int delta) {
        if (status != ACTIVE) return;
        progress = Stats.clamp100(progress + delta);
        refreshStatus();
    }

    public void addQuality(int delta) {
        if (status != ACTIVE) return;
        quality = Stats.clamp100(quality + delta);
        refreshStatus();
    }

    /** 直接设置（背景初始化时用）。 */
    public void setProgress(int value) {
        progress = Stats.clamp100(value);
        refreshStatus();
    }

    public void setQuality(int value) {
        quality = Stats.clamp100(value);
        refreshStatus();
    }

    /** 冻结：保存快照，之后不能再改。用于“到了提交截止时间”。 */
    public void freeze() {
        if (status == CLOSED) return;
        snapshotProgress = progress;
        snapshotQuality = quality;
        status = LOCKED;
    }

    /** 关闭：结算完成或失效（例如 Simulation Day 1 结束后，Day 1 任务不再显示）。 */
    public void close() {
        status = CLOSED;
    }

    /**
     * 评价时应该读哪一组数：
     * 已经被冻结的任务读“提交那一刻的快照”，否则读当前值。
     */
    public int effectiveProgress() {
        if (status == LOCKED || status == CLOSED) return snapshotProgress;
        return progress;
    }

    public int effectiveQuality() {
        if (status == LOCKED || status == CLOSED) return snapshotQuality;
        return quality;
    }

    /**
     * 按“模板”复制出一个全新的任务实例。
     *
     * 内容库里存的 Task 对象只当作模板用（永远不改它），
     * 真正开局/事件生成任务时调用 copyTemplate() 得到一份独立副本，
     * 这样上一局做出来的进度不会污染下一局（规则：禁止直接改共享模板）。
     */
    public Task copyTemplate() {
        return new Task(id, name, category, workEventId, progress, quality, deadlineAbsolute);
    }

    /** 玩家现在能不能对它投入时间？只有 ACTIVE 可以。 */
    public boolean canWork() {
        return status == ACTIVE;
    }

    /** 界面上显示状态文字。 */
    public String statusText() {
        if (status == ACTIVE) return "进行中";
        if (status == READY) return "已充分准备";
        if (status == LOCKED) return "已提交（冻结）";
        return "已结束";
    }

    // ---------- getter / setter ----------
    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getWorkEventId() { return workEventId; }
    public int getProgress() { return progress; }
    public int getQuality() { return quality; }
    public int getStatus() { return status; }
    public int getDeadlineAbsolute() { return deadlineAbsolute; }
    public int getSnapshotProgress() { return snapshotProgress; }
    public int getSnapshotQuality() { return snapshotQuality; }
}
