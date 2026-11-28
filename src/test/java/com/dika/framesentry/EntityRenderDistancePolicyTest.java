package com.dika.framesentry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class EntityRenderDistancePolicyTest {
    @Test
    void firstReductionEnablesTheEntityRenderGateInStages() {
        assertEquals(56, EntityRenderDistancePolicy.reduce(0, 24, 8));
        assertEquals(48, EntityRenderDistancePolicy.reduce(56, 24, 8));
    }

    @Test
    void reducedDistanceStopsAtTheConfiguredMinimum() {
        assertEquals(24, EntityRenderDistancePolicy.reduce(32, 24, 8));
        assertEquals(24, EntityRenderDistancePolicy.reduce(24, 24, 8));
    }

    @Test
    void recoveryRestoresVanillaRendering() {
        assertEquals(32, EntityRenderDistancePolicy.recover(24, 8));
        assertEquals(56, EntityRenderDistancePolicy.recover(48, 8));
        assertEquals(0, EntityRenderDistancePolicy.recover(56, 8));
        assertEquals(0, EntityRenderDistancePolicy.recover(0, 8));
    }

    @Test
    void onlyEntitiesOutsideAnActiveRadiusAreCulled() {
        assertFalse(EntityRenderDistancePolicy.shouldCull(24 * 24, 24));
        assertFalse(EntityRenderDistancePolicy.shouldCull(25 * 25, 0));
        assertTrue(EntityRenderDistancePolicy.shouldCull(25 * 25, 24));
    }

    @Test
    void invalidMinimumCannotCreateAnUnboundedRadius() {
        assertEquals(1, EntityRenderDistancePolicy.reduce(8, 0, 8));
        assertEquals(0, EntityRenderDistancePolicy.reduce(0, 100, 8));
    }
}
