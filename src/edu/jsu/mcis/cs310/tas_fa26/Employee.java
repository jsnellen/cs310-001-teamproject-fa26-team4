
package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOUtility;

/**
 * <p>Represents an employee, storing their personal details, active status, and organizational assignments.</p>
 *
 * @author paris
 */


public class Employee {
    
    // Stores the employees information and other TAS objects
    
    private final int id;
    private final String firstname;
    private final String middlename;
    private final String lastname;
    private final LocalDateTime active;
    private final Badge badge;
    private final Department department;
    private final Shift shift;
    private final EmployeeType type;
    
    // Creates an employee object using information from the database 
    
    /**
     * <p>Constructs a new Employee instance.</p>
     *
     * @param id          the unique numeric identifier for the employee
     * @param firstname   the employee's first name
     * @param middlename  the employee's middle name
     * @param lastname    the employee's last name
     * @param active      the timestamp indicating when the employee became active
     * @param badge       the badge assigned to the employee
     * @param department  the department to which the employee is assigned
     * @param shift       the shift schedule assigned to the employee
     * @param type        the employment type designation (e.g., full-time, part-time)
     */
    public Employee(int id, String firstname, String middlename, String lastname, 
            LocalDateTime active, Badge badge, Department department, Shift shift, EmployeeType type) {
        
        this.id = id;
        this.firstname = firstname;
        this.middlename = middlename;
        this.lastname = lastname;
        this.active = active;
        this.badge = badge;
        this.department = department;
        this.shift = shift;
        this.type = type;
    }
    

// Getters for employee's information

    /**
     * <p>Retrieves the employee identifier.</p>
     *
     * @return the employee ID
     */

    public int getID() {
        return id;
    }
    
    /**
     * <p>Retrieves the employee's first name.</p>
     *
     * @return the first name
     */
    public String getFirstname() {
        return firstname;
    }
    
    /**
     * <p>Retrieves the employee's middle name.</p>
     *
     * @return the middle name
     */
    public String getMiddlename(){
        return middlename;
    }
    
    /**
     * <p>Retrieves the employee's last name.</p>
     *
     * @return the last name
     */
    public String getLastname() {
        return lastname;
    }
    
    /**
     * <p>Retrieves the active timestamp for the employee.</p>
     *
     * @return the active timestamp
     */
    public LocalDateTime getActive() {
        return active; 
    }
    
    /**
     * <p>Retrieves the assigned security badge.</p>
     *
     * @return the employee badge
     */
    public Badge getBadge() {
        return badge;
    }
    
    /**
     * <p>Retrieves the assigned department.</p>
     *
     * @return the department
     */
    public Department getDepartment () {
        return department;
    }
    
    /**
     * <p>Retrieves the assigned working shift.</p>
     *
     * @return the shift
     */
    public Shift getShift() {
        return shift;
    }
    
    /**
     * <p>Retrieves the employment type categorization.</p>
     *
     * @return the employee type
     */
    public EmployeeType getType() {
        return type;
    }
    
    
    // Formats the employee's information for required TAS display 

    /**
     * <p>Returns a formatted string representation of the employee's core data.</p>
     *
     * @return a string containing the employee ID, full name, badge ID, type, department, and active date
     */
    
    @Override
    public String toString() {
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        
        StringBuilder s = new StringBuilder();
        
        s.append("ID #").append(id).append(": ");
        s.append(badge.getDescription());
        s.append(" (#").append(badge.getId()).append("), ");
        s.append("Type: ").append(type).append(", ");
        s.append("Department: ").append(department.getDescription()).append(", ");
         s.append("Active: ").append(active.format(formatter));
         
         return s.toString();

        
    }
    //Convert the Employee into JSON using DAOUtility
    public String toJson() {

        return DAOUtility.employeeToJSON(this);

    }
}


