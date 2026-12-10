package ec.edu.espe.tecnizoneapp.controller;

import com.mongodb.client.MongoCollection;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import ec.edu.espe.tecnizoneapp.utils.MongoDBConnection;
import java.util.Date;
import org.bson.Document;

/**
 * Records security and operational events into the "auditLogs" collection.
 *
 * @author CodeX3Team, @ESPE
 */
public class AuditLogController {

    private MongoCollection<Document> collection() {
        return MongoDBConnection.getDatabase()
                .getCollection(AppConstants.COL_AUDIT_LOGS);
    }

    public void log(String eventType, String username, String details, boolean success) {
        try {
            Document doc = new Document()
                    .append("eventType", eventType)
                    .append("username", username == null ? "UNKNOWN" : username)
                    .append("details", details == null ? "" : details)
                    .append("success", success)
                    .append("timestamp", new Date());
            collection().insertOne(doc);
        } catch (Exception ignored) {
        }
    }
}
