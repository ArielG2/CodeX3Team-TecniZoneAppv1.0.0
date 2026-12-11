package ec.edu.espe.tecnizoneapp.utils;

import java.text.SimpleDateFormat;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Sorts;
import java.util.HashMap;
import java.util.Map;

import org.bson.Document;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Date;
import java.util.ArrayList;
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

        return MongoController.getDatabase()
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

        /** ARPR: average revenue per completed repair invoice. */
        public BigDecimal averageRevenuePerRepair = BigDecimal.ZERO;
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
                                        in("status", AppConstants.ORDER_DELIVERED, "Entregada"),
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
                        in("status", AppConstants.INVOICE_ISSUED, AppConstants.INVOICE_PAID,
                                AppConstants.INVOICE_PENDING, "Emitida", "Pagada", "Pendiente")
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

            if (AppConstants.isRepairInvoice(type)) {

                summary.repairInvoices++;

                summary.repairIncome =
                        summary.repairIncome.add(total);

            } else if (AppConstants.isDirectSaleInvoice(type)) {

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

            if (AppConstants.INVOICE_PENDING.equals(AppConstants.toInvoiceStatusCode(invoice.getString("status")))
                    || (!AppConstants.INVOICE_PAID.equals(AppConstants.toInvoiceStatusCode(invoice.getString("status")))
                    && ("Pendiente".equalsIgnoreCase(payment) || payment == null || payment.isBlank()))) {

                summary.pendingIncome =
                        summary.pendingIncome.add(total);

            } else {

                summary.paidIncome =
                        summary.paidIncome.add(total);
            }
        }

        summary.averageRevenuePerRepair =
                averageRevenuePerRepair(summary);

        System.out.println(
                ">> Reporte mensual generado desde MongoDB: "
                + summary.period
        );

        return summary;
    }

    // ==================== DATOS PARA TABLA ====================

    private static BigDecimal averageRevenuePerRepair(
            MonthlySummary summary) {

        if (summary.repairInvoices == 0) {
            return BigDecimal.ZERO.setScale(2);
        }

        return summary.repairIncome.divide(
                BigDecimal.valueOf(summary.repairInvoices),
                2, java.math.RoundingMode.HALF_UP);
    }

    public List<String[]> getReportRows(
            MonthlySummary summary) {

        return List.of(

                new String[]{
                    "Ordenes registradas",
                    String.valueOf(summary.registeredOrders)
                },

                new String[]{
                    "Reparaciones completadas (entregadas)",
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
                    "Total de dinero recaudado en el mes",
                    formatMoney(summary.totalIncome)
                },

                new String[]{
                    "ARPR (ingreso promedio por reparacion)",
                    formatMoney(summary.averageRevenuePerRepair)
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

    // ==================== UNIVERSAL MULTI-REPORT ENGINE ====================

    public static class ReportTable {
        public final String title;
        public final String[] headers;
        public final List<String[]> rows;

        public ReportTable(String title, String[] headers, List<String[]> rows) {
            this.title = title;
            this.headers = headers;
            this.rows = rows;
        }
    }

    public ReportTable buildReport(String reportKey, YearMonth period) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        List<String[]> rows = new ArrayList<>();

        switch (reportKey) {
            case "CLIENTS" -> {
                for (Document d : collection(AppConstants.COL_CLIENTS).find()) {
                    rows.add(new String[]{
                        safe(d.getString("clientId")),
                        safe(d.getString("fullName")),
                        safe(d.getString("phoneNumber"))
                    });
                }
                return new ReportTable("Reporte de Clientes",
                        new String[]{"ID Cliente", "Nombre Completo", "Telefono"}, rows);
            }
            case "EQUIPMENTS" -> {
                Map<String, String> latestStatusBySerial = new HashMap<>();
                for (Document order : collection(AppConstants.COL_REPAIR_ORDERS).find()
                        .sort(Sorts.descending("createdAt", "_id"))) {
                    String serial = order.getString("serialNumber");
                    if (serial == null || serial.isBlank()) continue;
                    String status = AppConstants.toOrderStatusLabel(order.getString("currentStatus"));
                    latestStatusBySerial.putIfAbsent(serial, status.isBlank() ? "Estado no registrado" : status);
                }
                for (Document d : collection(AppConstants.COL_EQUIPMENTS).find()) {
                    rows.add(new String[]{
                        safe(d.getString("serialNumber")),
                        safe(d.getString("ownerClientId")),
                        safe(d.getString("deviceType")),
                        safe(d.getString("brand")),
                        safe(d.getString("model")),
                        latestStatusBySerial.getOrDefault(d.getString("serialNumber"), "Sin orden")
                    });
                }
                return new ReportTable("Equipos por Marca y Estado",
                        new String[]{"Serie", "Cliente ID", "Tipo", "Marca", "Modelo", "Estado"}, rows);
            }
            case "INVENTORY" -> {
                for (Document d : collection(AppConstants.COL_PARTS).find()) {
                    int stock = d.get("currentStock") instanceof Number n ? n.intValue() : 0;
                    int minStock = d.get("minStock") instanceof Number n ? n.intValue() : 0;
                    BigDecimal price = MongoRepairCostController.readCost(d, "price");
                    BigDecimal val = price.multiply(BigDecimal.valueOf(stock));
                    String alert = stock <= 0
                            ? "SIN STOCK"
                            : (stock < AppConstants.LOW_STOCK_THRESHOLD ? "STOCK BAJO" : "OK");
                    rows.add(new String[]{
                        safe(d.getString("code")),
                        safe(d.getString("name")),
                        safe(d.getString("supplier")),
                        String.valueOf(stock),
                        String.valueOf(minStock),
                        String.format("%.2f", price.doubleValue()),
                        String.format("%.2f", val.doubleValue()),
                        alert
                    });
                }
                return new ReportTable("Inventario Valorizado y Bajo Stock",
                        new String[]{"Codigo", "Repuesto", "Proveedor", "Stock", "Minimo", "Precio ($)", "Valor ($)", "Estado"}, rows);
            }
            case "INVOICES_BY_MONTH" -> {
                Date start = Date.from(period.atDay(1).atStartOfDay(ZONE).toInstant());
                Date end = Date.from(period.plusMonths(1).atDay(1).atStartOfDay(ZONE).toInstant());
                for (Document d : collection(AppConstants.COL_INVOICES).find(
                        and(gte("issueDate", start), lt("issueDate", end)))) {
                    Date dt = d.getDate("issueDate");
                    rows.add(new String[]{
                        safe(d.getString("invoiceNumber")),
                        dt == null ? "" : sdf.format(dt),
                        safe(d.getString("clientId")),
                        AppConstants.toInvoiceTypeLabel(d.getString("type")),
                        safe(d.getString("paymentMethod")),
                        AppConstants.toInvoiceStatusLabel(safe(d.getString("status"))),
                        String.format("%.2f", MongoInvoiceController.readMoney(d, "finalTotal").doubleValue())
                    });
                }
                return new ReportTable("Facturas del Mes (" + period + ")",
                        new String[]{"Factura", "Fecha", "Cliente", "Tipo", "Metodo Pago", "Estado", "Total ($)"}, rows);
            }
            case "ORDERS_BY_TECH" -> {
                for (Document d : collection(AppConstants.COL_REPAIR_ORDERS).find()) {
                    Date dt = d.getDate("createdAt");
                    rows.add(new String[]{
                        safe(d.getString("orderNumber")),
                        safe(d.getString("assignedTechnician")),
                        safe(d.getString("clientName")),
                        safe(d.getString("brand")),
                        AppConstants.toOrderStatusLabel(safe(d.getString("currentStatus"))),
                        dt == null ? "" : sdf.format(dt),
                        String.format("%.2f", MongoInvoiceController.readMoney(d, "totalAmount").doubleValue())
                    });
                }
                return new ReportTable("Ordenes por Tecnico",
                        new String[]{"Orden", "Tecnico", "Cliente", "Marca", "Estado", "Fecha", "Total ($)"}, rows);
            }
            case "WARRANTIES" -> {
                for (Document d : collection(AppConstants.COL_REPAIR_ORDERS).find()) {
                    Object w = d.get("warranty");
                    if (w instanceof Document wDoc) {
                        rows.add(new String[]{
                            safe(d.getString("orderNumber")),
                            safe(d.getString("clientName")),
                            safe(d.getString("serialNumber")),
                            String.valueOf(wDoc.get("durationDays")),
                            MongoWarrantyController.getWarrantyStatus(d)
                        });
                    }
                }
                return new ReportTable("Reporte de Garantias",
                        new String[]{"Orden", "Cliente", "Serie", "Dias Garantia", "Estado Garantia"}, rows);
            }
            case "PENDING_ACCOUNTS" -> {
                for (Document d : collection(AppConstants.COL_INVOICES).find()) {
                    String payment = safe(d.getString("paymentMethod"));
                    String status = AppConstants.toInvoiceStatusCode(d.getString("status"));
                    if (!AppConstants.INVOICE_CANCELLED.equals(status)
                            && (AppConstants.INVOICE_PENDING.equals(status)
                            || (!AppConstants.INVOICE_PAID.equals(status)
                            && ("Pendiente".equalsIgnoreCase(payment) || payment.isBlank())))) {
                        Date dt = d.getDate("issueDate");
                        rows.add(new String[]{
                            safe(d.getString("invoiceNumber")),
                            dt == null ? "" : sdf.format(dt),
                            safe(d.getString("clientId")),
                            AppConstants.toInvoiceTypeLabel(d.getString("type")),
                            String.format("%.2f", MongoInvoiceController.readMoney(d, "finalTotal").doubleValue())
                        });
                    }
                }
                return new ReportTable("Cuentas Pendientes de Cobro",
                        new String[]{"Factura", "Fecha", "Cliente", "Tipo", "Monto Pendiente ($)"}, rows);
            }
            case "DIRECT_SALES" -> {
                for (Document d : collection(AppConstants.COL_INVOICES).find()) {
                    String type = safe(d.getString("type"));
                    if (AppConstants.isDirectSaleInvoice(type)
                            && !AppConstants.INVOICE_CANCELLED.equals(AppConstants.toInvoiceStatusCode(d.getString("status")))) {
                        Date dt = d.getDate("issueDate");
                        rows.add(new String[]{
                            safe(d.getString("invoiceNumber")),
                            dt == null ? "" : sdf.format(dt),
                            safe(d.getString("clientId")),
                            safe(d.getString("partCode")),
                            String.valueOf(d.get("quantity")),
                            safe(d.getString("paymentMethod")),
                            String.format("%.2f", MongoInvoiceController.readMoney(d, "finalTotal").doubleValue())
                        });
                    }
                }
                return new ReportTable("Reporte de Ventas Directas",
                        new String[]{"Factura", "Fecha", "Cliente", "Repuesto", "Cantidad", "Pago", "Total ($)"}, rows);
            }
            default -> {
                MonthlySummary summary = generateMonthlyReport(period.getYear(), period.getMonthValue());
                return new ReportTable("Resumen Mensual (" + period + ")",
                        new String[]{"Indicador", "Valor"}, getReportRows(summary));
            }
        }
    }

    private static String safe(String v) {
        return v == null ? "" : v.trim();
    }

}
