package ec.edu.espe.tecnizoneapp;

import ec.edu.espe.tecnizoneapp.controller.CostCalculator;

import java.math.BigDecimal;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Pruebas de la business logic PB-07: calculo de costos.
 *
 * @author CodeX3Team, @ESPE
 */
public class CostCalculatorTest {

    private static BigDecimal m(String value) {
        return new BigDecimal(value);
    }

    // ---------- Total = mano de obra + repuestos ----------

    @Test
    public void totalSumaManoDeObraYRepuestos() {
        assertEquals(m("65.50"), CostCalculator.total(m("25.00"), m("40.50")));
    }

    @Test
    public void totalSoloManoDeObra() {
        assertEquals(m("30.00"), CostCalculator.total(m("30"), BigDecimal.ZERO));
    }

    @Test
    public void totalSoloRepuestos() {
        assertEquals(m("120.00"), CostCalculator.total(BigDecimal.ZERO, m("120")));
    }

    @Test
    public void totalConCostosNulosEsCero() {
        assertEquals(m("0.00"), CostCalculator.total(null, null));
    }

    @Test
    public void totalSinErroresDeRedondeoDouble() {
        // Con double: 0.1 + 0.2 = 0.30000000000000004
        assertEquals(m("0.30"), CostCalculator.total(m("0.1"), m("0.2")));
        assertEquals(0.30, CostCalculator.total(0.1, 0.2), 0.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void totalRechazaManoDeObraNegativa() {
        CostCalculator.total(m("-5"), m("10"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void totalRechazaRepuestosNegativos() {
        CostCalculator.total(m("5"), m("-10"));
    }

    // ---------- Subtotal = precio unitario x cantidad ----------

    @Test
    public void subtotalMultiplicaPrecioPorCantidad() {
        assertEquals(m("135.00"), CostCalculator.partSubtotal(m("45.00"), 3));
    }

    @Test
    public void subtotalRedondeaADosDecimales() {
        // 3 x 10.335 = 31.005 -> 31.01 (HALF_UP)
        assertEquals(m("31.01"), CostCalculator.partSubtotal(m("10.335"), 3));
    }

    @Test(expected = IllegalArgumentException.class)
    public void subtotalRechazaCantidadCero() {
        CostCalculator.partSubtotal(m("10"), 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void subtotalRechazaCantidadNegativa() {
        CostCalculator.partSubtotal(m("10"), -2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void subtotalRechazaPrecioNegativo() {
        CostCalculator.partSubtotal(m("-10"), 1);
    }

    // ---------- Entrada manual de la mano de obra ----------

    @Test
    public void parseAceptaPuntoDecimal() {
        assertEquals(m("25.50"), CostCalculator.parseAmount("25.50"));
    }

    @Test
    public void parseAceptaComaDecimal() {
        assertEquals(m("25.50"), CostCalculator.parseAmount("25,5"));
    }

    @Test
    public void parseAceptaSignoDolarYEspacios() {
        assertEquals(m("40.00"), CostCalculator.parseAmount("  $ 40 "));
    }

    @Test
    public void parseRedondeaADosDecimales() {
        assertEquals(m("10.13"), CostCalculator.parseAmount("10.125"));
    }

    @Test
    public void parseAceptaCero() {
        assertEquals(m("0.00"), CostCalculator.parseAmount("0"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseRechazaVacio() {
        CostCalculator.parseAmount("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseRechazaTexto() {
        CostCalculator.parseAmount("veinte");
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseRechazaNegativo() {
        CostCalculator.parseAmount("-15");
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseRechazaNotacionCientifica() {
        CostCalculator.parseAmount("1e5");
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseRechazaMontoExcesivo() {
        CostCalculator.parseAmount("1000000.01");
    }

    @Test
    public void formatoMoneda() {
        assertEquals("$7.50", CostCalculator.format(m("7.5")));
    }
}
