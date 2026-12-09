package io.github.logmask.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ServiceLoader;

/**
 * 规则引擎入口：串联多条 {@link MaskingRule}，对整行日志文本执行脱敏。
 */
public class MaskEngine {

    private final List<MaskingRule> rules = new ArrayList<>();

    public MaskEngine() {
    }

    public MaskEngine(List<MaskingRule> rules) {
        if (rules != null) {
            this.rules.addAll(rules);
        }
    }

    /** 注册一条规则，返回自身便于链式调用。 */
    public MaskEngine addRule(MaskingRule rule) {
        if (rule != null) {
            rules.add(rule);
        }
        return this;
    }

    /**
     * 通过 SPI（{@code META-INF/services/io.github.logmask.core.MaskingRule}）
     * 自动发现并注册自定义规则。
     */
    public MaskEngine addSpiRules() {
        for (MaskingRule rule : ServiceLoader.load(MaskingRule.class)) {
            addRule(rule);
        }
        return this;
    }

    /**
     * 对整行日志文本执行脱敏（对所有 logger 生效）。
     */
    public String mask(String rawMessage) {
        return mask(rawMessage, null);
    }

    /**
     * 对整行日志文本执行脱敏，并根据 logger 名过滤规则。
     *
     * @param loggerName 当前日志事件的 logger 名，可为 null
     */
    public String mask(String rawMessage, String loggerName) {
        if (rawMessage == null || rawMessage.isEmpty()) {
            return rawMessage;
        }
        String result = rawMessage;
        for (MaskingRule rule : rules) {
            if (!rule.matches(loggerName)) {
                continue;
            }
            result = rule.mask(result);
        }
        return result;
    }

    /** 返回所有规则的只读视图（便于测试与观测）。 */
    public List<MaskingRule> rules() {
        return Collections.unmodifiableList(rules);
    }

    /**
     * 内置规则 + SPI 自定义规则的引擎。
     * 默认算法：common(3,4)，关键词后的 value 使用 full。
     */
    public static MaskEngine defaults() {
        MaskingStrategy common = new CommonMaskingStrategy(3, 4);
        MaskingStrategy full = new FullMaskingStrategy();
        return new MaskEngine(BuiltinRules.defaults(common, full)).addSpiRules();
    }
}