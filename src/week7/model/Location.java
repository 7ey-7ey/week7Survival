package week7.model;

import java.awt.Rectangle;

/** 地图上的一个地点：位置矩形，以及在这里能做的自由行动（事件 ID）。 */
public class Location {
    public final String id;
    public final String name;
    public final Rectangle bounds;
    public final String[] actions;

    public Location(String id, String name, int x, int y, int w, int h, String... actions) {
        this.id = id;
        this.name = name;
        this.bounds = new Rectangle(x, y, w, h);
        this.actions = actions;
    }
}
