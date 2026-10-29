package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDate;


//Author: Rylee Moore

public class ScheduleEntry {
    
    //The database ID of the employee assigned to the shift
    private final int employeeId;
    
    //The ID of the shift the employee will work
    private final int shiftId;
    
    //The date the employee is scheduled to work
    private final LocalDate workDate;
    
    //Create a schedule entry with the employee, shift, and date
    public ScheduleEntry(int employeeId, int shiftId, LocalDate workDate){
	
	this.employeeId = employeeId;
	this.shiftId = shiftId;
	this.workDate = workDate;
    }
    
    //Return all of the variables that you just made
    public int getEmployeeId(){
	
	return employeeId;
	
    }
    
    public int getShiftId(){
	
	return shiftId;
	
    }
    
    public LocalDate getWorkDate(){
	
	return workDate;
	
    }
    
    //Return a readable description of the scheduled shift
    @Override
    public String toString(){
	
	return "Employee #" + employeeId + " | Shift #" + shiftId + " | Date: " + workDate;
	
    }
    
}
