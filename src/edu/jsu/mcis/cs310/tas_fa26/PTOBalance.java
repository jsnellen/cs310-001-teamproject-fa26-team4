/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;

/**
 *
 * @author paris
 */
public class PTOBalance {

    private final int employeeId;
    private double availableHours;

    public PTOBalance(int employeeId, double availableHours) {

        if (employeeId <= 0 || !Double.isFinite(availableHours)
                || availableHours < 0) {
            throw new IllegalArgumentException("Invalid PTO balance");
        }

        this.employeeId = employeeId;
        this.availableHours = availableHours;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public double getAvailableHours() {
        return availableHours;
    }

    // Add earned PTO hours
    public void addHours(double hours) {
        if (!Double.isFinite(hours) || hours <= 0) {
            throw new IllegalArgumentException("Invalid PTO hours");
        }

        availableHours += hours;
    }

    // Check whether enough PTO is available
    public boolean hasEnoughHours(double hours) {
        return Double.isFinite(hours)
                && hours > 0
                && availableHours >= hours;
    }

    // Deduct PTO hours
    public void useHours(double hours) {
        if (!hasEnoughHours(hours)) {
            throw new IllegalArgumentException("Not enough PTO hours");
        }

        availableHours -= hours;
    }
}