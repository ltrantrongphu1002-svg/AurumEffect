package com.aurum;

import com.aurum.config.EffectConfigLoaderTest;
import com.aurum.effect.WingGeometryTest;

public final class AllTests {
    private AllTests() {}

    public static void main(String[] args) {
        EffectConfigLoaderTest.run();
        WingGeometryTest.run();
        System.out.println("AurumEffects unit tests passed.");
    }
}
