package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.CastingWeaponUse;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

// #anchor Client : Casting Item-Use Movement
@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
public final class CastingMovement {
    private static final float VANILLA_USE_MULTIPLIER = 0.2F;

    private CastingMovement() {
    }

    @SubscribeEvent
    public static void input(MovementInputUpdateEvent event) {
        var player = event.getEntity();
        if (!player.isUsingItem() || player.isPassenger() || !CastingWeaponUse.canUse(player.getUseItem()))
            return;
        // NeoForge posts this event immediately BEFORE LocalPlayer applies 0.2.
        // Compensate for that factor so the final input is exactly the component
        // multiplier, including 1.0 while waiting for server approval/cooldown.
        float correction = (float) CastingWeaponUse.movementMultiplier(player) / VANILLA_USE_MULTIPLIER;
        var input = event.getInput();
        input.forwardImpulse *= correction;
        input.leftImpulse *= correction;
    }
}
