package com.github.samenekochan.amagicway.entity;

import javax.annotation.Nullable;
import javax.annotation.Nonnull;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.level.Level;

// #anchor Entity : Original Magic Fireball
/**
 * Original: constant speed, no gravity, six impact damage and a power-one fiery
 * explosion. Vanilla handles collision, owner attribution, explosion packets
 * and mobGriefing protection.
 */
public final class MagicFireball extends LargeFireball {
    public MagicFireball(EntityType<? extends MagicFireball> type, Level level) {
        super(type, level);
        accelerationPower = 0;
    }

    @Override
    protected float getInertia() {
        return 1;
    }

    @Override
    protected float getLiquidInertia() {
        return 1;
    }

    @Override
    protected void onDeflection(@Nullable Entity entity, boolean deflectedByPlayer) {
        super.onDeflection(entity, deflectedByPlayer);
        // Vanilla fireballs accelerate again after being punched; this one stays
        // constant.
        accelerationPower = 0;
    }

    @Override
    public void readAdditionalSaveData(@Nonnull CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        accelerationPower = 0;
    }
}
