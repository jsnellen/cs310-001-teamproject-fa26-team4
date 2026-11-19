/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit3TestClass.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;

import junit.framework.TestCase;

/**
 *
 * @author paris
 */
import java.time.LocalDate;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeOffRequestTest {

    @Test
    public void testPTORequest() {
        TimeOffRequest request = new TimeOffRequest(
                14, LocalDate.of(2026, 12, 4),
                8, TimeOffType.PTO);

        assertEquals(TimeOffType.PTO, request.getType());
        assertEquals(8.0, request.getHours(), 0.001);
        assertEquals(TimeOffStatus.PENDING, request.getStatus());
    }

    @Test
    public void testVTORequest() {
        TimeOffRequest request = new TimeOffRequest(
                14, LocalDate.of(2026, 12, 5),
                4, TimeOffType.VTO);

        assertEquals(TimeOffType.VTO, request.getType());
        assertEquals(TimeOffStatus.PENDING, request.getStatus());
    }

    @Test
public void testApproveRequest() {
    PTOBalance balance = new PTOBalance(14, 40);

    TimeOffRequest request = new TimeOffRequest(
            14, LocalDate.of(2026, 12, 4),
            8, TimeOffType.PTO);

    request.approve(balance);

    assertEquals(TimeOffStatus.APPROVED, request.getStatus());
    assertEquals(32.0, balance.getAvailableHours(), 0.001);
}

    @Test
    public void testDenyRequest() {
        TimeOffRequest request = new TimeOffRequest(
                14, LocalDate.of(2026, 12, 4),
                8, TimeOffType.PTO);

        request.deny();

        assertEquals(TimeOffStatus.DENIED, request.getStatus());
    }

@Test
public void testPTOApprovalDeductsHours() {
    PTOBalance balance = new PTOBalance(14, 40);

    TimeOffRequest request = new TimeOffRequest(
            14, LocalDate.of(2026, 12, 4),
            8, TimeOffType.PTO);

    request.approve(balance);

    assertEquals(TimeOffStatus.APPROVED, request.getStatus());
    assertEquals(32.0, balance.getAvailableHours(), 0.001);
}

@Test
public void testVTOApprovalDoesNotDeductHours() {
    PTOBalance balance = new PTOBalance(14, 40);

    TimeOffRequest request = new TimeOffRequest(
            14, LocalDate.of(2026, 12, 4),
            4, TimeOffType.VTO);

    request.approve(balance);

    assertEquals(TimeOffStatus.APPROVED, request.getStatus());
    assertEquals(40.0, balance.getAvailableHours(), 0.001);
}

@Test
public void testInsufficientPTO() {
    PTOBalance balance = new PTOBalance(14, 4);

    TimeOffRequest request = new TimeOffRequest(
            14, LocalDate.of(2026, 12, 4),
            8, TimeOffType.PTO);

    try {
        request.approve(balance);
        fail("Should not approve without enough PTO");
    } catch (IllegalArgumentException e) {
        assertEquals(TimeOffStatus.PENDING, request.getStatus());
        assertEquals(4.0, balance.getAvailableHours(), 0.001);
    }
}

}