package com.hospital.registration.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 密码哈希工具类。
 * 使用 SHA-256 保存密码摘要，避免数据库直接保存明文密码。
 */
public final class PasswordHasher {

    public static final String PREFIX = "SHA256$";

    private PasswordHasher() {
    }

    public static String hash(String rawPassword) {
        return PREFIX + sha256(rawPassword);
    }

    public static boolean matches(String rawPassword, String storedHash) {
        // 使用 MessageDigest.isEqual 做恒定时间比较，减少简单时序攻击风险。
        if (storedHash == null || !storedHash.startsWith(PREFIX)) {
            return false;
        }
        String expected = hash(rawPassword);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                storedHash.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }
}
