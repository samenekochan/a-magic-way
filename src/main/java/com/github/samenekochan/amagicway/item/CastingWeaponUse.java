package com.github.samenekochan.amagicway.item;

import com.github.samenekochan.amagicway.registry.ModDataComponents;

import net.minecraft.world.item.ItemStack;

// #anchor Behaviour : Component-based Casting Weapons
public final class CastingWeaponUse {
    public static final int USE_DURATION = 72000;

    private CastingWeaponUse() {}

    @SuppressWarnings("null")
    public static boolean canUse(ItemStack stack) {
        return !stack.isEmpty() && stack.has(ModDataComponents.CASTING_WEAPON.get());
    }
}
