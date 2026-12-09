package io.github.logmask.core;

/**
 * 共享 {@link MaskEngine} 实例的持有者。
 *
 * <p>Logback 转换器 / Log4j2 策略均由日志框架通过反射以无参构造创建，
 * 无法直接注入引擎，故通过此静态持有者桥接：Starter 在启动早期写入配置好的引擎；
 * 未配置时回退到内置默认引擎。</p>
 */
public final class MaskEngineHolder {

    private static volatile MaskEngine engine;

    private MaskEngineHolder() {
    }

    public static MaskEngine get() {
        MaskEngine current = engine;
        if (current == null) {
            synchronized (MaskEngineHolder.class) {
                current = engine;
                if (current == null) {
                    current = MaskEngine.defaults();
                    engine = current;
                }
            }
        }
        return current;
    }

    public static void set(MaskEngine maskEngine) {
        engine = maskEngine;
    }

    /** 重置为默认（主要用于测试）。 */
    public static void reset() {
        engine = null;
    }
}