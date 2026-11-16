package edu.jsu.mcis.cs310.tas_fa26;
import edu.jsu.mcis.cs310.tas_fa26.DailySchedule;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.DayOfWeek;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOUtility;

/**
 * <p>Represents a single time clock punch recorded by an employee at a terminal.</p>
 *
 * @author Rylee Moore
 */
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
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");
    
    //Create a new Punch that hasn't been saved yet

    /**
     * <p>Constructs a new, unrecorded Punch instance with the current timestamp.</p>
     *
     * @param terminalID the identifier of the terminal where the punch occurred
     * @param badge      the employee badge used for the punch
     * @param punchType  the type of event (e.g., CLOCK_IN, CLOCK_OUT)
     */
    public Punch(int terminalID, Badge badge, EventType punchType){
        
        //New punch that doesn't have a databade ID yet
        this.id = null;
        
        //Store where punch occured
        this.terminalID = terminalID;
        
        //Store employee's badge
        this.badge = badge;
        
        //Use current system time as the original timestamp
        this.originalTimeStamp = LocalDateTime.now().withNano(0);
        
        //An adjusted timestamp doesn't exist yet
        this.adjustedTimeStamp = null;
        
        //Store the type of punch
        this.punchType = punchType;
        
        //No adjustment yet
        this.adjustmentType = null;
    }
    
    //Create a Punch that already exists

    /**
     * <p>Constructs a Punch instance populated from existing database records.</p>
     *
     * @param id                the unique identifier for the punch
     * @param terminalID        the identifier of the terminal where the punch occurred
     * @param badge             the employee badge used for the punch
     * @param originalTimeStamp the original recorded timestamp of the punch
     * @param punchType         the type of event (e.g., CLOCK_IN, CLOCK_OUT)
     */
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

    /**
     * <p>Retrieves the punch identifier.</p>
     *
     * @return the punch ID
     */
    public Integer getID(){
        return id;
    }
    
    /**
     * <p>Retrieves the terminal identifier.</p>
     *
     * @return the terminal ID
     */
    public Integer getTerminalID(){
        return terminalID;
    }
    
    /**
     * <p>Retrieves the employee badge associated with the punch.</p>
     *
     * @return the employee badge
     */
    public Badge getBadge(){
        return badge;
    }
    
    /**
     * <p>Retrieves the original, unadjusted timestamp of the punch.</p>
     *
     * @return the original timestamp
     */
    public LocalDateTime getOriginalTimeStamp(){
        return originalTimeStamp;
    }
    
    /**
     * <p>Retrieves the timestamp after shift rules have been applied.</p>
     *
     * @return the adjusted timestamp
     */
    public LocalDateTime getAdjustedTimeStamp(){
        return adjustedTimeStamp;
    }
    
    /**
     * <p>Retrieves the type of punch event.</p>
     *
     * @return the punch type
     */
    public EventType getPunchType(){
        return punchType;
    }
    
    /**
     * <p>Retrieves the type of adjustment applied to the punch.</p>
     *
     * @return the punch adjustment type
     */
    public PunchAdjustmentType getAdjustmentType(){
        return adjustmentType;
    }
    
    //Adjust this punch according to the supplied shift rules

    /**
     * <p>Adjusts the punch timestamp according to the scheduled shift rules,
     * including grace periods, docking penalties, and rounding intervals.</p>
     *
     * @param s the scheduled shift configuration to apply
     */
    //Uses the lunch times already configured
    public void adjust(Shift s){
	
	adjust(s, (EmployeeType) null);
	
    }
    
    //Adjust punches using the employee's employement type
    public void adjust(Shift s, Employee employee){
	
	if(employee == null){
	    
	    throw new IllegalArgumentException("Employee can't be null.");
	}
	
	adjust(s, employee.getType());
    }
    
    //The employee type determines the lunch duration when provided
    private void adjust(Shift s, EmployeeType employeeType){
        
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
        
        DailySchedule daily = s.getDailySchedule(day);
        
        if(day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY){
            
            adjustedTimeStamp = roundToInterval(original, daily.getRoundInterval());
            
            if(isExactInterval(original, s.getRoundInterval())){
                
                adjustmentType = PunchAdjustmentType.NONE;
                
            } else{
                
                adjustmentType = PunchAdjustmentType.INTERVAL_ROUND;
                
            }
            
            return;
        }
        
        LocalDateTime shiftStart = original.with(daily.getShiftStart()).withSecond(0).withNano(0);

        LocalDateTime shiftStop = original.with(daily.getShiftStop()).withSecond(0).withNano(0);

        LocalDateTime lunchStart = original.with(daily.getLunchStart()).withSecond(0).withNano(0);
	
	//Determine the lunch duration based on employee's type
	int lunchDuration;
	
	if(employeeType == EmployeeType.FULL_TIME){
	    
	    //Full-time employees receive one hour for lunch
	    lunchDuration = 60;
	    
	} else if (employeeType == EmployeeType.PART_TIME){
	    
	    //Part-time and temp employees receive 30 minutes
	    lunchDuration = 30;
	} else{
	    
	    //Preserve the original shift lunch duration
	    lunchDuration = daily.getLunchDuration();
	}

        LocalDateTime lunchStop = lunchStart.plusMinutes(lunchDuration);
        
        int interval = daily.getRoundInterval();
        int grace = daily.getGracePeriod();
        int dock = daily.getDockPenalty();
        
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
        
        if (minutesIntoInterval < interval / 2){
            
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

    /**
     * <p>Generates a formatted string of the original, unadjusted punch data.</p>
     *
     * @return a string containing the badge ID, punch type, and original timestamp
     */
    public String printOriginal(){
        
        //Defines the date and time format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");
        
        return String.format("#%s %s: %s", badge.getId(), punchType, originalTimeStamp.format(formatter).toUpperCase());
        
    }
    
    /**
     * <p>Generates a formatted string of the adjusted punch data, including the adjustment type.</p>
     *
     * @return a string containing the badge ID, punch type, adjusted timestamp, and adjustment reason
     */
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

    /**
     * <p>Returns a string representation of the punch using the original timestamp.</p>
     *
     * @return a formatted string containing the original punch data
     */
    @Override
    public String toString(){
        
        return printOriginal();
        
    }
    //Convert a Punch into JSON using DAOUtility
    public String toJson() {

        return DAOUtility.punchToJSON(this);

    }
        //Return the original timestamp for the unit test
    public LocalDateTime getOriginaltimestamp() {

        return getOriginalTimeStamp();

    }
    
}
