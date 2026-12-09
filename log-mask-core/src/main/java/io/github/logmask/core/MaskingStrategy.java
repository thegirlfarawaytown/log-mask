package io.github.logmask.core;

/**
 * 脱敏算法：对已确认需要脱敏的值执行掩码。
 *
 * <p>内置算法（M1 起逐步落地）：</p>
 * <ul>
 *   <li>common     —— 保留头尾，中间用 * 替换：138****5678</li>
 *   <li>full       —— 全替换：******</li>
 *   <li>keep-length —— 等长掩码，保持长度不变</li>
 *   <li>hash       —— 稳定哈希（M3），可做日志关联、不可逆</li>
 * </ul>
 */
public interface MaskingStrategy {

    /**
     * @param value 原始值，非 null
     * @return 脱敏后的字符串
     */
    String apply(String value);
}