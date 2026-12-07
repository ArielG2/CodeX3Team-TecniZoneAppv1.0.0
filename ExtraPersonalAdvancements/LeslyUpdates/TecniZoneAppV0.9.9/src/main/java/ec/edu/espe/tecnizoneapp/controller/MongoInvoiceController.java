package ec.edu.espe.tecnizoneapp.controller;

import ec.edu.espe.tecnizoneapp.model.InvoiceLine;
import ec.edu.espe.tecnizoneapp.model.InvoicePrintData;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import ec.edu.espe.tecnizoneapp.utils.MongoDBConnection;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.ClientSession;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.result.UpdateResult;

import org.bson.Document;
import org.bson.types.Decimal128;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;

/**
 *
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */

public class MongoInvoiceController {

    /** VAT rate (IVA) printed on the invoice PDF, in percent. */
    public static final BigDecimal VAT_RATE = BigDecimal.valueOf(15);

    private static final String REPAIR_TYPE = "Reparacion";
    private static final String LABOR_DESCRIPTION = "Mano de obra";

    private MongoCollection<Document> collection(String name) {

        return MongoDBConnection.getDatabase()
                .getCollection(name);
    }

    public void prepareIndexes() {

        collection("invoices").createIndex(
                Indexes.ascending("invoiceNumber"),
                new IndexOptions().unique(true)
        );

        collection("invoices").createIndex(
                Indexes.ascending("repairOrderNumber"),
                new IndexOptions().unique(true).sparse(true)
        );
    }

    // ==================== CALCULOS ====================

    public BigDecimal calculateTax(
            BigDecimal subtotal, BigDecimal taxRate) {

        return subtotal.multiply(taxRate)
                .divide(BigDecimal.valueOf(100),
                        2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTotal(
            BigDecimal subtotal, BigDecimal taxRate) {

        return subtotal.add(
                calculateTax(subtotal, taxRate)
        ).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal money(BigDecimal value) {

        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private void validate(
            String number,
            String clientId,
            BigDecimal subtotal,
            BigDecimal taxRate) {

        if (number.isBlank() || clientId.isBlank()) {

            throw new IllegalArgumentException(
                    "Ingrese el numero de factura y el cliente."
            );
        }

        if (subtotal.signum() < 0
                || taxRate.signum() < 0
                || taxRate.compareTo(
                        BigDecimal.valueOf(100)) > 0) {

            throw new IllegalArgumentException(
                    "Subtotal o porcentaje de IVA invalido."
            );
        }
    }

    // ==================== DOCUMENTO FACTURA ====================

    private Document buildInvoice(
            String number,
            Document client,
            String type,
            BigDecimal subtotal,
            BigDecimal taxRate,
            String paymentMethod) {

        subtotal = money(subtotal);

        return new Document("_id", number)
                .append("invoiceNumber", number)
                .append("clientId", client.getString("clientId"))
                .append("clientName", client.getString("fullName"))
                .append("type", type)
                .append("subtotal", new Decimal128(subtotal))
                .append("taxRate", new Decimal128(taxRate))
                .append("taxAmount", new Decimal128(
                        calculateTax(subtotal, taxRate)))
                .append("finalTotal", new Decimal128(
                        calculateTotal(subtotal, taxRate)))
                .append("paymentMethod", paymentMethod)
                .append("issueDate", new Date())
                .append("status", AppConstants.INVOICE_ISSUED);
    }

    // ==================== FACTURA DE REPARACION ====================

    public void saveRepairInvoice(
            String number,
            String clientId,
            String orderNumber,
            BigDecimal subtotal,
            BigDecimal taxRate,
            String paymentMethod) {

        validate(number, clientId, subtotal, taxRate);

        prepareIndexes();

        Document client = collection("clients")
                .find(eq("clientId", clientId))
                .first();

        if (client == null) {

            throw new IllegalArgumentException(
                    "El cliente no existe."
            );
        }

        Document order = collection("repairOrders")
                .find(eq("orderNumber", orderNumber))
                .first();

        if (order == null) {

            throw new IllegalArgumentException(
                    "La orden de reparacion no existe."
            );
        }

        if (!clientId.equals(order.getString("clientId"))) {

            throw new IllegalArgumentException(
                    "La orden no pertenece al cliente."
            );
        }

        String status = AppConstants.toOrderStatusCode(order.getString("currentStatus"));

        if (!AppConstants.ORDER_READY.equals(status)
                && !AppConstants.ORDER_DELIVERED.equals(status)) {

            throw new IllegalArgumentException(
                    "La reparacion debe estar lista o entregada."
            );
        }

        if (collection("invoices")
                .find(eq("repairOrderNumber", orderNumber))
                .first() != null) {

            throw new IllegalArgumentException(
                    "La orden ya tiene una factura."
            );
        }

        // PB-07: el subtotal de la factura es el total calculado de la
        // orden (mano de obra + repuestos), no un valor escrito a mano.
        BigDecimal orderTotal =
                MongoRepairCostController.calculateOrderTotal(order);

        if (orderTotal.signum() <= 0) {

            throw new IllegalArgumentException(
                    "La orden no tiene costos registrados. Registre la "
                    + "mano de obra y los repuestos antes de facturar."
            );
        }

        Document invoice = buildInvoice(
                number, client, "Reparacion",
                orderTotal, taxRate, paymentMethod
        );

        invoice.append("repairOrderNumber", orderNumber);

        collection("invoices").insertOne(invoice);

        System.out.println(
                ">> Factura de reparacion guardada en MongoDB."
        );
    }

    // ==================== VENTA DIRECTA ====================

    public void saveDirectSale(
            String number,
            String clientId,
            String partCode,
            int quantity,
            BigDecimal taxRate,
            String paymentMethod) {

        validate(number, clientId,
                BigDecimal.ZERO, taxRate);

        if (quantity <= 0 || partCode.isBlank()) {

            throw new IllegalArgumentException(
                    "Ingrese un repuesto y una cantidad valida."
            );
        }

        prepareIndexes();

        try (ClientSession session =
                MongoDBConnection.getClient().startSession()) {

            session.withTransaction(() -> {

                Document client = collection("clients")
                        .find(session, eq("clientId", clientId))
                        .first();

                if (client == null) {

                    throw new IllegalArgumentException(
                            "El cliente no existe."
                    );
                }

                Document part = collection("parts")
                        .find(session, eq("code", partCode))
                        .first();

                if (part == null) {

                    throw new IllegalArgumentException(
                            "El repuesto no existe."
                    );
                }

                BigDecimal unitPrice =
                        readMoney(part, "price");

                BigDecimal subtotal = money(
                        unitPrice.multiply(
                                BigDecimal.valueOf(quantity))
                );

                UpdateResult result = collection("parts")
                        .updateOne(
                                session,
                                and(
                                        eq("_id", part.get("_id")),
                                        gte("currentStock", quantity)
                                ),
                                inc("currentStock", -quantity)
                        );

                if (result.getModifiedCount() == 0) {

                    throw new IllegalArgumentException(
                            "Stock insuficiente."
                    );
                }

                Document invoice = buildInvoice(
                        number, client, "Venta directa",
                        subtotal, taxRate, paymentMethod
                );

                invoice.append("partCode", partCode)
                        .append("partName", part.getString("name"))
                        .append("quantity", quantity)
                        .append("unitPrice",
                                new Decimal128(unitPrice));

                collection("invoices")
                        .insertOne(session, invoice);

                return null;
            });
        }

        System.out.println(
                ">> Venta registrada y stock actualizado."
        );
    }

    // ==================== ACTUALIZAR ====================

    /**
     * Actualiza el IVA, el metodo de pago y, en facturas de reparacion,
     * el subtotal. En una venta directa el subtotal no cambia porque
     * depende del repuesto y la cantidad vendidos.
     *
     * @param subtotal nuevo subtotal (se ignora en ventas directas)
     */
    public void updateInvoice(
            String number,
            BigDecimal subtotal,
            BigDecimal taxRate,
            String paymentMethod) {

        if (number == null || number.isBlank()) {

            throw new IllegalArgumentException(
                    "Ingrese el numero de factura."
            );
        }

        if (paymentMethod == null || paymentMethod.isBlank()) {

            throw new IllegalArgumentException(
                    "Seleccione el metodo de pago."
            );
        }

        Document invoice = findInvoice(number);

        if (invoice == null) {

            throw new IllegalArgumentException(
                    "La factura no existe."
            );
        }

        BigDecimal finalSubtotal = readMoney(invoice, "subtotal");

        if ("Reparacion".equals(invoice.getString("type"))) {

            // PB-07: el subtotal siempre es el total calculado de la orden
            Document order = collection("repairOrders")
                    .find(eq("orderNumber",
                            invoice.getString("repairOrderNumber")))
                    .first();

            if (order != null) {
                finalSubtotal =
                        MongoRepairCostController.calculateOrderTotal(order);
            }
        }

        if (finalSubtotal == null) {

            throw new IllegalArgumentException(
                    "Ingrese el subtotal."
            );
        }

        validate(number, "-", finalSubtotal, taxRate);

        finalSubtotal = money(finalSubtotal);

        collection("invoices").updateOne(
                eq("invoiceNumber", number),
                combine(
                        set("subtotal", new Decimal128(finalSubtotal)),
                        set("taxRate", new Decimal128(taxRate)),
                        set("taxAmount", new Decimal128(
                                calculateTax(finalSubtotal, taxRate))),
                        set("finalTotal", new Decimal128(
                                calculateTotal(finalSubtotal, taxRate))),
                        set("paymentMethod", paymentMethod),
                        set("updatedAt", new Date())
                )
        );

        System.out.println(
                ">> Factura actualizada en MongoDB."
        );
    }

    // ==================== TOTAL DE LA ORDEN (PB-07) ====================

    /**
     * Devuelve el total calculado de una orden de reparacion
     * (mano de obra + repuestos) para usarlo como subtotal de la factura.
     */
    public BigDecimal getRepairOrderTotal(String orderNumber) {

        if (orderNumber == null || orderNumber.isBlank()) {

            throw new IllegalArgumentException(
                    "Ingrese el ID de la orden."
            );
        }

        Document order = collection("repairOrders")
                .find(eq("orderNumber", orderNumber.trim()))
                .first();

        if (order == null) {

            throw new IllegalArgumentException(
                    "La orden de reparacion no existe."
            );
        }

        return MongoRepairCostController.calculateOrderTotal(order);
    }

    // ==================== ELIMINAR ====================

    /**
     * Elimina una factura. Si era una venta directa, las unidades
     * vendidas se devuelven al inventario.
     */
    public void deleteInvoice(String number) {

        if (number == null || number.isBlank()) {

            throw new IllegalArgumentException(
                    "Ingrese el numero de factura."
            );
        }

        try (ClientSession session =
                MongoDBConnection.getClient().startSession()) {

            session.withTransaction(() -> {

                Document invoice = collection("invoices")
                        .find(session, eq("invoiceNumber", number))
                        .first();

                if (invoice == null) {

                    throw new IllegalArgumentException(
                            "La factura no existe."
                    );
                }

                if ("Venta directa".equals(invoice.getString("type"))
                        && invoice.get("quantity") instanceof Number qty) {

                    collection("parts").updateOne(
                            session,
                            eq("code", invoice.getString("partCode")),
                            inc("currentStock", qty.intValue())
                    );
                }

                collection("invoices").deleteOne(
                        session,
                        eq("invoiceNumber", number)
                );

                return null;
            });
        }

        System.out.println(
                ">> Factura eliminada de MongoDB."
        );
    }

    // ==================== CONSULTAR ====================

    public ArrayList<Document> loadInvoices() {

        ArrayList<Document> invoices = new ArrayList<>();

        collection("invoices")
                .find()
                .sort(Sorts.descending("issueDate"))
                .into(invoices);

        return invoices;
    }

    public Document findInvoice(String number) {

        return collection("invoices")
                .find(eq("invoiceNumber", number))
                .first();
    }

    public Document findPart(String code) {

        return collection("parts")
                .find(eq("code", code))
                .first();
    }

    // ==================== DATOS PARA EL PDF ====================

    public InvoicePrintData loadPrintData(String invoiceNumber) {

        Document invoice = findInvoice(invoiceNumber);

        if (invoice == null) {

            throw new IllegalArgumentException(
                    "La factura no existe."
            );
        }

        BigDecimal subtotal = readMoney(invoice, "subtotal");

        return new InvoicePrintData(
                invoiceNumber,
                invoice.getDate("issueDate"),
                invoice.getString("clientName"),
                findClientPhone(invoice.getString("clientId")),
                loadInvoiceLines(invoice),
                subtotal,
                VAT_RATE,
                calculateTax(subtotal, VAT_RATE),
                calculateTotal(subtotal, VAT_RATE)
        );
    }

    private String findClientPhone(String clientId) {

        Document client = collection("clients")
                .find(eq("clientId", clientId))
                .first();

        return client == null
                ? ""
                : client.getString("phoneNumber");
    }

    private List<InvoiceLine> loadInvoiceLines(Document invoice) {

        return REPAIR_TYPE.equals(invoice.getString("type"))
                ? loadRepairLines(invoice)
                : List.of(loadDirectSaleLine(invoice));
    }

    private List<InvoiceLine> loadRepairLines(Document invoice) {

        Document order = collection("repairOrders")
                .find(eq("orderNumber",
                        invoice.getString("repairOrderNumber")))
                .first();

        if (order == null) {

            throw new IllegalArgumentException(
                    "La orden de reparacion de la factura no existe."
            );
        }

        List<InvoiceLine> lines = new ArrayList<>();

        for (Document part : order.getList(
                "usedParts", Document.class, List.of())) {

            lines.add(new InvoiceLine(
                    part.getString("partName"),
                    ((Number) part.get("quantityUsed")).intValue(),
                    readMoney(part, "unitPrice"),
                    readMoney(part, "subtotal")
            ));
        }

        BigDecimal laborCost =
                MongoRepairCostController.readCost(order, "laborCost");

        if (laborCost.signum() > 0) {

            lines.add(new InvoiceLine(
                    LABOR_DESCRIPTION, 1, laborCost, laborCost));
        }

        return lines;
    }

    private InvoiceLine loadDirectSaleLine(Document invoice) {

        return new InvoiceLine(
                invoice.getString("partName"),
                ((Number) invoice.get("quantity")).intValue(),
                readMoney(invoice, "unitPrice"),
                readMoney(invoice, "subtotal")
        );
    }

    public static BigDecimal readMoney(
            Document document, String field) {

        Object value = document.get(field);

        if (value instanceof Decimal128 decimal) {

            return decimal.bigDecimalValue();
        }

        if (value instanceof Number number) {

            return new BigDecimal(number.toString());
        }

        throw new IllegalArgumentException(
                "Valor monetario invalido: " + field
        );
    }
}
