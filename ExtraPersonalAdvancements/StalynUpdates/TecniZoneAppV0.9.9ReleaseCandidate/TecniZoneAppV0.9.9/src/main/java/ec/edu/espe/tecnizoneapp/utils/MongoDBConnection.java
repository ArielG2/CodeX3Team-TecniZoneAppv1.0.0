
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

    private static final String[] URI_FILE_NAMES = {
        "mongodb.uri", "mongodb.uri.txt", "mongodb.txt"
    };

    
    private static String resolveUri() {

        String uri = clean(System.getenv("MONGODB_URI"));

        if (isValidUri(uri)) {
            return uri;
        }

        uri = clean(System.getProperty("MONGODB_URI"));

        if (isValidUri(uri)) {
            return uri;
        }

        for (java.nio.file.Path dir : candidateDirectories()) {

            for (String name : URI_FILE_NAMES) {

                java.nio.file.Path file = dir.resolve(name);

                if (java.nio.file.Files.isReadable(file)
                        && java.nio.file.Files.isRegularFile(file)) {

                    String found = readUriFromFile(file);

                    if (found != null) {
                        return found;
                    }
                }
            }
        }

        return null;
    }

    private static java.util.List<java.nio.file.Path> candidateDirectories() {

        java.util.Set<java.nio.file.Path> dirs
                = new java.util.LinkedHashSet<>();

        addWithParents(dirs, java.nio.file.Paths.get("")
                .toAbsolutePath());

        String userDir = System.getProperty("user.dir");

        if (userDir != null) {
            addWithParents(dirs, java.nio.file.Paths.get(userDir)
                    .toAbsolutePath());
        }

        try {
            java.nio.file.Path codeSource = java.nio.file.Paths.get(
                    MongoDBConnection.class.getProtectionDomain()
                            .getCodeSource().getLocation().toURI())
                    .toAbsolutePath();

            if (java.nio.file.Files.isRegularFile(codeSource)) {
                codeSource = codeSource.getParent();
            }

            addWithParents(dirs, codeSource);

        } catch (Exception ignored) {
        }

        return new java.util.ArrayList<>(dirs);
    }

    private static void addWithParents(
            java.util.Set<java.nio.file.Path> dirs,
            java.nio.file.Path start) {

        java.nio.file.Path current = start;

        for (int i = 0; i < 4 && current != null; i++) {
            dirs.add(current);
            current = current.getParent();
        }
    }

    private static String readUriFromFile(java.nio.file.Path file) {

        try {

            byte[] bytes = java.nio.file.Files.readAllBytes(file);

            String text = decode(bytes);

            for (String line : text.split("\\R")) {

                String value = clean(line);

                if (value.regionMatches(true, 0, "MONGODB_URI=", 0, 12)) {
                    value = clean(value.substring(12));
                }

                if (isValidUri(value)) {
                    return value;
                }
            }

        } catch (java.io.IOException ex) {

            throw new IllegalStateException(
                    "No se pudo leer el archivo " + file, ex);
        }

        return null;
    }

    private static String decode(byte[] bytes) {

        if (bytes.length >= 2
                && (bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xFE) {
            return new String(bytes, java.nio.charset.StandardCharsets.UTF_16LE);
        }

        if (bytes.length >= 2
                && (bytes[0] & 0xFF) == 0xFE && (bytes[1] & 0xFF) == 0xFF) {
            return new String(bytes, java.nio.charset.StandardCharsets.UTF_16BE);
        }

        return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
    }

    private static String clean(String value) {

        if (value == null) {
            return null;
        }

        String v = value.replace("\uFEFF", "").replace("\u0000", "").trim();

        if (v.length() >= 2
                && ((v.startsWith("\"") && v.endsWith("\""))
                || (v.startsWith("'") && v.endsWith("'")))) {
            v = v.substring(1, v.length() - 1).trim();
        }

        return v;
    }

    private static boolean isValidUri(String value) {

        return value != null
                && (value.startsWith("mongodb://")
                || value.startsWith("mongodb+srv://"));
    }

    public static synchronized MongoClient getClient() {

        if (mongoClient == null) {

            String uri = resolveUri();

            if (uri == null || uri.isBlank()) {

                throw new IllegalStateException(
                        "No se encontro la cadena de conexion de MongoDB. "
                        + "Defina la variable de entorno MONGODB_URI o "
                        + "escriba la cadena en el archivo 'mongodb.uri' "
                        + "(en la carpeta del proyecto). Carpeta de trabajo: "
                        + java.nio.file.Paths.get("").toAbsolutePath()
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
