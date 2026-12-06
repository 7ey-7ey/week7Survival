package week7.engine;

import week7.model.Attributes;
import week7.model.EventDefinition;
import week7.model.GameState;

import java.util.ArrayList;

/**
 * Modifier —— “属性怎么影响收益”的唯一入口。
 *
 * 【为什么需要它】
 * 如果让每个事件自己写公式（“理科能力 4 级所以乘 1.1”），内容一多必然写乱。
 * 所以内容库里只允许写几个固定的修正名字：
 *   STEM_ABILITY        用理科能力系数乘任务收益
 *   HUMANITIES_ABILITY  用文科能力系数乘任务收益
 *   ENERGY_EFFICIENCY   用当前精力系数乘任务收益
 *   RESILIENCE_STRESS   用心理韧性系数乘“正向压力增加”
 * 真正的数字都在 Attributes 的系数表里，只在一个地方改，全游戏同步生效。
 *
 * 注意两个细则（规则文档 02 §5.1）：
 *  - 正向任务收益最多指定一个文/理能力修正，再加精力修正，不会同时乘两项能力；
 *  - 用“行动开始时”的精力快照算系数，不能拿做完之后降下来的精力回算。
 */
public class Modifier {

    public static final String STEM_ABILITY = "STEM_ABILITY";
    public static final String HUMANITIES_ABILITY = "HUMANITIES_ABILITY";
    public static final String ENERGY_EFFICIENCY = "ENERGY_EFFICIENCY";
    public static final String RESILIENCE_STRESS = "RESILIENCE_STRESS";

    public static boolean has(ArrayList<String> modifiers, String name) {
        if (modifiers == null) {
            return false;
        }
        for (int i = 0; i < modifiers.size(); i++) {
            if (modifiers.get(i).equals(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 任务收益的乘数：文/理科能力 × 精力效率。
     * energyAtStart 必须是“这次行动开始前”的精力。
     */
    public static double taskFactor(ArrayList<String> modifiers, GameState state, int energyAtStart) {
        double factor = 1.0;
        if (has(modifiers, STEM_ABILITY)) {
            factor = factor * Attributes.abilityFactor(state.attributes.getStem());
        }
        if (has(modifiers, HUMANITIES_ABILITY)) {
            factor = factor * Attributes.abilityFactor(state.attributes.getHumanities());
        }
        if (has(modifiers, ENERGY_EFFICIENCY)) {
            factor = factor * Attributes.energyEfficiency(energyAtStart);
        }
        return factor;
    }

    /** 压力增加的乘数：只看心理韧性。减压（负值）不乘这个系数。 */
    public static double stressFactor(ArrayList<String> modifiers, GameState state) {
        if (!has(modifiers, RESILIENCE_STRESS)) {
            return 1.0;
        }
        return Attributes.stressFactor(state.attributes.getResilience());
    }

    /**
     * 随机事件的权重乘数：不同事件看不同的东西。
     *  CLUB_ACTIVITY   → 社团活跃度（越高越容易遇到社团相关事件）
     *  LOW_RESILIENCE  → 心理韧性越低，崩溃类事件越容易出现
     *  LOW_ENERGY      → 精力 < 30 时，“不小心睡着”这类事件权重 ×6
     */
    public static double eventWeightFactor(String modifierName, GameState state) {
        if (modifierName == null || modifierName.equals(EventDefinition.MOD_NONE)) {
            return 1.0;
        }
        if (modifierName.equals(EventDefinition.MOD_CLUB_ACTIVITY)) {
            return Attributes.clubFactor(state.attributes.getClubActivity());
        }
        if (modifierName.equals(EventDefinition.MOD_LOW_RESILIENCE)) {
            return Attributes.lowResilienceFactor(state.attributes.getResilience());
        }
        if (modifierName.equals(EventDefinition.MOD_LOW_ENERGY)) {
            if (state.stats.getEnergy() < 30) {
                return 6.0;
            }
            return 1.0;
        }
        return 1.0;
    }
}
