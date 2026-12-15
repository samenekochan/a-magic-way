package com.github.samenekochan.amagicway.spell;

import com.github.samenekochan.amagicway.soul.CastingHudState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** One local render frame. Coordinates are world space, colors are ARGB. Do not retain this context. */
public record SpellPreview(Player player, InteractionHand hand, CastingHudState state, float partialTick, Drawing drawing) {
    public interface Drawing {
        void box(AABB bounds, int argb);
        void line(Vec3 from, Vec3 to, int argb);
    }
}
