package week7.content;

import week7.model.Condition;
import week7.model.ScheduleEntry;

import java.util.ArrayList;

/**
 * ScheduleLibrary —— 固定日程库（七天的课表、截止、可选活动）。
 *
 * 时间单位都是“当天第几分钟”，例如 13:15 = 13*60+15 = 795。
 * 类型三种：APPOINTMENT（固定安排）、DEADLINE（截止结算）、OPTIONAL（可选邀请）。
 *
 * 【为什么用这些时间】
 * 《09-本地素材汇总.md》里记了三处互相打架的信息（CS201 是周一还是周二开始、
 * GLOCHALL Simulation 是周一二三还是周一三、展示是 14:15 还是 16:15），
 * 本游戏按设计文档 01 §5 采用的版本：CS201 周一~周四 13:15–14:30，
 * Simulation 周一/周三/周四 10:00–11:15，Final Presentation 用 Lab2 的 16:15–17:30。
 */
public class ScheduleLibrary {

    public static ArrayList<ScheduleEntry> all() {
        ArrayList<ScheduleEntry> list = new ArrayList<ScheduleEntry>();

        // ---------- 周六：不熟艺术书展（可选，去了花半天） ----------
        list.add(new ScheduleEntry("S_OPT_BOOKFAIR", "不熟艺术书展（上海）", ScheduleEntry.OPTIONAL,
                2, 600, 600, "E_OPT_BOOKFAIR", false));

        // ---------- 周一 12/07 ----------
        list.add(new ScheduleEntry("S_GCH_DAY1_DDL", "Simulation Day 1 PPT 截止", ScheduleEntry.DEADLINE,
                4, 540, 540, "E_GCH_DAY1_SUBMIT", true));
        list.add(new ScheduleEntry("S_GCH_DAY1", "Simulation Day 1 研究展示", ScheduleEntry.APPOINTMENT,
                4, 600, 675, "E_GCH_DAY1_PRESENTATION", true));
        list.add(new ScheduleEntry("S_CS201_LEC1", "CS201 Lecture", ScheduleEntry.APPOINTMENT,
                4, 795, 870, "E_CS201_LECTURE", true));
        list.add(new ScheduleEntry("S_SWIM1", "游泳课", ScheduleEntry.APPOINTMENT,
                4, 1080, 1155, "E_SWIM", true));

        // ---------- 周二 12/08 ----------
        list.add(new ScheduleEntry("S_CS201_LEC2", "CS201 Lecture", ScheduleEntry.APPOINTMENT,
                5, 795, 870, "E_CS201_LECTURE", true));
        // 15:00 的 Fuqua 硕士说明会（来自邮件日历，可去可不去）
        list.add(new ScheduleEntry("S_OPT_FUQUA", "Fuqua 硕士项目说明会", ScheduleEntry.OPTIONAL,
                5, 900, 900, "E_OPT_FUQUA", false));

        // ---------- 周三 12/09 ----------
        list.add(new ScheduleEntry("S_GCH_DAY2_DDL", "Simulation Day 2 PPT 截止", ScheduleEntry.DEADLINE,
                6, 540, 540, "E_GCH_DAY2_SUBMIT", true));
        list.add(new ScheduleEntry("S_GCH_DAY2", "Simulation Day 2 论证展示", ScheduleEntry.APPOINTMENT,
                6, 600, 675, "E_GCH_DAY2_PRESENTATION", true));
        list.add(new ScheduleEntry("S_CS201_LEC3", "CS201 Lecture", ScheduleEntry.APPOINTMENT,
                6, 795, 870, "E_CS201_LECTURE", true));
        list.add(new ScheduleEntry("S_SWIM2", "游泳课", ScheduleEntry.APPOINTMENT,
                6, 1080, 1155, "E_SWIM", true));
        // 23:50 = 1430 分钟，这就是真实项目的提交截止时间
        list.add(new ScheduleEntry("S_PROJECT_DDL", "CS201 Final Project 提交截止", ScheduleEntry.DEADLINE,
                6, 1430, 1430, "E_CS201_PROJECT_SUBMIT", true));

        // ---------- 周四 12/10 ----------
        list.add(new ScheduleEntry("S_GCH_DAY3", "Simulation Day 3 开放论坛", ScheduleEntry.APPOINTMENT,
                7, 600, 675, "E_GCH_DAY3_FORUM", true));
        list.add(new ScheduleEntry("S_CS201_LEC4", "CS201 Lecture", ScheduleEntry.APPOINTMENT,
                7, 795, 870, "E_CS201_LECTURE", true));
        // 16:15 = 975，Lab2 场次
        list.add(new ScheduleEntry("S_FINAL_PRE", "CS201 Final Presentation", ScheduleEntry.APPOINTMENT,
                7, 975, 1050, "E_CS201_FINAL_PRE", true));
        // 18:00 = 1080，只有 TA 身份才有这场 Recitation
        list.add(new ScheduleEntry("S_TA_RECITATION", "STATS102 Recitation", ScheduleEntry.APPOINTMENT,
                7, 1080, 1155, "E_TA_RECITATION", true)
                .require(Condition.bool("role.ta", Condition.EQ, true)));
        // 19:30 的 4Tones 音乐剧（展示之后，可选）
        list.add(new ScheduleEntry("S_OPT_MUSICAL", "4Tones 音乐剧演出", ScheduleEntry.OPTIONAL,
                7, 1170, 1170, "E_OPT_MUSICAL", false));

        return list;
    }
}
