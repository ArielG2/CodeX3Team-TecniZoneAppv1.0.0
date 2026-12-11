package ec.edu.espe.tecnizoneapp.utils;

import com.mongodb.client.MongoCollection;
import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;
import org.bson.Document;
import org.bson.conversions.Bson;
import ec.edu.espe.tecnizoneapp.model.Part;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;

/**
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */
public class StockAlertController {

    public void synchronize(Part part) {
        MongoCollection<Document> alerts = MongoController.getCollection(AppConstants.COL_STOCK_ALERTS);
        Bson partFilter = and(or(eq("partCode", part.getCode()), eq("affectedPartCode", part.getCode())),
                ne("alertType", "REPLENISHMENT"));
        Bson openFilter = and(partFilter, ne("isResolved", true));
        int stock = part.getCurrentStock();
        if (stock >= AppConstants.LOW_STOCK_THRESHOLD) {
            alerts.updateMany(openFilter, combine(set("isResolved", true), set("resolvedAt", new Date())));
            return;
        }
        Document existing = alerts.find(openFilter).first();
        String level = stock == 0 ? "CRITICAL" : "LOW";
        if (existing == null) {
            alerts.insertOne(new Document("alertId", "ALT-" + UUID.randomUUID())
                    .append("alertType", "LOW_STOCK")
                    .append("partCode", part.getCode())
                    .append("affectedPartCode", part.getCode())
                    .append("partName", part.getName())
                    .append("currentStock", stock)
                    .append("alertLevel", level)
                    .append("triggerDate", LocalDate.now().toString())
                    .append("alertMessage", "Stock menor a " + AppConstants.LOW_STOCK_THRESHOLD)
                    .append("isResolved", false)
                    .append("updatedAt", new Date()));
        } else if (!Integer.valueOf(stock).equals(existing.get("currentStock"))
                || !level.equals(existing.getString("alertLevel"))) {
            alerts.updateOne(eq("_id", existing.get("_id")), combine(
                    set("alertType", "LOW_STOCK"), set("partCode", part.getCode()),
                    set("affectedPartCode", part.getCode()), set("partName", part.getName()),
                    set("currentStock", stock), set("alertLevel", level),
                    set("isResolved", false), set("updatedAt", new Date())));
        }
    }
}
