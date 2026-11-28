package com.dika.framesentry;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.IntUnaryOperator;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.option.SimpleOption;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FrameSentryClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("framesentry");
    private static final CloudRenderMode[] CLOUD_LEVELS = {
            CloudRenderMode.OFF, CloudRenderMode.FAST, CloudRenderMode.FANCY
    };
    private static final ParticlesMode[] PARTICLE_LEVELS = {
            ParticlesMode.MINIMAL, ParticlesMode.DECREASED, ParticlesMode.ALL
    };
    private static final GraphicsMode[] GRAPHICS_LEVELS = {
            GraphicsMode.FAST, GraphicsMode.FANCY, GraphicsMode.FABULOUS
    };

    private static FrameSentryConfig config;
    private static List<AdaptiveOption<?>> adaptiveOptions = List.of();
    private static boolean sessionActive;
    private static int ticksSinceSample;
    private static int lowFpsSamples;
    private static int recoverySamples;
    private static int lastFps;
    private static int lastTargetFps;
    private static int entityShadowCullDistance;
    private static int entityRenderCullDistance;
    private static int blockEntityRenderCullDistance;
    private static int particleRenderCullDistance;

    @Override
    public void onInitializeClient() {
        loadConfig();
        ClientTickEvents.END_CLIENT_TICK.register(FrameSentryClient::onClientTick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> finishSession());
        LOGGER.info("FrameSentry FPS Booster loaded and will activate automatically in a world.");
    }

    private static void onClientTick(MinecraftClient client) {
        if (client.world == null || config == null || !config.enabled()) {
            finishSession();
            return;
        }
        if (!sessionActive) {
            beginSession(client);
        }
        if (++ticksSinceSample < config.sampleTicks()) {
            return;
        }
        ticksSinceSample = 0;

        int fps = client.getCurrentFps();
        FpsTargetPolicy.Target target = currentTarget(client);
        lastFps = fps;
        lastTargetFps = target.targetFps();
        if (!target.isAvailable() || fps <= 0) {
            lowFpsSamples = 0;
            recoverySamples = 0;
            return;
        }

        adaptiveOptions.forEach(AdaptiveOption::observeManualChange);
        if (fps < target.targetFps()) {
            lowFpsSamples++;
            recoverySamples = 0;
            if (lowFpsSamples >= config.lowFpsSamples()) {
                int changed = reduceEnabledOptions();
                lowFpsSamples = 0;
                if (changed > 0) {
                    LOGGER.info("FPS below target ({} < {}); lowered {} enabled performance settings.",
                            fps, target.targetFps(), changed);
                }
            }
            return;
        }

        lowFpsSamples = 0;
        if (fps >= target.recoveryFps()) {
            recoverySamples++;
            if (recoverySamples >= config.recoverySamples()) {
                int changed = recoverEnabledOptions();
                recoverySamples = 0;
                if (changed > 0) {
                    LOGGER.info("FPS recovered ({}); restored {} enabled performance settings by one step.",
                            fps, changed);
                }
            }
        } else {
            recoverySamples = 0;
        }
    }

    private static void beginSession(MinecraftClient client) {
        var options = client.options;
        boolean optimizeRenderDistance = config.optimizeRenderDistance();
        if (optimizeRenderDistance && rustPerfGovernorEnabled()) {
            optimizeRenderDistance = false;
            LOGGER.warn("RustPerf governor is enabled or its state is unknown; FrameSentry will not "
                    + "control render distance. Set governor=false in config/rustperf.json to give "
                    + "FrameSentry ownership.");
        }
        adaptiveOptions = List.of(
                integerOption(options.getViewDistance(), optimizeRenderDistance, config.minRenderDistance()),
                integerOption(options.getSimulationDistance(), config.optimizeSimulationDistance(), config.minSimulationDistance()),
                entityDistanceOption(options.getEntityDistanceScaling(), config.optimizeEntityDistance()),
                enumOption(options.getParticles(), config.optimizeParticles(), PARTICLE_LEVELS),
                enumOption(options.getCloudRenderMode(), config.optimizeClouds(), CLOUD_LEVELS),
                enumOption(options.getGraphicsMode(), config.optimizeGraphics(), GRAPHICS_LEVELS),
                booleanOption(options.getAo(), config.optimizeAmbientOcclusion()),
                booleanOption(options.getEntityShadows(), config.optimizeEntityShadows()),
                integerOption(options.getBiomeBlendRadius(), config.optimizeBiomeBlend(), config.minBiomeBlend())
        );
        adaptiveOptions.forEach(AdaptiveOption::begin);
        entityShadowCullDistance = 0;
        entityRenderCullDistance = 0;
        blockEntityRenderCullDistance = 0;
        particleRenderCullDistance = 0;
        sessionActive = true;
        ticksSinceSample = 0;
        lowFpsSamples = 0;
        recoverySamples = 0;
        LOGGER.info("Automatic FPS tuning started for this world.");
    }

    private static boolean rustPerfGovernorEnabled() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve("rustperf.json");
        boolean rustPerfPresent = FabricLoader.getInstance().isModLoaded("rustperf") || Files.exists(configPath);
        if (!rustPerfPresent) return false;
        try {
            if (Files.notExists(configPath)) {
                LOGGER.warn("RustPerf is loaded, but config/rustperf.json is missing; avoiding render-distance ownership until it is readable.");
                return true;
            }
            var setting = RustPerfConfigPolicy.governorEnabled(Files.readString(configPath));
            if (setting.isEmpty()) {
                LOGGER.warn("Could not find RustPerf's governor setting in config/rustperf.json; avoiding render-distance ownership.");
                return true;
            }
            return setting.get();
        } catch (IOException exception) {
            LOGGER.warn("Could not read config/rustperf.json; avoiding render-distance ownership.", exception);
            return true;
        }
    }

    private static void finishSession() {
        if (!sessionActive) return;
        int restored = 0;
        for (AdaptiveOption<?> option : adaptiveOptions) {
            if (option.restoreBaseline()) restored++;
        }
        LOGGER.info("Automatic FPS tuning stopped; restored {} unchanged settings.", restored);
        adaptiveOptions = List.of();
        entityShadowCullDistance = 0;
        entityRenderCullDistance = 0;
        blockEntityRenderCullDistance = 0;
        particleRenderCullDistance = 0;
        sessionActive = false;
        ticksSinceSample = 0;
        lowFpsSamples = 0;
        recoverySamples = 0;
        lastTargetFps = 0;
    }

    private static int reduceEnabledOptions() {
        int changed = 0;
        for (AdaptiveOption<?> option : adaptiveOptions) {
            if (option.reduceQuality()) changed++;
        }
        changed += reduceEntityShadowDistance();
        changed += reduceEntityRenderDistance();
        changed += reduceBlockEntityRenderDistance();
        changed += reduceParticleRenderDistance();
        return changed;
    }

    private static int recoverEnabledOptions() {
        int changed = 0;
        for (AdaptiveOption<?> option : adaptiveOptions) {
            if (option.recoverQuality()) changed++;
        }
        changed += recoverEntityShadowDistance();
        changed += recoverEntityRenderDistance();
        changed += recoverBlockEntityRenderDistance();
        changed += recoverParticleRenderDistance();
        return changed;
    }

    private static int reduceEntityShadowDistance() {
        if (!config.optimizeEntityShadowDistance()) return 0;
        int next = EntityShadowDistancePolicy.reduce(entityShadowCullDistance,
                config.minEntityShadowDistance(), config.entityShadowDistanceStep());
        if (next == entityShadowCullDistance) return 0;
        entityShadowCullDistance = next;
        return 1;
    }

    private static int recoverEntityShadowDistance() {
        if (!config.optimizeEntityShadowDistance()) return 0;
        int next = EntityShadowDistancePolicy.recover(entityShadowCullDistance,
                config.entityShadowDistanceStep());
        if (next == entityShadowCullDistance) return 0;
        entityShadowCullDistance = next;
        return 1;
    }

    private static int reduceEntityRenderDistance() {
        if (!config.optimizeEntityRenderDistance()) return 0;
        int next = EntityRenderDistancePolicy.reduce(entityRenderCullDistance,
                config.minEntityRenderDistance(), config.entityRenderDistanceStep());
        if (next == entityRenderCullDistance) return 0;
        entityRenderCullDistance = next;
        return 1;
    }

    private static int recoverEntityRenderDistance() {
        if (!config.optimizeEntityRenderDistance()) return 0;
        int next = EntityRenderDistancePolicy.recover(entityRenderCullDistance,
                config.entityRenderDistanceStep());
        if (next == entityRenderCullDistance) return 0;
        entityRenderCullDistance = next;
        return 1;
    }

    private static int reduceBlockEntityRenderDistance() {
        if (!config.optimizeBlockEntityRenderDistance()) return 0;
        int next = BlockEntityRenderDistancePolicy.reduce(blockEntityRenderCullDistance,
                config.minBlockEntityRenderDistance(), config.blockEntityRenderDistanceStep());
        if (next == blockEntityRenderCullDistance) return 0;
        blockEntityRenderCullDistance = next;
        return 1;
    }

    private static int recoverBlockEntityRenderDistance() {
        if (!config.optimizeBlockEntityRenderDistance()) return 0;
        int next = BlockEntityRenderDistancePolicy.recover(blockEntityRenderCullDistance,
                config.blockEntityRenderDistanceStep());
        if (next == blockEntityRenderCullDistance) return 0;
        blockEntityRenderCullDistance = next;
        return 1;
    }

    private static int reduceParticleRenderDistance() {
        if (!config.optimizeParticleRenderDistance()) return 0;
        int next = ParticleRenderDistancePolicy.reduce(particleRenderCullDistance,
                config.minParticleRenderDistance(), config.particleRenderDistanceStep());
        if (next == particleRenderCullDistance) return 0;
        particleRenderCullDistance = next;
        return 1;
    }

    private static int recoverParticleRenderDistance() {
        if (!config.optimizeParticleRenderDistance()) return 0;
        int next = ParticleRenderDistancePolicy.recover(particleRenderCullDistance,
                config.particleRenderDistanceStep());
        if (next == particleRenderCullDistance) return 0;
        particleRenderCullDistance = next;
        return 1;
    }

    public static int entityShadowCullDistance() {
        return entityShadowCullDistance;
    }

    public static int entityRenderCullDistance() {
        return entityRenderCullDistance;
    }

    public static int blockEntityRenderCullDistance() {
        return blockEntityRenderCullDistance;
    }

    public static int particleRenderCullDistance() {
        return particleRenderCullDistance;
    }

    static FrameSentryConfig configurationCopy() {
        return config == null ? FrameSentryConfig.defaults() : config.copy();
    }

    static void applyConfiguration(FrameSentryConfig replacement) throws IOException {
        replacement.save();
        if (sessionActive) finishSession();
        config = replacement;
        LOGGER.info("FrameSentry settings saved and applied.");
    }

    private static FpsTargetPolicy.Target currentTarget(MinecraftClient client) {
        int refreshRate = client.getWindow().getRefreshRate();
        return FpsTargetPolicy.resolve(
                config.targetFps(),
                client.options.getEnableVsync().getValue(),
                refreshRate,
                client.options.getMaxFps().getValue(),
                config.autoHeadroomPercent()
        );
    }

    private static AdaptiveOption<Integer> integerOption(SimpleOption<Integer> option, boolean enabled, int minimum) {
        return new AdaptiveOption<>(option, enabled,
                (current, baseline) -> QualityStepPolicy.reduceInteger(current, minimum),
                QualityStepPolicy::recoverInteger);
    }

    private static AdaptiveOption<Double> entityDistanceOption(SimpleOption<Double> option, boolean enabled) {
        double minimum = config.minEntityDistance();
        double step = config.entityDistanceStep();
        return new AdaptiveOption<>(option, enabled,
                (current, baseline) -> QualityStepPolicy.reduceDecimal(current, minimum, step),
                (current, baseline) -> QualityStepPolicy.recoverDecimal(current, baseline, step));
    }

    private static AdaptiveOption<Boolean> booleanOption(SimpleOption<Boolean> option, boolean enabled) {
        return new AdaptiveOption<>(option, enabled,
                (current, baseline) -> false,
                (current, baseline) -> baseline);
    }

    private static <T> AdaptiveOption<T> enumOption(SimpleOption<T> option, boolean enabled, T[] lowToHigh) {
        return new AdaptiveOption<>(option, enabled,
                (current, baseline) -> atLevel(current, lowToHigh, QualityStepPolicy::reduceLevel),
                (current, baseline) -> {
                    int currentLevel = levelOf(current, lowToHigh);
                    int baselineLevel = levelOf(baseline, lowToHigh);
                    int nextLevel = QualityStepPolicy.recoverLevel(currentLevel, baselineLevel);
                    return currentLevel >= 0 && nextLevel < lowToHigh.length ? lowToHigh[nextLevel] : current;
                });
    }

    private static <T> T atLevel(T value, T[] levels, IntUnaryOperator step) {
        int level = levelOf(value, levels);
        int next = level < 0 ? level : step.applyAsInt(level);
        return level < 0 || next < 0 || next >= levels.length ? value : levels[next];
    }

    private static <T> int levelOf(T value, T[] levels) {
        for (int i = 0; i < levels.length; i++) {
            if (levels[i] == value) return i;
        }
        return -1;
    }

    private static void loadConfig() {
        try {
            config = FrameSentryConfig.load();
        } catch (IOException exception) {
            if (config == null) config = FrameSentryConfig.defaults();
            LOGGER.error("Could not load FrameSentry config; using safe defaults.", exception);
        }
    }
}
