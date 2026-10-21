
package edu.jsu.mcis.cs310.tas_fa26;

/**
 * <p>Defines the types of punch events that can occur at a time terminal.</p>
 *
 * @author 
 */
public enum EventType {

    /**
     * <p>Indicates the employee is clocking out of their shift.</p>
     */
    CLOCK_OUT("CLOCK OUT"),

    /**
     * <p>Indicates the employee is clocking in for their shift.</p>
     */
    CLOCK_IN("CLOCK IN"),

    /**
     * <p>Indicates an automated or manual time-out event.</p>
     */
    TIME_OUT("TIME OUT");

    private final String description;

    /**
     * <p>Constructs an EventType value with a formatted description.</p>
     *
     * @param description the human-readable description of the event type
     */
    private EventType(String d) {
        description = d;
    }

    /**
     * <p>Returns the human-readable string representation of the event type.</p>
     *
     * @return the event type description
     */
    @Override
    public String toString() {
        return description;
    }

}
