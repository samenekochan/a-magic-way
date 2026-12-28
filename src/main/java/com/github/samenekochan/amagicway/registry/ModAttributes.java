package com.github.samenekochan.amagicway.registry;

import com.github.samenekochan.amagicway.AMagicWay;
import java.util.Map;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModAttributes {
    private ModAttributes() {
    }

    // #anchor Registry : Attributes
    @SuppressWarnings("null")
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE,
        AMagicWay.MODID);

    // #anchor Attributes : Original Player Attributes
    public static final DeferredHolder<Attribute, Attribute> SOUL_CAPACITY = register("soul_capacity", 50.0, 0.0,
        1048576.0);
    public static final Map<String, DeferredHolder<Attribute, Attribute>> MAGIC_ATTRIBUTES = Map.ofEntries(
        Map.entry("fire_magic", register("fire_magic", 0.0, 0.0, 1024.0)),
        Map.entry("water_magic", register("water_magic", 0.0, 0.0, 1024.0)),
        Map.entry("nature_magic", register("nature_magic", 0.0, 0.0, 1024.0)),
        Map.entry("ice_magic", register("ice_magic", 0.0, 0.0, 1024.0)),
        Map.entry("void_magic", register("void_magic", 0.0, 0.0, 1024.0)),
        Map.entry("dark_magic", register("dark_magic", 0.0, 0.0, 1024.0)),
        Map.entry("light_magic", register("light_magic", 0.0, 0.0, 1024.0)),
        Map.entry("wind_magic", register("wind_magic", 0.0, 0.0, 1024.0)),
        Map.entry("thunder_magic", register("thunder_magic", 0.0, 0.0, 1024.0)));

    // #anchor Attribute : Soul Regeneration Bonus
    // Additional soul per second. Negative values can reduce natural regeneration.
    public static final DeferredHolder<Attribute, Attribute> SOUL_REGENERATION_BONUS = ATTRIBUTES.register(
        "soul_regeneration_bonus",
        () -> new RangedAttribute("attribute.amw.soul_regeneration_bonus", 0.0, -1024.0, 1024.0).setSyncable(true));

    // #anchor Attributes : Magic defenses (percentage points)
    public static final DeferredHolder<Attribute, Attribute> FREEZE_CONTROL = register("magic_freeze_control_resistance", 0, 0, 100);
    public static final DeferredHolder<Attribute, Attribute> FREEZE_DAMAGE = register("magic_freeze_resistance", 0, 0, 100);
    public static final DeferredHolder<Attribute, Attribute> MAGIC_RESISTANCE = register("magic_resistance", 0, 0, 100);

    // #anchor Attributes : Player Defaults
    @SuppressWarnings("null")
    public static void addPlayerAttributes(EntityAttributeModificationEvent event) {
        for (var type : event.getTypes()) {
            event.add(type, FREEZE_CONTROL);
            event.add(type, FREEZE_DAMAGE, type == EntityType.WITCH ? 50 : 0);
            event.add(type, MAGIC_RESISTANCE);
        }
        event.add(EntityType.PLAYER, SOUL_CAPACITY);
        event.add(EntityType.PLAYER, SOUL_REGENERATION_BONUS);
        MAGIC_ATTRIBUTES.values().forEach(attribute -> event.add(EntityType.PLAYER, attribute));
    }

    @SuppressWarnings("null") // Called only with the non-null attribute IDs declared above.
    private static DeferredHolder<Attribute, Attribute> register(String id, double initial, double min, double max) {
        return ATTRIBUTES.register(id,
            () -> new RangedAttribute("attribute.amw." + id, initial, min, max).setSyncable(true));
    }
}
