package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Punch {
    
    //Create your variables
    private Integer id;
    private Integer terminalID;
    private Badge badge;
    private LocalDateTime originalTimeStamp;
    private LocalDateTime adjustedTimeStamp;
    private EventType punchType;
    private PunchAdjustmentType adjustmentType;
    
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
    
    //Create a readable String using the original timestamp
    public String printOriginal(){
        
        //Defines the date and time format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");
        
        return String.format("%s %s: %s", badge, punchType, originalTimeStamp.format(formatter).toUpperCase());
    }
    
    //Use printOriginal() for default String
    @Override
    public String toString(){
        return printOriginal();
    }
    
}
