package ec.edu.espe.tecnizoneapp.controller;

import ec.edu.espe.tecnizoneapp.utils.MongoDBConnection;
import ec.edu.espe.tecnizoneapp.utils.PasswordCipher;
import ec.edu.espe.tecnizoneapp.utils.RecoveryKey;

import com.mongodb.ErrorCategory;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Collation;
import com.mongodb.client.model.CollationStrength;
import com.mongodb.client.model.DeleteOptions;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.UpdateOptions;

import org.bson.Document;

import java.util.Date;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.set;

/**
 * Registro, inicio de sesion y recuperacion de cuentas guardadas en la
 * coleccion "systemUsers" de MongoDB.
 *
 * El usuario se guarda tal cual; la contrasena se guarda cifrada con
 * PasswordCipher y se descifra al iniciar sesion.
 *
 * @author CodeX3Team, @ESPE
 */
public class MongoUserController {

    private static final String COLLECTION = "systemUsers";

    private static final String DEFAULT_ROLE = "Tecnico";

    /** El nombre de usuario no distingue mayusculas de minusculas. */
    private static final Collation COLLATION = Collation.builder()
            .locale("en")
            .collationStrength(CollationStrength.SECONDARY)
            .build();

    private static boolean indexReady = false;

    private MongoCollection<Document> collection() {

        MongoCollection<Document> users = MongoDBConnection.getDatabase()
                .getCollection(COLLECTION);

        synchronized (MongoUserController.class) {

            if (!indexReady) {

                users.createIndex(
                        Indexes.ascending("username"),
                        new IndexOptions().unique(true).collation(COLLATION));

                indexReady = true;
            }
        }

        return users;
    }

    private Document findUser(String username) {

        return collection()
                .find(eq("username", username.trim()))
                .collation(COLLATION)
                .first();
    }

    // ==================== VALIDACIONES ====================

    private void validateUsername(String username) {

        if (username == null
                || !username.trim().matches("[A-Za-z0-9._]{3,20}")) {

            throw new IllegalArgumentException(
                    "El usuario debe tener entre 3 y 20 caracteres: "
                    + "letras, numeros, punto o guion bajo."
            );
        }
    }

    private void validatePassword(String password) {

        if (!PasswordCipher.isValidPassword(password)
                || password.length() < 4
                || password.length() > 20) {

            throw new IllegalArgumentException(
                    "La contrasena debe tener entre 4 y 20 caracteres, "
                    + "solo letras y numeros (sin espacios, tildes ni "
                    + "simbolos)."
            );
        }
    }

    private void validateRecoveryWord(String word) {

        if (!RecoveryKey.isValid(word)) {

            throw new IllegalArgumentException(
                    "La palabra de recuperacion debe tener al menos "
                    + "3 caracteres."
            );
        }
    }

    // ==================== REGISTRO ====================

    public void register(
            String username,
            String password,
            String recoveryWord) {

        validateUsername(username);
        validatePassword(password);
        validateRecoveryWord(recoveryWord);

        String cleanUser = username.trim();

        if (findUser(cleanUser) != null) {

            throw new IllegalArgumentException(
                    "Ese usuario ya existe. Elija otro nombre."
            );
        }

        Document user = new Document()
                .append("username", cleanUser)
                .append("password", PasswordCipher.encrypt(password))
                .append("userRole", DEFAULT_ROLE)
                .append("recoveryKey",
                        RecoveryKey.hash(cleanUser, recoveryWord))
                .append("createdAt", new Date());

        try {

            collection().insertOne(user);

        } catch (MongoWriteException ex) {

            if (ex.getError().getCategory()
                    == ErrorCategory.DUPLICATE_KEY) {

                throw new IllegalArgumentException(
                        "Ese usuario ya existe. Elija otro nombre."
                );
            }

            throw ex;
        }
    }

    // ==================== LOGIN ====================

    /**
     * Descifra la contrasena guardada y la compara con la ingresada.
     *
     * @return el nombre de usuario tal como quedo registrado
     */
    public String login(String username, String password) {

        if (username == null || username.isBlank()
                || password == null || password.isEmpty()) {

            throw new IllegalArgumentException(
                    "Ingrese usuario y contrasena."
            );
        }

        Document user = findUser(username);

        if (user == null) {

            throw new IllegalArgumentException(
                    "Usuario o contrasena incorrectos."
            );
        }

        String storedPlain = PasswordCipher.decrypt(
                user.getString("password"));

        if (!storedPlain.equals(password)) {

            throw new IllegalArgumentException(
                    "Usuario o contrasena incorrectos."
            );
        }

        return user.getString("username");
    }

    // ==================== RECUPERACION ====================

    /** Comprueba usuario + palabra de recuperacion. */
    public void verifyRecovery(String username, String recoveryWord) {

        if (username == null || username.isBlank()
                || recoveryWord == null || recoveryWord.isBlank()) {

            throw new IllegalArgumentException(
                    "Ingrese el usuario y la palabra de recuperacion."
            );
        }

        Document user = findUser(username);

        String expected = user == null
                ? null : user.getString("recoveryKey");

        String received = RecoveryKey.hash(
                user == null ? username : user.getString("username"),
                recoveryWord);

        if (expected == null || !expected.equals(received)) {

            throw new IllegalArgumentException(
                    "Usuario o palabra de recuperacion incorrectos."
            );
        }
    }

    public void resetPassword(
            String username,
            String recoveryWord,
            String newPassword) {

        verifyRecovery(username, recoveryWord);
        validatePassword(newPassword);

        collection().updateOne(
                eq("username", username.trim()),
                set("password", PasswordCipher.encrypt(newPassword)),
                new UpdateOptions().collation(COLLATION));
    }

    public void deleteAccount(String username, String recoveryWord) {

        verifyRecovery(username, recoveryWord);

        collection().deleteOne(
                eq("username", username.trim()),
                new DeleteOptions().collation(COLLATION));
    }
}
