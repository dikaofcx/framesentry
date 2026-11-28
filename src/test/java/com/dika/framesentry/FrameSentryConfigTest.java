package com.dika.framesentry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FrameSentryConfigTest {
    @TempDir
    Path tempDir;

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

    @Test
    void migratesAndPersistsLegacyZeroTargetWhilePreservingOtherConfigText() throws IOException {
        Path path = tempDir.resolve("framesentry.properties");
        String original = "# Keep this user comment\ntarget_fps=0\nenabled=false\n";
        Files.writeString(path, original);

        FrameSentryConfig config = FrameSentryConfig.load(path);

        assertEquals(500, config.targetFps());
        assertEquals("# Keep this user comment\ntarget_fps=500\nenabled=false\n", Files.readString(path));
    }

    @Test
    void preservesExplicitPositiveTargetWithoutRewritingConfig() throws IOException {
        Path path = tempDir.resolve("framesentry.properties");
        String original = "target_fps=144\nenabled=false\n";
        Files.writeString(path, original);

        FrameSentryConfig config = FrameSentryConfig.load(path);

        assertEquals(144, config.targetFps());
        assertEquals(original, Files.readString(path));
    }
}
