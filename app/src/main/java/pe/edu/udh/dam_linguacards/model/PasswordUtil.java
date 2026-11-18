package pe.edu.udh.dam_linguacards.model;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utilidad criptografica para hashing seguro de contrasenas con PBKDF2 y sal.
 * Regla de negocio de seguridad: nunca guardar contrasenas en texto plano.
 */
public final class PasswordUtil {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 10000;
    private static final int LONGITUD_CLAVE = 256;
    private static final int LONGITUD_SAL_BYTES = 16;

    private PasswordUtil() {}

    public static String generarSal() {
        SecureRandom random = new SecureRandom();
        byte[] sal = new byte[LONGITUD_SAL_BYTES];
        random.nextBytes(sal);
        return bytesToHex(sal);
    }

    public static String hashear(String password, String salHex) {
        try {
            byte[] salBytes = hexToBytes(salHex);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salBytes, ITERACIONES, LONGITUD_CLAVE);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITMO);
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Error al hashear contrasena con " + ALGORITMO, e);
        }
    }

    public static boolean verificar(String password, String salHex, String hashEsperado) {
        if (password == null || salHex == null || hashEsperado == null) {
            return false;
        }
        String hashCalculado = hashear(password, salHex);
        return hashCalculado.equalsIgnoreCase(hashEsperado);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }
}
