package com.qingfan.ticketingservice.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

public class TicketHashGenerator {

    private static final String SECRET_SALT = "replace-with-env-secret";

    public static String generate(String orderId, String ticketId) {
        try {
            String base = orderId + "|" + ticketId + "|" + UUID.randomUUID() + "|" + SECRET_SALT;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(base.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hashing failure", e);
        }
    }
}
