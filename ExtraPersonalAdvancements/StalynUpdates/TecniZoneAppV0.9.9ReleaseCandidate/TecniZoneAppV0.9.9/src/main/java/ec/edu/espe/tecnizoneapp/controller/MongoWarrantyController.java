package ec.edu.espe.tecnizoneapp.controller;

import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import ec.edu.espe.tecnizoneapp.utils.MongoDBConnection;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.result.UpdateResult;

import org.bson.Document;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;


/**
 *
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */
public class MongoWarrantyController {

    private static final ZoneId ZONE =
            ZoneId.of("America/Guayaquil");

    private MongoCollection<Document> collection() {

        return MongoDBConnection.getDatabase()
                .getCollection("repairOrders");
    }

    // ==================== REGISTRAR GARANTIA ====================

    public void saveWarranty(
            String orderNumber,
            int days,
            boolean hasPhysicalDamage,
            boolean includesAccessories,
            String observations) {

        if (orderNumber.isBlank()) {

            throw new IllegalArgumentException(
                    "Ingrese el numero de orden."
            );
        }

        if (days <= 0 || days > 3650) {

            throw new IllegalArgumentException(
                    "Ingrese una duracion valida en dias."
            );
        }

        Document order = collection()
                .find(eq("orderNumber", orderNumber))
                .first();

        if (order == null) {

            throw new IllegalArgumentException(
                    "La orden no existe."
            );
        }

        if (!AppConstants.ORDER_DELIVERED.equals(
                AppConstants.toOrderStatusCode(order.getString("currentStatus")))) {

            throw new IllegalArgumentException(
                    "La orden debe estar entregada."
            );
        }

        if (order.get("warranty") != null) {

            throw new IllegalArgumentException(
                    "La orden ya tiene una garantia registrada."
            );
        }

        LocalDate start = LocalDate.now(ZONE);

        LocalDate expiration = start.plusDays(days);

        boolean valid = !hasPhysicalDamage;

        Document warranty = new Document()
                .append("checklistId", "GAR-" + orderNumber)
                .append("serialNumber",
                        order.getString("serialNumber"))
                .append("durationDays", days)
                .append("startDate", start.toString())
                .append("expirationDate", expiration.toString())
                .append("hasPhysicalDamage", hasPhysicalDamage)
                .append("includesAccessories", includesAccessories)
                .append("isWarrantyValid", valid)
                .append("observations", observations)
                .append("createdAt", new Date());

        String status = valid
                ? "Vigente"
                : "No valida";

        UpdateResult result = collection().updateOne(
                and(
                        eq("_id", order.get("_id")),
                        in("currentStatus", AppConstants.ORDER_DELIVERED, "Entregada"),
                        exists("warranty", false)
                ),
                combine(
                        set("warranty", warranty),
                        set("warrantyStatus", status),
                        set("updatedAt", new Date())
                )
        );

        if (result.getModifiedCount() == 0) {

            throw new IllegalArgumentException(
                    "No se pudo registrar la garantia."
            );
        }

        System.out.println(
                ">> Garantia registrada en MongoDB."
        );
    }

    // ==================== ACTUALIZAR GARANTIA ====================

    /**
     * Actualiza una garantia existente. La fecha de inicio se conserva
     * y el vencimiento se recalcula con la nueva duracion.
     */
    public void updateWarranty(
            String orderNumber,
            int days,
            boolean hasPhysicalDamage,
            boolean includesAccessories,
            String observations) {

        if (orderNumber.isBlank()) {

            throw new IllegalArgumentException(
                    "Ingrese el numero de orden."
            );
        }

        if (days <= 0 || days > 3650) {

            throw new IllegalArgumentException(
                    "Ingrese una duracion valida en dias."
            );
        }

        Document order = findWarranty(orderNumber);

        if (order == null) {

            throw new IllegalArgumentException(
                    "No existe una garantia para esa orden."
            );
        }

        Document current = order.get("warranty", Document.class);

        LocalDate start = LocalDate.parse(
                current.getString("startDate")
        );

        LocalDate expiration = start.plusDays(days);

        boolean valid = !hasPhysicalDamage;

        collection().updateOne(
                and(
                        eq("_id", order.get("_id")),
                        exists("warranty", true)
                ),
                combine(
                        set("warranty.durationDays", days),
                        set("warranty.expirationDate",
                                expiration.toString()),
                        set("warranty.hasPhysicalDamage",
                                hasPhysicalDamage),
                        set("warranty.includesAccessories",
                                includesAccessories),
                        set("warranty.isWarrantyValid", valid),
                        set("warranty.observations", observations),
                        set("warranty.updatedAt", new Date()),
                        set("warrantyStatus",
                                valid ? "Vigente" : "No valida"),
                        set("updatedAt", new Date())
                )
        );

        System.out.println(
                ">> Garantia actualizada en MongoDB."
        );
    }

    // ==================== ELIMINAR GARANTIA ====================

    /**
     * Elimina la garantia de una orden (la orden se conserva).
     *
     * @return false si la orden no tenia garantia
     */
    public boolean deleteWarranty(String orderNumber) {

        UpdateResult result = collection().updateOne(
                and(
                        eq("orderNumber", orderNumber),
                        exists("warranty", true)
                ),
                combine(
                        unset("warranty"),
                        unset("warrantyStatus"),
                        set("updatedAt", new Date())
                )
        );

        if (result.getModifiedCount() > 0) {

            System.out.println(
                    ">> Garantia eliminada de MongoDB."
            );

            return true;
        }

        return false;
    }

    // ==================== CONSULTAR GARANTIA ====================

    public Document findWarranty(String orderNumber) {

        return collection().find(
                and(
                        eq("orderNumber", orderNumber),
                        exists("warranty", true)
                )
        ).first();
    }

    // ==================== CARGAR GARANTIAS ====================

    public ArrayList<Document> loadWarranties() {

        ArrayList<Document> warranties =
                new ArrayList<>();

        collection()
                .find(exists("warranty", true))
                .into(warranties);

        return warranties;
    }

    // ==================== ESTADO ACTUAL ====================

    public static String getWarrantyStatus(Document order) {

        Document warranty =
                order.get("warranty", Document.class);

        if (warranty == null) {

            return "No registrada";
        }

        if (!warranty.getBoolean(
                "isWarrantyValid", false)) {

            return "No valida";
        }

        LocalDate expiration = LocalDate.parse(
                warranty.getString("expirationDate")
        );

        if (!LocalDate.now(ZONE).isBefore(expiration)) {

            return "Vencida";
        }

        return "Vigente";
    }
}
