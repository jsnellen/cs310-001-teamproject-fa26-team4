package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


//Author: Rylee Moore

public class Schedule {
    
    //Store all of the schedule entries in memory
    private final List<ScheduleEntry> entries = new ArrayList<>();
    
    //Add an employee to a shift on a specific date or return flase if the employee is already assigned that day
    public boolean addAssignment(int employeeId, int shiftId, LocalDate workDate){
	
	//Check whether this employee is already scheduled that day
	for(ScheduleEntry entry : entries){
	    
	    if(entry.getEmployeeId() == employeeId && entry.getWorkDate().equals(workDate)){
		
		return false;
		
	    }
	}
	
	//Create and store the new assignment
	entries.add(new ScheduleEntry(employeeId, shiftId, workDate));
	
	return true;
    }
    
    //Return all assignments for a particular date
    public List<ScheduleEntry> getAssignment(LocalDate workDate){
	
	List<ScheduleEntry> dailySchedule = new ArrayList<>();
	
	for(ScheduleEntry entry : entries){
	    
	    if(entry.getWorkDate().equals(workDate)){
		
		dailySchedule.add(entry);
		
	    }
	    
	}
	
	return dailySchedule;
    }
    
    //Display the entire schedule
    public void displaySchedule() {

        if (entries.isEmpty()) {
	    
            System.out.println("The schedule is empty.");
            return;
	    
        }

        System.out.println("\n===== WORK SCHEDULE =====");

        for (ScheduleEntry entry : entries) {
	    
            System.out.println(entry);
	    
        }

        System.out.println("=========================");
	
    }

    //Return the total number of assignments
    public int getAssignmentCount() {
	
        return entries.size();
	
    }

    //Remove all assignments from the in-memory schedule
    public void clearSchedule() {
	
        entries.clear();
	
    }
}
