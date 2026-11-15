package edu.jsu.mcis.cs310.tas_fa26;

import java.math.BigDecimal;

/**
 *
 * @author rylee
 */
public class PayrollResult {
    
    private final Employee employee;
    private final int totalMinutes;
    private final int regularMinutes;
    private final int overtimeMinutes;
    private final BigDecimal regularPay;
    private final BigDecimal overtimePay;
    private final BigDecimal totalPay;
    
    public PayrollResult(Employee employee, int totalMinutes, int regularMinutes, int overtimeMinutes, BigDecimal regularPay, BigDecimal overtimePay, BigDecimal totalPay){
	
	this.employee = employee;
	this.totalMinutes = totalMinutes;
	this.regularMinutes = regularMinutes;
	this.overtimeMinutes = overtimeMinutes;
	this.regularPay = regularPay;
	this.overtimePay = overtimePay;
	this.totalPay = totalPay;
	
    }
    
    public Employee getEmployee(){
	
	return employee;
	
    }
    
    public int getTotalMinutes(){
	
	return totalMinutes;
	
    }
    
    public int getRegularMinutes(){
	
	return regularMinutes;
	
    }
    
    public int getOvertimeMinutes(){
	
	return overtimeMinutes;
	
    }
    
    public BigDecimal getRegularPay(){
	
	return regularPay;
	
    }
    
     public BigDecimal getOvertimePay(){
	
	return overtimePay;
	
    }
     
      public BigDecimal getTotalPay(){
	
	return totalPay;
	
    }
      
    @Override
    public String toString(){
	
	return "Employee: " + employee.getFirstname() + " " + employee.getLastname() + "\nDepartment: " + employee.getDepartment().getDescription() + "\nTotal Hours: " + totalMinutes / 60.0 + "\nRegular Hours: " + regularMinutes / 60.0 + "\nOvertime Hours: " + overtimeMinutes / 60.0 + "\nRegular Pay: $" + regularPay + "\nOvertime Pay: $" + overtimePay + "\nTotal Pay: $" + totalPay;
	
    }
}
