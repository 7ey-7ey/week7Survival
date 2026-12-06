package week7.content;

import week7.model.Background;

import java.util.ArrayList;

/**
 * BackgroundLibrary —— 开局随机背景库。
 *
 * 一共五个类别，每类抽一条，所以玩家每一局的开局处境都不一样：
 *   CS201   前六周学得怎么样 → 影响学业、压力，可能一开始就有复习任务
 *   PROJECT Final Project 做到哪一步 → 影响 Project 任务的初始进度/质量
 *   SIM     Simulation 准备到哪一步 → 影响 Day 1 任务的初始进度
 *   BODY    最近的作息与身体 → 影响精力、健康、压力
 *   WAKEUP  周五早上几点醒 → 决定游戏从几点开始（08:00 / 10:00 / 12:00）
 *
 * 数值都是规则文档 02 §1.2 的“初版测试参数”，不是真实的生理或评分模型。
 */
public class BackgroundLibrary {

    public static ArrayList<Background> all() {
        ArrayList<Background> list = new ArrayList<Background>();

        // ================= CS201 学习情况 =================
        list.add(new Background("B_CS201_GOOD", "CS201",
                "前六周的 CS201 你学得相当扎实，Midterm 拿了满分，看到新课件也不慌。", 30)
                .change("academic", 8)
                .change("stress", -5)
                .progress("T_CS201_REVIEW", 20)
                .quality("T_CS201_REVIEW", 20)
                .flag("cs201Background", "GOOD"));

        list.add(new Background("B_CS201_OK", "CS201",
                "前六周的 CS201 你跟得还行，作业都交了，但有些概念还是似懂非懂。", 45)
                .flag("cs201Background", "OK"));

        list.add(new Background("B_CS201_POOR", "CS201",
                "前六周的 CS201 你没有认真复习，看到新发的课件才发现还有不少知识没掌握。", 25)
                .change("academic", -10)
                .change("stress", 10)
                .addTask("T_CS201_REVIEW", 0, 0)
                .flag("cs201Background", "POOR"));

        // ================= Final Project 进度 =================
        list.add(new Background("B_PROJ_PART", "PROJECT",
                "你们的 Final Project 已经做出一个能跑的雏形，还差功能和报告。", 30)
                .addTask("T_CS201_PROJECT", 45, 40));

        list.add(new Background("B_PROJ_STARTED", "PROJECT",
                "Final Project 选题已经定了，代码写了一点，但离能演示还有距离。", 45)
                .addTask("T_CS201_PROJECT", 20, 15));

        list.add(new Background("B_PROJ_NONE", "PROJECT",
                "Final Project 的选题你们三个讨论过两次，然后就没有然后了。", 25)
                .change("stress", 8)
                .addTask("T_CS201_PROJECT", 0, 0));

        // ================= Simulation 准备 =================
        list.add(new Background("B_SIM_MATERIAL", "SIM",
                "Simulation 2 的文献你提前读过两篇，材料也整理成了笔记。", 30)
                .addTask("T_GCH_DAY1", 40, 35));

        list.add(new Background("B_SIM_DIVIDED", "SIM",
                "Simulation 2 组里已经分好工，你负责科学传播那一块。", 40)
                .addTask("T_GCH_DAY1", 20, 20));

        list.add(new Background("B_SIM_NOSTART", "SIM",
                "Simulation 2 的组员群还停留在“大家有空吗”这句话上。", 30)
                .change("stress", 5)
                .addTask("T_GCH_DAY1", 0, 0));

        // ================= 最近的身体与作息 =================
        list.add(new Background("B_BODY_NORMAL", "BODY",
                "最近你作息还算正常，晚上十二点前基本能睡着。", 40)
                .change("energy", 5)
                .change("health", 5));

        list.add(new Background("B_BODY_TIRED", "BODY",
                "这几天你睡得有点少，早上起来还是觉得累。", 40)
                .change("energy", -15)
                .change("health", -5)
                .change("stress", 5));

        list.add(new Background("B_BODY_SLEEPLESS", "BODY",
                "你已经连续两个晚上三点以后才睡，靠咖啡撑过了这周的最后几天。", 20)
                .change("energy", -25)
                .change("health", -15)
                .change("stress", 10));

        // ================= 周五早上几点醒 =================
        list.add(new Background("B_WAKE_08", "WAKEUP",
                "星期五早上八点，闹钟响了。第七周正式开始了。", 40)
                .wakeAt(480));

        list.add(new Background("B_WAKE_10", "WAKEUP",
                "星期五早上十点，你才在宿舍的床上醒来。", 40)
                .wakeAt(600));

        list.add(new Background("B_WAKE_12", "WAKEUP",
                "星期五中午十二点，你终于起床了——第七周已经过去半天。", 20)
                .wakeAt(720)
                .change("energy", 5)
                .change("stress", 5));

        return list;
    }
}
