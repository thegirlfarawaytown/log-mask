package io.github.logmask.spring.boot.autoconfigure;

import io.github.logmask.annotation.MaskModule;
import io.github.logmask.core.MaskEngine;
import io.github.logmask.core.MaskEngineHolder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * log-mask 自动装配。
 *
 * <p>真正的零配置注册（替换 %msg 转换器）由 {@link LogMaskEnvironmentPostProcessor}
 * 在日志系统初始化前完成；此处暴露 {@link MaskEngine} bean 供编程式使用，
 * 并在 Jackson 可用时自动注册 {@link MaskModule}。</p>
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(name = "ch.qos.logback.classic.spi.ILoggingEvent")
@EnableConfigurationProperties(LogMaskProperties.class)
@ConditionalOnProperty(prefix = "log-mask", name = "enabled", havingValue = "true", matchIfMissing = true)
public class LogMaskAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MaskEngine logMaskEngine() {
        return MaskEngineHolder.get();
    }

    /**
     * 自动注册 @Mask 注解的 Jackson 脱敏序列化模块。
     * Spring Boot 会自动发现并注册所有 {@link com.fasterxml.jackson.databind.Module} bean。
     */
    @Bean
    @ConditionalOnClass(name = "com.fasterxml.jackson.databind.ObjectMapper")
    public MaskModule logMaskJacksonModule() {
        return new MaskModule();
    }
}