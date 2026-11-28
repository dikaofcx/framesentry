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
    void freshDefaultsAutoDetectTargetAndKeepOnlyAssignedControlsEnabled() {
        FrameSentryConfig config = FrameSentryConfig.defaults();
        assertEquals(0, config.targetFps());
        assertEquals(8, config.minRenderDistance());
        assertEquals(6, config.minSimulationDistance());
        assertEquals(0.7, config.minEntityDistance());
        assertEquals(48, config.minEntityRenderDistance());
        assertEquals(32, config.minParticleRenderDistance());
        assertEquals(32, config.minEntityShadowDistance());
        assertEquals(1, config.minBiomeBlend());
        assertFalse(config.optimizeSimulationDistance());
        assertFalse(config.optimizeGraphics());
        assertFalse(config.optimizeAmbientOcclusion());
        assertFalse(config.optimizeBlockEntityRenderDistance());
    }

    @Test
    void freshDefaultsKeepGlobalShadowsAndUnassignedBlockEntityGateOff() {
        FrameSentryConfig config = FrameSentryConfig.defaults();

        assertTrue(config.optimizeEntityRenderDistance());
        assertFalse(config.optimizeBlockEntityRenderDistance());
        assertEquals(32, config.minBlockEntityRenderDistance());
        assertFalse(config.optimizeEntityShadows());
        assertTrue(config.optimizeEntityShadowDistance());
    }

    @Test
    void legacyConfigWithoutShadowKeysUsesSafeDefaults() {
        FrameSentryConfig config = new FrameSentryConfig(new Properties());

        assertEquals(0, config.targetFps());
        assertTrue(config.optimizeEntityRenderDistance());
        assertFalse(config.optimizeBlockEntityRenderDistance());
        assertFalse(config.optimizeEntityShadows());
        assertTrue(config.optimizeEntityShadowDistance());
    }

    @Test
    void savedSettingsReloadWithTheirUpdatedValues() throws IOException {
        Path path = tempDir.resolve("framesentry.properties");
        FrameSentryConfig config = FrameSentryConfig.defaults().copy();
        config.setInteger("target_fps", 360);
        config.setBoolean("optimize_block_entity_render_distance", false);
        config.setInteger("min_block_entity_render_distance", 40);
        config.save(path);

        FrameSentryConfig reloaded = FrameSentryConfig.load(path);
        assertEquals(360, reloaded.targetFps());
        assertFalse(reloaded.optimizeBlockEntityRenderDistance());
        assertEquals(40, reloaded.minBlockEntityRenderDistance());
    }

    @Test
    void renderAndSimulationFloorsCannotBeSavedBelowSafeMinimums() throws IOException {
        Path path = tempDir.resolve("framesentry.properties");
        FrameSentryConfig config = FrameSentryConfig.defaults().copy();
        config.setInteger("min_render_distance", 2);
        config.setInteger("min_simulation_distance", 1);

        assertEquals(8, config.minRenderDistance());
        assertEquals(6, config.minSimulationDistance());
        config.save(path);

        FrameSentryConfig reloaded = FrameSentryConfig.load(path);
        assertEquals(8, reloaded.minRenderDistance());
        assertEquals(6, reloaded.minSimulationDistance());
        String saved = Files.readString(path);
        assertTrue(saved.contains("min_render_distance=8"));
        assertTrue(saved.contains("min_simulation_distance=6"));
    }

    @Test
    void migratesGeneratedLegacyDefaultsButKeepsCommentsAndCustomValues() throws IOException {
        Path path = tempDir.resolve("framesentry.properties");
        String original = "# Keep this user comment\n"
                + "# target_fps=500 is the default optimization target; set 0 to follow the active cap.\n"
                + "enabled=false\ntarget_fps=500\nmin_render_distance=2\nmin_simulation_distance=2\n"
                + "min_entity_distance=1.2\nmin_entity_render_distance=24\nmin_particle_render_distance=24\n"
                + "min_entity_shadow_distance=24\nmin_biome_blend=0\noptimize_simulation_distance=true\n"
                + "optimize_graphics=true\noptimize_ambient_occlusion=true\n"
                + "optimize_block_entity_render_distance=true\n";
        Files.writeString(path, original);

        FrameSentryConfig config = FrameSentryConfig.load(path);

        assertEquals(0, config.targetFps());
        assertEquals(8, config.minRenderDistance());
        assertEquals(6, config.minSimulationDistance());
        assertEquals(1.2, config.minEntityDistance());
        assertFalse(config.optimizeSimulationDistance());
        String migrated = Files.readString(path);
        assertTrue(migrated.startsWith("# Keep this user comment\n"));
        assertTrue(migrated.contains("target_fps=0\n"));
        assertTrue(migrated.contains("min_render_distance=8\n"));
        assertTrue(migrated.contains("optimize_block_entity_render_distance=false\n"));
        assertTrue(migrated.contains("enabled=false\n"));
    }

    @Test
    void leavesAnExistingAutomaticTargetAlone() throws IOException {
        Path path = tempDir.resolve("framesentry.properties");
        String original = "target_fps=0\nenabled=false\n";
        Files.writeString(path, original);

        FrameSentryConfig config = FrameSentryConfig.load(path);

        assertEquals(0, config.targetFps());
        assertEquals(original, Files.readString(path));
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
