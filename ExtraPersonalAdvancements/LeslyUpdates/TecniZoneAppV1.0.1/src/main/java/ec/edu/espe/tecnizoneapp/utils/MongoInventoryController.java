package ec.edu.espe.tecnizoneapp.utils;

import ec.edu.espe.tecnizoneapp.model.Part;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.result.UpdateResult;

import org.bson.Document;
import java.util.ArrayList;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;

/**
 *
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */
public class MongoInventoryController {

    private final CatalogController catalogController = new CatalogController();
    private final StockAlertController stockAlertController = new StockAlertController();

    private MongoCollection<Document> getCollection() {

        return MongoController.getDatabase()
                .getCollection("parts");
    }



    private void validatePart(Part part) {

        if (part.getCode() == null
                || part.getCode().isBlank()
                || part.getName() == null
                || part.getName().isBlank()
                || part.getCurrentStock() < 0
                || part.getMinStock() < 0
                || part.getPrice() < 0
                || !Double.isFinite(part.getPrice())) {

            throw new IllegalArgumentException(
                    "Los datos del repuesto no son validos."
            );
        }
    }

    public void savePart(Part part, String supplier) {

        validatePart(part);

        getCollection().updateOne(
                eq("code", part.getCode()),
                combine(
                        set("name", part.getName()),
                        set("supplier", supplier),
                        set("supplierId", catalogController.ensureSupplier(supplier)),
                        set("currentStock", part.getCurrentStock()),
                        set("minStock", part.getMinStock()),
                        set("price", part.getPrice())
                ),
                new UpdateOptions().upsert(true)
        );

        System.out.println(
                ">> Repuesto guardado en MongoDB correctamente."
        );
    }

    /**
     * Actualiza todos los datos de un repuesto que ya existe.
     * El codigo identifica el registro y no se modifica.
     *
     * @return false si el repuesto no existe
     */
    public boolean updatePart(Part part, String supplier) {

        validatePart(part);

        UpdateResult result = getCollection().updateOne(
                eq("code", part.getCode()),
                combine(
                        set("name", part.getName()),
                        set("supplier", supplier),
                        set("supplierId", catalogController.ensureSupplier(supplier)),
                        set("currentStock", part.getCurrentStock()),
                        set("minStock", part.getMinStock()),
                        set("price", part.getPrice())
                )
        );

        if (result.getMatchedCount() > 0) {

            System.out.println(
                    ">> Repuesto actualizado en MongoDB correctamente."
            );

            return true;
        }

        return false;
    }

    /**
     * Indica si el repuesto esta usado en ordenes que todavia estan
     * abiertas (no entregadas ni canceladas).
     */
    public boolean isUsedInActiveOrders(String code) {

        return MongoController.getDatabase()
                .getCollection("repairOrders")
                .find(and(
                        eq("usedParts.partCode", code),
                        nin("currentStatus", AppConstants.ORDER_DELIVERED, AppConstants.ORDER_CANCELLED, "Entregada", "Cancelada")
                ))
                .first() != null;
    }


    public ArrayList<Part> loadParts() {

        ArrayList<Part> parts = new ArrayList<>();

        for (Document doc : getCollection().find()) {

            Part part = new Part(
                    doc.getString("code"),
                    doc.getString("name"),
                    ((Number) doc.get("currentStock")).intValue(),
                    ((Number) doc.get("minStock")).intValue(),
                    MongoInvoiceController.readMoney(doc, "price").doubleValue()
            );

            parts.add(part);
            stockAlertController.synchronize(part);
        }

        System.out.println(
                ">> Inventario cargado desde MongoDB."
        );

        return parts;
    }


    public Part findPart(String code) {

        Document doc = getCollection()
                .find(eq("code", code))
                .first();

        if (doc == null) {
            return null;
        }

        return new Part(
                doc.getString("code"),
                doc.getString("name"),
                ((Number) doc.get("currentStock")).intValue(),
                ((Number) doc.get("minStock")).intValue(),
                MongoInvoiceController.readMoney(doc, "price").doubleValue()
        );
    }


    public boolean increaseStock(String code, int quantity) {

        if (quantity <= 0) {
            return false;
        }

        UpdateResult result = getCollection().updateOne(
                and(
                        eq("code", code),
                        lte("currentStock",
                                Integer.MAX_VALUE - quantity)
                ),
                inc("currentStock", quantity)
        );

        if (result.getModifiedCount() > 0) {

            System.out.println(
                    ">> Stock incrementado correctamente en MongoDB."
            );

            return true;
        }

        return false;
    }


    public boolean decreaseStock(String code, int quantity) {

        if (quantity <= 0) {
            return false;
        }

        UpdateResult result = getCollection().updateOne(
                and(
                        eq("code", code),
                        gte("currentStock", quantity)
                ),
                inc("currentStock", -quantity)
        );

        if (result.getModifiedCount() > 0) {

            System.out.println(
                    ">> Stock reducido correctamente en MongoDB."
            );

            return true;
        }

        return false;
    }


    public boolean deletePart(String code) {

        if (MongoController.getCollection(AppConstants.COL_REPAIR_ORDERS)
                .find(eq("usedParts.partCode", code)).first() != null
                || MongoController.getCollection(AppConstants.COL_INVOICES)
                .find(eq("partCode", code)).first() != null
                || MongoController.getCollection(AppConstants.COL_PURCHASE_ORDERS)
                .find(or(eq("partCode", code), eq("items.partCode", code))).first() != null) {

            throw new IllegalArgumentException(
                    "No se puede eliminar: el repuesto tiene movimientos u ordenes asociados."
            );
        }

        boolean deleted = getCollection()
                .deleteOne(eq("code", code))
                .getDeletedCount() > 0;

        if (deleted) {

            System.out.println(
                    ">> Repuesto eliminado de MongoDB."
            );
        }

        return deleted;
    }

    // ==================== ALERTAS DE STOCK ====================

    public String getStockAlert(Part part) {

        if (part.getCurrentStock() == 0) {
            return "Agotado";
        }

        if (part.getCurrentStock() < AppConstants.LOW_STOCK_THRESHOLD) {
            return "Stock bajo";
        }

        return "Disponible";
    }


    public String getSupplier(String code) {

        Document doc = getCollection()
                .find(eq("code", code))
                .first();

        if (doc == null) {
            return "N/A";
        }

        return doc.getString("supplier") == null
                ? "N/A"
                : doc.getString("supplier");
    }
}
