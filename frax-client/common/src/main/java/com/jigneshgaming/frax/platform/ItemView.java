package com.jigneshgaming.frax.platform;

/**
 * Read-only view of an item stack. {@code stack} is the adapter's native object,
 * passed back to {@link Canvas#item}.
 */
public record ItemView(Object stack, String id, String name, int count, int damage, int maxDamage) {
    public boolean damageable() {
        return maxDamage > 0;
    }

    public int remaining() {
        return Math.max(0, maxDamage - damage);
    }
}
