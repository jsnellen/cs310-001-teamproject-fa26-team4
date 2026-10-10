package edu.jsu.mcis.cs310.tas_fa26;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Map;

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
    public Integer getId(){
        return id;
    }
    
    public String getDescription(){
        return description;
    }
    
    public LocalTime getShiftStart(){
        return shiftStart;
    }
    
    public LocalTime getShiftStop(){
        return shiftStop;
    }
    
    public Integer getRoundInterval(){
        return roundInterval;
    }
    
    public Integer getGracePeriod(){
        return gracePeriod;
    }
    
    public Integer getDockPenalty(){
        return dockPenalty;
    }
    
    public LocalTime getLunchStart(){
        return lunchStart;
    }
    
    public LocalTime getLunchStop(){
        return lunchStop;
    }
    
    public Integer getLunchThreshold(){
        return lunchThreshold;
    }
    
    public Integer getLunchDuration(){
        return lunchDuration;
    }
    
    public Integer getShiftDuration(){
        return shiftDuration;
    }
    
    //Return the Shift to a readable string
    @Override
    public String toString(){
        
        return String.format("%s: %s - %s (%d minutes); Lunch: %s - %s (%d minutes)",
                description, shiftStart, shiftStop, shiftDuration,
                lunchStart, lunchStop, lunchDuration);
    }
    
}
