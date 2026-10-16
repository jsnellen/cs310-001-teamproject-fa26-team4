
package edu.jsu.mcis.cs310.tas_fa26;

/**
 *
 * @author chandler
 */

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.time.format.DateTimeFormatter;
        
public class Absenteeism {
    // Instance Fields
    private Employee employee;
    private LocalDate payPeriodStart;
    private BigDecimal percentage;
    
    // Constructor
    public Absenteeism(Employee employee, LocalDate payPeriod, BigDecimal percentage) {
        this.employee = employee;
        // The actual date is payPeriod, the adjusted value is payPeriodStart
        this.payPeriodStart = payPeriod.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        this.percentage = percentage;
    }
    
    // Getters and Setters
    public Employee getEmployee() {
        return employee;
    }
    
    public void setEmployee(Employee employee) {
        this.employee = employee;
    }
    
    public LocalDate getPayPeriodStart() {
        return payPeriodStart;
    }
    
    public void setPayPeriodStart(LocalDate payPeriod) {
        this.payPeriodStart = payPeriod.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
    }
    
    public BigDecimal getPercentage() {
        return percentage;
    }
    
    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }
    
    // Formatting
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        return String.format("#%s (Pay Period Starting %s): %.2f%%",
                employee.getBadge().getId(),
                payPeriodStart.format(formatter),
                percentage.doubleValue());
    }
}
