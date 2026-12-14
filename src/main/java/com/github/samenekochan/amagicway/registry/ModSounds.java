package com.github.samenekochan.amagicway.registry;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import com.github.samenekochan.amagicway.AMagicWay;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// #anchor Registry : Pre-Pitched Casting Sounds
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister
        .create(Objects.requireNonNull(Registries.SOUND_EVENT), AMagicWay.MODID);

    private record Variant(String original, float pitch) {
    }

    private static final Map<Variant, DeferredHolder<SoundEvent, SoundEvent>> PITCHED = new HashMap<>();

    static {
        // tools/generate_casting_sounds.py reads this list to generate the matching
        // assets.
        add("block.wool.step", 0.35F);
        add("block.amethyst_cluster.step", 0.3F);
        add("block.beacon.ambient", 4.0F);
        add("entity.experience_orb.pickup", 0.2F);
        add("entity.experience_orb.pickup", 4.0F);
        add("block.beacon.power_select", 4.0F);
        add("block.respawn_anchor.charge", 0.2F);
        add("block.bubble_column.upwards_inside", 2.5F);
        add("block.amethyst_block.chime", 0.4F);
        add("block.amethyst_cluster.break", 0.2F);
        add("entity.ender_dragon.flap", 0.4F);
        add("entity.spider.death", 6.0F);
        add("block.respawn_anchor.ambient", 3.0F);
    }

    private ModSounds() {
    }

    private static void add(String original, float pitch) {
        String path = "casting/" + original.replace('.', '_') + "_p" + Float.toString(pitch).replace('.', '_');
        var sound = SOUNDS.register(path, () -> SoundEvent.createVariableRangeEvent(
            Objects.requireNonNull(ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, path))));
        PITCHED.put(new Variant(original, pitch), sound);
    }

    /**
     * Only pitch-clamped vanilla layers have a baked variant; play these at pitch
     * one.
     */
    public static SoundEvent adjusted(SoundEvent original, float pitch) {
        var variant = PITCHED.get(new Variant(original.getLocation().getPath(), pitch));
        return variant == null ? original : Objects.requireNonNull(variant.get());
    }
}
