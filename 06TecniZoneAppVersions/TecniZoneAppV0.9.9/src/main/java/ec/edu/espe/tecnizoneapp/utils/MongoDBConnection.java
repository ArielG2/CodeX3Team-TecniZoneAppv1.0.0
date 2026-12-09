
package ec.edu.espe.tecnizoneapp.utils;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

import org.bson.Document;

/**
 *
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */

public class MongoDBConnection {

    private static MongoClient mongoClient;

    public static synchronized MongoClient getClient() {

        if (mongoClient == null) {

            String uri = System.getenv("MONGODB_URI");

            if (uri == null || uri.isBlank()) {

                throw new IllegalStateException(
                        "MONGODB_URI has not been configured"
                );
            }

            mongoClient = MongoClients.create(uri);
        }

        return mongoClient;
    }

    public static MongoDatabase getDatabase() {

        return getClient().getDatabase("TecniZoneApp");
    }

    public static void testConnection() {

        MongoDatabase database = getDatabase();

        database.runCommand(new Document("ping", 1));

        System.out.println(
                "Successful connection to MongoDB Atlas"
        );
    }

    public static synchronized void closeConnection() {

        if (mongoClient != null) {

            mongoClient.close();

            mongoClient = null;
        }
    }
}
