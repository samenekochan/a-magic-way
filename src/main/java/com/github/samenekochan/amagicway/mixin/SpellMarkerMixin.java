package com.github.samenekochan.amagicway.mixin;

import com.github.samenekochan.amagicway.client.SpellMarkers;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
abstract class SpellMarkerMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("RETURN"), cancellable = true)
    private void amw$privateMarker(Entity entity, CallbackInfoReturnable<Boolean> result) {
        if (!result.getReturnValueZ() && SpellMarkers.visible(entity))
            result.setReturnValue(true);
    }

    @Inject(method = "setLevel", at = @At("HEAD"))
    private void amw$clearMarkers(CallbackInfo info) {
        SpellMarkers.clear();
    }
}
