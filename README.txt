Week 7 Survival Trial  —  Can you survive Week 7 at DKU?
COMPSCI 201 Fall 2026 (Session 2) Final Group Project
Group members: Arric Shi / Tianqi Yin / Minghua Su

==========================================================
一、怎么运行（Windows / macOS / Linux 通用）
==========================================================
在命令行（Windows 用 PowerShell，Mac 用「终端」）里进入本文件夹，执行：

    java -jar Week7SurvivalTrial.jar

需要电脑上装有 Java（JDK/JRE 8 或以上）。程序用 JDK 21 编译，未使用新语法，
用 javac --release 8 也能编译通过，在 Java 8 ~ 25 上都能运行。

检查本机 Java 版本：
    java -version

==========================================================
二、从源码编译并运行
==========================================================
注意必须带 -encoding UTF-8：源码里的中文是 UTF-8 编码，
Windows 默认 GBK 读中文会变乱码，导致编译报错。

【Windows PowerShell】
    javac -encoding UTF-8 -d build (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
    java -cp build week7.App

【macOS / Linux 终端】
    javac -encoding UTF-8 -d build $(find src -name "*.java")
    java -cp build week7.App

重新打包 JAR（各平台相同）：
    jar --create --file Week7SurvivalTrial.jar --main-class week7.App -C build .

如果在 Windows 控制台里看到测试输出是乱码，可以先执行 chcp 65001，
或在 java 后面加 -Dstdout.encoding=UTF-8。

==========================================================
三、自动测试与自动试玩
==========================================================
先按第二节编译到 build/，然后：

【不需要开窗口（纯引擎）】
    java -cp build week7.test.SelfTest       18 项自动验收，结果写到 build/selftest-report.txt
    java -cp build week7.test.AutoPlay 42    用随机种子 42 自动玩完七天并打印结算
    java -cp build week7.test.StressTest     200 局压力测试（检查异常与卡死）

【需要图形界面（会短暂弹出窗口）】
    java -cp build week7.test.UiSmoke        真的点界面上的按钮，从周五一路点到周四结算
    java -cp build week7.test.VisualCheck    检查文字截断、组件被裁、重叠等，写到 build/visual-check.txt
    java -cp build week7.test.LayoutAudit    更细的布局体检（含字号、对比度），写到 build/layout-audit.txt
    java -cp build week7.test.ShotTool       让各页面把自己画成 PNG，存到 out/shot-*.png
    java -cp build week7.test.RealShot       从真实屏幕截图，存到 out/real-*.png
    java -cp build week7.test.DumpTree       把界面组件树（坐标/尺寸/文字）写到 build/tree.txt
    java -cp build week7.test.FontProbe      打印各字号下文字的实际宽度，用来核对布局

==========================================================
四、源码目录
==========================================================
src/week7/App.java                程序入口（main 在这里）
src/week7/model/                  数据层：GameState、Stats、Attributes、Task、
                                  EventDefinition、Option、Outcome、Condition、
                                  ScheduleEntry、Background、TaskInit
src/week7/engine/                 引擎层：GameEngine（核心循环）、ConditionChecker、
                                  Modifier、Pickers、ProbabilityRule（接口）、
                                  FixedRule、PerformanceRule
src/week7/content/                内容层：TaskLibrary、EventLibrary、
                                  ScheduleLibrary、BackgroundLibrary、ContentLibrary
src/week7/ui/                     界面层：MainFrame、SetupPanel、GamePanel、
                                  EndingPanel、StatBar、Theme
src/week7/test/                   测试工具：SelfTest、AutoPlay、StressTest、UiSmoke、
                                  VisualCheck、LayoutAudit、ShotTool、RealShot、
                                  DumpTree、FontProbe

包之间的依赖是单向的：ui -> engine -> model，content -> model。
界面从不直接修改游戏状态，引擎也完全不认识 Swing。

==========================================================
五、游戏怎么玩
==========================================================
1. 主菜单点「开始第七周」
2. 人物初始化：分配五项属性（每项 1-5，总计不超过 17 点），选择身份
   （STATS102 TA / 科研成员 / 社团干部 / 竞赛成员 / 无职务）
3. 游戏主界面：
   - 顶部：第几天几时、下一安排、六项数值（学业/压力/精力/生活/健康/金钱）
   - 左边：Todo List（点任务就去做）和自由行动（睡觉/休息/吃饭/娱乐/社交）
   - 右边：当前事件的文字与选项；做完选择点「继续」
   - 右下角：最近发生
4. 从 12/04 周五早上到 12/10 周四 24:00，时间一到自动结算。
   固定日程（上课、提交截止、展示、游泳、Recitation）会打断正在做的事，
   只结算实际完成的部分。

==========================================================
六、已知限制
==========================================================
- 所有数值是设计文档里的第一版测试参数，用于让游戏能跑通，
  不是真实评分或生理模型；平衡还需要真人试玩后调整。
- 本地材料里 CS201 上课日、Simulation 三天、展示时间各有两种说法，
  游戏统一采用：CS201 周一至周四 13:15、Simulation 周一/三/四 10:00、
  展示按 Lab2 场次 16:15-17:30。

==========================================================
七、最近一次测试记录（2026-12-06，OpenJDK 21 / Linux）
==========================================================
- 编译：javac 0 错误；javac --release 8 也通过
- java -jar Week7SurvivalTrial.jar：正常打开主菜单
- SelfTest：18 / 18 通过
- AutoPlay：种子 42 → 结局一（82 分）；种子 7 → 结局二（76 分）；
  种子 2026 → 结局二（68 分）
- StressTest：200 局，抛异常 0 局，未跑完 0 局，每局 336 ~ 422 步
- UiSmoke：点击 346 次跑到周四 24:00 结算（结局四），通过
- VisualCheck：没有发现视觉问题
- LayoutAudit：只报告了隐藏滚动条按钮尺寸为 0 和 11 号小字，
  不影响使用
