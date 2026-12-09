package io.github.logmask.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记需要脱敏的字段或参数。
 *
 * <p>配合 Jackson 序列化器 / AOP 使用，可覆盖「对象被整体打印（toString）时
 * 字段名规则失效」的场景。M2 里程碑落地。</p>
 *
 * <pre>
 * public class User {
 *     {@literal @Mask(strategy = "common", keepHead = 3, keepTail = 4)}
 *     private String phone;   // 138****5678
 * }
 * </pre>
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Mask {

    /** 脱敏策略名：common / full / hash / keep-length */
    String strategy() default "common";

    /** 保留头部的字符数（对 common 有效） */
    int keepHead() default 3;

    /** 保留尾部的字符数（对 common 有效） */
    int keepTail() default 4;
}