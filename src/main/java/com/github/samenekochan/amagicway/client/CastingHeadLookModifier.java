package com.github.samenekochan.amagicway.client;

import com.zigythebird.playeranimcore.animation.layered.modifier.AbstractModifier;
import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

// #anchor Client : Casting Head Direction
public final class CastingHeadLookModifier extends AbstractModifier {
    private final AbstractClientPlayer player;
    private float bodyToLookYaw;

    public CastingHeadLookModifier(AbstractClientPlayer player) {
        this.player = player;
    }

    @Override
    public void setupAnim(AnimationData state) {
        float partialTick = state.getPartialTick();
        float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
        float headYaw = Mth.rotLerp(partialTick, player.yHeadRotO, player.yHeadRot);
        bodyToLookYaw = Mth.wrapDegrees(headYaw - bodyYaw) * Mth.DEG_TO_RAD;
        super.setupAnim(state);
    }

    @Override
    public PlayerAnimBone get3DTransform(@NotNull PlayerAnimBone bone) {
        PlayerAnimBone transformed = super.get3DTransform(bone);
        if ("body".equals(transformed.getName())) {
            // Align the animation's starting orientation with the player's look direction.
            // Apply this after mirroring: the look direction itself must not be mirrored.
            transformed.rotY += bodyToLookYaw;
        } else if ("head".equals(transformed.getName())) {
            PlayerAnimBone body = super.get3DTransform(new PlayerAnimBone("body"));
            // The model is flipped on X/Y after PAL applies its whole-body rotation.
            // Subtract the total body offset to preserve vanilla world-space head direction.
            transformed.rotY -= body.rotY + bodyToLookYaw;
        }
        return transformed;
    }
}
