package com.dika.framesentry;

/** Adaptive render-only distance gate for non-essential mob rendering. */
public final class EntityRenderDistancePolicy {
    public static final int VANILLA_REFERENCE_DISTANCE = 64;

    private EntityRenderDistancePolicy() {
    }

    /** A zero current distance means the adaptive gate is not active yet. */
    public static int reduce(int currentDistance, int minimumDistance, int step) {
        int current = currentDistance <= 0
                ? VANILLA_REFERENCE_DISTANCE
                : Math.min(VANILLA_REFERENCE_DISTANCE, currentDistance);
        int minimum = Math.max(1, Math.min(VANILLA_REFERENCE_DISTANCE, minimumDistance));
        int reduction = Math.max(1, step);
        int next = Math.max(minimum, current - reduction);
        return next >= VANILLA_REFERENCE_DISTANCE ? 0 : next;
    }

    /** Returns zero once the policy has recovered to the unmodified vanilla path. */
    public static int recover(int currentDistance, int step) {
        if (currentDistance <= 0) {
            return 0;
        }
        int recovery = Math.max(1, step);
        int next = Math.min(VANILLA_REFERENCE_DISTANCE, currentDistance + recovery);
        return next >= VANILLA_REFERENCE_DISTANCE ? 0 : next;
    }

    public static boolean shouldCull(double squaredDistance, int maximumDistance) {
        return maximumDistance > 0
                && squaredDistance > (double) maximumDistance * maximumDistance;
    }
}
