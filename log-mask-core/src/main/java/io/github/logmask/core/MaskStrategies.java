package io.github.logmask.core;

/**
 * 脱敏算法工厂：按名称解析，便于配置项映射。
 */
public final class MaskStrategies {

    public static final String COMMON = "common";
    public static final String FULL = "full";
    public static final String HASH = "hash";
    public static final String KEEP_LENGTH = "keep-length";

    private MaskStrategies() {
    }

    /**
     * @param name     算法名：common / full / keep-length / hash（未知名称回退为 common）
     * @param keepHead common 保留头部字符数
     * @param keepTail common 保留尾部字符数
     */
    public static MaskingStrategy of(String name, int keepHead, int keepTail) {
        if (name == null || name.isEmpty()) {
            return new CommonMaskingStrategy(keepHead, keepTail);
        }
        if (FULL.equalsIgnoreCase(name) || KEEP_LENGTH.equalsIgnoreCase(name)) {
            return new FullMaskingStrategy();
        }
        if (HASH.equalsIgnoreCase(name)) {
            return new HashMaskingStrategy();
        }
        return new CommonMaskingStrategy(keepHead, keepTail);
    }
}