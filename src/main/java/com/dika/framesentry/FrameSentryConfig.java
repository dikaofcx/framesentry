package com.dika.framesentry;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

final class FrameSentryConfig {
    private static final String DEFAULTS = """
            # FrameSentry FPS Booster settings. Edit before launch; no chat commands are required.
            # target_fps=500 is the default optimization target; set 0 to follow the active cap.
            # auto_headroom_percent applies only to automatic targets; 0 targets the full cap.
            enabled=true
            target_fps=500
            auto_headroom_percent=0
            sample_ticks=20
            low_fps_samples=2
            recovery_samples=4
            min_render_distance=2
            min_simulation_distance=2
            min_entity_distance=0.5
            entity_distance_step=0.1
            min_entity_render_distance=24
            entity_render_distance_step=8
            min_particle_render_distance=24
            particle_render_distance_step=8
            min_entity_shadow_distance=24
            entity_shadow_distance_step=8
            min_biome_blend=0
            optimize_render_distance=true
            optimize_simulation_distance=true
            optimize_entity_distance=true
            optimize_particles=true
            optimize_clouds=true
            optimize_graphics=true
            optimize_ambient_occlusion=true
            optimize_entity_shadows=false
            optimize_entity_render_distance=true
            optimize_particle_render_distance=true
            optimize_entity_shadow_distance=true
            optimize_biome_blend=true
            """;

    private final Properties values;

    FrameSentryConfig(Properties values) {
        this.values = values;
    }

    static FrameSentryConfig load() throws IOException {
        Path path = configPath();
        if (Files.notExists(path)) {
            Files.createDirectories(path.getParent());
            Files.writeString(path, DEFAULTS);
        }
        Properties values = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            values.load(input);
        }
        return new FrameSentryConfig(values);
    }

    static FrameSentryConfig defaults() {
        Properties values = new Properties();
        try {
            values.load(new StringReader(DEFAULTS));
        } catch (IOException impossible) {
            throw new IllegalStateException(impossible);
        }
        return new FrameSentryConfig(values);
    }

    boolean enabled() { return bool("enabled", true); }
    int targetFps() { return integer("target_fps", 500, 0, 1000); }
    int autoHeadroomPercent() { return integer("auto_headroom_percent", 0, 0, 50); }
    int sampleTicks() { return integer("sample_ticks", 20, 1, 200); }
    int lowFpsSamples() { return integer("low_fps_samples", 2, 1, 20); }
    int recoverySamples() { return integer("recovery_samples", 4, 1, 20); }
    int minRenderDistance() { return integer("min_render_distance", 2, 2, 32); }
    int minSimulationDistance() { return integer("min_simulation_distance", 2, 2, 32); }
    double minEntityDistance() { return decimal("min_entity_distance", 0.5, 0.5, 5.0); }
    double entityDistanceStep() { return decimal("entity_distance_step", 0.1, 0.05, 1.0); }
    int minEntityRenderDistance() { return integer("min_entity_render_distance", 24, 8, 63); }
    int entityRenderDistanceStep() { return integer("entity_render_distance_step", 8, 1, 32); }
    int minParticleRenderDistance() { return integer("min_particle_render_distance", 24, 8, 63); }
    int particleRenderDistanceStep() { return integer("particle_render_distance_step", 8, 1, 32); }
    int minEntityShadowDistance() { return integer("min_entity_shadow_distance", 24, 8, 63); }
    int entityShadowDistanceStep() { return integer("entity_shadow_distance_step", 8, 1, 32); }
    int minBiomeBlend() { return integer("min_biome_blend", 0, 0, 7); }
    boolean optimizeRenderDistance() { return bool("optimize_render_distance", true); }
    boolean optimizeSimulationDistance() { return bool("optimize_simulation_distance", true); }
    boolean optimizeEntityDistance() { return bool("optimize_entity_distance", true); }
    boolean optimizeEntityRenderDistance() { return bool("optimize_entity_render_distance", true); }
    boolean optimizeParticleRenderDistance() { return bool("optimize_particle_render_distance", true); }
    boolean optimizeParticles() { return bool("optimize_particles", true); }
    boolean optimizeClouds() { return bool("optimize_clouds", true); }
    boolean optimizeGraphics() { return bool("optimize_graphics", true); }
    boolean optimizeAmbientOcclusion() { return bool("optimize_ambient_occlusion", true); }
    boolean optimizeEntityShadows() { return bool("optimize_entity_shadows", false); }
    boolean optimizeEntityShadowDistance() { return bool("optimize_entity_shadow_distance", true); }
    boolean optimizeBiomeBlend() { return bool("optimize_biome_blend", true); }

    private boolean bool(String key, boolean fallback) {
        String value = values.getProperty(key);
        if (value == null) return fallback;
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        return fallback;
    }

    private int integer(String key, int fallback, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(values.getProperty(key, ""))));
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private double decimal(String key, double fallback, double min, double max) {
        try {
            double value = Double.parseDouble(values.getProperty(key, ""));
            if (!Double.isFinite(value)) return fallback;
            return Math.max(min, Math.min(max, value));
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("framesentry.properties");
    }
}
