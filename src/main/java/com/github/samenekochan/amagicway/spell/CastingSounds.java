package com.github.samenekochan.amagicway.spell;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import com.github.samenekochan.amagicway.registry.ModSounds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

// #anchor Casting : Original Sound Layers
/** Owner-only sound layers from the original casting script. */
public final class CastingSounds {
    private record Layer(SoundEvent sound, float pitch, float volume) {
        void play(ServerPlayer player) {
            SoundEvent adjusted = Objects.requireNonNull(ModSounds.adjusted(Objects.requireNonNull(sound), pitch));
            // Pitch and speed are already baked into out-of-range variants. Do not apply
            // them twice.
            // Put the owner-only sound one block ahead of the eyes, along the casting
            // direction.
            var origin = player.getEyePosition().add(Objects.requireNonNull(player.getLookAngle()));
            player.connection.send(new ClientboundSoundPacket(
                Objects.requireNonNull(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(adjusted)), SoundSource.PLAYERS,
                origin.x, origin.y, origin.z, volume, adjusted == sound ? pitch : 1, player.getRandom().nextLong()));
        }
    }

    private static final List<Layer> RELEASE = List.of(new Layer(SoundEvents.ENCHANTMENT_TABLE_USE, 2, 1),
        new Layer(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.2F, 0.3F), new Layer(SoundEvents.EXPERIENCE_ORB_PICKUP, 4, 0.9F),
        new Layer(SoundEvents.BEACON_POWER_SELECT, 4, 0.5F), new Layer(SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.2F, 0.15F),
        new Layer(SoundEvents.AMETHYST_CLUSTER_FALL, 2, 0.5F), new Layer(SoundEvents.ENDER_DRAGON_FLAP, 2, 0.15F));

    private static final Map<String, List<Layer>> ELEMENTS = Map.of("fire",
        List.of(new Layer(SoundEvents.GHAST_SHOOT, 1.5F, 1)), "water",
        List.of(new Layer(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 2.5F, 1),
            new Layer(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 0.5F, 1)),
        "dark",
        List.of(new Layer(SoundEvents.SCULK_CLICKING_STOP, 0.8F, 0.9F),
            new Layer(SoundEvents.SCULK_CLICKING, 0.5F, 0.7F), new Layer(SoundEvents.SOUL_ESCAPE.value(), 0.9F, 1)),
        "light",
        List.of(new Layer(SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, 1),
            new Layer(SoundEvents.AMETHYST_BLOCK_CHIME, 0.4F, 1),
            new Layer(SoundEvents.AMETHYST_CLUSTER_BREAK, 0.2F, 1)),
        "wind",
        List.of(new Layer(SoundEvents.GOAT_LONG_JUMP, 0.7F, 1), new Layer(SoundEvents.ENDER_DRAGON_FLAP, 0.4F, 0.35F)),
        "thunder",
        List.of(new Layer(SoundEvents.TRIDENT_RETURN, 0.9F, 1), new Layer(SoundEvents.ENDERMITE_AMBIENT, 2, 1),
            new Layer(SoundEvents.SPIDER_DEATH, 6, 1)),
        "void",
        List.of(new Layer(SoundEvents.SHULKER_TELEPORT, 0.6F, 1), new Layer(SoundEvents.RESPAWN_ANCHOR_AMBIENT, 3, 1),
            new Layer(SoundEvents.BEACON_POWER_SELECT, 0.6F, 0.2F)),
        "nature", List.of(new Layer(SoundEvents.COMPOSTER_FILL_SUCCESS, 0.7F, 1),
            new Layer(SoundEvents.CHORUS_FLOWER_DEATH, 0.8F, 1), new Layer(SoundEvents.GRASS_FALL, 0.5F, 1)));

    private CastingSounds() {
    }

    // #anchor Casting : Charging Sound Cadence
    /**
     * Called once per server player tick, including while holding a ready spell.
     */
    public static void charging(ServerPlayer player, int elapsedTicks) {
        if (elapsedTicks <= 3)
            return;
        // The original uses the global script tick for its layered rhythm.
        long tick = player.serverLevel().getGameTime();
        new Layer(SoundEvents.WOOL_STEP, 0.35F, 0.5F).play(player);
        if (tick % 6 == 0) {
            new Layer(SoundEvents.AMETHYST_CLUSTER_STEP, 0.3F, 0.5F).play(player);
            new Layer(SoundEvents.FIRE_AMBIENT, 2, 0.5F).play(player);
        }
        if (tick % 3 == 0) {
            new Layer(SoundEvents.AMETHYST_CLUSTER_STEP, 2, 0.4F).play(player);
            new Layer(SoundEvents.BEACON_AMBIENT, 4, 0.8F).play(player);
        }
    }

    // #anchor Casting : Successful Release Sound
    public static void released(ServerPlayer player, SpellDefinition spell) {
        RELEASE.forEach(layer -> layer.play(player));
        playElements(player, spell);
    }

    static void playElements(ServerPlayer player, SpellDefinition spell) {
        for (String attribute : spell.attributes()) {
            for (Layer layer : ELEMENTS.getOrDefault(attribute, List.of()))
                layer.play(player);
        }
    }
}
