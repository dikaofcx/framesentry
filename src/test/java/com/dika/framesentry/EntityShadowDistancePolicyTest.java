package com.dika.framesentry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class EntityShadowDistancePolicyTest {
    @Test
    void firstReductionEnablesOnlyTheAdaptiveFarShadowGate() {
        assertEquals(56, EntityShadowDistancePolicy.reduce(0, 24, 8));
        assertEquals(48, EntityShadowDistancePolicy.reduce(56, 24, 8));
    }

    @Test
    void reducedDistanceStopsAtTheConfiguredMinimum() {
        assertEquals(24, EntityShadowDistancePolicy.reduce(32, 24, 8));
        assertEquals(24, EntityShadowDistancePolicy.reduce(24, 24, 8));
    }

    @Test
    void recoveryRestoresTheUnmodifiedVanillaPathAtTheReferenceDistance() {
        assertEquals(32, EntityShadowDistancePolicy.recover(24, 8));
        assertEquals(56, EntityShadowDistancePolicy.recover(48, 8));
        assertEquals(0, EntityShadowDistancePolicy.recover(56, 8));
        assertEquals(0, EntityShadowDistancePolicy.recover(0, 8));
    }

    @Test
    void onlyEntityShadowsBeyondAnActiveRadiusAreCulled() {
        assertFalse(EntityShadowDistancePolicy.shouldCull(24 * 24, 24));
        assertFalse(EntityShadowDistancePolicy.shouldCull(24 * 24, 0));
        assertTrue(EntityShadowDistancePolicy.shouldCull(25 * 25, 24));
    }

    @Test
    void configuredMinimumCannotCauseAnUnboundedOrInvalidDistance() {
        assertEquals(1, EntityShadowDistancePolicy.reduce(8, 0, 8));
        assertEquals(0, EntityShadowDistancePolicy.reduce(0, 100, 8));
    }
}
