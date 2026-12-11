package ec.edu.espe.tecnizoneapp.utils;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.UpdateOptions;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TreeSet;
import java.util.UUID;
import org.bson.Document;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;

/**
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */
public class CatalogController {

    public List<String> loadTechnicianNames() {
        TreeSet<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Document technician : MongoController.getCollection(AppConstants.COL_TECHNICIANS)
                .find(ne("active", false))) {
            addName(names, technician.getString("fullName"));
        }
        return new ArrayList<>(names);
    }

    public List<String> loadSupplierNames() {
        TreeSet<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Document supplier : MongoController.getCollection(AppConstants.COL_SUPPLIERS)
                .find(ne("active", false))) {
            addName(names, supplierName(supplier));
        }
        return new ArrayList<>(names);
    }

    public List<String> loadServiceNames() {
        TreeSet<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Document service : MongoController.getCollection(AppConstants.COL_SERVICE_CATALOG)
                .find(ne("active", false))) {
            String name = service.getString("name");
            addName(names, name == null ? service.getString("serviceName") : name);
        }
        return new ArrayList<>(names);
    }

    public String findTechnicianId(String name) {
        Document technician = MongoController.getCollection(AppConstants.COL_TECHNICIANS)
                .find(and(eq("fullName", name), ne("active", false))).first();
        return technician == null ? null : technician.getString("technicianId");
    }

    public String findServiceCode(String name) {
        Document service = MongoController.getCollection(AppConstants.COL_SERVICE_CATALOG)
                .find(and(or(eq("name", name), eq("serviceName", name)), ne("active", false))).first();
        return service == null ? null : service.getString("serviceCode");
    }

    public String ensureSupplier(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String cleanName = name.trim();
        MongoCollection<Document> suppliers = MongoController.getCollection(AppConstants.COL_SUPPLIERS);
        Document existing = suppliers.find(or(eq("name", cleanName), eq("companyName", cleanName))).first();
        if (existing != null) {
            return existing.getString("supplierId");
        }
        String supplierId = "SUP-" + UUID.randomUUID().toString();
        suppliers.updateOne(eq("companyName", cleanName), combine(
                setOnInsert("supplierId", supplierId),
                setOnInsert("name", cleanName),
                setOnInsert("createdAt", new Date()),
                setOnInsert("active", true)), new UpdateOptions().upsert(true));
        Document saved = suppliers.find(eq("companyName", cleanName)).first();
        return saved == null ? null : saved.getString("supplierId");
    }

    private static String supplierName(Document supplier) {
        String name = supplier.getString("name");
        return name == null || name.isBlank() ? supplier.getString("companyName") : name;
    }

    private static void addName(TreeSet<String> names, String name) {
        if (name != null && !name.isBlank()) {
            names.add(name.trim());
        }
    }
}
