package com.dika.framesentry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Properties;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ModCompatibilityTest {
    private static final ModCompatibility.Runtime NO_RUSTPERF =
            new ModCompatibility.Runtime(false, "", Optional.empty());

    @Test
    void noRustPerfLeavesEnabledSettingsToFrameSentryAndExclusiveHooksVanilla() {
        var config = FrameSentryConfig.defaults();
        var snapshot = ModCompatibility.evaluate(config, NO_RUSTPERF);

        assertEquals(ModCompatibility.Owner.FRAME_SENTRY,
                snapshot.owner(ModCompatibility.Domain.RENDER_DISTANCE));
        assertEquals(ModCompatibility.Owner.VANILLA,
                snapshot.owner(ModCompatibility.Domain.CHUNK_MESHING));
    }

    @Test
    void missingLegacyToggleKeysUseTheirEffectiveDefaultsForOwnership() {
        var config = new FrameSentryConfig(new Properties());
        var snapshot = ModCompatibility.evaluate(config, NO_RUSTPERF);

        assertEquals(ModCompatibility.Owner.FRAME_SENTRY,
                snapshot.owner(ModCompatibility.Domain.RENDER_DISTANCE));
        assertEquals(ModCompatibility.Owner.FRAME_SENTRY,
                snapshot.owner(ModCompatibility.Domain.CLOUDS));
        assertEquals(ModCompatibility.Owner.VANILLA,
                snapshot.owner(ModCompatibility.Domain.SIMULATION_DISTANCE));
    }

    @Test
    void legacyRustPerfHonorsGovernorAndYieldsOnlyWhenItIsDisabled() {
        var config = FrameSentryConfig.defaults();

        assertEquals(ModCompatibility.Owner.FRAME_SENTRY,
                ModCompatibility.evaluate(config, runtime("1.10.9", Optional.of(false)))
                        .owner(ModCompatibility.Domain.RENDER_DISTANCE));
        assertEquals(ModCompatibility.Owner.RUST_PERF,
                ModCompatibility.evaluate(config, runtime("1.10.9", Optional.of(true)))
                        .owner(ModCompatibility.Domain.RENDER_DISTANCE));
    }

    @Test
    void disabledFrameSentryDoesNotClaimLegacyRenderDistance() {
        var config = FrameSentryConfig.defaults();
        config.setBoolean("enabled", false);
        assertEquals(ModCompatibility.Owner.VANILLA,
                ModCompatibility.evaluate(config, runtime("1.10.9", Optional.of(false)))
                        .owner(ModCompatibility.Domain.RENDER_DISTANCE));
    }

    @Test
    void legacyMissingOrEmptyConfigIsUnknownAndFrameSentryMustYield() {
        var config = FrameSentryConfig.defaults();
        var snapshot = ModCompatibility.evaluate(config, runtime("1.6.2", Optional.empty()));

        assertEquals(ModCompatibility.Owner.UNKNOWN,
                snapshot.owner(ModCompatibility.Domain.RENDER_DISTANCE));
        assertEquals("framesentry.compat.summary.unknown", snapshot.summaryKey());
    }

    @Test
    void modernRustPerfUsesPerSettingHandoffRegardlessOfLegacyGovernorFile() {
        var config = FrameSentryConfig.defaults();
        for (Optional<Boolean> governor : List.of(
                Optional.<Boolean>empty(), Optional.of(true), Optional.of(false))) {
            var snapshot = ModCompatibility.evaluate(config, runtime("1.11.0", governor));
            assertEquals(ModCompatibility.Owner.FRAME_SENTRY,
                    snapshot.owner(ModCompatibility.Domain.RENDER_DISTANCE));
            assertEquals(ModCompatibility.Owner.FRAME_SENTRY,
                    snapshot.owner(ModCompatibility.Domain.CLOUDS));
            assertEquals("framesentry.compat.summary.modern", snapshot.summaryKey());
        }

        config.setBoolean("optimize_render_distance", false);
        assertEquals(ModCompatibility.Owner.RUST_PERF,
                ModCompatibility.evaluate(config, runtime("1.11.0", Optional.empty()))
                        .owner(ModCompatibility.Domain.RENDER_DISTANCE));
    }

    @Test
    void disabledFrameSentryDoesNotClaimDomainsFromModernRustPerf() {
        var config = FrameSentryConfig.defaults();
        config.setBoolean("enabled", false);
        var snapshot = ModCompatibility.evaluate(config, runtime("1.11.2+fabric", Optional.empty()));

        assertEquals(ModCompatibility.Owner.RUST_PERF,
                snapshot.owner(ModCompatibility.Domain.SIMULATION_DISTANCE));
        assertEquals(ModCompatibility.Owner.RUST_PERF,
                snapshot.owner(ModCompatibility.Domain.CLOUDS));
    }

    @Test
    void legacyNonRenderDomainsRemainFrameSentryOwnedWhenEnabled() {
        var config = FrameSentryConfig.defaults();
        config.setBoolean("optimize_simulation_distance", true);
        var snapshot = ModCompatibility.evaluate(config, runtime("1.10.9", Optional.of(false)));

        assertEquals(ModCompatibility.Owner.FRAME_SENTRY,
                snapshot.owner(ModCompatibility.Domain.SIMULATION_DISTANCE));
        assertEquals(ModCompatibility.Owner.FRAME_SENTRY,
                snapshot.owner(ModCompatibility.Domain.CLOUDS));
    }

    @Test
    void rustPerfExclusiveHooksAreNeverAssignedToFrameSentry() {
        var snapshot = ModCompatibility.evaluate(FrameSentryConfig.defaults(), runtime("1.11.0", Optional.empty()));
        assertEquals(ModCompatibility.Owner.RUST_PERF, snapshot.owner(ModCompatibility.Domain.CHUNK_BUILDER));
        assertEquals(ModCompatibility.Owner.RUST_PERF, snapshot.owner(ModCompatibility.Domain.MIPMAP));
        assertEquals(ModCompatibility.Owner.RUST_PERF, snapshot.owner(ModCompatibility.Domain.FPS_CAP));
        assertEquals(ModCompatibility.Owner.RUST_PERF, snapshot.owner(ModCompatibility.Domain.CHUNK_MESHING));
        assertEquals(ModCompatibility.Owner.RUST_PERF, snapshot.owner(ModCompatibility.Domain.ENTITY_FRUSTUM_CULL));
    }

    @Test
    void parsesRustPerfVersionBoundaryAndPrerelease() {
        assertFalse(ModCompatibility.isVersionAtLeast("1.10.9", 1, 11, 0));
        assertFalse(ModCompatibility.isVersionAtLeast("1.11.0-beta.1", 1, 11, 0));
        assertTrue(ModCompatibility.isVersionAtLeast("1.11.0", 1, 11, 0));
        assertTrue(ModCompatibility.isVersionAtLeast("1.11.0+fabric", 1, 11, 0));
        assertTrue(ModCompatibility.isVersionAtLeast("2.0.0", 1, 11, 0));
        assertFalse(ModCompatibility.isVersionAtLeast("development", 1, 11, 0));
    }

    @Test
    void theAdaptiveRenderDistanceConvergesAtTheSafeFloor() {
        int distance = 12;
        while (distance > 8) distance = QualityStepPolicy.reduceInteger(distance, 8);
        assertEquals(8, distance);
        assertEquals(8, QualityStepPolicy.reduceInteger(distance, 8));
    }

    private static ModCompatibility.Runtime runtime(String version, Optional<Boolean> governor) {
        return new ModCompatibility.Runtime(true, version, governor);
    }
}
