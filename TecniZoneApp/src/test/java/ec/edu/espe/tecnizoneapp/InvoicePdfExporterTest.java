package ec.edu.espe.tecnizoneapp;

import ec.edu.espe.tecnizoneapp.domain.InvoiceLine;
import ec.edu.espe.tecnizoneapp.domain.InvoicePrintData;
import ec.edu.espe.tecnizoneapp.utils.InvoicePdfExporter;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.Date;
import java.util.List;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.*;

/**
 * Checks that an invoice is written as a valid PDF file.
 *
 * @author CodeX3Team, @ESPE
 */
public class InvoicePdfExporterTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void exportWritesPdfFile() throws IOException {

        File file = folder.newFile("Factura_TEST.pdf");

        InvoicePdfExporter.export(sampleInvoice(), file);

        byte[] content = Files.readAllBytes(file.toPath());

        assertTrue(content.length > 0);
        assertEquals("%PDF", new String(content, 0, 4));
    }

    private static InvoicePrintData sampleInvoice() {

        BigDecimal subtotal = new BigDecimal("96.50");
        BigDecimal tax = new BigDecimal("14.48");

        return new InvoicePrintData(
                "FAC-TEST",
                new Date(),
                "Cliente Prueba Muñoz",
                "0991234567",
                List.of(
                        new InvoiceLine("Disco SSD 480GB", 2,
                                new BigDecimal("35.50"),
                                new BigDecimal("71.00")),
                        new InvoiceLine("Mano de obra", 1,
                                new BigDecimal("25.50"),
                                new BigDecimal("25.50"))),
                subtotal,
                BigDecimal.valueOf(15),
                tax,
                subtotal.add(tax));
    }
}
