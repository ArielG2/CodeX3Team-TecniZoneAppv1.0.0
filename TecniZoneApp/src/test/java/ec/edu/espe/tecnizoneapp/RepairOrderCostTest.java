package ec.edu.espe.tecnizoneapp;

import ec.edu.espe.tecnizoneapp.model.Client;
import ec.edu.espe.tecnizoneapp.model.Equipment;
import ec.edu.espe.tecnizoneapp.model.Invoice;
import ec.edu.espe.tecnizoneapp.domain.OrderPartDetail;
import ec.edu.espe.tecnizoneapp.model.Part;
import ec.edu.espe.tecnizoneapp.model.RepairOrder;

import java.util.Date;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Pruebas de PB-07 sobre el modelo RepairOrder (diagrama de clases):
 * addPartToOrder, calculateTotalCost y generateInvoice.
 *
 * @author CodeX3Team, @ESPE
 */
public class RepairOrderCostTest {

    private RepairOrder order;
    private Part ssd;
    private Part ram;

    @Before
    public void setUp() {
        Client client = new Client("C001", "Juan Perez", "0991234567");
        Equipment laptop = new Equipment(
                "SN-HP-001", "Laptop", "HP", "Pavilion 15",
                "No enciende", client);
        order = new RepairOrder("ORD-001", client, laptop, new Date());
        ssd = new Part("P001", "SSD 1TB", 10, 3, 85.90);
        ram = new Part("P002", "RAM 8GB", 2, 3, 32.45);
    }

    @Test
    public void ordenNuevaTieneCostosEnCero() {
        assertEquals(0.0, order.calculateTotalCost(), 0.0);
    }

    @Test
    public void totalEsManoDeObraMasRepuestos() {
        order.updateLaborCost(25.00);
        order.addPartToOrder(ssd, 1);   // 85.90
        order.addPartToOrder(ram, 2);   // 64.90
        assertEquals(150.80, order.getPartsCost(), 0.0);
        assertEquals(175.80, order.getTotalAmount(), 0.0);
        assertEquals(175.80, order.calculateTotalCost(), 0.0);
    }

    @Test
    public void elTotalSeActualizaAutomaticamente() {
        order.addPartToOrder(ssd, 2);
        assertEquals(171.80, order.getTotalAmount(), 0.0);
        order.updateLaborCost(30.10);
        assertEquals(201.90, order.getTotalAmount(), 0.0);
    }

    @Test
    public void elSubtotalDelDetalleEsPrecioPorCantidad() {
        OrderPartDetail detail = order.addPartToOrder(ram, 2);
        assertEquals(64.90, detail.getSubtotal(), 0.0);
        assertEquals(64.90, detail.calculateSubtotal(), 1e-9);
    }

    @Test
    public void agregarRepuestoDescuentaStock() {
        order.addPartToOrder(ssd, 3);
        assertEquals(7, ssd.getCurrentStock());
    }

    @Test
    public void sinStockNoSeSumaElCosto() {
        try {
            order.addPartToOrder(ram, 5);   // solo hay 2
            fail("Deberia rechazar por stock insuficiente");
        } catch (IllegalArgumentException expected) {
            // correcto
        }
        assertEquals(0.0, order.getPartsCost(), 0.0);
        assertEquals(0.0, order.getTotalAmount(), 0.0);
        assertEquals(2, ram.getCurrentStock());
    }

    @Test(expected = IllegalArgumentException.class)
    public void cantidadCeroEsRechazada() {
        order.addPartToOrder(ssd, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void manoDeObraNegativaEsRechazada() {
        order.updateLaborCost(-10);
    }

    @Test
    public void detallesConIdUnico() {
        OrderPartDetail a = order.addPartToOrder(ssd, 1);
        OrderPartDetail b = order.addPartToOrder(ssd, 1);
        assertNotEquals(a.getDetailId(), b.getDetailId());
    }

    @Test
    public void laFacturaUsaElTotalCalculado() {
        order.updateLaborCost(20);
        order.addPartToOrder(ssd, 1);
        Invoice invoice = order.generateInvoice();
        assertEquals(105.90, invoice.getFinalTotal(), 0.0);
    }
}
