package ec.edu.espe.tecnizoneapp.controller;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import ec.edu.espe.tecnizoneapp.utils.MongoDBConnection;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bson.Document;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.combine;
import static com.mongodb.client.model.Updates.set;

/**
 * Ensures all 12 MongoDB collections exist and safely migrates legacy Spanish
 * status values in repairOrders and invoices to English constants without
 * losing existing data.
 *
 * @author CodeX3Team, @ESPE
 */
public class MongoMigrationController {

    private static volatile boolean migrated = false;

    public static synchronized void runIfNeeded() {
        if (migrated) {
            return;
        }
        try {
            MongoDatabase db = MongoDBConnection.getDatabase();
            ensureCollections(db);
            seedInitialCatalogs(db);
            migrateOrderStatuses(db);
            migrateInvoiceStatuses(db);
            migrated = true;
        } catch (Exception ex) {
            System.err.println(">> Migration skipped: " + ex.getMessage());
        }
    }

    private static void ensureCollections(MongoDatabase db) {
        Set<String> existing = new HashSet<>();
        for (String name : db.listCollectionNames()) {
            existing.add(name);
        }
        String[] required = {
            AppConstants.COL_CLIENTS,
            AppConstants.COL_EQUIPMENTS,
            AppConstants.COL_INVOICES,
            AppConstants.COL_PARTS,
            AppConstants.COL_REPAIR_ORDERS,
            AppConstants.COL_SYSTEM_USERS,
            AppConstants.COL_SUPPLIERS,
            AppConstants.COL_TECHNICIANS,
            AppConstants.COL_SERVICE_CATALOG,
            AppConstants.COL_STOCK_ALERTS,
            AppConstants.COL_PURCHASE_ORDERS,
            AppConstants.COL_AUDIT_LOGS
        };
        for (String col : required) {
            if (!existing.contains(col)) {
                db.createCollection(col);
            }
        }
    }

    private static void seedInitialCatalogs(MongoDatabase db) {
        MongoCollection<Document> techs = db.getCollection(AppConstants.COL_TECHNICIANS);
        if (techs.countDocuments() == 0) {
            techs.insertOne(new Document()
                    .append("technicianId", "TEC-001")
                    .append("fullName", AppConstants.OWNER_FULL_NAME)
                    .append("specialty", "Propietario / Diagnostico y Microelectronica")
                    .append("active", true)
                    .append("createdAt", new Date()));
        }

        MongoCollection<Document> catalog = db.getCollection(AppConstants.COL_SERVICE_CATALOG);
        if (catalog.countDocuments() == 0) {
            catalog.insertMany(List.of(
                    new Document("serviceCode", "SRV-001")
                            .append("name", "Diagnostico general")
                            .append("basePrice", 10.0)
                            .append("estimatedHours", 1),
                    new Document("serviceCode", "SRV-002")
                            .append("name", "Mantenimiento preventivo")
                            .append("basePrice", 25.0)
                            .append("estimatedHours", 2),
                    new Document("serviceCode", "SRV-003")
                            .append("name", "Cambio de pantalla / bateria")
                            .append("basePrice", 30.0)
                            .append("estimatedHours", 3)
            ));
        }
    }

    private static void migrateOrderStatuses(MongoDatabase db) {
        MongoCollection<Document> orders = db.getCollection(AppConstants.COL_REPAIR_ORDERS);
        for (Document doc : orders.find()) {
            String current = doc.getString("currentStatus");
            String mappedCurrent = AppConstants.toOrderStatusCode(current);
            boolean changed = current != null && !current.equals(mappedCurrent);

            List<Document> rawHistory = doc.getList("statusHistory", Document.class);
            List<Document> newHistory = null;
            if (rawHistory != null) {
                newHistory = new ArrayList<>(rawHistory.size());
                for (Document entry : rawHistory) {
                    String st = entry.getString("status");
                    String mappedSt = AppConstants.toOrderStatusCode(st);
                    if (st != null && !st.equals(mappedSt)) {
                        changed = true;
                    }
                    Document copy = new Document(entry);
                    copy.put("status", mappedSt);
                    newHistory.add(copy);
                }
            }

            if (changed) {
                if (newHistory != null) {
                    orders.updateOne(
                            eq("_id", doc.get("_id")),
                            combine(
                                    set("currentStatus", mappedCurrent),
                                    set("statusHistory", newHistory)
                            ));
                } else {
                    orders.updateOne(
                            eq("_id", doc.get("_id")),
                            set("currentStatus", mappedCurrent));
                }
            }
        }
    }

    private static void migrateInvoiceStatuses(MongoDatabase db) {
        MongoCollection<Document> invoices = db.getCollection(AppConstants.COL_INVOICES);
        for (Document doc : invoices.find()) {
            String status = doc.getString("status");
            String mapped = AppConstants.toInvoiceStatusCode(status);
            if (status != null && !status.equals(mapped)) {
                invoices.updateOne(
                        eq("_id", doc.get("_id")),
                        set("status", mapped));
            }
        }
    }
}
