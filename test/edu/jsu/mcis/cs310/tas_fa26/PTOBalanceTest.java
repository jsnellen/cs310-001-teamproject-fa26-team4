/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit3TestClass.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;


/**
 *
 * @author paris
 */
import org.junit.Test;
import static org.junit.Assert.*;

public class PTOBalanceTest {

    @Test
    public void testStartingBalance() {
        PTOBalance balance = new PTOBalance(14, 40);

        assertEquals(40.0, balance.getAvailableHours(), 0.001);
    }

    @Test
    public void testAddPTOHours() {
        PTOBalance balance = new PTOBalance(14, 40);

        balance.addHours(8);

        assertEquals(48.0, balance.getAvailableHours(), 0.001);
    }

    @Test
    public void testUsePTOHours() {
        PTOBalance balance = new PTOBalance(14, 40);

        balance.useHours(8);

        assertEquals(32.0, balance.getAvailableHours(), 0.001);
    }

    @Test
    public void testNotEnoughPTO() {
        PTOBalance balance = new PTOBalance(14, 4);

        assertFalse(balance.hasEnoughHours(8));

        try {
            balance.useHours(8);
            fail("Should not allow more PTO than available");
        } catch (IllegalArgumentException e) {
            assertEquals(4.0, balance.getAvailableHours(), 0.001);
        }
    }

    @Test
    public void testEnoughPTO() {
        PTOBalance balance = new PTOBalance(14, 40);

        assertTrue(balance.hasEnoughHours(8));
    }
}