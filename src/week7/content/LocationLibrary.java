package week7.content;

import week7.model.Location;
import week7.model.LocationActivity;

import java.util.ArrayList;

/**
 * LocationLibrary keeps every map coordinate and location activity together.
 *
 * The map uses a 1000 x 680 virtual canvas. CampusMapPanel scales that canvas
 * to fit the window, so changing a coordinate here changes both the artwork
 * and its clickable area.
 */
public class LocationLibrary {

    public static final int MAP_WIDTH = 1000;
    public static final int MAP_HEIGHT = 680;

    /** All walking routes pass through the central plaza to avoid buildings. */
    public static final int HUB_X = 505;
    public static final int HUB_Y = 350;

    public static ArrayList<Location> all() {
        ArrayList<Location> list = new ArrayList<Location>();

        Location dorm = new Location("dorm", "Dormitory", "DORM",
                "Your room is small, warm, and always one decision away from productivity.",
                "dorm.png", 55, 65, 225, 160, 300, 245)
                .activity(action("Sleep and reset", "A proper sleep before tomorrow.",
                        "4–11 hours", "Energy ↑  Stress ↓", null, "E_ACTION_SLEEP"))
                .activity(action("Take a short rest", "Close the laptop for an hour.",
                        "1 hour", "Energy +8  Stress −6", null, "E_ACTION_REST"))
                .activity(action("Organize your belongings", "Find the notes you lost on Monday.",
                        "About 1 hour", "Energy +8  Life +3", null, "E_ACTION_REST"));
        list.add(dorm);

        Location library = new Location("library", "Library", "LIB",
                "Quiet floors, long tables, and the particular pressure of everyone studying.",
                "library.png", 55, 295, 270, 140, 350, 380)
                .activity(task("Study CS201", "Review maps, hash tables, and the final exam.",
                        "About 1 hour", "Progress + Quality", "T_CS201_REVIEW", null))
                .activity(task("Work on Final Project", "Open your IDE and keep the build alive.",
                        "About 1 hour", "Progress / Quality", "T_CS201_PROJECT", null))
                .activity(action("Read outside the syllabus", "A small escape between deadlines.",
                        "40 minutes", "Life +4  Stress −5", null, "E_LOCATION_READ"))
                .activity(task("Prepare the presentation", "Turn the project into a five-minute story.",
                        "About 1 hour", "Progress / Quality", "T_CS201_PRE", null));
        list.add(library);

        Location gym = new Location("gym", "Gym", "GYM",
                "A bright training floor and the promise that moving will make your brain feel lighter.",
                "gym.png", 70, 500, 280, 120, 370, 555)
                .activity(action("Quick workout", "Forty-five minutes away from every screen.",
                        "45 minutes", "Health +7  Stress −7", null, "E_LOCATION_GYM"))
                .activity(action("Walk a lap outside", "A short loop around the athletic fields.",
                        "30 minutes", "Energy +4  Health +3", null, "E_ACTION_WALK"));
        list.add(gym);

        Location academic = new Location("academic", "Academic Building", "ACAD",
                "Lectures, labs, and group meetings. Most of Week 7 happens inside this building.",
                "academic.png", 650, 60, 295, 165, 630, 240)
                .activity(task("Advance Final Project", "Code, test, and prepare the submission.",
                        "About 1 hour", "Project progress", "T_CS201_PROJECT", null))
                .activity(task("Prepare Simulation Day 1", "Build the research presentation.",
                        "About 1 hour", "Research progress", "T_GCH_DAY1", null))
                .activity(task("Prepare Simulation Day 2", "Shape the policy argument.",
                        "About 1 hour", "Argument progress", "T_GCH_DAY2", null))
                .activity(task("Prepare Simulation Day 3", "Plan the open forum strategy.",
                        "About 1 hour", "Forum progress", "T_GCH_DAY3", null))
                .activity(task("Prepare CS201 review", "Work through this week's new material.",
                        "About 1 hour", "Review progress", "T_CS201_REVIEW", null))
                .activity(task("Research meeting prep", "Read papers and organize your notes.",
                        "About 1 hour", "Research progress", "T_RESEARCH", null))
                .activity(task("Competition practice", "Build the case and slide structure.",
                        "About 1 hour", "Competition progress", "T_COMPETITION", null));
        list.add(academic);

        Location dining = new Location("dining", "Dining Hall", "DINE",
                "Warm food, loud tables, and the easiest place to remember you have a life.",
                "dining.png", 690, 300, 245, 135, 660, 370)
                .activity(action("Eat a hot meal", "A real meal instead of another granola bar.",
                        "45 minutes", "Energy +12  Health +4", null, "E_ACTION_EAT"))
                .activity(action("Meet friends for dinner", "Leave campus and catch up properly.",
                        "2 hours", "Life +15  Stress −10", null, "E_ACTION_SOCIAL"))
                .activity(action("Coffee and a quiet table", "A short pause with something warm.",
                        "25 minutes", "Stress −4  Life +3", null, "E_LOCATION_CAFE"));
        list.add(dining);

        Location student = new Location("student", "Student Center", "SC",
                "Club tables, music practice rooms, and the campus's unofficial living room.",
                "student.png", 610, 500, 310, 125, 590, 550)
                .activity(action("Hang out with friends", "Put the laptop away for a while.",
                        "2 hours", "Life +15  Stress −10", null, "E_ACTION_SOCIAL"))
                .activity(action("Take a proper break", "Games, music, or just doing nothing.",
                        "1.5–2.5 hours", "Life +10  Stress −12", null, "E_ACTION_FUN"))
                .activity(task("Handle club work", "Messages, forms, posters, and one more meeting.",
                        "About 1 hour", "Club progress", "T_CLUB_WORK", null));
        list.add(student);

        Location outdoor = new Location("outdoor", "Outdoor Commons", "COMMONS",
                "Paths between classes, trees after rain, and enough space to clear your head.",
                "outdoor.png", 405, 410, 185, 125, 505, 430)
                .activity(action("Take a walk", "Loop through the quiet side of campus.",
                        "30 minutes", "Health +3  Life +4", null, "E_ACTION_WALK"))
                .activity(action("Sit by the lawn", "Ten slow minutes without a screen.",
                        "20 minutes", "Energy +3  Stress −5", null, "E_LOCATION_BREATHE"));
        list.add(outdoor);

        return list;
    }

    /** The player always starts outside the dormitory. */
    public static Location startingLocation() {
        return find("dorm");
    }

    public static Location find(String id) {
        ArrayList<Location> list = all();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(id)) {
                return list.get(i);
            }
        }
        return null;
    }

    /**
     * Return the location associated with a task.
     *
     * A task can appear at more than one place in the data, so this method
     * returns the first association. Unknown tasks use the Academic Building
     * because all course work is naturally based there.
     */
    public static Location locationForTask(String taskId) {
        ArrayList<Location> list = all();
        for (int i = 0; i < list.size(); i++) {
            Location location = list.get(i);
            for (int j = 0; j < location.getActivities().size(); j++) {
                LocationActivity activity = location.getActivities().get(j);
                if (taskId != null && taskId.equals(activity.getTaskId())) {
                    return location;
                }
            }
        }
        return find("academic");
    }

    private static LocationActivity action(String label, String description, String time,
                                           String effects, String taskId, String eventId) {
        return new LocationActivity(label, description, time, effects, taskId, eventId);
    }

    private static LocationActivity task(String label, String description, String time,
                                         String effects, String taskId, String eventId) {
        return new LocationActivity(label, description, time, effects, taskId, eventId);
    }
}
