package io.github.logmask.json;

import com.fasterxml.jackson.core.JsonStreamContext;
import io.github.logmask.core.MaskEngine;
import io.github.logmask.core.MaskEngineHolder;
import net.logstash.logback.mask.ValueMasker;

/**
 * 结构化日志（logstash-logback-encoder）的字段值脱敏器。
 *
 * <p>通过 {@code MaskingJsonGeneratorDecorator} 挂载，对 JSON 输出的每个字符串值生效，
 * 补齐「纯文本转换器不作用于 JSON 字段」的盲区。</p>
 *
 * <pre>
 * &lt;jsonGeneratorDecorator class="net.logstash.logback.mask.MaskingJsonGeneratorDecorator"&gt;
 *     &lt;valueMasker class="io.github.logmask.json.SensitiveValueMasker"/&gt;
 * &lt;/jsonGeneratorDecorator&gt;
 * </pre>
 */
public class SensitiveValueMasker implements ValueMasker {

    private final MaskEngine engine;

    public SensitiveValueMasker() {
        this(MaskEngineHolder.get());
    }

    public SensitiveValueMasker(MaskEngine engine) {
        this.engine = engine;
    }

    @Override
    public Object mask(JsonStreamContext context, Object value) {
        if (value instanceof String) {
            // context.getCurrentName() 可获取字段名，供后续做「字段名敏感」的规则
            return engine.mask((String) value);
        }
        return value;
    }
}