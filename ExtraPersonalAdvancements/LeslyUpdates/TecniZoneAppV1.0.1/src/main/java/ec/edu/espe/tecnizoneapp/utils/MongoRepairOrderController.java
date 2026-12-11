package ec.edu.espe.tecnizoneapp.utils;

import ec.edu.espe.tecnizoneapp.model.IntakeChecklist;

import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.result.UpdateResult;

import org.bson.Document;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;

/**
 *
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */
public class MongoRepairOrderController {

    public static final String[] STATES = {
        "Registrada",
        "En Diagnostico",
        "Reparacion",
        "Lista",
        "Entregada",
        "Cancelada"
    };

    private final CatalogController catalogController = new CatalogController();

    private static final String ORDER_PREFIX = "ORD-";
    private static final Pattern ORDER_NUMBER_PATTERN =
            Pattern.compile("^ORD-(\\d+)$");
    private static final ZoneId ZONE = ZoneId.of("America/Guayaquil");

    private MongoCollection<Document> getCollection(String name) {

        return MongoController.getDatabase()
                .getCollection(name);
    }



    public void saveOrder(
            String orderNumber,
            String clientId,
            String serialNumber,
            String technician,
            String diagnosis,
            String status,
            LocalDate estimatedDeliveryDate,
            IntakeChecklist intake) {

        validateDeliveryDate(estimatedDeliveryDate);

        if (orderNumber.isBlank()
                || clientId.isBlank()
                || serialNumber.isBlank()
                || technician.isBlank()
                || diagnosis.isBlank()) {

            throw new IllegalArgumentException(
                    "Todos los campos son obligatorios."
            );
        }

        validateStatus(status);
        String statusCode = AppConstants.toOrderStatusCode(status);

        Document client = getCollection("clients")
                .find(eq("clientId", clientId))
                .first();

        if (client == null) {

            throw new IllegalArgumentException(
                    "El cliente no existe en MongoDB."
            );
        }

        Document equipment = getCollection("equipments")
                .find(eq("serialNumber", serialNumber))
                .first();

        if (equipment == null) {

            throw new IllegalArgumentException(
                    "El equipo no existe en MongoDB."
            );
        }

        if (!clientId.equals(
                equipment.getString("ownerClientId"))) {

            throw new IllegalArgumentException(
                    "El equipo no pertenece al cliente indicado."
            );
        }

        if (findOrder(orderNumber) != null) {

            throw new IllegalArgumentException(
                    "Ya existe una orden con ese numero."
            );
        }

        Date now = new Date();

        Document order = new Document()
                .append("orderNumber", orderNumber)
                .append("clientId", clientId)
                .append("clientName", client.getString("fullName"))
                .append("serialNumber", serialNumber)
                .append("deviceType", equipment.getString("deviceType"))
                .append("brand", equipment.getString("brand"))
                .append("assignedTechnician", technician)
                .append("assignedTechnicianId", catalogController.findTechnicianId(technician))
                .append("serviceCode", catalogController.findServiceCode(diagnosis))
                .append("diagnosis", diagnosis)
                .append("currentStatus", statusCode)
                .append("estimatedDeliveryDate",
                        toDate(estimatedDeliveryDate))
                .append("intakeChecklist", toDocument(intake))
                .append("serviceType", intake.serviceType())
                .append("createdAt", now)
                .append("updatedAt", now)
                .append("laborCost", 0.0)
                .append("partsCost", 0.0)
                .append("totalAmount", 0.0)
                .append("usedParts", new ArrayList<Document>())
                .append("statusHistory", List.of(
                        new Document("status", statusCode)
                                .append("date", now)
                ));

        getCollection("repairOrders").insertOne(order);

        System.out.println(
                ">> Orden de reparacion guardada en MongoDB."
        );
    }

    public ArrayList<Document> loadOrders() {

        ArrayList<Document> orders = new ArrayList<>();

        getCollection("repairOrders")
                .find()
                .sort(Sorts.descending("createdAt"))
                .into(orders);

        System.out.println(
                ">> Ordenes de reparacion cargadas desde MongoDB."
        );

        return orders;
    }



    public Document findOrder(String orderNumber) {

        return getCollection("repairOrders")
                .find(eq("orderNumber", orderNumber))
                .first();
    }



    public boolean updateStatus(
            String orderNumber,
            String newStatus) {

        validateStatus(newStatus);
        String statusCode = AppConstants.toOrderStatusCode(newStatus);

        Date now = new Date();

        UpdateResult result =
                getCollection("repairOrders").updateOne(
                        eq("orderNumber", orderNumber),
                        combine(
                                set("currentStatus", statusCode),
                                set("updatedAt", now),
                                push("statusHistory",
                                        new Document("status", statusCode)
                                                .append("date", now))
                        )
                );

        return result.getMatchedCount() > 0;
    }



    public boolean updateDiagnosis(
            String orderNumber,
            String diagnosis,
            String technician,
            LocalDate estimatedDeliveryDate) {

        if (diagnosis.isBlank() || technician.isBlank()) {

            throw new IllegalArgumentException(
                    "El diagnostico y el tecnico son obligatorios."
            );
        }

        if (estimatedDeliveryDate == null) {
            throw new IllegalArgumentException(
                    "Seleccione la fecha estimada de entrega."
            );
        }

        UpdateResult result =
                getCollection("repairOrders").updateOne(
                        eq("orderNumber", orderNumber),
                        combine(
                                set("diagnosis", diagnosis),
                                set("assignedTechnician", technician),
                                set("assignedTechnicianId", catalogController.findTechnicianId(technician)),
                                set("serviceCode", catalogController.findServiceCode(diagnosis)),
                                set("estimatedDeliveryDate",
                                        toDate(estimatedDeliveryDate)),
                                set("updatedAt", new Date())
                        )
                );

        return result.getMatchedCount() > 0;
    }


    /**
     * Elimina definitivamente una orden de reparacion.
     * Los repuestos usados en la orden se devuelven al inventario.
     * No se permite eliminar una orden que ya fue facturada.
     */
    public void deleteOrder(String orderNumber) {

        if (orderNumber == null || orderNumber.isBlank()) {

            throw new IllegalArgumentException(
                    "Ingrese el numero de la orden."
            );
        }

        try (ClientSession session =
                MongoController.getClient().startSession()) {

            session.withTransaction(() -> {

                Document order = getCollection("repairOrders")
                        .find(session, eq("orderNumber", orderNumber))
                        .first();

                if (order == null) {

                    throw new IllegalArgumentException(
                            "La orden no existe."
                    );
                }

                Document invoice = getCollection("invoices")
                        .find(session,
                                eq("repairOrderNumber", orderNumber))
                        .first();

                if (invoice != null) {

                    throw new IllegalArgumentException(
                            "No se puede eliminar: la orden ya fue "
                            + "facturada. Elimine primero la factura."
                    );
                }

                List<Document> usedParts =
                        order.getList("usedParts", Document.class);

                if (usedParts != null) {

                    for (Document detail : usedParts) {

                        Object quantity = detail.get("quantityUsed");

                        if (quantity instanceof Number number) {

                            getCollection("parts").updateOne(
                                    session,
                                    eq("code",
                                            detail.getString("partCode")),
                                    inc("currentStock",
                                            number.intValue())
                            );
                        }
                    }
                }

                getCollection("repairOrders").deleteOne(
                        session,
                        eq("_id", order.get("_id"))
                );

                return null;
            });
        }

        System.out.println(
                ">> Orden de reparacion eliminada de MongoDB."
        );
    }

    public ArrayList<Document> findOrdersByClient(
            String clientId) {

        ArrayList<Document> orders = new ArrayList<>();

        getCollection("repairOrders")
                .find(eq("clientId", clientId))
                .into(orders);

        return orders;
    }
    

    // ==================== PB-01: ID UNICO DE ORDEN ====================

    /** Next free order number: ORD-001, ORD-002, ... */
    public String generateNextOrderNumber() {

        int highest = 0;

        for (Document order : getCollection("repairOrders")
                .find(regex("orderNumber", ORDER_NUMBER_PATTERN.pattern()))) {

            Matcher matcher = ORDER_NUMBER_PATTERN.matcher(
                    order.getString("orderNumber"));

            if (matcher.matches()) {

                highest = Math.max(highest,
                        Integer.parseInt(matcher.group(1)));
            }
        }

        return String.format("%s%03d", ORDER_PREFIX, highest + 1);
    }

    // ==================== PB-03 / PB-04 ====================

    private void validateDeliveryDate(LocalDate date) {

        if (date == null) {
            throw new IllegalArgumentException(
                    "Seleccione la fecha estimada de entrega."
            );
        }

        if (date.isBefore(LocalDate.now(ZONE))) {
            throw new IllegalArgumentException(
                    "La fecha estimada de entrega no puede ser anterior a hoy."
            );
        }
    }

    private static Date toDate(LocalDate date) {

        return Date.from(date.atStartOfDay(ZONE).toInstant());
    }

    public static LocalDate toLocalDate(Date date) {

        return date == null
                ? null
                : date.toInstant().atZone(ZONE).toLocalDate();
    }

    private static Document toDocument(IntakeChecklist intake) {

        return new Document()
                .append("underWarranty", intake.underWarranty())
                .append("hasPhysicalDamage", intake.hasPhysicalDamage())
                .append("includesAccessories", intake.includesAccessories())
                .append("coveredByWarranty", intake.isCoveredByWarranty());
    }

    private void validateStatus(String status) {
        if (!AppConstants.isValidOrderStatus(status)) {
            throw new IllegalArgumentException("Estado de orden no valido: " + status);
        }
    }
}
