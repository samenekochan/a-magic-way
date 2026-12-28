package com.github.samenekochan.amagicway.spell;

import java.util.Locale;
import net.minecraft.world.phys.Vec3;

// A single server cue creates a local emitter. Directional effects encode the ray in the
// vanilla count-zero particle packet, which preserves all three velocity components.
public enum SpellEffect {
    TENTACLE_SHADOW, BLAZING_TRAIL, FIRE_SPREAD_MAGIC_EFFECT, LIGHT_EFFECT,
    SMOKE_ASH, MAGIC_SWIRL, POTION_EFFECT, ENTANGLED, WATER_FOUNTAIN,
    FIRE_LAND_CIRCLE, FIRE_DRIP_EFFECT, LIGHT_BEAM_EFFECT, BLAST_FORCE_EFFECT, FROSTBITE,
    LIGHT_MAGIC_CAST_IMPACT, SPREADING_PARTICLE, PROVOKE_CIRCLE, AREA_BOX, BURNING_ZONE, HEALING_LINK,
    AREA_CIRCLE_BLAST, LIGHTNING_CAST_IMPACT, WIND_CIRCLE_EFFECT, FIREBALL_EFFECT,
    FIRE_BREATH_EFFECT, FLOOR_SMOKE, DRAGON_BREATH_CLOUD, DRAGON_BREATH_TRAIL,
    BRIDGE_BOX, LAVA_BOX, WALL_BOX, UNDEAD_BOX, CAST_INLINE_GUIDE;

    String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    void spawn(SpellCast cast, Vec3 point) {
        spawn(cast, point, Vec3.ZERO);
    }

    void spawn(SpellCast cast, Vec3 point, Vec3 data) {
        cast.level.sendParticles(CastingParticles.EFFECTS.get(this).get(), point.x, point.y, point.z,
            0, data.x, data.y, data.z, 1);
    }
}
