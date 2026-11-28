package com.dika.framesentry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RenderDistancePolicyTest {
    private static final int MIN = 4;
    private static final int MAX = 16;
    private static final int LOW_FPS = 45;
    private static final int RECOVERY_FPS = 58;

    @Test
    void lowersByTwoOnlyBelowLowFpsThreshold() {
        assertEquals(10, next(12, 44));
        assertEquals(12, next(12, 45));
    }

    @Test
    void restoresByOneAtRecoveryThreshold() {
        assertEquals(12, next(12, 57));
        assertEquals(13, next(12, 58));
    }

    @Test
    void clampsToConfiguredBounds() {
        assertEquals(MIN, next(5, 20));
        assertEquals(MAX, next(16, 100));
    }

    @Test
    void ignoresUnavailableFpsAndNormalRange() {
        assertEquals(12, next(12, 0));
        assertEquals(12, next(12, 50));
    }

    private static int next(int current, int fps) {
        return RenderDistancePolicy.nextDistance(current, MIN, MAX, fps, LOW_FPS, RECOVERY_FPS);
    }
}
