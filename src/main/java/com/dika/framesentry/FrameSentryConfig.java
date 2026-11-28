package com.dika.framesentry;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringReader;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;

final class FrameSentryConfig {
    private static final Pattern ZERO_TARGET_FPS_LINE = Pattern.compile(
            "(?m)^([\\t ]*target_fps[\\t ]*(?:[=:][\\t ]*|[\\t ]+))([+-]?0+)([\\t ]*)(?=\\r?$)");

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
            min_block_entity_render_distance=32
            block_entity_render_distance_step=8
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
            optimize_block_entity_render_distance=true
            optimize_particle_render_distance=true
            optimize_entity_shadow_distance=true
            optimize_biome_blend=true
            """;

    private final Properties values;
    private final Path sourcePath;

    FrameSentryConfig(Properties values) {
        this(values, null);
    }

    private FrameSentryConfig(Properties values, Path sourcePath) {
        this.values = values;
        this.sourcePath = sourcePath;
    }

    static FrameSentryConfig load() throws IOException {
        return load(configPath());
    }

    static FrameSentryConfig load(Path path) throws IOException {
        if (Files.notExists(path)) {
            Files.createDirectories(path.getParent());
            Files.writeString(path, DEFAULTS);
        }
        Properties values = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            values.load(input);
        }
        if (migrateLegacyZeroTarget(values)) {
            persistTargetFpsMigration(path);
        }
        return new FrameSentryConfig(values, path);
    }

    FrameSentryConfig copy() {
        Properties copied = new Properties();
        copied.putAll(values);
        return new FrameSentryConfig(copied, sourcePath);
    }

    void setBoolean(String key, boolean value) {
        values.setProperty(key, Boolean.toString(value));
    }

    void setInteger(String key, int value) {
        values.setProperty(key, Integer.toString(value));
    }

    void setDecimal(String key, double value) {
        values.setProperty(key, Double.toString(value));
    }

    void save() throws IOException {
        save(sourcePath == null ? configPath() : sourcePath);
    }

    void save(Path path) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path temporary = Files.createTempFile(parent, path.getFileName().toString(), ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(temporary)) {
                values.store(output, "FrameSentry FPS Booster settings");
            }
            try {
                Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static boolean migrateLegacyZeroTarget(Properties values) {
        String configuredTarget = values.getProperty("target_fps");
        if (configuredTarget == null) return false;
        try {
            if (Integer.parseInt(configuredTarget.trim()) != 0) return false;
        } catch (NumberFormatException ignored) {
            return false;
        }
        values.setProperty("target_fps", "500");
        return true;
    }

    private static void persistTargetFpsMigration(Path path) throws IOException {
        String original = Files.readString(path);
        Matcher matcher = ZERO_TARGET_FPS_LINE.matcher(original);
        StringBuilder migrated = new StringBuilder(original.length());
        int replacements = 0;
        while (matcher.find()) {
            matcher.appendReplacement(migrated, Matcher.quoteReplacement(
                    matcher.group(1) + "500" + matcher.group(3)));
            replacements++;
        }
        matcher.appendTail(migrated);
        if (replacements == 0) {
            throw new IOException("Could not safely persist target_fps migration in " + path);
        }

        Path temporary = Files.createTempFile(path.getParent(), path.getFileName().toString(), ".tmp");
        try {
            Files.writeString(temporary, migrated);
            try {
                Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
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
    int minBlockEntityRenderDistance() { return integer("min_block_entity_render_distance", 32, 8, 63); }
    int blockEntityRenderDistanceStep() { return integer("block_entity_render_distance_step", 8, 1, 32); }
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
    boolean optimizeBlockEntityRenderDistance() { return bool("optimize_block_entity_render_distance", true); }
    boolean optimizeBiomeBlend() { return bool("optimize_biome_blend", true); }

    boolean bool(String key, boolean fallback) {
        String value = values.getProperty(key);
        if (value == null) return fallback;
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        return fallback;
    }

    int integer(String key, int fallback, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(values.getProperty(key, ""))));
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    double decimal(String key, double fallback, double min, double max) {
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
