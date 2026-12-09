package io.github.logmask.core;

import java.util.Arrays;

/**
 * 保留头尾、中间掩码：138****5678。
 */
public class CommonMaskingStrategy implements MaskingStrategy {

    private final int keepHead;
    private final int keepTail;
    private final char maskChar;

    public CommonMaskingStrategy(int keepHead, int keepTail) {
        this(keepHead, keepTail, '*');
    }

    public CommonMaskingStrategy(int keepHead, int keepTail, char maskChar) {
        if (keepHead < 0 || keepTail < 0) {
            throw new IllegalArgumentException("keepHead/keepTail must be >= 0");
        }
        this.keepHead = keepHead;
        this.keepTail = keepTail;
        this.maskChar = maskChar;
    }

    @Override
    public String apply(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        int len = value.length();
        // 长度不足以同时保留头尾时，整体掩码，避免泄露
        if (len <= keepHead + keepTail) {
            return repeat(maskChar, len);
        }
        return value.substring(0, keepHead)
                + repeat(maskChar, len - keepHead - keepTail)
                + value.substring(len - keepTail);
    }

    private static String repeat(char c, int n) {
        char[] chars = new char[n];
        Arrays.fill(chars, c);
        return new String(chars);
    }
}