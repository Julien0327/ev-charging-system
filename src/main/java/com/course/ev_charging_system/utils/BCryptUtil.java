package com.course.ev_charging_system.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 密码工具类
 *
 * <p>使用 SHA-256 + 随机盐进行密码哈希，避免引入 BCrypt 依赖。
 * 生产环境建议使用 Spring Security 的 BCryptPasswordEncoder。
 */
public class BCryptUtil {

    private static final int SALT_LENGTH = 16;

    /**
     * 加密密码
     *
     * @param plainPassword 明文密码
     * @return 盐 + 哈希值（Base64 编码，格式: salt:hash）
     */
    public static String encode(String plainPassword) {
        byte[] salt = generateSalt();
        byte[] hash = sha256(plainPassword, salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * 验证密码
     *
     * @param plainPassword 明文密码
     * @param storedHash    数据库中存储的哈希值
     * @return 是否匹配
     */
    public static boolean matches(String plainPassword, String storedHash) {
        if (storedHash == null || !storedHash.contains(":")) {
            return false;
        }
        String[] parts = storedHash.split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[1]);
        byte[] actualHash = sha256(plainPassword, salt);
        return MessageDigest.isEqual(expectedHash, actualHash);
    }

    private static byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return salt;
    }

    private static byte[] sha256(String password, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return md.digest(password.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 加密失败", e);
        }
    }
}
