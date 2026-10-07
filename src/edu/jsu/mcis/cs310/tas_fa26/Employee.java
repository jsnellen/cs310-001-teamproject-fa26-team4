/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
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

    public int getID() {
        return id;
    }
    
    public String getFirstname() {
        return firstname;
    }
    
    public String getMiddlename(){
        return middlename;
    }
    
    public String getLastname() {
        return lastname;
    }
    
    public LocalDateTime getActive() {
        return active; 
    }
    
    public Badge getBadge() {
        return badge;
    }
    
    public Department getDepartment () {
        return department;
    }
    
    public Shift getShift() {
        return shift;
    }
    
    public EmployeeType getType() {
        return type;
    }
    
    
    // Formats the employee's information for required TAS display 
    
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
}


