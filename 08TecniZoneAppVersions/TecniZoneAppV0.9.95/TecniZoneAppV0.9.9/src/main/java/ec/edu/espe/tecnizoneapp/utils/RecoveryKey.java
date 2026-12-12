package ec.edu.espe.tecnizoneapp.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/**
 * Convierte la "palabra de recuperacion" en un hash SHA-256, de modo que
 * no quede guardada en texto legible en MongoDB.
 *
 * @author CodeX3Team, @ESPE
 */
public final class RecoveryKey {

    private RecoveryKey() {
    }

    public static boolean isValid(String word) {

        return word != null && normalize(word).length() >= 3;
    }

    public static String hash(String username, String word) {

        String text = username.trim().toLowerCase(Locale.ROOT)
                + ":" + normalize(word);

        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] bytes = digest.digest(
                    text.getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder();

            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }

            return hex.toString();

        } catch (NoSuchAlgorithmException ex) {

            throw new IllegalStateException(
                    "SHA-256 no disponible", ex);
        }
    }

    private static String normalize(String word) {

        return word.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
