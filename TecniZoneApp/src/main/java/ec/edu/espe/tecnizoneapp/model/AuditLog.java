package ec.edu.espe.tecnizoneapp.model;

import java.util.Date;
import org.bson.Document;

/** Domain entity persisted in the existing MongoDB auditLogs collection. */
public class AuditLog {
    private final String eventType;
    private final String username;
    private final String details;
    private final boolean success;
    private final Date timestamp;

    public AuditLog(String eventType, String username, String details, boolean success, Date timestamp) {
        this.eventType = eventType;
        this.username = username == null ? "UNKNOWN" : username;
        this.details = details == null ? "" : details;
        this.success = success;
        this.timestamp = timestamp == null ? new Date() : new Date(timestamp.getTime());
    }

    public Document toDocument() {
        return new Document("eventType", eventType)
                .append("username", username)
                .append("details", details)
                .append("success", success)
                .append("timestamp", new Date(timestamp.getTime()));
    }
}
