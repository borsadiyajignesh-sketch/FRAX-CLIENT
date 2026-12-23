package com.jigneshgaming.frax.platform;

import java.util.Map;

public interface GameOptions {
    /** Current value, or {@code NaN} when this Minecraft version lacks the option. */
    double get(Option option);

    /** Applies a value; ignored when the version lacks the option. */
    void set(Option option, double value);

    void save();

    /**
     * Sets several options. Graphics goes first because newer versions apply a
     * whole preset when it changes, which would overwrite the other values.
     */
    default void setAll(Map<Option, Double> values) {
        Double graphics = values.get(Option.GRAPHICS);
        if (graphics != null) {
            set(Option.GRAPHICS, graphics);
        }
        values.forEach((option, value) -> {
            if (option != Option.GRAPHICS) {
                set(option, value);
            }
        });
    }
}
