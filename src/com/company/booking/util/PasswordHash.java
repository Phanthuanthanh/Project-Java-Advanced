package com.company.booking.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswordHash {
    // Tiện ích hash mật khẩu bằng SHA-256 + salt ngẫu nhiên.
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHash() {
    }

    // Tạo chuỗi hash dạng salt:hash để lưu DB.
    public static String hashPassword(String plainPassword) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        String saltBase64 = Base64.getEncoder().encodeToString(salt);
        String hashBase64 = sha256(saltBase64 + plainPassword);
        return saltBase64 + ":" + hashBase64;
    }

    // Kiểm tra mật khẩu nhập vào có khớp hash đã lưu hay không.
    public static boolean verifyPassword(String plainPassword, String storedHash) {
        if (storedHash == null || !storedHash.contains(":")) {
            return false;
        }
        String[] parts = storedHash.split(":", 2);
        String saltBase64 = parts[0];
        String expectedHash = parts[1];
        String candidateHash = sha256(saltBase64 + plainPassword);
        return MessageDigest.isEqual(
                expectedHash.getBytes(StandardCharsets.UTF_8),
                candidateHash.getBytes(StandardCharsets.UTF_8)
        );
    }

    // Băm dữ liệu đầu vào bằng SHA-256.
    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm is not available", ex);
        }
    }
}
