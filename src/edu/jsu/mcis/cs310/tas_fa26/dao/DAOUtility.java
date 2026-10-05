package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.time.*;
import java.util.*;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import com.github.cliftonlabs.json_simple.*;
import java.utill.ArrayList;


/**
 * 
 * Utility class for DAOs.  This is a final, non-constructable class containing
 * common DAO logic and other repeated and/or standardized code, refactored into
 * individual static methods.
 * 
 */

/*This method should accept a list of Punch 
objects and a Shift object as arguments, and should 
determine the total number of minutes accrued by the employee.  
The list of punches represents all punches entered by the employee 
within a single day.  Within this list, all of the punches should
already have been adjusted according to the employee's shift rule set.*/
public final class DAOUtility {
    public static int calculateTotalMinutes(ArrayList<Punch>dailypunchlist, Shift shift){
        ArrayList<Punch> dailypunchlist = new ArrayList<Punch>();
       
    };

}

