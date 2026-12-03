package ec.edu.espe.tecnizoneapp.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Business logic PB-07: estructuracion de costos y calculo automatico.
 *
 * Reglas:
 * - Mano de obra: valor ingresado manualmente, no negativo.
 * - Subtotal de un repuesto = precio unitario x cantidad usada.
 * - Costo de repuestos = suma de los subtotales.
 * - Total de la orden = mano de obra + costo de repuestos.
 * - Todos los montos se redondean a 2 decimales (HALF_UP) para
 *   evitar errores de redondeo (NFR05 - Financial Consistency).
 *
 * Esta clase no depende de la base de datos ni de la interfaz, por eso
 * la usan el modelo, los controladores y las pantallas, y se puede
 * probar con pruebas unitarias.
 *
 * @author CodeX3Team, @ESPE
 */
public final class CostCalculator {

    /** Monto maximo aceptado para un costo (evita errores de tipeo). */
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

    /**
     * Convierte el texto ingresado por el usuario en un monto valido.
     * Acepta punto o coma decimal ("25.50" o "25,50") y el signo "$".
     *
     * @throws IllegalArgumentException si esta vacio, no es numerico,
     *         es negativo o supera el maximo permitido
     */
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

    /** Verifica que un monto no sea nulo, negativo ni excesivo. */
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

    /** Subtotal de un repuesto: precio unitario x cantidad. */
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

    /** Total de la orden: mano de obra + repuestos. */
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

    /** Version con double para el modelo de clases (RepairOrder). */
    public static double total(double laborCost, double partsCost) {

        return total(BigDecimal.valueOf(laborCost),
                BigDecimal.valueOf(partsCost)).doubleValue();
    }

    /** Formato de moneda para mostrar en pantalla: $12.50 */
    public static String format(BigDecimal value) {

        return "$" + money(value).toPlainString();
    }
}
