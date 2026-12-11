package com.github.samenekochan.amagicway.registry;

import java.util.Objects;

import net.minecraft.world.level.GameRules;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

public final class ModGameRules {
    // #anchor GameRule : Soul Regeneration Interval
    public static GameRules.Key<GameRules.IntegerValue> SOUL_REGENERATION_INTERVAL;

    private ModGameRules() {
    }

    // #anchor GameRules : Registration
    public static void setup(FMLCommonSetupEvent event) {
        // GameRules uses a shared map, so register on the main setup thread.
        event.enqueueWork(() -> {
            SOUL_REGENERATION_INTERVAL = GameRules.register("amw:soulRegenerationInterval", GameRules.Category.PLAYER,
                Objects.requireNonNull(GameRules.IntegerValue.create(15, -1, Integer.MAX_VALUE, (server, value) -> {
                })));
        });
    }
}
