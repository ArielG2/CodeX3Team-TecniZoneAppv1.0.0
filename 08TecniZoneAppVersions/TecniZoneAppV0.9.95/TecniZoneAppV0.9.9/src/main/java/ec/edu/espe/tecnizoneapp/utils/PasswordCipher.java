package ec.edu.espe.tecnizoneapp.utils;

/**
 * Cifrado de contrasenas por desplazamiento: cada letra o numero se
 * reemplaza por el que esta 2 posiciones adelante.
 *
 * Ejemplos: a -> c, y -> a, Z -> B, 0 -> 2, 8 -> 0, 9 -> 1.
 * Las letras dan la vuelta dentro de su mismo grupo (a-z, A-Z, 0-9).
 *
 * @author CodeX3Team, @ESPE
 */
public final class PasswordCipher {

    private static final int SHIFT = 2;

    private PasswordCipher() {
    }

    /** Solo se permiten letras (sin tildes ni ñ) y numeros. */
    public static boolean isValidPassword(String password) {

        return password != null
                && !password.isEmpty()
                && password.matches("[A-Za-z0-9]+");
    }

    public static String encrypt(String plain) {

        if (!isValidPassword(plain)) {

            throw new IllegalArgumentException(
                    "La contrasena solo puede tener letras y numeros."
            );
        }

        return shift(plain, SHIFT);
    }

    public static String decrypt(String encrypted) {

        if (encrypted == null) {
            return "";
        }

        return shift(encrypted, -SHIFT);
    }

    private static String shift(String text, int amount) {

        StringBuilder result = new StringBuilder(text.length());

        for (char c : text.toCharArray()) {

            if (c >= '0' && c <= '9') {
                result.append(rotate(c, '0', 10, amount));

            } else if (c >= 'a' && c <= 'z') {
                result.append(rotate(c, 'a', 26, amount));

            } else if (c >= 'A' && c <= 'Z') {
                result.append(rotate(c, 'A', 26, amount));

            } else {
                result.append(c);
            }
        }

        return result.toString();
    }

    private static char rotate(char c, char base, int size, int amount) {

        return (char) (base + Math.floorMod(c - base + amount, size));
    }
}
