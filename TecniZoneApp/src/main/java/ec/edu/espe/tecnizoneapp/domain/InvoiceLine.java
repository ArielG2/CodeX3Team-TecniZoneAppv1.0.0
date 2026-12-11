package ec.edu.espe.tecnizoneapp.domain;

import java.math.BigDecimal;

/**
 * One row of the printed invoice: a used part, a sold part or the labor.
 *
 * @author CodeX3Team, @ESPE
 */
public record InvoiceLine(
        String description,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal total) {
}
