package week7.engine;

import java.util.ArrayList;
import java.util.Random;

/**
 * Pickers —— 按权重随机挑选的小工具（两个地方都要用，所以抽出来）。
 *
 * 用途一：从随机事件候选池里按权重抽一个事件；
 * 用途二：从某个选项的结果列表里按概率抽一个结果。
 * 两者的数学是一模一样的（权重是相对大小，不需要加起来等于 100），
 * 所以共用一份代码，避免写两遍同样的循环。
 */
public class Pickers {

    /**
     * 按权重数组挑一个下标。
     * 做法：把所有权重加起来得到 total，取一个 [0,total) 的随机数，
     * 然后从前往后累加，第一次超过随机数时停下的那个下标就是结果。
     * 权重越大，被选中的区间越宽，概率自然越大。
     */
    public static int pickWeighted(ArrayList<Integer> weights, Random random) {
        int total = 0;
        for (int i = 0; i < weights.size(); i++) {
            total = total + weights.get(i).intValue();
        }
        if (total <= 0) {
            return 0; // 全 0 权重属于内容写错，这里返回第一个，避免除零
        }
        int roll = random.nextInt(total);
        int accumulative = 0;
        for (int i = 0; i < weights.size(); i++) {
            accumulative = accumulative + weights.get(i).intValue();
            if (roll < accumulative) {
                return i;
            }
        }
        return weights.size() - 1;
    }
}
