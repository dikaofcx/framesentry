package com.dika.framesentry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.Properties;
import org.junit.jupiter.api.Test;

class FrameSentryConfigTest {
    @Test
    void freshDefaultsUseTheRequestedFiveHundredFpsOptimizationTarget() {
        assertEquals(500, FrameSentryConfig.defaults().targetFps());
    }

    @Test
    void freshDefaultsKeepGlobalEntityShadowsAndEnableAdaptiveDistanceGate() {
        FrameSentryConfig config = FrameSentryConfig.defaults();

        assertTrue(config.optimizeEntityRenderDistance());
        assertFalse(config.optimizeEntityShadows());
        assertTrue(config.optimizeEntityShadowDistance());
    }

    @Test
    void legacyConfigWithoutShadowKeysUsesSafeDefaults() {
        FrameSentryConfig config = new FrameSentryConfig(new Properties());

        assertEquals(500, config.targetFps());
        assertTrue(config.optimizeEntityRenderDistance());
        assertFalse(config.optimizeEntityShadows());
        assertTrue(config.optimizeEntityShadowDistance());
    }
}
