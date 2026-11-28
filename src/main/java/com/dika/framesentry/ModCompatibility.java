package com.dika.framesentry;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Resolves which mod may adapt each setting without adding overlapping render hooks. */
final class ModCompatibility {
    private static final Pattern VERSION = Pattern.compile(
            "^v?(\\d+)\\.(\\d+)(?:\\.(\\d+))?(?:([-+].*))?$", Pattern.CASE_INSENSITIVE);
    private static final int AUTO_HANDOFF_MAJOR = 1;
    private static final int AUTO_HANDOFF_MINOR = 11;
    private static final int AUTO_HANDOFF_PATCH = 0;

    enum Owner {
        FRAME_SENTRY("framesentry.owner.framesentry"),
        RUST_PERF("framesentry.owner.rustperf"),
        VANILLA("framesentry.owner.vanilla"),
        UNKNOWN("framesentry.owner.unknown");

        private final String translationKey;

        Owner(String translationKey) {
            this.translationKey = translationKey;
        }

        String translationKey() {
            return translationKey;
        }
    }

    enum Domain {
        RENDER_DISTANCE("optimize_render_distance"),
        SIMULATION_DISTANCE("optimize_simulation_distance"),
        ENTITY_DISTANCE("optimize_entity_distance"),
        PARTICLE_QUALITY("optimize_particles"),
        CLOUDS("optimize_clouds"),
        GRAPHICS("optimize_graphics"),
        AMBIENT_OCCLUSION("optimize_ambient_occlusion"),
        ENTITY_SHADOWS("optimize_entity_shadows"),
        BIOME_BLEND("optimize_biome_blend"),
        MOB_RENDER_GATE("optimize_entity_render_distance"),
        BLOCK_ENTITY_RENDER_GATE("optimize_block_entity_render_distance"),
        PARTICLE_GEOMETRY_GATE("optimize_particle_render_distance"),
        SHADOW_DISTANCE_GATE("optimize_entity_shadow_distance"),
        CHUNK_BUILDER(null),
        MIPMAP(null),
        FPS_CAP(null),
        CHUNK_MESHING(null),
        ENTITY_FRUSTUM_CULL(null);

        private final String configKey;

        Domain(String configKey) {
            this.configKey = configKey;
        }
    }

    record Runtime(boolean rustPerfLoaded, String rustPerfVersion,
                   Optional<Boolean> legacyGovernorEnabled) {
        Runtime {
            rustPerfVersion = rustPerfVersion == null ? "" : rustPerfVersion;
            legacyGovernorEnabled = legacyGovernorEnabled == null
                    ? Optional.empty() : legacyGovernorEnabled;
        }

        boolean rustPerfPresent() {
            return rustPerfLoaded;
        }

        boolean usesAutomaticHandoff() {
            return rustPerfLoaded && isVersionAtLeast(rustPerfVersion,
                    AUTO_HANDOFF_MAJOR, AUTO_HANDOFF_MINOR, AUTO_HANDOFF_PATCH);
        }

        String displayVersion() {
            return rustPerfVersion.isBlank() ? "unknown" : rustPerfVersion;
        }
    }

    record Snapshot(FrameSentryConfig config, Runtime runtime) {
        Owner owner(Domain domain) {
            boolean frameSentryActive = config.enabled();
            if (domain.configKey == null) {
                return runtime.rustPerfPresent() ? Owner.RUST_PERF : Owner.VANILLA;
            }

            boolean frameSentryWantsDomain = frameSentryActive && configEnables(domain);
            if (domain == Domain.RENDER_DISTANCE && runtime.rustPerfPresent()
                    && !runtime.usesAutomaticHandoff()) {
                if (runtime.legacyGovernorEnabled().isEmpty()) {
                    return Owner.UNKNOWN;
                }
                if (runtime.legacyGovernorEnabled().get()) {
                    return Owner.RUST_PERF;
                }
                return frameSentryWantsDomain ? Owner.FRAME_SENTRY : Owner.VANILLA;
            }

            if (!runtime.rustPerfPresent()) {
                return frameSentryWantsDomain ? Owner.FRAME_SENTRY : Owner.VANILLA;
            }
            if (runtime.usesAutomaticHandoff()) {
                return frameSentryWantsDomain ? Owner.FRAME_SENTRY : Owner.RUST_PERF;
            }
            return frameSentryWantsDomain ? Owner.FRAME_SENTRY : Owner.VANILLA;
        }

        private boolean configEnables(Domain domain) {
            return switch (domain) {
                case RENDER_DISTANCE -> config.optimizeRenderDistance();
                case SIMULATION_DISTANCE -> config.optimizeSimulationDistance();
                case ENTITY_DISTANCE -> config.optimizeEntityDistance();
                case PARTICLE_QUALITY -> config.optimizeParticles();
                case CLOUDS -> config.optimizeClouds();
                case GRAPHICS -> config.optimizeGraphics();
                case AMBIENT_OCCLUSION -> config.optimizeAmbientOcclusion();
                case ENTITY_SHADOWS -> config.optimizeEntityShadows();
                case BIOME_BLEND -> config.optimizeBiomeBlend();
                case MOB_RENDER_GATE -> config.optimizeEntityRenderDistance();
                case BLOCK_ENTITY_RENDER_GATE -> config.optimizeBlockEntityRenderDistance();
                case PARTICLE_GEOMETRY_GATE -> config.optimizeParticleRenderDistance();
                case SHADOW_DISTANCE_GATE -> config.optimizeEntityShadowDistance();
                case CHUNK_BUILDER, MIPMAP, FPS_CAP, CHUNK_MESHING, ENTITY_FRUSTUM_CULL -> false;
            };
        }

        String summaryKey() {
            if (!runtime.rustPerfPresent()) return "framesentry.compat.summary.none";
            if (runtime.usesAutomaticHandoff()) return "framesentry.compat.summary.modern";
            if (runtime.legacyGovernorEnabled().isEmpty()) return "framesentry.compat.summary.unknown";
            return runtime.legacyGovernorEnabled().get()
                    ? "framesentry.compat.summary.legacy_on"
                    : "framesentry.compat.summary.legacy_off";
        }

        String summaryVersion() {
            return runtime.displayVersion();
        }
    }

    private ModCompatibility() {
    }

    static Snapshot evaluate(FrameSentryConfig config, Runtime runtime) {
        return new Snapshot(config, runtime);
    }

    static boolean isVersionAtLeast(String version, int major, int minor, int patch) {
        if (version == null) return false;
        Matcher matcher = VERSION.matcher(version.trim());
        if (!matcher.matches()) return false;
        int foundMajor;
        int foundMinor;
        int foundPatch;
        try {
            foundMajor = Integer.parseInt(matcher.group(1));
            foundMinor = Integer.parseInt(matcher.group(2));
            foundPatch = matcher.group(3) == null ? 0 : Integer.parseInt(matcher.group(3));
        } catch (NumberFormatException ignored) {
            return false;
        }
        if (foundMajor != major) return foundMajor > major;
        if (foundMinor != minor) return foundMinor > minor;
        if (foundPatch != patch) return foundPatch > patch;
        String suffix = matcher.group(4);
        return suffix == null || !suffix.startsWith("-");
    }
}
