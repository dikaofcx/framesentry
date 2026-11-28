package com.dika.framesentry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class BlockEntityRenderDistancePolicyTest {
    @Test
    void reductionStartsFromVanillaAndStopsAtConfiguredMinimum() {
        assertEquals(56, BlockEntityRenderDistancePolicy.reduce(0, 32, 8));
        assertEquals(48, BlockEntityRenderDistancePolicy.reduce(56, 32, 8));
        assertEquals(32, BlockEntityRenderDistancePolicy.reduce(40, 32, 8));
        assertEquals(32, BlockEntityRenderDistancePolicy.reduce(32, 32, 8));
    }

    @Test
    void recoveryReturnsToVanillaDistance() {
        assertEquals(40, BlockEntityRenderDistancePolicy.recover(32, 8));
        assertEquals(56, BlockEntityRenderDistancePolicy.recover(48, 8));
        assertEquals(0, BlockEntityRenderDistancePolicy.recover(56, 8));
        assertEquals(0, BlockEntityRenderDistancePolicy.recover(0, 8));
    }

    @Test
    void onlyBlockEntitiesOutsideActiveRadiusAreCulled() {
        assertFalse(BlockEntityRenderDistancePolicy.shouldCull(32 * 32, 32));
        assertFalse(BlockEntityRenderDistancePolicy.shouldCull(33 * 33, 0));
        assertTrue(BlockEntityRenderDistancePolicy.shouldCull(33 * 33, 32));
    }
}
