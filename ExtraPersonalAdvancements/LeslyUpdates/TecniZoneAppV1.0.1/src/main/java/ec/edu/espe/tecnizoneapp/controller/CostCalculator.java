package ec.edu.espe.tecnizoneapp.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 *
 * @author Stalyn Guerrero, CodeX3Team, @ESPE
 */

public final class CostCalculator {

    
    public static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000.00");

    private CostCalculator() {
    }

    /** Redondea un monto a 2 decimales. */
    public static BigDecimal money(BigDecimal value) {

        if (value == null) {
            return BigDecimal.ZERO.setScale(2);
        }

        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal parseAmount(String text) {

        if (text == null || text.isBlank()) {

            throw new IllegalArgumentException(
                    "Ingrese un valor para el costo."
            );
        }

        String clean = text.trim()
                .replace("$", "")
                .replace(" ", "")
                .replace(',', '.');

        if (!clean.matches("-?\\d+(\\.\\d+)?")) {

            throw new IllegalArgumentException(
                    "El costo debe ser un valor numerico valido "
                    + "(ejemplo: 25.50)."
            );
        }

        BigDecimal value = new BigDecimal(clean);

        validateAmount(value);

        return money(value);
    }

    public static void validateAmount(BigDecimal value) {

        if (value == null || value.signum() < 0) {

            throw new IllegalArgumentException(
                    "El costo no puede ser negativo."
            );
        }

        if (value.compareTo(MAX_AMOUNT) > 0) {

            throw new IllegalArgumentException(
                    "El costo supera el maximo permitido ($"
                    + MAX_AMOUNT.toPlainString() + ")."
            );
        }
    }

    public static BigDecimal partSubtotal(
            BigDecimal unitPrice, int quantity) {

        if (quantity <= 0) {

            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero."
            );
        }

        if (unitPrice == null || unitPrice.signum() < 0) {

            throw new IllegalArgumentException(
                    "Precio de repuesto invalido."
            );
        }

        return money(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }

    public static BigDecimal total(
            BigDecimal laborCost, BigDecimal partsCost) {

        BigDecimal labor = laborCost == null ? BigDecimal.ZERO : laborCost;
        BigDecimal parts = partsCost == null ? BigDecimal.ZERO : partsCost;

        if (labor.signum() < 0 || parts.signum() < 0) {

            throw new IllegalArgumentException(
                    "Los costos no pueden ser negativos."
            );
        }

        return money(labor.add(parts));
    }

 
    public static double total(double laborCost, double partsCost) {

        return total(BigDecimal.valueOf(laborCost),
                BigDecimal.valueOf(partsCost)).doubleValue();
    }

   
    public static String format(BigDecimal value) {

        return "$" + money(value).toPlainString();
    }
}
