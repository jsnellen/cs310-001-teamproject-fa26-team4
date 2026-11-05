package edu.jsu.mcis.cs310.tas_fa26;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOUtility;

import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.Map;
import java.util.HashMap;

/**
 * <p>Represents a working shift schedule, detailing expected start/stop times, 
 * lunch breaks, and automated time clock adjustment rules.</p>
 *
 * @author Rylee Moore, Chandler Long, Rodney Hicks
 */
public class Shift {
    
    //Create all your variables
    private Integer id;
    private String description;
    private DailySchedule defaultschedule;
    private HashMap<String, DailySchedule> dailySchedules = new HashMap<>();
    
    //Create a Shift using values that are gonna be stored in Maps

    /**
     * <p>Constructs a new Shift instance by parsing configuration values from a map.</p>
     *
     * @param values a map containing shift schedule parameters as strings
     */
    public Shift(Map<String, String> values){
        
        //Convert the database ID from String to Integer
        this.id = Integer.valueOf(values.get("id"));
        
        //Description is already a String so it doesn't need to be converted
        this.description = values.get("description");
        
        this.defaultschedule = new DailySchedule(values);
        
        
       // Create a schedule for each weekday
for(int day = 1; day <= 5; day++){

    String dayKey = String.valueOf(day);
    dailySchedules.put(dayKey, new DailySchedule(values));
}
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
     * <p>Retrieves the default daily schedule for the shift.</p>
     *
     * @return the default DailySchedule object
     */
    public DailySchedule getDefaultschedule() {
        return defaultschedule;
    }
    
    
    /**
     * <p>Retrieves the scheduled start time of the shift.</p>
     *
     * @return the shift start time
     */
    
    //Return the schedule for a specific day
    public DailySchedule getDailySchedule(DayOfWeek day){

    //Convert the day into a key for the HashMap
    String dayKey = String.valueOf(day.getValue());

    //Return the schedule for that day
    //If no schedule is found, use the default schedule
    return dailySchedules.getOrDefault(
        dayKey, defaultschedule
    );
}
    // Changes the day of teh schedule that is needed to be diffrent
    public void setDailySchedule(
                DayOfWeek day, DailySchedule schedule){
        
            String dayKey = String.valueOf(day.getValue());
            dailySchedules.put(dayKey,schedule);
    }
    public LocalTime getShiftStart(){
        return (defaultschedule != null) ? defaultschedule.getShiftStart() : null;
    }
    
    /**
     * <p>Retrieves the scheduled stop time of the shift.</p>
     *
     * @return the shift stop time
     */
    public LocalTime getShiftStop(){
        return (defaultschedule != null) ? defaultschedule.getShiftStop() : null;
    }
    
    /**
     * <p>Retrieves the rounding interval applied to punches.</p>
     *
     * @return the rounding interval in minutes
     */
    public Integer getRoundInterval(){
        return (defaultschedule != null) ? defaultschedule.getRoundInterval() : 0;
    }
    
    /**
     * <p>Retrieves the grace period allowed before applying penalties.</p>
     *
     * @return the grace period in minutes
     */
    public Integer getGracePeriod(){
        return (defaultschedule != null) ? defaultschedule.getGracePeriod() : 0;
    }
    
    /**
     * <p>Retrieves the docking penalty applied for late arrivals or early departures.</p>
     *
     * @return the docking penalty in minutes
     */
    public Integer getDockPenalty(){
        return (defaultschedule != null) ? defaultschedule.getDockPenalty() : 0;
    }
    
    /**
     * <p>Retrieves the scheduled start time of the lunch break.</p>
     *
     * @return the lunch start time
     */
    public LocalTime getLunchStart(){
        return (defaultschedule != null) ? defaultschedule.getLunchStart() : null;
    }
    
    /**
     * <p>Retrieves the scheduled stop time of the lunch break.</p>
     *
     * @return the lunch stop time
     */
    public LocalTime getLunchStop(){
        return (defaultschedule != null) ? defaultschedule.getLunchStop() : null;
    }
    
   /**
     * <p>Retrieves the threshold required to trigger lunch break deductions.</p>
     *
     * @return the lunch threshold in minutes
     */
    public Integer getLunchThreshold(){
        return (defaultschedule != null) ? defaultschedule.getLunchThreshold() : 0;
    }
    
    /**
     * <p>Retrieves the calculated duration of the lunch break.</p>
     *
     * @return the lunch duration in minutes
     */
    public Integer getLunchDuration(){
        return (defaultschedule != null) ? defaultschedule.getLunchDuration() : 0;
    }
    
    /**
     * <p>Retrieves the calculated duration of the total shift (excluding lunch break adjustments).</p>
     *
     * @return the shift duration in minutes
     */
    public Integer getShiftDuration(){
        return (defaultschedule != null) ? defaultschedule.getShiftDuration() : 0;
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
                description, getShiftStart(), getShiftStop(), getShiftDuration(),
                getLunchStart(), getLunchStop(), getLunchDuration());
    }
    //Convert the Shift into JSON using DAOUtility
    public String toJson() {

        return DAOUtility.shiftToJSON(this);

}
    
}
