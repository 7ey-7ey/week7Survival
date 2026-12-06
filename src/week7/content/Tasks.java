package week7.content;

import week7.model.Task;

import java.util.ArrayList;

/** 任务模板：开局只生成一部分，其余由背景、上课、事件动态加入。 */
public class Tasks {

    private static int deadline(int day, int minute) {
        return (day - 1) * 1440 + minute;
    }

    public static ArrayList<Task> all() {
        ArrayList<Task> l = new ArrayList<Task>();
        l.add(new Task("T_CS201_PROJECT", "CS201 Final Project 准备", "CS201", "E_CS201_PROJECT_WORK", deadline(6, 1430)));
        l.add(new Task("T_CS201_REVIEW", "CS201 复习（Map / Hash Table / 期末）", "CS201", "E_CS201_REVIEW_WORK", -1));
        l.add(new Task("T_CS201_PRE", "Final Presentation 准备", "CS201", "E_CS201_PRE_WORK", deadline(7, 975)));
        l.add(new Task("T_GCH_DAY1", "Simulation Day 1：研究展示准备", "GCH", "E_GCH_DAY1_WORK", deadline(4, 540)));
        l.add(new Task("T_GCH_DAY2", "Simulation Day 2：论证展示准备", "GCH", "E_GCH_DAY2_WORK", deadline(6, 540)));
        l.add(new Task("T_GCH_DAY3", "Simulation Day 3：开放论坛准备", "GCH", "E_GCH_DAY3_WORK", deadline(7, 600)));
        l.add(new Task("T_TA_RECITATION", "STATS102 Recitation 备课", "TA", "E_TA_WORK", deadline(7, 1080)));
        l.add(new Task("T_CLUB_WORK", "社团这周的事务", "CLUB", "E_CLUB_WORK", deadline(6, 1200)));
        l.add(new Task("T_RESEARCH", "科研：读文献并整理 meeting 材料", "RESEARCH", "E_RESEARCH_WORK", deadline(6, 1080)));
        l.add(new Task("T_COMPETITION", "商赛准备：案例与幻灯片", "COMPETITION", "E_COMPETITION_WORK", deadline(7, 780)));
        return l;
    }
}
