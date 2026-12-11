package ec.edu.espe.tecnizoneapp.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.bson.Document;

/** Domain entity persisted in the existing MongoDB purchaseOrders collection. */
public class PurchaseOrder {
    private final String purchaseOrderNumber;
    private final String createdBy;
    private final String status;
    private final double totalEstimatedCost;
    private final List<Document> items;
    private final Date createdAt;

    public PurchaseOrder(String purchaseOrderNumber, String createdBy, String status,
            double totalEstimatedCost, List<Document> items, Date createdAt) {
        this.purchaseOrderNumber = purchaseOrderNumber;
        this.createdBy = createdBy;
        this.status = status;
        this.totalEstimatedCost = totalEstimatedCost;
        this.items = items == null ? List.of() : new ArrayList<>(items);
        this.createdAt = createdAt == null ? new Date() : new Date(createdAt.getTime());
    }

    public Document toDocument() {
        return new Document("purchaseOrderNumber", purchaseOrderNumber)
                .append("createdBy", createdBy)
                .append("status", status)
                .append("totalEstimatedCost", totalEstimatedCost)
                .append("itemCount", items.size())
                .append("items", new ArrayList<>(items))
                .append("createdAt", new Date(createdAt.getTime()));
    }
}
