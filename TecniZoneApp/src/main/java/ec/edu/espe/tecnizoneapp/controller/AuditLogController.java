package ec.edu.espe.tecnizoneapp.controller;

import com.mongodb.client.MongoCollection;
import ec.edu.espe.tecnizoneapp.model.AuditLog;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import java.util.Date;
import org.bson.Document;

/**
 * Records security and operational events into the "auditLogs" collection.
 *
 * @author CodeX3Team, @ESPE
 */
public class AuditLogController {

    private MongoCollection<Document> collection() {
        return MongoController.getCollection(AppConstants.COL_AUDIT_LOGS);
    }

    public void log(String eventType, String username, String details, boolean success) {
        try {
            AuditLog entry = new AuditLog(eventType, username, details, success, new Date());
            collection().insertOne(entry.toDocument());
        } catch (Exception ignored) {
        }
    }
}
