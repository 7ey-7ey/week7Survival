package week7.content;

import week7.engine.Modifier;
import week7.model.Condition;
import week7.model.EventDefinition;
import week7.model.Option;
import week7.model.Outcome;

import java.util.ArrayList;

/**
 * EventLibrary —— 事件内容库（游戏里所有“发生过的事”）。
 *
 * ================== 内容怎么组织 ==================
 * 每个事件都是 Event → Option → Outcome 三层（见 model 层注释）。
 * 这里用 Java 代码“写数据”，好处是不用引入 JSON 解析库（标准 JDK 没有），
 * 而且编译期就能发现写错的字段名。
 *
 * ================== 五类触发方式 ==================
 *  TASK_CLICK    —— 点 Todo 里的任务（工作事件）
 *  ACTION_CLICK  —— 点常驻行动（睡觉/休息/吃饭/娱乐/社交）
 *  SCHEDULED     —— 时间到了自动发生（上课/提交/展示/游泳/可选活动）
 *  RANDOM        —— 自由节点 20% 概率抽到（刷B站/崩溃/免费晚餐/组员不来……）
 *
 * ================== 数值说明 ==================
 * 所有数字都是设计文档里的“初版测试参数”，不是真实分数模型。
 * 概率填的是百分数，同一个选项下的结果加起来必须 100。
 * 时长统一用分钟。
 */
public class EventLibrary {

    public static ArrayList<EventDefinition> all() {
        ArrayList<EventDefinition> list = new ArrayList<EventDefinition>();

        // =================================================================
        // 一、任务工作事件（点 Todo 进入）
        // =================================================================
        list.add(projectWork());
        list.add(work("E_CS201_REVIEW_WORK", "T_CS201_REVIEW", "复习 CS201",
                "你把课件翻到 AVL 树和 Hash Table 那几页，准备把这一周的内容补起来。",
                Modifier.STEM_ABILITY, 18, 12, 8, 22));
        list.add(work("E_CS201_PRE_WORK", "T_CS201_PRE", "准备 Final Presentation",
                "你打开演示文稿，开始想 5 分钟该怎么讲你们的小组项目。",
                Modifier.STEM_ABILITY, 20, 14, 10, 24));
        list.add(work("E_GCH_DAY1_WORK", "T_GCH_DAY1", "准备 Simulation Day 1",
                "你翻出 AZ-33 汉坦病毒的情景材料，开始整理研究展示要用的幻灯片和注释书目。",
                Modifier.HUMANITIES_ABILITY, 20, 14, 10, 22));
        list.add(work("E_GCH_DAY2_WORK", "T_GCH_DAY2", "准备 Simulation Day 2",
                "Day 2 要选政策选项并互相质询，你开始给每个选项写支持与反对的理由。",
                Modifier.HUMANITIES_ABILITY, 20, 14, 10, 22));
        list.add(work("E_GCH_DAY3_WORK", "T_GCH_DAY3", "准备 Simulation Day 3",
                "Day 3 是开放论坛加投票，你把联盟的底线和可以让步的空间写成小卡片。",
                Modifier.HUMANITIES_ABILITY, 18, 12, 8, 20));
        list.add(work("E_TA_WORK", "T_TA_RECITATION", "准备 STATS102 Recitation",
                "你要在 Recitation 上讲一遍这次作业的思路，得先把题都做一遍。",
                Modifier.STEM_ABILITY, 20, 14, 10, 24));
        list.add(work("E_CLUB_WORK", "T_CLUB_WORK", "处理社团这周的事务",
                "社团群里堆了十几条消息：场地、报销、海报，都等着你回。",
                Modifier.HUMANITIES_ABILITY, 20, 12, 8, 20));
        list.add(work("E_RESEARCH_WORK", "T_RESEARCH", "推进科研工作",
                "你打开那篇 30 页的论文，准备把方法和实验部分读完并写成笔记。",
                Modifier.STEM_ABILITY, 18, 16, 10, 24));
        list.add(work("E_COMPETITION_WORK", "T_COMPETITION", "准备商赛材料",
                "案例正文有二十多页，你要在明天之前把分析框架和 PPT 搭出来。",
                Modifier.HUMANITIES_ABILITY, 20, 14, 10, 22));

        // =================================================================
        // 二、常驻自由行动（随时可以点）
        // =================================================================
        list.add(sleepEvent());
        list.add(restEvent());
        list.add(walkEvent());
        list.add(eatEvent());
        list.add(funEvent());
        list.add(socialEvent());
        list.add(gymActivity());
        list.add(readActivity());
        list.add(cafeActivity());
        list.add(breatheActivity());

        // =================================================================
        // 三、固定日程对应的事件
        // =================================================================
        list.add(lectureEvent());
        list.add(gchDay1Submit());
        list.add(gchDay1Present());
        list.add(gchDay2Submit());
        list.add(gchDay2Present());
        list.add(gchDay3Forum());
        list.add(projectSubmit());
        list.add(finalPresentation());
        list.add(taRecitation());
        list.add(swimEvent());
        list.add(bookFair());
        list.add(fuqua());
        list.add(musical());

        // =================================================================
        // 四、随机事件（自由节点按权重抽）
        // =================================================================
        list.add(bilibili());
        list.add(stressCollapse());
        list.add(clubFreeDinner());
        list.add(friendDinner());
        list.add(aiQuota());
        list.add(dozeOff());
        list.add(groupMateMissing());

        return list;
    }

    // =====================================================================
    //  工具方法：批量生成“工作事件”，避免九段几乎一样的重复代码
    // =====================================================================

    /**
     * 造一个“任务工作结果”。
     *
     * @param id       结果 ID
     * @param prob     概率（百分数）
     * @param text     结果文字
     * @param duration 消耗分钟数
     * @param taskId   影响哪个任务
     * @param ability  用哪个能力系数（STEM / HUMANITIES，填 null 表示不用）
     * @param progress 基础进度增量（可为 0）
     * @param quality  基础质量增量（可为 0）
     * @param stress   压力变化
     * @param energy   精力变化
     */
    private static Outcome workOutcome(String id, int prob, String text, int duration,
                                       String taskId, String ability,
                                       int progress, int quality, int stress, int energy) {
        Outcome o = new Outcome(id, prob, text, duration);
        // PRORATE：被打断时按实际做了多少分钟折算收益
        o.mode(Outcome.PRORATE);
        if (progress != 0) o.progress(taskId, progress);
        if (quality != 0) o.quality(taskId, quality);
        if (stress != 0) o.change("stress", stress);
        if (energy != 0) o.change("energy", energy);
        o.modifier(Modifier.ENERGY_EFFICIENCY);   // 精力差 → 收益低
        o.modifier(Modifier.RESILIENCE_STRESS);   // 心理韧性 → 涨压力少一点
        if (ability != null) o.modifier(ability); // 文/理科能力
        return o;
    }

    /**
     * 生成一个标准的“两选项”工作事件：
     *  A) 赶进度（进度多、质量少）
     *  B) 打磨质量（进度少、质量多）
     * 这正是设计文档强调的取舍：先做完，还是先做好。
     */
    private static EventDefinition work(String eventId, String taskId, String title, String intro,
                                        String ability, int fastProgress, int fastQuality,
                                        int polishProgress, int polishQuality) {
        EventDefinition e = new EventDefinition(eventId, title, intro, EventDefinition.TASK_CLICK);
        // 只有任务还能做（ACTIVE）时，这个事件才可用
        e.require(Condition.bool("task." + taskId + ".canWork", Condition.EQ, true));

        Option fast = new Option("FAST", "先推进度，把东西做出来");
        fast.outcome(workOutcome("NORMAL", 78, "进展比想象中顺利，你把一大块内容做掉了。",
                60, taskId, ability, fastProgress, fastQuality / 2, 5, -10));
        fast.outcome(workOutcome("DIFFICULT", 15, "卡在一个没预料到的问题上，做得很慢。",
                60, taskId, ability, fastProgress / 2, fastQuality / 3, 8, -12));
        fast.outcome(workOutcome("LUCKY", 7, "意外地顺手，进度一下子往前跳了一截。",
                60, taskId, ability, fastProgress * 3 / 2, fastQuality, 2, -8));

        Option polish = new Option("POLISH", "先打磨质量，把已经做完的部分做扎实");
        polish.outcome(workOutcome("NORMAL", 88, "你回头检查了一遍，补掉不少细节上的漏洞。",
                60, taskId, ability, polishProgress, polishQuality, 4, -8));
        polish.outcome(workOutcome("BUG", 12, "检查时发现一个藏得很深的问题，改起来很费劲。",
                60, taskId, ability, polishProgress / 2, polishQuality / 2, 8, -12));

        e.option(fast);
        e.option(polish);
        return e;
    }

    // =====================================================================
    //  具体事件 1：CS201 Final Project（设计文档 §8.1 的范例，数值一致）
    // =====================================================================
    private static EventDefinition projectWork() {
        EventDefinition e = new EventDefinition("E_CS201_PROJECT_WORK", "继续准备 Final Project",
                "你打开 IDE，准备继续开发小组项目。距离 12/9 23:50 的截止越来越近了。",
                EventDefinition.TASK_CLICK);
        e.require(Condition.bool("task.T_CS201_PROJECT.canWork", Condition.EQ, true));

        Option fast = new Option("FAST", "尽快完成剩余工作");
        fast.outcome(workOutcome("NORMAL", 80, "顺利完成一部分功能。", 60,
                "T_CS201_PROJECT", Modifier.STEM_ABILITY, 20, 8, 5, -10));
        fast.outcome(workOutcome("DIFFICULT", 15, "这部分代码比预想中难写。", 60,
                "T_CS201_PROJECT", Modifier.STEM_ABILITY, 10, 4, 9, -12));
        fast.outcome(workOutcome("LUCKY", 5, "组员刚好解决了一个关键问题。", 60,
                "T_CS201_PROJECT", Modifier.STEM_ABILITY, 30, 12, 2, -8));

        Option polish = new Option("POLISH", "仔细检查并完善代码");
        polish.outcome(workOutcome("NORMAL", 90, "你测试了程序并修复了不少问题。", 60,
                "T_CS201_PROJECT", Modifier.STEM_ABILITY, 8, 20, 4, -8));
        polish.outcome(workOutcome("BUG", 10, "发现了一个很难解决的隐藏 Bug。", 60,
                "T_CS201_PROJECT", Modifier.STEM_ABILITY, 4, 10, 8, -12));

        e.option(fast);
        e.option(polish);
        return e;
    }

    // =====================================================================
    //  具体事件 2：常驻自由行动
    // =====================================================================

    /**
     * 睡觉：时长随机（4/8/11 小时），用 PER_HOUR 模式按实际睡了多久恢复精力。
     * 这就是“闹钟规则”：如果中间有课被打断，只按真实睡到的时间加数值（验收测试 R07）。
     */
    private static EventDefinition sleepEvent() {
        EventDefinition e = new EventDefinition("E_ACTION_SLEEP", "睡觉",
                "你决定暂时放下手头的事情，好好睡一觉。闹钟已经设好了。",
                EventDefinition.ACTION_CLICK);
        Option sleep = new Option("SLEEP", "睡觉");
        sleep.outcome(new Outcome("SHORT", 20, "你睡了一会儿就醒了。", 240)
                .mode(Outcome.PER_HOUR).change("energy", 10).change("stress", -2).change("health", 1));
        sleep.outcome(new Outcome("NORMAL", 60, "你睡了一个比较完整的觉。", 480)
                .mode(Outcome.PER_HOUR).change("energy", 10).change("stress", -2).change("health", 1));
        sleep.outcome(new Outcome("LONG", 20, "不知不觉睡了很久。", 660)
                .mode(Outcome.PER_HOUR).change("energy", 10).change("stress", -2).change("health", 1));
        e.option(sleep);
        return e;
    }

    private static EventDefinition restEvent() {
        EventDefinition e = new EventDefinition("E_ACTION_REST", "短休息",
                "你决定先不学习，靠着椅背闭眼休息一个小时。", EventDefinition.ACTION_CLICK);
        Option rest = new Option("REST", "休息一小时");
        rest.outcome(new Outcome("NORMAL", 100, "休息了一会儿，脑子清楚多了。", 60)
                .change("energy", 8).change("stress", -6).change("life", 3));
        e.option(rest);
        return e;
    }

    /** 出去走走：不花钱的放松方式，和“吃饭”“娱乐”区分开。 */
    private static EventDefinition walkEvent() {
        EventDefinition e = new EventDefinition("E_ACTION_WALK", "出去走走",
                "你合上电脑，在校园里绕一圈。外面有点冷，但空气很清醒。",
                EventDefinition.ACTION_CLICK);
        Option walk = new Option("WALK", "走半个小时");
        walk.outcome(new Outcome("NORMAL", 100, "走完回来，脑子清楚了不少。", 30)
                .change("energy", 4).change("stress", -5).change("health", 3).change("life", 4));
        e.option(walk);
        return e;
    }

    private static EventDefinition eatEvent() {
        EventDefinition e = new EventDefinition("E_ACTION_EAT", "吃饭",
                "你下楼去食堂吃一顿正经的饭。", EventDefinition.ACTION_CLICK);
        Option eat = new Option("EAT", "去食堂吃饭（约 ¥25）");
        // 钱不够这个选项就不显示（规则：不能靠把余额截断为 0 实现“免费吃饭”）
        eat.require(Condition.num("stat.money", Condition.GTE, 25));
        eat.outcome(new Outcome("NORMAL", 100, "吃了一顿热饭，身体舒服多了。", 45)
                .change("money", -25).change("energy", 12).change("health", 4).change("life", 4));
        e.option(eat);
        return e;
    }

    private static EventDefinition funEvent() {
        EventDefinition e = new EventDefinition("E_ACTION_FUN", "娱乐一下",
                "你打开游戏／视频，准备放松一会儿。", EventDefinition.ACTION_CLICK);
        Option fun = new Option("FUN", "放松一个半小时（约 ¥40）");
        fun.require(Condition.num("stat.money", Condition.GTE, 40));
        fun.outcome(new Outcome("NORMAL", 60, "玩得挺开心，压力小了一些。", 90)
                .change("money", -40).change("stress", -12).change("life", 10).change("energy", -5));
        fun.outcome(new Outcome("OVER", 40, "不知不觉就多玩了一会儿。", 150)
                .change("money", -40).change("stress", -10).change("life", 12).change("energy", -10));
        e.option(fun);
        return e;
    }

    private static EventDefinition socialEvent() {
        EventDefinition e = new EventDefinition("E_ACTION_SOCIAL", "和朋友出去坐坐",
                "朋友说好久没见了，问你要不要出去坐一坐。", EventDefinition.ACTION_CLICK);
        Option go = new Option("GO", "出去（约 ¥60）");
        go.require(Condition.num("stat.money", Condition.GTE, 60));
        go.outcome(new Outcome("NORMAL", 100, "聊了两个小时，心情明显好了。", 120)
                .change("money", -60).change("stress", -10).change("life", 15).change("energy", -8));
        e.option(go);
        return e;
    }

    /**
     * A location-only action for the Gym. It uses the same Event -> Option ->
     * Outcome path as every other activity, so movement does not create a
     * second rules system.
     */
    private static EventDefinition gymActivity() {
        EventDefinition e = new EventDefinition("E_LOCATION_GYM", "校园训练",
                "你走进健身房，跑步机和器械的嗡嗡声把课程压力暂时隔在门外。",
                EventDefinition.ACTION_CLICK);
        Option train = new Option("TRAIN", "完成一组轻松训练（45 分钟）");
        train.outcome(new Outcome("NORMAL", 100, "出汗之后，脑子确实清楚了。", 45)
                .change("energy", -12).change("health", 7)
                .change("stress", -7).change("life", 4));
        e.option(train);
        return e;
    }

    /** Library pleasure reading: a small life gain that does not affect tasks. */
    private static EventDefinition readActivity() {
        EventDefinition e = new EventDefinition("E_LOCATION_READ", "随手读一本书",
                "你在书架之间慢慢走，最后拿起一本和课程无关的书。",
                EventDefinition.ACTION_CLICK);
        Option read = new Option("READ", "读四十分钟");
        read.outcome(new Outcome("NORMAL", 100, "你读了几章，心里安静了一点。", 40)
                .change("energy", -3).change("stress", -5).change("life", 4));
        e.option(read);
        return e;
    }

    /** A cheap dining-hall pause, available even when a full meal is too expensive. */
    private static EventDefinition cafeActivity() {
        EventDefinition e = new EventDefinition("E_LOCATION_CAFE", "买杯热饮坐一会儿",
                "你端着热饮找了一个靠窗的位置，看了一会儿来来往往的人。",
                EventDefinition.ACTION_CLICK);
        Option coffee = new Option("BUY", "热饮与二十五分钟（约 ¥18）");
        coffee.require(Condition.num("stat.money", Condition.GTE, 18));
        coffee.outcome(new Outcome("NORMAL", 100, "热饮和短暂的安静让你缓过来了。", 25)
                .change("money", -18).change("energy", 4)
                .change("stress", -4).change("life", 3));
        e.option(coffee);
        return e;
    }

    /** A short outdoor pause without spending money. */
    private static EventDefinition breatheActivity() {
        EventDefinition e = new EventDefinition("E_LOCATION_BREATHE", "在草坪边坐一会儿",
                "你在草坪边坐下，风从树梢穿过去，手机暂时留在口袋里。",
                EventDefinition.ACTION_CLICK);
        Option sit = new Option("SIT", "安静地坐二十分钟");
        sit.outcome(new Outcome("NORMAL", 100, "你没有做什么，但感觉好了一些。", 20)
                .change("energy", 3).change("stress", -5).change("life", 2));
        e.option(sit);
        return e;
    }

    // =====================================================================
    //  具体事件 3：固定日程
    // =====================================================================

    /**
     * CS201 讲座。四天各有一节课，共用这一个事件。
     *
     * 这里体现两个设计点：
     *  1) 上课会“刷新”复习任务：讲新内容 → 复习任务的工作量变多，
     *     所以对已有进度/质量做负增量（规则文档 02 §6.2 的建议实现）；
     *  2) 课堂抽查（Quiz）只在第一次出现：用一个 flag 控制，
     *     flag 默认是 "false"，Once 之后选项就自动消失了。
     *     Quiz 的表现不写死概率，而是读取“复习任务”的准备情况（TASK_PERFORMANCE）。
     */
    private static EventDefinition lectureEvent() {
        EventDefinition e = new EventDefinition("E_CS201_LECTURE", "CS201 Lecture",
                "13:15，CS201 的讲座开始了。今天讲 Map 和 Hash Table，还有期末复习的提示。",
                EventDefinition.SCHEDULED);

        // --- 选项 1：认真听 ---
        Option listen = new Option("LISTEN", "认真听课，顺便补复习");
        Outcome listenNormal = new Outcome("NORMAL", 100,
                "你跟着老师的思路把 Map 的实现过了一遍，也顺手记下了要复习的地方。", 75);
        listenNormal.change("academic", 5).change("energy", -12).change("stress", 2);
        listenNormal.addTask("T_CS201_REVIEW", 0, 0);       // 第一次上课才产生复习任务
        listenNormal.progress("T_CS201_REVIEW", -6);        // 新内容 = 复习工作量变多
        listenNormal.quality("T_CS201_REVIEW", -4);
        listen.outcome(listenNormal);

        // --- 选项 2：课上被抽查（按复习准备程度结算） ---
        Option quiz = new Option("QUIZ", "主动回答老师的问题（可能被追问）");
        quiz.performance("T_CS201_REVIEW"); // 概率规则改成“按任务表现”
        // flag 控制：quizDone 变 true 之后，这个选项在后面的课里不再出现
        quiz.require(Condition.text("flag.quizDone", Condition.EQ, "false"));

        Outcome good = new Outcome("GOOD", 0,
                "你答得很顺，老师还夸了一句“这个知识点很扎实”。", 75);
        good.change("academic", 10).change("stress", -8).change("energy", -15);
        good.addTask("T_CS201_REVIEW", 0, 0)
                .flag("quizDone", "true").flag("quizResult", "GOOD");
        quiz.outcome(good);

        Outcome normal = new Outcome("NORMAL", 0,
                "你答出来一半，剩下靠老师提示。", 75);
        normal.change("academic", 3).change("stress", 3).change("energy", -15);
        normal.addTask("T_CS201_REVIEW", 0, 0)
                .flag("quizDone", "true").flag("quizResult", "NORMAL");
        quiz.outcome(normal);

        Outcome poor = new Outcome("POOR", 0,
                "你卡在那里，全班安静了三秒钟。这个知识点你确实没复习到。", 75);
        poor.change("academic", -6).change("stress", 14).change("energy", -18);
        poor.addTask("T_CS201_REVIEW", 0, 0)
                .flag("quizDone", "true").flag("quizResult", "POOR");
        quiz.outcome(poor);

        // --- 选项 3：低头摸鱼 ---
        Option slack = new Option("SLACK", "低头刷手机，课后再自己看");
        Outcome slackNormal = new Outcome("NORMAL", 100,
                "你时不时抬头看一眼，剩下的时间都在看手机。", 75);
        slackNormal.change("academic", -3).change("energy", -4).change("life", 5).change("stress", -3);
        slack.outcome(slackNormal);

        e.option(listen);
        e.option(quiz);
        e.option(slack);
        return e;
    }

    /** Simulation Day 1 的提交截止（09:00）：冻结 Day 1 的准备成果。 */
    private static EventDefinition gchDay1Submit() {
        EventDefinition e = new EventDefinition("E_GCH_DAY1_SUBMIT", "Simulation Day 1 提交截止",
                "09:00，幻灯片必须已经上传。你最后检查了一遍文件，按下提交。",
                EventDefinition.SCHEDULED);
        Option go = new Option("CONTINUE", "继续");
        Outcome o = new Outcome("SUBMITTED", 100, "当前准备情况已记录，接下来是课堂展示。", 0);
        o.freeze("T_GCH_DAY1");
        go.outcome(o);
        e.option(go);
        return e;
    }

    /** Simulation Day 1 的研究展示：按 Day 1 任务表现结算，并生成 Day 2 任务。 */
    private static EventDefinition gchDay1Present() {
        EventDefinition e = new EventDefinition("E_GCH_DAY1_PRESENTATION",
                "Simulation Day 1 · 研究展示",
                "轮到你们小组介绍针对邮轮疫情危机的研究，并回答老师的问题。",
                EventDefinition.SCHEDULED);
        Option present = new Option("PRESENT", "开始展示");
        present.performance("T_GCH_DAY1");

        Outcome good = new Outcome("GOOD", 0,
                "研究准备充分，展示和问答都很顺利，老师点了点头。", 75);
        good.change("academic", 12).change("stress", -10).change("energy", -15);
        good.close("T_GCH_DAY1").addTask("T_GCH_DAY2", 20, 15).flag("gchDay1Result", "GOOD");
        present.outcome(good);

        Outcome normal = new Outcome("NORMAL", 0,
                "展示基本完成，但有些论证还需要补。", 75);
        normal.change("academic", 5).change("stress", 3).change("energy", -15);
        normal.close("T_GCH_DAY1").addTask("T_GCH_DAY2", 10, 5).flag("gchDay1Result", "NORMAL");
        present.outcome(normal);

        Outcome poor = new Outcome("POOR", 0,
                "资料准备不足，老师指出了好几个问题。Day 2 得从头补。", 75);
        poor.change("academic", -8).change("stress", 15).change("energy", -20);
        poor.close("T_GCH_DAY1").addTask("T_GCH_DAY2", 0, 0).flag("gchDay1Result", "POOR");
        present.outcome(poor);

        e.option(present);
        return e;
    }

    private static EventDefinition gchDay2Submit() {
        EventDefinition e = new EventDefinition("E_GCH_DAY2_SUBMIT", "Simulation Day 2 提交截止",
                "09:00，Day 2 的幻灯片要交了。这次是政策选项的论证。",
                EventDefinition.SCHEDULED);
        Option go = new Option("CONTINUE", "继续");
        Outcome o = new Outcome("SUBMITTED", 100, "材料已提交，等会儿就是论证展示。", 0);
        o.freeze("T_GCH_DAY2");
        go.outcome(o);
        e.option(go);
        return e;
    }

    private static EventDefinition gchDay2Present() {
        EventDefinition e = new EventDefinition("E_GCH_DAY2_PRESENTATION",
                "Simulation Day 2 · 论证展示",
                "你们要为自己的政策选项辩护，还要反驳其他联盟的方案。",
                EventDefinition.SCHEDULED);
        Option present = new Option("PRESENT", "开始论证");
        present.performance("T_GCH_DAY2");

        Outcome good = new Outcome("GOOD", 0,
                "你们的论证很有力，预算也用得有说服力。", 75);
        good.change("academic", 12).change("stress", -10).change("energy", -15);
        good.close("T_GCH_DAY2").addTask("T_GCH_DAY3", 25, 20).flag("gchDay2Result", "GOOD");
        present.outcome(good);

        Outcome normal = new Outcome("NORMAL", 0,
                "论证说得过去，但被问到了几个没准备的地方。", 75);
        normal.change("academic", 5).change("stress", 4).change("energy", -15);
        normal.close("T_GCH_DAY2").addTask("T_GCH_DAY3", 10, 5).flag("gchDay2Result", "NORMAL");
        present.outcome(normal);

        Outcome poor = new Outcome("POOR", 0,
                "你们的方案被两个联盟当场反驳，场面有点难堪。", 75);
        poor.change("academic", -8).change("stress", 15).change("energy", -20);
        poor.close("T_GCH_DAY2").addTask("T_GCH_DAY3", 0, 0).flag("gchDay2Result", "POOR");
        present.outcome(poor);

        e.option(present);
        return e;
    }

    private static EventDefinition gchDay3Forum() {
        EventDefinition e = new EventDefinition("E_GCH_DAY3_FORUM",
                "Simulation Day 3 · 开放论坛与投票",
                "最后一天是开放论坛，所有联盟要一起投出最终方案。",
                EventDefinition.SCHEDULED);
        Option present = new Option("PRESENT", "进入论坛");
        present.performance("T_GCH_DAY3");

        Outcome good = new Outcome("GOOD", 0,
                "你在论坛上把各方拉到了同一个方案上，投票顺利通过。", 75);
        good.change("academic", 12).change("stress", -12).change("life", 8).change("energy", -15);
        good.close("T_GCH_DAY3").flag("gchDay3Result", "GOOD");
        present.outcome(good);

        Outcome normal = new Outcome("NORMAL", 0,
                "投票通过了，但过程很混乱，你只想快点结束。", 75);
        normal.change("academic", 5).change("stress", 2).change("energy", -15);
        normal.close("T_GCH_DAY3").flag("gchDay3Result", "NORMAL");
        present.outcome(normal);

        Outcome poor = new Outcome("POOR", 0,
                "论坛没能形成共识，最后是老师出来收场的。", 75);
        poor.change("academic", -6).change("stress", 12).change("energy", -18);
        poor.close("T_GCH_DAY3").flag("gchDay3Result", "POOR");
        present.outcome(poor);

        e.option(present);
        return e;
    }

    /**
     * Final Project 提交（周三 23:50）：
     * 冻结 Project 任务 → 生成 Presentation 准备任务。
     * 注意冻结之后就不能再改作品了（验收测试 R08）。
     */
    private static EventDefinition projectSubmit() {
        EventDefinition e = new EventDefinition("E_CS201_PROJECT_SUBMIT",
                "CS201 Final Project 提交截止",
                "23:50，Canvas 上出现了提交入口。你把 ZIP、视频和报告一起传了上去。",
                EventDefinition.SCHEDULED);
        Option go = new Option("CONTINUE", "提交");
        Outcome o = new Outcome("SUBMITTED", 100,
                "作品和报告已经提交，接下来只剩周四的展示了。", 0);
        o.freeze("T_CS201_PROJECT")
                .addTask("T_CS201_PRE", 0, 0)
                .flag("projectSubmitted", "true");
        go.outcome(o);
        e.option(go);
        return e;
    }

    /** 周四 16:15 的 Final Presentation（Lab2）。按准备情况结算。 */
    private static EventDefinition finalPresentation() {
        EventDefinition e = new EventDefinition("E_CS201_FINAL_PRE", "CS201 Final Presentation",
                "16:15，Lab2。你们组是第 8 个上场，只有 5 分钟加 2 分钟问答。",
                EventDefinition.SCHEDULED);
        Option present = new Option("PRESENT", "上场展示");
        present.performance("T_CS201_PRE");

        Outcome good = new Outcome("GOOD", 0,
                "讲得清楚，Live demo 也没翻车，老师问的两个问题你都接住了。", 75);
        good.change("academic", 15).change("stress", -12).change("energy", -15);
        good.close("T_CS201_PRE").flag("presentResult", "GOOD");
        present.outcome(good);

        Outcome normal = new Outcome("NORMAL", 0,
                "内容讲完了，但时间没控制好，问答有点仓促。", 75);
        normal.change("academic", 6).change("stress", 2).change("energy", -15);
        normal.close("T_CS201_PRE").flag("presentResult", "NORMAL");
        present.outcome(normal);

        Outcome poor = new Outcome("POOR", 0,
                "演示中途程序卡住了，你只能硬着头皮讲代码。", 75);
        poor.change("academic", -8).change("stress", 16).change("energy", -20);
        poor.close("T_CS201_PRE").flag("presentResult", "POOR");
        present.outcome(poor);

        e.option(present);
        return e;
    }

    /** 只有 TA 身份才有的 STATS102 Recitation，也是唯一的“收入”来源。 */
    private static EventDefinition taRecitation() {
        EventDefinition e = new EventDefinition("E_TA_RECITATION", "STATS102 Recitation",
                "18:00，你要给本科生讲这次作业的思路。教室里坐了二十来个人。",
                EventDefinition.SCHEDULED);
        Option teach = new Option("TEACH", "开始讲");
        teach.performance("T_TA_RECITATION");

        Outcome good = new Outcome("GOOD", 0, "讲得很清楚，还有人下课来问你问题。", 75);
        good.change("academic", 8).change("stress", -8).change("energy", -15).change("money", 200);
        good.close("T_TA_RECITATION");
        teach.outcome(good);

        Outcome normal = new Outcome("NORMAL", 0, "顺利讲完，节奏有点赶。", 75);
        normal.change("academic", 4).change("stress", 2).change("energy", -15).change("money", 200);
        normal.close("T_TA_RECITATION");
        teach.outcome(normal);

        Outcome poor = new Outcome("POOR", 0, "第三题你自己也讲得含糊，场面有点尴尬。", 75);
        poor.change("academic", -3).change("stress", 12).change("energy", -18).change("money", 200);
        poor.close("T_TA_RECITATION");
        teach.outcome(poor);

        e.option(teach);
        return e;
    }

    private static EventDefinition swimEvent() {
        EventDefinition e = new EventDefinition("E_SWIM", "游泳课",
                "18:00，游泳课。外面已经很冷了，但你还是得下水。",
                EventDefinition.SCHEDULED);
        Option swim = new Option("SWIM", "认真游完");
        swim.outcome(new Outcome("NORMAL", 100, "游完之后整个人轻松了不少。", 75)
                .change("energy", -10).change("health", 8).change("life", 5).change("stress", -6));
        Option slack = new Option("SLACK", "在浅水区划水");
        slack.outcome(new Outcome("NORMAL", 100, "你只游了两圈，剩下的时间在池边泡着。", 75)
                .change("energy", -2).change("health", 2).change("life", 3).change("stress", -2));
        e.option(swim);
        e.option(slack);
        return e;
    }

    /** 周六的可选活动：去了花掉半天，但生活值涨得明显。 */
    private static EventDefinition bookFair() {
        EventDefinition e = new EventDefinition("E_OPT_BOOKFAIR", "不熟艺术书展",
                "朋友圈里全是书展的照片。去上海要花掉大半天，但好像挺值得。",
                EventDefinition.SCHEDULED);
        Option go = new Option("GO", "去（约 ¥120，半天）");
        go.require(Condition.num("stat.money", Condition.GTE, 120));
        go.outcome(new Outcome("NORMAL", 100, "看了很多独立出版物，还买了两本小册子。", 300)
                .change("money", -120).change("life", 18).change("stress", -8).change("energy", -15));
        Option skip = new Option("SKIP", "不去了，留在学校");
        skip.outcome(new Outcome("NORMAL", 100, "你留在宿舍，把这一周的事情理了理。", 0)
                .change("stress", 2));
        e.option(go);
        e.option(skip);
        return e;
    }

    /** 周二 15:00 的 Fuqua 硕士说明会：花钱不多，但占掉下午。 */
    private static EventDefinition fuqua() {
        EventDefinition e = new EventDefinition("E_OPT_FUQUA", "Fuqua 硕士项目说明会",
                "15:00，CCT E1011。招生主任会讲一年制硕士项目，去听要 RSVP，大概一个半小时。",
                EventDefinition.SCHEDULED);
        Option go = new Option("GO", "去听（1.5 小时）");
        go.outcome(new Outcome("NORMAL", 100, "听完了，你对毕业后要不要读硕士有了点想法。", 90)
                .change("life", 6).change("stress", -4).change("energy", -6));
        Option skip = new Option("SKIP", "不去了，先把 Project 写完");
        skip.outcome(new Outcome("NORMAL", 100, "你留在自习室，继续写代码。", 0));
        e.option(go);
        e.option(skip);
        return e;
    }

    /** 周四 19:30 的 4Tones 音乐剧：一天辛苦之后的奖励。 */
    private static EventDefinition musical() {
        EventDefinition e = new EventDefinition("E_OPT_MUSICAL", "4Tones 音乐剧",
                "19:30，CCTE Theater，《The 25th Annual Putnam County Spelling Bee》。票已经买好了。",
                EventDefinition.SCHEDULED);
        Option go = new Option("GO", "去看（约 ¥80，2 小时）");
        go.require(Condition.num("stat.money", Condition.GTE, 80));
        go.outcome(new Outcome("NORMAL", 100, "笑了两个小时，这一周的疲惫消掉了一半。", 120)
                .change("money", -80).change("life", 20).change("stress", -12).change("energy", -8));
        Option skip = new Option("SKIP", "不去了，回宿舍躺着");
        skip.outcome(new Outcome("NORMAL", 100, "你回宿舍躺下，什么也不想做。", 0)
                .change("life", 2).change("energy", 3));
        e.option(go);
        e.option(skip);
        return e;
    }

    // =====================================================================
    //  具体事件 4：随机事件
    // =====================================================================

    /** 刷 B 站：不增加任何任务进度，纯粹吃掉时间（设计文档 §8.6）。 */
    private static EventDefinition bilibili() {
        EventDefinition e = new EventDefinition("E_RANDOM_BILIBILI", "不小心刷了会儿 B 站",
                "不知道什么时候手机已经出现在手上，等你反应过来，已经刷了好久。",
                EventDefinition.RANDOM);
        e.weight(20, EventDefinition.MOD_NONE).cooldown(120);
        Option go = new Option("CONTINUE", "继续");
        go.outcome(new Outcome("SHORT", 50, "一个小时就这样过去了。", 60)
                .change("life", 3).change("stress", -3).change("energy", -4));
        go.outcome(new Outcome("LONG", 35, "回过神来已经两个小时了。", 120)
                .change("life", 5).change("stress", -4).change("energy", -8));
        go.outcome(new Outcome("OVER", 15, "一不小心刷了三个小时。", 180)
                .change("life", 5).change("stress", 3).change("energy", -12));
        e.option(go);
        return e;
    }

    /** 高压崩溃：压力 >= 80 才有资格出现；韧性越低权重越高；冷却 6 小时防止连环崩。 */
    private static EventDefinition stressCollapse() {
        EventDefinition e = new EventDefinition("E_STRESS_COLLAPSE", "彻底崩溃了",
                "看着 Todo List 上还没做完的事，你突然觉得什么都做不下去了。",
                EventDefinition.RANDOM);
        e.require(Condition.num("stat.stress", Condition.GTE, 80));
        e.weight(40, EventDefinition.MOD_LOW_RESILIENCE).cooldown(360);
        Option go = new Option("CONTINUE", "继续");
        go.outcome(new Outcome("COLLAPSE", 100, "两个小时过去了，你还是没做完原来的事情。", 120)
                .mode(Outcome.PRORATE)
                .change("stress", -15).change("energy", -30)
                .change("life", -25).change("health", -15));
        e.option(go);
        return e;
    }

    /** 社团免费晚餐：社团活跃度越高越容易抽到；拒绝不消耗时间。 */
    private static EventDefinition clubFreeDinner() {
        EventDefinition e = new EventDefinition("E_CLUB_FREE_DINNER", "社团有免费晚餐！",
                "社团群里有人说今天有活动，结束后还提供免费晚餐。你手头还有事情没做完。",
                EventDefinition.RANDOM);
        e.require(Condition.bool("role.club", Condition.EQ, true));
        e.require(Condition.num("minuteOfDay", Condition.GTE, 1020)); // 17:00 以后
        e.require(Condition.num("minuteOfDay", Condition.LTE, 1200)); // 20:00 以前
        e.weight(10, EventDefinition.MOD_CLUB_ACTIVITY).once();

        Option join = new Option("JOIN", "参加活动");
        join.outcome(new Outcome("NORMAL", 100, "吃到了免费晚餐，还和朋友聊了很久。", 120)
                .change("stress", -10).change("energy", -5).change("life", 15).change("health", 3));
        Option decline = new Option("DECLINE", "不参加");
        decline.outcome(new Outcome("NORMAL", 100, "你决定先处理自己的事情。", 0));
        e.option(join);
        e.option(decline);
        return e;
    }

    /** 朋友约饭：另一个“机会类”随机事件，接受要花钱和时间。 */
    private static EventDefinition friendDinner() {
        EventDefinition e = new EventDefinition("E_FRIEND_DINNER", "朋友问你要不要出去吃饭",
                "朋友发来消息：“晚上一起吃饭吗？好久没见了。”",
                EventDefinition.RANDOM);
        e.require(Condition.num("minuteOfDay", Condition.GTE, 1020));
        e.require(Condition.num("minuteOfDay", Condition.LTE, 1260));
        e.weight(12, EventDefinition.MOD_NONE).once();

        Option go = new Option("GO", "去（约 ¥45）");
        go.require(Condition.num("stat.money", Condition.GTE, 45));
        go.outcome(new Outcome("NORMAL", 100, "吃了顿好的，聊了不少事情。", 120)
                .change("money", -45).change("life", 15).change("stress", -10).change("energy", -8));
        Option no = new Option("NO", "不去，先把手上的事做完");
        no.outcome(new Outcome("NORMAL", 100, "你回了一句“下次吧”，然后继续做自己的事。", 0)
                .change("stress", 2));
        e.option(go);
        e.option(no);
        return e;
    }

    /** 共享 AI 额度被拼车的人用光：对应设计文档里的真实校园细节。 */
    private static EventDefinition aiQuota() {
        EventDefinition e = new EventDefinition("E_AI_QUOTA", "共享的 AI 额度用完了",
                "你正准备让 AI 帮你看看这段代码，界面上弹出一行字：额度已用尽。",
                EventDefinition.RANDOM);
        e.require(Condition.bool("task.T_CS201_PROJECT.canWork", Condition.EQ, true));
        e.weight(14, EventDefinition.MOD_NONE).cooldown(180);

        Option self = new Option("SELF", "自己硬写");
        self.outcome(new Outcome("NORMAL", 100, "你查了半天文档，最后还是自己把这段写出来了。", 60)
                .mode(Outcome.PRORATE).change("energy", -12).change("stress", 8)
                .progress("T_CS201_PROJECT", 6));
        Option wait = new Option("WAIT", "先放着，等会儿再说");
        wait.outcome(new Outcome("NORMAL", 100, "你合上电脑，去楼下走了一圈。", 30)
                .change("energy", -2).change("stress", 3).change("life", 2));
        e.option(self);
        e.option(wait);
        return e;
    }

    /** 精力太低时不小心睡着（LOW_ENERGY 修正：精力 < 30 权重 ×6）。 */
    private static EventDefinition dozeOff() {
        EventDefinition e = new EventDefinition("E_DOZE_OFF", "不小心睡着了",
                "你原本只想趴一会儿，结果眼睛一闭就睡过去了。",
                EventDefinition.RANDOM);
        e.weight(15, EventDefinition.MOD_LOW_ENERGY).cooldown(240);
        Option go = new Option("CONTINUE", "继续");
        go.outcome(new Outcome("NORMAL", 100, "醒来的时候天已经黑了一点。", 180)
                .mode(Outcome.PER_HOUR).change("energy", 10).change("stress", -2).change("health", 1));
        e.option(go);
        return e;
    }

    /** 组员不配合：设计文档里明确要保留的真实情况。 */
    private static EventDefinition groupMateMissing() {
        EventDefinition e = new EventDefinition("E_GROUP_MATE_MISSING", "组员没来",
                "说好这个时间一起对进度，结果群里只有你一个人在线。",
                EventDefinition.RANDOM);
        e.require(Condition.bool("task.T_GCH_DAY1.canWork", Condition.EQ, true));
        e.weight(12, EventDefinition.MOD_NONE).once();

        Option doIt = new Option("DO_IT", "自己先把能做的做了");
        doIt.outcome(new Outcome("NORMAL", 100, "你一个人做完了本来两个人的活。", 90)
                .mode(Outcome.PRORATE).change("energy", -18).change("stress", 12)
                .progress("T_GCH_DAY1", 12).quality("T_GCH_DAY1", 4));
        Option wait = new Option("WAIT", "在群里催一催，等他们");
        wait.outcome(new Outcome("NORMAL", 100, "等到最后也没人回，时间就这么没了。", 60)
                .change("stress", 8).change("energy", -4));
        e.option(doIt);
        e.option(wait);
        return e;
    }
}
