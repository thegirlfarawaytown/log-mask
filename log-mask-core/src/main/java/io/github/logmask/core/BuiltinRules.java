package io.github.logmask.core;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 内置脱敏规则工厂。
 */
public final class BuiltinRules {

    private BuiltinRules() {
    }

    /**
     * 内置规则：
     * <ul>
     *   <li>字段名关键词：password/passwd/pwd/token/secret/authorization/cookie 后的值</li>
     *   <li>手机号：1[3-9] + 9 位数字</li>
     *   <li>身份证：15 位或 18 位（末位可为 X）</li>
     *   <li>银行卡：16~19 位数字</li>
     * </ul>
     */
    public static List<MaskingRule> defaults(MaskingStrategy commonStrategy, MaskingStrategy fullStrategy) {
        List<MaskingRule> rules = new ArrayList<>();

        // 关键词：password=xxx / token=xxx …
        rules.add(new RegexMaskingRule(
                Pattern.compile("(?i)(password|passwd|pwd|token|secret|authorization|cookie)\\s*=\\s*(\\S+)"),
                2, fullStrategy));

        // 手机号（前后不能是数字，避免截断更长数字串）
        rules.add(new RegexMaskingRule(
                Pattern.compile("(?<!\\d)(1[3-9]\\d{9})(?!\\d)"),
                1, commonStrategy));

        // 身份证（15 位 / 18 位）
        rules.add(new RegexMaskingRule(
                Pattern.compile("(?<!\\d)(\\d{15}|\\d{17}[0-9Xx])(?!\\d)"),
                1, commonStrategy));

        // 银行卡（16~19 位；18 位会先被身份证规则处理，此处兜底 16/19 位）
        rules.add(new RegexMaskingRule(
                Pattern.compile("(?<!\\d)(\\d{16,19})(?!\\d)"),
                1, commonStrategy));

        return rules;
    }
}