package com.github.samenekochan.amagicway.soul;

import com.github.samenekochan.amagicway.registry.ModAttachments;
import com.github.samenekochan.amagicway.registry.ModAttributes;
import com.github.samenekochan.amagicway.registry.ModGameRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

// #anchor Soul : Server Authority
public final class SoulService {
    private SoulService() {
    }

    @SuppressWarnings("null") // The registered attribute holder is initialized before players exist.
    public static double capacity(Player player) {
        return player.getAttributeValue(ModAttributes.SOUL_CAPACITY);
    }

    @SuppressWarnings("null") // The registered attachment supplier always supplies a value, defaulting to
                              // 0.0.
    public static double current(Player player) {
        return SoulMath.clamp(player.getData(ModAttachments.SOUL), capacity(player));
    }

    @SuppressWarnings("null") // The registered attachment supplier is non-null.
    public static double set(ServerPlayer player, double value) {
        double clamped = SoulMath.clamp(value, capacity(player));
        if (Double.compare(player.getData(ModAttachments.SOUL), clamped) != 0) {
            player.setData(ModAttachments.SOUL, clamped);
        }
        return clamped;
    }

    public static double add(ServerPlayer player, double amount) {
        if (!Double.isFinite(amount)) {
            throw new IllegalArgumentException("Soul changes must be finite");
        }
        return set(player, current(player) + amount);
    }

    // Call when a spell is actually released, never merely when its animation
    // starts.
    public static boolean tryConsume(ServerPlayer player, double cost) {
        double available = current(player);
        if (!SoulMath.canConsume(available, cost)) {
            return false;
        }
        set(player, available - cost);
        return true;
    }

    @SuppressWarnings("null") // Gamerules and attribute holders are registered before server player ticks.
    public static void tick(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        int interval = player.serverLevel().getGameRules().getInt(ModGameRules.SOUL_REGENERATION_INTERVAL);
        double bonus = player.getAttributeValue(ModAttributes.SOUL_REGENERATION_BONUS);
        set(player, SoulMath.regenerate(current(player), capacity(player), interval, bonus));
    }
}
