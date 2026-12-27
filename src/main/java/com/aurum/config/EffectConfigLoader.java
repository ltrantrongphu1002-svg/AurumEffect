package com.aurum.config;

import java.util.Map;
import java.util.HashMap;
import org.bukkit.configuration.ConfigurationSection;
import java.util.function.Consumer;

/** Reads primitive values from a flattened config map and rejects invalid values safely. */
public final class EffectConfigLoader {
    private EffectConfigLoader() {}

    public static EffectConfig from(ConfigurationSection section, Consumer<String> warning) {
        Map<String, Object> values = new HashMap<>();
        for (String key : new String[] {
                "effects.wings.enabled", "effects.trail.enabled",
                "effects.wings.interval-ticks", "effects.wings.max-particles-per-player",
                "effects.visibility-distance", "effects.wings.size", "effects.wings.feather-density",
                "effects.wings.idle-flap-speed", "effects.wings.run-flap-speed",
                "effects.wings.self-view-density", "effects.trail.cooldown-ticks",
                "colors.overworld.base", "colors.overworld.highlight",
                "colors.nether.base", "colors.nether.highlight", "colors.nether.ember"
        }) {
            values.put(key, section.get(key));
        }
        return from(values, warning);
    }

    public static EffectConfig from(Map<String, ?> values, Consumer<String> warning) {
        EffectConfig d = EffectConfig.defaults();
        return new EffectConfig(
                bool(values, "effects.wings.enabled", d.wingsEnabled(), warning),
                bool(values, "effects.trail.enabled", d.trailEnabled(), warning),
                integer(values, "effects.wings.interval-ticks", d.updateIntervalTicks(), 1, 20, warning),
                integer(values, "effects.wings.max-particles-per-player", d.maxParticlesPerPlayer(), 8, 100, warning),
                decimal(values, "effects.visibility-distance", d.viewDistance(), 8, 96, warning),
                decimal(values, "effects.wings.size", d.wingScale(), 0.5, 1.8, warning),
                decimal(values, "effects.wings.feather-density", d.featherDensity(), 0.35, 1.5, warning),
                decimal(values, "effects.wings.idle-flap-speed", d.idleFlapSpeed(), 0.01, 0.2, warning),
                decimal(values, "effects.wings.run-flap-speed", d.runFlapSpeed(), 0.05, 0.4, warning),
                decimal(values, "effects.wings.self-view-density", d.selfWingDensity(), 0.0, 1.0, warning),
                integer(values, "effects.trail.cooldown-ticks", d.trailCooldownTicks(), 2, 30, warning),
                color(values, "colors.overworld.base", d.overworldBase(), warning),
                color(values, "colors.overworld.highlight", d.overworldHighlight(), warning),
                color(values, "colors.nether.base", d.netherBase(), warning),
                color(values, "colors.nether.highlight", d.netherHighlight(), warning),
                color(values, "colors.nether.ember", d.netherEmber(), warning)
        );
    }

    private static boolean bool(Map<String, ?> values, String key, boolean fallback,
                                Consumer<String> warning) {
        Object value = values.get(key);
        if (value == null) return fallback;
        if (value instanceof Boolean result) return result;
        warning.accept("Invalid " + key + "; using default " + fallback + ".");
        return fallback;
    }

    private static int integer(Map<String, ?> values, String key, int fallback,
                               int min, int max, Consumer<String> warning) {
        Object value = values.get(key);
        if (value == null) return fallback;
        if (value instanceof Number number) {
            double raw = number.doubleValue();
            int parsed = number.intValue();
            if (Double.isFinite(raw) && raw == parsed && parsed >= min && parsed <= max) return parsed;
        }
        warning.accept("Invalid " + key + "; expected an integer from " + min + " to " + max
                + ", using default " + fallback + ".");
        return fallback;
    }

    private static double decimal(Map<String, ?> values, String key, double fallback,
                                  double min, double max, Consumer<String> warning) {
        Object value = values.get(key);
        if (value == null) return fallback;
        if (value instanceof Number number) {
            double parsed = number.doubleValue();
            if (Double.isFinite(parsed) && parsed >= min && parsed <= max) return parsed;
        }
        warning.accept("Invalid " + key + "; expected a number from " + min + " to " + max
                + ", using default " + fallback + ".");
        return fallback;
    }

    private static EffectConfig.Rgb color(Map<String, ?> values, String key,
                                          EffectConfig.Rgb fallback, Consumer<String> warning) {
        Object value = values.get(key);
        if (value == null) return fallback;
        if (value instanceof String text && text.matches("#?[0-9a-fA-F]{6}")) {
            String hex = text.startsWith("#") ? text.substring(1) : text;
            int rgb = Integer.parseInt(hex, 16);
            return new EffectConfig.Rgb((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255);
        }
        warning.accept("Invalid " + key + "; expected a six-digit hex color, using default.");
        return fallback;
    }
}
