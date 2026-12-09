package io.github.logmask.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HashMaskingStrategyTest {

    private final MaskingStrategy strategy = new HashMaskingStrategy();

    @Test
    void producesStableHex() {
        String out = strategy.apply("13812345678");
        assertTrue(out.matches("[0-9a-f]{16}"), out);
        assertEquals(out, strategy.apply("13812345678"));
    }

    @Test
    void differentInputsProduceDifferentHashes() {
        assertNotEquals(strategy.apply("13812345678"), strategy.apply("13812345679"));
    }

    @Test
    void resolvesHashByName() {
        MaskingStrategy fromName = MaskStrategies.of("hash", 3, 4);
        assertEquals(fromName.apply("abc"), fromName.apply("abc"));
    }

    @Test
    void resolvesFullAndKeepLength() {
        assertTrue(MaskStrategies.of("full", 0, 0) instanceof FullMaskingStrategy);
        assertTrue(MaskStrategies.of("keep-length", 0, 0) instanceof FullMaskingStrategy);
    }
}