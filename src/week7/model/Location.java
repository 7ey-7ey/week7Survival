package week7.model;

import java.awt.Rectangle;
import java.util.ArrayList;

/**
 * Location stores all information about one place on the campus map.
 *
 * Map coordinates are kept in one model so the artwork and hit boxes stay in
 * sync. The activity list uses existing task/event IDs from the game content.
 */
public class Location {

    private String id;
    private String name;
    private String shortName;
    private String description;
    private String imageName;
    private Rectangle bounds;
    private int walkX;
    private int walkY;
    private ArrayList<LocationActivity> activities = new ArrayList<LocationActivity>();

    public Location(String id, String name, String shortName, String description,
                    String imageName, int x, int y, int width, int height,
                    int walkX, int walkY) {
        this.id = id;
        this.name = name;
        this.shortName = shortName;
        this.description = description;
        this.imageName = imageName;
        this.bounds = new Rectangle(x, y, width, height);
        this.walkX = walkX;
        this.walkY = walkY;
    }

    /** Add one activity and return this location so content can be written in a chain. */
    public Location activity(LocationActivity activity) {
        activities.add(activity);
        return this;
    }

    public boolean contains(int x, int y) {
        return bounds.contains(x, y);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getShortName() { return shortName; }
    public String getDescription() { return description; }
    public String getImageName() { return imageName; }
    public Rectangle getBounds() { return bounds; }
    public int getWalkX() { return walkX; }
    public int getWalkY() { return walkY; }
    public ArrayList<LocationActivity> getActivities() { return activities; }
}
