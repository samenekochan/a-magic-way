package com.github.samenekochan.amagicway.mixin;

import com.github.samenekochan.amagicway.spell.MagicFreeze;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;

@Mixin(Gui.class)
abstract class FreezeOverlayMixin {
    @ModifyExpressionValue(method = "renderCameraOverlays", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;getTicksFrozen()I"))
    private int amw$showFrost(int ticks) {
        return ticks == 0 && MagicFreeze.amount(Minecraft.getInstance().player, 0) > 0 ? 1 : ticks;
    }

    @ModifyExpressionValue(method = "renderCameraOverlays", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;getPercentFrozen()F"))
    private float amw$frostOpacity(float vanilla) {
        var mc = Minecraft.getInstance();
        return Math.max(vanilla, MagicFreeze.amount(mc.player, mc.getTimer().getGameTimeDeltaPartialTick(false)));
    }
}
