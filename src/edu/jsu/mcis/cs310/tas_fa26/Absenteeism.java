
package edu.jsu.mcis.cs310.tas_fa26;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.time.format.DateTimeFormatter;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOUtility;
        
/**
 * <p>Represents the absenteeism record of an employee for a specific pay period.</p>
 *
 * @author Chandler
 */
public class Absenteeism {
    // Instance Fields
    private Employee employee;
    private LocalDate payPeriodStart;
    private BigDecimal percentage;
    
    // Constructor

    /**
     * <p>Constructs a new Absenteeism instance.</p>
     *
     * @param employee   the employee associated with this absenteeism record
     * @param payPeriod  a date within the pay period, which will be adjusted to the previous or same Sunday
     * @param percentage the calculated absenteeism percentage
     */
    public Absenteeism(Employee employee, LocalDate payPeriod, BigDecimal percentage) {
        this.employee = employee;
        // The actual date is payPeriod, the adjusted value is payPeriodStart
        this.payPeriodStart = payPeriod.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        this.percentage = percentage;
    }
    
    // Getters and Setters

    /**
     * <p>Retrieves the associated employee.</p>
     *
     * @return the employee record
     */
    public Employee getEmployee() {
        return employee;
    }
    
    /**
     * <p>Sets the associated employee.</p>
     *
     * @param employee the employee record to set
     */
    public void setEmployee(Employee employee) {
        this.employee = employee;
    }
    
    /**
     * <p>Retrieves the starting date of the pay period.</p>
     *
     * @return the pay period start date
     */
    public LocalDate getPayPeriodStart() {
        return payPeriodStart;
    }
    
    /**
     * <p>Sets the starting date of the pay period.</p>
     *
     * @param payPeriod the pay period start date to set
     */
    public void setPayPeriodStart(LocalDate payPeriod) {
        this.payPeriodStart = payPeriod.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
    }
    
    /**
     * <p>Retrieves the absenteeism percentage.</p>
     *
     * @return the absenteeism percentage
     */
    public BigDecimal getPercentage() {
        return percentage;
    }
    
    /**
     * <p>Sets the absenteeism percentage.</p>
     *
     * @param percentage the absenteeism percentage to set
     */
    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }
    
    // Formatting

    /**
     * <p>Returns a formatted string representation of the absenteeism record.</p>
     *
     * @return a string containing the badge ID, formatted pay period start date, and percentage
     */
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        return String.format("#%s (Pay Period Starting %s): %.2f%%",
                employee.getBadge().getId(),
                payPeriodStart.format(formatter),
                percentage.doubleValue());
    }
    //Convert the Absenteeism into JSON using DAOUtility
    public String toJson() {

        return DAOUtility.absenteeismToJSON(this);

    }
}
