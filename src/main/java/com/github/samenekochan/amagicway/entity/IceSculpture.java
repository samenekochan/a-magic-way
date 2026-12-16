package com.github.samenekochan.amagicway.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public final class IceSculpture extends PathfinderMob implements RangedAttackMob {
    public IceSculpture(EntityType<? extends IceSculpture> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new RangedAttackGoal(this, 1, 20, 60, 15) {
            @Override
            public boolean canUse() {
                return isHolding(Items.BOW) && !isUnderWater() && super.canUse();
            }
        });
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, true));
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        var arrow = new Arrow(level(), this, Items.ARROW.getDefaultInstance(), null);
        var delta = target.getEyePosition().subtract(arrow.position());
        arrow.shoot(delta.x, delta.y + delta.horizontalDistance() * .2, delta.z, 1.6F, 6);
        arrow.pickup = Arrow.Pickup.DISALLOWED;
        level().addFreshEntity(arrow);
    }
}
