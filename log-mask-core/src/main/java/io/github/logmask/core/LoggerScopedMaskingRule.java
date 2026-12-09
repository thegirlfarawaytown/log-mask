package io.github.logmask.core;

/**
 * 按 logger 名过滤的脱敏规则包装器：仅当 logger 名包含指定子串时才执行委托规则。
 */
public class LoggerScopedMaskingRule implements MaskingRule {

    private final MaskingRule delegate;
    private final String loggerSubstring;

    /**
     * @param delegate        被包装的规则
     * @param loggerSubstring logger 名需包含的子串（如 {@code com.example.order}）
     */
    public LoggerScopedMaskingRule(MaskingRule delegate, String loggerSubstring) {
        if (delegate == null) {
            throw new IllegalArgumentException("delegate must not be null");
        }
        this.delegate = delegate;
        this.loggerSubstring = loggerSubstring;
    }

    @Override
    public boolean matches(String loggerName) {
        if (loggerName == null || loggerSubstring == null || loggerSubstring.isEmpty()) {
            return false;
        }
        return loggerName.contains(loggerSubstring);
    }

    @Override
    public String mask(String text) {
        return delegate.mask(text);
    }
}