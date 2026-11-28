package com.dika.framesentry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FpsTargetPolicyTest {
    @Test
    void explicitTargetIsUsedWithoutAnExtraRecoveryThreshold() {
        assertEquals(new FpsTargetPolicy.Target(120, 120),
                FpsTargetPolicy.resolve(120, true, 144, 260, 10));
    }

    @Test
    void automaticTargetUsesTheLowerRuntimeLimitWhenVsyncIsOn() {
        assertEquals(new FpsTargetPolicy.Target(120, 120),
                FpsTargetPolicy.resolve(0, true, 144, 120, 0));
    }

    @Test
    void automaticTargetFollowsGameCapWhenVsyncIsOff() {
        assertEquals(new FpsTargetPolicy.Target(228, 240),
                FpsTargetPolicy.resolve(0, false, 144, 240, 5));
    }

    @Test
    void unlimitedGameCapFallsBackToDetectedDisplayRefreshRate() {
        assertEquals(new FpsTargetPolicy.Target(144, 144),
                FpsTargetPolicy.resolve(0, false, 144, 260, 0));
        assertEquals(new FpsTargetPolicy.Target(136, 144),
                FpsTargetPolicy.resolve(0, true, 144, 260, 5));
    }

    @Test
    void finiteGameCapCanBeUsedWhenDisplayRefreshIsUnavailable() {
        assertEquals(new FpsTargetPolicy.Target(120, 120),
                FpsTargetPolicy.resolve(0, true, 0, 120, 0));
    }

    @Test
    void unavailableOrUncappedTargetDoesNotInventAnFpsGoal() {
        FpsTargetPolicy.Target target = FpsTargetPolicy.resolve(0, false, 0, 0, 5);
        assertFalse(target.isAvailable());
        assertEquals(0, target.targetFps());
    }

    @Test
    void invalidHeadroomIsClampedToSafeRange() {
        assertEquals(new FpsTargetPolicy.Target(72, 144),
                FpsTargetPolicy.resolve(0, true, 144, 260, 90));
        assertTrue(new FpsTargetPolicy.Target(60, 60).isAvailable());
    }
}
