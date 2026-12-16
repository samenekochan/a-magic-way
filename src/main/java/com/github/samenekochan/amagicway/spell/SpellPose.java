package com.github.samenekochan.amagicway.spell;

import com.github.samenekochan.amagicway.registry.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

public enum SpellPose {
    NONE, PULL, RISE;

    static SpellPose forSpell(AdvancedSpell spell) {
        return switch (spell) {
            case BLOOD_DRAIN, PROVOKE -> RISE;
            case BURNING_WALL, DRAGON_BREATH, FIRE_BREATH, MACHINE_GUN_ARROW, AIR_VORTEX,
                LIGHT_BEAM, WIND_WHIRL, BURNING_SLASH -> PULL;
            default -> NONE;
        };
    }

    // Use the sign to distinguish hands. Zero always clears both.
    void sync(ServerPlayer player, InteractionHand hand) {
        int pose = hand == InteractionHand.MAIN_HAND ? ordinal() : -ordinal();
        if (player.getData(ModAttachments.SPELL_POSE) != pose)
            player.setData(ModAttachments.SPELL_POSE, pose);
    }

    public static SpellPose read(int value, InteractionHand hand) {
        int pose = hand == InteractionHand.MAIN_HAND ? value : -value;
        return pose == PULL.ordinal() ? PULL : pose == RISE.ordinal() ? RISE : NONE;
    }
}
