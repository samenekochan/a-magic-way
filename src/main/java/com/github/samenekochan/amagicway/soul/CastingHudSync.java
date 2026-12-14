package com.github.samenekochan.amagicway.soul;

import java.util.Objects;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import net.minecraft.server.level.ServerPlayer;

// #anchor Network : Owner-Only Casting Snapshots
/**
 * The spell system publishes its server state here each tick. NeoForge handles
 * transport through the existing owner-only attachment; unchanged snapshots do
 * not request another synchronization. This class never advances a timer.
 */
public final class CastingHudSync {
    private CastingHudSync() {
    }

    @SuppressWarnings("null") // The attachment is registered before a player exists.
    public static boolean publish(ServerPlayer player, CastingHudState state) {
        Objects.requireNonNull(state);
        if (state.equals(player.getData(ModAttachments.CASTING_HUD)))
            return false;
        player.setData(ModAttachments.CASTING_HUD, state);
        return true;
    }

    public static void clear(ServerPlayer player) {
        publish(player, CastingHudState.IDLE);
    }
}
