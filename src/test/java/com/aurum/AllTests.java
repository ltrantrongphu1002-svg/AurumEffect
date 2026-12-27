package com.aurum;

import com.aurum.config.EffectConfigLoaderTest;

/** Small zero-dependency test runner so the project does not need a test library. */
public final class AllTests {
    private AllTests() {}

    public static void main(String[] args) {
        EffectConfigLoaderTest.run();
        System.out.println("AurumEffects unit tests passed.");
    }
}
