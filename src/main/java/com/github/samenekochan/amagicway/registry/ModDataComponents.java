package com.github.samenekochan.amagicway.registry;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.CastingWeaponStats;
import com.github.samenekochan.amagicway.item.CastingWeaponBehavior;
import com.github.samenekochan.amagicway.item.SpellBookStats;
import com.github.samenekochan.amagicway.item.SpellBookContents;
import com.mojang.serialization.Codec;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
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

    /**
     * Original item attribute allocation budget; point allocation is not
     * implemented yet.
     */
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
