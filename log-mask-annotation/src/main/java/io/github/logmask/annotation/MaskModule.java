package io.github.logmask.annotation;

import com.fasterxml.jackson.databind.module.SimpleModule;

/**
 * 注册脱敏序列化器的 Jackson Module。
 *
 * <p>Spring Boot 场景下由 log-mask-spring-boot-starter 自动注册；
 * 手动使用时：{@code new ObjectMapper().registerModule(new MaskModule());}</p>
 *
 * <pre>
 * public class User {
 *     {@literal @}Mask(strategy = "common", keepHead = 3, keepTail = 4)
 *     private String phone; // 序列化为 138****5678
 * }
 * </pre>
 */
public class MaskModule extends SimpleModule {

    @Override
    public void setupModule(SetupContext context) {
        context.addBeanSerializerModifier(new MaskingBeanSerializerModifier());
        super.setupModule(context);
    }
}