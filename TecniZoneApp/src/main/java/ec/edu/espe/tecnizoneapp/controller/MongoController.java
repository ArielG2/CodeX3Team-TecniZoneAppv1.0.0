package ec.edu.espe.tecnizoneapp.controller;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import ec.edu.espe.tecnizoneapp.utils.MongoDBConnection;
import org.bson.Document;

/** Central MongoDB access facade. The original connection/configuration stays untouched. */
public final class MongoController {
    private MongoController() { }

    public static MongoClient getClient() {
        return MongoDBConnection.getClient();
    }

    public static MongoDatabase getDatabase() {
        return MongoDBConnection.getDatabase();
    }

    public static MongoCollection<Document> getCollection(String collectionName) {
        if (collectionName == null || collectionName.isBlank()) {
            throw new IllegalArgumentException("El nombre de la colección es obligatorio.");
        }
        return getDatabase().getCollection(collectionName);
    }
}
