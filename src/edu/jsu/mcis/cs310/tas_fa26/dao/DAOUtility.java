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
    //This is for calulateing the total minutes you are clocked in for
    public static int calculateTotalMinutes(ArrayList<Punch>dailypunchlist, Shift shift){
        int totalMinutes = 0;
        
        //The loop to make sure to make sure that all the daily Punches are hit
        for (int i = 0; i < dailypunchlist.size() - 1; i++){
            
            Punch clockIn = dailypunchlist.get(i);
            Punch clockOut = dailypunchlist.get(i +1);
            
            
            //Makeing sure that it is pulling from the right punch and not just pulling from a random one
            if (clockIn.getPunchType()== EventType.CLOCK_IN
                    && clockOut.getPunchType() == EventType.CLOCK_OUT){
                
                Duration duration = Duration.between(
                        clockIn.getAdjustedTimeStamp(),
                        clockOut.getAdjustedTimeStamp()
                );
                //Your total minutes being saved all in once whille being with how long the duration was
                totalMinutes += duration.toMinutes();
            }
            
        }
        // To get the totalMinutes back to be used else where
        return totalMinutes;    
    }
    
}

/* Get/Adjust Daily Punch List
            ArrayList<Punch> dailypunchlist = punchDAO.list(b, p.getOriginalTimeStamp().toLocalDate());

            for (Punch punch : dailypunchlist) {
                punch.adjust(s);
            }

            /* JSON Conversion
            String actualJSON = DAOUtility.getPunchListAsJSON(dailypunchlist);

            ArrayList<HashMap<String, String>> actual = (ArrayList) Jsoner.deserialize(actualJSON);

            /* Compare to Expected JSON 
            assertEquals(expected, actual);

        }
 */
