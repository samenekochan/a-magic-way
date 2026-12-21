package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import com.github.samenekochan.amagicway.registry.ModEntities;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
public final class FreezeInput {
    private static boolean frozen() {
        var player = Minecraft.getInstance().player;
        if (player == null || !player.isAlive() || player.isSpectator())
            return false;
        int id = player.getData(ModAttachments.FROZEN_BY);
        var shell = id == 0 ? null : player.level().getEntity(id);
        return shell != null && shell.isAlive() && shell.getType() == ModEntities.FREEZE_EFFECT.get();
    }

    @SubscribeEvent
    public static void move(MovementInputUpdateEvent event) {
        if (!frozen())
            return;
        var input = event.getInput();
        input.leftImpulse = input.forwardImpulse = 0;
        input.up = input.down = input.left = input.right = input.jumping = input.shiftKeyDown = false;
    }

    @SubscribeEvent
    public static void turn(CalculatePlayerTurnEvent event) {
        if (frozen()) {
            // MouseHandler scales deltas by (sensitivity * .6F + .2F) cubed.
            event.setMouseSensitivity(-.2F / (double) .6F);
            event.setCinematicCameraEnabled(false);
        }
    }
}
