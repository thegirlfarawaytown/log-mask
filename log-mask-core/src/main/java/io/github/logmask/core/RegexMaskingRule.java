package io.github.logmask.core;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 基于正则的脱敏规则：命中后对指定捕获组（或整个匹配）应用脱敏算法。
 */
public class RegexMaskingRule implements MaskingRule {

    private final Pattern pattern;
    private final int maskGroup;
    private final MaskingStrategy strategy;

    /**
     * @param pattern   正则表达式
     * @param maskGroup 需要脱敏的捕获组下标（从 1 开始）；0 表示整个匹配
     * @param strategy  脱敏算法
     */
    public RegexMaskingRule(Pattern pattern, int maskGroup, MaskingStrategy strategy) {
        if (pattern == null || strategy == null) {
            throw new IllegalArgumentException("pattern and strategy must not be null");
        }
        this.pattern = pattern;
        this.maskGroup = maskGroup;
        this.strategy = strategy;
    }

    @Override
    public String mask(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        Matcher matcher = pattern.matcher(text);
        if (!matcher.find()) {
            return text;
        }
        StringBuffer sb = new StringBuffer();
        do {
            int target = (maskGroup >= 1 && maskGroup <= matcher.groupCount()) ? maskGroup : 0;
            String sensitive = matcher.group(target);
            if (sensitive == null || sensitive.isEmpty()) {
                continue;
            }
            String masked = strategy.apply(sensitive);
            // 仅替换目标捕获组，保留前后上下文
            String replacement = text.substring(matcher.start(), matcher.start(target))
                    + masked
                    + text.substring(matcher.end(target), matcher.end());
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        } while (matcher.find());
        matcher.appendTail(sb);
        return sb.toString();
    }
}