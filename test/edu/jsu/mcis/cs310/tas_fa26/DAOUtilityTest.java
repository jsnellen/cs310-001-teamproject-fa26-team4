package edu.jsu.mcis.cs310.tas_fa26;

import static org.junit.Assert.*;
import org.junit.Test;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOUtility;

public class DAOUtilityTest {
    
     @Test
    public void testRegularTimeUnder40Hours() {

        int totalMinutes = 2100; // 35 hours

        assertEquals(2100,
                DAOUtility.calculateRegularMinutes(totalMinutes));

        assertEquals(0,
                DAOUtility.calculateOvertimeMinutes(totalMinutes));

    }


    /*
     * TEST 2:
     * Employee works exactly 40 hours.
     * All 40 hours should count as regular time.
     * There should be no overtime.
     */
    @Test
    public void testRegularTimeExactly40Hours() {

        int totalMinutes = 2400; // 40 hours

        assertEquals(2400,
                DAOUtility.calculateRegularMinutes(totalMinutes));

        assertEquals(0,
                DAOUtility.calculateOvertimeMinutes(totalMinutes));

    }


    /*
     * TEST 3:
     * Employee works 45 hours.
     * The first 40 hours should be regular time.
     * The remaining 5 hours should count as overtime.
     */
    @Test
    public void testOvertimeAfter40Hours() {

        int totalMinutes = 2700; // 45 hours

        assertEquals(2400,
                DAOUtility.calculateRegularMinutes(totalMinutes));

        assertEquals(300,
                DAOUtility.calculateOvertimeMinutes(totalMinutes));

    }


    /*
     * TEST 4:
     * Employee works zero hours.
     * Both regular time and overtime should be zero.
     */
    @Test
    public void testZeroWorkMinutes() {

        int totalMinutes = 0;

        assertEquals(0,
                DAOUtility.calculateRegularMinutes(totalMinutes));

        assertEquals(0,
                DAOUtility.calculateOvertimeMinutes(totalMinutes));

    }


    /*
     * TEST 5:
     * Verify that minutes are converted into hours correctly.
     * 90 minutes should equal 1.5 hours.
     */
    @Test
    public void testConvertMinutesToHours() {

        int totalMinutes = 90;

        assertEquals(1.5,
                DAOUtility.convertMinutesToHours(totalMinutes), 0.001);

    }

}
