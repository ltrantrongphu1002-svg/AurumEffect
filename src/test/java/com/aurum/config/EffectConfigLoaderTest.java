package com.aurum.config;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/** Dependency-free config validation tests; run with -ea from the CI workflow. */
public final class EffectConfigLoaderTest {
    private EffectConfigLoaderTest() {}

    public static void run() {
        AtomicInteger warnings = new AtomicInteger();
        Map<String, Object> values = new HashMap<>();
        values.put("effects.wings.interval-ticks", 0);
        values.put("effects.visibility-distance", Double.NaN);
        values.put("colors.overworld.base", "#12GG00");
        EffectConfig config = EffectConfigLoader.from(values, ignored -> warnings.incrementAndGet());

        assert config.updateIntervalTicks() == 3 : "invalid tick interval must use default";
        assert config.viewDistance() == 32.0 : "non-finite distance must use default";
        assert config.overworldBase().equals(new EffectConfig.Rgb(235, 245, 255));
        assert warnings.get() == 3 : "each invalid setting should produce a warning";

        values.clear();
        values.put("effects.wings.interval-ticks", 5);
        values.put("effects.wings.enabled", false);
        values.put("colors.nether.highlight", "FF8800");
        config = EffectConfigLoader.from(values, ignored -> {});
        assert config.updateIntervalTicks() == 5;
        assert !config.wingsEnabled();
        assert config.netherHighlight().equals(new EffectConfig.Rgb(255, 136, 0));
    }
}
