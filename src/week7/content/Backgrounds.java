package week7.content;

import week7.model.Background;

import java.util.ArrayList;

/** 前六周随机背景：五个类别各抽一个。 */
public class Backgrounds {

    public static ArrayList<Background> all() {
        ArrayList<Background> l = new ArrayList<Background>();

        l.add(new Background("B_CS201_GOOD", "CS201",
                "前六周的 CS201 你学得相当扎实，Midterm 拿了满分，看到新课件也不慌。", 30)
                .ch("academic", 8).ch("stress", -5)
                .pg("T_CS201_REVIEW", 20).ql("T_CS201_REVIEW", 20).fl("cs201Background", "GOOD"));
        l.add(new Background("B_CS201_OK", "CS201",
                "前六周的 CS201 你跟得还行，作业都交了，但有些概念还是似懂非懂。", 45)
                .fl("cs201Background", "OK"));
        l.add(new Background("B_CS201_POOR", "CS201",
                "前六周的 CS201 你没有认真复习，看到新发的课件才发现还有不少知识没掌握。", 25)
                .ch("academic", -10).ch("stress", 10).task("T_CS201_REVIEW", 0, 0).fl("cs201Background", "POOR"));

        l.add(new Background("B_PROJ_PART", "PROJECT",
                "你们的 Final Project 已经做出一个能跑的雏形，还差功能和报告。", 30)
                .task("T_CS201_PROJECT", 45, 40));
        l.add(new Background("B_PROJ_STARTED", "PROJECT",
                "Final Project 选题已经定了，代码写了一点，但离能演示还有距离。", 45)
                .task("T_CS201_PROJECT", 20, 15));
        l.add(new Background("B_PROJ_NONE", "PROJECT",
                "Final Project 的选题你们三个讨论过两次，然后就没有然后了。", 25)
                .ch("stress", 8).task("T_CS201_PROJECT", 0, 0));

        l.add(new Background("B_SIM_MATERIAL", "SIM",
                "Simulation 2 的文献你提前读过两篇，材料也整理成了笔记。", 30)
                .task("T_GCH_DAY1", 40, 35));
        l.add(new Background("B_SIM_DIVIDED", "SIM",
                "Simulation 2 组里已经分好工，你负责科学传播那一块。", 40)
                .task("T_GCH_DAY1", 20, 20));
        l.add(new Background("B_SIM_NOSTART", "SIM",
                "Simulation 2 的组员群还停留在“大家有空吗”这句话上。", 30)
                .ch("stress", 5).task("T_GCH_DAY1", 0, 0));

        l.add(new Background("B_BODY_NORMAL", "BODY",
                "最近你作息还算正常，晚上十二点前基本能睡着。", 40)
                .ch("energy", 5).ch("health", 5));
        l.add(new Background("B_BODY_TIRED", "BODY",
                "这几天你睡得有点少，早上起来还是觉得累。", 40)
                .ch("energy", -15).ch("health", -5).ch("stress", 5));
        l.add(new Background("B_BODY_SLEEPLESS", "BODY",
                "你已经连续两个晚上三点以后才睡，靠咖啡撑过了这周的最后几天。", 20)
                .ch("energy", -25).ch("health", -15).ch("stress", 10));

        l.add(new Background("B_WAKE_08", "WAKEUP", "星期五早上八点，闹钟响了。第七周正式开始了。", 40).wake(480));
        l.add(new Background("B_WAKE_10", "WAKEUP", "星期五早上十点，你才在宿舍的床上醒来。", 40).wake(600));
        l.add(new Background("B_WAKE_12", "WAKEUP", "星期五中午十二点，你终于起床了——第七周已经过去半天。", 20)
                .wake(720).ch("energy", 5).ch("stress", 5));
        return l;
    }
}
