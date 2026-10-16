package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import java.time.*;
import java.util.*;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import com.github.cliftonlabs.json_simple.*;
import java.math.BigDecimal;
import java.util.ArrayList;


public final class DAOUtility {
    //This is for calulateing the total minutes you are clocked in for
    public static int calculateTotalMinutes(ArrayList<Punch>dailypunchlist, Shift shift){
        int totalMinutes = 0;
        boolean lunchPunched = false;
        
        //The loop to make sure to make sure that all the daily Punches are hit
        for (int i = 0; i < dailypunchlist.size() - 1; i++){
            
            Punch clockIn = dailypunchlist.get(i);
            Punch clockOut = dailypunchlist.get(i +1);
            
            
            //Makeing sure that it is pulling from the right punch and not just pulling from a random one
            if (clockIn.getPunchType()== EventType.CLOCK_IN
                    && clockOut.getPunchType() == EventType.CLOCK_OUT && 
                    clockIn.getAdjustedTimeStamp() != null && 
                    clockOut.getAdjustedTimeStamp() != null){
                
                totalMinutes += (int) Duration.between(
                        clockIn.getAdjustedTimeStamp(),
                        clockOut.getAdjustedTimeStamp()
                ).toMinutes();
                //Your total minutes being saved all in once whille being with how long the duration was
                LocalTime outTime = clockOut.getAdjustedTimeStamp().toLocalTime();
                if(!outTime.isBefore(shift.getLunchStart())
                        && !outTime.isAfter(shift.getLunchStop())){
                    lunchPunched = true;
                }
                
                if(!lunchPunched && totalMinutes > shift.getLunchThreshold()){
                    totalMinutes -= shift.getLunchDuration();
                }
                
            }
            
        }
        // To get the totalMinutes back to be used else where
        return totalMinutes;    
    }
    


    //Convert an adjusted daily punch list into the JSON format
    public static String getPunchListAsJSON(ArrayList<Punch> dailyPunchList){
    
        //A JSON array holds one JSON object for each punch
        JsonArray records = new JsonArray();
        
        //Defines the date and time format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");
    
        for(Punch punch : dailyPunchList){
        
            JsonObject punchData = new JsonObject();
        
            //Keep the field names and string values
            punchData.put("originaltimestamp", punch.getOriginalTimeStamp().format(formatter).toUpperCase());

            punchData.put("badgeid", punch.getBadge().getId());

            punchData.put("adjustedtimestamp", punch.getAdjustedTimeStamp().format(formatter).toUpperCase());

            punchData.put("adjustmenttype", punch.getAdjustmentType().toString());

            punchData.put("terminalid", String.valueOf(punch.getTerminalID()));

            punchData.put("id", String.valueOf(punch.getID()));

            punchData.put("punchtype", punch.getPunchType().toString());

            records.add(punchData);
        }
    
    //Let the JSON library handle the rest
    return Jsoner.serialize(records);
    }
    
    
    public static BigDecimal calculateAbsenteeism(ArrayList<Punch> punchlist, Shift s) {
        
        // Calculate the scheduled working minutes for five days 
        
        int dailyMinutes = s.getShiftDuration() - s.getLunchDuration();
        int scheduledMinutes = dailyMinutes *5;
        
        // stores the total minutes worked during the pay period 
        
        int workedMinutes = 0;
        
        //keep track of days when lunch needs to be deducted 
        
        HashSet<LocalDate> lunchDays = new HashSet<>();
        
        // go through each punch in the pay period 
        
        for (int i = 0; i < punchlist.size() - 1; i++) {
            
            Punch clockIn = punchlist.get(i);
            Punch clockOut = punchlist.get(i + 1);
            
            // check for a valid clock in and out pair 
            
            if (clockIn.getPunchType()== EventType.CLOCK_IN
                    && clockOut.getPunchType() == EventType.CLOCK_OUT
                    && clockIn.getAdjustedTimeStamp() != null
                    && clockOut.getAdjustedTimeStamp() != null) {
            
            workedMinutes += (int) Duration.between(
            clockIn.getAdjustedTimeStamp(),
                    clockOut.getAdjustedTimeStamp()
            ).toMinutes();
            
            // Check whether the employee worked through lunch
                LocalDate workDate = clockIn.getAdjustedTimeStamp().toLocalDate();

                LocalDateTime lunchStart =
                        LocalDateTime.of(workDate, s.getLunchStart());

                LocalDateTime lunchStop =
                        LocalDateTime.of(workDate, s.getLunchStop());

                if (!clockIn.getAdjustedTimeStamp().isAfter(lunchStart)
                        && !clockOut.getAdjustedTimeStamp().isBefore(lunchStop)) {                        
            lunchDays.add(workDate);
            
        }
        }
        }
         
// Subtract lunch for days worked through lunch
        workedMinutes -= lunchDays.size() * s.getLunchDuration();

   BigDecimal missedMinutes =
        BigDecimal.valueOf(scheduledMinutes - workedMinutes);

return missedMinutes
        .multiply(BigDecimal.valueOf(100))
        .divide(BigDecimal.valueOf(scheduledMinutes), 2, 
                java.math.RoundingMode.HALF_UP);

}       
}


