/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import edu.jsu.mcis.cs310.tas_fa26.dao.ShiftDAO;
import java.time.DayOfWeek;
import java.time.LocalDate;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;


/**
 *
 * @author paris
 */
public class ScheduleOverrideTest {
    @Test
    public void testLaborDayOverride() {

        //Connect to the database
        DAOFactory factory = new DAOFactory("tas.jdbc");
        ShiftDAO shiftDAO = factory.getShiftDAO();

        //Find the employee's shift for Labor Day
        Badge badge = new Badge("0FFA272B", "");
        LocalDate date = LocalDate.of(2018, 9, 3);

        Shift shift = shiftDAO.find(badge, date);

        //Check that Monday is a day off
        assertNotNull(shift);

        DailySchedule monday = shift.getDailySchedule(DayOfWeek.MONDAY);

        assertEquals(monday.getShiftStart(), monday.getShiftStop());
    }
       
    @Test
public void testWednesdayOverride() {

    //Connect to the database
    DAOFactory factory = new DAOFactory("tas.jdbc");
    ShiftDAO shiftDAO = factory.getShiftDAO();

    //Find the employee's shift for Wednesday
    Badge badge = new Badge("0FFA272B", "");
    LocalDate date = LocalDate.of(2018, 9, 12);

    Shift shift = shiftDAO.find(badge, date);

    //Check that Wednesday is a day off
    assertNotNull(shift);

    DailySchedule wednesday = shift.getDailySchedule(DayOfWeek.WEDNESDAY);

    assertEquals(wednesday.getShiftStart(), wednesday.getShiftStop());
}

    @Test
public void testFridayOverride() {

    //Connect to the database
    DAOFactory factory = new DAOFactory("tas.jdbc");
    ShiftDAO shiftDAO = factory.getShiftDAO();

    //Find the employee's shift for Friday
    Badge badge = new Badge("3282F212", "");
    LocalDate date = LocalDate.of(2018, 9, 21);

    Shift shift = shiftDAO.find(badge, date);

    //Check that Friday ends at 2:30 PM
    assertNotNull(shift);

    DailySchedule friday = shift.getDailySchedule(DayOfWeek.FRIDAY);

    assertEquals(LocalTime.of(14, 30), friday.getShiftStop());
}
    
    @Test
public void testLaborDayDoesNotRepeat() {

    //Connect to the database
    DAOFactory factory = new DAOFactory("tas.jdbc");
    ShiftDAO shiftDAO = factory.getShiftDAO();

    //Check the Monday after Labor Day
    Badge badge = new Badge("0FFA272B", "");
    LocalDate date = LocalDate.of(2018, 9, 10);

    Shift shift = shiftDAO.find(badge, date);

    assertNotNull(shift);

    DailySchedule monday = shift.getDailySchedule(DayOfWeek.MONDAY);

    //Make sure Monday has normal working hours
    assertNotEquals(monday.getShiftStart(), monday.getShiftStop());
}
    
    @Test
public void testWednesdayDoesNotAffectOtherEmployee() {

    //Connect to the database
    DAOFactory factory = new DAOFactory("tas.jdbc");
    ShiftDAO shiftDAO = factory.getShiftDAO();

    //Check a different employee on Wednesday
    Badge badge = new Badge("3282F212", "");
    LocalDate date = LocalDate.of(2018, 9, 12);

    Shift shift = shiftDAO.find(badge, date);

    assertNotNull(shift);

    DailySchedule wednesday = shift.getDailySchedule(DayOfWeek.WEDNESDAY);

    //Make sure this employee still has normal working hours
    assertNotEquals(wednesday.getShiftStart(), wednesday.getShiftStop());
}


    @Test
public void testFridayOverrideRepeats() {

    //Connect to the database
    DAOFactory factory = new DAOFactory("tas.jdbc");
    ShiftDAO shiftDAO = factory.getShiftDAO();

    //Check the following Friday
    Badge badge = new Badge("3282F212", "");
    LocalDate date = LocalDate.of(2018, 9, 28);

    Shift shift = shiftDAO.find(badge, date);

    assertNotNull(shift);

    DailySchedule friday = shift.getDailySchedule(DayOfWeek.FRIDAY);

    //Make sure the employee still leaves at 2:30 PM
    assertEquals(LocalTime.of(14, 30), friday.getShiftStop());
}


    @Test
public void testFridayOverrideBeforeStart() {

    //Connect to the database
    DAOFactory factory = new DAOFactory("tas.jdbc");
    ShiftDAO shiftDAO = factory.getShiftDAO();

    //Check the Friday before the override starts
    Badge badge = new Badge("3282F212", "");
    LocalDate date = LocalDate.of(2018, 9, 14);

    Shift shift = shiftDAO.find(badge, date);

    assertNotNull(shift);

    DailySchedule friday = shift.getDailySchedule(DayOfWeek.FRIDAY);

    //Make sure the early departure does not apply yet
    assertNotEquals(LocalTime.of(14, 30), friday.getShiftStop());
}


    @Test
public void testWednesdayOverrideDoesNotRepeat() {

    //Connect to the database
    DAOFactory factory = new DAOFactory("tas.jdbc");
    ShiftDAO shiftDAO = factory.getShiftDAO();

    //Check the Wednesday after the override ends
    Badge badge = new Badge("0FFA272B", "");
    LocalDate date = LocalDate.of(2018, 9, 19);

    Shift shift = shiftDAO.find(badge, date);

    assertNotNull(shift);

    DailySchedule wednesday = shift.getDailySchedule(DayOfWeek.WEDNESDAY);

    //Make sure Wednesday has normal working hours
    assertNotEquals(wednesday.getShiftStart(), wednesday.getShiftStop());
}
}




    

