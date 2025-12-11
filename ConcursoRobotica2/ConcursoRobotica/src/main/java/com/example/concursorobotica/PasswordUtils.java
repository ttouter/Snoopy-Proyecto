package com.example.concursorobotica;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtils {

    public static String hashPassword(String password) {
        try {
            return BCrypt.hashpw(password, BCrypt.gensalt(12));
        } catch (Exception e) {
            return BCrypt.hashpw(password, BCrypt.gensalt());
        }
    }

    // Este es el MÉTODO que valida tus credenciales
    public static boolean verifyPassword(String password, String storedHash) {
        if (password == null || storedHash == null) {
            return false;
        }

        storedHash = storedHash.trim();
        password = password.trim();

        try {
            // 1. Método: Verificar hash BCrypt (Seguridad alta)
            if (isBCryptHash(storedHash)) {
                return BCrypt.checkpw(password, storedHash);
            }

            // 2. Método: Verificar hash numérico (Legacy)
            if (esNumeroValido(storedHash)) {
                try {
                    long numericHash = Long.parseLong(storedHash);
                    long passwordHash = (long) password.hashCode();
                    return numericHash == passwordHash;
                } catch (NumberFormatException ignored) {}
            }

            // 3. Método: Comparación directa (ESTO ES LO QUE PERMITE TU ACCESO ACTUAL)
            return password.equals(storedHash);

        } catch (Exception e) {
            return false;
        }
    }

    private static boolean esNumeroValido(String str) {
        if (str == null || str.isEmpty()) return false;
        for (char c : str.toCharArray()) {
            if (!Character.isDigit(c) && c != '-') return false;
        }
        return true;
    }

    public static boolean isBCryptHash(String hash) {
        if (hash == null || hash.length() < 10) return false;
        return hash.startsWith("$2a$") || hash.startsWith("$2b$") ||
                hash.startsWith("$2y$") || hash.startsWith("$2x$");
    }
}