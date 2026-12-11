
package ec.edu.espe.tecnizoneapp.utils;

import ec.edu.espe.tecnizoneapp.utils.MongoDBConnection;

/**
 *
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */
public class MongoDBTest {

    public static void main(String[] args) {
        try {
            MongoDBConnection.testConnection();
        } finally {
            MongoDBConnection.closeConnection();
        }
    }
}
