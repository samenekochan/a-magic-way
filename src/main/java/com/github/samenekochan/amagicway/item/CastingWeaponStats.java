package com.github.samenekochan.amagicway.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

// #anchor Data : Casting Weapon Stats
// These values describe a weapon; the casting system applies their effects.
public record CastingWeaponStats(
    double castEfficiency,
    double soulEfficiency,
    boolean fastSwap) {

    // #anchor Codec : Casting Weapon Stats
    @SuppressWarnings("null")
    public static final Codec<CastingWeaponStats> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.DOUBLE.fieldOf("castEfficiency")
            .forGetter(CastingWeaponStats::castEfficiency),
        Codec.DOUBLE.fieldOf("soulEfficiency")
            .forGetter(CastingWeaponStats::soulEfficiency),
        Codec.BOOL.fieldOf("fastSwap")
            .forGetter(CastingWeaponStats::fastSwap))
        .apply(i, CastingWeaponStats::new));
}
