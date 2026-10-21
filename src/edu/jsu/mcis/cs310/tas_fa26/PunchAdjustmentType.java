
package edu.jsu.mcis.cs310.tas_fa26;

/**
 * <p>Defines the various types of adjustments applied to an employee's punch timestamp 
 * based on their shift schedule and arrival/departure times.</p>
 *
 * @author 
 */
public enum PunchAdjustmentType {

    /**
     * <p>No adjustment was applied to the punch.</p>
     */
    NONE("None"),
    
    /**
     * <p>The punch was adjusted to the scheduled shift start time.</p>
     */
    SHIFT_START("Shift Start"),
    
    /**
     * <p>The punch was adjusted to the scheduled shift stop time.</p>
     */
    SHIFT_STOP("Shift Stop"),
    
    /**
     * <p>The punch was penalized and adjusted due to arriving late or leaving early.</p>
     */
    SHIFT_DOCK("Shift Dock"),
    
    /**
     * <p>The punch was adjusted to the scheduled lunch start time.</p>
     */
    LUNCH_START("Lunch Start"),
    
    /**
     * <p>The punch was adjusted to the scheduled lunch stop time.</p>
     */
    LUNCH_STOP("Lunch Stop"),
    
    /**
     * <p>The punch was rounded to the nearest designated interval.</p>
     */
    INTERVAL_ROUND("Interval Round");

    private final String description;

    /**
     * <p>Constructs a PunchAdjustmentType value with a formatted description.</p>
     *
     * @param description the human-readable description of the adjustment type
     */
    private PunchAdjustmentType(String d) {
        description = d;
    }

    /**
     * <p>Returns the human-readable string representation of the punch adjustment type.</p>
     *
     * @return the adjustment type description
     */
    @Override
    public String toString() {
        return description;
    }

}
