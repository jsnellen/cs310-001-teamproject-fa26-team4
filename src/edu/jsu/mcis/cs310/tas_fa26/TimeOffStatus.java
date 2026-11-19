/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;

/**
 *
 * @author paris
 */

public enum TimeOffStatus {
    PENDING("Pending"),
    APPROVED("Approved"),
    DENIED("Denied");

    private final String description;

    TimeOffStatus(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return description;
    }
}