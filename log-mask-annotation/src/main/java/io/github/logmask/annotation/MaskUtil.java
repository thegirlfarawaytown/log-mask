package io.github.logmask.annotation;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 对象安全打印工具：对 {@link Mask} 字段脱敏后输出 JSON 字符串。
 *
 * <p>用于替代 {@code log.info("user={}", user)}（后者走 toString，注解不生效）：</p>
 * <pre>log.info("user={}", MaskUtil.toMaskedString(user));</pre>
 *
 * <p>受 Field 可见性配置影响，通常只需保证 {@code @Mask} 标注在字段上即可。</p>
 */
public final class MaskUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY)
            .registerModule(new MaskModule());

    private MaskUtil() {
    }

    public static String toMaskedString(Object obj) {
        if (obj == null) {
            return "null";
        }
        try {
            return MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return String.valueOf(obj);
        }
    }
}