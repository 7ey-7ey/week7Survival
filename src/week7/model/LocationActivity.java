package week7.model;

/**
 * LocationActivity is one thing the player can do at a campus location.
 *
 * This class deliberately stores IDs instead of game objects. The UI can then
 * ask the existing GameEngine to start a task or event without reaching into
 * the engine's state. At least one of taskId and eventId must be set.
 */
public class LocationActivity {

    private String label;
    private String description;
    private String timeText;
    private String effectText;
    private String taskId;
    private String eventId;

    public LocationActivity(String label, String description, String timeText,
                            String effectText, String taskId, String eventId) {
        this.label = label;
        this.description = description;
        this.timeText = timeText;
        this.effectText = effectText;
        this.taskId = taskId;
        this.eventId = eventId;
    }

    public String getLabel() { return label; }
    public String getDescription() { return description; }
    public String getTimeText() { return timeText; }
    public String getEffectText() { return effectText; }
    public String getTaskId() { return taskId; }
    public String getEventId() { return eventId; }

    /** True when this activity starts a long-running Todo task. */
    public boolean usesTask() {
        return taskId != null;
    }
}
