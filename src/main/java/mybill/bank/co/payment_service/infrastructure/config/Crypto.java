package mybill.bank.co.payment_service.infrastructure.config;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class Crypto {
    public static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error generando sha256", e);
        }
    }
}
