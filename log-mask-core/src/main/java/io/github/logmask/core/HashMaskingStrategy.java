package io.github.logmask.core;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 稳定哈希脱敏：对敏感值求带盐哈希并截断为固定长度十六进制。
 *
 * <p>同一原文永远得到同一结果（可做日志关联），但过程不可逆；
 * 加盐可抵御彩虹表/穷举（除非攻击者同时窃取到盐）。</p>
 */
public class HashMaskingStrategy implements MaskingStrategy {

    private static final String ALGORITHM = "SHA-256";
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private final byte[] salt;
    private final int prefixLength;

    public HashMaskingStrategy() {
        this("log-mask", 8);
    }

    /**
     * @param salt         自定义盐（生产环境建议替换默认盐）
     * @param prefixLength 保留的哈希字节数（1~32），输出为 block 长度的两倍十六进制字符
     */
    public HashMaskingStrategy(String salt, int prefixLength) {
        if (salt == null) {
            throw new IllegalArgumentException("salt must not be null");
        }
        if (prefixLength <= 0 || prefixLength > 32) {
            throw new IllegalArgumentException("prefixLength must be in (0, 32]");
        }
        this.salt = salt.getBytes(StandardCharsets.UTF_8);
        this.prefixLength = prefixLength;
    }

    @Override
    public String apply(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            digest.update(salt);
            digest.update(value.getBytes(StandardCharsets.UTF_8));
            return toHex(digest.digest(), prefixLength);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 为 JDK 必备算法，正常不会发生
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private static String toHex(byte[] bytes, int length) {
        int n = Math.min(length, bytes.length);
        char[] out = new char[n * 2];
        for (int i = 0; i < n; i++) {
            int b = bytes[i] & 0xFF;
            out[i * 2] = HEX[b >>> 4];
            out[i * 2 + 1] = HEX[b & 0x0F];
        }
        return new String(out);
    }
}