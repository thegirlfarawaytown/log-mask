package io.github.logmask.annotation;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.ser.BeanPropertyWriter;
import com.fasterxml.jackson.databind.ser.BeanSerializerModifier;

import java.util.List;

/**
 * 为标有 {@link Mask} 的属性替换为脱敏序列化器。
 */
public class MaskingBeanSerializerModifier extends BeanSerializerModifier {

    @Override
    public List<BeanPropertyWriter> changeProperties(SerializationConfig config, BeanDescription beanDesc,
                                                     List<BeanPropertyWriter> beanProperties) {
        for (BeanPropertyWriter writer : beanProperties) {
            Mask mask = writer.getAnnotation(Mask.class);
            if (mask != null) {
                writer.assignSerializer(new MaskingJsonSerializer(mask));
            }
        }
        return beanProperties;
    }
}