package com.dika.framesentry;

/** Resolves the performance target from an explicit target or the game's active frame cap. */
public final class FpsTargetPolicy {
    private FpsTargetPolicy() {
    }

    public static Target resolve(int configuredTarget, boolean vsync, int refreshRate,
                                 int maxFps, int headroomPercent) {
        if (configuredTarget > 0) {
            return new Target(configuredTarget, configuredTarget);
        }
        int ceiling = vsync && refreshRate > 0 ? refreshRate : maxFps;
        if (ceiling <= 0) {
            return new Target(0, 0);
        }
        int headroom = Math.max(0, Math.min(50, headroomPercent));
        int target = Math.max(1, (int) Math.floor(ceiling * (100 - headroom) / 100.0));
        return new Target(target, ceiling);
    }

    public record Target(int targetFps, int recoveryFps) {
        public boolean isAvailable() {
            return targetFps > 0 && recoveryFps >= targetFps;
        }
    }
}
