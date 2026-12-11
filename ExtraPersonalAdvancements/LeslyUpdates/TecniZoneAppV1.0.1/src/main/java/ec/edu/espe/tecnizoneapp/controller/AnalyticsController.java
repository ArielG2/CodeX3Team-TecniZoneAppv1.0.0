package ec.edu.espe.tecnizoneapp.controller;

import ec.edu.espe.tecnizoneapp.utils.AuditLogController;
import ec.edu.espe.tecnizoneapp.utils.MongoController;
import ec.edu.espe.tecnizoneapp.utils.MongoInvoiceController;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.UpdateOptions;
import ec.edu.espe.tecnizoneapp.model.PurchaseOrder;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import ec.edu.espe.tecnizoneapp.utils.CatalogController;
import ec.edu.espe.tecnizoneapp.utils.UniversalReportExporter;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bson.Document;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.combine;
import static com.mongodb.client.model.Updates.set;
import static com.mongodb.client.model.Updates.setOnInsert;

/**
 * Business intelligence engine for the Analytics Center:
 * 1) Smart Inventory Replenishment (daily consumption, days of stock, reorder
 *    point, suggested order quantity, CSV + MongoDB purchaseOrders & suppliers).
 * 2) Profitability & Performance (margin per order, average repair time,
 *    late delivery rate, technician ranking, and moving-average revenue forecast).
 *
 * @author CodeX3Team, @ESPE
 */
public class AnalyticsController {

    private static final ZoneId ZONE = ZoneId.of("America/Guayaquil");
    private final AuditLogController audit = new AuditLogController();

    private MongoCollection<Document> col(String name) {
        return MongoController.getCollection(name);
    }

    public static class ReplenishmentRow {
        public String partCode;
        public String partName;
        public String supplier;
        public int currentStock;
        public int minStock;
        public int consumedInPeriod;
        public double avgDailyConsumption;
        public double daysOfStockLeft;
        public int reorderPoint;
        public int suggestedOrderQty;
        public BigDecimal unitCost;
        public BigDecimal estimatedOrderCost;
        public String alertLevel;
    }

    public List<ReplenishmentRow> calculateReplenishment(
            int periodDays,
            int leadTimeDays,
            int safetyDays) {

        int safePeriod = Math.max(1, periodDays);
        int safeLead = Math.max(1, leadTimeDays);
        int safeSafety = Math.max(0, safetyDays);

        Date cutoff = new Date(System.currentTimeMillis()
                - (long) safePeriod * 24L * 3600L * 1000L);

        Map<String, Integer> consumptionByPart = new HashMap<>();

        for (Document order : col(AppConstants.COL_REPAIR_ORDERS).find()) {
            Date created = order.getDate("createdAt");
            if (created != null && created.before(cutoff)) {
                continue;
            }
            if (AppConstants.ORDER_CANCELLED.equals(AppConstants.toOrderStatusCode(order.getString("currentStatus")))) {
                continue;
            }
            List<Document> partsUsed = order.getList("usedParts", Document.class);
            if (partsUsed == null) {
                partsUsed = order.getList("partsUsed", Document.class);
            }
            if (partsUsed != null) {
                for (Document used : partsUsed) {
                    String code = used.getString("partCode");
                    int qty = readInt(used, "quantityUsed", readInt(used, "quantity", 0));
                    if (code != null && qty > 0) {
                        consumptionByPart.merge(code, qty, Integer::sum);
                    }
                }
            }
        }

        for (Document inv : col(AppConstants.COL_INVOICES).find()) {
            Date issueDate = inv.getDate("issueDate");
            if (issueDate != null && issueDate.before(cutoff)) {
                continue;
            }
            if (AppConstants.INVOICE_CANCELLED.equals(AppConstants.toInvoiceStatusCode(inv.getString("status")))) {
                continue;
            }
            String type = inv.getString("type");
            if (AppConstants.isDirectSaleInvoice(type)) {
                String code = inv.getString("partCode");
                int qty = readInt(inv, "quantity", 0);
                if (code != null && qty > 0) {
                    consumptionByPart.merge(code, qty, Integer::sum);
                }
            }
        }

        List<ReplenishmentRow> rows = new ArrayList<>();
        MongoCollection<Document> alertsCol = col(AppConstants.COL_STOCK_ALERTS);

        for (Document part : col(AppConstants.COL_PARTS).find()) {
            ReplenishmentRow row = new ReplenishmentRow();

            String code = safeStr(part.getString("code"));
            if (code.isBlank()) {
                code = safeStr(part.getString("partCode"));
            }
            row.partCode = code;

            row.partName = safeStr(part.getString("name"));
            row.supplier = safeStr(part.getString("supplier"));
            if (row.supplier.isBlank()) {
                row.supplier = "Proveedor General";
            }

            row.currentStock = part.containsKey("currentStock")
                    ? readInt(part, "currentStock", 0)
                    : readInt(part, "stock", 0);

            row.minStock = readInt(part, "minStock", 5);
            row.unitCost = readPrice(part);
            row.consumedInPeriod = consumptionByPart.getOrDefault(row.partCode, 0);
            row.avgDailyConsumption = (double) row.consumedInPeriod / safePeriod;

            if (row.avgDailyConsumption > 0.0) {
                row.daysOfStockLeft = row.currentStock / row.avgDailyConsumption;
            } else {
                row.daysOfStockLeft = row.currentStock > 0 ? 999.0 : 0.0;
            }

            int dynamicReorder = (int) Math.ceil(row.avgDailyConsumption * (safeLead + safeSafety));
            row.reorderPoint = Math.max(row.minStock, dynamicReorder);

            int targetStock = (int) Math.ceil(row.avgDailyConsumption * (safeLead + safeSafety + 15));
            targetStock = Math.max(targetStock, row.minStock * 2);

            if (row.currentStock <= row.reorderPoint) {
                row.suggestedOrderQty = Math.max(1, targetStock - row.currentStock);
            } else {
                row.suggestedOrderQty = 0;
            }

            row.estimatedOrderCost = row.unitCost
                    .multiply(BigDecimal.valueOf(row.suggestedOrderQty))
                    .setScale(2, RoundingMode.HALF_UP);

            if (row.currentStock <= 0) {
                row.alertLevel = "CRITICO";
            } else if (row.currentStock <= row.reorderPoint) {
                row.alertLevel = "REPONER";
            } else {
                row.alertLevel = "OK";
            }

            if (!"OK".equals(row.alertLevel)) {
                alertsCol.updateOne(
                        and(eq("partCode", row.partCode), eq("alertType", "REPLENISHMENT")),
                        combine(
                                set("alertType", "REPLENISHMENT"),
                                set("isResolved", false),
                                set("partName", row.partName),
                                set("currentStock", row.currentStock),
                                set("reorderPoint", row.reorderPoint),
                                set("suggestedOrderQty", row.suggestedOrderQty),
                                set("alertLevel", row.alertLevel),
                                set("updatedAt", new Date())
                        ),
                        new UpdateOptions().upsert(true));
            } else {
                alertsCol.updateMany(and(eq("partCode", row.partCode),
                        eq("alertType", "REPLENISHMENT"), ne("isResolved", true)),
                        combine(set("isResolved", true), set("resolvedAt", new Date())));
            }

            rows.add(row);
        }

        rows.sort(Comparator.comparingInt((ReplenishmentRow r) -> r.suggestedOrderQty).reversed()
                .thenComparingDouble(r -> r.daysOfStockLeft));
        return rows;
    }

    public File generatePurchaseOrder(
            List<ReplenishmentRow> rows,
            String username) throws IOException {

        List<ReplenishmentRow> toOrder = new ArrayList<>();
        for (ReplenishmentRow r : rows) {
            if (r.suggestedOrderQty > 0) {
                toOrder.add(r);
            }
        }
        if (toOrder.isEmpty()) {
            throw new IllegalArgumentException(
                    "No hay repuestos que requieran reposicion en este momento.");
        }

        String poNumber = "OC-" + new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
        BigDecimal totalCost = BigDecimal.ZERO;
        List<Document> itemsDoc = new ArrayList<>();
        List<String[]> csvRows = new ArrayList<>();

        CatalogController catalogController = new CatalogController();

        for (ReplenishmentRow r : toOrder) {
            totalCost = totalCost.add(r.estimatedOrderCost);

            String supplierId = catalogController.ensureSupplier(r.supplier);

            itemsDoc.add(new Document()
                    .append("partCode", r.partCode)
                    .append("partName", r.partName)
                    .append("supplier", r.supplier)
                    .append("supplierId", supplierId)
                    .append("currentStock", r.currentStock)
                    .append("reorderPoint", r.reorderPoint)
                    .append("suggestedQty", r.suggestedOrderQty)
                    .append("unitCost", r.unitCost.doubleValue())
                    .append("lineTotal", r.estimatedOrderCost.doubleValue()));

            csvRows.add(new String[]{
                poNumber,
                r.partCode,
                r.partName,
                r.supplier,
                String.valueOf(r.currentStock),
                String.valueOf(r.reorderPoint),
                String.valueOf(r.suggestedOrderQty),
                String.format("%.2f", r.unitCost.doubleValue()),
                String.format("%.2f", r.estimatedOrderCost.doubleValue())
            });
        }

        PurchaseOrder purchaseOrder = new PurchaseOrder(
                poNumber,
                username == null ? AppConstants.OWNER_FULL_NAME : username,
                "GENERATED",
                totalCost.doubleValue(),
                itemsDoc,
                new Date());
        col(AppConstants.COL_PURCHASE_ORDERS).insertOne(purchaseOrder.toDocument());

        audit.log("PURCHASE_ORDER_CREATED", username,
                "Generated " + poNumber + " (" + toOrder.size() + " items, $" + totalCost + ")", true);

        File csvFile = new File(AppConstants.getPurchaseOrdersDir(), poNumber + ".csv");
        String[] headers = {
            "Orden Compra", "Codigo Repuesto", "Repuesto", "Proveedor",
            "Stock Actual", "Punto Reorden", "Cantidad Sugerida",
            "Costo Unitario ($)", "Subtotal Estimado ($)"
        };
        UniversalReportExporter.exportCsv(csvFile, headers, csvRows);
        return csvFile;
    }

    public static class OrderMarginRow {
        public String orderNumber;
        public String clientName;
        public String technician;
        public String statusLabel;
        public BigDecimal revenue;
        public BigDecimal partsCost;
        public BigDecimal margin;
        public double marginPercent;
        public double repairHours;
        public boolean delayed;
    }

    public static class TechnicianRankRow {
        public String technician;
        public int totalOrders;
        public int completedOrders;
        public double avgRepairHours;
        public BigDecimal totalRevenue;
        public BigDecimal totalMargin;
    }

    public static class PerformanceSummary {
        public List<OrderMarginRow> orderMargins = new ArrayList<>();
        public List<TechnicianRankRow> technicianRanking = new ArrayList<>();
        public BigDecimal totalRevenue = BigDecimal.ZERO;
        public BigDecimal totalPartsCost = BigDecimal.ZERO;
        public BigDecimal totalMargin = BigDecimal.ZERO;
        public double avgRepairHours = 0.0;
        public double lateDeliveryPercent = 0.0;
        public BigDecimal projectedMonthlyRevenue = BigDecimal.ZERO;
        public String projectionDetail = "";
    }

    public PerformanceSummary calculatePerformance() {
        PerformanceSummary summary = new PerformanceSummary();

        Map<String, BigDecimal> invoiceRevenueByOrder = new HashMap<>();
        Map<YearMonth, BigDecimal> monthlyRevenue = new HashMap<>();

        for (Document inv : col(AppConstants.COL_INVOICES).find()) {
            String status = AppConstants.toInvoiceStatusCode(inv.getString("status"));
            if (AppConstants.INVOICE_CANCELLED.equals(status)) {
                continue;
            }
            BigDecimal total = MongoInvoiceController.readMoney(inv, "finalTotal");
            String orderNum = inv.getString("repairOrderNumber");
            if (orderNum == null) {
                orderNum = inv.getString("orderNumber");
            }
            if (AppConstants.isRepairInvoice(inv.getString("type")) && orderNum != null && !orderNum.isBlank()) {
                invoiceRevenueByOrder.merge(orderNum, MongoInvoiceController.readMoney(inv, "subtotal"), BigDecimal::add);
            }
            Date issueDate = inv.getDate("issueDate");
            if (issueDate != null) {
                YearMonth ym = YearMonth.from(issueDate.toInstant().atZone(ZONE));
                monthlyRevenue.merge(ym, total, BigDecimal::add);
            }
        }

        Map<String, List<OrderMarginRow>> byTech = new LinkedHashMap<>();
        double totalHoursSum = 0.0;
        int timedOrders = 0;
        int completedForSla = 0;
        int delayedCount = 0;
        long defaultSlaMillis = 3L * 24L * 3600L * 1000L;

        for (Document order : col(AppConstants.COL_REPAIR_ORDERS).find()) {
            String orderNumber = safeStr(order.getString("orderNumber"));
            String clientName = safeStr(order.getString("clientName"));
            String tech = safeStr(order.getString("assignedTechnician"));
            if (tech.isBlank()) {
                tech = "Sin asignar";
            }
            String statusCode = AppConstants.toOrderStatusCode(order.getString("currentStatus"));

            BigDecimal partsCost = MongoInvoiceController.readMoney(order, "partsCost");
            BigDecimal orderTotal = MongoInvoiceController.readMoney(order, "totalAmount");
            BigDecimal revenue = invoiceRevenueByOrder.getOrDefault(orderNumber, orderTotal);
            BigDecimal margin = revenue.subtract(partsCost).setScale(2, RoundingMode.HALF_UP);
            double marginPct = revenue.compareTo(BigDecimal.ZERO) > 0
                    ? margin.multiply(BigDecimal.valueOf(100))
                            .divide(revenue, 2, RoundingMode.HALF_UP).doubleValue()
                    : 0.0;

            Date createdAt = order.getDate("createdAt");
            Date estimatedAt = order.getDate("estimatedDeliveryDate");
            Date finishedAt = extractCompletionDate(order);

            double repairHours = 0.0;
            boolean delayed = false;

            if (createdAt != null && finishedAt != null && !finishedAt.before(createdAt)) {
                repairHours = (finishedAt.getTime() - createdAt.getTime()) / (3600.0 * 1000.0);
                totalHoursSum += repairHours;
                timedOrders++;

                completedForSla++;
                Date deadline = estimatedAt != null
                        ? estimatedAt
                        : new Date(createdAt.getTime() + defaultSlaMillis);
                if (finishedAt.toInstant().atZone(ZONE).toLocalDate()
                        .isAfter(deadline.toInstant().atZone(ZONE).toLocalDate())) {
                    delayed = true;
                    delayedCount++;
                }
            }

            OrderMarginRow row = new OrderMarginRow();
            row.orderNumber = orderNumber;
            row.clientName = clientName;
            row.technician = tech;
            row.statusLabel = AppConstants.toOrderStatusLabel(statusCode);
            row.revenue = revenue.setScale(2, RoundingMode.HALF_UP);
            row.partsCost = partsCost.setScale(2, RoundingMode.HALF_UP);
            row.margin = margin;
            row.marginPercent = marginPct;
            row.repairHours = repairHours;
            row.delayed = delayed;

            summary.orderMargins.add(row);
            summary.totalRevenue = summary.totalRevenue.add(row.revenue);
            summary.totalPartsCost = summary.totalPartsCost.add(row.partsCost);
            summary.totalMargin = summary.totalMargin.add(row.margin);

            byTech.computeIfAbsent(tech, k -> new ArrayList<>()).add(row);
        }

        summary.avgRepairHours = timedOrders > 0 ? totalHoursSum / timedOrders : 0.0;
        summary.lateDeliveryPercent = completedForSla > 0
                ? (delayedCount * 100.0) / completedForSla
                : 0.0;

        for (Map.Entry<String, List<OrderMarginRow>> entry : byTech.entrySet()) {
            TechnicianRankRow tr = new TechnicianRankRow();
            tr.technician = entry.getKey();
            tr.totalOrders = entry.getValue().size();
            tr.totalRevenue = BigDecimal.ZERO;
            tr.totalMargin = BigDecimal.ZERO;
            double hrs = 0.0;
            int hrsCount = 0;

            for (OrderMarginRow r : entry.getValue()) {
                tr.totalRevenue = tr.totalRevenue.add(r.revenue);
                tr.totalMargin = tr.totalMargin.add(r.margin);
                if ("Lista".equals(r.statusLabel) || "Entregada".equals(r.statusLabel)) {
                    tr.completedOrders++;
                }
                if (r.repairHours > 0) {
                    hrs += r.repairHours;
                    hrsCount++;
                }
            }
            tr.avgRepairHours = hrsCount > 0 ? hrs / hrsCount : 0.0;
            summary.technicianRanking.add(tr);
        }

        summary.technicianRanking.sort(
                Comparator.comparing((TechnicianRankRow t) -> t.totalMargin).reversed()
                        .thenComparing(Comparator.comparingInt((TechnicianRankRow t) -> t.completedOrders).reversed()));

        YearMonth current = YearMonth.now(ZONE);
        BigDecimal sum3 = BigDecimal.ZERO;
        int monthsUsed = 0;
        StringBuilder detail = new StringBuilder();
        for (int i = 1; i <= 3; i++) {
            YearMonth ym = current.minusMonths(i);
            BigDecimal val = monthlyRevenue.getOrDefault(ym, BigDecimal.ZERO);
            if (val.compareTo(BigDecimal.ZERO) > 0) {
                sum3 = sum3.add(val);
                monthsUsed++;
            }
            if (detail.length() > 0) {
                detail.append(" | ");
            }
            detail.append(ym).append(": $").append(val.setScale(2, RoundingMode.HALF_UP));
        }

        if (monthsUsed > 0) {
            summary.projectedMonthlyRevenue = sum3.divide(
                    BigDecimal.valueOf(monthsUsed), 2, RoundingMode.HALF_UP);
        } else {
            summary.projectedMonthlyRevenue = monthlyRevenue
                    .getOrDefault(current, BigDecimal.ZERO)
                    .setScale(2, RoundingMode.HALF_UP);
        }
        summary.projectionDetail = detail.toString();

        return summary;
    }

    private Date extractCompletionDate(Document order) {
        List<Document> history = order.getList("statusHistory", Document.class);
        if (history != null) {
            for (int i = history.size() - 1; i >= 0; i--) {
                Document h = history.get(i);
                String st = AppConstants.toOrderStatusCode(h.getString("status"));
                if (AppConstants.ORDER_DELIVERED.equals(st) || AppConstants.ORDER_READY.equals(st)) {
                    Date d = h.getDate("date");
                    if (d != null) {
                        return d;
                    }
                }
            }
        }
        String current = AppConstants.toOrderStatusCode(order.getString("currentStatus"));
        if (AppConstants.ORDER_DELIVERED.equals(current) || AppConstants.ORDER_READY.equals(current)) {
            return order.getDate("updatedAt");
        }
        return null;
    }

    private static BigDecimal readPrice(Document doc) {
        if (doc == null) {
            return BigDecimal.ZERO;
        }
        for (String field : new String[]{"price", "unitPrice"}) {
            Object val = doc.get(field);
            if (val != null) {
                return MongoInvoiceController.readMoney(doc, field);
            }
        }
        return BigDecimal.ZERO;
    }

    private static int readInt(Document doc, String key, int def) {
        Object v = doc.get(key);
        if (v instanceof Number n) {
            return n.intValue();
        }
        return def;
    }

    private static String safeStr(String s) {
        return s == null ? "" : s.trim();
    }
}