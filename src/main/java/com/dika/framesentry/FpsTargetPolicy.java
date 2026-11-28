package com.dika.framesentry;

/** Resolves a manual target or the highest automatic target supported by active runtime limits. */
public final class FpsTargetPolicy {
    private static final int MINECRAFT_UNLIMITED_FPS = 260;

    private FpsTargetPolicy() {
    }

    public static Target resolve(int configuredTarget, boolean vsync, int refreshRate,
                                 int maxFps, int headroomPercent) {
        if (configuredTarget > 0) {
            return new Target(configuredTarget, configuredTarget);
        }
        int ceiling = automaticCeiling(vsync, refreshRate, maxFps);
        if (ceiling <= 0) {
            return new Target(0, 0);
        }
        int headroom = Math.max(0, Math.min(50, headroomPercent));
        int target = Math.max(1, (int) Math.floor(ceiling * (100 - headroom) / 100.0));
        return new Target(target, ceiling);
    }

    private static int automaticCeiling(boolean vsync, int refreshRate, int maxFps) {
        int displayLimit = Math.max(0, refreshRate);
        int gameLimit = maxFps > 0 && maxFps < MINECRAFT_UNLIMITED_FPS ? maxFps : 0;

        if (vsync) {
            if (displayLimit > 0 && gameLimit > 0) return Math.min(displayLimit, gameLimit);
            return displayLimit > 0 ? displayLimit : gameLimit;
        }
        if (gameLimit > 0) return gameLimit;
        return displayLimit;
    }

    public record Target(int targetFps, int recoveryFps) {
        public boolean isAvailable() {
            return targetFps > 0 && recoveryFps >= targetFps;
        }
    }
}
