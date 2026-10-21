
package edu.jsu.mcis.cs310.tas_fa26;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Map;

/**
 * <p>Represents a working shift schedule, detailing expected start/stop times, 
 * lunch breaks, and automated time clock adjustment rules.</p>
 *
 * @author Rylee Moore
 */
public class Shift {
    
    //Create all your variables
    private Integer id;
    private String description;
    private LocalTime shiftStart;
    private LocalTime shiftStop;
    private Integer roundInterval;
    private Integer gracePeriod;
    private Integer dockPenalty;
    private LocalTime lunchStart;
    private LocalTime lunchStop;
    private Integer lunchThreshold;
    private Integer lunchDuration;
    private Integer shiftDuration;
    
    //Create a Shift using values that are gonna be stored in Maps

    /**
     * <p>Constructs a new Shift instance by parsing configuration values from a map.</p>
     *
     * @param values a map containing shift schedule parameters as strings
     */
    public Shift(Map<String, String> values){
        
        //Convert the database ID from String to Integer
        id = Integer.valueOf(values.get("id"));
        
        //Description is already a String so it doesn't need to be converted
        description = values.get("description");
        
        //Convert the shift times from String to LocalTime
        shiftStart = LocalTime.parse(values.get("shiftStart"));
        shiftStop = LocalTime.parse(values.get("shiftStop"));
        
        //Convert the numeric shift settings from String to Integer
        roundInterval = Integer.valueOf(values.get("roundInterval"));
        gracePeriod = Integer.valueOf(values.get("gracePeriod"));
        dockPenalty = Integer.valueOf(values.get("dockPenalty"));
        
        //Convert the lunch times from String to LocalTime
        lunchStart = LocalTime.parse(values.get("lunchStart"));
        lunchStop = LocalTime.parse(values.get("lunchStop"));
        
        //Convert the lunch threshold from String to Integer
        lunchThreshold = Integer.valueOf(values.get("lunchThreshold"));
        
        //Calculate the durations required
        shiftDuration = calculateDuration(shiftStart, shiftStop);
        lunchDuration = calculateDuration(lunchStart, lunchStop);
    }
    
    //Create a private class to calculate the duration
    private Integer calculateDuration(LocalTime start, LocalTime stop){
        
        //Calculate the difference between the two variables
        long minutes = Duration.between(start, stop).toMinutes();
        
        //Add 24 hours if ending time occurs after midnight
        if(minutes < 0){
            minutes += 24 * 60;
        }
        
        return(int) minutes;
    }
    
    //Return all of the variables you made

    /**
     * <p>Retrieves the shift identifier.</p>
     *
     * @return the shift ID
     */
    public Integer getId(){
        return id;
    }
    
    /**
     * <p>Retrieves the shift description or schedule name.</p>
     *
     * @return the shift description
     */
    public String getDescription(){
        return description;
    }
    
    /**
     * <p>Retrieves the scheduled start time of the shift.</p>
     *
     * @return the shift start time
     */
    public LocalTime getShiftStart(){
        return shiftStart;
    }
    
    /**
     * <p>Retrieves the scheduled stop time of the shift.</p>
     *
     * @return the shift stop time
     */
    public LocalTime getShiftStop(){
        return shiftStop;
    }
    
    /**
     * <p>Retrieves the rounding interval applied to punches.</p>
     *
     * @return the rounding interval in minutes
     */
    public Integer getRoundInterval(){
        return roundInterval;
    }
    
    /**
     * <p>Retrieves the grace period allowed before applying penalties.</p>
     *
     * @return the grace period in minutes
     */
    public Integer getGracePeriod(){
        return gracePeriod;
    }
    
    /**
     * <p>Retrieves the docking penalty applied for late arrivals or early departures.</p>
     *
     * @return the docking penalty in minutes
     */
    public Integer getDockPenalty(){
        return dockPenalty;
    }
    
    /**
     * <p>Retrieves the scheduled start time of the lunch break.</p>
     *
     * @return the lunch start time
     */
    public LocalTime getLunchStart(){
        return lunchStart;
    }
    
    /**
     * <p>Retrieves the scheduled stop time of the lunch break.</p>
     *
     * @return the lunch stop time
     */
    public LocalTime getLunchStop(){
        return lunchStop;
    }
    
   /**
     * <p>Retrieves the threshold required to trigger lunch break deductions.</p>
     *
     * @return the lunch threshold in minutes
     */
    public Integer getLunchThreshold(){
        return lunchThreshold;
    }
    
    /**
     * <p>Retrieves the calculated duration of the lunch break.</p>
     *
     * @return the lunch duration in minutes
     */
    public Integer getLunchDuration(){
        return lunchDuration;
    }
    
    /**
     * <p>Retrieves the calculated duration of the total shift (excluding lunch break adjustments).</p>
     *
     * @return the shift duration in minutes
     */
    public Integer getShiftDuration(){
        return shiftDuration;
    }
    
    //Return the Shift to a readable string

    /**
     * <p>Returns a formatted string detailing the shift schedule and break times.</p>
     *
     * @return a formatted string containing the shift description, times, and durations
     */
    @Override
    public String toString(){
        
        return String.format("%s: %s - %s (%d minutes); Lunch: %s - %s (%d minutes)",
                description, shiftStart, shiftStop, shiftDuration,
                lunchStart, lunchStop, lunchDuration);
    }
    
}
