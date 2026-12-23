package com.github.samenekochan.amagicway.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public final class MagicalSword extends AbstractArrow {
    private long recall;
    private boolean returning;
    private Entity lastHit;

    public MagicalSword(EntityType<? extends MagicalSword> type, Level level) {
        super(type, level);
    }

    public void launch(LivingEntity caster, long recallTime) {
        setOwner(caster);
        pickup = Pickup.DISALLOWED;
        setPos(caster.getEyePosition().add(caster.getLookAngle()));
        var view = caster.getLookAngle();
        shoot(view.x, view.y, view.z, 3, 0);
        recall = recallTime;
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return Items.ARROW.getDefaultInstance();
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return entity != lastHit && entity != getOwner() && super.canHitEntity(entity);
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        lastHit = hit.getEntity();
        if (!level().isClientSide && getOwner() instanceof LivingEntity caster && !caster.isAlliedTo(lastHit)) {
            lastHit.hurt(damageSources().arrow(this, caster), 1 + random.nextInt(5));
            var push = getDeltaMovement().normalize().scale(.4);
            lastHit.push(push.x, .1, push.z);
        }
        setDeltaMovement(getDeltaMovement().scale(-.1));
        hasImpulse = true;
    }

    @Override
    public void tick() {
        if (!level().isClientSide) {
            var owner = getOwner();
            long now = level().getGameTime();
            if (owner == null || !owner.isAlive() || owner.level() != level() || now >= recall + 100) {
                discard();
                return;
            }
            if (!returning && now >= recall) {
                returning = true;
                inGround = false;
                shakeTime = 0;
                lastHit = null;
                var delta = owner.position().add(0, 2, 0).subtract(position());
                shoot(delta.x, delta.y, delta.z, 3, 0);
                hasImpulse = true;
            }
        }
        super.tick();
    }
}
