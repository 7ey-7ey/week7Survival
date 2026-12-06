package week7.model;

/**
 * TaskInit —— “创建任务”时附带的一小包初始化数据。
 *
 * 为什么需要它：Design 文档里任务不是凭空出现的，而是由背景、事件结果“生成”的，
 * 而且生成时可以直接带上初始进度/质量（例如 Simulation Day 1 表现好，
 * Day 2 的任务一开始就有 20% 进度、15% 质量）。
 * 所以事件数据里要能写：{taskId, progress, quality} 三件事，这就是这个小类。
 */
public class TaskInit {

    public String taskId; // 要创建的任务 ID（必须能在 TaskLibrary 里找到定义）
    public int progress;  // 初始进度 0~100
    public int quality;   // 初始质量 0~100

    public TaskInit(String taskId, int progress, int quality) {
        this.taskId = taskId;
        this.progress = progress;
        this.quality = quality;
    }
}
