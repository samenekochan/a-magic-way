package com.github.samenekochan.amagicway.mixin;

import com.github.samenekochan.amagicway.item.CastingWeaponUse;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import com.github.samenekochan.amagicway.soul.CastingHudState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
abstract class CastingItemUseMixin {
    // A queued use still consumes the click. Keep vanilla from resetting the hand height for it.
    @Inject(method = "itemUsed", at = @At("HEAD"), cancellable = true)
    private void amw$skipQueuedUseAnimation(InteractionHand hand, CallbackInfo callback) {
        var player = Minecraft.getInstance().player;
        if (player != null && player.isUsingItem() && player.getUsedItemHand() == hand
                && CastingWeaponUse.canUse(player.getUseItem())
                && player.getData(ModAttachments.CASTING_HUD).phase() == CastingHudState.Phase.COOLDOWN)
            callback.cancel();
    }
}
