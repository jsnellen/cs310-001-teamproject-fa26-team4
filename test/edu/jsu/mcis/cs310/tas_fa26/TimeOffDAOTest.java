/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit3TestClass.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;

import junit.framework.TestCase;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import java.time.LocalDate;
import org.junit.Test;
import static org.junit.Assert.*;


/**
 *
 * @author paris
 */
public class TimeOffDAOTest {

    @Test
    public void testCreatePTORequest() {

        DAOFactory factory = new DAOFactory("tas.jdbc");

        TimeOffRequest request = new TimeOffRequest(
                14,
                LocalDate.of(2026, 12, 4),
                8,
                TimeOffType.PTO
        );

        boolean saved = factory.getTimeOffDAO().create(request);

        assertTrue(saved);
    }


@Test
public void testFindPTOStatus() {

    DAOFactory factory = new DAOFactory("tas.jdbc");

    String status = factory.getTimeOffDAO().findStatus(1);

    assertEquals("PENDING", status);
}



@Test
public void testApproveRequest() {

    DAOFactory factory = new DAOFactory("tas.jdbc");

    TimeOffRequest request = new TimeOffRequest(
            14,
            LocalDate.of(2026, 12, 5),
            8,
            TimeOffType.VTO
    );

    int requestId = factory.getTimeOffDAO()
            .createAndGetId(request);

    assertTrue(requestId > 0);

    boolean approved = factory.getTimeOffDAO()
            .updateStatus(requestId, TimeOffStatus.APPROVED);

    assertTrue(approved);

    assertEquals("APPROVED",
            factory.getTimeOffDAO().findStatus(requestId));
}

@Test
public void testDenyRequest() {

    DAOFactory factory = new DAOFactory("tas.jdbc");

    TimeOffRequest request = new TimeOffRequest(
            14,
            LocalDate.of(2026, 12, 6),
            4,
            TimeOffType.VTO
    );

    int requestId = factory.getTimeOffDAO()
            .createAndGetId(request);

    assertTrue(requestId > 0);

    boolean denied = factory.getTimeOffDAO()
            .updateStatus(requestId, TimeOffStatus.DENIED);

    assertTrue(denied);

    assertEquals("DENIED",
            factory.getTimeOffDAO().findStatus(requestId));
}



@Test
public void testGetPTOBalance() {

    DAOFactory factory = new DAOFactory("tas.jdbc");

    java.math.BigDecimal balance =
            factory.getTimeOffDAO().getPTOBalance(14);

    assertNotNull(balance);
    assertTrue(balance.compareTo(
            java.math.BigDecimal.ZERO) >= 0);
}

}

