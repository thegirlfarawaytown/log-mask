package io.github.logmask.annotation;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import io.github.logmask.core.MaskStrategies;
import io.github.logmask.core.MaskingStrategy;

import java.io.IOException;

/**
 * 根据 {@link Mask} 注解把字段值序列化为脱敏字符串。
 */
public class MaskingJsonSerializer extends JsonSerializer<Object> {

    private final Mask mask;

    public MaskingJsonSerializer(Mask mask) {
        this.mask = mask;
    }

    @Override
    public void serialize(Object value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null) {
            serializers.defaultSerializeNull(gen);
            return;
        }
        MaskingStrategy strategy = MaskStrategies.of(mask.strategy(), mask.keepHead(), mask.keepTail());
        gen.writeString(strategy.apply(String.valueOf(value)));
    }
}