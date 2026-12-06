package week7.content;

import week7.model.Condition;
import week7.model.Event;
import week7.model.Option;
import week7.model.Outcome;
import week7.model.Task;

import java.util.ArrayList;

/** 事件内容库：任务、常驻行动、固定日程、随机事件，共 36 个。 */
public class Events {

    public static ArrayList<Event> all() {
        ArrayList<Event> l = new ArrayList<Event>();

        // 一、任务工作事件（点 Todo 进入）
        l.add(projectWork());
        l.add(work("E_CS201_REVIEW_WORK", "T_CS201_REVIEW", "复习 CS201",
                "你把课件翻到 AVL 树和 Hash Table 那几页，准备把这一周的内容补起来。", "STEM", 18, 12, 8, 22));
        l.add(work("E_CS201_PRE_WORK", "T_CS201_PRE", "准备 Final Presentation",
                "你打开演示文稿，开始想 5 分钟该怎么讲你们的小组项目。", "STEM", 20, 14, 10, 24));
        l.add(work("E_GCH_DAY1_WORK", "T_GCH_DAY1", "准备 Simulation Day 1",
                "你翻出 AZ-33 汉坦病毒的情景材料，开始整理研究展示要用的幻灯片和注释书目。", "HUMANITIES", 20, 14, 10, 22));
        l.add(work("E_GCH_DAY2_WORK", "T_GCH_DAY2", "准备 Simulation Day 2",
                "Day 2 要选政策选项并互相质询，你开始给每个选项写支持与反对的理由。", "HUMANITIES", 20, 14, 10, 22));
        l.add(work("E_GCH_DAY3_WORK", "T_GCH_DAY3", "准备 Simulation Day 3",
                "Day 3 是开放论坛加投票，你把联盟的底线和可以让步的空间写成小卡片。", "HUMANITIES", 18, 12, 8, 20));
        l.add(work("E_TA_WORK", "T_TA_RECITATION", "准备 STATS102 Recitation",
                "你要在 Recitation 上讲一遍这次作业的思路，得先把题都做一遍。", "STEM", 20, 14, 10, 24));
        l.add(work("E_CLUB_WORK", "T_CLUB_WORK", "处理社团这周的事务",
                "社团群里堆了十几条消息：场地、报销、海报，都等着你回。", "HUMANITIES", 20, 12, 8, 20));
        l.add(work("E_RESEARCH_WORK", "T_RESEARCH", "推进科研工作",
                "你打开那篇 30 页的论文，准备把方法和实验部分读完并写成笔记。", "STEM", 18, 16, 10, 24));
        l.add(work("E_COMPETITION_WORK", "T_COMPETITION", "准备商赛材料",
                "案例正文有二十多页，你要在明天之前把分析框架和 PPT 搭出来。", "HUMANITIES", 20, 14, 10, 22));

        // 二、常驻自由行动
        l.add(sleep());
        l.add(rest());
        l.add(walk());
        l.add(fun());
        l.add(social());

        // 三、固定日程
        l.add(lecture());
        l.add(cs201Quiz());
        l.add(submit("E_GCH_DAY1_SUBMIT", "Simulation Day 1 提交截止", "09:00，幻灯片必须已经上传。", "T_GCH_DAY1"));
        l.add(gchPresent("E_GCH_DAY1_PRESENTATION", "Simulation Day 1 · 研究展示", "T_GCH_DAY1", "T_GCH_DAY2", "gchDay1Result", 20, 15));
        l.add(submit("E_GCH_DAY2_SUBMIT", "Simulation Day 2 提交截止", "09:00，Day 2 的幻灯片要交了。", "T_GCH_DAY2"));
        l.add(gchPresent("E_GCH_DAY2_PRESENTATION", "Simulation Day 2 · 论证展示", "T_GCH_DAY2", "T_GCH_DAY3", "gchDay2Result", 25, 20));
        l.add(gchForum());
        l.add(projectSubmit());
        l.add(finalPresentation());
        l.add(taRecitation());
        l.add(swim());
        l.add(bookFair());
        l.add(fuqua());
        l.add(musical());

        // 四、随机事件
        l.add(bilibili());
        l.add(collapse());
        l.add(clubDinner());
        l.add(friendDinner());
        l.add(aiQuota());
        l.add(dozeOff());
        l.add(groupMate());
        return l;
    }

    // ---------------------------------------------------------------- 工具

    private static Outcome workOut(String id, int prob, String text, String task, String ability,
                                   int progress, int quality, int stress, int energy) {
        Outcome o = new Outcome(id, prob, text, 60);
        o.mode(Outcome.PRORATE);
        if (progress != 0) o.pg(task, progress);
        if (quality != 0) o.ql(task, quality);
        if (stress != 0) o.ch("stress", stress);
        if (energy != 0) o.ch("energy", energy);
        o.mod("ENERGY").mod("RESILIENCE");
        if (ability != null) o.mod(ability);
        return o;
    }

    /** 两选项工作事件：先推进度 / 先打磨质量。 */
    private static Event work(String eventId, String taskId, String title, String intro,
                              String ability, int fastP, int fastQ, int polishP, int polishQ) {
        Event e = new Event(eventId, title, intro, Event.TASK);
        e.req(Condition.bool("task." + taskId + ".canWork", Condition.EQ, true));

        Option fast = new Option("FAST", "先推进度，把东西做出来");
        fast.out(workOut("NORMAL", 78, "进展比想象中顺利，你把一大块内容做掉了。", taskId, ability, fastP, fastQ / 2, 5, -10));
        fast.out(workOut("DIFFICULT", 15, "卡在一个没预料到的问题上，做得很慢。", taskId, ability, fastP / 2, fastQ / 3, 8, -12));
        fast.out(workOut("LUCKY", 7, "意外地顺手，进度一下子往前跳了一截。", taskId, ability, fastP * 3 / 2, fastQ, 2, -8));

        Option polish = new Option("POLISH", "先打磨质量，把已经做完的部分做扎实");
        polish.out(workOut("NORMAL", 88, "你回头检查了一遍，补掉不少细节上的漏洞。", taskId, ability, polishP, polishQ, 4, -8));
        polish.out(workOut("BUG", 12, "检查时发现一个藏得很深的问题，改起来很费劲。", taskId, ability, polishP / 2, polishQ / 2, 8, -12));

        e.opt(fast).opt(polish);
        return e;
    }

    private static Event projectWork() {
        Event e = new Event("E_CS201_PROJECT_WORK", "继续准备 Final Project",
                "你打开 IDE，准备继续开发小组项目。距离周三 23:50 的截止越来越近了。", Event.TASK);
        e.req(Condition.bool("task.T_CS201_PROJECT.canWork", Condition.EQ, true));

        Option fast = new Option("FAST", "尽快完成剩余工作");
        fast.out(workOut("NORMAL", 80, "顺利完成一部分功能。", "T_CS201_PROJECT", "STEM", 20, 8, 5, -10));
        fast.out(workOut("DIFFICULT", 15, "这部分代码比预想中难写。", "T_CS201_PROJECT", "STEM", 10, 4, 9, -12));
        fast.out(workOut("LUCKY", 5, "组员刚好解决了一个关键问题。", "T_CS201_PROJECT", "STEM", 30, 12, 2, -8));

        Option polish = new Option("POLISH", "仔细检查并完善代码");
        polish.out(workOut("NORMAL", 90, "你测试了程序并修复了不少问题。", "T_CS201_PROJECT", "STEM", 8, 20, 4, -8));
        polish.out(workOut("BUG", 10, "发现了一个很难解决的隐藏 Bug。", "T_CS201_PROJECT", "STEM", 4, 10, 8, -12));

        e.opt(fast).opt(polish);
        return e;
    }

    // ---------------------------------------------------------------- 常驻行动

    private static Event sleep() {
        Event e = new Event("E_ACTION_SLEEP", "睡觉", "你决定暂时放下手头的事情，好好睡一觉。闹钟已经设好了。", Event.ACTION);
        Option o = new Option("SLEEP", "睡觉");
        o.out(new Outcome("SHORT", 20, "你睡了一会儿就醒了。", 240).mode(Outcome.PER_HOUR)
                .ch("energy", 10).ch("stress", -2).ch("health", 1));
        o.out(new Outcome("NORMAL", 60, "你睡了一个比较完整的觉。", 480).mode(Outcome.PER_HOUR)
                .ch("energy", 10).ch("stress", -2).ch("health", 1));
        o.out(new Outcome("LONG", 20, "不知不觉睡了很久。", 660).mode(Outcome.PER_HOUR)
                .ch("energy", 10).ch("stress", -2).ch("health", 1));
        e.opt(o);
        return e;
    }

    private static Event rest() {
        Event e = new Event("E_ACTION_REST", "短休息", "你决定先不学习，靠着椅背闭眼休息一个小时。", Event.ACTION);
        e.opt(new Option("REST", "休息一小时").out(new Outcome("NORMAL", 100, "休息了一会儿，脑子清楚多了。", 60)
                .ch("energy", 8).ch("stress", -6).ch("life", 3)));
        return e;
    }

    private static Event walk() {
        Event e = new Event("E_ACTION_WALK", "出去走走", "你合上电脑，在校园里绕一圈。外面有点冷，但空气很清醒。", Event.ACTION);
        e.opt(new Option("WALK", "走半个小时").out(new Outcome("NORMAL", 100, "走完回来，脑子清楚了不少。", 30)
                .ch("energy", 4).ch("stress", -5).ch("health", 3).ch("life", 4)));
        return e;
    }

    private static Event fun() {
        Event e = new Event("E_ACTION_FUN", "娱乐一下", "你打开游戏／视频，准备放松一会儿。", Event.ACTION);
        Option o = new Option("FUN", "放松一个半小时（约 ¥40）").req(Condition.num("stat.money", Condition.GTE, 40));
        o.out(new Outcome("NORMAL", 60, "玩得挺开心，压力小了一些。", 90)
                .ch("money", -40).ch("stress", -12).ch("life", 10).ch("energy", -5));
        o.out(new Outcome("OVER", 40, "不知不觉就多玩了一会儿。", 150)
                .ch("money", -40).ch("stress", -10).ch("life", 12).ch("energy", -10));
        e.opt(o);
        return e;
    }

    private static Event social() {
        Event e = new Event("E_ACTION_SOCIAL", "和朋友出去坐坐", "朋友说好久没见了，问你要不要出去坐一坐。", Event.ACTION);
        Option o = new Option("GO", "出去（约 ¥60）").req(Condition.num("stat.money", Condition.GTE, 60));
        o.out(new Outcome("NORMAL", 100, "聊了两个小时，心情明显好了。", 120)
                .ch("money", -60).ch("stress", -10).ch("life", 15).ch("energy", -8));
        e.opt(o);
        return e;
    }

    // ---------------------------------------------------------------- 固定日程

    private static Event lecture() {
        Event e = new Event("E_CS201_LECTURE", "CS201 Lecture",
                "13:15，CS201 的讲座开始了。今天讲 Map 和 Hash Table，还有期末复习的提示。", Event.SCHEDULED);

        Option listen = new Option("LISTEN", "认真听课，顺便补复习");
        Outcome normal = new Outcome("NORMAL", 100, "你跟着老师的思路把 Map 的实现过了一遍，也顺手记下了要复习的地方。", 75);
        normal.ch("academic", 5).ch("energy", -12).ch("stress", 2);
        normal.add("T_CS201_REVIEW", 0, 0).pg("T_CS201_REVIEW", -6).ql("T_CS201_REVIEW", -4);
        listen.out(normal);

        Option quiz = new Option("QUIZ", "主动回答老师的问题（可能被追问）");
        quiz.perf("T_CS201_REVIEW").req(Condition.text("flag.quizDone", Condition.EQ, "false"));
        quiz.out(new Outcome("GOOD", 0, "你答得很顺，老师还夸了一句“这个知识点很扎实”。", 75)
                .ch("academic", 10).ch("stress", -8).ch("energy", -15)
                .add("T_CS201_REVIEW", 0, 0).fl("quizDone", "true"));
        quiz.out(new Outcome("NORMAL", 0, "你答出来一半，剩下靠老师提示。", 75)
                .ch("academic", 3).ch("stress", 3).ch("energy", -15)
                .add("T_CS201_REVIEW", 0, 0).fl("quizDone", "true"));
        quiz.out(new Outcome("POOR", 0, "你卡在那里，全班安静了三秒钟。这个知识点你确实没复习到。", 75)
                .ch("academic", -6).ch("stress", 14).ch("energy", -18)
                .add("T_CS201_REVIEW", 0, 0).fl("quizDone", "true"));

        Option slack = new Option("SLACK", "低头刷手机，课后再自己看");
        slack.out(new Outcome("NORMAL", 100, "你时不时抬头看一眼，剩下的时间都在看手机。", 75)
                .ch("academic", -3).ch("energy", -4).ch("life", 5).ch("stress", -3));

        e.opt(listen).opt(quiz).opt(slack);
        return e;
    }

    /** 随堂 Quiz：日期由引擎在周二~周四里随机挑一天，玩家事先不知道。 */
    private static Event cs201Quiz() {
        Event e = new Event("E_CS201_QUIZ", "CS201 随堂 Quiz",
                "临下课前，老师说：“我们做一个小测，看看大家这段时间掌握得怎么样。”你事先并不知道会有这一出。", Event.SCHEDULED);
        Option o = new Option("TAKE", "开始答题").perf("T_CS201_REVIEW");
        o.out(new Outcome("GOOD", 0, "题目正好都是你复习过的，写得很顺。", 30)
                .ch("academic", 10).ch("stress", -6).ch("energy", -8).fl("quizResult", "GOOD"));
        o.out(new Outcome("NORMAL", 0, "大部分题目会做，最后一道只能空着。", 30)
                .ch("academic", 3).ch("stress", 3).ch("energy", -8).fl("quizResult", "NORMAL"));
        o.out(new Outcome("POOR", 0, "你盯着题目看了很久，连第一题都不确定。", 30)
                .ch("academic", -8).ch("stress", 12).ch("energy", -8).fl("quizResult", "POOR"));
        e.opt(o);
        return e;
    }

    private static Event submit(String id, String name, String text, String taskId) {
        Event e = new Event(id, name, text, Event.SCHEDULED);
        e.opt(new Option("CONTINUE", "提交").out(new Outcome("SUBMITTED", 100, "材料已提交，准备情况已记录。", 0).frz(taskId)));
        return e;
    }

    private static Event gchPresent(String id, String name, String taskId, String nextTask,
                                    String flag, int nextP, int nextQ) {
        Event e = new Event(id, name, "轮到你们小组展示，并回答老师的问题。", Event.SCHEDULED);
        Option o = new Option("PRESENT", "开始展示").perf(taskId);
        o.out(new Outcome("GOOD", 0, "准备充分，展示和问答都很顺利，老师点了点头。", 75)
                .ch("academic", 12).ch("stress", -10).ch("energy", -15)
                .cls(taskId).add(nextTask, nextP, nextQ).fl(flag, "GOOD"));
        o.out(new Outcome("NORMAL", 0, "展示基本完成，但有些论证还需要补。", 75)
                .ch("academic", 5).ch("stress", 3).ch("energy", -15)
                .cls(taskId).add(nextTask, nextP / 2, nextQ / 3).fl(flag, "NORMAL"));
        o.out(new Outcome("POOR", 0, "资料准备不足，老师指出了好几个问题。下一阶段得从头补。", 75)
                .ch("academic", -8).ch("stress", 15).ch("energy", -20)
                .cls(taskId).add(nextTask, 0, 0).fl(flag, "POOR"));
        e.opt(o);
        return e;
    }

    private static Event gchForum() {
        Event e = new Event("E_GCH_DAY3_FORUM", "Simulation Day 3 · 开放论坛与投票",
                "最后一天是开放论坛，所有联盟要一起投出最终方案。", Event.SCHEDULED);
        Option o = new Option("PRESENT", "进入论坛").perf("T_GCH_DAY3");
        o.out(new Outcome("GOOD", 0, "你在论坛上把各方拉到了同一个方案上，投票顺利通过。", 75)
                .ch("academic", 12).ch("stress", -12).ch("life", 8).ch("energy", -15)
                .cls("T_GCH_DAY3").fl("gchDay3Result", "GOOD"));
        o.out(new Outcome("NORMAL", 0, "投票通过了，但过程很混乱，你只想快点结束。", 75)
                .ch("academic", 5).ch("stress", 2).ch("energy", -15)
                .cls("T_GCH_DAY3").fl("gchDay3Result", "NORMAL"));
        o.out(new Outcome("POOR", 0, "论坛没能形成共识，最后是老师出来收场的。", 75)
                .ch("academic", -6).ch("stress", 12).ch("energy", -18)
                .cls("T_GCH_DAY3").fl("gchDay3Result", "POOR"));
        e.opt(o);
        return e;
    }

    private static Event projectSubmit() {
        Event e = new Event("E_CS201_PROJECT_SUBMIT", "CS201 Final Project 提交截止",
                "23:50，Canvas 上出现了提交入口。你把 ZIP、视频和报告一起传了上去。", Event.SCHEDULED);
        e.opt(new Option("CONTINUE", "提交").out(new Outcome("SUBMITTED", 100,
                "作品和报告已经提交，接下来只剩周四的展示了。", 0)
                .frz("T_CS201_PROJECT").add("T_CS201_PRE", 0, 0).fl("projectSubmitted", "true")));
        return e;
    }

    private static Event finalPresentation() {
        Event e = new Event("E_CS201_FINAL_PRE", "CS201 Final Presentation",
                "16:15，Lab2。你们组上场，5 分钟展示加 2 分钟问答。", Event.SCHEDULED);
        Option o = new Option("PRESENT", "上场展示").perf("T_CS201_PRE");
        o.out(new Outcome("GOOD", 0, "讲得清楚，Live demo 也没翻车，老师问的两个问题你都接住了。", 75)
                .ch("academic", 15).ch("stress", -12).ch("energy", -15).cls("T_CS201_PRE").fl("presentResult", "GOOD"));
        o.out(new Outcome("NORMAL", 0, "内容讲完了，但时间没控制好，问答有点仓促。", 75)
                .ch("academic", 6).ch("stress", 2).ch("energy", -15).cls("T_CS201_PRE").fl("presentResult", "NORMAL"));
        o.out(new Outcome("POOR", 0, "演示中途程序卡住了，你只能硬着头皮讲代码。", 75)
                .ch("academic", -8).ch("stress", 16).ch("energy", -20).cls("T_CS201_PRE").fl("presentResult", "POOR"));
        e.opt(o);
        return e;
    }

    private static Event taRecitation() {
        Event e = new Event("E_TA_RECITATION", "STATS102 Recitation",
                "18:00，你要给本科生讲这次作业的思路。教室里坐了二十来个人。", Event.SCHEDULED);
        Option o = new Option("TEACH", "开始讲").perf("T_TA_RECITATION");
        o.out(new Outcome("GOOD", 0, "讲得很清楚，还有人下课来问你问题。", 75)
                .ch("academic", 8).ch("stress", -8).ch("energy", -15).ch("money", 200).cls("T_TA_RECITATION"));
        o.out(new Outcome("NORMAL", 0, "顺利讲完，节奏有点赶。", 75)
                .ch("academic", 4).ch("stress", 2).ch("energy", -15).ch("money", 200).cls("T_TA_RECITATION"));
        o.out(new Outcome("POOR", 0, "第三题你自己也讲得含糊，场面有点尴尬。", 75)
                .ch("academic", -3).ch("stress", 12).ch("energy", -18).ch("money", 200).cls("T_TA_RECITATION"));
        e.opt(o);
        return e;
    }

    private static Event swim() {
        Event e = new Event("E_SWIM", "游泳课", "18:00，游泳课。外面已经很冷了，但你还是得下水。", Event.SCHEDULED);
        e.opt(new Option("SWIM", "认真游完").out(new Outcome("NORMAL", 100, "游完之后整个人轻松了不少。", 75)
                .ch("energy", -10).ch("health", 8).ch("life", 5).ch("stress", -6)));
        e.opt(new Option("SLACK", "在浅水区划水").out(new Outcome("NORMAL", 100, "你只游了两圈，剩下的时间在池边泡着。", 75)
                .ch("energy", -2).ch("health", 2).ch("life", 3).ch("stress", -2)));
        return e;
    }

    private static Event bookFair() {
        Event e = new Event("E_OPT_BOOKFAIR", "不熟艺术书展",
                "朋友圈里全是书展的照片。去上海要花掉大半天，但好像挺值得。", Event.SCHEDULED);
        e.opt(new Option("GO", "去（约 ¥120，半天）").req(Condition.num("stat.money", Condition.GTE, 120))
                .out(new Outcome("NORMAL", 100, "看了很多独立出版物，还买了两本小册子。", 300)
                        .ch("money", -120).ch("life", 18).ch("stress", -8).ch("energy", -15)));
        e.opt(new Option("SKIP", "不去了，留在学校").out(new Outcome("NORMAL", 100, "你留在宿舍，把这一周的事情理了理。", 0)
                .ch("stress", 2)));
        return e;
    }

    private static Event fuqua() {
        Event e = new Event("E_OPT_FUQUA", "Fuqua 硕士项目说明会",
                "15:00，CCT E1011。招生主任会讲一年制硕士项目，大概一个半小时。", Event.SCHEDULED);
        e.opt(new Option("GO", "去听（1.5 小时）").out(new Outcome("NORMAL", 100, "听完了，你对毕业后要不要读硕士有了点想法。", 90)
                .ch("life", 6).ch("stress", -4).ch("energy", -6)));
        e.opt(new Option("SKIP", "不去了，先把 Project 写完").out(new Outcome("NORMAL", 100, "你留在自习室，继续写代码。", 0)));
        return e;
    }

    private static Event musical() {
        Event e = new Event("E_OPT_MUSICAL", "4Tones 音乐剧",
                "19:30，CCTE Theater，《The 25th Annual Putnam County Spelling Bee》。", Event.SCHEDULED);
        e.opt(new Option("GO", "去看（约 ¥80，2 小时）").req(Condition.num("stat.money", Condition.GTE, 80))
                .out(new Outcome("NORMAL", 100, "笑了两个小时，这一周的疲惫消掉了一半。", 120)
                        .ch("money", -80).ch("life", 20).ch("stress", -12).ch("energy", -8)));
        e.opt(new Option("SKIP", "不去了，回宿舍躺着").out(new Outcome("NORMAL", 100, "你回宿舍躺下，什么也不想做。", 0)
                .ch("life", 2).ch("energy", 3)));
        return e;
    }

    // ---------------------------------------------------------------- 随机事件

    private static Event bilibili() {
        Event e = new Event("E_RANDOM_BILIBILI", "不小心刷了会儿 B 站",
                "不知道什么时候手机已经出现在手上，等你反应过来，已经刷了好久。", Event.RANDOM);
        e.w(20, Event.MOD_NONE).cd(120);
        Option o = new Option("CONTINUE", "继续");
        o.out(new Outcome("SHORT", 50, "一个小时就这样过去了。", 60).ch("life", 3).ch("stress", -3).ch("energy", -4));
        o.out(new Outcome("LONG", 35, "回过神来已经两个小时了。", 120).ch("life", 5).ch("stress", -4).ch("energy", -8));
        o.out(new Outcome("OVER", 15, "一不小心刷了三个小时。", 180).ch("life", 5).ch("stress", 3).ch("energy", -12));
        e.opt(o);
        return e;
    }

    private static Event collapse() {
        Event e = new Event("E_STRESS_COLLAPSE", "彻底崩溃了",
                "看着 Todo List 上还没做完的事，你突然觉得什么都做不下去了。", Event.RANDOM);
        e.req(Condition.num("stat.stress", Condition.GTE, 80)).w(40, Event.MOD_RESILIENCE).cd(360);
        e.opt(new Option("CONTINUE", "继续").out(new Outcome("COLLAPSE", 100, "两个小时过去了，你还是没做完原来的事情。", 120)
                .mode(Outcome.PRORATE).ch("stress", -15).ch("energy", -30).ch("life", -25).ch("health", -15)));
        return e;
    }

    private static Event clubDinner() {
        Event e = new Event("E_CLUB_FREE_DINNER", "社团有免费晚餐！",
                "社团群里有人说今天有活动，结束后还提供免费晚餐。你手头还有事情没做完。", Event.RANDOM);
        e.req(Condition.bool("role.club", Condition.EQ, true))
                .req(Condition.num("minuteOfDay", Condition.GTE, 1020))
                .req(Condition.num("minuteOfDay", Condition.LTE, 1200))
                .w(10, Event.MOD_CLUB).once();
        e.opt(new Option("JOIN", "参加活动").out(new Outcome("NORMAL", 100, "吃到了免费晚餐，还和朋友聊了很久。", 120)
                .ch("stress", -10).ch("energy", -5).ch("life", 15).ch("health", 3)));
        e.opt(new Option("DECLINE", "不参加").out(new Outcome("NORMAL", 100, "你决定先处理自己的事情。", 0)));
        return e;
    }

    private static Event friendDinner() {
        Event e = new Event("E_FRIEND_DINNER", "朋友问你要不要出去吃饭",
                "朋友发来消息：“晚上一起吃饭吗？好久没见了。”", Event.RANDOM);
        e.req(Condition.num("minuteOfDay", Condition.GTE, 1020))
                .req(Condition.num("minuteOfDay", Condition.LTE, 1260)).w(12, Event.MOD_NONE).once();
        e.opt(new Option("GO", "去（约 ¥45）").req(Condition.num("stat.money", Condition.GTE, 45))
                .out(new Outcome("NORMAL", 100, "吃了顿好的，聊了不少事情。", 120)
                        .ch("money", -45).ch("life", 15).ch("stress", -10).ch("energy", -8)));
        e.opt(new Option("NO", "不去，先把手上的事做完").out(new Outcome("NORMAL", 100, "你回了一句“下次吧”，然后继续做自己的事。", 0)
                .ch("stress", 2)));
        return e;
    }

    private static Event aiQuota() {
        Event e = new Event("E_AI_QUOTA", "共享的 AI 额度用完了",
                "你正准备让 AI 帮你看看这段代码，界面上弹出一行字：额度已用尽。", Event.RANDOM);
        e.req(Condition.bool("task.T_CS201_PROJECT.canWork", Condition.EQ, true)).w(14, Event.MOD_NONE).cd(180);
        e.opt(new Option("SELF", "自己硬写").out(new Outcome("NORMAL", 100, "你查了半天文档，最后还是自己把这段写出来了。", 60)
                .mode(Outcome.PRORATE).ch("energy", -12).ch("stress", 8).pg("T_CS201_PROJECT", 6)));
        e.opt(new Option("WAIT", "先放着，等会儿再说").out(new Outcome("NORMAL", 100, "你合上电脑，去楼下走了一圈。", 30)
                .ch("energy", -2).ch("stress", 3).ch("life", 2)));
        return e;
    }

    private static Event dozeOff() {
        Event e = new Event("E_DOZE_OFF", "不小心睡着了",
                "你原本只想趴一会儿，结果眼睛一闭就睡过去了。", Event.RANDOM);
        e.w(15, Event.MOD_LOW_ENERGY).cd(240);
        e.opt(new Option("CONTINUE", "继续").out(new Outcome("NORMAL", 100, "醒来的时候天已经黑了一点。", 180)
                .mode(Outcome.PER_HOUR).ch("energy", 10).ch("stress", -2).ch("health", 1)));
        return e;
    }

    private static Event groupMate() {
        Event e = new Event("E_GROUP_MATE_MISSING", "组员没来",
                "说好这个时间一起对进度，结果群里只有你一个人在线。", Event.RANDOM);
        e.req(Condition.bool("task.T_GCH_DAY1.canWork", Condition.EQ, true)).w(12, Event.MOD_NONE).once();
        e.opt(new Option("DO_IT", "自己先把能做的做了").out(new Outcome("NORMAL", 100, "你一个人做完了本来两个人的活。", 90)
                .mode(Outcome.PRORATE).ch("energy", -18).ch("stress", 12).pg("T_GCH_DAY1", 12).ql("T_GCH_DAY1", 4)));
        e.opt(new Option("WAIT", "在群里催一催，等他们").out(new Outcome("NORMAL", 100, "等到最后也没人回，时间就这么没了。", 60)
                .ch("stress", 8).ch("energy", -4)));
        return e;
    }
}
