package com.hospital.backend.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class PasswordUtil {
    private static final String PREFIX = "sha256$";

    private PasswordUtil() {
    }

    public static String hash(String username, String rawPassword) {
        if (rawPassword == null) {
            return "";
        }
        String salt = username == null ? "" : username;
        String input = salt + ":" + rawPassword;
        return PREFIX + sha256Hex(input);
    }

    public static boolean matches(String username, String rawPassword, String stored) {
        if (stored == null) {
            return false;
        }
        if (stored.startsWith(PREFIX)) {
            return stored.equals(hash(username, rawPassword));
        }
        return stored.equals(rawPassword);
    }

    public static boolean isHashed(String stored) {
        return stored != null && stored.startsWith(PREFIX);
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(bytes.length * 2);
            for (byte value : bytes) {
                builder.append(String.format("%02x", value));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
