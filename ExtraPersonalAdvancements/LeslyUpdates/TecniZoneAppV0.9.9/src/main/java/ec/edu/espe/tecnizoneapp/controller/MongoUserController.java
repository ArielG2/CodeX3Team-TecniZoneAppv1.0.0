package ec.edu.espe.tecnizoneapp.controller;

import com.mongodb.ErrorCategory;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Collation;
import com.mongodb.client.model.CollationStrength;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.UpdateOptions;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import ec.edu.espe.tecnizoneapp.utils.MongoDBConnection;
import ec.edu.espe.tecnizoneapp.utils.PasswordCipher;
import ec.edu.espe.tecnizoneapp.utils.RecoveryKey;
import java.util.Date;
import org.bson.Document;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.combine;
import static com.mongodb.client.model.Updates.set;

/**
 * Owner-only authentication, first-time setup, password change, and recovery
 * backed by MongoDB "systemUsers" with PBKDF2 hashing and "auditLogs" tracking.
 *
 * @author CodeX3Team, @ESPE
 */
public class MongoUserController {

    private static final Collation COLLATION = Collation.builder()
            .locale("en")
            .collationStrength(CollationStrength.SECONDARY)
            .build();

    private static boolean indexReady = false;
    private final AuditLogController audit = new AuditLogController();

    private MongoCollection<Document> collection() {
        MongoCollection<Document> users = MongoDBConnection.getDatabase()
                .getCollection(AppConstants.COL_SYSTEM_USERS);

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

    public boolean hasOwner() {
        return collection().countDocuments() > 0;
    }

    private void validateUsername(String username) {
        if (username == null || !username.trim().matches("[A-Za-z0-9._]{3,20}")) {
            throw new IllegalArgumentException(
                    "El usuario debe tener entre 3 y 20 caracteres: "
                    + "letras, numeros, punto o guion bajo.");
        }
    }

    private void validatePassword(String password) {
        if (!PasswordCipher.isValidPassword(password)) {
            throw new IllegalArgumentException(
                    "La contrasena debe tener entre 4 y 32 caracteres y sin espacios.");
        }
    }

    private void validateRecoveryWord(String word) {
        if (!RecoveryKey.isValid(word)) {
            throw new IllegalArgumentException(
                    "La palabra de recuperacion debe tener al menos 3 caracteres.");
        }
    }

    public void registerOwner(String username, String password, String recoveryWord) {
        if (hasOwner()) {
            throw new IllegalStateException(
                    "El propietario del sistema (" + AppConstants.OWNER_FULL_NAME
                    + ") ya se encuentra configurado.");
        }
        validateUsername(username);
        validatePassword(password);
        validateRecoveryWord(recoveryWord);

        String cleanUser = username.trim();
        Document owner = new Document()
                .append("username", cleanUser)
                .append("fullName", AppConstants.OWNER_FULL_NAME)
                .append("password", PasswordCipher.encrypt(password))
                .append("userRole", AppConstants.OWNER_ROLE)
                .append("recoveryKey", RecoveryKey.hash(cleanUser, recoveryWord))
                .append("createdAt", new Date());

        try {
            collection().insertOne(owner);
            audit.log("OWNER_CREATED", cleanUser,
                    "Owner account created for " + AppConstants.OWNER_FULL_NAME, true);
        } catch (MongoWriteException ex) {
            if (ex.getError().getCategory() == ErrorCategory.DUPLICATE_KEY) {
                throw new IllegalArgumentException("Ese usuario ya existe.");
            }
            throw ex;
        }
    }

    public String login(String username, String password) {
        if (username == null || username.isBlank()
                || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Ingrese usuario y contrasena.");
        }

        Document user = findUser(username);
        if (user == null) {
            audit.log("LOGIN_FAILED", username.trim(), "User not found", false);
            throw new IllegalArgumentException("Usuario o contrasena incorrectos.");
        }

        String stored = user.getString("password");
        if (!PasswordCipher.verify(password, stored)) {
            audit.log("LOGIN_FAILED", user.getString("username"), "Invalid password", false);
            throw new IllegalArgumentException("Usuario o contrasena incorrectos.");
        }

        String registeredUser = user.getString("username");
        if (!PasswordCipher.isHashed(stored)
                || !AppConstants.OWNER_ROLE.equals(user.getString("userRole"))) {
            collection().updateOne(
                    eq("_id", user.get("_id")),
                    combine(
                            set("password", PasswordCipher.encrypt(password)),
                            set("fullName", AppConstants.OWNER_FULL_NAME),
                            set("userRole", AppConstants.OWNER_ROLE),
                            set("updatedAt", new Date())
                    ));
        }

        audit.log("LOGIN_SUCCESS", registeredUser,
                "Owner authenticated: " + AppConstants.OWNER_FULL_NAME, true);
        return registeredUser;
    }

    public void changePassword(String username, String currentPassword, String newPassword) {
        if (currentPassword == null || currentPassword.isEmpty()) {
            throw new IllegalArgumentException("Ingrese su contrasena actual.");
        }
        validatePassword(newPassword);

        Document user = findUser(username);
        if (user == null || !PasswordCipher.verify(currentPassword, user.getString("password"))) {
            audit.log("PASSWORD_CHANGE_FAILED", username, "Current password mismatch", false);
            throw new IllegalArgumentException("La contrasena actual es incorrecta.");
        }

        collection().updateOne(
                eq("_id", user.get("_id")),
                combine(
                        set("password", PasswordCipher.encrypt(newPassword)),
                        set("updatedAt", new Date())
                ));
        audit.log("PASSWORD_CHANGED", user.getString("username"),
                "Owner changed password", true);
    }

    public void verifyRecovery(String username, String recoveryWord) {
        if (username == null || username.isBlank()
                || recoveryWord == null || recoveryWord.isBlank()) {
            throw new IllegalArgumentException(
                    "Ingrese el usuario y la palabra de recuperacion.");
        }

        Document user = findUser(username);
        String expected = user == null ? null : user.getString("recoveryKey");
        String received = RecoveryKey.hash(
                user == null ? username : user.getString("username"),
                recoveryWord);

        if (expected == null || !expected.equals(received)) {
            audit.log("RECOVERY_FAILED", username.trim(), "Invalid recovery key", false);
            throw new IllegalArgumentException(
                    "Usuario o palabra de recuperacion incorrectos.");
        }
    }

    public void resetPassword(String username, String recoveryWord, String newPassword) {
        verifyRecovery(username, recoveryWord);
        validatePassword(newPassword);

        collection().updateOne(
                eq("username", username.trim()),
                combine(
                        set("password", PasswordCipher.encrypt(newPassword)),
                        set("updatedAt", new Date())
                ),
                new UpdateOptions().collation(COLLATION));
        audit.log("PASSWORD_RESET", username.trim(),
                "Owner password reset via recovery key", true);
    }
}
