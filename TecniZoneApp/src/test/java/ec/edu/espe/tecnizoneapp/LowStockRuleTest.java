package ec.edu.espe.tecnizoneapp;

import ec.edu.espe.tecnizoneapp.model.Part;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * PB-06: a warning is raised when a part has fewer than 3 units.
 *
 * @author CodeX3Team, @ESPE
 */
public class LowStockRuleTest {

    @Test
    public void twoUnitsRaiseAlert() {

        assertNotNull(new Part("P1", "SSD", 2, 10, 50).verifyLowStock());
    }

    @Test
    public void threeUnitsDoNotRaiseAlert() {

        assertNull(new Part("P1", "SSD", 3, 10, 50).verifyLowStock());
    }

    @Test
    public void newAlertIsNotResolved() {

        assertFalse(new Part("P1", "SSD", 0, 0, 50)
                .verifyLowStock().isIsResolved());
    }
}
