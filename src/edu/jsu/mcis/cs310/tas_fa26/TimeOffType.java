/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;

/**
 *
 * @author paris
 */

public enum TimeOffType {
    PTO("Paid Time Off"),
    VTO("Voluntary Time Off");

    private final String description;

    TimeOffType(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return description;
    }
}