package edu.jsu.mcis.cs310.tas_fa26;

import static org.junit.Assert.*;
import org.junit.Test;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOUtility;

/*
 * Tests the payroll calculations using department pay rates,
 * the 40-hour workweek limit, and the 1.5x overtime rate.
 */
public class PayrollTest {

    /*
     * TEST 1:
     * Press / Tool & Die employee works 40 hours.
     *
     * 40 hours x $24.00 = $960.00
     */
    @Test
    public void testPressToolAndDieRegularPay() {

        int totalMinutes = 2400;

        assertEquals(960.00, DAOUtility.calculateTotalPay(totalMinutes, 101), 0.001);
	
    }


    /*
     * TEST 2:
     * Office employee works 45 hours.
     *
     * Regular: 40 x $25.00 = $1,000.00
     * Overtime: 5 x $37.50 = $187.50
     * Total: $1,187.50
     */
    @Test
    public void testOfficeOvertimePay() {

        int totalMinutes = 2700;

        assertEquals(1187.50, DAOUtility.calculateTotalPay(totalMinutes, 102), 0.001);
	
    }


    /*
     * TEST 3:
     * Assembly employee works 35 hours.
     *
     * 35 hours x $17.00 = $595.00
     */
    @Test
    public void testAssemblyRegularPay() {

        int totalMinutes = 2100;

        assertEquals(595.00, DAOUtility.calculateTotalPay(totalMinutes, 103), 0.001);
	
    }


    /*
     * TEST 4:
     * Warehouse employee works 50 hours.
     *
     * Regular: 40 x $19.00 = $760.00
     * Overtime: 10 x $28.50 = $285.00
     * Total: $1,045.00
     */
    @Test
    public void testWarehouseOvertimePay() {

        int totalMinutes = 3000;

        assertEquals(1045.00, DAOUtility.calculateTotalPay(totalMinutes, 106), 0.001);
	
    }


    /*
     * TEST 5:
     * Grinding employee works 20 hours.
     *
     * 20 hours x $18.00 = $360.00
     */
    @Test
    public void testGrindingRegularPay() {

        int totalMinutes = 1200;

        assertEquals(360.00, DAOUtility.calculateTotalPay(totalMinutes, 104), 0.001);
	
    }

}

