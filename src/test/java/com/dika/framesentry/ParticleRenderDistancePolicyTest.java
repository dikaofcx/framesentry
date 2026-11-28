package com.dika.framesentry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class ParticleRenderDistancePolicyTest {
    @Test
    void firstReductionEnablesParticleGeometryGateInStages() {
        assertEquals(56, ParticleRenderDistancePolicy.reduce(0, 24, 8));
        assertEquals(48, ParticleRenderDistancePolicy.reduce(56, 24, 8));
    }

    @Test
    void reducedDistanceStopsAtTheConfiguredMinimum() {
        assertEquals(24, ParticleRenderDistancePolicy.reduce(32, 24, 8));
        assertEquals(24, ParticleRenderDistancePolicy.reduce(24, 24, 8));
    }

    @Test
    void recoveryRestoresVanillaParticleRendering() {
        assertEquals(32, ParticleRenderDistancePolicy.recover(24, 8));
        assertEquals(56, ParticleRenderDistancePolicy.recover(48, 8));
        assertEquals(0, ParticleRenderDistancePolicy.recover(56, 8));
        assertEquals(0, ParticleRenderDistancePolicy.recover(0, 8));
    }

    @Test
    void onlyParticlesOutsideAnActiveRadiusAreCulled() {
        assertFalse(ParticleRenderDistancePolicy.shouldCull(24 * 24, 24));
        assertFalse(ParticleRenderDistancePolicy.shouldCull(25 * 25, 0));
        assertTrue(ParticleRenderDistancePolicy.shouldCull(25 * 25, 24));
    }

    @Test
    void invalidMinimumCannotCreateAnUnboundedRadius() {
        assertEquals(1, ParticleRenderDistancePolicy.reduce(8, 0, 8));
        assertEquals(0, ParticleRenderDistancePolicy.reduce(0, 100, 8));
    }
}
