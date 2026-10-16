package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDate;

public class ShiftAssignment {
    
    //Unidue ID for the assignment record in the database
    private final int id;
    
    //ID of employee who is assigned to work
    private final int employeeId;
    
    //ID of the shift the employee is assigned to work
    private final int shiftId;
    
    //The specific calender date the employee will work
    private final LocalDate workDate;
    
    //Create a ShiftAssignment object with the given information
    public ShiftAssignment(int id, int employeeId, int shiftId, LocalDate workDate){
        
        this.id = id;
        this.employeeId = employeeId;
        this.shiftId = shiftId;
        this.workDate = workDate;
        
    }
    
    //Return all of the variables you just made
    public int GetId(){
        
        return id;
        
    }
    
    public int GetEmployeeId(){
        
        return employeeId;
        
    }
    
    public int GetShiftId(){
        
        return shiftId;
        
    }
    
    public LocalDate GetWorkDate(){
        
        return workDate;
        
    }
    
    //Create a readable description of the assignment
    @Override
    public String toString(){
        
        return "Assignment #" + id + ": Employee #" + employeeId + ", Shift #" + shiftId + ", Date: " + workDate;
        
    }
    
}
