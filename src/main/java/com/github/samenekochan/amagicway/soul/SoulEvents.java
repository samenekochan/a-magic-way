package com.github.samenekochan.amagicway.soul;

import com.github.samenekochan.amagicway.AMagicWay;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = AMagicWay.MODID)
public final class SoulEvents {
    private SoulEvents() {
    }

    // #anchor Soul : Regeneration
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SoulService.tick(player);
        }
    }

    // #anchor Soul : Login And Respawn
    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SoulService.set(player, SoulService.current(player));
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SoulService.set(player, SoulService.current(player));
        }
    }
}
