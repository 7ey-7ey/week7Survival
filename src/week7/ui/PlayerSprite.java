package week7.ui;

import java.awt.Point;
import java.util.ArrayList;

/**
 * PlayerSprite stores the visible student's position and walking route.
 *
 * The sprite knows how to travel along a list of waypoints but does not own a
 * Timer. CampusMapPanel drives update() once per timer tick. Keeping the Timer
 * in the panel makes the interaction easy to follow and easy to test.
 */
public class PlayerSprite {

    private double x;
    private double y;
    private ArrayList<Point> route = new ArrayList<Point>();
    private int waypointIndex;
    private int walkFrame;
    private boolean walking;

    public PlayerSprite(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Begin moving through waypoints.
     * The first waypoint is normally the central plaza; the second is the door
     * of the selected building. Moving through these points avoids buildings.
     */
    public void startRoute(ArrayList<Point> newRoute) {
        route.clear();
        waypointIndex = 0;
        for (int i = 0; i < newRoute.size(); i++) {
            route.add(newRoute.get(i));
        }
        walking = !route.isEmpty();
    }

    /**
     * Move toward the next waypoint.
     *
     * @return true when the final waypoint has been reached
     */
    public boolean update(double speed) {
        if (!walking || waypointIndex >= route.size()) {
            walking = false;
            return true;
        }
        Point target = route.get(waypointIndex);
        double dx = target.x - x;
        double dy = target.y - y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        if (distance <= speed || distance < 0.01) {
            x = target.x;
            y = target.y;
            waypointIndex++;
            walkFrame++;
            if (waypointIndex >= route.size()) {
                walking = false;
                return true;
            }
            return false;
        }
        x = x + dx / distance * speed;
        y = y + dy / distance * speed;
        walkFrame++;
        return false;
    }

    public int getX() { return (int) Math.round(x); }
    public int getY() { return (int) Math.round(y); }
    public int getWalkFrame() { return walkFrame; }
    public boolean isWalking() { return walking; }

    public void moveTo(int newX, int newY) {
        x = newX;
        y = newY;
        route.clear();
        walking = false;
    }
}
