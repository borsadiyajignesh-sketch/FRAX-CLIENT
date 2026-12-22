package com.jigneshgaming.frax.platform;

public interface GameOptions {
    /** Current value, or {@code NaN} when this Minecraft version lacks the option. */
    double get(Option option);

    /** Applies a value; ignored when the version lacks the option. */
    void set(Option option, double value);

    void save();
}
