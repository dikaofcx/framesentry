package com.dika.framesentry;

/** Pure Java implementation of the adaptive render-distance policy. */
public final class RenderDistancePolicy {
    private RenderDistancePolicy() {
    }

    public static int nextDistance(int current, int min, int max, int fps, int lowFps, int recoveryFps) {
        int lower = Math.max(1, min);
        int upper = Math.max(lower, max);
        int clamped = Math.max(lower, Math.min(current, upper));
        if (fps > 0 && fps < lowFps) {
            return Math.max(lower, clamped - 2);
        }
        if (fps >= recoveryFps) {
            return Math.min(upper, clamped == Integer.MAX_VALUE ? Integer.MAX_VALUE : clamped + 1);
        }
        return clamped;
    }
}
