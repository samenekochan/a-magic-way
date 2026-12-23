package com.github.samenekochan.amagicway.mixin;

import com.github.samenekochan.amagicway.spell.MagicFreeze;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.Gui;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gui.HeartType.class)
abstract class FreezeHeartMixin {
    @ModifyExpressionValue(method = "forPlayer", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/player/Player;isFullyFrozen()Z"))
    private static boolean amw$frozenHearts(boolean vanilla, Player player) {
        return vanilla || MagicFreeze.amount(player, 0) > 0;
    }
}
