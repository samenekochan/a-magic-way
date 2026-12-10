package com.github.samenekochan.amagicway.registry;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.CastingWeaponStats;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {

    // #anchor Registry : Data Components
    @SuppressWarnings("null")
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, AMagicWay.MODID);

    // #anchor Component : Casting Weapon
    @SuppressWarnings("null")
    public static final DeferredHolder<
        DataComponentType<?>,
        DataComponentType<CastingWeaponStats>> CASTING_WEAPON =
            DATA_COMPONENTS.registerComponentType(
                "casting_weapon",
                builder -> builder.persistent(CastingWeaponStats.CODEC));
}
