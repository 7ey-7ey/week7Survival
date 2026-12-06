DKU Campus Life — Week 7 Survival Trial
COMPSCI 201 Fall 2026 (Session 2) Final Group Project
Group members: Arric Shi / Tianqi Yin / Minghua Su

==========================================================
一、怎么运行（Windows，最省事的方式）
==========================================================
在命令行里进入本文件夹，执行：

    java -jar Week7SurvivalTrial.jar

需要电脑上装有 Java（JDK/JRE 8 或以上）。程序用 JDK 21 编译，未使用新语法，
在 Java 8 上也能运行。

==========================================================
二、从源码编译并运行
==========================================================
    javac -encoding UTF-8 -d build (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
    java -cp build week7.App

注意必须带 -encoding UTF-8：源码里的中文是 UTF-8 编码，
Windows 默认 GBK 读中文会变乱码，导致编译报错。

重新打包 JAR：
    jar --create --file Week7SurvivalTrial.jar --main-class week7.App -C build .

==========================================================
三、自动测试与自动试玩（不需要开窗口）
==========================================================
    java -cp build week7.test.SelfTest      18 项自动验收，结果写到 build/selftest-report.txt
    java -cp build week7.test.CampusSystemsTest
                                            地图、路线与旅行时间测试
    java -cp build week7.test.AutoPlay 42   用随机种子 42 自动玩完七天并打印结算
    java -cp build week7.test.StressTest    200 局压力测试（检查异常与卡死）
    java -cp build week7.test.UiSmoke       真实点击地图/任务/事件走完整局
    java -cp build week7.test.VisualCheck   检查文字截断、重叠和最小窗口布局
    java -cp build week7.test.LayoutAudit   第二套页面布局检查
    java -cp build week7.test.ShotTool      把各个页面画成 PNG 存到 out/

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
                                  ScheduleLibrary、BackgroundLibrary、ContentLibrary、
                                  LocationLibrary（校园地图坐标与地点活动）
src/week7/ui/                     界面层：MainFrame、SetupPanel、GamePanel、
                                  CampusMapPanel、PlayerSprite、LocationPanel、
                                  GameHUD、AssetLoader、EndingPanel、Theme
src/week7/test/                   测试工具：SelfTest、CampusSystemsTest、AutoPlay、
                                  StressTest、UiSmoke、VisualCheck、LayoutAudit、ShotTool
resources/images/                 原创 Java2D 插画导出的 PNG：校园地图、人物、
                                  地点场景、事件插画和图标

包之间的依赖是单向的：ui -> engine -> model，content -> model。
界面从不直接修改游戏状态，引擎也完全不认识 Swing。

==========================================================
五、游戏怎么玩
==========================================================
1. 主菜单点「开始第七周」
2. 人物初始化：分配五项属性（每项 1-5，总计不超过 17 点），选择身份
   （STATS102 TA / 科研成员 / 社团干部 / 竞赛成员 / 无职务）
3. 游戏主界面：
   - 顶部：日期、天气、下一安排和六项数值
   - 中央：可点击的校园地图；人物会沿校园道路走到目标地点
   - 左边：人物头像、身份、Todo List 和本周目标
   - 右边：所选地点的插画、说明和当地活动
   - 事件发生时：地图下方出现剧情卡；选择后查看结果并点「CONTINUE」
   - 底部：物品栏、人物信息、完整日程和最近通知
4. 从 12/04 周五早上到 12/10 周四 24:00，时间一到自动结算。
   固定日程（上课、提交截止、展示、游泳、Recitation）会打断正在做的事，
   只结算实际完成的部分。
5. 在地图上点击建筑会消耗 3–10 分钟左右的校园通行时间。点击 Todo 中属于
   其他地点的任务时，人物也会先走到对应地点，再打开原来的任务事件。若路上
   碰到课程或截止时间，行走会立即被截断并进入原来的固定日程。

==========================================================
六、已知限制
==========================================================
- 所有数值是设计文档里的第一版测试参数，用于让游戏能跑通，
  不是真实评分或生理模型；平衡还需要真人试玩后调整。
- 本地材料里 CS201 上课日、Simulation 三天、展示时间各有两种说法，
  游戏统一采用：CS201 周一至周四 13:15、Simulation 周一/三/四 10:00、
  展示按 Lab2 场次 16:15-17:30。
