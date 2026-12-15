package com.github.samenekochan.amagicway.entity;

import com.github.samenekochan.amagicway.spell.ThunderShots;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.level.Level;

@SuppressWarnings("null")
public final class ChargedSkeleton extends Skeleton {
    public ChargedSkeleton(EntityType<? extends Skeleton> type, Level level) {
        super(type, level);
        xpReward = 7;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return source.is(DamageTypeTags.IS_LIGHTNING) || super.isInvulnerableTo(source);
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        int roll = random.nextInt(10);
        if (roll < 5) {
            super.performRangedAttack(target, distanceFactor);
            return;
        }
        var direction = target.getEyePosition().subtract(getEyePosition()).normalize();
        if (roll == 9)
            ThunderShots.orb(this, direction, 1);
        else
            ThunderShots.arrow(this, direction);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && tickCount % 3 == 0)
            level().addParticle(ParticleTypes.ELECTRIC_SPARK, getRandomX(.8), getRandomY(), getRandomZ(.8), 0, .03, 0);
    }
}
