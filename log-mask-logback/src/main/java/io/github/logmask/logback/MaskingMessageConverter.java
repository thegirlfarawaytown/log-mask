package io.github.logmask.logback;

import ch.qos.logback.classic.pattern.MessageConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;
import io.github.logmask.core.MaskEngine;
import io.github.logmask.core.MaskEngineHolder;

/**
 * 替换 Logback 的 {@code %msg} 转换器：在消息真正输出前执行脱敏。
 *
 * <p>接入方式：</p>
 * <ul>
 *   <li>零配置：引入 log-mask-spring-boot-starter（自动注册本转换器）；</li>
 *   <li>手动：在 {@code logback.xml} 里声明
 *       {@code <conversionRule conversionWord="msg"
 *       converterClass="io.github.logmask.logback.MaskingMessageConverter"/>}，
 *       同时覆盖 {@code m} 与 {@code message} 两个别名。</li>
 * </ul>
 */
public class MaskingMessageConverter extends MessageConverter {

    @Override
    public String convert(ILoggingEvent event) {
        String formatted = event.getFormattedMessage();
        if (formatted == null) {
            return null;
        }
        MaskEngine engine = MaskEngineHolder.get();
        return engine.mask(formatted, event.getLoggerName());
    }
}