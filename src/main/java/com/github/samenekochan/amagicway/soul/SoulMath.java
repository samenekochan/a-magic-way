package com.github.samenekochan.amagicway.soul;

// #anchor Soul : Numeric Rules
public final class SoulMath {
    private SoulMath() {
    }

    public static double stored(double soul) {
        return Double.isNaN(soul) ? 0.0 : Math.clamp(soul, 0.0, Double.MAX_VALUE);
    }

    public static double regenerationPerSecond(int interval, double bonus) {
        if (interval == 0 || interval < -1) {
            return 0.0;
        }
        double base = interval == -1 ? 5.0 : 20.0 / interval;
        return Math.max(0.0, base + (Double.isFinite(bonus) ? bonus : 0.0));
    }

    public static double regenerate(double soul, double capacity, int interval, double bonus) {
        // Capacity limits regeneration. Equipment changes never discard earned soul.
        double current = stored(soul);
        if (!Double.isFinite(capacity) || current >= capacity)
            return current;
        return Math.min(capacity, current + regenerationPerSecond(interval, bonus) / 20.0);
    }

    public static boolean canConsume(double soul, double cost) {
        return Double.isFinite(cost) && cost >= 0.0 && Double.isFinite(soul) && soul >= cost;
    }
}
