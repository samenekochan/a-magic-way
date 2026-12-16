package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.spell.PrivateMarkers;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class SpellMarkers {
    private static final Map<UUID, Long> EXPIRY = new HashMap<>();
    private static UUID viewer;

    private SpellMarkers() {}

    public static void show(Player player, PrivateMarkers packet) {
        long now = player.level().getGameTime();
        if (!player.getUUID().equals(viewer))
            EXPIRY.clear();
        viewer = player.getUUID();
        EXPIRY.values().removeIf(end -> end <= now);
        for (var id : packet.targets())
            EXPIRY.merge(id, now + packet.ticks(), Math::max);
    }

    public static boolean visible(Entity entity) {
        return !EXPIRY.isEmpty() && EXPIRY.getOrDefault(entity.getUUID(), 0L) > entity.level().getGameTime();
    }

    public static void clear() {
        EXPIRY.clear();
        viewer = null;
    }
}
