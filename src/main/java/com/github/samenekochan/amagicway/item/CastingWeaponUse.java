package com.github.samenekochan.amagicway.item;

import com.github.samenekochan.amagicway.registry.ModDataComponents;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import net.minecraft.world.entity.LivingEntity;

import net.minecraft.world.item.ItemStack;

// #anchor Behaviour : Component-based Casting Weapons
public final class CastingWeaponUse {
    public static final int USE_DURATION = 72000;

    private CastingWeaponUse() {
    }

    @SuppressWarnings("null")
    public static boolean canUse(ItemStack stack) {
        return !stack.isEmpty() && stack.has(ModDataComponents.CASTING_WEAPON.get());
    }

    /** Held use is intent; only server-approved charging/ready states animate. */
    @SuppressWarnings("null")
    public static boolean isCastable(LivingEntity entity) {
        return entity.isUsingItem() && !entity.isShiftKeyDown() && canUse(entity.getUseItem())
            && entity.getData(ModAttachments.CASTABLE);
    }

    // #anchor Behaviour : Server-Approved Casting Movement
    /**
     * Inactive held use is intent only; it must not slow cooldown/locked waiting.
     */
    @SuppressWarnings("null") // The component fallback is an initialized record.
    public static double movementMultiplier(LivingEntity entity) {
        if (!entity.isAlive() || entity.isSpectator() || !isCastable(entity))
            return 1;
        var behavior = entity.getUseItem().getOrDefault(ModDataComponents.CASTING_BEHAVIOR,
            CastingWeaponBehavior.DEFAULT);
        return behavior.hasValidMovementMultiplier() ? behavior.movementMultiplier()
            : CastingWeaponBehavior.DEFAULT.movementMultiplier();
    }
}
