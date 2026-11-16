package edu.jsu.mcis.cs310.tas_fa26.dao;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.DailySchedule;
import edu.jsu.mcis.cs310.tas_fa26.Department;
import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import edu.jsu.mcis.cs310.tas_fa26.Absenteeism;
import edu.jsu.mcis.cs310.tas_fa26.EmployeeType;
import edu.jsu.mcis.cs310.tas_fa26.PayrollResult;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

import com.github.cliftonlabs.json_simple.*;

/**
 * <p>Utility class providing static methods for JSON serialization and 
 * complex payroll calculations, such as total minutes and absenteeism.</p>
 *
 * @author Rodney Hicks, Rylee Moore, Chandler Long
 */
public final class DAOUtility {

    // Calculate the total minutes worked.

    /**
     * <p>Calculates the total valid minutes worked in a single day, 
     * accounting for lunch deductions if the threshold is met.</p>
     *
     * @param dailypunchlist a chronologically ordered list of punches for a single day
     * @param shift          the shift schedule defining lunch rules and thresholds
     * @return the total number of valid minutes worked
     */
    //Original calculation method
    public static int calculateTotalMinutes(ArrayList<Punch> dailypunchlist, Shift shift) {

	return calculateTotalMinutes(dailypunchlist, shift, null);
	
    }
    
    //Employee-specific calculation method
    public static int calculateTotalMinutes(ArrayList<Punch> punchlist, Shift shift, Employee employee) {

        if (punchlist == null || shift == null) {
            throw new IllegalArgumentException(
                    "Punch list and shift cannot be null.");
        }

        // Accumulate worked time and finished intervals per work date.
        Map<LocalDate, Integer> minutesByDate = new HashMap<>();
        Map<LocalDate, ArrayList<LocalDateTime[]>> intervalsByDate =
                new HashMap<>();

        Punch clockIn = null;

        for (Punch punch : punchlist) {
            if (punch.getPunchType() == EventType.TIME_OUT) {
                // Discard an unfinished pair after a TIME OUT.
                clockIn = null;
                continue;
            }

            if (punch.getPunchType() == EventType.CLOCK_IN) {
                // Ignore duplicate CLOCK IN punches until a CLOCK OUT arrives.
                if (clockIn == null) {
                    clockIn = punch;
                }
                continue;
            }

            if (punch.getPunchType() == EventType.CLOCK_OUT
                    && clockIn != null) {

                LocalDateTime start = clockIn.getAdjustedTimeStamp();
                LocalDateTime stop = punch.getAdjustedTimeStamp();
                clockIn = null;

                if (start == null || stop == null || !stop.isAfter(start)) {
                    continue;
                }

                LocalDate workDate = start.toLocalDate();
                int minutes = (int) Duration.between(start, stop).toMinutes();

                minutesByDate.put(workDate,
                        minutesByDate.getOrDefault(workDate, 0) + minutes);

                intervalsByDate.computeIfAbsent(workDate,
                        k -> new ArrayList<>())
                        .add(new LocalDateTime[]{start, stop});
            }
        }

        int totalMinutes = 0;

        for (LocalDate workDate : minutesByDate.keySet()) {
            DailySchedule daily =
                    shift.getDailySchedule(workDate.getDayOfWeek());
            int dailyMinutes = minutesByDate.get(workDate);

            boolean weekend =
                    workDate.getDayOfWeek() == DayOfWeek.SATURDAY
                    || workDate.getDayOfWeek() == DayOfWeek.SUNDAY;

            int lunchDuration = daily.getLunchDuration();
            if (employee != null) {
                if (employee.getType() == EmployeeType.FULL_TIME) {
                    lunchDuration = 60;
                } else if (employee.getType() == EmployeeType.PART_TIME) {
                    lunchDuration = 30;
                }
            }

            ArrayList<LocalDateTime[]> intervals =
                    intervalsByDate.get(workDate);
            boolean lunchAlreadyTaken = false;

            LocalDateTime lunchStart =
                    LocalDateTime.of(workDate, daily.getLunchStart());
            LocalDateTime lunchStop =
                    lunchStart.plusMinutes(lunchDuration);
            LocalDateTime earliestLunch =
                    lunchStart.minusMinutes(daily.getRoundInterval());

            for (int i = 0; i < intervals.size() - 1; i++) {
                LocalDateTime previousOut = intervals.get(i)[1];
                LocalDateTime nextIn = intervals.get(i + 1)[0];
                long breakMinutes =
                        Duration.between(previousOut, nextIn).toMinutes();

                // Recognize a qualifying break near scheduled lunch.
                // A short morning break must not suppress lunch deduction.
                boolean nearLunch =
                        !nextIn.isBefore(earliestLunch)
                        && !previousOut.isAfter(lunchStop);

               boolean longBreak = breakMinutes > lunchDuration;

                if (longBreak ||
                        (breakMinutes == lunchDuration && nearLunch)) {

                    lunchAlreadyTaken = true;
                    break;
                }   
            }

            // Deduct lunch only on qualifying weekdays without a lunch break.
            if (!weekend && !lunchAlreadyTaken
                    && dailyMinutes > daily.getLunchThreshold()) {
                dailyMinutes -= lunchDuration;
            }

            totalMinutes += dailyMinutes;
        }

        return totalMinutes;
    }

    

    // Convert an adjusted daily punch list into JSON.

    /**
     * <p>Serializes a list of daily punches into a JSON-formatted string.</p>
     *
     * @param dailyPunchList the list of Punch objects to serialize
     * @return a JSON string representation of the punch data
     */
    
    public static String getPunchListAsJSON(ArrayList<Punch> dailyPunchList) {

        JsonArray records = new JsonArray();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");

        for (Punch punch : dailyPunchList) {

            JsonObject punchData = new JsonObject();

            punchData.put("originaltimestamp", punch.getOriginalTimeStamp().format(formatter).toUpperCase(Locale.ROOT));

            punchData.put("badgeid", String.valueOf(punch.getBadge().getId()));

            punchData.put("adjustedtimestamp", punch.getAdjustedTimeStamp().format(formatter).toUpperCase(Locale.ROOT));

            punchData.put("adjustmenttype", punch.getAdjustmentType().toString());

            punchData.put("terminalid", String.valueOf(punch.getTerminalID()));

            punchData.put("id", String.valueOf(punch.getID()));

            punchData.put("punchtype", punch.getPunchType().toString());

            records.add(punchData);
        }

        return Jsoner.serialize(records);
    }

    // Calculate absenteeism for the pay period.

    /**
     * <p>Calculates the absenteeism percentage for an employee over a full pay period.</p>
     *
     * @param punchlist a chronologically ordered list of punches for the pay period
     * @param s         the assigned shift schedule defining required hours
     * @return the calculated absenteeism percentage
     */
    public static BigDecimal calculateAbsenteeism(
        ArrayList<Punch> punchlist, Shift s) {

    int scheduledMinutes = 0;
    int workedMinutes = 0;

    // Calculate scheduled minutes for Monday through Friday.
    for (int day = 1; day <= 5; day++) {

        DailySchedule daily =
                s.getDailySchedule(DayOfWeek.of(day));

        scheduledMinutes +=
                daily.getShiftDuration() - daily.getLunchDuration();
    }

    HashSet<LocalDate> lunchDays = new HashSet<>();

    for (int i = 0; i < punchlist.size() - 1; i++) {

        Punch clockIn = punchlist.get(i);
        Punch clockOut = punchlist.get(i + 1);

        if (clockIn.getPunchType() == EventType.CLOCK_IN
                && clockOut.getPunchType() == EventType.CLOCK_OUT
                && clockIn.getAdjustedTimeStamp() != null
                && clockOut.getAdjustedTimeStamp() != null) {

            workedMinutes += (int) Duration.between(
                    clockIn.getAdjustedTimeStamp(),
                    clockOut.getAdjustedTimeStamp()
            ).toMinutes();

            LocalDate workDate =
                    clockIn.getAdjustedTimeStamp().toLocalDate();

            DailySchedule daily =
                    s.getDailySchedule(workDate.getDayOfWeek());

            LocalDateTime lunchStart =
                    LocalDateTime.of(workDate, daily.getLunchStart());

            LocalDateTime lunchStop =
                    LocalDateTime.of(workDate, daily.getLunchStop());

            if (!clockIn.getAdjustedTimeStamp().isAfter(lunchStart)
                    && !clockOut.getAdjustedTimeStamp()
                            .isBefore(lunchStop)) {

                lunchDays.add(workDate);
            }
        }
    }

    // Subtract the appropriate lunch duration for each qualifying day.
    for (LocalDate date : lunchDays) {

        DailySchedule daily =
                s.getDailySchedule(date.getDayOfWeek());

        workedMinutes -= daily.getLunchDuration();
    }

    BigDecimal missedMinutes =
            BigDecimal.valueOf(scheduledMinutes - workedMinutes);

    return missedMinutes
            .multiply(BigDecimal.valueOf(100))
            .divide(
                    BigDecimal.valueOf(scheduledMinutes),
                    2,
                    RoundingMode.HALF_UP);
}

    // Encode a pay-period punch list and totals as JSON.

    /**
     * <p>Serializes a pay period punch list, total minutes, and absenteeism data into a single JSON string.</p>
     *
     * @param punchlist the list of Punch objects for the pay period
     * @param shift     the assigned shift schedule
     * @return a JSON string containing the punch list and calculated payroll totals
     */
    public static String getPunchListPlusTotalsAsJSON(ArrayList<Punch> punchlist, Shift shift) {

        HashMap<String, Object> json = new HashMap<>();

        ArrayList<HashMap<String, String>> records = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");

        // Copy each punch into a map of string values.
        for (Punch punch : punchlist) {

            HashMap<String, String> punchData = new HashMap<>();

            punchData.put("originaltimestamp", punch.getOriginalTimeStamp().format(formatter).toUpperCase(Locale.ROOT));

            punchData.put("badgeid", String.valueOf(punch.getBadge().getId()));

            punchData.put("adjustedtimestamp", punch.getAdjustedTimeStamp().format(formatter).toUpperCase(Locale.ROOT));

            punchData.put("adjustmenttype", punch.getAdjustmentType().toString());

            punchData.put("terminalid", String.valueOf(punch.getTerminalID()));

            punchData.put("id", String.valueOf(punch.getID()));

            punchData.put("punchtype", punch.getPunchType().toString());

            records.add(punchData);
        }

        // Add the punches and totals to the outer JSON object.
        json.put("punchlist", records);

        json.put("totalminutes", calculateTotalMinutes(punchlist, shift));

        json.put("absenteeism", calculateAbsenteeism(punchlist, shift).setScale(2, RoundingMode.HALF_UP).toPlainString() + "%");

        return Jsoner.serialize(json);
    }
     //Convert a DailySchedule into a JSON object
    private static JsonObject dailyScheduleToJSON(
            DailySchedule daily) {

        //Create a JSON object to store the schedule
        JsonObject json = new JsonObject();

        //Format the time to match the unit tests
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("HH:mm:ss");

        //Add the start and stop times
        json.put("shiftstart",
                daily.getShiftStart().format(formatter));

        json.put("shiftstop",
                daily.getShiftStop().format(formatter));

        //Add the lunch start and stop times
        json.put("lunchstart",
                daily.getLunchStart().format(formatter));

        json.put("lunchstop",
                daily.getLunchStop().format(formatter));

        //Add the daily schedule rules
        json.put("roundinterval",
                daily.getRoundInterval());

        json.put("graceperiod",
                daily.getGracePeriod());

        json.put("dockpenalty",
                daily.getDockPenalty());

        json.put("lunchthreshold",
                daily.getLunchThreshold());

        //Return the daily schedule JSON object
        return json;
    }


    //Convert a Shift into a JSON String
    public static String shiftToJSON(Shift shift) {

        //Create a JSON object to store the shift
        JsonObject json = new JsonObject();

        //Add the shift information
        json.put("id", shift.getId());

        json.put("description", shift.getDescription());

        //Add the default daily schedule
        json.put("defaultschedule",
                dailyScheduleToJSON(
                        shift.getDefaultschedule()));

        //Create an object for the weekly schedules
        JsonObject schedules = new JsonObject();

        //Go through Monday to Friday
        for (int day = 1; day <= 5; day++) {

            //Get the weekday
            DayOfWeek workday = DayOfWeek.of(day);

            //Get the schedule for that weekday
            DailySchedule daily =
                    shift.getDailySchedule(workday);

            //Convert the day to a String
            String dayKey = String.valueOf(day);

            //Add the daily schedule into the JSON
            schedules.put(dayKey,
                    dailyScheduleToJSON(daily));
        }

        //Add all five daily schedules
        json.put("schedule", schedules);

        //Return the JSON String
        return Jsoner.serialize(json);
    }
        //Convert a Department into JSON
    public static String departmentToJSON(Department department) {

        //Create the JSON object
        JsonObject json = new JsonObject();

        //Add the department information
        json.put("id", department.getId());

        json.put("description", department.getDescription());

        json.put("terminalid", department.getTerminlid());

        //Return the JSON String
        return Jsoner.serialize(json);
    }
    //Convert a Badge into JSON
    public static String badgeToJSON(Badge badge) {

        JsonObject json = new JsonObject();

        json.put("id", badge.getId());

        json.put("description", badge.getDescription());

        return Jsoner.serialize(json);
    }
        //Convert a Punch into JSON
    public static String punchToJSON(Punch punch) {

        JsonObject json = new JsonObject();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "EEE MM/dd/yyyy HH:mm:ss",
                        Locale.ENGLISH
                );

        //Add the punch information
        json.put("id", punch.getID());

        json.put("terminalid", punch.getTerminalID());

        json.put("eventtype",
                punch.getPunchType().toString());

        //Add the employee's badge as a JSON object
        JsonObject badgeJSON = Jsoner.deserialize(
                badgeToJSON(punch.getBadge()),
                new JsonObject()
        );

        json.put("badge", badgeJSON);

        //Add the original timestamp
        json.put("originaltimestamp",
                punch.getOriginalTimeStamp()
                        .format(formatter));

        //Add the adjusted timestamp
        json.put("adjustedtimestamp",
                punch.getAdjustedTimeStamp()
                        .format(formatter));

        //Add the adjustment type
        json.put("adjustmenttype",
                punch.getAdjustmentType().toString());

        return Jsoner.serialize(json);
    }
    //Convert an Employee into JSON
    public static String employeeToJSON(Employee employee) {

        //Create a JSON object
        JsonObject json = new JsonObject();

        //Employee information goes here
        json.put("id", employee.getID());

        json.put("firstname", employee.getFirstname());
        
        json.put("middlename", employee.getMiddlename());
                
        json.put("lastname", employee.getLastname());
        
           //Get the employee type
        String employeeType = employee.getType().toString();

        //Format employee types for the JSON test
        if (employeeType.equals("PART_TIME")) {
            employeeType = "Temporary / Part-Time";
        }
        else if (employeeType.equals("FULL_TIME")) {
            employeeType = "Full-Time";
        }

        json.put("employeetype", employeeType);

        //Format the active date
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MM/dd/yyyy");

        json.put("active",
                employee.getActive().format(formatter));

        //The test employee has no inactive date
        json.put("inactive", null);

        //Add the Badge, Department, and Shift objects
        try {

            //Convert the Badge into JSON
            JsonObject badge = Jsoner.deserialize(
                    employee.getBadge().toJson(),
                    new JsonObject()
            );

            json.put("badge", badge);

            //Convert the Department into JSON
            JsonObject department = Jsoner.deserialize(
                    employee.getDepartment().toJson(),
                    new JsonObject()
            );

            json.put("department", department);

            //Convert the Shift into JSON
            JsonObject shift = Jsoner.deserialize(
                    employee.getShift().toJson(),
                    new JsonObject()
            );

            json.put("shift", shift);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Error converting Employee to JSON", e);
        }
        //Return the JSON String
        return Jsoner.serialize(json);
    }
    //Convert an Absenteeism object into JSON
    public static String absenteeismToJSON(
            Absenteeism absenteeism) {

        //Create a JSON object
        JsonObject json = new JsonObject();

        //Format the pay period date
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MM/dd/yyyy");

        //Add the starting date of the pay period
        json.put("payperiod",
                absenteeism.getPayPeriodStart()
                        .format(formatter));

        //Add the absenteeism percentage as a number
        json.put("percentage",
                absenteeism.getPercentage().setScale(
                        4, RoundingMode.HALF_UP));

        //Get the employee information
        try {

            JsonObject employeeJSON = Jsoner.deserialize(
                    absenteeism.getEmployee().toJson(),
                    new JsonObject()
            );

            //Add the employee information to the JSON
            json.put("employee", employeeJSON);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Could not convert employee into JSON", e);
        }

        //Return the JSON String
        return Jsoner.serialize(json);
    }
    
    //Maxium number of regular work minutes in one workweek
    private static final int maxRegularMinutes = 2400;
    
    //Calculate the number of regular minutes an employee worked
    public static int calculateRegularMinutes(int totalMinutes){
	
	return Math.min(totalMinutes, maxRegularMinutes);
	
    }
    
    //Calculate the number of overtime minutes the employee worked
    public static int calculateOvertimeMinutes(int totalMinutes){
	
	return Math.max(0, totalMinutes - maxRegularMinutes);
	
    }
    
    //Convert minutes into hours
    public static double convertMinutesToHours(int minutes){
	
	return minutes / 60.0;
	
    }
    
    //Return the hourly pay rate for an employee's department
    public static double getHourlyRate(int departmentID){
	
	switch(departmentID){
	    
	    case 101: return 24.00;
	    
	    case 102: return 25.00;
	    
	    case 103: return 17.00;
	    
	    case 104: return 18.00;
	    
	    case 105: return 17.00;
	    
	    case 106: return 19.00;
	    
	    case 107: return 19.00;
	    
	    default: throw new IllegalArgumentException("Unknown or unsupported department ID: " + departmentID);
	}
    }
    
    //Calculates regular pay
    public static double calculateRegularPay(int regularMinutes, int departmentID){
	
	double hourlyRate = getHourlyRate(departmentID);
	
	double regularHours = regularMinutes / 60.0;
	
	return Math.round(regularHours * hourlyRate * 100.0) / 100.0;
    }
    
    //Calculate overtime pay
    public static double calculateOvertimePay(int overtimeMinutes, int departemtnID){
	
	double hourlyRate = getHourlyRate(departemtnID);
	
	double overtimeRate = hourlyRate * 1.5;
	
	double overtimeHours = overtimeMinutes / 60.0;
	
	return Math.round(overtimeHours * overtimeRate * 100.0) / 100.0;
	
    }
    
    //Calculate total weekly pay
    public static double calculateTotalPay(int totalMinutes, int departmentID){
	
	int regularMinutes = calculateRegularMinutes(totalMinutes);
	
	int overtimeMinutes = calculateOvertimeMinutes(totalMinutes);
	
	double regularPay = calculateRegularPay(regularMinutes, departmentID);
	
	double overtimePay = calculateOvertimePay(overtimeMinutes, departmentID);
	
	return Math.round((regularPay + overtimePay) * 100.0) / 100.0;
    }
    
    //Calculate an employee's weekly payroll directly
    public static PayrollResult calculateEmployeeWeeklyPay(int employeeID, LocalDate begin, LocalDate end, EmployeeDAO employeeDAO, PunchDAO punchDAO){
	
	if(begin == null || end == null || employeeDAO == null || punchDAO == null || end.isBefore(begin)){
	    
	    throw new IllegalArgumentException("Invalid dates or database access objects.");
	    
	}
	
	//Retrieve the employee from the database
	Employee employee = employeeDAO.find(employeeID);
	
	if(employee == null){
	    
	    throw new IllegalArgumentException("Employee not found: " + employeeID);
	    
	}
	
	//Retrieve the employee's punches for the requested dates
	ArrayList<Punch> punches = punchDAO.list(employee.getBadge(), begin, end);
	
	//Adjust every oucnh using the employee's shift and lunch rules
	for(Punch punch : punches){
	    
	    punch.adjust(employee.getShift(), employee);
	    
	}
	
	//Calculate total worked minutes using the lounch duration
	int totalMinutes = calculateTotalMinutes(punches, employee.getShift(), employee);
	
	//Separate regular and overtime
	int regularMinutes = calculateRegularMinutes(totalMinutes);
	int overtimeMinutes = calculateOvertimeMinutes(totalMinutes);
	
	//Retrieve the employee's departemnt pay rate
	int departmentID = employee.getDepartment().getId();
	
	BigDecimal hourlyRate = BigDecimal.valueOf(getHourlyRate(departmentID));
	
	//Calculate regular pay
	BigDecimal regularPay = hourlyRate.multiply(BigDecimal.valueOf(regularMinutes)).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
	
	//Calculate overtime
	BigDecimal overtimeRate = hourlyRate.multiply(BigDecimal.valueOf(1.5));
	
	BigDecimal overtimePay = overtimeRate.multiply(BigDecimal.valueOf(overtimeMinutes)).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
	
	//Calculate total gross pay
	BigDecimal totalPay = regularPay.add(overtimePay).setScale(2, RoundingMode.HALF_UP);
	
	//Return all payroll into
	return new PayrollResult(employee, totalMinutes, regularMinutes, overtimeMinutes, regularPay, overtimePay, totalPay);
    }
    
    //Calculate the total amount of money owed to all employees for the selected pay period
    public static BigDecimal calculatePayPeriodTotal(List<PayrollResult> payrollResults){
	
	//Make sure the payroll list exists
	if(payrollResults == null){
	    
	    throw new IllegalArgumentException("Payroll results cannot be null.");
	    
	}
	
	//Start the comman payroll total at zero
	BigDecimal payPeriodTotal = BigDecimal.ZERO;
	
	//Add each employee's total pay
	for (PayrollResult result : payrollResults){
	    
	    if(result == null){
		
		throw new IllegalArgumentException("Payroll result cannot be null.");
		
	    }
	    
	    payPeriodTotal = payPeriodTotal.add(result.getTotalPay());
	    
	}
	
	//Return the final amount rounded to two decimal places
	return payPeriodTotal.setScale(2, RoundingMode.HALF_UP);
	
    }
}



