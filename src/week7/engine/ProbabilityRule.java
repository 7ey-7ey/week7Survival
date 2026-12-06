package week7.engine;

import week7.model.GameState;
import week7.model.Outcome;

import java.util.ArrayList;
import java.util.Random;

/**
 * ProbabilityRule —— “这个选项挑哪个结果”的统一接口。
 *
 * 为什么用接口（Lecture 5.1 interface / Lecture 5 polymorphism）：
 * 游戏里其实只有两种抽结果的方式，它们的输入输出完全一样，
 * 都是“给我一组结果 + 当前状态，还我一个结果”，
 * 但内部算法不同：
 *
 *   FixedRule      —— 每个结果自己写着概率，加起来 100，直接抽。
 *   PerformanceRule—— 概率不写死，先看某个任务准备得多好，
 *                     算出 GOOD / NORMAL / POOR 三档的概率再抽。
 *
 * 引擎里写的是 outcome = option.getRule().pick(...)，
 * 它完全不知道自己拿到的是哪一种规则，也不需要写 if 判断。
 * 以后如果再加第三种规则（例如“按当前压力动态调整”），
 * 只要新写一个实现类，引擎代码不用改。
 */
public interface ProbabilityRule {

    /** 从这组结果里挑一个。 */
    Outcome pick(ArrayList<Outcome> outcomes, GameState state, Random random);
}
