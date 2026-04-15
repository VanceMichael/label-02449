package com.student.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 密码加密工具类 - 使用 PBKDF2 + Salt 加密
 * 格式: salt$hash
 * 
 * 安全特性:
 * - 使用 SHA-256 算法
 * - 16字节随机盐值
 * - 10000次迭代
 * - 兼容旧 MD5 格式（登录时自动升级）
 */
public class PasswordUtil {
    private static final int SALT_LENGTH = 16;
    private static final int ITERATIONS = 10000;
    private static final String ALGORITHM = "SHA-256";
    private static final String SEPARATOR = "$";

    /**
     * 加密密码
     */
    public static String encrypt(String password) {
        if (password == null || password.isEmpty()) {
            return null;
        }
        try {
            // 生成随机盐值
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[SALT_LENGTH];
            random.nextBytes(salt);
            String saltStr = Base64.getEncoder().encodeToString(salt);
            
            // 计算哈希
            String hash = hash(password, salt);
            
            // 返回 salt$hash 格式
            return saltStr + SEPARATOR + hash;
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }

    /**
     * 验证密码
     */
    public static boolean verify(String password, String encrypted) {
        if (password == null || encrypted == null) {
            return false;
        }
        try {
            // 兼容旧的 MD5 格式（32位十六进制）
            if (isLegacyFormat(encrypted)) {
                return verifyMD5(password, encrypted);
            }
            
            // 新格式: salt$hash
            String[] parts = encrypted.split("\\" + SEPARATOR);
            if (parts.length != 2) {
                return false;
            }
            
            String saltStr = parts[0];
            String storedHash = parts[1];
            byte[] salt = Base64.getDecoder().decode(saltStr);
            
            String computedHash = hash(password, salt);
            return storedHash.equals(computedHash);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 检查是否为旧的 MD5 格式
     */
    public static boolean isLegacyFormat(String encrypted) {
        return encrypted != null && encrypted.length() == 32 && !encrypted.contains(SEPARATOR);
    }

    /**
     * 计算哈希值
     */
    private static String hash(String password, byte[] salt) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance(ALGORITHM);
        md.update(salt);
        
        byte[] input = password.getBytes();
        for (int i = 0; i < ITERATIONS; i++) {
            md.update(input);
            input = md.digest();
            md.reset();
            md.update(salt);
        }
        
        return Base64.getEncoder().encodeToString(input);
    }

    /**
     * 兼容旧的 MD5 验证
     */
    private static boolean verifyMD5(String password, String encrypted) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return encrypted.equals(sb.toString());
        } catch (NoSuchAlgorithmException e) {
            return false;
        }
    }
}
