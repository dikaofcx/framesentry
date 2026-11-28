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
    private static final String LEGACY_DEFAULT_MARKER =
            "# target_fps=500 is the default optimization target; set 0 to follow the active cap.";
    private static final Pattern PROPERTY_LINE = Pattern.compile(
            "(?m)^([\\t ]*%s[\\t ]*(?:[=:][\\t ]*|[\\t ]+))%s([\\t ]*)(?=\\r?$)");
    private static final String[][] LEGACY_DEFAULT_MIGRATIONS = {
            {"target_fps", "500", "0"},
            {"min_render_distance", "2", "8"},
            {"min_simulation_distance", "2", "6"},
            {"min_entity_distance", "0.5", "0.7"},
            {"min_entity_render_distance", "24", "48"},
            {"min_particle_render_distance", "24", "32"},
            {"min_entity_shadow_distance", "24", "32"},
            {"min_biome_blend", "0", "1"},
            {"optimize_simulation_distance", "true", "false"},
            {"optimize_graphics", "true", "false"},
            {"optimize_ambient_occlusion", "true", "false"},
            {"optimize_block_entity_render_distance", "true", "false"}
    };

    private static final String DEFAULTS = """
            # FrameSentry FPS Booster settings. Edit before launch; no chat commands are required.
            # target_fps=0 auto-detects the active game cap or display refresh; positive values are manual.
            # auto_headroom_percent applies only to automatic targets; 0 targets the detected limit.
            enabled=true
            target_fps=0
            auto_headroom_percent=0
            sample_ticks=20
            low_fps_samples=2
            recovery_samples=4
            min_render_distance=8
            min_simulation_distance=6
            min_entity_distance=0.7
            entity_distance_step=0.1
            min_entity_render_distance=48
            entity_render_distance_step=8
            min_block_entity_render_distance=32
            block_entity_render_distance_step=8
            min_particle_render_distance=32
            particle_render_distance_step=8
            min_entity_shadow_distance=32
            entity_shadow_distance_step=8
            min_biome_blend=1
            optimize_render_distance=true
            optimize_simulation_distance=false
            optimize_entity_distance=true
            optimize_particles=true
            optimize_clouds=true
            optimize_graphics=false
            optimize_ambient_occlusion=false
            optimize_entity_shadows=false
            optimize_entity_render_distance=true
            optimize_block_entity_render_distance=false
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
        migrateLegacyDefaults(path, values);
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
            normalizeDistanceFloors();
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

    private static void migrateLegacyDefaults(Path path, Properties values) throws IOException {
        String original = Files.readString(path);
        if (!original.contains(LEGACY_DEFAULT_MARKER)) return;
        String migrated = original;
        for (String[] migration : LEGACY_DEFAULT_MIGRATIONS) {
            String key = migration[0];
            String oldValue = migration[1];
            String newValue = migration[2];
            if (oldValue.equals(values.getProperty(key))) {
                migrated = replacePropertyValue(migrated, key, oldValue, newValue);
                if (!migrated.equals(original)) values.setProperty(key, newValue);
            }
        }
        if (migrated.equals(original)) return;

        Path parent = path.toAbsolutePath().getParent();
        Path temporary = Files.createTempFile(parent, path.getFileName().toString(), ".tmp");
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

    private static String replacePropertyValue(String text, String key, String oldValue, String newValue) {
        Pattern pattern = Pattern.compile(String.format(java.util.Locale.ROOT, PROPERTY_LINE.pattern(),
                Pattern.quote(key), Pattern.quote(oldValue)));
        Matcher matcher = pattern.matcher(text);
        if (!matcher.find()) return text;
        StringBuilder replaced = new StringBuilder(text.length());
        do {
            matcher.appendReplacement(replaced, Matcher.quoteReplacement(
                    matcher.group(1) + newValue + matcher.group(2)));
        } while (matcher.find());
        matcher.appendTail(replaced);
        return replaced.toString();
    }

    private void normalizeDistanceFloors() {
        if (values.containsKey("min_render_distance")) {
            values.setProperty("min_render_distance", Integer.toString(minRenderDistance()));
        }
        if (values.containsKey("min_simulation_distance")) {
            values.setProperty("min_simulation_distance", Integer.toString(minSimulationDistance()));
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
    int targetFps() { return integer("target_fps", 0, 0, 1000); }
    int autoHeadroomPercent() { return integer("auto_headroom_percent", 0, 0, 50); }
    int sampleTicks() { return integer("sample_ticks", 20, 1, 200); }
    int lowFpsSamples() { return integer("low_fps_samples", 2, 1, 20); }
    int recoverySamples() { return integer("recovery_samples", 4, 1, 20); }
    int minRenderDistance() { return integer("min_render_distance", 8, 8, 32); }
    int minSimulationDistance() { return integer("min_simulation_distance", 6, 6, 32); }
    double minEntityDistance() { return decimal("min_entity_distance", 0.7, 0.5, 5.0); }
    double entityDistanceStep() { return decimal("entity_distance_step", 0.1, 0.05, 1.0); }
    int minEntityRenderDistance() { return integer("min_entity_render_distance", 48, 8, 63); }
    int entityRenderDistanceStep() { return integer("entity_render_distance_step", 8, 1, 32); }
    int minBlockEntityRenderDistance() { return integer("min_block_entity_render_distance", 32, 8, 63); }
    int blockEntityRenderDistanceStep() { return integer("block_entity_render_distance_step", 8, 1, 32); }
    int minParticleRenderDistance() { return integer("min_particle_render_distance", 32, 8, 63); }
    int particleRenderDistanceStep() { return integer("particle_render_distance_step", 8, 1, 32); }
    int minEntityShadowDistance() { return integer("min_entity_shadow_distance", 32, 8, 63); }
    int entityShadowDistanceStep() { return integer("entity_shadow_distance_step", 8, 1, 32); }
    int minBiomeBlend() { return integer("min_biome_blend", 1, 0, 7); }
    boolean optimizeRenderDistance() { return bool("optimize_render_distance", true); }
    boolean optimizeSimulationDistance() { return bool("optimize_simulation_distance", false); }
    boolean optimizeEntityDistance() { return bool("optimize_entity_distance", true); }
    boolean optimizeEntityRenderDistance() { return bool("optimize_entity_render_distance", true); }
    boolean optimizeParticleRenderDistance() { return bool("optimize_particle_render_distance", true); }
    boolean optimizeParticles() { return bool("optimize_particles", true); }
    boolean optimizeClouds() { return bool("optimize_clouds", true); }
    boolean optimizeGraphics() { return bool("optimize_graphics", false); }
    boolean optimizeAmbientOcclusion() { return bool("optimize_ambient_occlusion", false); }
    boolean optimizeEntityShadows() { return bool("optimize_entity_shadows", false); }
    boolean optimizeEntityShadowDistance() { return bool("optimize_entity_shadow_distance", true); }
    boolean optimizeBlockEntityRenderDistance() { return bool("optimize_block_entity_render_distance", false); }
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
