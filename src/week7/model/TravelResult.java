package week7.model;

/**
 * TravelResult reports what happened after the player tried to walk somewhere.
 *
 * requestedMinutes is the normal walking time. usedMinutes may be smaller if a
 * class, deadline, or the end of the week interrupts the trip.
 */
public class TravelResult {

    private int requestedMinutes;
    private int usedMinutes;
    private boolean arrived;
    private boolean interrupted;

    public TravelResult(int requestedMinutes, int usedMinutes, boolean arrived,
                        boolean interrupted) {
        this.requestedMinutes = requestedMinutes;
        this.usedMinutes = usedMinutes;
        this.arrived = arrived;
        this.interrupted = interrupted;
    }

    public int getRequestedMinutes() { return requestedMinutes; }
    public int getUsedMinutes() { return usedMinutes; }
    public boolean hasArrived() { return arrived; }
    public boolean wasInterrupted() { return interrupted; }
}
