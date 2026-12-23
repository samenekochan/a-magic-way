package com.github.samenekochan.amagicway.mixin;

import com.github.samenekochan.amagicway.client.SpellMarkers;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class SpellMarkerMixin {
    @Inject(method = "setLevel", at = @At("HEAD"))
    private void amw$clearMarkers(CallbackInfo info) {
        SpellMarkers.clear();
    }
}
