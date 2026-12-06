package week7.engine;

import week7.model.GameState;
import week7.model.Outcome;

import java.util.ArrayList;
import java.util.Random;

/**
 * FixedRule —— 最常见的概率规则：结果自己写着概率。
 *
 * 例如“继续准备 Final Project”这个选项下面有三个结果：
 * 正常 80%、遇到困难 15%、意外顺利 5%，加起来 100。
 * 引擎直接按这三个数字抽，不需要看任务、看属性。
 */
public class FixedRule implements ProbabilityRule {

    public Outcome pick(ArrayList<Outcome> outcomes, GameState state, Random random) {
        ArrayList<Integer> weights = new ArrayList<Integer>();
        for (int i = 0; i < outcomes.size(); i++) {
            weights.add(Integer.valueOf(outcomes.get(i).getProbability()));
        }
        return outcomes.get(Pickers.pickWeighted(weights, random));
    }
}
