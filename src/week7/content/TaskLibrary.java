package week7.content;

import week7.model.Task;

import java.util.ArrayList;

/**
 * TaskLibrary —— 任务内容库（Todo List 里可能出现的所有任务）。
 *
 * 【重要：这里存的是“模板”】
 * 这个类返回的 Task 对象只当模板用，永远不要直接把它放进 GameState。
 * 引擎需要某个任务时，会调用 task.copyTemplate() 复制一份独立实例，
 * 这样上一局做出来的进度不会污染下一局。
 *
 * 【截止时间怎么写】
 * 统一写成 "第几天 + 当天第几分钟"，再由 deadline(day, minute) 换算成绝对分钟。
 * 例如 Final Project 是第 6 天（12/9）23:50 → deadline(6, 1430)。
 *
 * 【内容来源】
 * 时间点来自《09-本地素材汇总.md》与课程项目 PDF：
 *  Project 截止 12/9 23:50；Simulation Day1/2 是上课前一小时（09:00）交 PPT；
 *  Final Presentation 是周四 Lab2 场次 16:15；STATS Recitation 是 TA 身份才有的安排（游戏化暂定）。
 */
public class TaskLibrary {

    /** 把“第几天 + 当天第几分钟”换算成引擎使用的绝对分钟。 */
    public static int deadline(int day, int minuteOfDay) {
        return (day - 1) * 1440 + minuteOfDay;
    }

    public static ArrayList<Task> all() {
        ArrayList<Task> list = new ArrayList<Task>();

        // ---------- CS201 主线 ----------
        list.add(new Task("T_CS201_PROJECT", "CS201 Final Project 准备", "CS201",
                "E_CS201_PROJECT_WORK", 0, 0, deadline(6, 1430)));
        list.add(new Task("T_CS201_REVIEW", "CS201 复习（Map / Hash Table / 期末）", "CS201",
                "E_CS201_REVIEW_WORK", 0, 0, -1));
        list.add(new Task("T_CS201_PRE", "Final Presentation 准备", "CS201",
                "E_CS201_PRE_WORK", 0, 0, deadline(7, 975)));

        // ---------- GLOCHALL Simulation 2（三天三个任务，因为结算点不同） ----------
        list.add(new Task("T_GCH_DAY1", "Simulation Day 1：研究展示准备", "GCH",
                "E_GCH_DAY1_WORK", 0, 0, deadline(4, 540)));
        list.add(new Task("T_GCH_DAY2", "Simulation Day 2：论证展示准备", "GCH",
                "E_GCH_DAY2_WORK", 0, 0, deadline(6, 540)));
        list.add(new Task("T_GCH_DAY3", "Simulation Day 3：开放论坛准备", "GCH",
                "E_GCH_DAY3_WORK", 0, 0, deadline(7, 600)));

        // ---------- 身份相关任务（只有拥有该身份才会被创建） ----------
        list.add(new Task("T_TA_RECITATION", "STATS102 Recitation 备课", "TA",
                "E_TA_WORK", 0, 0, deadline(7, 1080)));
        list.add(new Task("T_CLUB_WORK", "社团这周的事务", "CLUB",
                "E_CLUB_WORK", 0, 0, deadline(6, 1200)));
        list.add(new Task("T_RESEARCH", "科研：读文献并整理 meeting 材料", "RESEARCH",
                "E_RESEARCH_WORK", 0, 0, deadline(6, 1080)));
        list.add(new Task("T_COMPETITION", "商赛准备：案例与幻灯片", "COMPETITION",
                "E_COMPETITION_WORK", 0, 0, deadline(7, 780)));

        return list;
    }
}
