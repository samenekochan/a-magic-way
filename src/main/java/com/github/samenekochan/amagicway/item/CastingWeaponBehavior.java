package com.github.samenekochan.amagicway.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

// #anchor Data : Casting Weapon Use Properties
/**
 * Original weapon use settings. The server applies cooldown after a successful
 * cast. Movement applies through vanilla item-use input slowdown after the
 * server accepts charging.
 *
 * @param cooldownTicks      cooldown after releasing a spell, in game ticks (20
 *                           ticks per second)
 * @param movementMultiplier movement speed factor while using the weapon; 1.0
 *                           is normal speed
 */
public record CastingWeaponBehavior(int cooldownTicks, double movementMultiplier) {
    public static final CastingWeaponBehavior DEFAULT = new CastingWeaponBehavior(0, 0.2);

    public boolean hasValidMovementMultiplier() {
        return Double.isFinite(movementMultiplier) && movementMultiplier >= 0 && movementMultiplier <= 1;
    }

    @SuppressWarnings("null") // Required codec fields supply non-null values to record getters and
                              // constructor.
    public static final Codec<CastingWeaponBehavior> CODEC = RecordCodecBuilder
        .create(
            instance -> instance
                .group(
                    Codec.intRange(0, 12000).fieldOf("cooldownTicks").forGetter(CastingWeaponBehavior::cooldownTicks),
                    Codec.doubleRange(0.0, 1.0).fieldOf("movementMultiplier")
                        .forGetter(CastingWeaponBehavior::movementMultiplier))
                .apply(instance, CastingWeaponBehavior::new));
}
