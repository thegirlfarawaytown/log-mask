package io.github.logmask.spring.boot.autoconfigure;

import ch.qos.logback.classic.PatternLayout;
import io.github.logmask.core.BuiltinRules;
import io.github.logmask.core.FullMaskingStrategy;
import io.github.logmask.core.LoggerScopedMaskingRule;
import io.github.logmask.core.MaskEngine;
import io.github.logmask.core.MaskEngineHolder;
import io.github.logmask.core.MaskStrategies;
import io.github.logmask.core.MaskingRule;
import io.github.logmask.core.MaskingStrategy;
import io.github.logmask.core.RegexMaskingRule;
import io.github.logmask.logback.MaskingMessageConverter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.util.ClassUtils;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 零配置接入的核心：在 Spring Boot 日志系统初始化前，
 * 把 Logback 的 {@code %msg}（及 {@code %m}/{@code %message} 别名）
 * 替换为脱敏实现，并写入配置好的引擎。
 */
public class LogMaskEnvironmentPostProcessor implements EnvironmentPostProcessor {

    private static final String MASK_CONVERTER = MaskingMessageConverter.class.getName();

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        LogMaskProperties properties = Binder.get(environment)
                .bind("log-mask", LogMaskProperties.class)
                .orElseGet(LogMaskProperties::new);

        if (!properties.isEnabled()) {
            return;
        }

        MaskEngineHolder.set(buildEngine(properties));

        // 编程式注册 %msg 转换器，用户无需修改 logback.xml
        if (ClassUtils.isPresent("ch.qos.logback.classic.PatternLayout", null)) {
            PatternLayout.defaultConverterMap.put("msg", MASK_CONVERTER);
            PatternLayout.defaultConverterMap.put("m", MASK_CONVERTER);
            PatternLayout.defaultConverterMap.put("message", MASK_CONVERTER);
        }
    }

    private MaskEngine buildEngine(LogMaskProperties properties) {
        int keepHead = properties.getKeepHead();
        int keepTail = properties.getKeepTail();
        MaskingStrategy defaultStrategy = MaskStrategies.of(
                properties.getDefaultStrategy(), keepHead, keepTail);
        MaskingStrategy fullStrategy = new FullMaskingStrategy();

        MaskEngine engine = new MaskEngine(BuiltinRules.defaults(defaultStrategy, fullStrategy));

        List<LogMaskProperties.Rule> rules = properties.getRules();
        if (rules == null || rules.isEmpty()) {
            return engine.addSpiRules();
        }

        for (LogMaskProperties.Rule rule : rules) {
            MaskingStrategy strategy = (rule.getStrategy() == null || rule.getStrategy().isEmpty())
                    ? defaultStrategy
                    : MaskStrategies.of(rule.getStrategy(), keepHead, keepTail);

            MaskingRule maskingRule = null;
            if (rule.getRegex() != null && !rule.getRegex().isEmpty()) {
                maskingRule = new RegexMaskingRule(Pattern.compile(rule.getRegex()), 1, strategy);
            } else if (rule.getKeyword() != null && !rule.getKeyword().isEmpty()) {
                String keyword = Pattern.quote(rule.getKeyword());
                // 仅匹配 keyword=value 形式
                maskingRule = new RegexMaskingRule(
                        Pattern.compile("(?i)(" + keyword + ")\\s*=\\s*(\\S+)"), 2, strategy);
            }

            if (maskingRule == null) {
                continue;
            }
            if (rule.getLogger() != null && !rule.getLogger().isEmpty()) {
                maskingRule = new LoggerScopedMaskingRule(maskingRule, rule.getLogger());
            }
            engine.addRule(maskingRule);
        }
        return engine.addSpiRules();
    }
}