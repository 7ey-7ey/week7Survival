DKU Campus Life — Week 7 Survival Trial（sfq 精简版 v2.0）
COMPSCI 201 Fall 2026 (Session 2) Final Group Project
Group members: Arric Shi / Tianqi Yin / Minghua Su

==========================================================
一、这个分支是什么
==========================================================
sfq 分支是 Arric（sfq）整理的 v2.0 精简版：
- 以 v1.0 的实现为底，按 v0.6 设计文档（01 总纲 / 02 规则 / 03 内容模板）重写；
- 删除地图、地点、立绘、美术生成器、测试脚手架；
- 核心代码约 2,100 行（含空行共约 2,400 行），文件 23 个；
- 玩法与规则与 v0.6 一致：六项数值、五项属性、四种身份、七天日程、
  Event → Option → Outcome、20% 随机门控、任务进度/质量与 DDL 冻结快照。

==========================================================
二、怎么运行（Windows，最省事的方式）
==========================================================
双击 运行游戏.bat，或在命令行执行：

    java -jar Week7SurvivalTrial.jar

需要 Java（JDK/JRE 8 或以上；本版用 JDK 21 编译，未使用新语法）。

==========================================================
三、从源码编译并运行
==========================================================
    javac -encoding UTF-8 -d build (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
    java -cp build week7.App

或使用 IDE 打开本文件夹（保留 Week7SurvivalTrial.iml）。

==========================================================
四、代码结构（src/week7）
==========================================================
App.java                    入口
model/                      数据：Attributes、Stats、Condition、Outcome、Option、
                            Event、Task、ScheduleEntry、Background、GameState
engine/Rules.java           条件判断、修正系数、概率表、加权抽取
engine/GameEngine.java      主循环、事件加载、结算、结束
content/Events.java         36 个事件（任务/行动/日程/随机）
content/Tasks.java          10 个任务模板
content/Schedule.java       18 条日程
content/Backgrounds.java    15 条开局背景
ui/                         MainFrame、MenuPanel、SetupPanel、GamePanel、
                            EndingPanel、UI

==========================================================
五、规则要点（与 v0.6 设计文档对应）
==========================================================
- 时间：12/4 00:00 起算的分钟；第 7 天 24:00 结束（10080）。
- 自由节点先处理到期日程，再按 20% 判定随机事件，否则进入自由行动。
- 选项结果：ON_COMPLETE / PRORATE / PER_HOUR 三种结算；
  行动被固定日程或 DDL 截断时按实际时间打折。
- 任务：进度 + 质量；两项都 100 才 READY；DDL 冻结提交快照；
  展示读取 Project 快照与 Presentation 准备的较小值（暂定）。
- 任务表现概率表：progress<100 → 15/35/50；quality≥80 → 85/12/3；
  50≤quality<80 → 50/35/15；quality<50 → 20/35/45。
- 条件路径：stat.* / attribute.* / role.* / flag.* / task.<id>.<prop>。
- 零耗时事件（拒绝/通知）回到同一节点，不重新抽随机事件。

==========================================================
六、暂缓
==========================================================
- Ending 文案与评分公式：结算页只显示最终数值、任务状态与关键结果。
- 算法自动游玩 / 人机对比：未实现。
- 可选活动只保留书展、Fuqua、4Tones；Exam Jam 与游泳冲突，未加入。
- HW6、体测背景未加入（设计文档标为可选）。
