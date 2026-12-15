package com.github.samenekochan.amagicway.mixin;

import com.github.samenekochan.amagicway.item.CastingWeaponUse;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import com.github.samenekochan.amagicway.soul.CastingHudState;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// #anchor HUD : Shared casting cooldown on the actual weapon stacks
@Mixin(GuiGraphics.class)
abstract class CastingCooldownMixin {
    // Vanilla ItemCooldowns is keyed by Item. Keep use input available and check each stack's component.
    @ModifyExpressionValue(
        method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemCooldowns;getCooldownPercent(Lnet/minecraft/world/item/Item;F)F"))
    private float amw$castingCooldown(float vanilla, @Local(argsOnly = true) ItemStack stack) {
        var player = Minecraft.getInstance().player;
        if (player == null || !CastingWeaponUse.canUse(stack))
            return vanilla;
        var state = player.getData(ModAttachments.CASTING_HUD);
        return state.phase() == CastingHudState.Phase.COOLDOWN
            ? Math.max(vanilla, (float) (1 - state.progress())) : vanilla;
    }
}
