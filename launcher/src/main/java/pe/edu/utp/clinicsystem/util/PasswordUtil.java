package pe.edu.utp.clinicsystem.util;

import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    private static final int ITERACIONES = 210000;
    private static final int LONGITUD = 256;

    public static String generarHash(String password) {
        try {
            byte[] salt = new byte[16];
            SecureRandom random = new SecureRandom();
            random.nextBytes(salt);

            KeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                ITERACIONES,
                LONGITUD
            );

            SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return ITERACIONES + ":"
                + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new RuntimeException("Error al proteger contraseña", e);
        }
    }

    public static boolean verificarPassword(
            String password, String almacenado) {

        try {
            String[] partes = almacenado.split(":");

            int iteraciones = Integer.parseInt(partes[0]);
            byte[] salt = Base64.getDecoder().decode(partes[1]);
            byte[] hashOriginal = Base64.getDecoder().decode(partes[2]);

            KeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iteraciones,
                hashOriginal.length * 8
            );

            SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hashNuevo = factory.generateSecret(spec).getEncoded();

            return java.security.MessageDigest.isEqual(
                hashOriginal, hashNuevo
            );

        } catch (Exception e) {
            return false;
        }
    }
}
