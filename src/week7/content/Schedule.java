package week7.content;

import week7.model.Condition;
import week7.model.ScheduleEntry;

import java.util.ArrayList;

/** 七天固定日程（v0.6 §5）：截止、课程、游泳、展示、可选活动。 */
public class Schedule {

    private static ScheduleEntry s(String id, String name, int type, int day, int start, int end, String event) {
        return new ScheduleEntry(id, name, type, day, start, end, event);
    }

    public static ArrayList<ScheduleEntry> all() {
        ArrayList<ScheduleEntry> l = new ArrayList<ScheduleEntry>();

        // Day 2 周六：可选书展
        l.add(s("S_OPT_BOOKFAIR", "不熟艺术书展（上海）", ScheduleEntry.OPTIONAL, 2, 600, 600, "E_OPT_BOOKFAIR"));

        // Day 4 周一
        l.add(s("S_GCH1_DDL", "Simulation Day 1 PPT 截止", ScheduleEntry.DEADLINE, 4, 540, 540, "E_GCH_DAY1_SUBMIT"));
        l.add(s("S_GCH1", "Simulation Day 1 研究展示", ScheduleEntry.APPOINTMENT, 4, 600, 675, "E_GCH_DAY1_PRESENTATION"));
        l.add(s("S_LEC1", "CS201 Lecture", ScheduleEntry.APPOINTMENT, 4, 795, 870, "E_CS201_LECTURE"));
        l.add(s("S_SWIM1", "游泳课", ScheduleEntry.APPOINTMENT, 4, 1080, 1155, "E_SWIM"));

        // Day 5 周二
        l.add(s("S_LEC2", "CS201 Lecture", ScheduleEntry.APPOINTMENT, 5, 795, 870, "E_CS201_LECTURE"));
        l.add(s("S_OPT_FUQUA", "Fuqua 硕士项目说明会", ScheduleEntry.OPTIONAL, 5, 900, 900, "E_OPT_FUQUA"));

        // Day 6 周三
        l.add(s("S_GCH2_DDL", "Simulation Day 2 PPT 截止", ScheduleEntry.DEADLINE, 6, 540, 540, "E_GCH_DAY2_SUBMIT"));
        l.add(s("S_GCH2", "Simulation Day 2 论证展示", ScheduleEntry.APPOINTMENT, 6, 600, 675, "E_GCH_DAY2_PRESENTATION"));
        l.add(s("S_LEC3", "CS201 Lecture", ScheduleEntry.APPOINTMENT, 6, 795, 870, "E_CS201_LECTURE"));
        l.add(s("S_SWIM2", "游泳课", ScheduleEntry.APPOINTMENT, 6, 1080, 1155, "E_SWIM"));
        l.add(s("S_PROJECT_DDL", "CS201 Final Project 提交截止", ScheduleEntry.DEADLINE, 6, 1430, 1430, "E_CS201_PROJECT_SUBMIT"));

        // Day 7 周四
        l.add(s("S_GCH3", "Simulation Day 3 开放论坛", ScheduleEntry.APPOINTMENT, 7, 600, 675, "E_GCH_DAY3_FORUM"));
        l.add(s("S_LEC4", "CS201 Lecture", ScheduleEntry.APPOINTMENT, 7, 795, 870, "E_CS201_LECTURE"));
        l.add(s("S_FINAL_PRE", "CS201 Final Presentation（Lab2）", ScheduleEntry.APPOINTMENT, 7, 975, 1050, "E_CS201_FINAL_PRE"));
        l.add(s("S_TA", "STATS102 Recitation", ScheduleEntry.APPOINTMENT, 7, 1080, 1155, "E_TA_RECITATION")
                .req(Condition.bool("role.ta", Condition.EQ, true)));
        l.add(s("S_OPT_MUSICAL", "4Tones 音乐剧演出", ScheduleEntry.OPTIONAL, 7, 1170, 1170, "E_OPT_MUSICAL"));
        return l;
    }
}
