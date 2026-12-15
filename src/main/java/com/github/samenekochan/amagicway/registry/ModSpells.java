package com.github.samenekochan.amagicway.registry;

import java.util.List;
import com.github.samenekochan.amagicway.spell.ElementalSpells;
import java.util.Objects;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.entity.MagicFireball;
import com.github.samenekochan.amagicway.spell.BasicSpells;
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

    public static final SpellDefinition SELF_HEALING = new SpellDefinition(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "self_healing"), List.of("restoration", "light"),
        "enchance", 0, 45, 25, 1, 0.8, (player, hand) -> BasicSpells.heal(player));

    public static final SpellDefinition BLINK = new SpellDefinition(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "blink"), List.of("conjuration", "void"),
        "action", 0, 6, 11, 1, 0.8, (player, hand) -> BasicSpells.blink(player));

    public static final SpellDefinition DIRT_WALL = new SpellDefinition(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "dirt_wall"), List.of("creation", "nature"),
        "create", 0, 10, 12, 1, 0.8, (player, hand) -> BasicSpells.dirtWall(player));

    public static final SpellDefinition THUNDERING = new SpellDefinition(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "thundering"), List.of("transmutation", "thunder"),
        "create", 0, 13, 15, 1, 0.8, BasicSpells::thundering);

    public static final SpellDefinition SNOWBALL_BURST = new SpellDefinition(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "snowball_burst"),
        List.of("transmutation", "ice"), "create", 0, 8, 13, 1, 0.8,
        ElementalSpells::snowballBurst);

    public static final SpellDefinition LIGHT_SOURCE = new SpellDefinition(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "light_source"),
        List.of("transmutation", "light", "nature"), "create", 0, 8, 13, 1, 0.8,
        ElementalSpells::lightSource);

    public static final SpellDefinition WATER_BOMB = new SpellDefinition(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "water_bomb"),
        List.of("transmutation", "water"), "create", 0, 25, 17, 1, 0.8,
        ElementalSpells::waterBomb);

    public static final SpellDefinition ICICLE = new SpellDefinition(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "icicle"),
        List.of("transmutation", "ice"), "create", 0, 25, 17, 1, 0.8,
        ElementalSpells::icicle);

    public static final SpellDefinition FIRE_BULLET = new SpellDefinition(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "fire_bullet"),
        List.of("transmutation", "fire"), "create", 0, 10, 8, 1, 0.8,
        ElementalSpells::fireBullet);

    public static final SpellDefinition SNOWFLAKE = new SpellDefinition(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "snowflake"),
        List.of("transmutation", "ice"), "create", 0, 10, 8, 1, 0.8,
        ElementalSpells::snowflake);

    public static final SpellDefinition LIGHTNING_BOLT = new SpellDefinition(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "lightning_bolt"),
        List.of("transmutation", "thunder"), "create", 0, 15, 11, 1, 0.8,
        ElementalSpells::lightningBolt);

    public static final SpellDefinition WIND_BLOWS = new SpellDefinition(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "wind_blows"),
        List.of("transmutation", "conjuration", "wind"), "action", 0, 6, 8, 1, 0.8,
        ElementalSpells::windBlows);

    public static final SpellDefinition TORNADO = new SpellDefinition(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "tornado"),
        List.of("transmutation", "wind", "nature"), "create", 0, 15, 12, 1, 0.8,
        ElementalSpells::tornado);

    private ModSpells() {
    }

    // #anchor Spells : Main-Thread Registration
    public static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            com.github.samenekochan.amagicway.spell.AdvancedSpell.register();
            List.of(FIREBALL, SELF_HEALING, BLINK, DIRT_WALL, THUNDERING,
            SNOWBALL_BURST, LIGHT_SOURCE, WATER_BOMB, ICICLE, FIRE_BULLET, SNOWFLAKE,
            LIGHTNING_BOLT, WIND_BLOWS, TORNADO)
            .forEach(SpellRegistry.INSTANCE::register);
        });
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
