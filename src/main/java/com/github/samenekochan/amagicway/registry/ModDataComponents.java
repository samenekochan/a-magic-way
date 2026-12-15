package com.github.samenekochan.amagicway.registry;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.CastingWeaponStats;
import com.github.samenekochan.amagicway.item.CastingWeaponBehavior;
import com.github.samenekochan.amagicway.item.SpellBookStats;
import com.github.samenekochan.amagicway.item.SpellBookContents;
import com.github.samenekochan.amagicway.table.Reinforcement;
import com.mojang.serialization.Codec;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {

    // #anchor Registry : Data Components
    @SuppressWarnings("null")
    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister
        .createDataComponents(Registries.DATA_COMPONENT_TYPE, AMagicWay.MODID);

    // #anchor Component : Casting Weapon
    @SuppressWarnings("null")
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CastingWeaponStats>> CASTING_WEAPON = DATA_COMPONENTS
        .registerComponentType("casting_weapon", builder -> builder.persistent(CastingWeaponStats.CODEC));

    // #anchor Component : Spell Scroll
    @SuppressWarnings("null")
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> SPELL_SCROLL = DATA_COMPONENTS
        .registerComponentType("spell_scroll", builder -> builder.persistent(ResourceLocation.CODEC)
            .networkSynchronized(ResourceLocation.STREAM_CODEC));

    // #anchor Components : Spell Books And Equipment
    /**
     * Book capacity, compatibility rules and grade range; not its stored spells.
     */
    @SuppressWarnings("null") // Each codec is an initialized static constant.
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SpellBookStats>> SPELL_BOOK = DATA_COMPONENTS
        .registerComponentType("spell_book", builder -> builder.persistent(SpellBookStats.CODEC));

    /** Per-stack spell list and selected slot, initially empty. */
    @SuppressWarnings("null")
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SpellBookContents>> SPELL_BOOK_CONTENTS = DATA_COMPONENTS
        .registerComponentType("spell_book_contents", builder -> builder.persistent(SpellBookContents.CODEC));

    // #anchor Components : Table operations
    @SuppressWarnings("null")
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Reinforcement>> REINFORCEMENT = DATA_COMPONENTS
        .registerComponentType("reinforcement", builder -> builder.persistent(Reinforcement.CODEC));

    @SuppressWarnings("null")
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<java.util.List<Integer>>> LOCKED_SLOTS = DATA_COMPONENTS
        .registerComponentType("locked_slots", builder -> builder.persistent(Codec.intRange(0, 255).listOf(0, 256)));

    @SuppressWarnings("null")
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<java.util.Map<String, Integer>>> ALLOCATIONS = DATA_COMPONENTS
        .registerComponentType("allocations", builder -> builder.persistent(
            Codec.unboundedMap(Codec.STRING, Codec.intRange(0, 50)).xmap(java.util.Map::copyOf, java.util.Map::copyOf)));

    /** Maximum allocated points on this item. */
    @SuppressWarnings("null")
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ATTRIBUTE_POINTS = DATA_COMPONENTS
        .registerComponentType("attribute_points", builder -> builder.persistent(Codec.intRange(0, 1024)));

    /**
     * Weapon cooldown and use-movement data, separate from casting efficiency and
     * fast swap.
     */
    @SuppressWarnings("null")
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CastingWeaponBehavior>> CASTING_BEHAVIOR = DATA_COMPONENTS
        .registerComponentType("casting_behavior", builder -> builder.persistent(CastingWeaponBehavior.CODEC));
}
