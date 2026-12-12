
package ec.edu.espe.tecnizoneapp.controller;

import ec.edu.espe.tecnizoneapp.utils.MongoDBConnection;

import com.mongodb.client.MongoCollection;

import org.bson.Document;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import static com.mongodb.client.model.Filters.*;

/**
 *
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */
public class MongoReportController {

    private static final ZoneId ZONE =
            ZoneId.of("America/Guayaquil");

    private MongoCollection<Document> collection(String name) {

        return MongoDBConnection.getDatabase()
                .getCollection(name);
    }

    // ==================== MODELO DEL REPORTE ====================

    public static class MonthlySummary {

        public String period;

        public long registeredOrders;
        public long deliveredOrders;
        public long repairInvoices;
        public long directSales;
        public long unitsSold;

        public BigDecimal subtotal = BigDecimal.ZERO;
        public BigDecimal tax = BigDecimal.ZERO;
        public BigDecimal repairIncome = BigDecimal.ZERO;
        public BigDecimal salesIncome = BigDecimal.ZERO;
        public BigDecimal totalIncome = BigDecimal.ZERO;
        public BigDecimal paidIncome = BigDecimal.ZERO;
        public BigDecimal pendingIncome = BigDecimal.ZERO;
    }

    // ==================== GENERAR REPORTE ====================

    public MonthlySummary generateMonthlyReport(
            int year, int month) {

        YearMonth period = YearMonth.of(year, month);

        Date start = Date.from(
                period.atDay(1)
                        .atStartOfDay(ZONE)
                        .toInstant()
        );

        Date end = Date.from(
                period.plusMonths(1)
                        .atDay(1)
                        .atStartOfDay(ZONE)
                        .toInstant()
        );

        MonthlySummary summary = new MonthlySummary();

        summary.period = period.toString();

        // ==================== ORDENES REGISTRADAS ====================

        summary.registeredOrders =
                collection("repairOrders").countDocuments(
                        and(
                                gte("createdAt", start),
                                lt("createdAt", end)
                        )
                );

        // ==================== ORDENES ENTREGADAS ====================

        summary.deliveredOrders =
                collection("repairOrders").countDocuments(
                        elemMatch(
                                "statusHistory",
                                and(
                                        eq("status", "Entregada"),
                                        gte("date", start),
                                        lt("date", end)
                                )
                        )
                );

        // ==================== FACTURACION ====================

        for (Document invoice : collection("invoices").find(
                and(
                        gte("issueDate", start),
                        lt("issueDate", end),
                        eq("status", "Emitida")
                ))) {

            BigDecimal subtotal =
                    MongoInvoiceController.readMoney(
                            invoice, "subtotal");

            BigDecimal tax =
                    MongoInvoiceController.readMoney(
                            invoice, "taxAmount");

            BigDecimal total =
                    MongoInvoiceController.readMoney(
                            invoice, "finalTotal");

            summary.subtotal =
                    summary.subtotal.add(subtotal);

            summary.tax =
                    summary.tax.add(tax);

            summary.totalIncome =
                    summary.totalIncome.add(total);

            String type = invoice.getString("type");

            if ("Reparacion".equals(type)) {

                summary.repairInvoices++;

                summary.repairIncome =
                        summary.repairIncome.add(total);

            } else if ("Venta directa".equals(type)) {

                summary.directSales++;

                summary.salesIncome =
                        summary.salesIncome.add(total);

                Object quantity = invoice.get("quantity");

                if (quantity instanceof Number number) {

                    summary.unitsSold += number.longValue();
                }
            }

            // ==================== PAGOS ====================

            String payment =
                    invoice.getString("paymentMethod");

            if ("Pendiente".equals(payment)
                    || payment == null
                    || payment.isBlank()) {

                summary.pendingIncome =
                        summary.pendingIncome.add(total);

            } else {

                summary.paidIncome =
                        summary.paidIncome.add(total);
            }
        }

        System.out.println(
                ">> Reporte mensual generado desde MongoDB: "
                + summary.period
        );

        return summary;
    }

    // ==================== DATOS PARA TABLA ====================

    public List<String[]> getReportRows(
            MonthlySummary summary) {

        return List.of(

                new String[]{
                    "Ordenes registradas",
                    String.valueOf(summary.registeredOrders)
                },

                new String[]{
                    "Ordenes entregadas",
                    String.valueOf(summary.deliveredOrders)
                },

                new String[]{
                    "Facturas de reparacion",
                    String.valueOf(summary.repairInvoices)
                },

                new String[]{
                    "Ventas directas",
                    String.valueOf(summary.directSales)
                },

                new String[]{
                    "Unidades vendidas",
                    String.valueOf(summary.unitsSold)
                },

                new String[]{
                    "Subtotal",
                    formatMoney(summary.subtotal)
                },

                new String[]{
                    "IVA acumulado",
                    formatMoney(summary.tax)
                },

                new String[]{
                    "Facturacion por reparaciones",
                    formatMoney(summary.repairIncome)
                },

                new String[]{
                    "Facturacion por ventas",
                    formatMoney(summary.salesIncome)
                },

                new String[]{
                    "Total facturado",
                    formatMoney(summary.totalIncome)
                },

                new String[]{
                    "Total registrado como pagado",
                    formatMoney(summary.paidIncome)
                },

                new String[]{
                    "Pagos pendientes",
                    formatMoney(summary.pendingIncome)
                }
        );
    }

    private String formatMoney(BigDecimal amount) {

        return amount.setScale(
                2, java.math.RoundingMode.HALF_UP
        ).toPlainString();
    }
}
