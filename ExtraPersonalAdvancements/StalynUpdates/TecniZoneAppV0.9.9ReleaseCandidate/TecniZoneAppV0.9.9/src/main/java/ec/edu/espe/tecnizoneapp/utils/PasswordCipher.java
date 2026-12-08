package ec.edu.espe.tecnizoneapp.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Secure password hashing using PBKDF2WithHmacSHA256 with random 16-byte salt.
 * Maintains backward verification for legacy shifted passwords so existing
 * accounts can log in and migrate seamlessly.
 *
 * @author CodeX3Team, @ESPE
 */
public final class PasswordCipher {

    private static final String PREFIX = "PBKDF2$";
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_BYTES = 16;
    private static final int LEGACY_SHIFT = 2;

    private PasswordCipher() {
    }

    public static boolean isValidPassword(String password) {
        return password != null
                && password.length() >= 4
                && password.length() <= 32
                && !password.contains(" ");
    }

    public static String encrypt(String plain) {
        if (!isValidPassword(plain)) {
            throw new IllegalArgumentException(
                    "Password must be 4 to 32 characters without spaces."
            );
        }
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        byte[] hash = pbkdf2(plain.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        return PREFIX + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean isHashed(String stored) {
        return stored != null && stored.startsWith(PREFIX);
    }

    public static boolean verify(String plain, String stored) {
        if (plain == null || stored == null || stored.isEmpty()) {
            return false;
        }
        if (isHashed(stored)) {
            String[] parts = stored.split("\\$");
            if (parts.length != 4) {
                return false;
            }
            try {
                int iterations = Integer.parseInt(parts[1]);
                byte[] salt = Base64.getDecoder().decode(parts[2]);
                byte[] expected = Base64.getDecoder().decode(parts[3]);
                byte[] actual = pbkdf2(
                        plain.toCharArray(), salt, iterations, expected.length * 8);
                return MessageDigest.isEqual(expected, actual);
            } catch (IllegalArgumentException ex) {
                return false;
            }
        }
        return decrypt(stored).equals(plain);
    }

    public static String decrypt(String encrypted) {
        if (encrypted == null) {
            return "";
        }
        StringBuilder result = new StringBuilder(encrypted.length());
        for (char c : encrypted.toCharArray()) {
            if (c >= '0' && c <= '9') {
                result.append((char) ('0' + Math.floorMod(c - '0' - LEGACY_SHIFT, 10)));
            } else if (c >= 'a' && c <= 'z') {
                result.append((char) ('a' + Math.floorMod(c - 'a' - LEGACY_SHIFT, 26)));
            } else if (c >= 'A' && c <= 'Z') {
                result.append((char) ('A' + Math.floorMod(c - 'A' - LEGACY_SHIFT, 26)));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyLength) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyLength);
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITHM);
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException ex) {
            throw new IllegalStateException("PBKDF2 algorithm unavailable", ex);
        }
    }
}
