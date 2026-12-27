package com.aurum.config;

/** Controls how much of the wearer's own wing effect is sent back to them. */
public enum SelfWingMode {
    FULL(1.0),
    REDUCED(0.28),
    HIDDEN(0.0);

    private final double density;

    SelfWingMode(double density) {
        this.density = density;
    }

    public double density(double configuredDensity) {
        return this == REDUCED ? configuredDensity : density;
    }

    public SelfWingMode next() {
        return switch (this) {
            case FULL -> REDUCED;
            case REDUCED -> HIDDEN;
            case HIDDEN -> FULL;
        };
    }

    public static SelfWingMode parse(String value) {
        if (value == null) return REDUCED;
        try {
            return valueOf(value.trim().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return REDUCED;
        }
    }
}
