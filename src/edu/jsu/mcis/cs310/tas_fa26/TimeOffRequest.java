/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;
/**
 *
 * @author paris
 */
import java.time.LocalDate;

public class TimeOffRequest {

    private final int employeeId;
    private final LocalDate date;
    private final double hours;
    private final TimeOffType type;
    private TimeOffStatus status;

    // Create a new time-off request
    public TimeOffRequest(int employeeId, LocalDate date,
            double hours, TimeOffType type) {

        if (employeeId <= 0 || date == null || type == null
                || !Double.isFinite(hours) || hours <= 0 || hours > 24) {
            throw new IllegalArgumentException("Invalid time-off request");
        }

        this.employeeId = employeeId;
        this.date = date;
        this.hours = hours;
        this.type = type;
        this.status = TimeOffStatus.PENDING;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getHours() {
        return hours;
    }

    public TimeOffType getType() {
        return type;
    }

    public TimeOffStatus getStatus() {
        return status;
    }

    // Approve the request
    public void approve() {
        status = TimeOffStatus.APPROVED;
    }

    // Deny the request
    public void deny() {
        status = TimeOffStatus.DENIED;
    }

  // Approve PTO and deduct hours from the employee's balance
    public void approve(PTOBalance balance) {

        if (status != TimeOffStatus.PENDING) {
            throw new IllegalStateException("Request already processed");
        }

        if (type == TimeOffType.PTO) {

            if (balance == null ||
                    balance.getEmployeeId() != employeeId) {
                throw new IllegalArgumentException("Invalid PTO balance");
            }

            balance.useHours(hours);
        }

        status = TimeOffStatus.APPROVED;
    }

}


