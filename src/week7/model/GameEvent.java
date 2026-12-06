package week7.model;

import java.util.ArrayList;
import java.util.List;

/** 事件模板：标题、描述和若干选项。随机事件额外有权重和出现条件。 */
public class GameEvent {
    /** 随机事件的出现条件。 */
    public interface Rule {
        boolean allows(GameState state);
    }

    public final String id;
    public final String title;
    public final String text;
    public final List<Option> options = new ArrayList<Option>();
    public int weight;   // > 0 表示可以作为随机事件出现
    public Rule rule;

    public GameEvent(String id, String title, String text) {
        this.id = id;
        this.title = title;
        this.text = text;
    }

    public GameEvent option(Option option) {
        options.add(option);
        return this;
    }

    public GameEvent random(int weight, Rule rule) {
        this.weight = weight;
        this.rule = rule;
        return this;
    }
}
