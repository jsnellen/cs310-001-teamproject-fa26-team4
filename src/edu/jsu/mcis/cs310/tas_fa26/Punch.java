package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.DayOfWeek;

public class Punch {
    
    //Create your variables
    private Integer id;
    private Integer terminalID;
    private Badge badge;
    private LocalDateTime originalTimeStamp;
    private LocalDateTime adjustedTimeStamp;
    private EventType punchType;
    private PunchAdjustmentType adjustmentType;
    
    // Format timestamps for the assignment's expected output.
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");
    
    //Create a new Punch that hasn't been saved yet
    public Punch(int terminalID, Badge badge, EventType punchType){
        
        //New punch that doesn't have a databade ID yet
        this.id = null;
        
        //Store where punch occured
        this.terminalID = terminalID;
        
        //Store employee's badge
        this.badge = badge;
        
        //Use current system time as the original timestamp
        this.originalTimeStamp = LocalDateTime.now();
        
        //An adjusted timestamp doesn't exist yet
        this.adjustedTimeStamp = null;
        
        //Store the type of punch
        this.punchType = punchType;
        
        //No adjustment yet
        this.adjustmentType = null;
    }
    
    //Create a Punch that already exists
    public Punch(int id, int terminalID, Badge badge, LocalDateTime originalTimeStamp, EventType punchType){
        
        //Stroe the database ID
        this.id = id;
        
        //Store the terminal ID
        this.terminalID = terminalID;
        
        //Store employee's badge
        this.badge = badge;
        
        //Store the original timestamp
        this.originalTimeStamp = originalTimeStamp;
        
        //An adjusted timestamp doesn't exist yet
        this.adjustedTimeStamp = null;
        
        //Store the type of punch
        this.punchType = punchType;
        
        //No adjustment yet
        this.adjustmentType = null;
    }
    
    //Return all of the varibales you just made
    public Integer getID(){
        return id;
    }
    
    public Integer getTerminalID(){
        return terminalID;
    }
    
    public Badge getBadge(){
        return badge;
    }
    
    public LocalDateTime getOriginalTimeStamp(){
        return originalTimeStamp;
    }
    
    public LocalDateTime getAdjustedTimeStamp(){
        return adjustedTimeStamp;
    }
    
    public EventType getPunchType(){
        return punchType;
    }
    
    public PunchAdjustmentType getAdjustmentType(){
        return adjustmentType;
    }
    
    //Adjust this punch according to the supplied shift rules
    public void adjust(Shift s){
        
        LocalDateTime original = originalTimeStamp;
        LocalDateTime adjusted = original;
        
        //TIME_OUT punches are not adjusted
        if(punchType == EventType.TIME_OUT){
            
            adjustedTimeStamp = original.withSecond(0).withNano(0);
            adjustmentType = PunchAdjustmentType.NONE;
            
            return;
        }
        
        //Weekend punches only use the universal interval-rounding rule
        DayOfWeek day = original.getDayOfWeek();
        
        if(day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY){
            
            adjustedTimeStamp = roundToInterval(original, s.getRoundInterval());
            
            if(isExactInterval(original, s.getRoundInterval())){
                
                adjustmentType = PunchAdjustmentType.NONE;
                
            } else{
                
                adjustmentType = PunchAdjustmentType.INTERVAL_ROUND;
                
            }
            
            return;
        }
        
        LocalDateTime shiftStart = original.with(s.getShiftStart()).withSecond(0).withNano(0);
        
        LocalDateTime shiftStop = original.with(s.getShiftStop()).withSecond(0).withNano(0);
        
        LocalDateTime lunchStart = original.with(s.getLunchStart()).withSecond(0).withNano(0);
        
        LocalDateTime lunchStop = original.with(s.getLunchStop()).withSecond(0).withNano(0);
        
        int interval = s.getRoundInterval();
        int grace = s.getGracePeriod();
        int dock = s.getDockPenalty();
        
        //CLOCK In rules
        if(punchType == EventType.CLOCK_IN){
            
            //Clock in during lunch to lunch stop
            if(!original.isBefore(lunchStart) && original.isBefore(lunchStop)){
                
                adjusted = lunchStop;
                adjustmentType = PunchAdjustmentType.LUNCH_STOP;
                
            }
            
            //Early clock in within the round interval before shift start
            else if(!original.isAfter(shiftStart) && !original.isBefore(shiftStart.minusMinutes(interval))){
                
                adjusted = shiftStart;
                adjustmentType = PunchAdjustmentType.SHIFT_START;
                
            }
            
            //Late Clock in within the grace period
            else if(original.isAfter(shiftStart) && !original.isAfter(shiftStart.plusMinutes(grace))){
                
                adjusted = shiftStart;
                adjustmentType = PunchAdjustmentType.SHIFT_START;
                
            }
            
            //Late clock in within the dock interval
            else if(original.isAfter(shiftStart) && !original.isAfter(shiftStart.plusMinutes(interval))){
                
                adjusted = shiftStart.plusMinutes(dock);
                adjustmentType = PunchAdjustmentType.SHIFT_DOCK;
                
            }
            
            //Otherwise use interval rounding
            else{
                
                adjusted = roundToInterval(original, interval);
                
                if(isExactInterval(original, interval)){
                    
                    adjustmentType = PunchAdjustmentType.NONE;
                    
                } else{
                    
                    adjustmentType = PunchAdjustmentType.INTERVAL_ROUND;
                }
            }
        }
        
        //CLOCK OUT rules
        else if(punchType == EventType.CLOCK_OUT){
            
            //Clock out during lunch to lunch start
            if(original.isAfter(lunchStart) && !original.isAfter(lunchStop)){
                
                adjusted = lunchStart;
                adjustmentType = PunchAdjustmentType.LUNCH_START;
                
            }
            
            //Late clock out within the round interval after shift stop
            else if(original.isAfter(shiftStop) && !original.isAfter(shiftStop.plusMinutes(interval))){
                
                adjusted = shiftStop;
                adjustmentType = PunchAdjustmentType.SHIFT_STOP;
                
            }
            
            //Early clock out within the grace period
            else if(original.isBefore(shiftStop) && !original.isBefore(shiftStop.minusMinutes(grace))){
                
                adjusted = shiftStop;
                adjustmentType = PunchAdjustmentType.SHIFT_STOP;
                
            }
            
            //Early clock out within the dock interval
            else if(original.isBefore(shiftStop.minusMinutes(grace)) && !original.isBefore(shiftStop.minusMinutes(interval))){
                
                adjusted = shiftStop.minusMinutes(dock);
                adjustmentType = PunchAdjustmentType.SHIFT_DOCK;
                
            }
            
            //Otherwise use interval rounding
            else{
                
                adjusted = roundToInterval(original, interval);
                
                if(isExactInterval(original, interval)){
                    
                    adjustmentType = PunchAdjustmentType.NONE;
                    
                } else{
                    
                    adjustmentType = PunchAdjustmentType.INTERVAL_ROUND;
                }
            }
        }
        
        
        //Save the final adjustment timestamp
        adjustedTimeStamp = adjusted.withSecond(0).withNano(0);
    }
    
    //Round a timestamp to the nearest interval
    private LocalDateTime roundToInterval(LocalDateTime time, int interval){
        
        int totalMinutes = time.getHour() * 60 + time.getMinute();
        
        int lower = (totalMinutes / interval) * interval;
        int upper = lower + interval;
        
        int minutesIntoInterval = totalMinutes % interval;
        
        int roundedMinutes;
        
        //Round to the nearest interval
        double position = minutesIntoInterval + (time.getSecond() / 60.0) + (time.getNano() / 60000000000.0);
        
        if(position < interval / 2.0){
            
            roundedMinutes = lower;
            
        } else {
            
            roundedMinutes = upper;
            
        }
        
        //Handle rounding past midnight
        if(roundedMinutes >= 24 * 60){
            
            roundedMinutes -= 24 * 60;
            
            return time.plusDays(1).withHour(roundedMinutes / 60).withMinute(roundedMinutes % 60).withSecond(0).withNano(0);
            
        }
        
        return time.withHour(roundedMinutes / 60).withMinute(roundedMinutes % 60).withSecond(0).withNano(0);
        
    }
    
    //Determine whether the timestamp is already on an exact interval
    private boolean isExactInterval(LocalDateTime time, int interval){
        
        return time.getMinute() % interval == 0;
        
    }
    
    //Create a readable String using the original timestamp
    public String printOriginal(){
        
        //Defines the date and time format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");
        
        return String.format("#%s %s: %s", badge.getId(), punchType, originalTimeStamp.format(formatter).toUpperCase());
        
    }
    
    public String printAdjusted(){
        
        //Defines the date and time format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");
        
        //Avoid a null timestamp if adjust() has not been called
        if(adjustedTimeStamp == null){
            
            return printOriginal() + "(Not Adjusted)";
            
        }
        
        return String.format("#%s %s: %s (%s)", badge.getId(), punchType, adjustedTimeStamp.format(formatter).toUpperCase(), adjustmentType);
        
    }
    
    //Use printOriginal() for default String
    @Override
    public String toString(){
        
        return printOriginal();
        
    }
    
}
