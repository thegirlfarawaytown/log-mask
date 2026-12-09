package io.github.logmask.core;

/**
 * 脱敏规则：对一段文本执行检测与脱敏，返回处理后的文本。
 *
 * <p>实现此接口即可扩展自定义规则（后续可通过 SPI 自动发现）。
 * 内置实现见 {@link RegexMaskingRule}。</p>
 */
public interface MaskingRule {

    /**
     * @param text 待处理的文本（可为一整行日志，也可能为 null）
     * @return 脱敏后的文本；未命中任何敏感内容时原样返回
     */
    String mask(String text);

    /**
     * 是否对指定 logger 生效。默认对所有 logger 生效。
     *
     * @param loggerName 当前日志事件的 logger 名，可能为 null
     * @return true 表示需要对该 logger 执行脱敏
     */
    default boolean matches(String loggerName) {
        return true;
    }
}