package io.github.logmask.core;

import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MaskEngineTest {

    private final MaskEngine engine = MaskEngine.defaults();

    @Test
    void masksPhoneNumber() {
        String out = engine.mask("用户登录 phone=13812345678");
        assertTrue(out.contains("138****5678"), out);
        assertFalse(out.contains("13812345678"), out);
    }

    @Test
    void masksPasswordAndToken() {
        String out = engine.mask("password=123456 token=abcdef");
        assertEquals("password=****** token=******", out);
    }

    @Test
    void masksIdCardAndBankCard() {
        assertFalse(engine.mask("idCard=110101199001011234").contains("110101199001011234"));
        assertFalse(engine.mask("bankCard=6222020200112233445").contains("6222020200112233445"));
    }

    @Test
    void keepsUnrelatedText() {
        assertEquals("普通日志 user=zhangsan amount=100",
                engine.mask("普通日志 user=zhangsan amount=100"));
    }

    @Test
    void handlesNullOrEmpty() {
        assertEquals(null, engine.mask(null));
        assertEquals("", engine.mask(""));
    }

    @Test
    void filtersByLogger() {
        RegexMaskingRule phoneRule = new RegexMaskingRule(
                Pattern.compile("(?<!\\d)(1[3-9]\\d{9})(?!\\d)"), 1, new CommonMaskingStrategy(3, 4));
        MaskEngine scoped = new MaskEngine()
                .addRule(new LoggerScopedMaskingRule(phoneRule, "com.example.order"));

        // 非指定 logger 不脱敏
        assertEquals("phone=13812345678", scoped.mask("phone=13812345678", "com.example.other"));
        // 指定 logger 脱敏
        assertFalse(scoped.mask("phone=13812345678", "com.example.order").contains("13812345678"));
    }
}