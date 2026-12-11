package ec.edu.espe.tecnizoneapp.domain;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * Everything the invoice PDF needs, already read from MongoDB and
 * calculated, so the PDF exporter only has to draw it.
 *
 * @author CodeX3Team, @ESPE
 */
public record InvoicePrintData(
        String invoiceNumber,
        Date issueDate,
        String clientName,
        String clientPhone,
        List<InvoiceLine> lines,
        BigDecimal subtotal,
        BigDecimal taxRate,
        BigDecimal taxAmount,
        BigDecimal total) {

    public InvoicePrintData {

        lines = List.copyOf(lines);
    }
}
