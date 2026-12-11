package com.github.samenekochan.amagicway.soul;

// #anchor Soul : Numeric Rules
public final class SoulMath {
    private SoulMath() {
    }

    public static double clamp(double soul, double capacity) {
        double maximum = Double.isFinite(capacity) ? Math.max(0.0, capacity) : 0.0;
        return Double.isNaN(soul) ? 0.0 : Math.clamp(soul, 0.0, maximum);
    }

    public static double regenerationPerSecond(int interval, double bonus) {
        if (interval == 0 || interval < -1) {
            return 0.0;
        }
        double base = interval == -1 ? 5.0 : 20.0 / interval;
        return Math.max(0.0, base + (Double.isFinite(bonus) ? bonus : 0.0));
    }

    public static double regenerate(double soul, double capacity, int interval, double bonus) {
        return clamp(clamp(soul, capacity) + regenerationPerSecond(interval, bonus) / 20.0, capacity);
    }

    public static boolean canConsume(double soul, double cost) {
        return Double.isFinite(cost) && cost >= 0.0 && Double.isFinite(soul) && soul >= cost;
    }
}
