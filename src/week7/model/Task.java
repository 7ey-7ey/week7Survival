package week7.model;

/** 一个待办任务：进度 + 质量 + 状态 + 截止时间。 */
public class Task {
    public static final int ACTIVE = 0, READY = 1, LOCKED = 2, CLOSED = 3;

    public final String id;
    public final String name;
    public final String category;
    public final String workEvent;
    public final int deadline;
    public int progress;
    public int quality;
    public int status = ACTIVE;
    public int snapProgress;
    public int snapQuality;

    public Task(String id, String name, String category, String workEvent, int deadline) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.workEvent = workEvent;
        this.deadline = deadline;
    }

    public void refresh() {
        if (status == ACTIVE && progress >= 100 && quality >= 100) status = READY;
    }

    public void addProgress(int d) {
        if (status != ACTIVE) return;
        progress = Math.max(0, Math.min(100, progress + d));
        refresh();
    }

    public void addQuality(int d) {
        if (status != ACTIVE) return;
        quality = Math.max(0, Math.min(100, quality + d));
        refresh();
    }

    public void setProgress(int v) {
        progress = Math.max(0, Math.min(100, v));
        refresh();
    }

    public void setQuality(int v) {
        quality = Math.max(0, Math.min(100, v));
        refresh();
    }

    public void freeze() {
        if (status == CLOSED) return;
        snapProgress = progress;
        snapQuality = quality;
        status = LOCKED;
    }

    public void close() {
        status = CLOSED;
    }

    public boolean canWork() {
        return status == ACTIVE;
    }

    public int effectiveProgress() {
        return status == LOCKED || status == CLOSED ? snapProgress : progress;
    }

    public int effectiveQuality() {
        return status == LOCKED || status == CLOSED ? snapQuality : quality;
    }

    public Task copy() {
        Task t = new Task(id, name, category, workEvent, deadline);
        t.progress = progress;
        t.quality = quality;
        return t;
    }

    public String statusText() {
        if (status == ACTIVE) return "进行中";
        if (status == READY) return "准备充分";
        if (status == LOCKED) return "已提交";
        return "已结束";
    }
}
