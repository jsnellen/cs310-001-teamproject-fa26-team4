
package edu.jsu.mcis.cs310.tas_fa26;
import java.time.LocalDate;
import java.math.BigDecimal;

public class AttendancePoint {
    
   // Makeing the varibales that will be used 
private Integer id;
private int employeeID;
private LocalDate eventDate;
private String reason;
private BigDecimal points;
private String notes;


public AttendancePoint(
        Integer id,
        int employeeID,
        LocalDate eventDate,
        String reason,
        BigDecimal points,
        String notes) {

    this.id = id;
    this.employeeID = employeeID;
    this.eventDate = eventDate;
    this.reason = reason;
    this.points = points;
    this.notes = notes;
}
//Hvaieng the getters for all of them
public Integer getId() {
    return id;
}

public int getEmployeeID() {
    return employeeID;
}

public LocalDate getEventDate() {
    return eventDate;
}

public String getReason() {
    return reason;
}

public BigDecimal getPoints() {
    return points;
}

public String getNotes() {
    return notes;
}


}
