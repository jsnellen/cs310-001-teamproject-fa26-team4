package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import java.time.*;
import java.util.*;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import com.github.cliftonlabs.json_simple.*;
import java.util.ArrayList;


public final class DAOUtility {
    public static int calculateTotalMinutes(ArrayList<Punch>dailypunchlist, Shift shift){
        int totalMinutes = 0;
        
        for (int i = 0; i < dailypunchlist.size() - 1; i++){
            
            Punch clockIn = dailypunchlist.get(i);
            Punch clockOut = dailypunchlist.get(i +1);
            
            
            if (clockIn.getPunchType()== EventType.CLOCK_IN
                    && clockOut.getPunchType() == EventType.CLOCK_OUT){
                
                Duration duration = Duration.between(
                        clockIn.getAdjustedTimeStamp(),
                        clockOut.getAdjustedTimeStamp()
                );
                totalMinutes += duration.toMinutes();
            }
        
        return totalMinutes;
       
    }


