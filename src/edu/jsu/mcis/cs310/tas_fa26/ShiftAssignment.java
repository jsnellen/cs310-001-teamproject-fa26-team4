
package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDate;

/**
 * <p>Represents a specific shift assignment for an employee on a given date.</p>
 *
 * @author Rylee Moore
 */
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

    /**
     * <p>Constructs a new ShiftAssignment instance.</p>
     *
     * @param id         the unique identifier for the assignment record
     * @param employeeId the unique identifier of the assigned employee
     * @param shiftId    the unique identifier of the scheduled shift
     * @param workDate   the specific calendar date of the assignment
     */
    public ShiftAssignment(int id, int employeeId, int shiftId, LocalDate workDate){
        
        this.id = id;
        this.employeeId = employeeId;
        this.shiftId = shiftId;
        this.workDate = workDate;
        
    }
    
    //Return all of the variables you just made

    /**
     * <p>Retrieves the assignment identifier.</p>
     *
     * @return the assignment ID
     */
    public int GetId(){
        return id;
    }
    
    /**
     * <p>Retrieves the identifier of the assigned employee.</p>
     *
     * @return the employee ID
     */
    public int GetEmployeeId(){
        return employeeId;
    }
    
    /**
     * <p>Retrieves the identifier of the assigned shift.</p>
     *
     * @return the shift ID
     */
    public int GetShiftId(){
        return shiftId;
    }
    
    /**
     * <p>Retrieves the specific date of the assignment.</p>
     *
     * @return the assigned work date
     */
    public LocalDate GetWorkDate(){
        return workDate;
    }
    
    //Create a readable description of the assignment

    /**
     * <p>Returns a formatted string representation of the shift assignment.</p>
     *
     * @return a string containing the assignment ID, employee ID, shift ID, and work date
     */
    @Override
    public String toString(){
        
        return "Assignment #" + id + ": Employee #" + employeeId + ", Shift #" + shiftId + ", Date: " + workDate;
        
    }
    
}
