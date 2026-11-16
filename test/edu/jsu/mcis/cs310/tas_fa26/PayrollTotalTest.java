package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.DAOUtility;
import java.math.BigDecimal;
import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class PayrollTotalTest {
    
    // Test 1: Add the pay of multiple employees
    @Test
    public void testMultipleEmployees() {

        ArrayList<PayrollResult> payroll = new ArrayList<>();

        payroll.add(createPayrollResult(960.00));
        payroll.add(createPayrollResult(1187.50));
        payroll.add(createPayrollResult(595.00));

        BigDecimal result = DAOUtility.calculatePayPeriodTotal(payroll);

        assertEquals(new BigDecimal("2742.50"), result);
	
    }

    // Test 2: Calculate the total for one employee
    @Test
    public void testSingleEmployee() {

        ArrayList<PayrollResult> payroll = new ArrayList<>();

        payroll.add(createPayrollResult(480.00));

        BigDecimal result = DAOUtility.calculatePayPeriodTotal(payroll);

        assertEquals(new BigDecimal("480.00"), result);
	
    }

    // Test 3: An empty payroll list should return zero
    @Test
    public void testEmptyPayroll() {

        ArrayList<PayrollResult> payroll = new ArrayList<>();

        BigDecimal result = DAOUtility.calculatePayPeriodTotal(payroll);

        assertEquals(new BigDecimal("0.00"), result);
	
    }

    // Test 4: A null payroll list should throw an exception
    @Test(expected = IllegalArgumentException.class)
    public void testNullPayroll() {

        DAOUtility.calculatePayPeriodTotal(null);
	
    }

    // Helper method to create a PayrollResult for testing
    private PayrollResult createPayrollResult(double amount) {

        return new PayrollResult(null, 0, 0, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.valueOf(amount).setScale(2));
	
    }
}
