package ec.edu.espe.tecnizoneapp;

import ec.edu.espe.tecnizoneapp.domain.IntakeChecklist;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * PB-04: warranty coverage decided at equipment reception.
 *
 * @author CodeX3Team, @ESPE
 */
public class IntakeChecklistTest {

    @Test
    public void warrantyWithoutDamageIsCovered() {

        IntakeChecklist intake = new IntakeChecklist(true, false, true);

        assertTrue(intake.isCoveredByWarranty());
        assertEquals(IntakeChecklist.COVERED_BY_WARRANTY, intake.serviceType());
    }

    @Test
    public void physicalDamageVoidsWarranty() {

        IntakeChecklist intake = new IntakeChecklist(true, true, false);

        assertFalse(intake.isCoveredByWarranty());
        assertEquals(IntakeChecklist.PAID_SERVICE, intake.serviceType());
    }

    @Test
    public void deviceWithoutWarrantyIsPaidService() {

        IntakeChecklist intake = new IntakeChecklist(false, false, false);

        assertFalse(intake.isCoveredByWarranty());
        assertEquals(IntakeChecklist.PAID_SERVICE, intake.serviceType());
    }
}
