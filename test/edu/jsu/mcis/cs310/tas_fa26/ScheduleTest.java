package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import edu.jsu.mcis.cs310.tas_fa26.dao.ShiftDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.EmployeeDAO;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ScheduleTest {
    
    public static void main(String[] args){
	
	//Read the user's choices from the console
	Scanner input = new Scanner(System.in);
	
	//Connect to the existing database
	DAOFactory daoFactory = new DAOFactory("tas.jdbc");
	
	//Get the existing DAOs
	EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
	ShiftDAO shiftDAO = daoFactory.getShiftDAO();
	
	//Create and empty schedule in Java memory
	Schedule schedule = new Schedule();
	
	boolean running = true;
	
	while(running){
	    
	    System.out.println("\n===== Schedule menu =====");
	    System.out.println("1. Add an assignment");
	    System.out.println("2. Display the schedule");
	    System.out.println("3. Display schedule for one date");
	    System.out.println("4. Clear the schedule");
	    System.out.println("5. Exit");
	    System.out.println("Choose an option: ");
	    
	    String choice = input.nextLine().trim();
	    
	    switch(choice){
		
		case "1":
		    try{
			
			//Ask which employee will work
			System.out.print("Enter employee ID: ");
			int employeeId = Integer.parseInt(input.nextLine().trim());
			
			//Verify that the employee exists
			if(employeeDAO.find(employeeId) == null){
			    
			    System.out.println("Employee not found.");
			    break;
			    
			}
			
			//Ask which shift the employee will work
			System.out.print("Enter shift ID: ");
			int shiftId = Integer.parseInt(input.nextLine().trim());
			
			//Verify that the shift exists
			if(shiftDAO.find(shiftId) == null){
			    
			    System.out.println("Shift not found.");
			    break;
			    
			}
			
			//Ask for the dat using YYYY-MM-DD format
			System.out.print("Enter work date (YYYY-MM-DD): ");
			LocalDate workDate = LocalDate.parse(input.nextLine().trim());
			
			//Add the assignment to the in-memory schedule
			boolean added = schedule.addAssignment(employeeId, shiftId, workDate);
			
			if(added){
			    
			    System.out.println("Assignment added successfully.");
			} else {
			    
			    System.out.println("This employee already has an " + "assignment on that date");
			}
			
		    }catch(NumberFormatException e){
			
			System.out.println("Employee ID and shift ID must be numbers.");
			
		    }catch(DateTimeParseException e){
			
			System.out.println("Invalid date. Use YYY-MM-DD.");
			
		    }catch(Exception e){
			
			System.out.println("Could not add assignment: " + e.getMessage());
			
		    }
		    
		    break;
		
		case "2":
		    
		    //Display every assignemt currly in memory
		    schedule.displaySchedule();
		    break;
		    
		case "3":
		    
		    try{
			
			//Ask which date the user wants to view
			System.out.print("Enter work date (YYYY-MM-DD): ");
			LocalDate workDate = LocalDate.parse(input.nextLine().trim());
			
			//Retrieve and display assignments for that date
			var dailySchedule = schedule.getAssignment(workDate);
			
			if(dailySchedule.isEmpty()){
			    
			    System.out.println("No assignments for " + workDate);
			    
			}else {
			    
			    System.out.println("\nSchedule for " + workDate + ":");
			    
			    for(ScheduleEntry entry : dailySchedule){
				
				System.out.println(entry);
				
			    }
			    
			}
			
		    }catch(DateTimeParseException e){
			
			System.out.println("Invalid date. Use YYYY-MM-DD.");
		    }
		    
		    break;
		    
		case "4":
		    
		    //Clear the in-memory schedule
		    schedule.clearSchedule();
		    System.out.println("Schedule cleared");
		    break;
		    
		case "5":
		    
		    //Exit without saving the schedule to the database
		    running = false;
		    System.out.println("Exiting. The in-memory schedule will be lost.");
		    break;
		    
		default:
		    
		    System.out.println("Invalid choice. Enter a number from 1 to 5.");
		    break;
	    }
	}
	
	//Close the console input
	input.close();
	
    }
}
