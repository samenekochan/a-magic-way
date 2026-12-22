package com.github.samenekochan.amagicway.mixin;

import com.github.samenekochan.amagicway.spell.MagicFreeze;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
abstract class SnowflakeShakeMixin {
    @Inject(method = "setupRotations", at = @At("HEAD"))
    private void amw$shiver(LivingEntity entity, PoseStack pose, float age, float yaw, float partialTick,
            float scale, CallbackInfo info) {
        float amount = MagicFreeze.amount(entity, partialTick);
        if (amount <= 0 || entity.isFullyFrozen())
            return;
        float amplitude = 4 * amount * (1 - amount);

        // Keep all passes for this model on the same angle without consuming gameplay RNG.
        int seed = net.minecraft.util.Mth.murmurHash3Mixer(entity.tickCount + 31 * entity.getId());
        pose.mulPose(Axis.YP.rotationDegrees(amplitude * (Math.floorMod(seed, 5) - 2)));
    }
}
