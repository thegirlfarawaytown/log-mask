package io.github.logmask.samples;

import io.github.logmask.core.FullMaskingStrategy;
import io.github.logmask.core.RegexMaskingRule;

import java.util.regex.Pattern;

/**
 * 自定义 SPI 规则示例：脱敏 {@code ssn=value} 形式的值。
 *
 * <p>通过 {@code META-INF/services/io.github.logmask.core.MaskingRule}
 * 被 {@link io.github.logmask.core.MaskEngine} 自动发现。</p>
 */
public class SsnMaskingRule extends RegexMaskingRule {

    public SsnMaskingRule() {
        super(Pattern.compile("(?i)ssn\\s*=\\s*(\\S+)"), 1, new FullMaskingStrategy());
    }
}