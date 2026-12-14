package com.github.samenekochan.amagicway.registry;

import java.util.List;
import java.util.Objects;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.entity.MagicFireball;
import com.github.samenekochan.amagicway.spell.SpellDefinition;
import com.github.samenekochan.amagicway.spell.SpellRegistry;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;

// #anchor Registry : Executable Spells
public final class ModSpells {
    public static final SpellDefinition FIREBALL = new SpellDefinition(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "fireball"), List.of("transmutation", "fire"), "create",
        0, 25, 17, 1, 0.8, (player, hand) -> castFireball(player));

    private ModSpells() {
    }

    // #anchor Spells : Main-Thread Registration
    public static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> SpellRegistry.INSTANCE.register(FIREBALL));
    }

    // #anchor Spells : Finalize After All Mods Have Registered
    public static void complete(FMLLoadCompleteEvent event) {
        event.enqueueWork(() -> {
            for (var diagnostic : SpellRegistry.INSTANCE.freeze()) {
                LogUtils.getLogger().warn("Spell extension requests {} target unknown spell {}. Requests ignored.",
                    diagnostic.requests(), diagnostic.target());
            }
        });
    }

    // #anchor Spell : Fireball Effect
    private static boolean castFireball(ServerPlayer player) {
        MagicFireball fireball = new MagicFireball(Objects.requireNonNull(ModEntities.MAGIC_FIREBALL.get()),
            player.serverLevel());
        var direction = Objects.requireNonNull(player.getLookAngle());
        // Match castProjectile: one block in front of the caster's head, speed 0.9.
        var origin = player.getEyePosition().add(direction);
        fireball.setOwner(player);
        fireball.setPos(origin.x, origin.y, origin.z);
        fireball.setDeltaMovement(Objects.requireNonNull(direction.scale(0.9)));
        return player.serverLevel().addFreshEntity(fireball);
    }
}
