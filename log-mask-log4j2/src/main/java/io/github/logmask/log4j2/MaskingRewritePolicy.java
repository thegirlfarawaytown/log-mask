package io.github.logmask.log4j2;

import io.github.logmask.core.MaskEngine;
import io.github.logmask.core.MaskEngineHolder;
import org.apache.logging.log4j.core.Core;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.rewrite.RewritePolicy;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.apache.logging.log4j.core.impl.Log4jLogEvent;
import org.apache.logging.log4j.message.Message;
import org.apache.logging.log4j.message.SimpleMessage;

/**
 * Log4j2 脱敏重写策略：在日志被 Appender 消费前对消息执行脱敏。
 *
 * <p>配置示例：</p>
 * <pre>
 * &lt;Rewrite name="mask" ignoreExceptions="true"&gt;
 *     &lt;MaskingRewritePolicy/&gt;
 *     &lt;AppenderRef ref="console"/&gt;
 * &lt;/Rewrite&gt;
 * </pre>
 */
@Plugin(name = "MaskingRewritePolicy", category = Core.CATEGORY_NAME, elementType = "rewritePolicy", printObject = true)
public final class MaskingRewritePolicy implements RewritePolicy {

    private final MaskEngine engine;

    private MaskingRewritePolicy(MaskEngine engine) {
        this.engine = engine;
    }

    @PluginFactory
    public static MaskingRewritePolicy createPolicy() {
        return new MaskingRewritePolicy(MaskEngineHolder.get());
    }

    @Override
    public LogEvent rewrite(LogEvent source) {
        Message original = source.getMessage();
        String formatted = original == null ? null : original.getFormattedMessage();
        if (formatted == null) {
            return source;
        }
        String masked = engine.mask(formatted, source.getLoggerName());
        if (masked.equals(formatted)) {
            return source;
        }
        return new Log4jLogEvent.Builder(source)
                .setMessage(new SimpleMessage(masked))
                .build();
    }
}