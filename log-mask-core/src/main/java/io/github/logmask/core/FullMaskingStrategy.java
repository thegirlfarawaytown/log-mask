package io.github.logmask.core;

import java.util.Arrays;

/**
 * 全掩码（保持原长度）：******。
 */
public class FullMaskingStrategy implements MaskingStrategy {

    private final char maskChar;

    public FullMaskingStrategy() {
        this('*');
    }

    public FullMaskingStrategy(char maskChar) {
        this.maskChar = maskChar;
    }

    @Override
    public String apply(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        char[] chars = new char[value.length()];
        Arrays.fill(chars, maskChar);
        return new String(chars);
    }
}