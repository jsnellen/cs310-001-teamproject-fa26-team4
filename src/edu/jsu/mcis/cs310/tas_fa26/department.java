/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;

/**
 *
 * @author Rodney
 */
public class department {
    
    private int id;
    private String description;
    private int terminalid;
}

public int getId(){
    return id;
}

public String getDescription(){
    return description;
}

public int getTerminlid(){
    return terminalid;
}

 @Override
    public String toString() {

        StringBuilder s = new StringBuilder();
        return "#" +id + " (" + description + "), Terminal ID: " +terminlid;

        return s.toString();
        
    }
