package io.github.logmask.annotation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MaskUtilTest {

    static class User {
        @Mask(strategy = "common", keepHead = 3, keepTail = 4)
        private String phone = "13812345678";

        private String name = "zhangsan";
    }

    @Test
    void masksAnnotatedField() {
        String json = MaskUtil.toMaskedString(new User());
        assertFalse(json.contains("13812345678"), json);
        assertTrue(json.contains("138****5678"), json);
        assertTrue(json.contains("zhangsan"), json);
    }
}