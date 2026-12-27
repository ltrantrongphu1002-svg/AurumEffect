package com.aurum.config;

/** Immutable, validated runtime settings. */
public record EffectConfig(
        boolean wingsEnabled,
        boolean trailEnabled,
        int updateIntervalTicks,
        int maxParticlesPerPlayer,
        double viewDistance,
        double wingScale,
        double featherDensity,
        double idleFlapSpeed,
        double runFlapSpeed,
        double selfWingDensity,
        int trailCooldownTicks,
        Rgb overworldBase,
        Rgb overworldHighlight,
        Rgb netherBase,
        Rgb netherHighlight,
        Rgb netherEmber
) {
    public record Rgb(int red, int green, int blue) {
        public Rgb {
            if (red < 0 || red > 255 || green < 0 || green > 255
                    || blue < 0 || blue > 255) {
                throw new IllegalArgumentException("RGB components must be within 0..255");
            }
        }
    }

    public static EffectConfig defaults() {
        return new EffectConfig(true, true, 3, 42, 32.0, 1.0, 1.0,
                0.075, 0.19, 0.28, 6,
                new Rgb(235, 245, 255), new Rgb(255, 202, 92),
                new Rgb(112, 18, 28), new Rgb(255, 105, 35),
                new Rgb(83, 220, 255));
    }
}
