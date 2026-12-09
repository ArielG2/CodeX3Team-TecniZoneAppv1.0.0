
package ec.edu.espe.tecnizoneapp.controller;

import ec.edu.espe.tecnizoneapp.utils.MongoDBConnection;

import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.result.UpdateResult;

import org.bson.Document;
import org.bson.types.Decimal128;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;

public class MongoRepairCostController {

    private MongoCollection<Document> collection(String name) {

        return MongoDBConnection.getDatabase()
                .getCollection(name);
    }

    // ==================== VALIDAR ORDEN ====================

    private Document validateOrder(
            ClientSession session, String orderNumber) {

        Document order = collection("repairOrders")
                .find(session, eq("orderNumber", orderNumber))
                .first();

        if (order == null) {

            throw new IllegalArgumentException(
                    "La orden no existe."
            );
        }

        String status = order.getString("currentStatus");

        if ("Entregada".equals(status)
                || "Cancelada".equals(status)) {

            throw new IllegalArgumentException(
                    "No se pueden modificar los costos "
                    + "de una orden entregada o cancelada."
            );
        }

        Document invoice = collection("invoices")
                .find(session,
                        eq("repairOrderNumber", orderNumber))
                .first();

        if (invoice != null) {

            throw new IllegalArgumentException(
                    "La orden ya fue facturada."
            );
        }

        return order;
    }

    // ==================== AGREGAR REPUESTO ====================

    public void addPart(
            String orderNumber,
            String partCode,
            int quantity) {

        if (orderNumber.isBlank()
                || partCode.isBlank()
                || quantity <= 0) {

            throw new IllegalArgumentException(
                    "Ingrese una orden, repuesto y cantidad valida."
            );
        }

        try (ClientSession session =
                MongoDBConnection.getClient().startSession()) {

            session.withTransaction(() -> {

                Document order =
                        validateOrder(session, orderNumber);

                Document part = collection("parts")
                        .find(session, eq("code", partCode))
                        .first();

                if (part == null) {

                    throw new IllegalArgumentException(
                            "El repuesto no existe."
                    );
                }

                BigDecimal unitPrice =
                        MongoInvoiceController.readMoney(
                                part, "price");

                if (unitPrice.signum() < 0) {

                    throw new IllegalArgumentException(
                            "Precio de repuesto invalido."
                    );
                }

                BigDecimal subtotal = money(
                        unitPrice.multiply(
                                BigDecimal.valueOf(quantity))
                );

                UpdateResult stockResult =
                        collection("parts").updateOne(
                                session,
                                and(
                                        eq("_id", part.get("_id")),
                                        gte("currentStock", quantity)
                                ),
                                inc("currentStock", -quantity)
                        );

                if (stockResult.getModifiedCount() == 0) {

                    throw new IllegalArgumentException(
                            "Stock insuficiente."
                    );
                }

                BigDecimal laborCost =
                        readCost(order, "laborCost");

                BigDecimal partsCost =
                        readCost(order, "partsCost")
                                .add(subtotal);

                BigDecimal total =
                        laborCost.add(partsCost);

                Document detail = new Document()
                        .append("detailId",
                                UUID.randomUUID().toString())
                        .append("partCode", partCode)
                        .append("partName", part.getString("name"))
                        .append("quantityUsed", quantity)
                        .append("unitPrice",
                                new Decimal128(unitPrice))
                        .append("subtotal",
                                new Decimal128(subtotal))
                        .append("createdAt", new Date());

                UpdateResult orderResult =
                        collection("repairOrders").updateOne(
                                session,
                                eq("_id", order.get("_id")),
                                combine(
                                        push("usedParts", detail),
                                        set("partsCost",
                                                new Decimal128(
                                                        money(partsCost))),
                                        set("totalAmount",
                                                new Decimal128(
                                                        money(total))),
                                        set("updatedAt", new Date())
                                )
                        );

                if (orderResult.getMatchedCount() == 0) {

                    throw new IllegalStateException(
                            "No se pudo actualizar la orden."
                    );
                }

                return null;
            });
        }

        System.out.println(
                ">> Repuesto agregado y stock actualizado."
        );
    }

    // ==================== MANO DE OBRA ====================

    public void updateLaborCost(
            String orderNumber,
            BigDecimal laborCost) {

        if (orderNumber.isBlank()
                || laborCost.signum() < 0) {

            throw new IllegalArgumentException(
                    "Ingrese una orden y un costo valido."
            );
        }

        BigDecimal finalLaborCost = money(laborCost);

        try (ClientSession session =
                MongoDBConnection.getClient().startSession()) {

            session.withTransaction(() -> {

                Document order =
                        validateOrder(session, orderNumber);

                BigDecimal partsCost =
                        readCost(order, "partsCost");

                BigDecimal total =
                        finalLaborCost.add(partsCost);

                collection("repairOrders").updateOne(
                        session,
                        eq("_id", order.get("_id")),
                        combine(
                                set("laborCost",
                                        new Decimal128(finalLaborCost)),
                                set("totalAmount",
                                        new Decimal128(money(total))),
                                set("updatedAt", new Date())
                        )
                );

                return null;
            });
        }

        System.out.println(
                ">> Mano de obra actualizada correctamente."
        );
    }

    // ==================== RETIRAR REPUESTO ====================

    public void removePart(
            String orderNumber,
            String detailId) {

        try (ClientSession session =
                MongoDBConnection.getClient().startSession()) {

            session.withTransaction(() -> {

                Document order =
                        validateOrder(session, orderNumber);

                Document selected = null;

                for (Document detail : getUsedParts(order)) {

                    if (detailId.equals(
                            detail.getString("detailId"))) {

                        selected = detail;
                        break;
                    }
                }

                if (selected == null) {

                    throw new IllegalArgumentException(
                            "El detalle no existe."
                    );
                }

                String partCode =
                        selected.getString("partCode");

                int quantity =
                        selected.getInteger("quantityUsed");

                BigDecimal subtotal =
                        readCost(selected, "subtotal");

                UpdateResult stockResult =
                        collection("parts").updateOne(
                                session,
                                and(
                                        eq("code", partCode),
                                        lte("currentStock",
                                                Integer.MAX_VALUE - quantity)
                                ),
                                inc("currentStock", quantity)
                        );

                if (stockResult.getMatchedCount() == 0) {

                    throw new IllegalArgumentException(
                            "No se pudo devolver el repuesto "
                            + "al inventario."
                    );
                }

                BigDecimal partsCost =
                        readCost(order, "partsCost")
                                .subtract(subtotal);

                if (partsCost.signum() < 0) {

                    throw new IllegalStateException(
                            "Costo de repuestos inconsistente."
                    );
                }

                BigDecimal total =
                        readCost(order, "laborCost")
                                .add(partsCost);

                collection("repairOrders").updateOne(
                        session,
                        eq("_id", order.get("_id")),
                        combine(
                                pull("usedParts",
                                        new Document(
                                                "detailId", detailId)),
                                set("partsCost",
                                        new Decimal128(money(partsCost))),
                                set("totalAmount",
                                        new Decimal128(money(total))),
                                set("updatedAt", new Date())
                        )
                );

                return null;
            });
        }

        System.out.println(
                ">> Repuesto retirado y devuelto al inventario."
        );
    }

    // ==================== MODIFICAR CANTIDAD ====================

    /**
     * Cambia la cantidad usada de un repuesto de la orden y ajusta
     * el inventario con la diferencia.
     */
    public void updatePartQuantity(
            String orderNumber,
            String detailId,
            int newQuantity) {

        if (orderNumber.isBlank()
                || detailId == null
                || newQuantity <= 0) {

            throw new IllegalArgumentException(
                    "Ingrese una orden y una cantidad valida."
            );
        }

        try (ClientSession session =
                MongoDBConnection.getClient().startSession()) {

            session.withTransaction(() -> {

                Document order =
                        validateOrder(session, orderNumber);

                Document selected = null;

                for (Document detail : getUsedParts(order)) {

                    if (detailId.equals(
                            detail.getString("detailId"))) {

                        selected = detail;
                        break;
                    }
                }

                if (selected == null) {

                    throw new IllegalArgumentException(
                            "El detalle no existe."
                    );
                }

                String partCode = selected.getString("partCode");

                int oldQuantity =
                        ((Number) selected.get("quantityUsed"))
                                .intValue();

                int difference = newQuantity - oldQuantity;

                if (difference == 0) {

                    return null;
                }

                if (difference > 0) {

                    UpdateResult stockResult =
                            collection("parts").updateOne(
                                    session,
                                    and(
                                            eq("code", partCode),
                                            gte("currentStock",
                                                    difference)
                                    ),
                                    inc("currentStock", -difference)
                            );

                    if (stockResult.getModifiedCount() == 0) {

                        throw new IllegalArgumentException(
                                "Stock insuficiente."
                        );
                    }

                } else {

                    UpdateResult stockResult =
                            collection("parts").updateOne(
                                    session,
                                    and(
                                            eq("code", partCode),
                                            lte("currentStock",
                                                    Integer.MAX_VALUE
                                                    + difference)
                                    ),
                                    inc("currentStock", -difference)
                            );

                    if (stockResult.getMatchedCount() == 0) {

                        throw new IllegalArgumentException(
                                "No se pudo devolver el repuesto "
                                + "al inventario."
                        );
                    }
                }

                BigDecimal newSubtotal = money(
                        readCost(selected, "unitPrice")
                                .multiply(
                                        BigDecimal.valueOf(newQuantity))
                );

                BigDecimal partsCost =
                        readCost(order, "partsCost")
                                .subtract(readCost(selected, "subtotal"))
                                .add(newSubtotal);

                if (partsCost.signum() < 0) {

                    throw new IllegalStateException(
                            "Costo de repuestos inconsistente."
                    );
                }

                BigDecimal total =
                        readCost(order, "laborCost").add(partsCost);

                collection("repairOrders").updateOne(
                        session,
                        eq("_id", order.get("_id")),
                        combine(
                                set("usedParts.$[d].quantityUsed",
                                        newQuantity),
                                set("usedParts.$[d].subtotal",
                                        new Decimal128(newSubtotal)),
                                set("partsCost",
                                        new Decimal128(money(partsCost))),
                                set("totalAmount",
                                        new Decimal128(money(total))),
                                set("updatedAt", new Date())
                        ),
                        new UpdateOptions().arrayFilters(
                                List.of(eq("d.detailId", detailId)))
                );

                return null;
            });
        }

        System.out.println(
                ">> Cantidad de repuesto actualizada."
        );
    }

    // ==================== CONSULTAR ORDEN ====================

    public Document findOrder(String orderNumber) {

        return collection("repairOrders")
                .find(eq("orderNumber", orderNumber))
                .first();
    }

    public ArrayList<Document> getUsedParts(Document order) {

        java.util.List<Document> details =
                order.getList("usedParts", Document.class);

        return details == null
                ? new ArrayList<>()
                : new ArrayList<>(details);
    }

    // ==================== COSTOS ====================

    public static BigDecimal readCost(
            Document document, String field) {

        if (document.get(field) == null) {

            return BigDecimal.ZERO;
        }

        return MongoInvoiceController.readMoney(
                document, field);
    }

    private BigDecimal money(BigDecimal value) {

        return value.setScale(
                2, RoundingMode.HALF_UP);
    }
}
