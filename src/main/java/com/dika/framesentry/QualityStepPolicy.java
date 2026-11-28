package com.dika.framesentry;

/** Deterministic one-step quality changes used by the automatic FPS tuning controller. */
public final class QualityStepPolicy {
    private QualityStepPolicy() {
    }

    public static int reduceInteger(int current, int minimum) {
        return current <= minimum ? current : Math.max(minimum, current - 1);
    }

    public static int recoverInteger(int current, int baseline) {
        return current < baseline ? Math.min(baseline, current + 1) : current;
    }

    public static double reduceDecimal(double current, double minimum, double step) {
        return current <= minimum ? current : round(Math.max(minimum, current - step));
    }

    public static double recoverDecimal(double current, double baseline, double step) {
        return current < baseline ? round(Math.min(baseline, current + step)) : current;
    }

    public static int reduceLevel(int currentLevel) {
        return currentLevel > 0 ? currentLevel - 1 : currentLevel;
    }

    public static int recoverLevel(int currentLevel, int baselineLevel) {
        return currentLevel >= 0 && currentLevel < baselineLevel ? currentLevel + 1 : currentLevel;
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
