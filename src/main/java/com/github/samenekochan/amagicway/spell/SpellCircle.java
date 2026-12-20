package com.github.samenekochan.amagicway.spell;

import java.util.Locale;
import net.minecraft.world.phys.Vec3;

// #anchor Spell visuals : Half-width, lifetime in ticks and ARGB colors from magic_list
public enum SpellCircle {
    SOUL_DEVOUR(10, 200, 0x80544563, 0x804D3D5E),
    DEVINE_JUDGEMENT(16, 500, 0x73E6D60A, 0),
    MUTATION_VINES(4, 100, 0x807DE866, 0),
    TURN_UNDEAD(10, 1200, 0x80CCF5FF, 0x8080DBFF),
    ENCHANCE_VEGETATION(5, 20, 0xCC33B34D, 0),
    ICE_SHARD(5, 300, 0x8080DBFF, 0),
    FANG_BUFFER(8, 300, 0x80E6DBFF, 0x80E6DBFF),
    WARP(4, 100, 0xFF3078D6, 0x8099C4FF),
    WARP_EXIT(1, 100, 0xFF3078D6, 0x8099C4FF);

    public final int radius;
    public final int ticks;
    public final int color;
    public final int overlay;

    SpellCircle(int radius, int ticks, int color, int overlay) {
        this.radius = radius;
        this.ticks = ticks;
        this.color = color;
        this.overlay = overlay;
    }

    String id() {
        return "circle_" + name().toLowerCase(Locale.ROOT);
    }

    void spawn(SpellCast cast, Vec3 point) {
        cast.level.sendParticles(CastingParticles.CIRCLES.get(this).get(), point.x, point.y + .035, point.z,
            1, 0, 0, 0, 0);
    }
}
